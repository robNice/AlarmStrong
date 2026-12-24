package de.robnice.alarmstrong.ui.theme

import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color

/** Theme setting in "Display": follow the system, or always light / dark. */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

// Colors of the logo (turquoise on dark blue), like on the watch; they do not follow Material You
internal val LightColors = lightColorScheme(
    primary = Color(0xFF006A6A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2EBE8),
    onPrimaryContainer = Color(0xFF00201F),
    secondary = Color(0xFF4A6363),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCE8E7),
    onSecondaryContainer = Color(0xFF051F1F),
    tertiary = Color(0xFF2F6079),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC6E7FA),
    onTertiaryContainer = Color(0xFF071E2A),
    background = Color(0xFFF5FAFB),
    onBackground = Color(0xFF101D25),
    surface = Color(0xFFF5FAFB),
    onSurface = Color(0xFF101D25),
    surfaceVariant = Color(0xFFD9E4E8),
    onSurfaceVariant = Color(0xFF3F4F57),
    surfaceTint = Color(0xFF006A6A),
    outline = Color(0xFF6D7F87),
    outlineVariant = Color(0xFFBCCAD0),
    inverseSurface = Color(0xFF213A4B),
    inverseOnSurface = Color(0xFFEAF2F5),
    inversePrimary = Color(0xFF00E8D6),
    surfaceBright = Color(0xFFF5FAFB),
    surfaceDim = Color(0xFFD3DDE1),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFEEF5F7),
    surfaceContainer = Color(0xFFE7F0F3),
    surfaceContainerHigh = Color(0xFFE0EAEE),
    surfaceContainerHighest = Color(0xFFD9E4E8)
)
internal val DarkColors = darkColorScheme(
    primary = Color(0xFF00E8D6),
    onPrimary = Color(0xFF003735),
    primaryContainer = Color(0xFF004F4E),
    onPrimaryContainer = Color(0xFFB2EBE8),
    secondary = Color(0xFFB0CCCB),
    onSecondary = Color(0xFF1B3534),
    secondaryContainer = Color(0xFF324B4B),
    onSecondaryContainer = Color(0xFFCCE8E7),
    tertiary = Color(0xFF9CCCE4),
    onTertiary = Color(0xFF07344A),
    tertiaryContainer = Color(0xFF214B61),
    onTertiaryContainer = Color(0xFFC6E7FA),
    background = Color(0xFF0A151E),
    onBackground = Color(0xFFEAF2F5),
    surface = Color(0xFF0A151E),
    onSurface = Color(0xFFEAF2F5),
    surfaceVariant = Color(0xFF213A4B),
    onSurfaceVariant = Color(0xFFB4C6CF),
    surfaceTint = Color(0xFF00E8D6),
    outline = Color(0xFF7F949E),
    outlineVariant = Color(0xFF2F4B5D),
    inverseSurface = Color(0xFFEAF2F5),
    inverseOnSurface = Color(0xFF172B39),
    inversePrimary = Color(0xFF006A6A),
    surfaceBright = Color(0xFF2A4455),
    surfaceDim = Color(0xFF0A151E),
    surfaceContainerLowest = Color(0xFF070F17),
    surfaceContainerLow = Color(0xFF0F1E29),
    surfaceContainer = Color(0xFF172B39),
    surfaceContainerHigh = Color(0xFF1C3342),
    surfaceContainerHighest = Color(0xFF213A4B)
)

/** Fixed colors of the alarm states. */
object StateColors {
    val Disarmed = Color(0xFF2E7D32)
    val Armed = Color(0xFF1565C0)
    val Delay = Color(0xFFEF6C00)
    val Triggered = Color(0xFFC62828)
}

@Composable
fun AlarmstrongTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, content = content)
}

/**
 * Colors the icons of the status and navigation bar for the theme of the app. By default they follow the
 * system: with a different theme in the app they would be light on light or dark on dark.
 */
@Composable
fun ComponentActivity.SystemBarsLikeTheme() {
    val dark = isDarkTheme
    LaunchedEffect(dark) {
        val style = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT) { dark }
        enableEdgeToEdge(style, style)
    }
}
