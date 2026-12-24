package de.robnice.alarmstrong.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.robnice.alarmstrong.MainActivity
import de.robnice.alarmstrong.R
import de.robnice.alarmstrong.alarm.MonitorService
import de.robnice.alarmstrong.container
import de.robnice.alarmstrong.data.Settings
import de.robnice.alarmstrong.ui.theme.AlarmstrongTheme
import de.robnice.alarmstrong.ui.theme.SystemBarsLikeTheme
import de.robnice.alarmstrong.ui.theme.ThemeMode
import kotlin.math.roundToInt

/** Panel and look of a widget, chosen when it is added and later from its menu on the home screen. */
class WidgetConfigActivity : ComponentActivity() {
    private val widgetId by lazy {
        intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Left without saving: a new widget is not added
        setResult(Activity.RESULT_CANCELED, result())
        val provider = AppWidgetManager.getInstance(this).getAppWidgetInfo(widgetId)?.provider
        if (provider != ComponentName(this, PanelWidgetReceiver::class.java)) {
            finish()
            return
        }
        val container = container
        setContent {
            val current by container.settings.collectAsStateWithLifecycle()
            val settings = current ?: return@setContent
            AlarmstrongTheme(themeMode = settings.themeMode) {
                SystemBarsLikeTheme()
                Surface(Modifier.fillMaxSize()) {
                    if (settings.panels.isEmpty()) NotSetUp(settings) else Options(settings)
                }
            }
        }
    }

    @Composable
    private fun NotSetUp(settings: Settings) {
        Column(Modifier.safeDrawingPadding().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(if (settings.isConnectionSet) R.string.main_no_panels_hint else R.string.main_setup_hint))
            Button(onClick = {
                startActivity(Intent(this@WidgetConfigActivity, MainActivity::class.java))
                finish()
            }) { Text(stringResource(R.string.main_open_settings)) }
        }
    }

    @Composable
    private fun Options(settings: Settings) {
        val container = container
        val saved = container.widgets.configOf(widgetId)
        var panelId by rememberSaveable { mutableStateOf(saved?.panelId?.takeIf { it in settings.panels } ?: settings.panels.first()) }
        // A new widget starts with the theme of the app
        var look by rememberSaveable(stateSaver = Saver({ it.encode() }, { WidgetLook.decode(it) })) {
            mutableStateOf(saved?.look ?: WidgetLook(theme = settings.themeMode))
        }
        Column(Modifier.safeDrawingPadding()) {
            WidgetPreview(container.panelName(panelId), look, Modifier.padding(horizontal = 24.dp, vertical = 16.dp))
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Heading(R.string.widget_choose_panel)
                Column(Modifier.selectableGroup()) {
                    settings.panels.forEach { id ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .selectable(selected = id == panelId, role = Role.RadioButton) { panelId = id },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = id == panelId, onClick = null)
                            Text(container.panelName(id), Modifier.padding(start = 12.dp))
                        }
                    }
                }
                Heading(R.string.display_theme_title)
                ThemeChoice(look.theme) { look = look.copy(theme = it) }
                Heading(R.string.widget_card)
                ColorChoice(look.cardColor) { look = look.copy(cardColor = it) }
                val opacity = stringResource(R.string.widget_opacity, look.cardOpacity)
                Text(opacity)
                Slider(
                    value = look.cardOpacity.toFloat(),
                    onValueChange = { look = look.copy(cardOpacity = it.roundToInt()) },
                    valueRange = 0f..100f,
                    modifier = Modifier.semantics { contentDescription = opacity }
                )
                Heading(R.string.widget_text)
                ColorChoice(look.textColor) { look = look.copy(textColor = it) }
                if (!MonitorService.wanted(settings)) {
                    Text(
                        stringResource(R.string.widget_not_live_hint),
                        Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
            ) {
                TextButton(onClick = ::finish) { Text(stringResource(R.string.action_cancel)) }
                Button(onClick = { save(WidgetConfig(panelId, look)) }) { Text(stringResource(R.string.action_save)) }
            }
        }
    }

    @Composable
    private fun Heading(text: Int) =
        Text(stringResource(text), Modifier.padding(top = 12.dp), style = MaterialTheme.typography.titleMedium)

    @Composable
    private fun ThemeChoice(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
        val labels = listOf(
            ThemeMode.SYSTEM to R.string.display_theme_system,
            ThemeMode.LIGHT to R.string.display_theme_light,
            ThemeMode.DARK to R.string.display_theme_dark
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            labels.forEachIndexed { index, (mode, label) ->
                SegmentedButton(
                    selected = mode == selected,
                    onClick = { onSelect(mode) },
                    shape = SegmentedButtonDefaults.itemShape(index, labels.size)
                ) { Text(stringResource(label), maxLines = 1) }
            }
        }
    }

    private fun save(config: WidgetConfig) {
        container.widgets.assign(widgetId, config)
        setResult(Activity.RESULT_OK, result())
        finish()
    }

    private fun result() = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
}
