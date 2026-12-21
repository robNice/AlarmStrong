package de.robnice.alarmstrong.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.robnice.alarmstrong.AppContainer
import de.robnice.alarmstrong.R
import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.AlarmState
import de.robnice.alarmstrong.core.ha.HaWebSocketClient
import de.robnice.alarmstrong.ui.theme.StateColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(container: AppContainer, onOpenSettings: () -> Unit) {
    val settings by container.settings.collectAsStateWithLifecycle()
    val connection by container.haClient.state.collectAsStateWithLifecycle()
    val panels by container.alarmo.panels.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.settings_title))
                    }
                }
            )
        }
    ) { padding ->
        val current = settings ?: return@Scaffold
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                !current.isConnectionSet -> Hint(R.string.main_setup_hint, R.string.main_open_settings, onOpenSettings)
                current.panels.isEmpty() -> Hint(R.string.main_no_panels_hint, R.string.main_open_settings, onOpenSettings)
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { ConnectionLine(connection) }
                    items(current.panels, key = { it }) { id -> PanelCard(id, panels[id]) }
                }
            }
        }
    }
}

@Composable
private fun Hint(text: Int, button: Int, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(text), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.size(16.dp))
        Button(onClick = onClick) { Text(stringResource(button)) }
    }
}

@Composable
private fun ConnectionLine(state: HaWebSocketClient.State) {
    val text = when (state) {
        HaWebSocketClient.State.Connected -> return
        HaWebSocketClient.State.Idle, HaWebSocketClient.State.Connecting -> stringResource(R.string.connection_state_connecting)
        HaWebSocketClient.State.AuthFailed -> stringResource(R.string.connection_state_auth_failed)
        is HaWebSocketClient.State.Failed -> stringResource(R.string.connection_state_failed, state.reason)
    }
    Text(text, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun PanelCard(entityId: String, panel: AlarmPanel?) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(panel?.name ?: entityId, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.size(8.dp))
            val state = panel?.state ?: AlarmState.UNKNOWN
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(14.dp)
                        .background(stateColor(state), CircleShape)
                )
                Spacer(Modifier.width(10.dp))
                Text(stringResource(stateLabel(state)), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

fun stateColor(state: AlarmState): Color = when {
    state == AlarmState.DISARMED -> StateColors.Disarmed
    state.isArmed -> StateColors.Armed
    state == AlarmState.ARMING || state == AlarmState.PENDING -> StateColors.Delay
    state == AlarmState.TRIGGERED -> StateColors.Triggered
    else -> Color.Gray
}

fun stateLabel(state: AlarmState): Int = when (state) {
    AlarmState.DISARMED -> R.string.state_disarmed
    AlarmState.ARMED_HOME -> R.string.state_armed_home
    AlarmState.ARMED_AWAY -> R.string.state_armed_away
    AlarmState.ARMED_NIGHT -> R.string.state_armed_night
    AlarmState.ARMED_VACATION -> R.string.state_armed_vacation
    AlarmState.ARMED_CUSTOM_BYPASS -> R.string.state_armed_custom_bypass
    AlarmState.ARMING -> R.string.state_arming
    AlarmState.PENDING -> R.string.state_pending
    AlarmState.TRIGGERED -> R.string.state_triggered
    AlarmState.UNAVAILABLE -> R.string.state_unavailable
    AlarmState.UNKNOWN -> R.string.state_unknown
}
