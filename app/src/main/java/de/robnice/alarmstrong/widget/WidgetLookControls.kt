package de.robnice.alarmstrong.widget

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.robnice.alarmstrong.R
import de.robnice.alarmstrong.core.alarmo.ArmMode
import de.robnice.alarmstrong.ui.main.modeIcon
import de.robnice.alarmstrong.ui.theme.StateColors
import de.robnice.alarmstrong.ui.theme.ThemeMode

/** The widget with [look] as it will be, over a picture of a wallpaper that shows how transparent it is. */
@Composable
internal fun WidgetPreview(name: String, look: WidgetLook, modifier: Modifier = Modifier) {
    val dark = when (look.theme) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val palette = look.palette(dark)
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF3B6C8C), Color(0xFFE9B872), Color(0xFF5B3A5E))))
            .padding(16.dp)
            .clearAndSetSemantics {}
    ) {
        Column(
            Modifier.fillMaxWidth().background(palette.card, RoundedCornerShape(24.dp)).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(32.dp).background(StateColors.Disarmed, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_widget_logo), contentDescription = null, tint = Color.White, modifier = Modifier.size(27.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(name, color = palette.text, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(stringResource(R.string.state_disarmed), color = palette.secondary, fontSize = 12.sp, lineHeight = 16.sp, maxLines = 1)
                }
                Box(Modifier.size(76.dp, 13.dp)) {
                    Image(painterResource(R.drawable.wordmark_alarm), contentDescription = null, colorFilter = ColorFilter.tint(palette.text))
                    Image(painterResource(R.drawable.wordmark_strong), contentDescription = null, colorFilter = ColorFilter.tint(palette.accent))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(null, ArmMode.HOME, ArmMode.AWAY, ArmMode.NIGHT).forEach { mode ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(44.dp)
                            .background(if (mode == null) StateColors.Disarmed else palette.button, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            mode?.let(::modeIcon) ?: Icons.Filled.LockOpen,
                            contentDescription = null,
                            tint = if (mode == null) Color.White else palette.text,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

/** The color of the theme (null), one of the usual ones, or an own one by hue, saturation and brightness. */
@Composable
internal fun ColorChoice(selected: Int?, onSelect: (Int?) -> Unit) {
    var own by rememberSaveable { mutableStateOf(selected != null && selected !in Swatches) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = selected == null,
            onClick = { own = false; onSelect(null) },
            label = { Text(stringResource(R.string.widget_color_default)) }
        )
        FilterChip(
            selected = own,
            onClick = { own = true; if (selected == null) onSelect(Swatches.first()) },
            label = { Text(stringResource(R.string.widget_color_own)) }
        )
    }
    FlowRow(Modifier.selectableGroup()) {
        Swatches.forEach { swatch ->
            Swatch(swatch, selected = !own && swatch == selected) { own = false; onSelect(swatch) }
        }
    }
    if (own && selected != null) OwnColor(selected, onSelect)
}

@Composable
private fun Swatch(argb: Int, selected: Boolean, onClick: () -> Unit) {
    val color = Color(argb)
    val description = "#%06X".format(argb and 0xFFFFFF)
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = description }
            .padding(6.dp)
            .background(color, CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = if (color.luminance() > 0.4f) Color.Black else Color.White)
        }
    }
}

@Composable
private fun OwnColor(color: Int, onSelect: (Int) -> Unit) {
    // Kept here: black and gray have no hue of their own, it would jump back to red
    var hsv by remember { mutableStateOf(FloatArray(3).also { AndroidColor.colorToHSV(color, it) }.toList()) }
    val labels = listOf(R.string.widget_color_hue, R.string.widget_color_saturation, R.string.widget_color_brightness)
    Column {
        labels.forEachIndexed { index, id ->
            val label = stringResource(id)
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Slider(
                value = hsv[index],
                onValueChange = { value ->
                    hsv = hsv.toMutableList().also { it[index] = value }
                    onSelect(AndroidColor.HSVToColor(hsv.toFloatArray()))
                },
                valueRange = if (index == 0) 0f..360f else 0f..1f,
                modifier = Modifier.semantics { contentDescription = label }
            )
        }
    }
}

private val Swatches = listOf(
    0xFFFFFFFF, 0xFFD9E4E8, 0xFF6D7F87, 0xFF000000, 0xFF0A151E, 0xFF17364A, 0xFF006A6A, 0xFF00E8D6,
    0xFF2E7D32, 0xFF1565C0, 0xFF6A1B9A, 0xFFC62828, 0xFFEF6C00, 0xFFFFD54F
).map { it.toInt() }
