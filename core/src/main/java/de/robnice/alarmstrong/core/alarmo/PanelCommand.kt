package de.robnice.alarmstrong.core.alarmo

import de.robnice.alarmstrong.core.ha.HaException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.selects.onTimeout
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.withTimeoutOrNull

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
        const val OPEN_SENSORS = "open_sensors"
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
            failure.reason == CommandResult.OPEN_SENSORS -> CommandResult.OpenSensors(namesOf(failure.sensors))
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

/**
 * Waits until arming, just started on this device, is over: Alarmo checks the sensors again after the
 * exit delay. Returns the open ones (entity ids) if it gave up because of them, otherwise null.
 * Told by the panel alone: Alarmo keeps the open sensors there, but clears them when somebody disarms.
 */
suspend fun lateOpenSensors(panel: Flow<AlarmPanel?>, mode: ArmMode): List<String>? {
    val end = awaitArmingEnd(panel) ?: return null
    if (end.state != AlarmState.DISARMED && (!end.state.isArmed || end.state == mode.state)) return null
    return withTimeoutOrNull(SETTLE_MILLIS) { panel.first { it?.openSensors?.isNotEmpty() == true } }?.openSensors
}

/**
 * Why a command that was just sent failed, told by the panel alone; null if it worked. For users who do
 * not get Alarmo's event. [mode]: null = disarm, [before]: the panel before the command.
 */
internal suspend fun commandFailure(panel: Flow<AlarmPanel?>, before: AlarmPanel?, mode: ArmMode?, code: String?): FailedToArm? {
    fun AlarmPanel.reached() = if (mode == null) state == AlarmState.DISARMED else state == mode.state || state == AlarmState.ARMING
    // Alarmo keeps the sensors that prevented arming in the panel. While triggered, they are the ones that caused it
    fun AlarmPanel.blocked() =
        mode != null && (state == AlarmState.DISARMED || state.isArmed) && !reached() && openSensors.isNotEmpty()

    // The same sensors as before are no news: then only the end of the time tells that nothing happens
    val answer = withTimeoutOrNull(REFUSED_MILLIS) {
        panel.first { it != null && (it.reached() || it.blocked() && it.openSensors != before?.openSensors) }
    } ?: panel.first()
    return when {
        answer == null || answer.state == AlarmState.UNAVAILABLE || answer.state == AlarmState.UNKNOWN -> null
        answer.reached() -> {
            val late = if (mode != null && answer.state == AlarmState.ARMING) lateOpenSensors(panel, mode) else null
            late?.let { FailedToArm(answer.entityId, CommandResult.OPEN_SENSORS, it) }
        }
        answer.blocked() -> FailedToArm(answer.entityId, CommandResult.OPEN_SENSORS, answer.openSensors)
        mode == null || (answer.state == AlarmState.DISARMED || answer.state.isArmed) && (code != null || answer.codeNeededToArm) ->
            FailedToArm(answer.entityId, CommandResult.INVALID_CODE, emptyList())
        else -> FailedToArm(answer.entityId, CommandResult.NOT_ALLOWED, emptyList())
    }
}

/** The panel once it is no longer arming; null if it does not start to. */
suspend fun awaitArmingEnd(panel: Flow<AlarmPanel?>): AlarmPanel? {
    withTimeoutOrNull(ANSWER_MILLIS) { panel.first { it?.state == AlarmState.ARMING } } ?: return null
    val passing = setOf(AlarmState.ARMING, AlarmState.UNAVAILABLE, AlarmState.UNKNOWN)
    return panel.first { it != null && it.state !in passing }
}

private const val ANSWER_MILLIS = 5_000L
private const val SETTLE_MILLIS = 2_000L
/** Shorter than [ANSWER_MILLIS]: whoever waits for the answer still hears of it. */
private const val REFUSED_MILLIS = 3_000L
