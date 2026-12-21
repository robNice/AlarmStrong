package de.robnice.alarmstrong.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.robnice.alarmstrong.AppContainer
import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.ArmMode
import de.robnice.alarmstrong.core.alarmo.CodeFormat
import de.robnice.alarmstrong.core.ha.HaException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** What the user wants to do with a panel. */
sealed interface PanelAction {
    val entityId: String

    data class Arm(override val entityId: String, val mode: ArmMode) : PanelAction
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

sealed interface UserMessage {
    data object InvalidCode : UserMessage
    data object NotAllowed : UserMessage
    data object NotConnected : UserMessage
    data class Failed(val reason: String) : UserMessage
}

class MainViewModel(container: AppContainer) : ViewModel() {

    private val alarmo = container.alarmo

    private val _codeRequest = MutableStateFlow<CodeRequest?>(null)
    val codeRequest: StateFlow<CodeRequest?> = _codeRequest.asStateFlow()

    private val _openSensors = MutableStateFlow<OpenSensors?>(null)
    val openSensors: StateFlow<OpenSensors?> = _openSensors.asStateFlow()

    /** Entity id of the panel whose command is on its way. */
    private val _busy = MutableStateFlow<String?>(null)
    val busy: StateFlow<String?> = _busy.asStateFlow()

    private val _messages = MutableSharedFlow<UserMessage>(extraBufferCapacity = 4)
    val messages: SharedFlow<UserMessage> = _messages.asSharedFlow()

    // Last arm command, to offer "Arm anyway" when Alarmo reports open sensors right after it
    private var lastArm: Triple<String, ArmMode, String?>? = null

    init {
        viewModelScope.launch {
            alarmo.failedToArm.collect { failure ->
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

    /** Starts an action: asks for the code first if Alarmo needs one. */
    fun request(action: PanelAction) {
        val panel = alarmo.panels.value[action.entityId] ?: return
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
        run(open.entityId) { alarmo.forceArm(open.entityId, open.mode, open.code) }
    }

    fun dismissOpenSensors() {
        _openSensors.value = null
    }

    private fun execute(action: PanelAction, code: String?) {
        when (action) {
            is PanelAction.Arm -> {
                lastArm = Triple(action.entityId, action.mode, code)
                run(action.entityId) { alarmo.arm(action.entityId, action.mode, code) }
            }
            is PanelAction.Disarm -> run(action.entityId) { alarmo.disarm(action.entityId, code) }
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

    private fun panelName(entityId: String): String =
        alarmo.panels.value[entityId]?.name ?: entityId

    val panels: StateFlow<Map<String, AlarmPanel>> = alarmo.panels
}
