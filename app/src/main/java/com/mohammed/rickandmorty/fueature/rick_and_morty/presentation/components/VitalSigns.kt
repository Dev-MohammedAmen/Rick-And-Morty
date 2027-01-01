package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.rememberAnimationTime
import kotlin.math.exp
import kotlin.math.sin

/** A heart monitor: a beat when alive, a flat line when dead, noise when nobody knows. */
@Composable
fun VitalSigns(
    status: String,
    color: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 2.5.dp,
    beats: Float = 1f,
    fps: Int = 60
) {
    val time = rememberAnimationTime(fps = fps)
    val signal: (Float) -> Float = when (status.lowercase()) {
        "alive" -> ::heartbeat
        "dead" -> { _ -> 0f }
        else -> ::staticNoise
    }
    val trace = remember { Path() }
    Spacer(
        modifier.drawBehind {
            val stroke = strokeWidth.toPx()
            val steps = (size.width / (1.5f * density)).toInt().coerceIn(16, 220)
            // The writing head sweeps left to right; the trace fades with its age behind it.
            val head = (time.floatValue * 0.45f / beats.coerceAtLeast(1f)).mod(1f)
            val middle = size.height * 0.58f
            val reach = size.height * 0.5f - stroke
            trace.reset()
            for (i in 0..steps) {
                val x = i / steps.toFloat()
                val y = middle - signal(x * beats) * reach
                if (i == 0) trace.moveTo(0f, y) else trace.lineTo(x * size.width, y)
            }
            val fresh = color
            val old = color.copy(alpha = color.alpha * 0.22f)
            val atEdge = lerp(old, fresh, (1f - head) * (1f - head))
            drawPath(
                trace,
                Brush.horizontalGradient(
                    0f to atEdge,
                    head to fresh,
                    (head + 0.002f).coerceAtMost(1f) to old,
                    1f to atEdge
                ),
                style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            val headPoint = Offset(head * size.width, middle - signal(head * beats) * reach)
            drawCircle(color, stroke * 2.6f, headPoint, alpha = 0.3f)
            drawCircle(color, stroke * 1.3f, headPoint)
        }
    )
}

private fun bump(x: Float, at: Float, width: Float) = exp(-((x - at) / width) * ((x - at) / width))

private fun heartbeat(position: Float): Float {
    val x = position.mod(1f)
    return 0.16f * bump(x, 0.24f, 0.045f) -
        0.22f * bump(x, 0.40f, 0.02f) +
        1.0f * bump(x, 0.46f, 0.025f) -
        0.42f * bump(x, 0.53f, 0.022f) +
        0.28f * bump(x, 0.72f, 0.06f)
}

private fun staticNoise(x: Float): Float =
    0.34f * sin(x * 31f) * sin(x * 7.3f + 1f) + 0.24f * sin(x * 67f + 2f) + 0.14f * sin(x * 113f)
