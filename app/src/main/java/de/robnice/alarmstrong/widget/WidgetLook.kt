package de.robnice.alarmstrong.widget

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import de.robnice.alarmstrong.ui.theme.DarkColors
import de.robnice.alarmstrong.ui.theme.LightColors
import de.robnice.alarmstrong.ui.theme.ThemeMode
import org.json.JSONObject

/** Look of one widget. Colors are ARGB without transparency; null = the one of the theme. */
data class WidgetLook(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val cardColor: Int? = null,
    /** Percent; 0 = only text and buttons over the wallpaper. */
    val cardOpacity: Int = 100,
    val textColor: Int? = null
) {
    fun encode(): String = JSONObject()
        .put("theme", theme.name)
        .putOpt("card", cardColor)
        .put("opacity", cardOpacity)
        .putOpt("text", textColor)
        .toString()

    fun palette(dark: Boolean): WidgetPalette {
        val card = cardColor?.let(::Color)
        // On a card with its own color the text has to be readable, whatever the theme is
        val darkCard = if (card != null) card.luminance() < DARK_LUMINANCE else dark
        val scheme = if (darkCard) DarkColors else LightColors
        val text = textColor?.let(::Color) ?: scheme.onSurface
        val ownColors = card != null || textColor != null
        return WidgetPalette(
            card = (card ?: scheme.surface).copy(alpha = cardOpacity / 100f),
            text = text,
            secondary = if (ownColors) text else scheme.onSurfaceVariant,
            // A tint of the text color goes with every card
            button = if (ownColors) text.copy(alpha = BUTTON_ALPHA) else scheme.surfaceContainerHigh,
            accent = if (textColor != null) text else if (darkCard) LogoTurquoise else LogoTurquoiseOnLight
        )
    }

    companion object {
        private const val DARK_LUMINANCE = 0.25f
        private const val BUTTON_ALPHA = 0.14f

        fun decode(text: String?): WidgetLook = runCatching {
            val json = JSONObject(text ?: return WidgetLook())
            WidgetLook(
                theme = ThemeMode.entries.find { it.name == json.optString("theme") } ?: ThemeMode.SYSTEM,
                cardColor = if (json.has("card")) json.getInt("card") else null,
                cardOpacity = json.optInt("opacity", 100).coerceIn(0, 100),
                textColor = if (json.has("text")) json.getInt("text") else null
            )
        }.getOrDefault(WidgetLook())
    }
}

/** The colors a widget is drawn with; the colors of the alarm states are always the same. */
data class WidgetPalette(val card: Color, val text: Color, val secondary: Color, val button: Color, val accent: Color)

/** The second color of the wordmark, as in the title of the app. */
private val LogoTurquoise = Color(0xFF00E8D6)
private val LogoTurquoiseOnLight = Color(0xFF00807A)
