package de.robnice.alarmstrong.ui.settings

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.robnice.alarmstrong.AppContainer
import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.fetchAlarmo
import de.robnice.alarmstrong.core.ha.HaException
import de.robnice.alarmstrong.core.ha.HaWebSocketClient
import de.robnice.alarmstrong.core.normalizeHaUrl
import de.robnice.alarmstrong.alarm.SignalSound
import de.robnice.alarmstrong.data.ConfigTransfer
import de.robnice.alarmstrong.data.Settings
import de.robnice.alarmstrong.data.SharedConfig
import de.robnice.alarmstrong.data.withFound
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** Result of "Test connection". */
sealed interface ConnectionTest {
    data object Idle : ConnectionTest
    data object Running : ConnectionTest
    data class Success(val panels: List<AlarmPanel>) : ConnectionTest
    data object AuthFailed : ConnectionTest
    data object InvalidUrl : ConnectionTest
    data class Unreachable(val reason: String) : ConnectionTest
}

/** State of export and import in the Share tab. */
sealed interface Transfer {
    data object Idle : Transfer
    data object Working : Transfer
    data object Exported : Transfer
    data object Imported : Transfer
    data object WrongPassword : Transfer
    data object InvalidFile : Transfer
    data class Failed(val reason: String) : Transfer
}

class SettingsViewModel(private val container: AppContainer) : ViewModel() {

    private val _saved = MutableStateFlow<Settings?>(null)
    /** Stored settings when the screen was opened (or last saved). */
    val saved: StateFlow<Settings?> = _saved.asStateFlow()

    private val _draft = MutableStateFlow(Settings())
    val draft: StateFlow<Settings> = _draft.asStateFlow()

    private val _test = MutableStateFlow<ConnectionTest>(ConnectionTest.Idle)
    val test: StateFlow<ConnectionTest> = _test.asStateFlow()

    /** Panels known for the current URL and token: live ones, replaced by the result of a test. */
    val livePanels = container.alarmo.panels

    private var testJob: Job? = null

    private val _checking = MutableStateFlow(false)
    /** "Save" was tapped and the new connection is being checked. */
    val checking: StateFlow<Boolean> = _checking.asStateFlow()

    private val _transfer = MutableStateFlow<Transfer>(Transfer.Idle)
    val transfer: StateFlow<Transfer> = _transfer.asStateFlow()

    /** Forgets the last result (a closed error dialog, a new attempt). */
    fun clearTransfer() {
        _transfer.value = Transfer.Idle
    }

    /** Writes the connection and panel choice shown on screen, encrypted with [password], to [uri]. */
    fun exportConfig(resolver: ContentResolver, uri: Uri, password: CharArray) {
        val config = _draft.value.let {
            // Without the missing ones: they count as new if they are back when the file is imported
            val known = it.knownPanels - it.hiddenPanels.keys
            SharedConfig(normalizeHaUrl(it.haUrl), it.haToken.trim(), it.panels, it.panelNames, it.panelIcons, known)
        }
        viewModelScope.launch {
            _transfer.value = Transfer.Working
            _transfer.value = try {
                withContext(Dispatchers.Default) {
                    val text = ConfigTransfer.export(config, password)
                    resolver.openOutputStream(uri, "wt")?.use { it.write(text.toByteArray(Charsets.UTF_8)) }
                        ?: throw IOException("no output stream")
                }
                Transfer.Exported
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Transfer.Failed(e.message ?: e.javaClass.simpleName)
            } finally {
                password.fill('\u0000')
            }
        }
    }

    /**
     * Reads an exported configuration into the form (not saved yet) and tests the connection.
     * [onImported] runs on success.
     */
    fun importConfig(resolver: ContentResolver, uri: Uri, password: CharArray, onImported: () -> Unit) {
        viewModelScope.launch {
            _transfer.value = Transfer.Working
            try {
                val config = withContext(Dispatchers.Default) {
                    val text = resolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
                        ?: throw IOException("no input stream")
                    ConfigTransfer.import(text, password)
                }
                edit {
                    it.copy(
                        haUrl = config.haUrl,
                        haToken = config.haToken,
                        panels = config.panels,
                        panelNames = config.panelNames,
                        panelIcons = config.panelIcons,
                        knownPanels = config.knownPanels,
                        hiddenPanels = emptyMap()
                    )
                }
                _transfer.value = Transfer.Imported
                onImported()
                testConnection()
            } catch (e: CancellationException) {
                throw e
            } catch (e: ConfigTransfer.WrongPasswordException) {
                _transfer.value = Transfer.WrongPassword
            } catch (e: ConfigTransfer.InvalidFileException) {
                _transfer.value = Transfer.InvalidFile
            } catch (e: Exception) {
                _transfer.value = Transfer.Failed(e.message ?: e.javaClass.simpleName)
            } finally {
                password.fill('\u0000')
            }
        }
    }

    init {
        viewModelScope.launch {
            val stored = container.settings.filterNotNull().first()
            _saved.value = stored
            _draft.value = stored
            // The panels can change while the screen is open
            container.settings.filterNotNull().collect { now ->
                val before = _saved.value
                if (now == before) return@collect
                _saved.value = now
                _draft.update { draft -> if (draft == before) now else draft.withLivePanels() }
            }
        }
    }

    /** Takes over the panels of the running connection, if the draft uses the same one. */
    private fun Settings.withLivePanels(): Settings {
        val found = container.alarmo.found.value ?: return this
        return if (haUrl == found.url && haToken == found.token) withFound(found.panels) else this
    }

    fun edit(change: (Settings) -> Settings) {
        val before = _draft.value
        _draft.update(change)
        val after = _draft.value
        if (before.haUrl != after.haUrl || before.haToken != after.haToken) {
            stopTest()
        }
    }

