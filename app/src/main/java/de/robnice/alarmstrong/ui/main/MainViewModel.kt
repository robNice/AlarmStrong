package de.robnice.alarmstrong.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.robnice.alarmstrong.AppContainer
import de.robnice.alarmstrong.alarm.PanelSignal
import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.AlarmState
import de.robnice.alarmstrong.core.alarmo.AlarmoSensor
import de.robnice.alarmstrong.core.alarmo.ArmMode
import de.robnice.alarmstrong.core.alarmo.CodeFormat
import de.robnice.alarmstrong.core.alarmo.Countdown
import de.robnice.alarmstrong.core.alarmo.HistoryEntry
import de.robnice.alarmstrong.core.alarmo.awaitArmingEnd
import de.robnice.alarmstrong.core.ha.HaException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What the user wants to do with a panel. */
sealed interface PanelAction {
    val entityId: String

    /** [force]: despite open sensors. */
    data class Arm(override val entityId: String, val mode: ArmMode, val force: Boolean = false) : PanelAction
    data class Disarm(override val entityId: String) : PanelAction
}

/** Code entry for [action]: keypad for digits, text field for [CodeFormat.TEXT]. */
data class CodeRequest(val action: PanelAction, val panelName: String, val format: CodeFormat)

/** Arming failed because of open sensors; [code] is kept only for "Arm anyway" while the dialog is open. */
data class OpenSensors(
    val entityId: String,
    val panelName: String,
    val mode: ArmMode,
    val sensorNames: List<String>,
    val code: String?
)

/** History of a detail page: [entries] null while loading. */
/**
 * A panel was disarmed, but Alarmo's master panel is still triggered (or in its entry delay): Alarmo
 * keeps the master's state while areas differ, until the master itself is disarmed or no area is
 * armed any more. [code] is the code just used, kept only for this question.
 */
data class MasterStillActive(
    val masterId: String,
    val masterName: String,
    val masterState: AlarmState,
    val disarmedName: String,
    val code: String?
)

data class PanelHistory(val entries: List<HistoryEntry>?, val failed: Boolean = false)

sealed interface UserMessage {
    data object InvalidCode : UserMessage
    data object NotAllowed : UserMessage
    data object NotConnected : UserMessage
    data class Failed(val reason: String) : UserMessage
}

class MainViewModel(private val container: AppContainer) : ViewModel() {

    private val alarmo = container.alarmo

