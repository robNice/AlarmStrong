package de.robnice.alarmstrong.core.alarmo

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Failures of commands for users without admin rights, who do not get Alarmo's event. */
class CommandFailureTest {
    private val door = listOf("binary_sensor.door")

    private fun panel(state: AlarmState, open: List<String> = emptyList(), codeToArm: Boolean = false) = AlarmPanel(
        "alarm_control_panel.house", "House", state, ArmMode.entries, CodeFormat.NUMBER, codeToArm, null, open, emptyList(), null
    )

    private fun failure(sensors: List<String>) = FailedToArm("alarm_control_panel.house", "open_sensors", sensors)

    /** What is reported if the panel passes from [before] through [states] after the command. */
    private fun after(before: AlarmPanel, mode: ArmMode?, code: String?, vararg states: AlarmPanel?): FailedToArm? = runBlocking {
        val panel = MutableStateFlow<AlarmPanel?>(before)
        val result = async(start = CoroutineStart.UNDISPATCHED) { commandFailure(panel, before, mode, code) }
        states.forEach {
            panel.value = it
            repeat(3) { yield() }
        }
        result.await()
    }

    @Test
    fun `open sensors at once and after the exit delay`() {
        val disarmed = panel(AlarmState.DISARMED)
        assertEquals(failure(door), after(disarmed, ArmMode.AWAY, null, panel(AlarmState.DISARMED, door)))
        assertEquals(failure(door), after(disarmed, ArmMode.AWAY, null, panel(AlarmState.ARMING), panel(AlarmState.DISARMED, door)))
        // Changing the mode fails: the old one stays
        assertEquals(failure(door), after(panel(AlarmState.ARMED_HOME), ArmMode.AWAY, null, panel(AlarmState.ARMED_HOME, door)))
        // A second try with the same sensor open changes nothing in the panel
        assertEquals(failure(door), after(panel(AlarmState.DISARMED, door), ArmMode.AWAY, null))
    }

    @Test
    fun `success is no failure`() {
        val disarmed = panel(AlarmState.DISARMED)
        assertNull(after(disarmed, ArmMode.HOME, null, panel(AlarmState.ARMED_HOME)))
        assertNull(after(disarmed, ArmMode.AWAY, null, panel(AlarmState.ARMING), panel(AlarmState.ARMED_AWAY)))
        // Open sensors of an earlier try, or ones that may stay open
        assertNull(after(panel(AlarmState.DISARMED, door), ArmMode.AWAY, null, panel(AlarmState.ARMING, door), panel(AlarmState.ARMED_AWAY, door)))
        assertNull(after(panel(AlarmState.TRIGGERED, door), null, "1234", panel(AlarmState.DISARMED)))
    }

    @Test
    fun `wrong code and forbidden action`() {
        assertEquals("invalid_code", after(panel(AlarmState.TRIGGERED, door), null, "1", null, panel(AlarmState.TRIGGERED, door))?.reason)
        // Alarmo forgets the open sensors if the code is wrong
        assertEquals("invalid_code", after(panel(AlarmState.DISARMED, door, true), ArmMode.AWAY, "1", panel(AlarmState.DISARMED, codeToArm = true))?.reason)
        assertEquals("not_allowed", after(panel(AlarmState.TRIGGERED, door), ArmMode.AWAY, null)?.reason)
    }

    @Test
    fun `nothing is reported if the connection is lost`() {
        assertNull(after(panel(AlarmState.DISARMED), ArmMode.AWAY, null, null))
        assertNull(after(panel(AlarmState.DISARMED), ArmMode.AWAY, null, panel(AlarmState.UNAVAILABLE)))
    }
}