    /** Also gives up saving, if it was waiting for the test. */
    private fun stopTest() {
        testJob?.cancel()
        _test.value = ConnectionTest.Idle
        _checking.value = false
    }

    fun togglePanel(entityId: String) = edit { s ->
        s.copy(panels = if (entityId in s.panels) s.panels - entityId else s.panels + entityId)
    }

    /** The tab shown last, so the settings open there again. */
    var lastTab: String?
        get() = container.uiPrefs.getString(KEY_LAST_TAB, null)
        set(value) = container.uiPrefs.edit().putString(KEY_LAST_TAB, value).apply()

    /** A watch with Alarmstrong is paired. */
    val watchKnown = container.watchSync.watchKnown

    /** Plays a sound for a few seconds. */
    fun previewSound(sound: SignalSound) = container.signaler.preview(sound)

    /** Moves a chosen panel one place up ([delta] = -1) or down (+1) in the shown order. */
    fun movePanel(entityId: String, delta: Int) = edit { s ->
        val from = s.panels.indexOf(entityId)
        val to = from + delta
        if (from < 0 || to !in s.panels.indices) s
        else s.copy(panels = s.panels.toMutableList().apply { add(to, removeAt(from)) })
    }

    /** Gives a panel its own name; null or blank restores the Home Assistant name. */
    fun renamePanel(entityId: String, name: String?) = edit { s ->
        val cleaned = name?.trim().orEmpty()
        s.copy(panelNames = if (cleaned.isEmpty()) s.panelNames - entityId else s.panelNames + (entityId to cleaned))
    }

    /** Gives a panel an icon (name of a [de.robnice.alarmstrong.ui.PanelIcon]); null removes it. */
    fun setPanelIcon(entityId: String, icon: String?) = edit { s ->
        s.copy(panelIcons = if (icon == null) s.panelIcons - entityId else s.panelIcons + (entityId to icon))
    }

    val hasChanges: Boolean get() = _saved.value != null && _saved.value != _draft.value

    /** Connects with the entered URL and token on a separate connection and lists the Alarmo panels. */
    fun testConnection() = startTest()

    /** [onResult] runs with the result, but not if the test is cancelled. */
    private fun startTest(onResult: (ConnectionTest) -> Unit = {}) {
        val url = normalizeHaUrl(_draft.value.haUrl)
        val token = _draft.value.haToken.trim()
        testJob?.cancel()
        testJob = viewModelScope.launch {
            _test.value = ConnectionTest.Running
            // Child scope of this job: cancelling it in finally does not cancel the test itself
            val scope = CoroutineScope(coroutineContext + SupervisorJob(coroutineContext[Job]))
            val client = HaWebSocketClient(container.httpClient, scope)
            try {
                client.connect(url, token)
                val outcome = withTimeoutOrNull(TEST_TIMEOUT_MILLIS) {
                    client.state.first {
                        it == HaWebSocketClient.State.Connected ||
                            it == HaWebSocketClient.State.AuthFailed ||
                            it is HaWebSocketClient.State.Failed
                    }
                }
                _test.value = when (outcome) {
                    HaWebSocketClient.State.Connected -> {
                        val snapshot = fetchAlarmo(client)
                        // Drops the panels of another server; if none is left, takes all found ones
                        _draft.update { draft ->
                            val synced = draft.withFound(snapshot.found)
                            synced.copy(panels = synced.panels.ifEmpty { snapshot.panels.map { it.entityId } })
                        }
                        ConnectionTest.Success(snapshot.panels)
                    }
                    HaWebSocketClient.State.AuthFailed -> ConnectionTest.AuthFailed
                    is HaWebSocketClient.State.Failed ->
                        if (outcome.reason == HaWebSocketClient.REASON_INVALID_URL) ConnectionTest.InvalidUrl
                        else ConnectionTest.Unreachable(outcome.reason)
                    else -> ConnectionTest.Unreachable("timeout")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _test.value = ConnectionTest.Unreachable((e as? HaException)?.code ?: e.message ?: e.javaClass.simpleName)
            } finally {
                client.disconnect()
                scope.cancel()
            }
            onResult(_test.value)
        }
    }

    private fun Settings.cleaned() = copy(haUrl = normalizeHaUrl(haUrl), haToken = haToken.trim())

    /**
     * Saves the draft. A changed URL or token is tested first; if the connection does not work, nothing is
     * saved and [onRejected] runs, with the reason in [test]. Both fields may be emptied to remove the connection.
     */
    fun save(onDone: () -> Unit, onRejected: () -> Unit) {
        val now = _draft.value.cleaned()
        val changed = now.haUrl != _saved.value?.haUrl || now.haToken != _saved.value?.haToken
        val removed = now.haUrl.isEmpty() && now.haToken.isEmpty()
        // A successful test counts as long as URL and token stay the same, see edit()
        if (!changed || removed || _test.value is ConnectionTest.Success) {
            store(onDone)
            return
        }
        _checking.value = true
        startTest { result ->
            _checking.value = false
            if (result is ConnectionTest.Success) store(onDone) else onRejected()
        }
    }

    /** Stops the check started by [save], so that nothing is saved anymore. */
    fun cancelSave() {
        if (_checking.value) stopTest()
    }

    private fun store(onDone: () -> Unit) {
        val cleaned = _draft.value.cleaned()
        viewModelScope.launch {
            container.settingsRepository.save(cleaned)
            _saved.value = cleaned
            _draft.value = cleaned
            onDone()
        }
    }

    private companion object {
        const val TEST_TIMEOUT_MILLIS = 15_000L
        const val KEY_LAST_TAB = "settings_last_tab"
    }
}
