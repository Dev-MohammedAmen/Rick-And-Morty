package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.Portal

/** A mascot leaning out of a portal, for the moments when there is nothing else to show. */
@Composable
fun Mascot(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    size: Dp = 232.dp,
    portal: Boolean = true,
    bob: Boolean = true,
    contentDescription: String? = null
) {
    val transition = rememberInfiniteTransition(label = "mascot")
    val dy by transition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "mascotBob"
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        if (portal) Portal(Modifier.fillMaxSize())
        Image(
            painter = painterResource(id),
            contentDescription = contentDescription,
            modifier = Modifier
                .fillMaxSize(if (portal) 0.52f else 1f)
                .graphicsLayer { if (bob) translationY = dy * density }
        )
    }
}
