package de.robnice.alarmstrong.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ConfigTransferTest {

    private val config = SharedConfig(
        haUrl = "https://ha.example:8123",
        haToken = "secret-token",
        panels = listOf("alarm_control_panel.master", "alarm_control_panel.keller"),
        panelNames = mapOf("alarm_control_panel.keller" to "Hobbyraum"),
        panelIcons = mapOf("alarm_control_panel.keller" to "BASEMENT"),
        knownPanels = mapOf("alarm_control_panel.master" to "0", "alarm_control_panel.keller" to "1766350000")
    )

    @Test
    fun `export and import with the right password`() {
        val file = ConfigTransfer.export(config, "correct horse".toCharArray())
        assertFalse("token must not be readable", file.contains("secret-token"))
        assertEquals(config, ConfigTransfer.import(file, "correct horse".toCharArray()))
    }

    @Test(expected = ConfigTransfer.WrongPasswordException::class)
    fun `wrong password is detected`() {
        val file = ConfigTransfer.export(config, "correct horse".toCharArray())
        ConfigTransfer.import(file, "battery staple".toCharArray())
    }

    @Test(expected = ConfigTransfer.InvalidFileException::class)
    fun `other files are rejected`() {
        ConfigTransfer.import("""{"hello":"world"}""", "whatever1".toCharArray())
    }
}
