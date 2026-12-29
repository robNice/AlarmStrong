package de.robnice.alarmstrong.ui.main

import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.launch
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import de.robnice.alarmstrong.core.alarmo.ArmMode
import de.robnice.alarmstrong.core.alarmo.Countdown
import de.robnice.alarmstrong.alarm.PanelSignal
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.robnice.alarmstrong.AppContainer
import de.robnice.alarmstrong.R
import de.robnice.alarmstrong.container
import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.AlarmState
import de.robnice.alarmstrong.core.ha.HaWebSocketClient
import de.robnice.alarmstrong.ui.PanelIcon
import de.robnice.alarmstrong.ui.theme.StateColors
import de.robnice.alarmstrong.ui.theme.WaveBackground
import de.robnice.alarmstrong.ui.theme.fadingEdges
import de.robnice.alarmstrong.ui.theme.isDarkTheme
import de.robnice.alarmstrong.ui.theme.litCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(container: AppContainer, viewModel: MainViewModel, onOpenSettings: (openImport: Boolean) -> Unit) {
    val settings by container.settings.collectAsStateWithLifecycle()
    val connection by container.haClient.state.collectAsStateWithLifecycle()
    val panels by viewModel.panels.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val codeRequest by viewModel.codeRequest.collectAsStateWithLifecycle()
    val openSensors by viewModel.openSensors.collectAsStateWithLifecycle()
    val masterStillActive by viewModel.masterStillActive.collectAsStateWithLifecycle()
    val sensors by viewModel.sensors.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val panelsLoaded by viewModel.panelsLoaded.collectAsStateWithLifecycle()
    val sensorsLoaded by viewModel.sensorsLoaded.collectAsStateWithLifecycle()
    val labelledForHistory by viewModel.labelledForHistory.collectAsStateWithLifecycle()
    val signals by viewModel.signals.collectAsStateWithLifecycle()

    // One page per panel; with more than one panel the overview comes first
    val panelIds = settings?.panels.orEmpty()
    val showOverview = panelIds.size > 1
    val pager = rememberPagerState { panelIds.size + if (showOverview) 1 else 0 }
    val scope = rememberCoroutineScope()
    fun panelIdAt(page: Int): String? = panelIds.getOrNull(if (showOverview) page - 1 else page)
    val currentPanelId = panelIdAt(pager.currentPage)
    val connected = connection == HaWebSocketClient.State.Connected

    // History once the sensors are known, so that one request covers the panel and its
    // sensors; again when a label in Home Assistant puts a sensor in or takes it out
    LaunchedEffect(currentPanelId, connected, sensorsLoaded, labelledForHistory) {
        if (currentPanelId != null && connected && sensorsLoaded) viewModel.loadHistory(currentPanelId)
    }

    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbar.showSnackbar(messageText(context, message))
        }
    }

    WaveBackground(Modifier.fillMaxSize())
    Scaffold(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppIcon(Modifier.size(40.dp))
                        Spacer(Modifier.width(12.dp))
                        if (currentPanelId == null) {
                            AppHeader(panelIds.mapNotNull { panels[it]?.state })
                        } else {
                            PanelIcon.of(settings?.panelIcons?.get(currentPanelId))?.let { icon ->
                                Icon(icon.image, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(
                                panelTitle(currentPanelId, panels[currentPanelId]),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { onOpenSettings(false) }) {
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
                !current.isConnectionSet -> Hint(R.string.main_setup_hint, R.string.main_open_settings, { onOpenSettings(false) }) {
                    Spacer(Modifier.size(32.dp))
                    Text(
                        stringResource(R.string.main_import_hint),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = { onOpenSettings(true) }) { Text(stringResource(R.string.main_import)) }
                }
                current.panels.isEmpty() -> Hint(R.string.main_no_panels_hint, R.string.main_open_settings, { onOpenSettings(false) })
                else -> Column(Modifier.fillMaxSize()) {
                    ConnectionLine(connection)
                    HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { page ->
                        val panelId = panelIdAt(page)
                        // A page that was left starts at the top again when it is shown next time
                        val listState = rememberLazyListState()
                        val visible = pager.settledPage == page
                        LaunchedEffect(visible) { if (!visible) listState.scrollToItem(0) }
                        if (panelId == null) {
                            Overview(
                                panelIds = panelIds,
                                panels = panels,
                                icons = current.panelIcons,
                                enabled = connected && busy == null,
                                busy = busy,
                                onAction = viewModel::request,
                                signals = signals,
                                loadCountdown = viewModel::countdown,
                                onMute = viewModel::muteSignal,
                                onOpen = { index -> scope.launch { pager.animateScrollToPage(index + 1) } },
                                listState = listState
                            )
                        } else {
                            val panel = panels[panelId]
                            if (panel == null && panelsLoaded) {
                                Hint(R.string.main_panel_missing, R.string.main_open_settings, { onOpenSettings(false) })
                            } else if (panel == null) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                            } else {
                                PanelDetail(
                                    panel = panel,
                                    sensors = if (sensorsLoaded) viewModel.sensorsFor(panelId, sensors) else null,
                                    history = history[panelId],
                                    signal = signals[panelId],
                                    onMute = { viewModel.muteSignal(panelId) },
                                    enabled = connected && busy == null,
                                    busy = busy == panelId,
                                    loadCountdown = viewModel::countdown,
                                    onAction = viewModel::request,
                                    listState = listState
                                )
                            }
                        }
                    }
                    if (pager.pageCount > 1) {
                        val pages = List(pager.pageCount) { page -> panelIdAt(page).let { PageDot(it, panels[it]) } }
                        PageDots(pages, pager.currentPage) { page ->
                            scope.launch { pager.animateScrollToPage(page) }
                        }
                    }
                }
            }
        }
    }

    codeRequest?.let { request ->
        CodeEntrySheet(request, onSubmit = viewModel::submitCode, onDismiss = viewModel::cancelCode)
    }

    masterStillActive?.let { master ->
        MasterActiveDialog(master, onDisarm = viewModel::disarmMaster, onDismiss = viewModel::dismissMaster)
    }

    openSensors?.let { open ->
        OpenSensorsDialog(open, onArmAnyway = viewModel::armAnyway, onDismiss = viewModel::dismissOpenSensors)
    }
}

