package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.rememberGraphicsLayer
import com.mohammed.rickandmorty.ui.theme.LocalDarkTheme
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private class Star(val x: Float, val y: Float, val depth: Float, val phase: Float)

/**
 * Space behind every screen: slow clouds of [accent] light and a star field with real depth.
 * Stars drift with [scroll] and with the tilt of the phone, near ones further than far ones.
 */
@Composable
fun CosmicBackground(
    accent: Color,
    modifier: Modifier = Modifier,
    scroll: () -> Float = { 0f }
) {
    val time = rememberAnimationTime(fps = 30)
    val clouds = rememberGraphicsLayer()
    val tilt = LocalDeviceTilt.current
    val dark = LocalDarkTheme.current
    val base = MaterialTheme.colorScheme.background
    val starColor = MaterialTheme.colorScheme.onBackground
    val cool = MaterialTheme.colorScheme.secondary
    val warm = MaterialTheme.colorScheme.tertiary
    val light = animateColorAsState(accent, tween(900), label = "ambient")
    val stars = remember {
        val random = Random(137)
        List(80) { Star(random.nextFloat(), random.nextFloat(), random.nextFloat(), random.nextFloat() * 6.28f) }
    }

    Spacer(
        modifier
            .fillMaxSize()
            .drawBehind {
                val t = time.floatValue
                val lean = tilt.value
                val strength = if (dark) 1f else 0.62f
                // Nothing here has an edge, so a tenth of the resolution is plenty.
                drawLowResolution(clouds, factor = 10f) {
                    drawRect(base)
                    cloud(light.value.copy(alpha = 0.42f * strength), 0.5f + 0.18f * sin(t * 0.21f) + lean.x * 0.06f, 0.10f + 0.05f * cos(t * 0.17f), 0.95f)
                    cloud(cool.copy(alpha = 0.13f * strength), 0.02f + 0.1f * cos(t * 0.13f), 0.62f + 0.08f * sin(t * 0.19f), 0.8f)
                    cloud(warm.copy(alpha = 0.14f * strength), 0.98f + 0.08f * sin(t * 0.16f), 0.88f + 0.06f * cos(t * 0.12f), 0.85f)
                }

                val offset = scroll()
                stars.forEach { star ->
                    val near = 0.25f + star.depth
                    val x = star.x * size.width + lean.x * near * 22f * density
                    val y = (star.y * size.height - offset * near * 0.16f + lean.y * near * 14f * density)
                        .mod(size.height)
                    val twinkle = 0.55f + 0.45f * sin(t * (0.6f + star.depth) + star.phase)
                    drawCircle(
                        color = starColor,
                        radius = (0.5f + star.depth * star.depth * 1.3f) * density,
                        center = Offset(x, y),
                        alpha = twinkle * if (dark) 0.75f else 0.22f
                    )
                }
            }
    )
}

/** Fades scrolled content out behind the status bar, so its icons stay readable. */
@Composable
fun StatusBarFade(modifier: Modifier = Modifier) {
    val base = MaterialTheme.colorScheme.background
    Spacer(
        modifier
            .fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars)
            .background(Brush.verticalGradient(0f to base, 0.6f to base.copy(alpha = 0.85f), 1f to base.copy(alpha = 0f)))
    )
}

private fun DrawScope.cloud(color: Color, x: Float, y: Float, radius: Float) {
    val center = Offset(x * size.width, y * size.height)
    val r = radius * size.width
    drawCircle(
        Brush.radialGradient(
            0f to color,
            0.5f to color.copy(alpha = color.alpha * 0.4f),
            1f to color.copy(alpha = 0f),
            center = center,
            radius = r
        ),
        radius = r,
        center = center
    )
}
