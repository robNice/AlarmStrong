package de.robnice.alarmstrong.data

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** The part of the settings that is shared with others: connection and panel choice. */
data class SharedConfig(
    val haUrl: String,
    val haToken: String,
    val panels: List<String>,
    val panelNames: Map<String, String> = emptyMap(),
    val panelIcons: Map<String, String> = emptyMap(),
    /** Seen panels with their Alarmo area, to recognize them on import even if they were renamed since. */
    val knownPanels: Map<String, String> = emptyMap()
)

/**
 * Password-protected export file of a [SharedConfig].
 *
 * The file is JSON: format marker, PBKDF2 parameters, and the settings encrypted with AES-256-GCM.
 * The token is in it, so the file must only go to people who may control the alarm system.
 */
object ConfigTransfer {

    class WrongPasswordException : Exception()
    class InvalidFileException(cause: Throwable? = null) : Exception(cause)

    const val MIN_PASSWORD_LENGTH = 8
    const val MIME_TYPE = "application/json"

    private const val APP = "alarmstrong"
    private const val FORMAT = 1
    private const val KDF = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 200_000
    private const val KEY_BITS = 256
    private const val GCM_TAG_BITS = 128

    fun export(config: SharedConfig, password: CharArray): String {
        val random = SecureRandom()
        val salt = ByteArray(16).also(random::nextBytes)
        val iv = ByteArray(12).also(random::nextBytes)
        val payload = JSONObject()
            .put("ha_url", config.haUrl)
            .put("ha_token", config.haToken)
            .put("panels", JSONArray(config.panels))
            .put("panel_names", JSONObject(config.panelNames as Map<*, *>))
            .put("panel_icons", JSONObject(config.panelIcons as Map<*, *>))
            .put("known_panels", JSONObject(config.knownPanels as Map<*, *>))
            .toString()
            .toByteArray(Charsets.UTF_8)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, deriveKey(password, salt, ITERATIONS), GCMParameterSpec(GCM_TAG_BITS, iv))
        val encrypted = cipher.doFinal(payload)
        return JSONObject()
            .put("app", APP)
            .put("format", FORMAT)
            .put("kdf", KDF)
            .put("iterations", ITERATIONS)
            .put("salt", base64(salt))
            .put("iv", base64(iv))
            .put("data", base64(encrypted))
            .toString(2)
            .replace("\\/", "/") // org.json escapes "/"; Base64 is easier to read without
    }

    /** @throws WrongPasswordException if the password does not fit, [InvalidFileException] for other files. */
    fun import(text: String, password: CharArray): SharedConfig {
        val file = try {
            JSONObject(text)
        } catch (e: JSONException) {
            throw InvalidFileException(e)
        }
        if (file.optString("app") != APP || file.optInt("format") != FORMAT || file.optString("kdf") != KDF) {
            throw InvalidFileException()
        }
        val plain = try {
            val salt = unbase64(file.getString("salt"))
            val iv = unbase64(file.getString("iv"))
            val iterations = file.getInt("iterations").coerceIn(10_000, 10_000_000)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, deriveKey(password, salt, iterations), GCMParameterSpec(GCM_TAG_BITS, iv))
            cipher.doFinal(unbase64(file.getString("data")))
        } catch (e: AEADBadTagException) {
            throw WrongPasswordException()
        } catch (e: JSONException) {
            throw InvalidFileException(e)
        } catch (e: IllegalArgumentException) {
            throw InvalidFileException(e)
        }
        return try {
            val json = JSONObject(String(plain, Charsets.UTF_8))
            val panels = json.optJSONArray("panels") ?: JSONArray()
            val names = json.optJSONObject("panel_names") ?: JSONObject()
            // Missing in files of versions before 0.4.0
            val icons = json.optJSONObject("panel_icons") ?: JSONObject()
            // Missing in files of versions before 0.8.0
            val known = json.optJSONObject("known_panels") ?: JSONObject()
            SharedConfig(
                haUrl = json.getString("ha_url"),
                haToken = json.getString("ha_token"),
                panels = (0 until panels.length()).map { panels.getString(it) },
                panelNames = names.keys().asSequence().associateWith { names.getString(it) },
                panelIcons = icons.keys().asSequence().associateWith { icons.getString(it) },
                knownPanels = known.keys().asSequence().associateWith { known.getString(it) }
            )
        } catch (e: JSONException) {
            throw InvalidFileException(e)
        }
    }

    private fun deriveKey(password: CharArray, salt: ByteArray, iterations: Int): SecretKeySpec {
        val spec = PBEKeySpec(password, salt, iterations, KEY_BITS)
        try {
            val bytes = SecretKeyFactory.getInstance(KDF).generateSecret(spec).encoded
            return SecretKeySpec(bytes, "AES")
        } finally {
            spec.clearPassword()
        }
    }

    private fun base64(bytes: ByteArray) = Base64.getEncoder().encodeToString(bytes)
    private fun unbase64(text: String) = Base64.getDecoder().decode(text)
}
