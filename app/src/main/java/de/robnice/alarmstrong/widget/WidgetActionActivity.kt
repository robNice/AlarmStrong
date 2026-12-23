package de.robnice.alarmstrong.widget

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.robnice.alarmstrong.R
import de.robnice.alarmstrong.container
import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.AlarmState
import de.robnice.alarmstrong.core.alarmo.ArmMode
import de.robnice.alarmstrong.ui.main.CodeEntrySheet
import de.robnice.alarmstrong.ui.main.MainViewModel
import de.robnice.alarmstrong.ui.main.MasterActiveDialog
import de.robnice.alarmstrong.ui.main.OpenSensorsDialog
import de.robnice.alarmstrong.ui.main.PanelAction
import de.robnice.alarmstrong.ui.main.messageText
import de.robnice.alarmstrong.ui.theme.AlarmstrongTheme
import de.robnice.alarmstrong.ui.theme.ThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Does what a widget cannot do itself: asks for the code, has the phone unlocked, names open sensors.
 * Transparent and also over the lock screen; closes as soon as Alarmo has done what was asked.
 */
class WidgetActionActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val panelId = intent.getStringExtra(EXTRA_PANEL)
        val modeName = intent.getStringExtra(EXTRA_MODE)
        val mode = ArmMode.entries.find { it.name == modeName }
        // An unknown mode must not become disarming
        if (panelId == null || (modeName != null && mode == null)) {
            finish()
            return
        }
        val container = container
        container.haClient.reconnectNow()
        setContent {
            val settings by container.settings.collectAsStateWithLifecycle()
            AlarmstrongTheme(themeMode = settings?.themeMode ?: ThemeMode.SYSTEM) {
                Action(viewModel { MainViewModel(container) }, panelId, mode, intent.getStringArrayListExtra(EXTRA_SENSORS).orEmpty())
            }
        }
    }

    @Composable
    private fun Action(viewModel: MainViewModel, panelId: String, mode: ArmMode?, openNames: List<String>) {
        val codeRequest by viewModel.codeRequest.collectAsStateWithLifecycle()
        val openSensors by viewModel.openSensors.collectAsStateWithLifecycle()
        val master by viewModel.masterStillActive.collectAsStateWithLifecycle()
        var requested by rememberSaveable { mutableStateOf(false) }
        var message by remember { mutableStateOf<String?>(null) }

        LaunchedEffect(viewModel) {
            viewModel.messages.collect { message = messageText(this@WidgetActionActivity, it) }
        }
        LaunchedEffect(viewModel) {
            if (requested) return@LaunchedEffect
            val panel = withTimeoutOrNull(CONNECT_MILLIS) {
                viewModel.panelsLoaded.first { it }
                viewModel.panels.mapNotNull { it[panelId] }.first()
            }
            when {
                panel == null -> message = getString(R.string.error_not_connected)
                WidgetRules.isReached(panel, mode) -> finish()
                else -> whenAllowed(panel, mode) {
                    when {
                        mode == null -> viewModel.request(PanelAction.Disarm(panelId))
                        openNames.isNotEmpty() -> viewModel.askOpenSensors(panelId, mode, openNames)
                        else -> viewModel.request(PanelAction.Arm(panelId, mode))
                    }
                    requested = true
                }
            }
        }
        // Nothing left to ask: waits for Alarmo's result
        val waiting = requested && codeRequest == null && openSensors == null && master == null && message == null
        LaunchedEffect(waiting) {
            if (!waiting) return@LaunchedEffect
            val reached = withTimeoutOrNull(ANSWER_MILLIS) {
                viewModel.busy.first { it == null }
                viewModel.panels.first { all -> all[panelId]?.let { WidgetRules.isReached(it, mode) } == true }
            }
            if (reached == null) {
                message = getString(R.string.widget_no_answer)
                return@LaunchedEffect
            }
            if (mode != null) container.widgets.followArming(panelId, mode)
            // The question about the master comes shortly after disarming an area
            val alarming = viewModel.panels.value.any { (id, panel) ->
                id != panelId && (panel.state == AlarmState.TRIGGERED || panel.state == AlarmState.PENDING)
            }
            if (mode == null && alarming) delay(MASTER_MILLIS)
            finish()
        }

        codeRequest?.let { CodeEntrySheet(it, onSubmit = viewModel::submitCode, onDismiss = ::finish) }
        openSensors?.let { OpenSensorsDialog(it, onArmAnyway = viewModel::armAnyway, onDismiss = ::finish) }
        master?.let { MasterActiveDialog(it, onDisarm = viewModel::disarmMaster, onDismiss = ::finish) }
        message?.let { text ->
            AlertDialog(
                onDismissRequest = ::finish,
                text = { Text(text) },
                confirmButton = { TextButton(onClick = ::finish) { Text(stringResource(R.string.action_close)) } }
            )
        }
    }

    /** Runs [action], after unlocking the phone if only that protects it. */
    private fun whenAllowed(panel: AlarmPanel, mode: ArmMode?, action: () -> Unit) {
        val keyguard = getSystemService(KeyguardManager::class.java)
        if (!WidgetRules.needsUnlock(panel, mode) || !keyguard.isKeyguardLocked) {
            action()
            return
        }
        keyguard.requestDismissKeyguard(this, object : KeyguardManager.KeyguardDismissCallback() {
            override fun onDismissSucceeded() = action()
            override fun onDismissCancelled() = finish()
            override fun onDismissError() = finish()
        })
    }

    companion object {
        private const val EXTRA_PANEL = "panel"
        private const val EXTRA_MODE = "mode"
        private const val EXTRA_SENSORS = "sensors"
        private const val CONNECT_MILLIS = 10_000L
        private const val ANSWER_MILLIS = 6_000L
        private const val MASTER_MILLIS = 2_000L

        /** Sets a panel to [mode]; null = disarm. With [openNames] first asks whether to arm despite these sensors. */
        fun intent(context: Context, panelId: String, mode: ArmMode?, openNames: List<String> = emptyList()): Intent =
            Intent(context, WidgetActionActivity::class.java)
                // Makes the pending intents of the buttons differ
                .setData(Uri.fromParts("widget", "$panelId/${mode?.name}", null))
                .putExtra(EXTRA_PANEL, panelId)
                .putExtra(EXTRA_MODE, mode?.name)
                .putStringArrayListExtra(EXTRA_SENSORS, ArrayList(openNames))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    }
}
