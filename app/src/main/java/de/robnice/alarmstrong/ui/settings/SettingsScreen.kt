package de.robnice.alarmstrong.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.robnice.alarmstrong.R
import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.normalizeHaUrl
import de.robnice.alarmstrong.data.Settings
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
fun SettingsScreen(viewModel: SettingsViewModel, onClose: () -> Unit) {
    val saved by viewModel.saved.collectAsStateWithLifecycle()
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val test by viewModel.test.collectAsStateWithLifecycle()
    val livePanels by viewModel.livePanels.collectAsStateWithLifecycle()

    val pager = rememberPagerState { SettingsTab.entries.size }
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
        if (viewModel.hasChanges) showDiscardDialog = true else onClose()
    }

    fun save() {
        if (isUnconfirmedHttpUrl()) {
            saveAfterHttpDialog = true
            showInsecureUrlDialog = true
        } else {
            viewModel.save(onClose)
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
                        )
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = ::leave) { Text(stringResource(R.string.action_cancel)) }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = ::save, enabled = saved != null) { Text(stringResource(R.string.action_save)) }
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
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (SettingsTab.entries[page]) {
                    SettingsTab.CONNECTION -> ConnectionTab(
                        draft = draft,
                        test = test,
                        knownPanels = knownPanels(test, livePanels.values.toList(), draft, saved),
                        onUrlChange = { url ->
                            urlEditedByUser = true
                            viewModel.edit { it.copy(haUrl = url) }
                        },
                        onUrlFocusLost = { if (isUnconfirmedHttpUrl()) showInsecureUrlDialog = true },
                        onTokenChange = { token -> viewModel.edit { it.copy(haToken = token) } },
                        onTest = viewModel::testConnection,
                        onTogglePanel = viewModel::togglePanel
                    )
                    SettingsTab.DISPLAY -> DisplayTab(draft.themeMode) { mode -> viewModel.edit { it.copy(themeMode = mode) } }
                    SettingsTab.BEHAVIOR, SettingsTab.SHARE, SettingsTab.HELP -> Text(
                        stringResource(R.string.settings_coming_soon),
                        style = MaterialTheme.typography.bodyLarge
                    )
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
                        viewModel.save(onClose)
                    }
                }) { Text(stringResource(R.string.insecure_url_keep_http)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.edit { it.copy(haUrl = "https://" + it.haUrl.trim().removePrefix("http://").removePrefix("HTTP://")) }
                    showInsecureUrlDialog = false
                    if (saveAfterHttpDialog) {
                        saveAfterHttpDialog = false
                        viewModel.save(onClose)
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
    knownPanels: List<PanelChoice>,
    onUrlChange: (String) -> Unit,
    onUrlFocusLost: () -> Unit,
    onTokenChange: (String) -> Unit,
    onTest: () -> Unit,
    onTogglePanel: (String) -> Unit
) {
    var urlFocused by remember { mutableStateOf(false) }
    var tokenVisible by rememberSaveable { mutableStateOf(false) }

    OutlinedTextField(
        value = draft.haUrl,
        onValueChange = onUrlChange,
        label = { Text(stringResource(R.string.connection_url_label)) },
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

    OutlinedTextField(
        value = draft.haToken,
        onValueChange = onTokenChange,
        label = { Text(stringResource(R.string.connection_token_label)) },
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

    Row(verticalAlignment = Alignment.CenterVertically) {
        Button(
            onClick = onTest,
            enabled = draft.haUrl.isNotBlank() && draft.haToken.isNotBlank() && test != ConnectionTest.Running
        ) { Text(stringResource(R.string.connection_test)) }
        Spacer(Modifier.width(12.dp))
        if (test == ConnectionTest.Running) CircularProgressIndicator(Modifier.size(24.dp))
    }
    TestResultText(test)

    HorizontalDivider()

    Text(stringResource(R.string.connection_panels_title), style = MaterialTheme.typography.titleMedium)
    if (knownPanels.isEmpty()) {
        Text(stringResource(R.string.connection_panels_empty), style = MaterialTheme.typography.bodyMedium)
    } else {
        Column {
            knownPanels.forEach { panel ->
                val checked = panel.entityId in draft.panels
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Checkbox) { onTogglePanel(panel.entityId) }
                        .padding(vertical = 4.dp)
                ) {
                    Checkbox(checked = checked, onCheckedChange = null)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(panel.name ?: panel.entityId, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            if (panel.name == null) stringResource(R.string.connection_panel_not_found) else panel.entityId,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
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

@Composable
private fun DisplayTab(themeMode: ThemeMode, onThemeChange: (ThemeMode) -> Unit) {
    Text(stringResource(R.string.display_theme_title), style = MaterialTheme.typography.titleMedium)
    Column(Modifier.selectableGroup()) {
        listOf(
            ThemeMode.SYSTEM to R.string.display_theme_system,
            ThemeMode.LIGHT to R.string.display_theme_light,
            ThemeMode.DARK to R.string.display_theme_dark
        ).forEach { (mode, label) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(selected = themeMode == mode, role = Role.RadioButton) { onThemeChange(mode) }
                    .padding(vertical = 8.dp)
            ) {
                RadioButton(selected = themeMode == mode, onClick = null)
                Spacer(Modifier.width(12.dp))
                Text(stringResource(label), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
