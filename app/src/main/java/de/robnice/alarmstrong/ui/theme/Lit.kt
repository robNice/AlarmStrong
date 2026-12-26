package de.robnice.alarmstrong.ui.theme

import android.animation.ValueAnimator
import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

/** The look of the main pages: surfaces with a lit edge and a soft shadow, in front of slow waves. */

val isDarkTheme: Boolean
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surface.luminance() < 0.5f

/** The light comes from the top left: the edge is broad and bright at the top, thin and faint at the bottom. */
private class Light(val top: Color, val bottom: Color, val shade: Color)

private val DayLight = Light(Color.White, Color.White.copy(alpha = 0.45f), Color(0xFF4A7391))
private val NightLight = Light(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.05f), Color.Black)

/**
 * A raised surface with a gradient, a lit edge and a shadow to the lower right. [edge] is the width of
 * the edge at the top, [depth] how far the shadow reaches.
 */
@Composable
private fun Modifier.lit(shape: Shape, from: Color, to: Color, light: Light, edge: Dp, depth: Dp, shadow: Float, line: Shadow? = null, slope: Float = 0.5f): Modifier =
    this
        // Wide and soft, plus a narrow one that sits right at the lower edge
        .dropShadow(shape, Shadow(radius = depth, color = light.shade, offset = DpOffset(depth * 0.2f, depth * 0.45f), alpha = shadow))
        .dropShadow(shape, Shadow(radius = depth * 0.3f, color = light.shade, offset = DpOffset(depth * 0.06f, depth * 0.14f), alpha = shadow * 0.8f))
        .then(if (line != null) Modifier.dropShadow(shape, line) else Modifier)
        .background(DiagonalGradient(from, to, slope), shape)
        .innerShadow(shape, Shadow(radius = edge * 0.5f, color = light.top, offset = DpOffset(edge * 0.35f, edge * 0.8f)))
        .border(edge * 0.4f, Brush.verticalGradient(listOf(light.top, light.bottom)), shape)

/** Background of a panel card. */
@Composable
fun Modifier.litCard(shape: Shape): Modifier =
    if (isDarkTheme) lit(shape, Color(0xFF223D4E), Color(0xFF142733), NightLight, 3.dp, 18.dp, 0.55f)
    else lit(shape, Color(0xFFEDF4F8), Color(0xFFDAE6ED), DayLight, 5.dp, 18.dp, 0.38f)

/** Background of the mode toggle, on a card or on the page. */
@Composable
fun Modifier.litTrack(shape: Shape): Modifier =
    if (isDarkTheme) lit(shape, Color(0xFF12232F), Color(0xFF0B1822), NightLight, 2.dp, 10.dp, 0.4f)
    else lit(shape, Color(0xFFF7FBFD), Color(0xFFEAF2F7), DayLight, 3.dp, 12.dp, 0.32f)

/** Area in the color of a state, for white text: the upper edge is a slightly brighter tone of the color, with a faint white line around the area. */
@Composable
fun Modifier.litState(shape: Shape, color: Color, depth: Dp): Modifier {
    val dark = isDarkTheme
    val hsv = FloatArray(3).also { android.graphics.Color.colorToHSV(color.toArgb(), it) }
    // The tone changes as well, like in real light: yellowish at the top and bluish at the bottom. Orange and red
    // hardly change at the top, so that white text can be read on them.
    val (up, down) = when (hsv[0]) {
        in 60f..180f -> -15f to 19f
        in 180f..300f -> -10f to 5f
        else -> 3f to -12f
    }
    fun tone(shift: Float, saturation: Float, value: Float, limit: Float) = Color.hsv(
        (hsv[0] + shift + 360f) % 360f,
        (hsv[1] * saturation).coerceAtMost(1f),
        (hsv[2] * value).coerceAtMost(maxOf(limit, hsv[2]))
    )
    val top = tone(up, 1.2f, 1.32f, 0.85f)
    val bottom = tone(down, 1.48f, 0.69f, 0.85f)
    // The edge fades out downwards: a darker lower edge would make the area look like an old 3D button
    val shine = tone(up, 1.05f, 1.6f, 0.95f)
    val light = Light(shine.copy(alpha = 0.7f), shine.copy(alpha = 0f), if (dark) Color.Black else DayLight.shade)
    val line = Shadow(radius = 0.dp, spread = 1.dp, color = Color.White, alpha = if (dark) 0.08f else 0.35f)
    return lit(shape, top, bottom, light, 2.5.dp, depth, if (dark) 0.42f else 0.28f, line, slope = 0.67f)
}

