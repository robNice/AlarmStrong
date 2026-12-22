package de.robnice.alarmstrong.alarm

import android.app.KeyguardManager
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.robnice.alarmstrong.R
import de.robnice.alarmstrong.container
import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.ha.HaWebSocketClient
import de.robnice.alarmstrong.ui.main.CodeEntrySheet
import de.robnice.alarmstrong.ui.main.MainViewModel
import de.robnice.alarmstrong.ui.main.MasterActiveDialog
import de.robnice.alarmstrong.ui.main.PanelAction
import de.robnice.alarmstrong.ui.main.formatSeconds
import de.robnice.alarmstrong.ui.main.messageText
import de.robnice.alarmstrong.ui.main.rememberRemainingSeconds
import de.robnice.alarmstrong.ui.main.stateColor
import de.robnice.alarmstrong.ui.main.stateLabel
import de.robnice.alarmstrong.ui.theme.AlarmstrongTheme
import de.robnice.alarmstrong.ui.theme.StateColors
import de.robnice.alarmstrong.ui.theme.ThemeMode
import kotlinx.coroutines.delay

/**
 * The alarm or the entry delay over the lock screen: shows which panels are triggered or how long
 * there is left to disarm, stops the sound on this phone and, as a separate action, disarms.
 * An alarm takes over from the entry delay. Closes by itself when nothing is signalled any more.
 */
class AlarmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        enableEdgeToEdge(bars, bars)
        val container = container
        setContent {
            val settings by container.settings.collectAsStateWithLifecycle()
            AlarmstrongTheme(themeMode = settings?.themeMode ?: ThemeMode.SYSTEM) {
                val viewModel: MainViewModel = viewModel { MainViewModel(container) }
                val connection by container.haClient.state.collectAsStateWithLifecycle()
                AlarmScreen(viewModel, connected = connection == HaWebSocketClient.State.Connected)
            }
        }
    }

    @Composable
    private fun AlarmScreen(viewModel: MainViewModel, connected: Boolean) {
        val signals by viewModel.signals.collectAsStateWithLifecycle()
        val panels by viewModel.panels.collectAsStateWithLifecycle()
        val busy by viewModel.busy.collectAsStateWithLifecycle()
        val codeRequest by viewModel.codeRequest.collectAsStateWithLifecycle()
        val masterStillActive by viewModel.masterStillActive.collectAsStateWithLifecycle()
        val alarms = signals.filterValues { it.kind == SignalKind.ALARM }
        val entryDelay = alarms.isEmpty() && signals.isNotEmpty()
        // The alarm is more urgent: no entry delay of another panel next to it
        val shown = if (entryDelay) signals else alarms
        val ringing = shown.values.any { !it.muted }
        // Panel whose entry delay was shown last: its new state is shown when the delay is over
        var delayedPanel by remember { mutableStateOf<String?>(null) }
        LaunchedEffect(shown.keys, entryDelay) {
            if (shown.isNotEmpty()) delayedPanel = if (entryDelay) shown.keys.first() else null
        }
        val stateAfterDelay = delayedPanel?.let { panels[it]?.state }

        // Late enough for the question about the master, which comes shortly after disarming an area
        LaunchedEffect(shown.isEmpty(), masterStillActive == null) {
            if (shown.isEmpty() && masterStillActive == null) {
                delay(CLOSE_DELAY_MILLIS)
                finish()
            }
        }
        LaunchedEffect(ringing || entryDelay) {
            if (ringing || entryDelay) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        val snackbar = remember { SnackbarHostState() }
        LaunchedEffect(viewModel) {
            viewModel.messages.collect { snackbar.showSnackbar(messageText(this@AlarmActivity, it)) }
        }

        val background = when {
            alarms.isNotEmpty() -> StateColors.Triggered
            entryDelay -> StateColors.Delay
            else -> stateAfterDelay?.let(::stateColor) ?: StateColors.Disarmed
        }
        Surface(
            color = background,
            contentColor = Color.White,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.Center) {
                Column(
                    Modifier
                        .widthIn(max = 480.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(painterResource(R.drawable.ic_notification), contentDescription = null, modifier = Modifier.size(112.dp))
                    // One line: a long word like "Eingangsverzögerung" is set smaller instead of being broken
                    val title = MaterialTheme.typography.displaySmall
                    BasicText(
                        stringResource(
                            when {
                                alarms.isNotEmpty() -> R.string.state_triggered
                                entryDelay -> R.string.state_pending
                                else -> stateAfterDelay?.let(::stateLabel) ?: R.string.alarm_screen_over
                            }
                        ),
                        style = title.copy(color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        autoSize = TextAutoSize.StepBased(minFontSize = 16.sp, maxFontSize = title.fontSize)
                    )
                    if (shown.isNotEmpty()) {
                        Text(
                            shown.keys.joinToString(", ") { panels[it]?.name ?: container.panelName(it) },
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center
                        )
                        if (entryDelay) {
                            EntryCountdown(shown, panels, viewModel)
                            Text(stringResource(R.string.entry_delay_text), textAlign = TextAlign.Center)
                        }
                        if (!connected) {
                            Text(stringResource(R.string.error_not_connected), textAlign = TextAlign.Center)
                        }
                        if (ringing) {
                            Button(
                                onClick = { shown.keys.forEach(viewModel::muteSignal) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = background),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)
                            ) {
                                Text(stringResource(if (entryDelay) R.string.entry_delay_mute else R.string.alarm_mute), textAlign = TextAlign.Center)
                            }
                        } else if (!entryDelay) {
                            Text(stringResource(R.string.alarm_screen_muted), textAlign = TextAlign.Center)
                        }
                        shown.keys.forEach { id ->
                            OutlinedButton(
                                onClick = { disarm(viewModel, id) },
                                enabled = connected && busy == null && panels[id] != null,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color.White,
                                    disabledContentColor = Color.White.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                            ) {
                                Text(stringResource(R.string.alarm_screen_disarm, panels[id]?.name ?: container.panelName(id)), textAlign = TextAlign.Center)
                            }
                        }
                    }
                    if (!ringing) {
                        TextButton(onClick = ::finish, colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) {
                            Text(stringResource(R.string.action_close))
                        }
                    }
                }
                SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
            }
        }

        codeRequest?.let { request ->
            CodeEntrySheet(request, onSubmit = viewModel::submitCode, onDismiss = viewModel::cancelCode)
        }
        masterStillActive?.let { master ->
            MasterActiveDialog(master, onDisarm = viewModel::disarmMaster, onDismiss = viewModel::dismissMaster)
        }
    }

    /** Time until the first of the [delays] sets off the alarm; nothing while it is not known. */
    @Composable
    private fun EntryCountdown(delays: Map<String, PanelSignal>, panels: Map<String, AlarmPanel>, viewModel: MainViewModel) {
        val (id, signal) = delays.entries.minBy { it.value.endMillis ?: Long.MAX_VALUE }
        val remaining = panels[id]?.let { rememberRemainingSeconds(it, viewModel::countdown, signal.endMillis) } ?: return
        Text(
            stringResource(R.string.entry_delay_countdown, formatSeconds(remaining)),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }

    /** Without an Alarmo code anyone holding the locked phone could disarm: have it unlocked first. */
    private fun disarm(viewModel: MainViewModel, entityId: String) {
        val action = PanelAction.Disarm(entityId)
        val keyguard = getSystemService(KeyguardManager::class.java)
        val needsCode = viewModel.panels.value[entityId]?.codeNeededToDisarm == true
        if (needsCode || !keyguard.isKeyguardLocked) {
            viewModel.request(action)
            return
        }
        keyguard.requestDismissKeyguard(this, object : KeyguardManager.KeyguardDismissCallback() {
            override fun onDismissSucceeded() = viewModel.request(action)
        })
    }

    private companion object {
        const val CLOSE_DELAY_MILLIS = 3_000L
    }
}
