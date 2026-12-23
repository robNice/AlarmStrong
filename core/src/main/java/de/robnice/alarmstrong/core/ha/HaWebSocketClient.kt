package de.robnice.alarmstrong.core.ha

import de.robnice.alarmstrong.core.haWebSocketUrl
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/** Error of a Home Assistant request; [code] is Home Assistant's error code or one of the local ones. */
class HaException(val code: String, message: String = code) : Exception(message) {
    companion object {
        const val NOT_CONNECTED = "not_connected"
        const val TIMEOUT = "timeout"
    }
}

/**
 * Connection to the WebSocket API of Home Assistant: authentication, requests with id,
 * event messages and reconnection with backoff while [connect] is wanted.
 * Subscriptions do not survive a reconnect: subscribe again when [state] becomes [State.Connected].
 */
class HaWebSocketClient(
    private val httpClient: OkHttpClient,
    private val scope: CoroutineScope
) {
    sealed interface State {
        data object Idle : State
        data object Connecting : State
        data object Connected : State
        /** The token was rejected; no reconnect until [connect] is called again. */
        data object AuthFailed : State
        /** Network or server error; a reconnect is scheduled. */
        data class Failed(val reason: String) : State
    }

    private val _state = MutableStateFlow<State>(State.Idle)
    val state: StateFlow<State> = _state.asStateFlow()

    private val _session = MutableStateFlow(0)
    /**
     * Counts the connections that were authenticated: grows with every new one. Unlike [state]
     * (Connected, then Connected again after a quick reconnect looks like no change) this never
     * misses a new connection, so subscribe again whenever it changes.
     */
    val session: StateFlow<Int> = _session.asStateFlow()

    private val _events = MutableSharedFlow<JSONObject>(extraBufferCapacity = 64)
    /** Messages of type "event"; "id" is the id of the subscription. */
    val events: SharedFlow<JSONObject> = _events.asSharedFlow()

    private val nextId = AtomicInteger(1)
    private val pending = ConcurrentHashMap<Int, CompletableDeferred<JSONObject>>()

    private val lock = Any()
    private var socket: WebSocket? = null
    private var generation = 0
    private var wanted = false
    private var baseUrl = ""
    private var token = ""
    private var reconnectJob: Job? = null
    private var failedAttempts = 0

    /** Address and token of the last [connect]. */
    val target: Pair<String, String> get() = synchronized(lock) { baseUrl to token }

    fun connect(baseUrl: String, token: String) = synchronized(lock) {
        val changed = baseUrl != this.baseUrl || token != this.token
        this.baseUrl = baseUrl
        this.token = token
        wanted = true
        if (changed || socket == null) {
            failedAttempts = 0
            reconnectJob?.cancel()
            open()
        }
    }

    fun disconnect() = synchronized(lock) {
        wanted = false
        reconnectJob?.cancel()
        closeSocket()
        _state.value = State.Idle
    }

    /** Reconnects right away, e.g. after the network came back or the app came to the foreground. */
    fun reconnectNow() = synchronized(lock) {
        if (!wanted || _state.value == State.Connected || _state.value == State.AuthFailed) return
        failedAttempts = 0
        reconnectJob?.cancel()
        open()
    }

    /**
     * Sends [payload] and waits for its result. [beforeSend] gets the id first: for a subscription,
     * whose first event can arrive before the result has been handled, keep the id there.
     */
    suspend fun request(
        payload: JSONObject,
        timeoutMillis: Long = 10_000,
        beforeSend: (Int) -> Unit = {}
    ): JSONObject {
        val ws = synchronized(lock) { socket.takeIf { _state.value == State.Connected } }
            ?: throw HaException(HaException.NOT_CONNECTED)
        val id = nextId.getAndIncrement()
        beforeSend(id)
        val answer = CompletableDeferred<JSONObject>()
        pending[id] = answer
        if (!ws.send(payload.put("id", id).toString())) {
            pending.remove(id)
            throw HaException(HaException.NOT_CONNECTED)
        }
        val result = withTimeoutOrNull(timeoutMillis) { answer.await() }
            ?: run {
                pending.remove(id)
                throw HaException(HaException.TIMEOUT)
            }
        if (result.optString("type") == "result" && !result.optBoolean("success")) {
            val error = result.optJSONObject("error")
            throw HaException(error?.optString("code") ?: "error", error?.optString("message") ?: "error")
        }
        return result
    }

    /**
     * Subscribes to an event type. [onId] gets the subscription id (the "id" of [events]) before the
     * request is sent, so no event is missed.
     */
    suspend fun subscribeEvents(eventType: String, onId: (Int) -> Unit) {
        request(JSONObject().put("type", "subscribe_events").put("event_type", eventType), beforeSend = onId)
    }

    private fun open() {
        closeSocket()
        val request = try {
            Request.Builder().url(haWebSocketUrl(baseUrl)).build()
        } catch (e: IllegalArgumentException) {
            wanted = false
            _state.value = State.Failed(REASON_INVALID_URL)
            return
        }
        _state.value = State.Connecting
        val gen = ++generation
        socket = httpClient.newWebSocket(request, Listener(gen))
    }

    private fun closeSocket() {
        generation++
        socket?.cancel()
        socket = null
        val error = HaException(HaException.NOT_CONNECTED)
        pending.values.forEach { it.completeExceptionally(error) }
        pending.clear()
    }

    private fun lost(gen: Int, reason: String) = synchronized(lock) {
        if (gen != generation) return
        closeSocket()
        if (_state.value == State.AuthFailed) return
        _state.value = State.Failed(reason)
        if (!wanted) return
        val wait = (FIRST_DELAY_MILLIS shl failedAttempts.coerceIn(0, 5)).coerceAtMost(MAX_DELAY_MILLIS)
        failedAttempts++
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            delay(wait)
            synchronized(lock) { if (wanted && socket == null) open() }
        }
    }

    private inner class Listener(private val gen: Int) : WebSocketListener() {
        private fun current() = synchronized(lock) { gen == generation }

        override fun onMessage(webSocket: WebSocket, text: String) {
            if (!current()) return
            val message = runCatching { JSONObject(text) }.getOrNull() ?: return
            when (message.optString("type")) {
                "auth_required" -> webSocket.send(JSONObject().put("type", "auth").put("access_token", token).toString())
                "auth_ok" -> synchronized(lock) {
                    failedAttempts = 0
                    _state.value = State.Connected
                    _session.value++
                }
                "auth_invalid" -> synchronized(lock) {
                    wanted = false
                    _state.value = State.AuthFailed
                    closeSocket()
                }
                "result", "pong" -> pending.remove(message.optInt("id"))?.complete(message)
                "event" -> _events.tryEmit(message)
            }
        }

        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) = lost(gen, reason.ifBlank { "closed" })

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) =
            lost(gen, t.message ?: t.javaClass.simpleName)
    }

    companion object {
        const val REASON_INVALID_URL = "invalid_url"
        private const val FIRST_DELAY_MILLIS = 2_000L
        private const val MAX_DELAY_MILLIS = 60_000L
    }
}
