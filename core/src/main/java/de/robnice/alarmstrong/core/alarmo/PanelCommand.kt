package de.robnice.alarmstrong.core.alarmo

import de.robnice.alarmstrong.core.ha.HaException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.selects.onTimeout
import kotlinx.coroutines.selects.select

/** Sets a panel to [mode]; null = disarm. [force] arms despite open sensors. */
data class PanelCommand(val panelId: String, val mode: ArmMode?, val code: String? = null, val force: Boolean = false) {
    // The code must not end up in a log
    override fun toString() = "PanelCommand($panelId, $mode, force=$force)"
}

sealed interface CommandResult {
    /** Alarmo reported the wanted state (or that it is arming). */
    data object Done : CommandResult
    data class OpenSensors(val names: List<String>) : CommandResult
    /** [reason]: Alarmo's or Home Assistant's error code, or one of the ones below. */
    data class Failed(val reason: String) : CommandResult

    companion object {
        const val INVALID_CODE = "invalid_code"
        const val NOT_ALLOWED = "not_allowed"
        /** The command was sent, but the state did not change in time. */
        const val NO_ANSWER = "no_answer"
    }
}

/**
 * Sends [command] and waits for what Alarmo makes of it. Home Assistant accepts the service call
 * even if Alarmo refuses it, so only the new state or Alarmo's event tells the result.
 */
@OptIn(ExperimentalCoroutinesApi::class)
suspend fun AlarmoRepository.execute(command: PanelCommand): CommandResult = coroutineScope {
    val (panelId, mode, code, force) = command
    // Listens before the command is sent: the event can come before the answer to the call
    val refused = async(start = CoroutineStart.UNDISPATCHED) {
        failedToArm.first { it.entityId == null || it.entityId == panelId }
    }
    val reached = async(start = CoroutineStart.LAZY) {
        panels.first { all ->
            val state = all[panelId]?.state
            if (mode == null) state == AlarmState.DISARMED else state == mode.state || state == AlarmState.ARMING
        }
    }
    try {
        when {
            mode == null -> disarm(panelId, code)
            force -> forceArm(panelId, mode, code)
            else -> arm(panelId, mode, code)
        }
        val failure = select {
            refused.onAwait { it }
            reached.onAwait { null }
            onTimeout(ANSWER_MILLIS) { FailedToArm(panelId, CommandResult.NO_ANSWER, emptyList()) }
        }
        when {
            failure == null -> CommandResult.Done
            failure.reason == "open_sensors" -> CommandResult.OpenSensors(namesOf(failure.sensors))
            else -> CommandResult.Failed(failure.reason)
        }
    } catch (e: HaException) {
        val aboutCode = e.code.contains("code", ignoreCase = true) || e.message.orEmpty().contains("code", ignoreCase = true)
        CommandResult.Failed(if (aboutCode) CommandResult.INVALID_CODE else e.code)
    } finally {
        refused.cancel()
        reached.cancel()
    }
}

private const val ANSWER_MILLIS = 5_000L