/** Names the open sensors that prevent arming and offers to arm anyway. */
@Composable
fun OpenSensorsDialog(open: OpenSensors, onArmAnyway: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.open_sensors_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.open_sensors_message, open.panelName, stringResource(modeLabel(open.mode))))
                open.sensorNames.forEach { Text("• $it", style = MaterialTheme.typography.bodyLarge) }
            }
        },
        confirmButton = {
            TextButton(onClick = onArmAnyway) { Text(stringResource(R.string.open_sensors_arm_anyway)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}

fun messageText(context: Context, message: UserMessage): String = when (message) {
    UserMessage.InvalidCode -> context.getString(R.string.error_invalid_code)
    UserMessage.NotAllowed -> context.getString(R.string.error_not_allowed)
    UserMessage.NotConnected -> context.getString(R.string.error_not_connected)
    is UserMessage.Failed -> context.getString(R.string.error_command_failed, message.reason)
}

/** Asks to disarm Alarmo's master too, which stays triggered after an area was disarmed. */
@Composable
fun MasterActiveDialog(master: MasterStillActive, onDisarm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.master_active_title)) },
        text = {
            Text(
                stringResource(
                    R.string.master_active_message,
                    master.disarmedName,
                    master.masterName,
                    stringResource(stateLabel(master.masterState))
                )
            )
        },
        confirmButton = {
            TextButton(onClick = onDisarm) {
                Text(stringResource(R.string.master_active_disarm, master.masterName))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.master_active_later)) }
        }
    )
}

