package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import kotlinx.coroutines.delay
import kotlin.random.Random

private const val GLYPHS = "ABDEFGHKNRSTXZ0123456789#%&*<>/"

/**
 * Text that arrives scrambled, as if tuned in from another dimension, and locks on letter by
 * letter. The final text is laid out from the start, so nothing around it moves.
 */
@Composable
fun DecodingText(
    text: String,
    style: TextStyle,
    color: Color,
    scrambleColor: Color,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start,
    maxLines: Int = 2
) {
    val still = LocalReducedMotion.current || LocalInspectionMode.current
    var decoded by rememberSaveable(text) { mutableStateOf(still) }
    var locked by remember(text) { mutableStateOf(if (decoded) text.length else 0) }
    var seed by remember { mutableStateOf(0) }

    LaunchedEffect(text) {
        if (decoded) return@LaunchedEffect
        delay(180)
        // Driven by the clock rather than by steps, so a slow phone is not kept waiting.
        val perLetter = (620f / text.length.coerceAtLeast(1)).coerceIn(18f, 60f)
        val start = withFrameMillis { it }
        while (locked < text.length) {
            locked = withFrameMillis { ((it - start) / perLetter).toInt() }.coerceAtMost(text.length)
            seed++
        }
        decoded = true
    }

    Box(modifier) {
        val done = locked >= text.length
        Text(
            text = text,
            style = style,
            color = color,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.alpha(if (done) 1f else 0f)
        )
        if (!done) {
            val random = Random(seed)
            Text(
                text = buildAnnotatedString {
                    append(text.take(locked))
                    withStyle(SpanStyle(color = scrambleColor)) {
                        text.drop(locked).forEach {
                            append(if (it.isWhitespace()) it else GLYPHS[random.nextInt(GLYPHS.length)])
                        }
                    }
                },
                style = style,
                color = color,
                textAlign = textAlign,
                maxLines = maxLines,
                modifier = Modifier
                    .matchParentSize()
                    .clearAndSetSemantics {}
            )
        }
    }
}
