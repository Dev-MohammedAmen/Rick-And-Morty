package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.mohammed.rickandmorty.ui.theme.PortalGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * The opening shot: a portal tears open, then swallows the camera and leaves the app behind it.
 * A tap goes straight to the last part.
 */
@Composable
fun PortalIntro(onReveal: () -> Unit, onFinished: () -> Unit, modifier: Modifier = Modifier) {
    val open = remember { Animatable(0f) }
    val title = remember { Animatable(0f) }
    val dive = remember { Animatable(0f) }
    var reach by remember { mutableFloatStateOf(0f) }
    var skipped by remember { mutableStateOf(false) }
    val reveal by rememberUpdatedState(onReveal)
    val finished by rememberUpdatedState(onFinished)

    LaunchedEffect(skipped) {
        if (!skipped) {
            // Let the app behind finish its first heavy frames, or the opening would stutter.
            repeat(6) { withFrameNanos { } }
            launch { open.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 90f)) }
            delay(420)
            launch { title.animateTo(1f, tween(500, easing = FastOutSlowInEasing)) }
            delay(1150)
        }
        launch { title.animateTo(0f, tween(160)) }
        launch {
            delay(140)
            reveal()
        }
        dive.animateTo(1f, tween(820, easing = CubicBezierEasing(0.7f, 0f, 0.3f, 1f)))
        finished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { reach = maxOf(it.width, it.height).toFloat() }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClickLabel = "Skip intro"
            ) { skipped = true }
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                // Burn a growing hole through everything drawn above; the app shows through it.
                val hole = holeRadius(dive.value, reach)
                if (hole > 0f) {
                    drawCircle(
                        Brush.radialGradient(
                            0f to Color.Black,
                            0.82f to Color.Black,
                            1f to Color.Transparent,
                            center = center,
                            radius = hole
                        ),
                        radius = hole,
                        blendMode = BlendMode.DstOut
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        CosmicBackground(accent = PortalGreen)
        Portal(
            Modifier
                .size(300.dp)
                .graphicsLayer {
                    // Grow with the hole, so that a rim of liquid always surrounds it.
                    val body = size.minDimension / 2f * PORTAL_BODY
                    val scale = open.value.coerceAtLeast(0f) + holeRadius(dive.value, reach) * 1.35f / body
                    scaleX = scale
                    scaleY = scale
                    rotationZ = (1f - open.value) * -140f
                }
        )
        Text(
            text = "Rick & Morty",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .offset { IntOffset(0, 200.dp.roundToPx()) }
                .graphicsLayer {
                    alpha = title.value
                    translationY = (1f - title.value) * 28f * density
                }
        )
    }
}

/** Radius of the opening for a screen whose long side is [reach]; at 1 it clears the corners. */
private fun holeRadius(progress: Float, reach: Float): Float =
    ((progress - 0.12f) / 0.88f).coerceAtLeast(0f) * 0.74f * reach
