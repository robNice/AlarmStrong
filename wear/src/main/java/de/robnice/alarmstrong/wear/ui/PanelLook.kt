package de.robnice.alarmstrong.wear.ui

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import de.robnice.alarmstrong.core.alarmo.AlarmState
import de.robnice.alarmstrong.core.alarmo.ArmMode
import de.robnice.alarmstrong.wear.R
import kotlinx.coroutines.delay

/** The same fixed colors as on the phone. */
object StateColors {
    val Disarmed = Color(0xFF2E7D32)
    val Armed = Color(0xFF1565C0)
    val Delay = Color(0xFFEF6C00)
    val Triggered = Color(0xFFC62828)
}

fun stateColor(state: AlarmState): Color = when {
    state == AlarmState.DISARMED -> StateColors.Disarmed
    state.isArmed -> StateColors.Armed
    state == AlarmState.ARMING || state == AlarmState.PENDING -> StateColors.Delay
    state == AlarmState.TRIGGERED -> StateColors.Triggered
    else -> Color.DarkGray
}

fun stateIcon(state: AlarmState): ImageVector = when {
    state == AlarmState.DISARMED -> Icons.Filled.LockOpen
    state.isArmed -> Icons.Filled.Lock
    state == AlarmState.ARMING || state == AlarmState.PENDING -> Icons.Filled.Timer
    state == AlarmState.TRIGGERED -> Icons.Filled.NotificationsActive
    else -> Icons.Filled.CloudOff
}

@StringRes
fun stateLabel(state: AlarmState): Int = when (state) {
    AlarmState.DISARMED -> R.string.state_disarmed
    AlarmState.ARMING -> R.string.state_arming
    AlarmState.PENDING -> R.string.state_pending
    AlarmState.TRIGGERED -> R.string.state_triggered
    AlarmState.UNAVAILABLE, AlarmState.UNKNOWN -> R.string.state_unavailable
    else -> R.string.state_armed
}

fun modeIcon(mode: ArmMode): ImageVector = when (mode) {
    ArmMode.HOME -> Icons.Filled.Home
    ArmMode.AWAY -> Icons.AutoMirrored.Filled.DirectionsWalk
    ArmMode.NIGHT -> Icons.Filled.Bedtime
    ArmMode.VACATION -> Icons.Filled.Luggage
    ArmMode.CUSTOM_BYPASS -> Icons.Filled.Tune
}

@StringRes
fun modeLabel(mode: ArmMode): Int = when (mode) {
    ArmMode.HOME -> R.string.mode_home
    ArmMode.AWAY -> R.string.mode_away
    ArmMode.NIGHT -> R.string.mode_night
    ArmMode.VACATION -> R.string.mode_vacation
    ArmMode.CUSTOM_BYPASS -> R.string.mode_custom
}

/** Seconds until [endMillis], counting down; null if there is no end. */
@Composable
fun secondsUntil(endMillis: Long?): Long? {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(endMillis) {
        while (endMillis != null) {
            now = System.currentTimeMillis()
            if (now >= endMillis) break
            delay(250)
        }
    }
    return endMillis?.let { ((it - now + 999) / 1000).coerceAtLeast(0) }
}
