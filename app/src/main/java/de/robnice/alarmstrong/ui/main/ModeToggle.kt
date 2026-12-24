package de.robnice.alarmstrong.ui.main

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.robnice.alarmstrong.R
import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.AlarmState
import de.robnice.alarmstrong.core.alarmo.ArmMode
import de.robnice.alarmstrong.ui.theme.StateColors
import de.robnice.alarmstrong.ui.theme.litState
import de.robnice.alarmstrong.ui.theme.litTrack

/** [mode] null = disarmed. */
private data class Segment(val mode: ArmMode?, val icon: ImageVector, val label: Int, val description: Int)

/**
 * Switches a panel between disarmed and its arm modes; the highlighted segment is what Alarmo
 * reports, so it only moves once Alarmo has accepted the change. During the entry delay and an
 * alarm there is only one thing to do: a big button to disarm.
 */
@Composable
fun ModeToggle(panel: AlarmPanel, enabled: Boolean, onAction: (PanelAction) -> Unit) {
    val state = panel.state
    if (state == AlarmState.UNAVAILABLE || state == AlarmState.UNKNOWN) return
    if (state == AlarmState.PENDING || state == AlarmState.TRIGGERED) {
        Button(
            onClick = { onAction(PanelAction.Disarm(panel.entityId)) },
            enabled = enabled,
            colors = ButtonDefaults.buttonColors(containerColor = StateColors.Disarmed, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Icon(Icons.Filled.LockOpen, contentDescription = null)
            Text(stringResource(R.string.action_disarm), Modifier.padding(start = 8.dp))
        }
        return
    }

    val segments = listOf(Segment(null, Icons.Filled.LockOpen, R.string.state_disarmed, R.string.state_disarmed)) +
        panel.modes.map { mode ->
            val label = if (mode == ArmMode.CUSTOM_BYPASS) R.string.mode_custom_short else modeLabel(mode)
            Segment(mode, modeIcon(mode), label, modeLabel(mode))
        }
    val activeMode = if (state == AlarmState.ARMING) panel.armMode else ArmMode.fromState(state)
    val selected = when {
        state == AlarmState.DISARMED -> 0
        activeMode == null -> -1
        else -> segments.indexOfFirst { it.mode == activeMode }
    }
    val color by animateColorAsState(stateColor(state), label = "segment color")

    val measurer = rememberTextMeasurer()
    val labels = segments.map { stringResource(it.label) }
    val labelStyle = MaterialTheme.typography.labelMedium.copy(textAlign = TextAlign.Center, letterSpacing = 0.sp)

    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .litTrack(TrackShape)
            .padding(6.dp)
    ) {
        // More than four segments always take two rows, so that the toggle looks the same on every page;
        // four only if a label is too long for one row (language, large font)
        val labelWidth = with(LocalDensity.current) { (maxWidth / segments.size - LabelPadding * 2).toPx() }
        val fits = remember(labels, labelWidth, labelStyle, measurer) {
            val style = labelStyle.copy(fontSize = LabelSize, fontWeight = FontWeight.Bold)
            labels.all { measurer.measure(it, style, maxLines = 1, softWrap = false).size.width <= labelWidth }
        }
        val columns = when {
            segments.size <= 3 || (segments.size == 4 && fits) -> segments.size
            else -> (segments.size + 1) / 2
        }
        val width = maxWidth / columns
        val x by animateDpAsState(width * (selected.coerceAtLeast(0) % columns), label = "segment x")
        val y by animateDpAsState(SegmentHeight * (selected.coerceAtLeast(0) / columns), label = "segment y")
        if (selected >= 0) {
            Box(Modifier.offset(x = x, y = y).size(width, SegmentHeight).litState(SegmentShape, color, 8.dp))
        }
        val line = MaterialTheme.colorScheme.outlineVariant
        Column(Modifier.selectableGroup()) {
            segments.indices.chunked(columns).forEach { row ->
                Row(Modifier.height(SegmentHeight)) {
                    row.forEach { index ->
                        // A line between two segments, but not next to the highlighted one
                        val divided = index != row.last() && index != selected && index + 1 != selected
                        val segment = segments[index]
                        SegmentCell(
                            segment = segment,
                            label = labels[index],
                            style = labelStyle,
                            selected = index == selected,
                            // While arming, Alarmo only accepts disarming
                            enabled = enabled && (segment.mode == null || state != AlarmState.ARMING),
                            modifier = Modifier.width(width).fillMaxHeight().drawBehind {
                                if (!divided) return@drawBehind
                                val end = if (layoutDirection == LayoutDirection.Ltr) size.width else 0f
                                val inset = size.height * 0.18f
                                drawLine(line, Offset(end, inset), Offset(end, size.height - inset), 1.dp.toPx())
                            }
                        ) {
                            onAction(
                                if (segment.mode == null) PanelAction.Disarm(panel.entityId)
                                else PanelAction.Arm(panel.entityId, segment.mode)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentCell(
    segment: Segment,
    label: String,
    style: TextStyle,
    selected: Boolean,
    enabled: Boolean,
    modifier: Modifier,
    onSelect: () -> Unit
) {
    val description = stringResource(segment.description)
    val content by animateColorAsState(
        when {
            selected -> Color.White
            enabled -> MaterialTheme.colorScheme.onSurface
            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        },
        label = "segment content"
    )
    Column(
        modifier = modifier
            .clip(SegmentShape)
            .selectable(selected = selected, enabled = enabled, role = Role.RadioButton) { if (!selected) onSelect() }
            .semantics { contentDescription = description }
            .padding(horizontal = LabelPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(segment.icon, contentDescription = null, tint = content, modifier = Modifier.size(22.dp))
        // Shrinks where even this is too narrow
        BasicText(
            label,
            style = style.copy(color = content, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 7.sp, maxFontSize = LabelSize, stepSize = 0.5.sp),
            modifier = Modifier.clearAndSetSemantics {}
        )
    }
}

private val SegmentHeight = 56.dp
private val LabelPadding = 2.dp
private val LabelSize = 12.sp
private val TrackShape = RoundedCornerShape(22.dp)
private val SegmentShape = RoundedCornerShape(16.dp)
