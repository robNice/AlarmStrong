package de.robnice.alarmstrong.widget

import androidx.compose.ui.graphics.Color
import de.robnice.alarmstrong.ui.theme.DarkColors
import de.robnice.alarmstrong.ui.theme.LightColors
import de.robnice.alarmstrong.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetLookTest {
    private val white = 0xFFFFFFFF.toInt()
    private val black = 0xFF000000.toInt()

    @Test
    fun `is the same after saving`() {
        listOf(WidgetLook(), WidgetLook(ThemeMode.DARK, white, 35, black), WidgetLook(textColor = white)).forEach {
            assertEquals(it, WidgetLook.decode(it.encode()))
        }
    }

    @Test
    fun `unreadable settings give the default look`() {
        listOf(null, "", "x", "{}").forEach { assertEquals(WidgetLook(), WidgetLook.decode(it)) }
        assertEquals(100, WidgetLook.decode("""{"opacity":500}""").cardOpacity)
    }

    @Test
    fun `without own colors the theme decides`() {
        assertEquals(LightColors.onSurface, WidgetLook().palette(dark = false).text)
        assertEquals(DarkColors.surface, WidgetLook().palette(dark = true).card)
    }

    @Test
    fun `the default text is readable on a card with its own color`() {
        assertEquals(DarkColors.onSurface, WidgetLook(cardColor = black).palette(dark = false).text)
        assertEquals(LightColors.onSurface, WidgetLook(cardColor = white).palette(dark = true).text)
    }

    @Test
    fun `opacity applies to the card only`() {
        val palette = WidgetLook(cardColor = black, cardOpacity = 0, textColor = white).palette(dark = false)
        assertEquals(0f, palette.card.alpha)
        assertEquals(Color.White, palette.text)
    }
}
