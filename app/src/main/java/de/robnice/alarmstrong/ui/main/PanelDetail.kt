package de.robnice.alarmstrong.ui.main

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.launch
import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material3.IconButton
import de.robnice.alarmstrong.alarm.PanelSignal
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.GppMaybe
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Window
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.robnice.alarmstrong.R
import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.AlarmState
import de.robnice.alarmstrong.core.alarmo.AlarmoSensor
import de.robnice.alarmstrong.core.alarmo.ArmMode
import de.robnice.alarmstrong.core.alarmo.Countdown
import de.robnice.alarmstrong.core.alarmo.HistoryEntry
import de.robnice.alarmstrong.core.alarmo.SensorType
import de.robnice.alarmstrong.ui.theme.StateColors
import de.robnice.alarmstrong.ui.theme.fadingEdges
import de.robnice.alarmstrong.ui.theme.litState
import de.robnice.alarmstrong.ui.theme.tintedBox
import kotlinx.coroutines.delay

/** Detail page of one panel: state, actions, its sensors and the recent events. */
@Composable
fun PanelDetail(
    panel: AlarmPanel,
    /** null while the sensors are loading. */
    sensors: List<AlarmoSensor>?,
    history: PanelHistory?,
    signal: PanelSignal?,
    onMute: () -> Unit,
    enabled: Boolean,
    busy: Boolean,
    loadCountdown: suspend (String) -> Countdown?,
    onAction: (PanelAction) -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    // Ticks every 30 s so that "5 minutes ago" stays right
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = System.currentTimeMillis()
        }
    }
    var historyOpen by rememberSaveable(panel.entityId) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val sensorNames = remember(sensors) { sensors.orEmpty().associate { it.entityId to it } }
    val sorted = remember(sensors) {
        sensors.orEmpty().sortedWith(compareBy<AlarmoSensor>({ !it.isActive }, { !it.isUnavailable }, { it.name.lowercase() }))
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().fadingEdges(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            val remaining = rememberRemainingSeconds(panel, loadCountdown, signal?.endMillis)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StateHeader(panel, busy, remaining)
                if (panel.state == AlarmState.PENDING) EntryDelayHint(remaining, signal, onMute)
                if (panel.state == AlarmState.TRIGGERED && signal != null && !signal.muted) MuteAlarmButton(onMute)
            }
        }
        item { Box(Modifier.padding(top = 4.dp)) { ModeToggle(panel, enabled, onAction) } }

        if (sensors == null) {
            item { SectionTitle(stringResource(R.string.detail_sensors)) }
            item { Loading() }
        } else {
            item { SectionTitle(stringResource(R.string.detail_sensors_count, sensors.size)) }
        }
        if (sensors != null && sorted.isEmpty()) {
            item { Muted(stringResource(R.string.detail_no_sensors)) }
        }
        items(sorted, key = { "s:" + it.entityId }) { sensor ->
            SensorRow(sensor, bypassed = sensor.entityId in panel.bypassedSensors, now = now)
        }

        // State, toggle and title of the sensors, then the sensors (or one line instead of them)
        val historyIndex = 3 + sorted.size.coerceAtLeast(1)
        item {
            HistoryTitle(history?.entries?.size, historyOpen) {
                historyOpen = !historyOpen
                // The entries open below the title, which may be at the bottom of the screen
                if (historyOpen) scope.launch { listState.animateScrollToItem(historyIndex) }
            }
        }
        val entries = history?.entries
        if (historyOpen) when {
            entries == null -> item { Loading() }
            history.failed -> item { Muted(stringResource(R.string.detail_history_failed)) }
            entries.isEmpty() -> item { Muted(stringResource(R.string.detail_no_history)) }
            else -> items(entries, key = { "h:" + it.entityId + it.time + it.state }) { entry ->
                HistoryRow(entry, panel, sensorNames)
            }
        }
    }
}

/**
 * Seconds left while arming (exit delay) or pending (entry delay), counting down; null otherwise.
 * [knownEnd] (epoch ms) is used if known, else Alarmo is asked.
 */
@Composable
fun rememberRemainingSeconds(
    panel: AlarmPanel,
    loadCountdown: suspend (String) -> Countdown?,
    knownEnd: Long? = null
): Double? {
    val state = panel.state
    var remaining by remember(panel.entityId, state) { mutableStateOf<Double?>(null) }
    LaunchedEffect(panel.entityId, state, knownEnd) {
        if (state != AlarmState.ARMING && state != AlarmState.PENDING) {
            remaining = null
            return@LaunchedEffect
        }
        val end = knownEnd ?: loadCountdown(panel.entityId)?.let {
            System.currentTimeMillis() + (it.remainingSeconds * 1000).toLong()
        } ?: return@LaunchedEffect
        while (true) {
            val left = (end - System.currentTimeMillis()) / 1000.0
            remaining = left.coerceAtLeast(0.0)
            if (left <= 0) break
            delay(250)
        }
    }
    return remaining
}

