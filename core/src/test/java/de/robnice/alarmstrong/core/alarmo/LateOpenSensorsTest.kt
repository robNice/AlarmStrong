package de.robnice.alarmstrong.core.alarmo

import de.robnice.alarmstrong.core.WatchProtocol
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LateOpenSensorsTest {
    private val door = listOf("binary_sensor.door")

    private fun panel(state: AlarmState, open: List<String> = emptyList()) = AlarmPanel(
        "alarm_control_panel.house", "House", state, ArmMode.entries, CodeFormat.NONE, false, null, open, emptyList(), null
    )

    /** What is reported when arming "away" passes through [states]. */
    private fun after(vararg states: AlarmPanel): List<String>? = runBlocking {
        val panel = MutableStateFlow<AlarmPanel?>(panel(AlarmState.ARMING))
        val result = async(start = CoroutineStart.UNDISPATCHED) { lateOpenSensors(panel, ArmMode.AWAY) }
        states.forEach {
            panel.value = it
            repeat(3) { yield() }
        }
        result.await()
    }

    @Test
    fun `open sensors after the exit delay are reported`() {
        assertEquals(door, after(panel(AlarmState.DISARMED, door)))
        // Switching from another mode goes back to that one
        assertEquals(door, after(panel(AlarmState.ARMED_HOME, door)))
        // The sensors can come after the state, and the connection can be lost in between
        assertEquals(door, after(panel(AlarmState.UNAVAILABLE), panel(AlarmState.DISARMED), panel(AlarmState.DISARMED, door)))
    }

    @Test
    fun `armed or disarmed by somebody is no failure`() {
        assertNull(after(panel(AlarmState.ARMED_AWAY, door)))
        assertNull(after(panel(AlarmState.DISARMED)))
        assertNull(after(panel(AlarmState.TRIGGERED, door)))
    }

    @Test
    fun `the watch gets the open sensors from the phone`() {
        val panels = listOf(panel(AlarmState.DISARMED, door))
        assertEquals(panels, WatchProtocol.decodePanels(WatchProtocol.encodePanels(panels)))
    }
}