@Composable
private fun Hint(text: Int, button: Int, onClick: () -> Unit, more: @Composable () -> Unit = {}) {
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
        more()
    }
}

@Composable
private fun Overview(
    panelIds: List<String>,
    panels: Map<String, AlarmPanel>,
    icons: Map<String, String>,
    enabled: Boolean,
    busy: String?,
    onAction: (PanelAction) -> Unit,
    signals: Map<String, PanelSignal>,
    loadCountdown: suspend (String) -> Countdown?,
    onMute: (String) -> Unit,
    onOpen: (Int) -> Unit,
    listState: LazyListState
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().fadingEdges(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        itemsIndexed(panelIds, key = { _, id -> id }) { index, id ->
            PanelCard(
                entityId = id,
                panel = panels[id],
                icon = PanelIcon.of(icons[id]),
                enabled = enabled,
                busy = busy == id,
                onAction = onAction,
                signal = signals[id],
                loadCountdown = loadCountdown,
                onMute = { onMute(id) },
                onOpen = { onOpen(index) }
            )
        }
    }
}

/** A page for the indicator; [panelId] null = overview. */
private data class PageDot(val panelId: String?, val panel: AlarmPanel?)

/**
 * Page indicator; each dot can be tapped to go to its page. The color is the state of the panel, the
 * long shape marks the current page. Panels that need attention stand out on every page.
 */
@Composable
private fun PageDots(pages: List<PageDot>, current: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        pages.forEachIndexed { index, page ->
            val selected = index == current
            val state = page.panel?.state ?: AlarmState.UNAVAILABLE
            val position = stringResource(R.string.page_indicator, index + 1, pages.size)
            val description = if (page.panelId == null) {
                stringResource(R.string.page_overview) + ", " + position
            } else {
                listOf(panelTitle(page.panelId, page.panel), stateText(page.panel, state), position).joinToString()
            }
            Box(
                Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(index) })
                    .semantics { contentDescription = description },
                contentAlignment = Alignment.Center
            ) {
                if (page.panelId == null) {
                    // No color: the panels can be in different states
                    Icon(
                        Icons.Filled.GridView,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (selected) 1f else 0.5f),
                        modifier = Modifier.size(if (selected) 18.dp else 14.dp)
                    )
                } else {
                    val urgent = state == AlarmState.PENDING || state == AlarmState.TRIGGERED
                    val height by animateDpAsState(if (urgent) 12.dp else 8.dp, label = "dot height")
                    val width by animateDpAsState(if (selected) 24.dp else height, label = "dot width")
                    val color by animateColorAsState(stateColor(state), label = "dot color")
                    Box(Modifier.size(width, height).background(color, CircleShape))
                }
            }
        }
    }
}

