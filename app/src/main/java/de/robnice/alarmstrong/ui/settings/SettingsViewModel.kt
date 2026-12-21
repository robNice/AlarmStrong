package de.robnice.alarmstrong.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.robnice.alarmstrong.AppContainer
import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.discoverAlarmoPanels
import de.robnice.alarmstrong.core.ha.HaException
import de.robnice.alarmstrong.core.ha.HaWebSocketClient
import de.robnice.alarmstrong.core.normalizeHaUrl
import de.robnice.alarmstrong.data.Settings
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

    init {
        viewModelScope.launch {
            val stored = container.settings.filterNotNull().first()
            _saved.value = stored
            _draft.value = stored
        }
    }

    fun edit(change: (Settings) -> Settings) {
        val before = _draft.value
        _draft.update(change)
        val after = _draft.value
        if (before.haUrl != after.haUrl || before.haToken != after.haToken) {
            testJob?.cancel()
            _test.value = ConnectionTest.Idle
        }
    }

    fun togglePanel(entityId: String) = edit { s ->
        s.copy(panels = if (entityId in s.panels) s.panels - entityId else s.panels + entityId)
    }

    val hasChanges: Boolean get() = _saved.value != null && _saved.value != _draft.value

    /** Connects with the entered URL and token on a separate connection and lists the Alarmo panels. */
    fun testConnection() {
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
                    HaWebSocketClient.State.Connected -> ConnectionTest.Success(discoverAlarmoPanels(client))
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
        }
    }

    fun save(onDone: () -> Unit) {
        val cleaned = _draft.value.let {
            it.copy(haUrl = normalizeHaUrl(it.haUrl), haToken = it.haToken.trim())
        }
        viewModelScope.launch {
            container.settingsRepository.save(cleaned)
            _saved.value = cleaned
            _draft.value = cleaned
            onDone()
        }
    }

    private companion object {
        const val TEST_TIMEOUT_MILLIS = 15_000L
    }
}
