package de.robnice.alarmstrong.wear.data

import android.content.Context
import androidx.core.content.edit
import de.robnice.alarmstrong.core.SecretCipher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

/** What the phone was set up with: the Home Assistant connection and the chosen panels. */
data class Connection(
    val haUrl: String,
    val haToken: String,
    /** Entity ids in the order the phone shows them. */
    val panels: List<String>,
    /** Own names of panels; panels without one keep their Home Assistant name. */
    val panelNames: Map<String, String>
) {
    val isComplete: Boolean get() = haUrl.isNotBlank() && haToken.isNotBlank() && panels.isNotEmpty()

    // The token must not end up in a log
    override fun toString() = "Connection($panels)"
}

/** Keeps the connection on the watch, the token encrypted with a key of the watch's own Android Keystore. */
class ConnectionStore(context: Context, private val cipher: SecretCipher = SecretCipher()) {

    private val prefs = context.getSharedPreferences("connection", Context.MODE_PRIVATE)
    private val _value = MutableStateFlow(load())
    /** Null if the phone has not sent one, or is not set up itself. */
    val value: StateFlow<Connection?> = _value.asStateFlow()

    @Synchronized
    fun save(connection: Connection) {
        val complete = connection.takeIf { it.isComplete } ?: return clear()
        if (complete == _value.value) return
        prefs.edit {
            putString(URL, complete.haUrl)
            putString(TOKEN, cipher.encrypt(complete.haToken))
            putString(PANELS, complete.panels.joinToString(SEPARATOR))
            putString(NAMES, JSONObject(complete.panelNames as Map<*, *>).toString())
        }
        _value.value = complete
    }

    @Synchronized
    fun clear() {
        prefs.edit { clear() }
        _value.value = null
    }

    private fun load(): Connection? {
        val token = prefs.getString(TOKEN, null)?.let(cipher::decrypt) ?: return null
        return Connection(
            haUrl = prefs.getString(URL, null).orEmpty(),
            haToken = token,
            panels = prefs.getString(PANELS, null)?.split(SEPARATOR)?.filter(String::isNotBlank).orEmpty(),
            panelNames = parseNames(prefs.getString(NAMES, null))
        ).takeIf { it.isComplete }
    }

    companion object {
        private const val URL = "ha_url"
        private const val TOKEN = "ha_token_encrypted"
        private const val PANELS = "panels"
        private const val NAMES = "panel_names"
        private const val SEPARATOR = "\n"

        fun parseNames(json: String?): Map<String, String> = runCatching {
            val names = JSONObject(json.orEmpty())
            names.keys().asSequence().associateWith { names.getString(it) }
        }.getOrDefault(emptyMap())
    }
}
