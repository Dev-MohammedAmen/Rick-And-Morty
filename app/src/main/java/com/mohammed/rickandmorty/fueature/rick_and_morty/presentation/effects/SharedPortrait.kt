package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateInt
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip

const val CARD_CORNER = 12
const val CIRCLE_CORNER = 50

/**
 * Carries a character's portrait between screens, melting its outline from [otherCorner] to
 * [corner] on the way (both are corner percentages).
 */
@Composable
fun Modifier.sharedPortrait(
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    characterId: Int,
    corner: Int,
    otherCorner: Int
): Modifier {
    if (sharedTransitionScope == null || animatedVisibilityScope == null) {
        return clip(RoundedCornerShape(corner))
    }
    return with(sharedTransitionScope) {
        val content = rememberSharedContentState(key = "character-image-$characterId")
        val percent by animatedVisibilityScope.transition.animateInt(
            transitionSpec = { spring(dampingRatio = 0.9f, stiffness = 260f) },
            label = "portraitCorner"
        ) { if (it == EnterExitState.Visible) corner else otherCorner }

        this@sharedPortrait
            .sharedElement(
                sharedContentState = content,
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = { _, _ -> spring(dampingRatio = 0.82f, stiffness = 260f) }
            )
            .clip(RoundedCornerShape(if (content.isMatchFound) percent.coerceIn(0, 50) else corner))
    }
}
