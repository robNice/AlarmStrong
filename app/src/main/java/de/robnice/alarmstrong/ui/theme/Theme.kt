package de.robnice.alarmstrong.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import android.os.Build

/** Theme setting in "Display": follow the system, or always light / dark. */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

// Fallback colors from the logo, used where Material You is not available (Android 10 and 11)
private val BrandBlue = Color(0xFF001A68)
private val BrandGold = Color(0xFFFDC203)

private val LightColors = lightColorScheme(primary = BrandBlue, secondary = BrandGold)
private val DarkColors = darkColorScheme(primary = Color(0xFFB6C4FF), secondary = BrandGold)

/** Fixed colors of the alarm states; they do not follow Material You. */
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
    val colors = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val context = LocalContext.current
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (dark) DarkColors else LightColors
    }
    MaterialTheme(colorScheme = colors, content = content)
}
