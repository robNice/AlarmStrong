package de.robnice.alarmstrong.wear.data

import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.AlarmoRepository
import de.robnice.alarmstrong.core.alarmo.ArmMode
import de.robnice.alarmstrong.core.alarmo.CommandResult
import de.robnice.alarmstrong.core.alarmo.PanelCommand
import de.robnice.alarmstrong.core.alarmo.execute
import de.robnice.alarmstrong.core.alarmo.lateOpenSensors
import de.robnice.alarmstrong.core.alarmo.nameFromEntityId
import de.robnice.alarmstrong.core.ha.HaException
import de.robnice.alarmstrong.core.ha.HaWebSocketClient
import de.robnice.alarmstrong.wear.sync.PhoneLink
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** How the watch gets the panels right now. */
enum class Route { CONNECTING, DIRECT, PHONE, OFFLINE, AUTH_FAILED }

/** [panels] in the order of the phone; the last known ones while there is no connection. */
data class RemoteState(val panels: List<AlarmPanel> = emptyList(), val route: Route = Route.CONNECTING) {
    val usable: Boolean get() = route == Route.DIRECT || route == Route.PHONE
}

/**
 * The panels for the watch: over its own connection to Home Assistant, and through the phone while
 * that does not work (e.g. a local address that Bluetooth does not lead to). Only connected while
 * the app is open; alarms come from the phone on their own.
 */
class PanelRemote(
    private val client: HaWebSocketClient,
    private val alarmo: AlarmoRepository,
    private val phone: PhoneLink,
    private val connection: StateFlow<Connection?>,
    private val scope: CoroutineScope
) {
    private sealed interface Relay {
        data object Unknown : Relay
        data object Failed : Relay
        data class Panels(val panels: List<AlarmPanel>) : Relay
    }

    private val relay = MutableStateFlow<Relay>(Relay.Unknown)
    private var lastPanels: List<AlarmPanel> = emptyList()
    private var work: Job? = null
    private var stopping: Job? = null

    val state: StateFlow<RemoteState> =
        combine(client.state, alarmo.loaded, alarmo.panels, relay, connection) { ha, loaded, live, relayed, config ->
            val ids = config?.panels.orEmpty()
            val direct = ha == HaWebSocketClient.State.Connected && loaded
            val found = when {
                direct -> live
                relayed is Relay.Panels -> relayed.panels.associateBy { it.entityId }
                else -> lastPanels.associateBy { it.entityId }
            }
            lastPanels = ids.mapNotNull { id -> found[id]?.let { it.copy(name = config?.panelNames?.get(id) ?: it.name) } }
            RemoteState(
                lastPanels,
                when {
                    direct -> Route.DIRECT
                    relayed is Relay.Panels -> Route.PHONE
                    ha == HaWebSocketClient.State.AuthFailed -> Route.AUTH_FAILED
                    relayed == Relay.Failed -> Route.OFFLINE
                    else -> Route.CONNECTING
                }
            )
        }.stateIn(scope, SharingStarted.Eagerly, RemoteState())

    /** The app is visible. */
    @Synchronized
    fun start() {
        stopping?.cancel()
        client.reconnectNow()
        if (work?.isActive == true) return
        work = scope.launch {
            connection.collectLatest { config ->
                relay.value = Relay.Unknown
                // Also drops the old connection, which follows the old panels
                client.disconnect()
                if (config == null) return@collectLatest
                client.connect(config.haUrl, config.haToken)
                followPhone()
            }
        }
    }

    /** The app is hidden; the connection stays for a moment, in case it comes back at once. */
    @Synchronized
    fun stop() {
        stopping?.cancel()
        stopping = scope.launch {
            delay(LINGER_MILLIS)
            work?.cancel()
            client.disconnect()
            relay.value = Relay.Unknown
        }
    }

    /** Asks the phone for the panels again and again, but only while there is no own connection. */
    private suspend fun followPhone() {
        withTimeoutOrNull(HEAD_START_MILLIS) { alarmo.loaded.first { it } }
        while (true) {
            if (alarmo.loaded.value) {
                relay.value = Relay.Unknown
                alarmo.loaded.first { !it }
                // A short break in the connection is no reason to wake the phone
                withTimeoutOrNull(HEAD_START_MILLIS) { alarmo.loaded.first { it } }
            } else {
                val panels = phone.panels()
                relay.value = if (panels == null) Relay.Failed else Relay.Panels(panels)
                delay(POLL_MILLIS)
            }
        }
    }

    suspend fun execute(command: PanelCommand): CommandResult {
        if (state.value.route == Route.DIRECT) {
            val result = alarmo.execute(command)
            // Lost in this moment: arming or disarming twice does no harm
            if (result != CommandResult.Failed(HaException.NOT_CONNECTED)) return result
        }
        return phone.execute(command)
    }

    /** Names of the sensors that ended arming, started on this watch, after the exit delay; null if it did not fail. */
    suspend fun lateOpenSensors(panelId: String, mode: ArmMode): List<String>? {
        val open = lateOpenSensors(state.map { all -> all.panels.find { it.entityId == panelId } }, mode) ?: return null
        // Without an own connection only the ids are known
        return alarmo.namesOf(open).mapIndexed { i, name -> if (name == open[i]) nameFromEntityId(name) else name }
    }

    /** Seconds left of arming or the entry delay; null if there is no countdown. */
    suspend fun countdown(panelId: String): Double? = when (state.value.route) {
        Route.DIRECT -> try {
            alarmo.countdown(panelId)?.remainingSeconds
        } catch (e: HaException) {
            null
        }
        Route.PHONE -> phone.countdown(panelId)
        else -> null
    }

    private companion object {
        const val HEAD_START_MILLIS = 3_000L
        const val POLL_MILLIS = 1_500L
        const val LINGER_MILLIS = 5_000L
    }
}
