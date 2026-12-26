package de.robnice.alarmstrong.ui.settings

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.robnice.alarmstrong.R
import de.robnice.alarmstrong.alarm.SignalSound
import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.normalizeHaUrl
import de.robnice.alarmstrong.data.Settings
import de.robnice.alarmstrong.ui.PanelIcon
import de.robnice.alarmstrong.ui.theme.ThemeMode
import kotlinx.coroutines.launch

private enum class SettingsTab(val title: Int, val icon: ImageVector) {
    CONNECTION(R.string.settings_tab_connection, Icons.Filled.Link),
    DISPLAY(R.string.settings_tab_display, Icons.Filled.Palette),
    BEHAVIOR(R.string.settings_tab_behavior, Icons.Filled.NotificationsActive),
    SHARE(R.string.settings_tab_share, Icons.Filled.Share),
    HELP(R.string.settings_tab_help, Icons.AutoMirrored.Filled.HelpOutline)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel, openImport: Boolean, onClose: () -> Unit) {
    val saved by viewModel.saved.collectAsStateWithLifecycle()
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val test by viewModel.test.collectAsStateWithLifecycle()
    val livePanels by viewModel.livePanels.collectAsStateWithLifecycle()
    val transfer by viewModel.transfer.collectAsStateWithLifecycle()
    val watchKnown by viewModel.watchKnown.collectAsStateWithLifecycle()
    val checking by viewModel.checking.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val testResultPosition = remember { BringIntoViewRequester() }

    // Opens on the tab shown last; without a connection on the first one, where it is entered
    val pager = rememberPagerState(
        initialPage = when {
            openImport -> SettingsTab.SHARE.ordinal
            saved?.isConnectionSet != true -> SettingsTab.CONNECTION.ordinal
            // Connected, but nothing chosen yet: the panels are the next step
            saved?.panels.isNullOrEmpty() -> SettingsTab.DISPLAY.ordinal
            else -> SettingsTab.entries.indexOfFirst { it.name == viewModel.lastTab }.coerceAtLeast(0)
        }
    ) { SettingsTab.entries.size }
    LaunchedEffect(pager.settledPage) { viewModel.lastTab = SettingsTab.entries[pager.settledPage].name }
    val scope = rememberCoroutineScope()
    var showDiscardDialog by remember { mutableStateOf(false) }

    // HTTP warning (as in HomeShopList): only for an address the user typed, not for a stored one,
    // shown when the field loses focus and before saving
    var urlEditedByUser by remember { mutableStateOf(false) }
    var confirmedHttpUrl by remember { mutableStateOf("") }
    var showInsecureUrlDialog by remember { mutableStateOf(false) }
    var saveAfterHttpDialog by remember { mutableStateOf(false) }

    fun isUnconfirmedHttpUrl(): Boolean {
        val cleaned = normalizeHaUrl(draft.haUrl)
        return urlEditedByUser &&
            cleaned.startsWith("http://") &&
            cleaned != normalizeHaUrl(saved?.haUrl.orEmpty()) &&
            cleaned != confirmedHttpUrl
    }

    fun leave() {
        viewModel.cancelSave()
        if (viewModel.hasChanges) showDiscardDialog = true else onClose()
    }

    /** Stays here and shows the reason if a changed connection does not work. */
    fun checkAndSave() {
        viewModel.save(onDone = onClose, onRejected = {
            scope.launch {
                pager.animateScrollToPage(SettingsTab.CONNECTION.ordinal)
                testResultPosition.bringIntoView()
            }
        })
    }

    fun save() {
        // The keyboard would cover the result of the test. Before the http check, because the URL field
        // asks as well when it loses focus
        focusManager.clearFocus()
        if (isUnconfirmedHttpUrl()) {
            saveAfterHttpDialog = true
            showInsecureUrlDialog = true
        } else {
            checkAndSave()
        }
    }

    BackHandler { leave() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            R.string.settings_title_tab,
                            stringResource(R.string.settings_title),
                            stringResource(SettingsTab.entries[pager.currentPage].title)
                        ),
                        // Reads like a breadcrumb, so it stays small
                        style = MaterialTheme.typography.titleSmall
                    )
                },
                navigationIcon = {
                    IconButton(onClick = ::leave) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                // Above the system navigation (gesture bar or the three buttons)
                Column(Modifier.navigationBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(onClick = ::leave) {
                            ButtonIconLabel(Icons.Filled.Close, stringResource(R.string.action_cancel))
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = ::save, enabled = saved != null && !checking) {
                            if (checking) {
                                CircularProgressIndicator(Modifier.size(ButtonDefaults.IconSize), strokeWidth = 2.dp)
                                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                                Text(stringResource(R.string.action_save))
                            } else {
                                ButtonIconLabel(Icons.Filled.Check, stringResource(R.string.action_save))
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsFooter()
                }
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            PrimaryTabRow(selectedTabIndex = pager.currentPage) {
                SettingsTab.entries.forEachIndexed { index, entry ->
                    Tab(
                        selected = pager.currentPage == index,
                        onClick = { scope.launch { pager.animateScrollToPage(index) } },
                        icon = { Icon(entry.icon, contentDescription = stringResource(entry.title)) }
                    )
                }
            }
            // Swiping left/right switches between the tabs
            HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
            // A tab that was left starts at the top again when it is shown next time
            val scrollState = rememberScrollState()
            val visible = pager.settledPage == page
            LaunchedEffect(visible) { if (!visible) scrollState.scrollTo(0) }
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (SettingsTab.entries[page]) {
                    SettingsTab.CONNECTION -> ConnectionTab(
                        draft = draft,
                        test = test,
                        resultPosition = testResultPosition,
                        onUrlChange = { url ->
                            urlEditedByUser = true
                            viewModel.edit { it.copy(haUrl = url) }
                        },
                        onUrlFocusLost = { if (isUnconfirmedHttpUrl()) showInsecureUrlDialog = true },
                        onTokenChange = { token -> viewModel.edit { it.copy(haToken = token) } },
                        onTest = viewModel::testConnection
                    )
                    SettingsTab.DISPLAY -> {
                        ThemeCard(draft.themeMode) { mode -> viewModel.edit { it.copy(themeMode = mode) } }
                        PanelsCard(
                            draft = draft,
                            knownPanels = knownPanels(test, livePanels.values.toList(), draft, saved),
                            onToggle = viewModel::togglePanel,
                            onMove = viewModel::movePanel,
                            onRename = viewModel::renamePanel,
                            onIcon = viewModel::setPanelIcon
                        )
                    }
                    SettingsTab.SHARE -> TransferCard(
                        viewModel = viewModel,
                        transfer = transfer,
                        canExport = draft.isConnectionSet,
                        // The imported address counts as entered: the http warning applies on saving
                        onImported = { urlEditedByUser = true }
                    )
                    SettingsTab.BEHAVIOR -> BehaviorTab(
                        draft = draft,
                        onChange = { change -> viewModel.edit(change) },
                        onPreview = viewModel::previewSound,
                        watchKnown = watchKnown
                    )
                    SettingsTab.HELP -> HelpSection(scrollState)
                }
            }
            }
        }
    }

    if (showInsecureUrlDialog) {
        AlertDialog(
            // Only the buttons close this dialog, so the user has to decide
            onDismissRequest = {},
            title = { Text(stringResource(R.string.insecure_url_title)) },
            text = { Text(stringResource(R.string.insecure_url_message)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmedHttpUrl = normalizeHaUrl(draft.haUrl)
                    showInsecureUrlDialog = false
                    if (saveAfterHttpDialog) {
                        saveAfterHttpDialog = false
                        checkAndSave()
                    }
                }) { Text(stringResource(R.string.insecure_url_keep_http)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.edit { it.copy(haUrl = "https://" + it.haUrl.trim().removePrefix("http://").removePrefix("HTTP://")) }
                    showInsecureUrlDialog = false
                    if (saveAfterHttpDialog) {
                        saveAfterHttpDialog = false
                        checkAndSave()
                    }
                }) { Text(stringResource(R.string.insecure_url_use_https)) }
            }
        )
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(stringResource(R.string.discard_title)) },
            text = { Text(stringResource(R.string.discard_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showDiscardDialog = false
                    onClose()
                }) { Text(stringResource(R.string.discard_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) { Text(stringResource(R.string.discard_keep_editing)) }
            }
        )
    }
}