/** From one corner to the other, also on wide and flat areas. [slope] is the part of the change that goes downwards. */
private data class DiagonalGradient(private val from: Color, private val to: Color, private val slope: Float) : ShaderBrush() {
    override fun createShader(size: Size): Shader {
        val x = (1f - slope) / size.width.coerceAtLeast(1f)
        val y = slope / size.height.coerceAtLeast(1f)
        val scale = 1f / (x * x + y * y)
        return LinearGradientShader(Offset.Zero, Offset(x * scale, y * scale), listOf(from, to))
    }
}

/** Small box behind an icon. */
@Composable
fun Modifier.tintedBox(shape: Shape, color: Color): Modifier {
    val strength = if (isDarkTheme) 0.24f else 0.17f
    return this
        .background(Brush.linearGradient(listOf(color.copy(alpha = strength * 0.6f), color.copy(alpha = strength))), shape)
        .border(1.dp, Color.White.copy(alpha = if (isDarkTheme) 0.08f else 0.6f), shape)
}

/** Lets a scrolling list fade out at its upper and lower end instead of being cut off. */
fun Modifier.fadingEdges(height: Dp = 12.dp): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val edge = (height.toPx() / size.height).coerceIn(0f, 0.5f)
        drawRect(
            Brush.verticalGradient(0f to Color.Transparent, edge to Color.Black, 1f - edge to Color.Black, 1f to Color.Transparent),
            blendMode = BlendMode.DstIn
        )
    }

/** One wave; sizes as a part of the width, [seconds] for one full pass. */
private class Wave(val base: Float, val rise: Float, val swing: Float, val length: Float, val seconds: Float, val start: Float, val alpha: Float)

private val Waves = listOf(
    Wave(base = 0.40f, rise = 0.34f, swing = 0.030f, length = 1.10f, seconds = 17f, start = 0.0f, alpha = 0.55f),
    Wave(base = 0.43f, rise = 0.17f, swing = 0.034f, length = 0.80f, seconds = 12f, start = 0.4f, alpha = 0.80f),
    Wave(base = 0.47f, rise = 0.10f, swing = 0.026f, length = 0.62f, seconds = 9f, start = 0.7f, alpha = 1.00f)
)

/**
 * Page background with slow waves at the top right. They move only while the page is in front, and
 * stand still if animations are turned off in Android.
 */
@Composable
fun WaveBackground(modifier: Modifier = Modifier) {
    val dark = isDarkTheme
    var seconds by remember { mutableFloatStateOf(0f) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var last = SystemClock.uptimeMillis()
            while (true) {
                delay(FRAME_MILLIS)
                val now = SystemClock.uptimeMillis()
                // Starts over after a common multiple of all passes, so that nothing jumps
                if (ValueAnimator.areAnimatorsEnabled()) seconds = (seconds + (now - last) / 1000f) % CYCLE_SECONDS
                last = now
            }
        }
    }
    val page = if (dark) listOf(Color(0xFF0C1A24), Color(0xFF0A151E), Color(0xFF102531))
    else listOf(Color(0xFFF4FAFB), Color(0xFFF1F7FA), Color(0xFFDFEDF4))
    val water = if (dark) Color(0xFF00B8AE) else Color(0xFF57BDBD)
    val strength = if (dark) 0.20f else 0.42f
    val path = remember { Path() }

    Canvas(modifier.background(Brush.verticalGradient(page))) {
        // Also on tablets and in landscape the waves stay behind the title
        val unit = minOf(size.width, 480.dp.toPx())
        val left = size.width - unit
        for (wave in Waves) {
            val phase = 2 * PI.toFloat() * (seconds / wave.seconds + wave.start)
            path.rewind()
            for (step in 0..STEPS) {
                val x = step / STEPS.toFloat()
                val y = wave.base - wave.rise * x * x * (3 - 2 * x) +
                    wave.swing * sin(2 * PI.toFloat() * x / wave.length - phase)
                if (step == 0) path.moveTo(left, y * unit) else path.lineTo(left + x * unit, y * unit)
            }
            path.lineTo(size.width, DEPTH * unit)
            path.lineTo(left, DEPTH * unit)
            path.close()
            // Fades out to the left and downwards, so that the waves have no lower edge
            drawPath(
                path,
                Brush.radialGradient(
                    listOf(water.copy(alpha = strength * wave.alpha), Color.Transparent),
                    center = Offset(size.width, 0.2f * unit),
                    radius = 0.75f * unit
                )
            )
        }
    }
}


/** The waves move by about a pixel per frame; more frames would only cost battery. */
private const val FRAME_MILLIS = 50L
private const val STEPS = 32
private const val DEPTH = 1f

/** 17 * 12 * 9 is a multiple of every pass. */
private const val CYCLE_SECONDS = 1836f
