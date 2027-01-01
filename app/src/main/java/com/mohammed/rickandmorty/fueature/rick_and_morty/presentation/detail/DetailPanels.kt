package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.detail

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components.GlassPanel
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components.VitalSigns
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components.orUnknown
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components.statusColor
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.LocalReducedMotion
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.LocalStageReady
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.legibleOn
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.rememberAnimationTime

@Composable
fun VitalSignsPanel(status: String, accent: Color, modifier: Modifier = Modifier) {
    val color = statusColor(status)
    GlassPanel(title = "Vital signs", accent = accent, modifier = modifier) {
        VitalSigns(
            status = status,
            color = color,
            beats = 3f,
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = status.orUnknown(),
                style = MaterialTheme.typography.headlineMedium,
                color = color,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = when (status.lowercase()) {
                    "alive" -> "Still kicking"
                    "dead" -> "Flatlined"
                    else -> "Signal lost"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Where they come from and where they were last seen, joined by a wormhole. */
@Composable
fun JourneyPanel(origin: String, location: String, accent: Color, modifier: Modifier = Modifier) {
    val time = rememberAnimationTime()
    val path = remember { Path() }
    val measure = remember { PathMeasure() }
    val destination = MaterialTheme.colorScheme.secondary
    val line = MaterialTheme.colorScheme.onSurfaceVariant
    val traveller = MaterialTheme.colorScheme.onSurface

    GlassPanel(title = "Journey", accent = accent, modifier = modifier) {
        Spacer(
            Modifier
                .fillMaxWidth()
                .height(104.dp)
                .drawBehind {
                    val t = time.floatValue
                    val radius = 25.dp.toPx()
                    val from = Offset(radius * 1.8f, size.height - radius * 1.35f)
                    val to = Offset(size.width - radius * 1.8f, size.height - radius * 1.35f)
                    path.reset()
                    path.moveTo(from.x, from.y)
                    path.cubicTo(size.width * 0.33f, -size.height * 0.28f, size.width * 0.67f, -size.height * 0.28f, to.x, to.y)
                    drawPath(
                        path, line.copy(alpha = 0.7f),
                        style = Stroke(
                            2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(
                                floatArrayOf(4.dp.toPx(), 7.dp.toPx()), -t * 18.dp.toPx()
                            )
                        )
                    )
                    measure.setPath(path, false)
                    // A short comet of dots flies the route and rests briefly at the far end.
                    val lead = (t / 3.2f).mod(1f) * 1.25f
                    repeat(9) { i ->
                        val at = lead - i * 0.016f
                        if (at in 0f..1f) {
                            drawCircle(
                                traveller,
                                radius = (4.5f - i * 0.4f) * density,
                                center = measure.getPosition(at * measure.length),
                                alpha = 1f - i / 9f
                            )
                        }
                    }
                    planet(from, radius, accent, origin.isUnknown(), ring = false)
                    planet(to, radius, destination, location.isUnknown(), ring = true)
                }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Place("Origin", origin, TextAlign.Start, Modifier.weight(1f))
            Place("Last seen", location, TextAlign.End, Modifier.weight(1f))
        }
    }
}

private fun String.isUnknown() = isBlank() || equals("unknown", ignoreCase = true)

private fun DrawScope.planet(at: Offset, radius: Float, color: Color, unknown: Boolean, ring: Boolean) {
    if (unknown) {
        // Nobody knows this place: an outline where a planet should be.
        drawCircle(color.copy(alpha = 0.16f), radius, at)
        drawCircle(
            color, radius, at,
            style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 5.dp.toPx())))
        )
        return
    }
    drawCircle(
        Brush.radialGradient(
            0.55f to color.copy(alpha = 0.4f), 1f to Color.Transparent, center = at, radius = radius * 1.7f
        ),
        radius * 1.7f, at
    )
    drawCircle(
        Brush.radialGradient(
            0f to lerp(color, Color.White, 0.55f),
            0.5f to color,
            1f to lerp(color, Color(0xFF0A0818), 0.65f),
            center = at - Offset(radius * 0.35f, radius * 0.4f),
            radius = radius * 1.6f
        ),
        radius, at
    )
    if (ring) {
        rotate(-18f, at) {
            drawOval(
                lerp(color, Color.White, 0.5f),
                topLeft = at - Offset(radius * 1.65f, radius * 0.42f),
                size = Size(radius * 3.3f, radius * 0.84f),
                style = Stroke(2.5.dp.toPx())
            )
        }
    }
}

@Composable
private fun Place(label: String, name: String, align: TextAlign, modifier: Modifier) {
    Column(modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = align,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = name.orUnknown(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = align,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Every episode of the show, one cell each; the ones this character appears in light up. */
@Composable
fun EpisodeMapPanel(episodes: List<Int>, accent: Color, modifier: Modifier = Modifier) {
    val still = LocalReducedMotion.current || LocalInspectionMode.current
    val ready = LocalStageReady.current
    val wave = remember { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(ready) {
        if (ready) wave.animateTo(1f, tween(1500, delayMillis = 450, easing = LinearOutSlowInEasing))
    }
    val appearances = remember(episodes) { episodes.toSet() }
    val dim = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val lit = accent.legibleOn(MaterialTheme.colorScheme.surface, 3f)
    val columns = EpisodeGuide.seasonLengths.max()

    GlassPanel(title = "Appearances", accent = accent, modifier = modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "${appearances.size}",
                style = MaterialTheme.typography.displayMedium,
                color = accent.legibleOn(MaterialTheme.colorScheme.surface),
                modifier = Modifier.alignByBaseline()
            )
            Text(
                text = "of ${EpisodeGuide.total} episodes",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .alignByBaseline()
            )
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.clearAndSetSemantics {
                contentDescription = if (appearances.isEmpty()) {
                    "No episode data"
                } else {
                    "Appears in " + appearances.sorted().joinToString { EpisodeGuide.label(it) }
                }
            }
        ) {
            EpisodeGuide.seasonLengths.forEachIndexed { season, length ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "S${season + 1}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(28.dp)
                    )
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        repeat(columns) { column ->
                            val exists = column < length
                            val number = EpisodeGuide.firstOf(season) + column
                            val on = exists && number in appearances
                            Spacer(
                                Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .drawBehind {
                                        if (!exists) return@drawBehind
                                        val corner = CornerRadius(size.width * 0.28f)
                                        drawRoundRect(dim, cornerRadius = corner)
                                        if (on) {
                                            // The light runs diagonally from the first episode to the last.
                                            val turn = (column + season * 2f) / (columns + 8f)
                                            val p = ((wave.value * 1.35f - turn) / 0.35f).coerceIn(0f, 1f)
                                            val side = size.width * (0.3f + 0.7f * p)
                                            drawRoundRect(
                                                lerp(Color.White, lit, p),
                                                topLeft = Offset((size.width - side) / 2f, (size.height - side) / 2f),
                                                size = Size(side, side),
                                                cornerRadius = corner,
                                                alpha = p
                                            )
                                        }
                                    }
                            )
                        }
                    }
                }
            }
        }
        if (appearances.isNotEmpty()) {
            Text(
                text = if (appearances.size == 1) {
                    "Only seen in ${EpisodeGuide.label(appearances.first())}"
                } else {
                    "First seen in ${EpisodeGuide.label(appearances.min())}, last in ${EpisodeGuide.label(appearances.max())}"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
