package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** True when the user turned system animations off. Decorative motion must then stand still. */
val LocalReducedMotion = staticCompositionLocalOf { false }

/** False while the intro portal still covers the app, so entrances wait until they can be seen. */
val LocalStageReady = compositionLocalOf { true }

@Composable
fun rememberSystemReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    }
}

/**
 * A clock in seconds for continuous effects. Read it only while drawing, so a tick redraws
 * the effect without recomposing anything. Small or slow effects can ask for a lower [fps].
 */
@Composable
fun rememberAnimationTime(start: Float = 4f, fps: Int = 60): FloatState {
    val time = remember { mutableFloatStateOf(start) }
    val still = LocalReducedMotion.current || LocalInspectionMode.current
    if (!still) {
        LaunchedEffect(Unit) {
            val base = time.floatValue
            val origin = withInfiniteAnimationFrameNanos { it }
            while (true) {
                withInfiniteAnimationFrameNanos {
                    val now = base + (it - origin) / 1e9f
                    if (fps >= 60 || now - time.floatValue >= 0.9f / fps) time.floatValue = now
                }
            }
        }
    }
    return time
}

/**
 * Items tumble up into place the first time they appear. The flag is saveable so that coming
 * back from the detail screen finds them already settled, which the shared image needs.
 */
fun Modifier.entrance(index: Int): Modifier = composed {
    val still = LocalReducedMotion.current || LocalInspectionMode.current
    val ready = LocalStageReady.current
    var settled by rememberSaveable { mutableStateOf(still) }
    val progress = remember { Animatable(if (settled) 1f else 0f) }

    LaunchedEffect(ready) {
        if (ready && !settled) {
            delay(index.coerceIn(0, 6) * 55L)
            settled = true
            progress.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 180f))
        }
    }

    graphicsLayer {
        val p = progress.value
        if (p != 1f) {
            alpha = p.coerceIn(0f, 1f)
            translationY = (1f - p) * 72f * density
            rotationX = (1f - p) * -22f
            scaleX = 0.9f + 0.1f * p
            scaleY = 0.9f + 0.1f * p
            cameraDistance = 14f
        }
    }
}

/** Tips the element towards the finger while it is pressed. Never consumes the gesture. */
fun Modifier.pressTilt(maxDegrees: Float = 9f): Modifier = composed {
    val pressure = remember { Animatable(0f) }
    var point by remember { mutableStateOf(Offset.Zero) }

    pointerInput(Unit) {
        kotlinx.coroutines.coroutineScope {
            val scope = this
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                point = Offset(
                    (down.position.x / size.width - 0.5f) * 2f,
                    (down.position.y / size.height - 0.5f) * 2f
                )
                scope.launch { pressure.animateTo(1f, spring(stiffness = Spring.StiffnessMedium)) }
                waitForUpOrCancellation(PointerEventPass.Final)
                scope.launch {
                    pressure.animateTo(0f, spring(dampingRatio = 0.45f, stiffness = 260f))
                }
            }
        }
    }.graphicsLayer {
        val p = pressure.value
        rotationY = point.x * maxDegrees * p
        rotationX = -point.y * maxDegrees * p
        scaleX = 1f - 0.035f * p
        scaleY = 1f - 0.035f * p
        cameraDistance = 12f
    }
}
