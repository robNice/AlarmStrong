package de.robnice.alarmstrong.core

import org.junit.Assert.assertEquals
import org.junit.Test

class UrlNormalizerTest {
    @Test
    fun `empty input stays empty`() = assertEquals("", normalizeHaUrl("   "))

    @Test
    fun `adds https and one trailing slash`() =
        assertEquals("https://ha.example.com/", normalizeHaUrl(" ha.example.com// "))

    @Test
    fun `keeps http and lower-cases the scheme`() =
        assertEquals("http://192.168.1.10:8123/", normalizeHaUrl("HTTP://192.168.1.10:8123"))

    @Test
    fun `websocket url follows the scheme`() {
        assertEquals("ws://192.168.1.10:8123/api/websocket", haWebSocketUrl("http://192.168.1.10:8123"))
        assertEquals("wss://ha.example.com/api/websocket", haWebSocketUrl("ha.example.com"))
    }
}
