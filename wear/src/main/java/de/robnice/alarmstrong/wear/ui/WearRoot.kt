package de.robnice.alarmstrong.wear.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.foundation.pager.HorizontalPager
import androidx.wear.compose.foundation.pager.rememberPagerState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.Dialog
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.HorizontalPagerScaffold
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.AlarmState
import de.robnice.alarmstrong.core.alarmo.ArmMode
import de.robnice.alarmstrong.wear.R
import de.robnice.alarmstrong.wear.data.RemoteState
import de.robnice.alarmstrong.wear.data.Route

@Composable
fun WearRoot(viewModel: WearViewModel) {
    val connection by viewModel.connection.collectAsStateWithLifecycle()
    val remote by viewModel.remote.collectAsStateWithLifecycle()
    val ui by viewModel.ui.collectAsStateWithLifecycle()

    AlarmstrongWearTheme {
        AppScaffold {
            when {
                connection == null -> Notice(R.string.setup_hint)
                remote.panels.isNotEmpty() -> Panels(remote, ui, viewModel)
                remote.route == Route.CONNECTING -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(84.dp), strokeWidth = 4.dp)
                    AppIcon(Modifier.size(64.dp))
                }
                remote.usable -> Notice(R.string.panels_missing)
                else -> Notice(routeHint(remote.route) ?: R.string.route_offline)
            }
        }
        // The last request stays visible while the dialog closes
        var code by remember { mutableStateOf<CodeRequest?>(null) }
        ui.code?.let { code = it }
        Dialog(visible = ui.code != null, onDismissRequest = viewModel::dismiss) {
            code?.let { CodeEntry(it, viewModel::submitCode) }
        }
        var open by remember { mutableStateOf<OpenSensors?>(null) }
        ui.openSensors?.let { open = it }
        Dialog(visible = ui.openSensors != null, onDismissRequest = viewModel::dismiss) {
            open?.let { OpenSensorsQuestion(it, viewModel::armAnyway, viewModel::dismiss) }
        }
    }
}

private fun routeHint(route: Route): Int? = when (route) {
    Route.CONNECTING -> R.string.route_connecting
    Route.DIRECT -> null
    Route.PHONE -> R.string.route_phone
    Route.OFFLINE -> R.string.route_offline
    Route.AUTH_FAILED -> R.string.route_auth_failed
}

/** One page per panel. */
@Composable
private fun Panels(remote: RemoteState, ui: WearUi, viewModel: WearViewModel) {
    val ids = remote.panels.map { it.entityId }
    var current by rememberSaveable { mutableStateOf<String?>(null) }
    // Starts anew when the panels change: the page indicator crashes if the last page is shown and goes away
    key(ids) {
        val pager = rememberPagerState(initialPage = ids.indexOf(current).coerceAtLeast(0)) { ids.size }
        LaunchedEffect(ui.show) {
            val index = ids.indexOf(ui.show)
            if (index >= 0) {
                pager.scrollToPage(index)
                viewModel.shown()
            }
        }
        LaunchedEffect(pager) {
            snapshotFlow { pager.currentPage }.collect { current = ids.getOrNull(it) }
        }
        if (ids.size == 1) {
            PanelPage(remote.panels.first(), remote, ui, viewModel)
        } else {
            HorizontalPagerScaffold(pagerState = pager) {
                HorizontalPager(state = pager) { page ->
                    remote.panels.getOrNull(page)?.let { PanelPage(it, remote, ui, viewModel) }
                }
            }
        }
    }
}