    /** Alarmo panels with the user's own names (Settings > Panels). */
    val panels: StateFlow<Map<String, AlarmPanel>> =
        combine(alarmo.panels, container.settings) { panels, settings ->
            val names = settings?.panelNames.orEmpty()
            panels.mapValues { (id, panel) -> names[id]?.let { panel.copy(name = it) } ?: panel }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    private val _codeRequest = MutableStateFlow<CodeRequest?>(null)
    val codeRequest: StateFlow<CodeRequest?> = _codeRequest.asStateFlow()

    private val _openSensors = MutableStateFlow<OpenSensors?>(null)
    val openSensors: StateFlow<OpenSensors?> = _openSensors.asStateFlow()

    /** Entity id of the panel whose command is on its way. */
    private val _masterStillActive = MutableStateFlow<MasterStillActive?>(null)
    val masterStillActive: StateFlow<MasterStillActive?> = _masterStillActive.asStateFlow()

    private val _busy = MutableStateFlow<String?>(null)
    val busy: StateFlow<String?> = _busy.asStateFlow()

    val sensors: StateFlow<Map<String, AlarmoSensor>> = alarmo.sensors
    val panelsLoaded: StateFlow<Boolean> = alarmo.loaded

    private val signaler = container.signaler
    /** Panels the phone signals (entry delay, alarm), with countdown end and whether muted. */
    val signals: StateFlow<Map<String, PanelSignal>> = signaler.signals

    /** Stops the sound on this phone; Alarmo stays as it is. */
    fun muteSignal(panelId: String) = signaler.mute(panelId)
    val sensorsLoaded: StateFlow<Boolean> = alarmo.sensorsLoaded
    /** Entities labelled for the history in Home Assistant. */
    val labelledForHistory: StateFlow<Set<String>> = alarmo.historyEntities

    private val _history = MutableStateFlow<Map<String, PanelHistory>>(emptyMap())
    val history: StateFlow<Map<String, PanelHistory>> = _history.asStateFlow()

    // Entities whose changes belong to the history of a panel (the panel and its labelled sensors)
    private val historyEntities = mutableMapOf<String, Set<String>>()
    // Panels whose history is loaded for the current connection, with the entities it covers;
    // live changes keep it up to date, so it is only loaded again after a reconnect or with other labels
    private val historyLoaded = mutableMapOf<String, Set<String>>()

    private val _messages = MutableSharedFlow<UserMessage>(extraBufferCapacity = 4)
    val messages: SharedFlow<UserMessage> = _messages.asSharedFlow()

    // Last arm command, to offer "Arm anyway" when Alarmo reports open sensors right after it
    private var lastArm: Triple<String, ArmMode, String?>? = null
    // Panel of the last command of this app, until Alarmo is done with it. Alarmo reports failures to
    // everybody, but only who gave the command should see them
    private var ownPanel: String? = null
    private var ownJob: Job? = null

    init {
        viewModelScope.launch {
            // New connection: load the history again (changes while offline are missing)
            container.haClient.session.collect { historyLoaded.clear() }
        }
        viewModelScope.launch {
            // Label removed: take the sensor out at once, also on the pages that are not open
            alarmo.historyEntities.collect { labelled ->
                historyEntities.replaceAll { panelId, entities ->
                    entities.filter { it == panelId || it in labelled }.toSet()
                }
                _history.update { all ->
                    all.mapValues { (panelId, history) ->
                        history.copy(entries = history.entries?.filter { it.entityId == panelId || it.entityId in labelled })
                    }
                }
            }
        }
        viewModelScope.launch {
            alarmo.stateChanges.collect { change ->
                _history.update { all ->
                    all.mapValues { (panelId, history) ->
                        val entries = history.entries
                        if (entries == null || change.entityId !in historyEntities[panelId].orEmpty()) history
                        else history.copy(entries = (listOf(change) + entries).take(HISTORY_LIMIT))
                    }
                }
            }
        }
        viewModelScope.launch {
            alarmo.failedToArm.collect { failure ->
                val own = ownPanel ?: return@collect
                if (failure.entityId != null && failure.entityId != own) return@collect
                val last = lastArm
                when (failure.reason) {
                    "open_sensors" -> {
                        val entityId = failure.entityId ?: last?.first ?: return@collect
                        val matched = last?.takeIf { it.first == entityId } ?: return@collect
                        val names = alarmo.entityNames.value
                        _openSensors.value = OpenSensors(
                            entityId = entityId,
                            panelName = panelName(entityId),
                            mode = matched.second,
                            sensorNames = failure.sensors.map { names[it] ?: it },
                            code = matched.third
                        )
                    }
                    "invalid_code" -> _messages.tryEmit(UserMessage.InvalidCode)
                    "not_allowed" -> _messages.tryEmit(UserMessage.NotAllowed)
                    else -> _messages.tryEmit(UserMessage.Failed(failure.reason))
                }
                lastArm = null
            }
        }
    }

    fun sensorsFor(panelId: String, all: Map<String, AlarmoSensor>): List<AlarmoSensor> =
        alarmo.sensorsFor(panelId, all)

    /** Loads the recent state changes of a panel and its labelled sensors; live changes are added on top. */
    fun loadHistory(panelId: String) {
        val sensorIds = alarmo.sensorsFor(panelId).map { it.entityId }.filter { it in alarmo.historyEntities.value }
        val entities = (listOf(panelId) + sensorIds).toSet()
        if (historyLoaded[panelId] == entities) return
        historyLoaded[panelId] = entities
        historyEntities[panelId] = entities
        if (_history.value[panelId]?.entries == null) {
            _history.update { it + (panelId to PanelHistory(null)) }
        }
        viewModelScope.launch {
            val loaded = try {
                PanelHistory(alarmo.history(panelId, sensorIds, limit = HISTORY_LIMIT))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (historyLoaded[panelId] == entities) historyLoaded.remove(panelId)
                PanelHistory(emptyList(), failed = true)
            }
            // The labels changed meanwhile: another request is on its way or follows with the page
            if (historyEntities[panelId] != entities) return@launch
            _history.update { it + (panelId to loaded) }
        }
    }

    /** Alarmo's countdown while arming or pending, null if none or not available. */
    suspend fun countdown(panelId: String): Countdown? = try {
        alarmo.countdown(panelId)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

    /** Starts an action: asks for the code first if Alarmo needs one. */
    fun request(action: PanelAction) {
        val panel = panels.value[action.entityId] ?: return
        val needsCode = when (action) {
            is PanelAction.Arm -> panel.codeNeededToArm
            is PanelAction.Disarm -> panel.codeNeededToDisarm
        }
        if (needsCode) {
            _codeRequest.value = CodeRequest(action, panel.name, panel.codeFormat)
        } else {
            execute(action, code = null)
        }
    }

    fun submitCode(code: String) {
        val request = _codeRequest.value ?: return
        _codeRequest.value = null
        execute(request.action, code)
    }

    fun cancelCode() {
        _codeRequest.value = null
    }

    fun armAnyway() {
        val open = _openSensors.value ?: return
        _openSensors.value = null
        val action = PanelAction.Arm(open.entityId, open.mode, force = true)
        // Without a code: none is needed, or arming was started in the widget
        if (open.code == null) request(action) else execute(action, open.code)
    }

    /** Arming, started in the widget, failed after the exit delay because of [names]. */
    fun askOpenSensors(panelId: String, mode: ArmMode, names: List<String>) {
        _openSensors.value = OpenSensors(panelId, panelName(panelId), mode, names, code = null)
    }

    fun dismissOpenSensors() {
        _openSensors.value = null
    }

    /**
     * After disarming an area: if the master stays triggered or pending, disarms it too (if the
     * settings say so and the code is known or not needed) or asks whether to.
     */
    private fun checkMaster(disarmedId: String, code: String?) {
        val masterId = alarmo.masterPanelId ?: return
        if (masterId == disarmedId) return
        val alarming = setOf(AlarmState.TRIGGERED, AlarmState.PENDING)
        if (panels.value[masterId]?.state !in alarming) return
        viewModelScope.launch {
            // Alarmo updates the master right after the area: wait for that before asking
            delay(MASTER_SETTLE_MILLIS)
            val master = panels.value[masterId] ?: return@launch
            if (master.state in alarming && panels.value[disarmedId]?.state == AlarmState.DISARMED) {
                _masterStillActive.value = MasterStillActive(
                    masterId = masterId,
                    masterName = master.name,
                    masterState = master.state,
                    disarmedName = panelName(disarmedId),
                    code = code
                )
                val codeKnown = code != null || !master.codeNeededToDisarm
                if (container.settings.value?.autoDisarmMaster == true && codeKnown) disarmMaster()
            }
        }
    }

    fun disarmMaster() {
        val master = _masterStillActive.value ?: return
        _masterStillActive.value = null
        // The same code as just now; if Alarmo wants another one, the keypad asks for it
        if (master.code != null || panels.value[master.masterId]?.codeNeededToDisarm != true) {
            run(master.masterId) { alarmo.disarm(master.masterId, master.code) }
        } else {
            request(PanelAction.Disarm(master.masterId))
        }
    }

    fun dismissMaster() {
        _masterStillActive.value = null
    }

    private fun execute(action: PanelAction, code: String?) {
        ownPanel = action.entityId
        lastArm = null
        ownJob?.cancel()
        ownJob = viewModelScope.launch {
            awaitArmingEnd(panels.map { it[action.entityId] })
            // Alarmo's event can come after the state
            delay(OWN_MILLIS)
            ownPanel = null
            lastArm = null
        }
        when (action) {
            is PanelAction.Arm -> {
                lastArm = Triple(action.entityId, action.mode, code)
                run(action.entityId) {
                    if (action.force) alarmo.forceArm(action.entityId, action.mode, code)
                    else alarmo.arm(action.entityId, action.mode, code)
                }
            }
            is PanelAction.Disarm -> run(action.entityId) {
                alarmo.disarm(action.entityId, code)
                checkMaster(action.entityId, code)
            }
        }
    }

    private fun run(entityId: String, command: suspend () -> Unit) {
        viewModelScope.launch {
            _busy.value = entityId
            try {
                command()
            } catch (e: CancellationException) {
                throw e
            } catch (e: HaException) {
                _messages.tryEmit(
                    when {
                        e.code == HaException.NOT_CONNECTED -> UserMessage.NotConnected
                        e.code.contains("code", ignoreCase = true) ||
                            e.message.orEmpty().contains("code", ignoreCase = true) -> UserMessage.InvalidCode
                        else -> UserMessage.Failed(e.message ?: e.code)
                    }
                )
            } finally {
                _busy.value = null
            }
        }
    }

    private fun panelName(entityId: String): String = container.panelName(entityId)

    private companion object {
        const val MASTER_SETTLE_MILLIS = 1_500L
        const val OWN_MILLIS = 2_000L
        const val HISTORY_LIMIT = 30
    }
}
