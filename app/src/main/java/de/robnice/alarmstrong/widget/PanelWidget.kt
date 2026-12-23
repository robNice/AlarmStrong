package de.robnice.alarmstrong.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.text.format.DateUtils
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import de.robnice.alarmstrong.MainActivity
import de.robnice.alarmstrong.R
import de.robnice.alarmstrong.alarm.localized
import de.robnice.alarmstrong.container
import de.robnice.alarmstrong.core.alarmo.AlarmPanel
import de.robnice.alarmstrong.core.alarmo.AlarmState
import de.robnice.alarmstrong.core.alarmo.ArmMode
import de.robnice.alarmstrong.ui.main.modeLabel
import de.robnice.alarmstrong.ui.main.stateColor
import de.robnice.alarmstrong.ui.main.stateLabel
import de.robnice.alarmstrong.ui.theme.StateColors
import de.robnice.alarmstrong.ui.theme.ThemeMode
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

/** Shows one panel and switches it, on the home screen and on the lock screen of phones that offer it. */
class PanelWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Responsive(
        // 15 sizes; Android allows 16
        listOf(160.dp, 250.dp, 320.dp).flatMap { width ->
            listOf(48.dp, FlatHeight, FullHeight, 150.dp, 200.dp).map { height -> DpSize(width, height) }
        }.toSet()
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val container = context.container
        val widgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        // The panels and their names are in the settings
        container.settings.filterNotNull().first()
        val first = container.widgets.content.first { it.settings != null }
        provideContent {
            val content by container.widgets.content.collectAsState(first)
            val config = content.configs[widgetId]
            val colors = WidgetColors(config?.look ?: WidgetLook())
            val panelId = config?.panelId?.takeIf { it in content.settings?.panels.orEmpty() }
            WidgetBody(context, context.localized(), widgetId, panelId, panelId?.let(container::panelName), content, colors)
        }
    }
}

class PanelWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = PanelWidget()

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        context.container.widgets.forget(appWidgetIds)
    }
}

class ArmFromWidget : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val panelId = parameters[PanelKey] ?: return
        val mode = ArmMode.entries.find { it.name == parameters[ModeKey] } ?: return
        context.container.widgets.arm(panelId, mode)
    }
}

class RefreshWidget : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        context.container.widgets.refresh(parameters[PanelKey] ?: return)
    }
}

private val PanelKey = ActionParameters.Key<String>("panel")
private val ModeKey = ActionParameters.Key<String>("mode")

private class WidgetColors(private val look: WidgetLook) {
    private val light = look.palette(dark = false)
    private val dark = look.palette(dark = true)
    val background = of { it.card }
    val text = of { it.text }
    val secondary = of { it.secondary }
    val button = of { it.button }
    val accent = of { it.accent }

    private fun of(color: (WidgetPalette) -> Color): ColorProvider = when (look.theme) {
        ThemeMode.SYSTEM -> ColorProvider(day = color(light), night = color(dark))
        ThemeMode.LIGHT -> ColorProvider(color(light))
        ThemeMode.DARK -> ColorProvider(color(dark))
    }
}

private val White = ColorProvider(Color.White)

