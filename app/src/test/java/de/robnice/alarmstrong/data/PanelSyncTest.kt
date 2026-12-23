package de.robnice.alarmstrong.data

import de.robnice.alarmstrong.core.alarmo.FoundPanel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class PanelSyncTest {

    private val master = FoundPanel("p.master", "0")
    private val garage = FoundPanel("p.garage", "g1")
    private val cellar = FoundPanel("p.cellar", "c1")

    private val settings = Settings(
        panels = listOf("p.garage", "p.master"),
        panelNames = mapOf("p.master" to "Home"),
        panelIcons = mapOf("p.master" to "HOUSE"),
        knownPanels = mapOf("p.master" to "0", "p.garage" to "g1")
    )

    /** Applying the same panels again must change nothing, or the settings would be written forever. */
    private fun Settings.sync(vararg found: FoundPanel): Settings {
        val once = withFound(found.toList())
        assertEquals(once, once.withFound(found.toList()))
        return once
    }

    @Test
    fun `nothing changes with the same panels or none`() {
        assertEquals(settings, settings.sync(master, garage))
        assertSame(settings, settings.withFound(emptyList()))
    }

    @Test
    fun `a renamed panel keeps place, name and icon`() {
        val after = settings.sync(FoundPanel("p.house", "0"), garage)
        assertEquals(listOf("p.garage", "p.house"), after.panels)
        assertEquals(mapOf("p.house" to "Home"), after.panelNames)
        assertEquals(mapOf("p.house" to "HOUSE"), after.panelIcons)
        assertEquals(mapOf("p.house" to "0", "p.garage" to "g1"), after.knownPanels)
        assertEquals(emptyMap<String, Int>(), after.hiddenPanels)
    }

    @Test
    fun `two panels can swap their ids`() {
        val after = settings.sync(FoundPanel("p.garage", "0"), FoundPanel("p.master", "g1"))
        assertEquals(listOf("p.master", "p.garage"), after.panels)
        assertEquals(mapOf("p.garage" to "Home"), after.panelNames)
    }

    @Test
    fun `the old entity of a renamed panel is not taken for a new one`() {
        val after = settings.sync(FoundPanel("p.master", null, orphan = true), FoundPanel("p.house", "0"), garage)
        assertEquals(listOf("p.garage", "p.house"), after.panels)
    }

    @Test
    fun `a new panel is chosen, a deselected one stays deselected`() {
        val deselected = settings.copy(panels = listOf("p.master"))
        assertEquals(listOf("p.master", "p.cellar"), deselected.sync(master, garage, cellar).panels)
        // Also when it was renamed
        assertEquals(listOf("p.master"), deselected.sync(master, FoundPanel("p.carport", "g1")).panels)
    }

    @Test
    fun `a missing panel is hidden and comes back in its place`() {
        val without = settings.sync(master)
        assertEquals(listOf("p.master"), without.panels)
        assertEquals(mapOf("p.garage" to 0), without.hiddenPanels)
        assertEquals(settings, without.sync(master, garage))
        // Also under another id
        assertEquals(listOf("p.carport", "p.master"), without.sync(master, FoundPanel("p.carport", "g1")).panels)
    }

    @Test
    fun `without areas the entity ids decide`() {
        val after = settings.sync(FoundPanel("p.master"), FoundPanel("p.garage"))
        assertEquals(settings, after)
        assertEquals(listOf("p.garage", "p.house"), settings.sync(FoundPanel("p.house"), garage).panels)
    }

    @Test
    fun `settings from before 0_8_0`() {
        val old = settings.copy(panels = listOf("p.master"), knownPanels = emptyMap())
        // All there: the other one was deselected
        assertEquals(listOf("p.master"), old.sync(master, garage).panels)
        // The chosen one is missing: take what is there
        assertEquals(listOf("p.house", "p.garage"), old.sync(FoundPanel("p.house", "0"), garage).panels)
        // First setup
        assertEquals(listOf("p.master", "p.garage"), Settings().sync(master, garage).panels)
    }
}