/** Title of the overview: the app name and what the chosen panels are doing. */
@Composable
private fun AppHeader(states: List<AlarmState>) {
    Column {
        Wordmark(Modifier.height(24.dp))
        val (summary, urgent) = when {
            states.isEmpty() -> null to false
            AlarmState.TRIGGERED in states -> stringResource(R.string.overview_summary_alarm) to true
            AlarmState.PENDING in states -> stringResource(R.string.overview_summary_pending) to true
            states.all { it.isArmed } -> stringResource(R.string.overview_summary_all_armed) to false
            states.none { it.isArmed } -> stringResource(R.string.overview_summary_none_armed) to false
            else -> stringResource(R.string.overview_summary_armed, states.count { it.isArmed }, states.size) to false
        }
        if (summary != null) {
            Text(
                summary,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (urgent) FontWeight.Bold else null,
                color = if (urgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** The wordmark of the logo in two colors that are readable on the light and the dark theme. */
@Composable
private fun Wordmark(modifier: Modifier = Modifier) {
    val name = stringResource(R.string.app_name)
    Box(modifier) {
        Image(
            painterResource(R.drawable.wordmark_alarm),
            contentDescription = name,
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
        )
        Image(
            painterResource(R.drawable.wordmark_strong),
            contentDescription = null,
            colorFilter = ColorFilter.tint(if (isDarkTheme) Color(0xFF00E8D6) else Color(0xFF00807A))
        )
    }
}

/** The launcher icon (background and foreground of the adaptive icon) as a rounded square, on every page. */
@Composable
private fun AppIcon(modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Image(painterResource(R.drawable.ic_launcher_background), contentDescription = null, modifier = Modifier.fillMaxSize())
        // The foreground is drawn on 108 dp of which 72 dp are visible: scale up and let the box cut
        Image(
            painterResource(R.mipmap.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().scale(108f / 72f)
        )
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
    Text(
        text,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

/** The name of a panel, also before its state has arrived. */
@Composable
private fun panelTitle(entityId: String, panel: AlarmPanel?): String =
    panel?.name ?: LocalContext.current.container.panelName(entityId)

@Composable
private fun PanelCard(
    entityId: String,
    panel: AlarmPanel?,
    icon: PanelIcon?,
    enabled: Boolean,
    busy: Boolean,
    onAction: (PanelAction) -> Unit,
    signal: PanelSignal?,
    loadCountdown: suspend (String) -> Countdown?,
    onMute: () -> Unit,
    onOpen: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Card(
        onClick = onOpen,
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent, contentColor = MaterialTheme.colorScheme.onSurface),
        modifier = Modifier.fillMaxWidth().litCard(shape)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Icon(icon.image, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                }
                Text(panelTitle(entityId, panel), style = MaterialTheme.typography.titleLarge)
            }
            val state = panel?.state ?: AlarmState.UNKNOWN
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(14.dp)
                        .background(stateColor(state), CircleShape)
                )
                Spacer(Modifier.width(10.dp))
                Text(stateText(panel, state), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f, fill = false))
                if (state == AlarmState.ARMING && panel != null) {
                    val remaining = rememberRemainingSeconds(panel, loadCountdown)
                    if (remaining != null && remaining > 0) {
                        Text(
                            " · " + formatSeconds(remaining),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (busy) {
                    Spacer(Modifier.width(12.dp))
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                }
            }
            if (panel == null || state == AlarmState.UNAVAILABLE || state == AlarmState.UNKNOWN) return@Column
            if (state == AlarmState.PENDING) {
                val remaining = rememberRemainingSeconds(panel, loadCountdown, signal?.endMillis)
                EntryDelayHint(remaining, signal, onMute, compact = true)
            }
            if (state == AlarmState.TRIGGERED && signal != null && !signal.muted) MuteAlarmButton(onMute)
            ModeToggle(panel, enabled, onAction)
        }
    }
}

/** State text; while arming, Alarmo tells the target mode. */
@Composable
fun stateText(panel: AlarmPanel?, state: AlarmState): String {
    val target = panel?.armMode
    return if (state == AlarmState.ARMING && target != null) {
        stringResource(R.string.state_arming_mode, stringResource(modeLabel(target)))
    } else {
        stringResource(stateLabel(state))
    }
}

fun modeLabel(mode: ArmMode): Int = when (mode) {
    ArmMode.HOME -> R.string.mode_home
    ArmMode.AWAY -> R.string.mode_away
    ArmMode.NIGHT -> R.string.mode_night
    ArmMode.VACATION -> R.string.mode_vacation
    ArmMode.CUSTOM_BYPASS -> R.string.mode_custom
}

fun modeIcon(mode: ArmMode): ImageVector = when (mode) {
    ArmMode.HOME -> Icons.Filled.Home
    ArmMode.AWAY -> Icons.AutoMirrored.Filled.DirectionsWalk
    ArmMode.NIGHT -> Icons.Filled.Bedtime
    ArmMode.VACATION -> Icons.Filled.Luggage
    ArmMode.CUSTOM_BYPASS -> Icons.Filled.Star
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
