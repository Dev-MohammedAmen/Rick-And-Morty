package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.detail

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.mohammed.rickandmorty.fueature.rick_and_morty.data.data_source.local.db.entity.Character
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components.ErrorState
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components.LoadingPortal
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components.orUnknown
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.CARD_CORNER
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.CIRCLE_CORNER
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.CosmicBackground
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.DecodingText
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.LocalDeviceTilt
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.LocalReducedMotion
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.Portal
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.PortalColors
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.StatusBarFade
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.entrance
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.legibleOn
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.rememberAccent
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.sharedPortrait
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun CharacterDetailScreen(
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onBack: () -> Unit,
    viewModel: CharacterDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CharacterDetailContent(
        state = state,
        onRetry = { viewModel.onAction(CharacterDetailAction.OnRetry) },
        onBack = onBack,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope
    )
}

@Composable
fun CharacterDetailContent(
    state: CharacterDetailState,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    val scrollState = rememberScrollState()
    val accent by rememberAccent(state.image)

    Box(modifier.fillMaxSize()) {
        CosmicBackground(accent = accent, scroll = { scrollState.value.toFloat() })

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp)
        ) {
            PortalHero(
                id = state.id,
                image = state.image,
                accent = accent,
                scroll = { scrollState.value.toFloat() },
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope
            )
            val name = state.character?.name ?: state.name
            if (name.isNotBlank()) {
                DecodingText(
                    text = name,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    scrambleColor = accent.legibleOn(MaterialTheme.colorScheme.background),
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    modifier = Modifier.semantics { heading() }
                )
            }
            DetailBody(state = state, accent = accent, onRetry = onRetry)
        }

        StatusBarFade(Modifier.graphicsLayer { alpha = (scrollState.value / 120f).coerceIn(0f, 1f) })

        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(12.dp)
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.86f))
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/** The portrait hangs in the mouth of a portal lit in the character's own colour. */
@Composable
private fun PortalHero(
    id: Int,
    image: String,
    accent: Color,
    scroll: () -> Float,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?
) {
    val still = LocalReducedMotion.current || LocalInspectionMode.current
    val open = remember { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(Unit) { open.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 110f)) }
    val tilt = LocalDeviceTilt.current
    val colors = remember(accent) { PortalColors.from(accent) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(364.dp)
            .graphicsLayer {
                translationY = scroll() * 0.35f
                alpha = 1f - (scroll() / size.height * 0.8f).coerceIn(0f, 1f)
            }
    ) {
        Portal(
            colors = colors,
            modifier = Modifier
                .size(364.dp)
                .graphicsLayer {
                    scaleX = open.value
                    scaleY = open.value
                    rotationZ = (1f - open.value) * -160f
                    translationX = -tilt.value.x * 8f * density
                    translationY = tilt.value.y * 6f * density
                }
        )
        Box(
            Modifier
                .graphicsLayer {
                    translationX = tilt.value.x * 9f * density
                    translationY = -tilt.value.y * 7f * density
                }
                .size(212.dp)
        ) {
            AsyncImage(
                model = image,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .sharedPortrait(
                        sharedTransitionScope, animatedVisibilityScope,
                        id, corner = CIRCLE_CORNER, otherCorner = CARD_CORNER
                    )
                    .fillMaxSize()
                    .border(3.dp, colors.glow, CircleShape)
            )
        }
    }
}

@Composable
private fun DetailBody(state: CharacterDetailState, accent: Color, onRetry: () -> Unit) {
    val character = state.character
    when {
        character != null -> CharacterFile(character, accent)

        state.error != null -> ErrorState(error = state.error, onRetry = onRetry)

        else -> {
            // Cached characters arrive within a frame or two; a loader would only flicker.
            var waiting by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(300)
                waiting = true
            }
            if (waiting) {
                LoadingPortal(
                    caption = "Jumping dimensions…",
                    modifier = Modifier.padding(vertical = 32.dp)
                )
            }
        }
    }
}

@Composable
private fun CharacterFile(character: Character, accent: Color) {
    Column(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = listOf(character.species, character.type, character.gender)
                .filter { it.isNotBlank() && !it.equals("unknown", ignoreCase = true) }
                .joinToString(", "),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 12.dp)
        )
        VitalSignsPanel(character.status, accent, Modifier.entrance(2))
        JourneyPanel(character.origin, character.location, accent, Modifier.entrance(4))
        EpisodeMapPanel(character.episode, accent, Modifier.entrance(6))
        formatCreated(character.created)?.let {
            Text(
                text = "Added to the archive on $it",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

private fun formatCreated(created: String): String? = try {
    Instant.parse(created)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH))
} catch (_: Exception) {
    null
}