/**
 * Panels to choose from: the result of a successful test, otherwise the live panels as long as the
 * connection was not changed. Chosen panels that are not known (yet) stay in the list.
 */
private fun knownPanels(test: ConnectionTest, live: List<AlarmPanel>, draft: Settings, saved: Settings?): List<PanelChoice> {
    val found = when {
        test is ConnectionTest.Success -> test.panels
        saved != null && draft.haUrl == saved.haUrl && draft.haToken == saved.haToken -> live
        else -> emptyList()
    }
    val foundIds = found.map { it.entityId }.toSet()
    return found.map { PanelChoice(it.entityId, it.name) } +
        draft.panels.filter { it !in foundIds }.map { PanelChoice(it, null) }
}

private data class PanelChoice(val entityId: String, val name: String?)

@Composable
private fun ConnectionTab(
    draft: Settings,
    test: ConnectionTest,
    resultPosition: BringIntoViewRequester,
    onUrlChange: (String) -> Unit,
    onUrlFocusLost: () -> Unit,
    onTokenChange: (String) -> Unit,
    onTest: () -> Unit
) {
    var urlFocused by remember { mutableStateOf(false) }
    var tokenVisible by rememberSaveable { mutableStateOf(false) }
    var help by rememberSaveable { mutableStateOf<ConnectionHelp?>(null) }

    SettingsCard(stringResource(R.string.connection_title), Icons.Filled.Link) {
        SettingLabelWithHelp(stringResource(R.string.connection_url_label)) { help = ConnectionHelp.URL }
        OutlinedTextField(
            value = draft.haUrl,
            onValueChange = onUrlChange,
            label = { Text(stringResource(R.string.help_url_field)) },
            placeholder = { Text("https://homeassistant.local:8123") },
            supportingText = { Text(stringResource(R.string.connection_url_hint)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { state ->
                    val lostFocus = urlFocused && !state.isFocused
                    urlFocused = state.isFocused
                    if (lostFocus) onUrlFocusLost()
                }
        )
        SettingsCardDivider()
        SettingLabelWithHelp(stringResource(R.string.connection_token_label)) { help = ConnectionHelp.TOKEN }
        OutlinedTextField(
            value = draft.haToken,
            onValueChange = onTokenChange,
            label = { Text(stringResource(R.string.help_token_field)) },
            supportingText = { Text(stringResource(R.string.connection_token_hint)) },
            singleLine = true,
            visualTransformation = if (tokenVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { tokenVisible = !tokenVisible }) {
                    Icon(
                        if (tokenVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = stringResource(if (tokenVisible) R.string.token_hide else R.string.token_show)
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        SettingsCardDivider()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = onTest,
                enabled = draft.haUrl.isNotBlank() && draft.haToken.isNotBlank() && test != ConnectionTest.Running
            ) { Text(stringResource(R.string.connection_test)) }
            Spacer(Modifier.width(12.dp))
            if (test == ConnectionTest.Running) CircularProgressIndicator(Modifier.size(24.dp))
            Spacer(Modifier.weight(1f))
            HelpIconButton(stringResource(R.string.connection_test)) { help = ConnectionHelp.TEST }
        }
        Box(Modifier.bringIntoViewRequester(resultPosition)) { TestResultText(test) }
    }

    help?.let { topic ->
        HelpDialog(stringResource(topic.title), stringResource(topic.text)) { help = null }
    }
}

/** Explanations behind the "i" buttons of the connection. */
private enum class ConnectionHelp(val title: Int, val text: Int) {
    URL(R.string.connection_url_label, R.string.help_url_text),
    TOKEN(R.string.connection_token_label, R.string.help_token_text),
    TEST(R.string.connection_test, R.string.help_test_text)
}

/**
 * Choice, order and names of the panels. Chosen panels come first, in the shown order;
 * the others follow and can be added.
 */
@Composable
private fun PanelsCard(
    draft: Settings,
    knownPanels: List<PanelChoice>,
    onToggle: (String) -> Unit,
    onMove: (String, Int) -> Unit,
    onRename: (String, String?) -> Unit,
    onIcon: (String, String?) -> Unit
) {
    var renaming by remember { mutableStateOf<PanelChoice?>(null) }

    SettingsCard(stringResource(R.string.connection_panels_title), Icons.Filled.Shield) {
        SettingsCardText(stringResource(R.string.panels_text))
        SettingsCardDivider()
        if (knownPanels.isEmpty()) {
            SettingsCardText(stringResource(R.string.connection_panels_empty))
            return@SettingsCard
        }
        val byId = knownPanels.associateBy { it.entityId }
        val ordered = draft.panels.map { byId[it] ?: PanelChoice(it, null) } +
            knownPanels.filter { it.entityId !in draft.panels }

        // Drag and drop: the dragged row follows the finger; once it is moved past half of a
        // neighbour, the two swap places and the offset is corrected by the neighbour's height
        val haptic = LocalHapticFeedback.current
        val currentOrder by rememberUpdatedState(draft.panels)
        var draggingId by remember { mutableStateOf<String?>(null) }
        var dragOffset by remember { mutableFloatStateOf(0f) }
        val rowHeights = remember { mutableStateMapOf<String, Int>() }
        val moveUp = stringResource(R.string.panels_move_up)
        val moveDown = stringResource(R.string.panels_move_down)

        Column {
            ordered.forEach { panel ->
                key(panel.entityId) {
                    val id = panel.entityId
                    val index = draft.panels.indexOf(id)
                    val chosen = index >= 0
                    val dragging = draggingId == id
                    val ownName = draft.panelNames[id]
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onSizeChanged { rowHeights[id] = it.height }
                            .zIndex(if (dragging) 1f else 0f)
                            .graphicsLayer { translationY = if (dragging) dragOffset else 0f }
                            .background(
                                if (dragging) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable(role = Role.Checkbox) { onToggle(id) }
                            .semantics {
                                // Screen readers cannot drag: offer moving as actions
                                if (chosen) {
                                    customActions = listOfNotNull(
                                        CustomAccessibilityAction(moveUp) { onMove(id, -1); true }.takeIf { index > 0 },
                                        CustomAccessibilityAction(moveDown) { onMove(id, 1); true }
                                            .takeIf { index < draft.panels.lastIndex }
                                    )
                                }
                            }
                            .padding(vertical = 4.dp)
                    ) {
                        Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                            if (chosen && draft.panels.size > 1) {
                                Icon(
                                    Icons.Filled.DragHandle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp)
                                        .pointerInput(id) {
                                            detectDragGestures(
                                                onDragStart = {
                                                    draggingId = id
                                                    dragOffset = 0f
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                },
                                                onDragEnd = { draggingId = null; dragOffset = 0f },
                                                onDragCancel = { draggingId = null; dragOffset = 0f }
                                            ) { change, amount ->
                                                change.consume()
                                                dragOffset += amount.y
                                                val order = currentOrder
                                                val at = order.indexOf(id)
                                                val below = order.getOrNull(at + 1)
                                                val above = order.getOrNull(at - 1)
                                                val belowHeight = below?.let { rowHeights[it] } ?: 0
                                                val aboveHeight = above?.let { rowHeights[it] } ?: 0
                                                if (below != null && dragOffset > belowHeight / 2f) {
                                                    onMove(id, 1)
                                                    dragOffset -= belowHeight
                                                } else if (above != null && dragOffset < -aboveHeight / 2f) {
                                                    onMove(id, -1)
                                                    dragOffset += aboveHeight
                                                }
                                            }
                                        }
                                )
                            }
                        }
                        Checkbox(checked = chosen, onCheckedChange = null)
                        Spacer(Modifier.width(8.dp))
                        PanelIcon.of(draft.panelIcons[id])?.let { icon ->
                            Icon(icon.image, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Text(ownName ?: panel.name ?: id, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                when {
                                    panel.name == null -> stringResource(R.string.connection_panel_not_found)
                                    ownName != null -> stringResource(R.string.panels_original_name, panel.name)
                                    else -> id
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (ownName != null) {
                            IconButton(onClick = { onRename(id, null) }, modifier = Modifier.size(40.dp)) {
                                Icon(Icons.Filled.Restore, contentDescription = stringResource(R.string.panels_use_original))
                            }
                        }
                        IconButton(onClick = { renaming = panel }, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.panels_rename))
                        }
                    }
                }
            }
        }
        if (knownPanels.any { it.entityId in draft.panelNames }) {
            OutlinedButton(onClick = { draft.panelNames.keys.forEach { onRename(it, null) } }) {
                Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.panels_restore_all))
            }
        }
        if (draft.panels.size > 1) {
            Text(
                stringResource(R.string.panels_drag_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    renaming?.let { panel ->
        EditPanelDialog(
            current = draft.panelNames[panel.entityId] ?: panel.name ?: panel.entityId,
            original = panel.name,
            hasOwnName = panel.entityId in draft.panelNames,
            currentIcon = PanelIcon.of(draft.panelIcons[panel.entityId]),
            onApply = { name, icon ->
                onRename(panel.entityId, name.takeIf { it != panel.name })
                onIcon(panel.entityId, icon?.name)
                renaming = null
            },
            onDismiss = { renaming = null }
        )
    }
}

@Composable
private fun EditPanelDialog(
    current: String,
    original: String?,
    hasOwnName: Boolean,
    currentIcon: PanelIcon?,
    onApply: (String, PanelIcon?) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(current) }
    var icon by remember { mutableStateOf(currentIcon) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.panels_rename)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.panels_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (original != null) {
                    Text(
                        stringResource(R.string.panels_original_name, original),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (hasOwnName && original != null) {
                    TextButton(onClick = { name = original }) { Text(stringResource(R.string.panels_use_original)) }
                }
                Text(stringResource(R.string.panels_icon_label), style = MaterialTheme.typography.titleSmall)
                FlowRow(Modifier.selectableGroup()) {
                    IconChoice(Icons.Filled.Block, stringResource(R.string.panels_icon_none), icon == null) { icon = null }
                    PanelIcon.entries.forEach { choice ->
                        IconChoice(choice.image, stringResource(choice.label), icon == choice) { icon = choice }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onApply(name, icon) }, enabled = name.isNotBlank()) {
                Text(stringResource(R.string.panels_rename_apply))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}

@Composable
private fun IconChoice(image: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .padding(2.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
    ) {
        Icon(
            image,
            contentDescription = label,
            tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TestResultText(test: ConnectionTest) {
    val (text, isError) = when (test) {
        ConnectionTest.Idle, ConnectionTest.Running -> return
        is ConnectionTest.Success ->
            if (test.panels.isEmpty()) stringResource(R.string.connection_test_no_panels) to true
            else stringResource(R.string.connection_test_success, test.panels.size) to false
        ConnectionTest.AuthFailed -> stringResource(R.string.connection_test_auth_failed) to true
        ConnectionTest.InvalidUrl -> stringResource(R.string.connection_test_invalid_url) to true
        is ConnectionTest.Unreachable -> stringResource(R.string.connection_test_unreachable, test.reason) to true
    }
    Text(
        text,
        color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.bodyMedium
    )
}

/** Picks a sound with the system's ringtone picker; null result = cancelled. */
private class PickSound : ActivityResultContract<Uri?, Uri?>() {
    override fun createIntent(context: Context, input: Uri?): Intent =
        Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
            .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
            .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
            .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
            .putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI, android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI)
            .putExtra(
                RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                input ?: android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI
            )

    override fun parseResult(resultCode: Int, intent: Intent?): Uri? {
        if (resultCode != Activity.RESULT_OK || intent == null) return null
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
        }
    }
}

@Composable
private fun BehaviorTab(
    draft: Settings,
    onChange: ((Settings) -> Settings) -> Unit,
    onPreview: (SignalSound) -> Unit,
    watchKnown: Boolean
) {
    SignalSection(
        title = stringResource(R.string.behavior_entry_title),
        icon = Icons.Filled.Timer,
        text = stringResource(R.string.behavior_entry_text),
        enabledLabel = stringResource(R.string.behavior_entry_enabled),
        enabled = draft.entryWarning,
        sound = SignalSound(draft.entryWarningSound, draft.entryWarningLoud, draft.entryWarningVibrate),
        onEnabled = { on -> onChange { it.copy(entryWarning = on) } },
        onSound = { sound ->
            onChange {
                it.copy(entryWarningSound = sound.sound, entryWarningLoud = sound.loud, entryWarningVibrate = sound.vibrate)
            }
        },
        onPreview = onPreview
    ) {
        SettingsCardDivider()
        SwitchRow(stringResource(R.string.behavior_full_screen), null, draft.entryWarningFullScreen) { on ->
            onChange { it.copy(entryWarningFullScreen = on) }
        }
        if (draft.entryWarningFullScreen) FullScreenPermissionHint()
    }
    SignalSection(
        title = stringResource(R.string.behavior_alarm_title),
        icon = Icons.Filled.NotificationsActive,
        text = stringResource(R.string.behavior_alarm_text),
        enabledLabel = stringResource(R.string.behavior_alarm_enabled),
        enabled = draft.alarmSignal,
        sound = SignalSound(draft.alarmSound, draft.alarmLoud, draft.alarmVibrate),
        onEnabled = { on -> onChange { it.copy(alarmSignal = on) } },
        onSound = { sound ->
            onChange { it.copy(alarmSound = sound.sound, alarmLoud = sound.loud, alarmVibrate = sound.vibrate) }
        },
        onPreview = onPreview
    ) {
        SettingsCardDivider()
        SwitchRow(
            stringResource(R.string.behavior_full_screen),
            stringResource(R.string.behavior_full_screen_hint),
            draft.alarmFullScreen
        ) { on -> onChange { it.copy(alarmFullScreen = on) } }
        if (draft.alarmFullScreen) FullScreenPermissionHint()
    }
    if (watchKnown && (draft.entryWarning || draft.alarmSignal)) {
        SettingsCard(stringResource(R.string.behavior_watch_title), Icons.Filled.Watch) {
            SwitchRow(
                stringResource(R.string.behavior_watch),
                stringResource(R.string.behavior_watch_hint),
                draft.watchAlarm
            ) { on -> onChange { it.copy(watchAlarm = on) } }
        }
    }
    if (draft.entryWarning || draft.alarmSignal) {
        SettingsCard(stringResource(R.string.behavior_background_title), Icons.Filled.Sync) {
            NotificationPermissionHint()
            SwitchRow(
                stringResource(R.string.behavior_background),
                stringResource(R.string.behavior_background_hint),
                draft.backgroundMonitoring
            ) { on -> onChange { it.copy(backgroundMonitoring = on) } }
            if (draft.backgroundMonitoring) BatteryOptimizationHint()
            else Text(
                stringResource(R.string.behavior_background_off),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
    SettingsCard(stringResource(R.string.action_disarm), Icons.Filled.LockOpen) {
        SwitchRow(
            stringResource(R.string.behavior_master),
            stringResource(R.string.behavior_master_hint),
            draft.autoDisarmMaster
        ) { on -> onChange { it.copy(autoDisarmMaster = on) } }
    }
}

/**
 * Android may hold back the connection of an app with battery optimization; Alarmstrong asks to be
 * exempted, as watching an alarm system is its main purpose.
 */
@SuppressLint("BatteryLife")
@Composable
private fun BatteryOptimizationHint() {
    val context = LocalContext.current
    val power = remember { context.getSystemService(PowerManager::class.java) }
    fun exempt() = power.isIgnoringBatteryOptimizations(context.packageName)
    var exempted by remember { mutableStateOf(exempt()) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        exempted = exempt()
    }
    if (exempted) return
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            stringResource(R.string.behavior_battery_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
        OutlinedButton(onClick = {
            val request = Intent(
                android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                Uri.parse("package:${context.packageName}")
            )
            val fallback = Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
            runCatching { launcher.launch(request) }.onFailure { runCatching { launcher.launch(fallback) } }
        }) {
            Text(stringResource(R.string.behavior_battery_allow))
        }
    }
}

/** One kind of signal: on/off, its own sound (with picker and test), silent mode and vibration. */
@Composable
private fun SignalSection(
    title: String,
    icon: ImageVector,
    text: String,
    enabledLabel: String,
    enabled: Boolean,
    sound: SignalSound,
    onEnabled: (Boolean) -> Unit,
    onSound: (SignalSound) -> Unit,
    onPreview: (SignalSound) -> Unit,
    extra: @Composable () -> Unit = {}
) {
    val context = LocalContext.current
    val soundUri = sound.sound?.let(Uri::parse)
    val soundName = remember(soundUri) {
        soundUri?.let { runCatching { RingtoneManager.getRingtone(context, it)?.getTitle(context) }.getOrNull() }
    } ?: stringResource(R.string.behavior_sound_default)
    val picker = rememberLauncherForActivityResult(PickSound()) { picked ->
        if (picked != null) {
            val isDefault = picked == android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI
            onSound(sound.copy(sound = if (isDefault) null else picked.toString()))
        }
    }

    SettingsCard(title, icon) {
        SettingsCardText(text)
        SettingsCardDivider()
        SwitchRow(enabledLabel, null, enabled, onEnabled)
        if (!enabled) return@SettingsCard
        SettingsCardDivider()
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { picker.launch(soundUri) }
                .padding(vertical = 8.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.behavior_sound), style = MaterialTheme.typography.bodyLarge)
                Text(soundName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
            TextButton(onClick = { onPreview(sound) }) { Text(stringResource(R.string.behavior_sound_test)) }
        }
        SettingsCardDivider()
        SwitchRow(stringResource(R.string.behavior_loud), stringResource(R.string.behavior_loud_hint), sound.loud) { on ->
            onSound(sound.copy(loud = on))
        }
        SettingsCardDivider()
        SwitchRow(stringResource(R.string.behavior_vibrate), null, sound.vibrate) { on ->
            onSound(sound.copy(vibrate = on))
        }
        extra()
    }
}

/** Shown when notifications are blocked (Android 13+): the countdown notification would not appear. */
@Composable
private fun NotificationPermissionHint() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    fun granted() = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    var allowed by remember { mutableStateOf(granted()) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed = it }
    if (allowed) return
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            stringResource(R.string.behavior_notifications_off),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
        OutlinedButton(onClick = { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
            Text(stringResource(R.string.behavior_notifications_allow))
        }
    }
}

/** Shown when Android does not let the app open the alarm full screen (Android 14+, special app access). */
@Composable
private fun FullScreenPermissionHint() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return
    val context = LocalContext.current
    val manager = remember { context.getSystemService(NotificationManager::class.java) }
    var allowed by remember { mutableStateOf(manager.canUseFullScreenIntent()) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        allowed = manager.canUseFullScreenIntent()
    }
    if (allowed) return
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            stringResource(R.string.behavior_full_screen_off),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
        OutlinedButton(onClick = {
            val request = Intent(
                android.provider.Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                Uri.parse("package:${context.packageName}")
            )
            runCatching { launcher.launch(request) }
        }) {
            Text(stringResource(R.string.behavior_full_screen_allow))
        }
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 8.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun ThemeCard(themeMode: ThemeMode, onThemeChange: (ThemeMode) -> Unit) {
    SettingsCard(stringResource(R.string.display_theme_title), Icons.Filled.Palette) {
        val modes = listOf(
            Triple(ThemeMode.SYSTEM, R.string.display_theme_system, Icons.Filled.BrightnessAuto),
            Triple(ThemeMode.LIGHT, R.string.display_theme_light, Icons.Filled.LightMode),
            Triple(ThemeMode.DARK, R.string.display_theme_dark, Icons.Filled.DarkMode)
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            modes.forEachIndexed { index, (mode, label, icon) ->
                SegmentedButton(
                    selected = themeMode == mode,
                    onClick = { onThemeChange(mode) },
                    shape = SegmentedButtonDefaults.itemShape(index, modes.size),
                    icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(SegmentedButtonDefaults.IconSize)) }
                ) { Text(stringResource(label), maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
        }
    }
}
