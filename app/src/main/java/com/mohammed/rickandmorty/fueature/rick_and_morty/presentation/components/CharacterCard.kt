package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mohammed.rickandmorty.fueature.rick_and_morty.data.data_source.local.db.entity.Character
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.LocalDeviceTilt
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.pressTilt
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.rememberAccent

private val GridShape = RoundedCornerShape(24.dp)
private val FeaturedShape = RoundedCornerShape(36.dp)

/** A grid portrait. */
@Composable
fun CharacterCard(
    character: Character,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    imageModifier: Modifier = Modifier
) {
    Portrait(
        character = character,
        onClick = onClick,
        shape = GridShape,
        nameStyle = MaterialTheme.typography.titleMedium,
        contentPadding = 14.dp,
        modifier = modifier.aspectRatio(0.76f),
        imageModifier = imageModifier
    )
}

/** The large carousel card. [pageOffset] is its distance from the centre, in pages. */
@Composable
fun FeaturedCard(
    character: Character,
    pageOffset: () -> Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    imageModifier: Modifier = Modifier
) {
    val tilt = LocalDeviceTilt.current
    Portrait(
        character = character,
        onClick = onClick,
        shape = FeaturedShape,
        nameStyle = MaterialTheme.typography.displaySmall,
        contentPadding = 22.dp,
        modifier = modifier,
        imageModifier = imageModifier,
        // The artwork slides behind the card's window, against the swipe and the phone's lean.
        artwork = Modifier.graphicsLayer {
            scaleX = 1.14f
            scaleY = 1.14f
            translationX = -pageOffset().coerceIn(-1f, 1f) * size.width * 0.07f - tilt.value.x * 9f * density
            translationY = tilt.value.y * 7f * density
        }
    )
}

@Composable
private fun Portrait(
    character: Character,
    onClick: () -> Unit,
    shape: Shape,
    nameStyle: TextStyle,
    contentPadding: Dp,
    modifier: Modifier,
    imageModifier: Modifier,
    artwork: Modifier = Modifier
) {
    val accent by rememberAccent(character.image)

    Box(
        modifier = modifier
            .pressTilt()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClickLabel = "Open ${character.name}", onClick = onClick)
    ) {
        Box(
            imageModifier
                .fillMaxSize()
                .clip(shape)
        ) {
            AsyncImage(
                model = character.image,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = artwork.fillMaxSize()
            )
        }
        Scrim(accent)
        Box(
            Modifier
                .fillMaxSize()
                .border(
                    1.5.dp,
                    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.28f), accent.copy(alpha = 0.85f))),
                    shape
                )
        )
        StatusBadge(
            status = character.status,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(contentPadding * 0.75f)
        )
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .padding(contentPadding)
        ) {
            Text(
                text = character.name,
                style = nameStyle,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = character.species.orUnknown(),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.86f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BoxScope.Scrim(accent: Color) {
    val ink = Color(0xFF0A0818)
    Box(
        Modifier
            .matchParentSize()
            .background(
                Brush.verticalGradient(
                    0.42f to Color.Transparent,
                    0.72f to ink.copy(alpha = 0.72f),
                    1f to ink.copy(alpha = 0.96f)
                )
            )
            .background(
                Brush.verticalGradient(0.6f to Color.Transparent, 1f to accent.copy(alpha = 0.22f))
            )
    )
}
