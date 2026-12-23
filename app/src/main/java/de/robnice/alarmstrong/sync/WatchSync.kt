package de.robnice.alarmstrong.sync

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.wear.remote.interactions.RemoteActivityHelper
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.PutDataRequest
import com.google.android.gms.wearable.Wearable
import de.robnice.alarmstrong.alarm.AlarmSignaler
import de.robnice.alarmstrong.alarm.SignalKind
import de.robnice.alarmstrong.core.WatchProtocol
import de.robnice.alarmstrong.core.WatchSignal
import de.robnice.alarmstrong.core.WatchSyncContract
import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.AlarmoRepository
import de.robnice.alarmstrong.core.alarmo.CommandResult
import de.robnice.alarmstrong.core.alarmo.PanelCommand
import de.robnice.alarmstrong.core.alarmo.execute
import de.robnice.alarmstrong.core.ha.HaException
import de.robnice.alarmstrong.core.ha.HaWebSocketClient
import de.robnice.alarmstrong.data.Settings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject

/**
 * The phone's side of the watch app: publishes the connection and running signals, and answers the
 * watch while it cannot reach Home Assistant itself. The data only exists while a watch with
 * Alarmstrong is known, so the token does not sit in Google Play services without need.
 */
class WatchSync(
    private val context: Context,
    private val client: HaWebSocketClient,
    private val alarmo: AlarmoRepository,
    private val settings: StateFlow<Settings?>,
    private val signaler: AlarmSignaler,
    scope: CoroutineScope
) {
    private val dataClient = Wearable.getDataClient(context.applicationContext)
    private val capabilityClient = Wearable.getCapabilityClient(context.applicationContext)

    // No start value: "no watch" before the answer is there would remove the data for a moment
    private val watches = watchFlow().shareIn(scope, SharingStarted.Eagerly, replay = 1)

    /** A watch with Alarmstrong is paired (it need not be in reach right now). */
    val watchKnown: StateFlow<Boolean> = watches.stateIn(scope, SharingStarted.Eagerly, false)

    /** Signals that were opened on the watch already: panel and whether it is an alarm. */
    private var opened = emptySet<Pair<String, Boolean>>()

    init {
        scope.launch {
            combine(watches, settings.filterNotNull()) { known, s -> connection(s).takeIf { known } }
                .distinctUntilChanged()
                .collect { if (it != null) publish(it) else remove(WatchSyncContract.PATH_STATE) }
        }
        scope.launch {
            combine(watches, settings.filterNotNull(), alarmo.panels, signaler.signals) { known, s, panels, signals ->
                if (!known || !s.watchAlarm) return@combine null
                signals.map { (id, signal) ->
                    WatchSignal(id, nameOf(id, s, panels), signal.kind == SignalKind.ALARM, signal.endMillis, signal.muted)
                }
            }
                .map { it.orEmpty() }
                .distinctUntilChanged()
                .collect(::publishSignals)
        }
    }

    /**
     * The app on the watch was opened: it has Alarmstrong, even if its capability has not reached the
     * phone yet. Connecting also finds panels that were added, renamed or removed in Home Assistant
     * while the phone was not watching; the changed settings are then published like any other change.
     */
    suspend fun publishNow() {
        publish(connection(settings.filterNotNull().first()))
        awaitLoaded()
    }

    /** The chosen panels for a watch without its own connection; null while the phone has none either. */
    suspend fun panels(): List<AlarmPanel>? {
        val s = settings.filterNotNull().first()
        if (!awaitLoaded()) return null
        val panels = alarmo.panels.value
        return s.panels.mapNotNull { id -> panels[id]?.copy(name = nameOf(id, s, panels)) }
    }

    /** Seconds left of arming or the entry delay; null if there is no countdown. */
    suspend fun countdown(panelId: String): Double? = try {
        alarmo.countdown(panelId)?.remainingSeconds
    } catch (e: HaException) {
        null
    }

    suspend fun execute(command: PanelCommand): CommandResult {
        // Only what the watch can show: the chosen panels
        if (command.panelId !in settings.filterNotNull().first().panels) return CommandResult.Failed(CommandResult.NOT_ALLOWED)
        if (!awaitLoaded()) return CommandResult.Failed(HaException.NOT_CONNECTED)
        return alarmo.execute(command)
    }

    fun muteAll() = signaler.signals.value.keys.forEach(signaler::mute)

    /** The request of the watch may just have started the app: gives the connection a moment. */
    private suspend fun awaitLoaded(): Boolean {
        client.reconnectNow()
        return withTimeoutOrNull(CONNECT_MILLIS) { alarmo.loaded.first { it } } == true
    }

    private fun nameOf(id: String, settings: Settings, panels: Map<String, AlarmPanel>) =
        settings.panelNames[id] ?: panels[id]?.name ?: id

    private data class Connection(val url: String, val token: String, val panels: List<String>, val names: Map<String, String>) {
        override fun toString() = "Connection"
    }

    private fun connection(s: Settings) = Connection(s.haUrl, s.haToken, s.panels, s.panelNames.filterKeys { it in s.panels })

    private fun watchFlow(): Flow<Boolean> = callbackFlow {
        val listener = CapabilityClient.OnCapabilityChangedListener { trySend(it.nodes.isNotEmpty()) }
        try {
            capabilityClient.addListener(listener, WatchSyncContract.CAPABILITY_WATCH).await()
            val info = capabilityClient.getCapability(WatchSyncContract.CAPABILITY_WATCH, CapabilityClient.FILTER_ALL).await()
            trySend(info.nodes.isNotEmpty())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Phone without Google Play services or without the Wear OS part of it
            Log.i(TAG, "No Wearable API: ${e.message}")
            trySend(false)
        }
        awaitClose { capabilityClient.removeListener(listener, WatchSyncContract.CAPABILITY_WATCH) }
    }

    private suspend fun publish(connection: Connection) {
        val request = PutDataMapRequest.create(WatchSyncContract.PATH_STATE).apply {
            dataMap.putString(WatchSyncContract.KEY_HA_URL, connection.url)
            dataMap.putString(WatchSyncContract.KEY_HA_TOKEN, connection.token)
            dataMap.putStringArrayList(WatchSyncContract.KEY_PANELS, ArrayList(connection.panels))
            dataMap.putString(WatchSyncContract.KEY_PANEL_NAMES, JSONObject(connection.names as Map<*, *>).toString())
        }
        attempt("connection") { dataClient.putDataItem(request.asPutDataRequest().setUrgent()).await() }
    }

    private suspend fun publishSignals(signals: List<WatchSignal>) {
        val ringing = signals.filter { !it.muted }.map { it.panelId to it.alarm }.toSet()
        val isNew = (ringing - opened).isNotEmpty()
        opened = ringing
        if (signals.isEmpty()) return remove(WatchSyncContract.PATH_SIGNALS)
        val request = PutDataMapRequest.create(WatchSyncContract.PATH_SIGNALS).apply {
            dataMap.putString(WatchSyncContract.KEY_SIGNALS, WatchProtocol.encodeSignals(signals))
        }
        attempt("signals") { dataClient.putDataItem(request.asPutDataRequest().setUrgent()).await() }
        if (isNew) openOnWatch()
    }

    /**
     * Opens the signal full screen on the watch. Wear OS does not let the watch app do that itself
     * while it is in the background; without this, vibration and notification remain.
     */
    private suspend fun openOnWatch() {
        val intent = Intent(Intent.ACTION_VIEW)
            .addCategory(Intent.CATEGORY_BROWSABLE)
            .setData(Uri.parse(WatchSyncContract.LINK_SIGNAL))
        attempt("open") {
            capabilityClient.getCapability(WatchSyncContract.CAPABILITY_WATCH, CapabilityClient.FILTER_REACHABLE).await()
                .nodes.filter { it.isNearby }
                // Not waiting for the answer, so that the next change of the signals is not held up
                .forEach { RemoteActivityHelper(context).startRemoteActivity(intent, it.id) }
        }
    }

    private suspend fun remove(path: String) {
        val uri = Uri.Builder().scheme(PutDataRequest.WEAR_URI_SCHEME).path(path).build()
        attempt("removal") { dataClient.deleteDataItems(uri).await() }
    }

    private suspend fun attempt(what: String, block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.i(TAG, "Watch sync ($what) failed: ${e.message}")
        }
    }

    private companion object {
        const val TAG = "AlarmstrongWatchSync"
        const val CONNECT_MILLIS = 8_000L
    }
}
