package de.robnice.alarmstrong.wear.ui

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.AlarmState
import de.robnice.alarmstrong.core.alarmo.ArmMode
import de.robnice.alarmstrong.core.alarmo.CommandResult
import de.robnice.alarmstrong.core.alarmo.PanelCommand
import de.robnice.alarmstrong.core.ha.HaException
import de.robnice.alarmstrong.wear.R
import de.robnice.alarmstrong.wear.WearContainer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** The code for [command] is needed; [panel] tells its format. */
data class CodeRequest(val command: PanelCommand, val panel: AlarmPanel)

/** [command] failed because of open sensors; it holds the code only while the question is open. */
data class OpenSensors(val command: PanelCommand, val names: List<String>)

data class WearUi(
    /** Panel whose command is on its way. */
    val busy: String? = null,
    val code: CodeRequest? = null,
    val openSensors: OpenSensors? = null,
    @param:StringRes val error: Int? = null,
    /** Panel to show, e.g. the one of an alarm. */
    val show: String? = null
)

class WearViewModel(private val container: WearContainer) : ViewModel() {

    val connection = container.connection.value
    val remote = container.remote.state

    private val _ui = MutableStateFlow(WearUi())
    val ui: StateFlow<WearUi> = _ui.asStateFlow()

    private var errorJob: Job? = null
    private var armingJob: Job? = null

    suspend fun countdown(panelId: String): Double? = container.remote.countdown(panelId)

    fun arm(panel: AlarmPanel, mode: ArmMode) = request(PanelCommand(panel.entityId, mode), panel)

    fun disarm(panel: AlarmPanel) = request(PanelCommand(panel.entityId, null), panel)

    /** From the alarm: the app may only just be connecting. */
    fun disarmWhenReady(panelId: String) {
        _ui.update { it.copy(show = panelId) }
        viewModelScope.launch {
            val panel = withTimeoutOrNull(READY_MILLIS) {
                remote.first { state -> state.usable && state.panels.any { it.entityId == panelId } }
            }?.panels?.first { it.entityId == panelId } ?: return@launch
            if (panel.state != AlarmState.DISARMED) disarm(panel)
        }
    }

    fun shown() = _ui.update { it.copy(show = null) }

    private fun request(command: PanelCommand, panel: AlarmPanel) {
        val needsCode = if (command.mode == null) panel.codeNeededToDisarm else panel.codeNeededToArm
        if (needsCode) _ui.update { it.copy(code = CodeRequest(command, panel)) } else run(command)
    }

    fun submitCode(code: String) {
        val request = _ui.value.code ?: return
        _ui.update { it.copy(code = null) }
        run(request.command.copy(code = code))
    }

    fun armAnyway() {
        val open = _ui.value.openSensors ?: return
        _ui.update { it.copy(openSensors = null) }
        run(open.command.copy(force = true))
    }

    fun dismiss() = _ui.update { it.copy(code = null, openSensors = null) }

    private fun run(command: PanelCommand) {
        if (_ui.value.busy != null) return
        errorJob?.cancel()
        armingJob?.cancel()
        _ui.update { it.copy(busy = command.panelId, error = null) }
        viewModelScope.launch {
            val result = container.remote.execute(command)
            _ui.update { it.copy(busy = null) }
            when (result) {
                CommandResult.Done -> if (command.mode != null && !command.force) followArming(command, command.mode!!)
                is CommandResult.OpenSensors -> _ui.update { it.copy(openSensors = OpenSensors(command, result.names)) }
                is CommandResult.Failed -> showError(
                    when (result.reason) {
                        CommandResult.INVALID_CODE -> R.string.error_invalid_code
                        CommandResult.NOT_ALLOWED -> R.string.error_not_allowed
                        HaException.NOT_CONNECTED -> R.string.error_not_connected
                        CommandResult.NO_ANSWER, HaException.TIMEOUT -> R.string.error_no_answer
                        else -> R.string.error_failed
                    }
                )
            }
        }
    }

    /** It can still fail after the exit delay. */
    private fun followArming(command: PanelCommand, mode: ArmMode) {
        armingJob = viewModelScope.launch {
            val names = container.remote.lateOpenSensors(command.panelId, mode) ?: return@launch
            _ui.update { if (it.code == null) it.copy(openSensors = OpenSensors(command, names)) else it }
        }
    }

    private fun showError(@StringRes text: Int) {
        errorJob = viewModelScope.launch {
            _ui.update { it.copy(error = text) }
            delay(ERROR_MILLIS)
            _ui.update { it.copy(error = null) }
        }
    }

    private companion object {
        const val READY_MILLIS = 20_000L
        const val ERROR_MILLIS = 4_000L
    }
}