/** [texts] is the context for strings, in the language chosen for the app. */
@Composable
private fun WidgetBody(
    context: Context,
    texts: Context,
    widgetId: Int,
    panelId: String?,
    name: String?,
    content: WidgetContent,
    colors: WidgetColors
) {
    val open = if (panelId != null) Intent(context, MainActivity::class.java)
    else Intent(context, WidgetConfigActivity::class.java).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
    val size = LocalSize.current
    Column(
        GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(colors.background)
            .cornerRadius(24.dp)
            .padding(horizontal = Padding - Gap / 2, vertical = if (size.height < FullHeight) FlatPadding else Padding)
            .clickable(actionStartActivity(open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)))
    ) {
        if (panelId == null || name == null) {
            Box(GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(texts.getString(R.string.widget_choose_panel), style = TextStyle(colors.text, 14.sp, textAlign = TextAlign.Center))
            }
            return@Column
        }
        val snapshot = content.snapshots[panelId]
        val state = snapshot?.panel?.state ?: AlarmState.UNKNOWN
        val notice = content.notices[panelId]
        val switchable = snapshot?.panel?.takeIf { state != AlarmState.UNAVAILABLE && state != AlarmState.UNKNOWN }
        val status = statusText(texts, snapshot, notice, content.live)
        val statusStyle = TextStyle(if (notice == null || notice == WidgetNotice.Busy) colors.secondary else colors.text, 12.sp)
        // Opens the list of the open sensors, with the choice to arm anyway
        val statusModifier = if (notice is WidgetNotice.OpenSensors) {
            GlanceModifier.clickable(actionStartActivity(WidgetActionActivity.intent(context, panelId, notice.mode, notice.names)))
        } else {
            GlanceModifier
        }
        val refresh = !content.live && notice != WidgetNotice.Busy
        when {
            // One line: state and buttons side by side, if there is room for all of them
            size.height < FlatHeight -> Row(
                GlanceModifier.fillMaxSize().padding(horizontal = Gap / 2),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StateLogo(state, 32.dp)
                Spacer(GlanceModifier.width(8.dp))
                Column(GlanceModifier.defaultWeight()) {
                    Text(name, style = TextStyle(colors.text, 14.sp, FontWeight.Bold), maxLines = 1)
                    Text(status, style = statusStyle, maxLines = 1, modifier = statusModifier)
                }
                if (refresh) RefreshButton(texts, panelId, colors, HeaderHeight)
                val count = switchable?.let { if (it.onlyDisarm) 1 else it.modes.size + 1 } ?: 0
                val width = LineButtonWidth * count
                val room = size.width - Padding * 2 - 40.dp - LineNameWidth - if (refresh) HeaderHeight else 0.dp
                if (switchable != null && width <= room) {
                    Box(GlanceModifier.width(width).fillMaxHeight()) { Buttons(context, texts, switchable, colors, size.height - FlatPadding * 2) }
                }
            }
            // Flat: name and state in one line above the buttons
            size.height < FullHeight -> {
                Row(
                    GlanceModifier.fillMaxWidth().height(FlatHeaderHeight).padding(horizontal = Gap / 2),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StateLogo(state, FlatHeaderHeight)
                    Spacer(GlanceModifier.width(6.dp))
                    val wide = size.width >= 250.dp
                    // Without room for both, the color shows the state and a message replaces the name
                    if (wide || notice == null) {
                        Text(name, style = TextStyle(colors.text, 13.sp, FontWeight.Bold), maxLines = 1, modifier = GlanceModifier.defaultWeight())
                    }
                    if (wide || notice != null) {
                        Text(
                            status,
                            style = if (wide) TextStyle(statusStyle.color, 12.sp, textAlign = TextAlign.End) else statusStyle,
                            maxLines = 1,
                            modifier = statusModifier.defaultWeight()
                        )
                    }
                    if (refresh) RefreshButton(texts, panelId, colors, FlatHeaderHeight + 8.dp)
                }
                if (switchable != null) {
                    Spacer(GlanceModifier.height(FlatGap))
                    Buttons(context, texts, switchable, colors, size.height - FlatPadding * 2 - FlatHeaderHeight - FlatGap)
                }
            }
            else -> {
                Row(
                    GlanceModifier.fillMaxWidth().height(HeaderHeight).padding(horizontal = Gap / 2),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StateLogo(state, 32.dp)
                    Spacer(GlanceModifier.width(8.dp))
                    Column(GlanceModifier.defaultWeight()) {
                        Text(name, style = TextStyle(colors.text, 14.sp, FontWeight.Bold), maxLines = 1)
                        Text(status, style = statusStyle, maxLines = 1, modifier = statusModifier)
                    }
                    // Name and state go first
                    if (size.width >= 320.dp || size.width >= 250.dp && !refresh && notice == null) Wordmark(colors)
                    if (refresh) RefreshButton(texts, panelId, colors, HeaderHeight)
                }
                if (switchable != null) {
                    Spacer(GlanceModifier.height(Gap))
                    Buttons(context, texts, switchable, colors, size.height - Padding * 2 - HeaderHeight - Gap)
                }
            }
        }
    }
}

