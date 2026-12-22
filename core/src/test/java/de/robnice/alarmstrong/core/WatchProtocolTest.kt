package de.robnice.alarmstrong.core

import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.AlarmState
import de.robnice.alarmstrong.core.alarmo.ArmMode
import de.robnice.alarmstrong.core.alarmo.CodeFormat
import de.robnice.alarmstrong.core.alarmo.CommandResult
import de.robnice.alarmstrong.core.alarmo.PanelCommand
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class WatchProtocolTest {

    @Test
    fun `panels survive the way to the watch`() {
        val panels = listOf(
            AlarmPanel(
                "alarm_control_panel.house", "Haus", AlarmState.ARMING, listOf(ArmMode.HOME, ArmMode.NIGHT, ArmMode.CUSTOM_BYPASS),
                CodeFormat.NUMBER, true, ArmMode.NIGHT, emptyList(), emptyList(), null
            ),
            AlarmPanel(
                "alarm_control_panel.garage", "Garage", AlarmState.DISARMED, listOf(ArmMode.AWAY),
                CodeFormat.NONE, false, null, emptyList(), emptyList(), null
            )
        )
        assertEquals(panels, WatchProtocol.decodePanels(WatchProtocol.encodePanels(panels)))
    }

    @Test
    fun `signals survive the way to the watch`() {
        val signals = listOf(
            WatchSignal("a", "Haus", alarm = false, endMillis = 1_800_000_000_000, muted = false),
            WatchSignal("b", "Garage", alarm = true, endMillis = null, muted = true)
        )
        assertEquals(signals, WatchProtocol.decodeSignals(WatchProtocol.encodeSignals(signals)))
        assertEquals(emptyList<WatchSignal>(), WatchProtocol.decodeSignals("nonsense"))
        assertEquals(emptyList<WatchSignal>(), WatchProtocol.decodeSignals(null))
    }

    @Test
    fun `commands survive the way to the phone`() {
        listOf(
            PanelCommand("a", null, "1234"),
            PanelCommand("a", ArmMode.VACATION, null, force = true)
        ).forEach { assertEquals(it, WatchProtocol.decodeCommand(WatchProtocol.encodeCommand(it))) }
    }

    @Test
    fun `a broken command never becomes a disarm`() {
        assertNull(WatchProtocol.decodeCommand("""{"panel":"a","force":false}"""))
        assertNull(WatchProtocol.decodeCommand("""{"panel":"a","mode":"PARTY","force":false}"""))
        assertNull(WatchProtocol.decodeCommand(""))
    }

    @Test
    fun `results survive the way to the watch`() {
        listOf(
            CommandResult.Done,
            CommandResult.OpenSensors(listOf("Haustür", "Fenster")),
            CommandResult.Failed(CommandResult.INVALID_CODE)
        ).forEach { assertEquals(it, WatchProtocol.decodeResult(WatchProtocol.encodeResult(it))) }
        assertEquals(CommandResult.Failed(CommandResult.NO_ANSWER), WatchProtocol.decodeResult(null))
    }

    @Test
    fun `the code is not part of the text form`() {
        assertFalse(PanelCommand("a", null, "4711").toString().contains("4711"))
    }
}
