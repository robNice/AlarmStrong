package de.robnice.alarmstrong.core

/**
 * Brings a Home Assistant address into one form (taken over from HomeShopList):
 * trimmed, lower-case scheme, https:// when no scheme is given, exactly one trailing slash.
 * An empty input stays empty.
 */
fun normalizeHaUrl(input: String): String {
    val url = input.trim()
    if (url.isBlank()) return ""

    val normalized = when {
        url.startsWith("https://", ignoreCase = true) -> "https://" + url.substringAfter("://")
        url.startsWith("http://", ignoreCase = true) -> "http://" + url.substringAfter("://")
        else -> "https://$url"
    }

    return normalized.trimEnd('/') + "/"
}

/** WebSocket address of the Home Assistant API: http:// -> ws://, otherwise wss://. */
fun haWebSocketUrl(baseUrl: String): String {
    val cleaned = normalizeHaUrl(baseUrl)
    val scheme = if (cleaned.startsWith("http://")) "ws://" else "wss://"
    return scheme + cleaned.substringAfter("://") + "api/websocket"
}