/** The logo on the color of the state. */
@Composable
private fun StateLogo(state: AlarmState, size: Dp) = Box(
    GlanceModifier.size(size).background(ColorProvider(stateColor(state))).cornerRadius(size / 2),
    contentAlignment = Alignment.Center
) {
    Icon(R.drawable.ic_widget_logo, White, size * 0.85f)
}

@Composable
private fun Wordmark(colors: WidgetColors) = Box(GlanceModifier.padding(start = 6.dp)) {
    listOf(R.drawable.wordmark_alarm to colors.text, R.drawable.wordmark_strong to colors.accent).forEach { (part, color) ->
        Image(
            ImageProvider(part),
            contentDescription = null,
            colorFilter = ColorFilter.tint(color),
            modifier = GlanceModifier.width(76.dp).height(13.dp)
        )
    }
}

@Composable
private fun RefreshButton(texts: Context, panelId: String, colors: WidgetColors, size: Dp) = Box(
    GlanceModifier
        .size(size)
        .semantics { contentDescription = texts.getString(R.string.widget_refresh) }
        .clickable(actionRunCallback<RefreshWidget>(actionParametersOf(PanelKey to panelId))),
    contentAlignment = Alignment.Center
) {
    Icon(R.drawable.ic_widget_refresh, colors.secondary, 20.dp)
}

private fun statusText(texts: Context, snapshot: PanelSnapshot?, notice: WidgetNotice?, live: Boolean): String {
    when (notice) {
        WidgetNotice.Busy -> return texts.getString(R.string.widget_busy)
        is WidgetNotice.OpenSensors -> return texts.getString(R.string.widget_open_sensors, notice.count)
        is WidgetNotice.Failed -> return texts.getString(notice.text)
        null -> Unit
    }
    val panel = snapshot?.panel ?: return texts.getString(R.string.state_unknown)
    val target = panel.armMode
    val state = if (panel.state == AlarmState.ARMING && target != null) {
        texts.getString(R.string.state_arming_mode, texts.getString(modeLabel(target)))
    } else {
        texts.getString(stateLabel(panel.state))
    }
    if (live) return state
    val format = if (DateUtils.isToday(snapshot.seenAt)) DateUtils.FORMAT_SHOW_TIME
    else DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_NUMERIC_DATE
    return texts.getString(R.string.widget_state_as_of, state, DateUtils.formatDateTime(texts, snapshot.seenAt, format))
}

private val AlarmPanel.onlyDisarm: Boolean
    get() = state == AlarmState.ARMING || state == AlarmState.PENDING || state == AlarmState.TRIGGERED