@Composable
private fun StateHeader(panel: AlarmPanel, busy: Boolean, remaining: Double?) {
    val state = panel.state
    Surface(
        color = Color.Transparent,
        contentColor = Color.White,
        modifier = Modifier.fillMaxWidth().litState(RoundedCornerShape(24.dp), stateColor(state), 14.dp)
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(stateIcon(state), contentDescription = null, modifier = Modifier.size(48.dp))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                // One line: long words like "Eingangsverzögerung" are set smaller instead of being broken
                val title = MaterialTheme.typography.headlineSmall
                BasicText(
                    stringResource(stateLabel(state)),
                    style = title.copy(color = Color.White, fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    autoSize = TextAutoSize.StepBased(minFontSize = 16.sp, maxFontSize = title.fontSize)
                )
                val target = panel.armMode
                if (state == AlarmState.ARMING && target != null) {
                    Text(
                        stringResource(R.string.detail_target_mode, stringResource(modeLabel(target))),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                if (remaining != null && remaining > 0 && state == AlarmState.ARMING) {
                    Text(
                        stringResource(R.string.detail_countdown, formatSeconds(remaining)),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                panel.changedBy?.let {
                    Text(stringResource(R.string.detail_changed_by, it), style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (busy) CircularProgressIndicator(Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
        }
    }
}

/**
 * Entry delay: someone came in without disarming. Big countdown until the alarm goes off,
 * and a button that stops the warning sound on this phone (Alarmo is not touched).
 */
@Composable
fun EntryDelayHint(remaining: Double?, delay: PanelSignal?, onMute: () -> Unit, compact: Boolean = false) {
    Surface(
        color = StateColors.Triggered,
        contentColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(if (compact) 12.dp else 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Warning, contentDescription = null, modifier = Modifier.size(if (compact) 28.dp else 36.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (remaining != null) stringResource(R.string.entry_delay_countdown, formatSeconds(remaining))
                    else stringResource(R.string.entry_delay_title),
                    style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(stringResource(R.string.entry_delay_text), style = MaterialTheme.typography.bodyMedium)
            }
            if (delay != null && !delay.muted) {
                IconButton(onClick = onMute) {
                    Icon(Icons.AutoMirrored.Filled.VolumeOff, contentDescription = stringResource(R.string.entry_delay_mute))
                }
            }
        }
    }
}

/** While the alarm rings on the phone: stops it here; the alarm at home goes on. */
@Composable
fun MuteAlarmButton(onMute: () -> Unit) {
    OutlinedButton(onClick = onMute, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.AutoMirrored.Filled.VolumeOff, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.alarm_mute))
    }
}

@Composable
private fun SensorRow(sensor: AlarmoSensor, bypassed: Boolean, now: Long) {
    val color = when {
        sensor.isUnavailable -> MaterialTheme.colorScheme.outline
        sensor.isActive && (sensor.type == SensorType.TAMPER || sensor.type == SensorType.ENVIRONMENTAL) -> StateColors.Triggered
        sensor.isActive -> StateColors.Delay
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val stateText = stringResource(sensorStateLabel(sensor.type, sensor.state))
    val since = sensor.lastChanged?.let { relativeTime(it, now) }
    val watched = when {
        sensor.alwaysOn -> stringResource(R.string.sensor_always_on)
        sensor.modes.isEmpty() -> stringResource(R.string.sensor_not_watched)
        else -> stringResource(
            R.string.sensor_watched_in,
            sensor.modes.mapNotNull { ArmMode.fromState(it) }.map { stringResource(modeLabel(it)) }.joinToString(", ")
        )
    }
    // Sensors at rest have the color of the app, the others that of their state
    val iconColor = if (sensor.isActive || sensor.isUnavailable) color else MaterialTheme.colorScheme.primary
    Row(
        Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(Modifier.size(52.dp).tintedBox(RoundedCornerShape(16.dp), iconColor), contentAlignment = Alignment.Center) {
            Icon(sensorIcon(sensor.type), contentDescription = null, tint = iconColor, modifier = Modifier.size(26.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(sensor.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                if (since != null) stringResource(R.string.sensor_state_since, stateText, since) else stateText,
                style = MaterialTheme.typography.bodyMedium,
                color = color,
                fontWeight = if (sensor.isActive) FontWeight.SemiBold else null
            )
            Text(watched, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (bypassed) AssistChip(onClick = {}, label = { Text(stringResource(R.string.sensor_bypassed)) })
    }
}

@Composable
private fun HistoryRow(entry: HistoryEntry, panel: AlarmPanel, sensors: Map<String, AlarmoSensor>) {
    val sensor = sensors[entry.entityId]
    val isPanel = entry.entityId == panel.entityId
    val (text, color) = if (isPanel) {
        val state = AlarmState.from(entry.state)
        val label = stringResource(stateLabel(state))
        // Who operated the system, or for an alarm what triggered it
        val cause = when (state) {
            AlarmState.TRIGGERED -> entry.openSensors.joinToString { sensors[it]?.name ?: it }.ifEmpty { null }
            AlarmState.PENDING -> null
            else -> entry.changedBy
        }
        (if (cause != null) stringResource(R.string.history_panel_by, label, cause) else label) to stateColor(state)
    } else {
        val type = sensor?.type ?: SensorType.OTHER
        val active = entry.state in setOf("on", "open", "opening", "unlocked", "detected")
        stringResource(
            R.string.history_sensor,
            sensor?.name ?: entry.entityId,
            stringResource(sensorStateLabel(type, entry.state))
        ) to if (active) StateColors.Delay else MaterialTheme.colorScheme.outline
    }
    ListItem(
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = {
            Icon(
                if (isPanel) stateIcon(AlarmState.from(entry.state)) else Icons.Filled.Circle,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(if (isPanel) 24.dp else 12.dp)
            )
        },
        headlineContent = { Text(text, fontWeight = if (isPanel) FontWeight.SemiBold else null) },
        supportingContent = { Text(absoluteTime(entry.time)) }
    )
}

@Composable
private fun Loading() {
    Row(Modifier.padding(vertical = 8.dp)) { CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp) }
}

@Composable
private fun SectionTitle(text: String) {
    Column(Modifier.padding(top = 16.dp)) {
        HorizontalDivider()
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
        )
    }
}

/** Title of the recent events; a tap opens and closes them. [count] null while loading. */
@Composable
private fun HistoryTitle(count: Int?, open: Boolean, onToggle: () -> Unit) {
    val rotation by animateFloatAsState(if (open) 180f else 0f, label = "arrow")
    val action = stringResource(if (open) R.string.detail_history_hide else R.string.detail_history_show)
    Column(Modifier.padding(top = 16.dp)) {
        HorizontalDivider()
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = action, role = Role.Button, onClick = onToggle)
                .heightIn(min = 56.dp)
        ) {
            Text(
                if (count != null && count > 0) stringResource(R.string.detail_history_count, count)
                else stringResource(R.string.detail_history),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.rotate(rotation)
            )
        }
    }
}

@Composable
private fun Muted(text: String) =
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

fun stateIcon(state: AlarmState): ImageVector = when {
    state == AlarmState.DISARMED -> Icons.Filled.LockOpen
    state.isArmed -> Icons.Filled.Lock
    state == AlarmState.ARMING || state == AlarmState.PENDING -> Icons.Filled.HourglassTop
    state == AlarmState.TRIGGERED -> Icons.Filled.NotificationsActive
    else -> Icons.Filled.Warning
}

private fun sensorIcon(type: SensorType): ImageVector = when (type) {
    SensorType.DOOR -> Icons.Filled.DoorFront
    SensorType.WINDOW -> Icons.Filled.Window
    SensorType.MOTION -> Icons.Filled.DirectionsRun
    SensorType.TAMPER -> Icons.Filled.GppMaybe
    SensorType.ENVIRONMENTAL -> Icons.Filled.LocalFireDepartment
    SensorType.OTHER -> Icons.Filled.Sensors
}

private fun sensorStateLabel(type: SensorType, state: String): Int {
    if (state == "unavailable" || state == "unknown" || state.isEmpty()) return R.string.sensor_unavailable
    val active = state in setOf("on", "open", "opening", "unlocked", "detected")
    return when (type) {
        SensorType.DOOR, SensorType.WINDOW -> if (active) R.string.sensor_open else R.string.sensor_closed
        SensorType.MOTION -> if (active) R.string.sensor_motion else R.string.sensor_no_motion
        SensorType.TAMPER -> if (active) R.string.sensor_tamper else R.string.sensor_ok
        SensorType.ENVIRONMENTAL -> if (active) R.string.sensor_alarm else R.string.sensor_ok
        SensorType.OTHER -> if (active) R.string.sensor_active else R.string.sensor_inactive
    }
}

fun formatSeconds(seconds: Double): String {
    val total = kotlin.math.ceil(seconds).toInt()
    return "%d:%02d".format(total / 60, total % 60)
}

/** "5 minutes ago", starting lower case because it follows the state ("Open · 5 minutes ago"). */
@Composable
private fun relativeTime(time: Long, now: Long): String =
    if (now - time < DateUtils.MINUTE_IN_MILLIS) stringResource(R.string.time_just_now)
    else {
        val locale = LocalLocale.current.platformLocale
        DateUtils.getRelativeTimeSpanString(time, now, DateUtils.MINUTE_IN_MILLIS).toString()
            .replaceFirstChar { it.lowercase(locale) }
    }

@Composable
private fun absoluteTime(time: Long): String {
    val context = LocalContext.current
    val flags = if (DateUtils.isToday(time)) DateUtils.FORMAT_SHOW_TIME
    else DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_ABBREV_MONTH or DateUtils.FORMAT_SHOW_TIME
    return DateUtils.formatDateTime(context, time, flags)
}
