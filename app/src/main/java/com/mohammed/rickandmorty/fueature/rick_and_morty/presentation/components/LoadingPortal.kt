package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mohammed.rickandmorty.R
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.Portal
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.PortalColors

@Composable
fun LoadingPortal(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    caption: String? = null,
    colors: PortalColors = PortalColors.Classic
) {
    Column(
        modifier = modifier.semantics { if (caption == null) contentDescription = "Loading" },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (caption == null) {
            Portal(Modifier.size(size), colors)
        } else {
            Mascot(R.drawable.ic_chibi_morty, size = size * 2.2f)
            Spacer(Modifier.height(8.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** An empty card with a band of portal light sweeping across it. */
@Composable
fun SkeletonCard(modifier: Modifier = Modifier, shape: Shape = MaterialTheme.shapes.large) {
    val sweep by rememberInfiniteTransition(label = "skeleton").animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing)),
        label = "sweep"
    )
    val base = MaterialTheme.colorScheme.surfaceVariant
    val light = MaterialTheme.colorScheme.primary
    Box(
        modifier
            .clip(shape)
            .drawBehind {
                drawRect(base.copy(alpha = 0.7f))
                val x = sweep * size.width
                drawRect(
                    Brush.linearGradient(
                        listOf(light.copy(alpha = 0f), light.copy(alpha = 0.22f), light.copy(alpha = 0f)),
                        start = Offset(x - size.width * 0.5f, 0f),
                        end = Offset(x + size.width * 0.5f, size.height * 0.4f)
                    )
                )
            }
    ) { Spacer(Modifier.fillMaxSize()) }
}