/** Disarmed and all arm modes of the panel; during a delay or an alarm only disarming, as in the app. [height] is the room for them. */
@Composable
private fun Buttons(context: Context, texts: Context, panel: AlarmPanel, colors: WidgetColors, height: Dp) {
    val size = LocalSize.current
    if (panel.onlyDisarm) {
        Box(GlanceModifier.fillMaxSize().padding(horizontal = Gap / 2)) {
            Row(
                GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(StateColors.Disarmed))
                    .cornerRadius(16.dp)
                    .semantics { contentDescription = texts.getString(R.string.action_disarm) }
                    .clickable(actionStartActivity(WidgetActionActivity.intent(context, panel.entityId, null))),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(R.drawable.ic_widget_disarmed, White, 22.dp)
                if (size.height >= FlatHeight) {
                    Spacer(GlanceModifier.width(8.dp))
                    Text(texts.getString(R.string.action_disarm), style = TextStyle(White, 14.sp, FontWeight.Bold), maxLines = 1)
                }
            }
        }
        return
    }
    val segments = listOf<ArmMode?>(null) + panel.modes
    val columns = when {
        size.height < 150.dp || segments.size <= 3 -> segments.size
        segments.size == 4 && size.width >= 250.dp -> 4
        else -> (segments.size + 1) / 2
    }
    val rows = segments.chunked(columns)
    val rowHeight = (height - Gap * (rows.size - 1)) / rows.size
    val labels = size.height >= FullHeight && rowHeight >= 40.dp && (size.width - Padding * 2) / columns >= 56.dp
    Column(GlanceModifier.fillMaxSize()) {
        rows.forEachIndexed { index, row ->
            if (index > 0) Spacer(GlanceModifier.height(Gap))
            Row(GlanceModifier.fillMaxWidth().defaultWeight()) {
                repeat(columns) { column ->
                    // The gap is a padding: with spacers, six buttons would exceed Glance's limit of ten elements
                    Box(GlanceModifier.defaultWeight().fillMaxHeight().padding(horizontal = Gap / 2)) {
                        if (column < row.size) {
                            Segment(context, texts, panel, row[column], labels, colors, GlanceModifier.fillMaxSize())
                        }
                    }
                }
            }
        }
    }
}

/** [mode] null = disarmed. */
@Composable
private fun Segment(
    context: Context,
    texts: Context,
    panel: AlarmPanel,
    mode: ArmMode?,
    withLabel: Boolean,
    colors: WidgetColors,
    modifier: GlanceModifier
) {
    val selected = panel.state == (mode?.state ?: AlarmState.DISARMED)
    val foreground = if (selected) White else colors.text
    val description = texts.getString(if (mode == null) R.string.state_disarmed else modeLabel(mode))
    val label = if (mode == ArmMode.CUSTOM_BYPASS) texts.getString(R.string.mode_custom_short) else description
    val action = if (mode != null && WidgetRules.isDirect(panel, mode)) {
        actionRunCallback<ArmFromWidget>(actionParametersOf(PanelKey to panel.entityId, ModeKey to mode.name))
    } else {
        actionStartActivity(WidgetActionActivity.intent(context, panel.entityId, mode))
    }
    val look = modifier
        .background(if (selected) ColorProvider(stateColor(panel.state)) else colors.button)
        .cornerRadius(14.dp)
        .semantics { contentDescription = description }
    Column(
        if (selected) look else look.clickable(action),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(modeDrawable(mode), foreground, 22.dp)
        if (withLabel) {
            Text(
                label,
                style = TextStyle(foreground, 11.sp, if (selected) FontWeight.Bold else FontWeight.Medium, textAlign = TextAlign.Center),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun Icon(drawable: Int, color: ColorProvider, size: Dp) =
    Image(ImageProvider(drawable), contentDescription = null, colorFilter = ColorFilter.tint(color), modifier = GlanceModifier.size(size))

/** The icons of the app as resources, which a widget needs. */
private fun modeDrawable(mode: ArmMode?): Int = when (mode) {
    null -> R.drawable.ic_widget_disarmed
    ArmMode.HOME -> R.drawable.ic_widget_home
    ArmMode.AWAY -> R.drawable.ic_widget_away
    ArmMode.NIGHT -> R.drawable.ic_widget_night
    ArmMode.VACATION -> R.drawable.ic_widget_vacation
    ArmMode.CUSTOM_BYPASS -> R.drawable.ic_widget_custom
}

private val Padding = 12.dp
private val HeaderHeight = 36.dp
private val Gap = 6.dp

// Below FullHeight the header has one line, below FlatHeight everything is in one line
private val FullHeight = 100.dp
private val FlatHeight = 72.dp
private val FlatPadding = 6.dp
private val FlatHeaderHeight = 22.dp
private val FlatGap = 4.dp
private val LineButtonWidth = 40.dp
private val LineNameWidth = 56.dp