@Composable
private fun PanelPage(panel: AlarmPanel, remote: RemoteState, ui: WearUi, viewModel: WearViewModel) {
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    val enabled = remote.usable && ui.busy == null
    val state = panel.state
    ScreenScaffold(scrollState = listState) { padding ->
        ScalingLazyColumn(
            state = listState,
            // Starts right below the time; centering would leave the upper half of the screen empty
            autoCentering = null,
            contentPadding = PaddingValues(
                start = padding.calculateStartPadding(LayoutDirection.Ltr),
                end = padding.calculateEndPadding(LayoutDirection.Ltr),
                top = 34.dp,
                // Lets the last button scroll up to where the round screen is wide enough
                bottom = 56.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            item { AppTitle() }
            item {
                Text(
                    panel.name, style = MaterialTheme.typography.titleMedium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center
                )
            }
            item { StateCard(panel, remote.usable, busy = ui.busy == panel.entityId, viewModel) }
            val hint = ui.error ?: routeHint(remote.route)
            if (hint != null) item {
                Text(
                    stringResource(hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (ui.error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
            if (state == AlarmState.UNAVAILABLE || state == AlarmState.UNKNOWN) return@ScalingLazyColumn
            if (state != AlarmState.DISARMED) item {
                Button(
                    onClick = { viewModel.disarm(panel) },
                    enabled = enabled,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StateColors.Disarmed, contentColor = Color.White, iconColor = Color.White
                    ),
                    icon = { Icon(Icons.Filled.LockOpen, contentDescription = null) },
                    label = { Text(stringResource(R.string.action_disarm)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            // While arming, in the entry delay and in an alarm Alarmo only accepts disarming
            if (state == AlarmState.DISARMED || state.isArmed) {
                panel.modes.filter { it != ArmMode.fromState(state) }.forEach { mode ->
                    item {
                        FilledTonalButton(
                            onClick = { viewModel.arm(panel, mode) },
                            enabled = enabled,
                            icon = { Icon(modeIcon(mode), contentDescription = null) },
                            label = { Text(stringResource(modeLabel(mode))) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StateCard(panel: AlarmPanel, live: Boolean, busy: Boolean, viewModel: WearViewModel) {
    val counting = panel.state == AlarmState.ARMING || panel.state == AlarmState.PENDING
    var end by remember(panel.entityId, panel.state) { mutableStateOf<Long?>(null) }
    LaunchedEffect(panel.entityId, panel.state, live) {
        if (counting && live) {
            end = viewModel.countdown(panel.entityId)?.let { System.currentTimeMillis() + (it * 1000).toLong() }
        }
    }
    val seconds = secondsUntil(end)
    val mode = ArmMode.fromState(panel.state) ?: panel.armMode.takeIf { panel.state == AlarmState.ARMING }
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            // Without a connection this is only the last known state
            .background(if (live) stateColor(panel.state) else Color.DarkGray, RoundedCornerShape(26.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) {
            if (busy) CircularProgressIndicator(Modifier.size(26.dp), strokeWidth = 3.dp)
            else Icon(stateIcon(panel.state), contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                stringResource(stateLabel(panel.state)), color = Color.White, fontWeight = FontWeight.Bold,
                // Uses the soft hyphens of long words
                style = MaterialTheme.typography.titleMedium.copy(hyphens = Hyphens.Auto)
            )
            val detail = listOfNotNull(
                mode?.let { stringResource(modeLabel(it)) },
                seconds?.let { "%d:%02d".format(it / 60, it % 60) }
            )
            if (detail.isNotEmpty()) {
                Text(detail.joinToString(" · "), color = Color.White, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun Notice(text: Int) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AppIcon(Modifier.size(44.dp))
        Spacer(Modifier.height(6.dp))
        Wordmark(Modifier.height(16.dp))
        Spacer(Modifier.height(8.dp))
        Text(stringResource(text), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun OpenSensorsQuestion(open: OpenSensors, onArm: () -> Unit, onCancel: () -> Unit) {
    val listState = rememberScalingLazyListState()
    ScreenScaffold(scrollState = listState) { padding ->
        ScalingLazyColumn(
            state = listState,
            contentPadding = padding,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            item { ListHeader { Text(stringResource(R.string.open_sensors_title), textAlign = TextAlign.Center) } }
            open.names.forEach { name ->
                item { Text(name, color = StateColors.Delay, textAlign = TextAlign.Center) }
            }
            item {
                Button(
                    onClick = onArm, modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.open_sensors_arm_anyway)) }
                )
            }
            item {
                FilledTonalButton(
                    onClick = onCancel, modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.action_cancel)) }
                )
            }
        }
    }
}
