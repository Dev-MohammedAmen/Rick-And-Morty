package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.list

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohammed.rickandmorty.fueature.rick_and_morty.data.data_source.local.db.entity.Character
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components.CharacterCard
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components.EmptyState
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components.ErrorState
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components.FeaturedCard
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components.LoadingPortal
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components.SearchField
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components.SkeletonCard
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components.StatusFilterRow
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.CARD_CORNER
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.CIRCLE_CORNER
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.CosmicBackground
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.Portal
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.PortalColors
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.StatusBarFade
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.entrance
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.rememberAccent
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.sharedPortrait
import kotlinx.coroutines.flow.drop
import kotlin.math.absoluteValue

private const val FEATURED_COUNT = 6
private const val LOAD_AHEAD = 6
private val ScreenPadding = 16.dp
private val PagerPeek = 58.dp

@Composable
fun CharacterListScreen(
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onCharacterClick: (Character) -> Unit,
    onRandomCharacter: () -> Unit,
    viewModel: CharacterListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CharacterListContent(
        state = state,
        onSearchChanged = { viewModel.onAction(CharacterListAction.OnSearchChanged(it)) },
        onStatusFilterChanged = { viewModel.onAction(CharacterListAction.OnStatusFilterChanged(it)) },
        onRetry = { viewModel.onAction(CharacterListAction.OnRetry) },
        onLoadMore = { viewModel.onAction(CharacterListAction.OnNextPageRequested) },
        onCharacterClick = onCharacterClick,
        onRandomCharacter = onRandomCharacter,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope
    )
}

@Composable
fun CharacterListContent(
    state: CharacterListState,
    onSearchChanged: (String) -> Unit,
    onStatusFilterChanged: (StatusFilter) -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onCharacterClick: (Character) -> Unit,
    onRandomCharacter: () -> Unit,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    val gridState = rememberLazyGridState()
    val exploring = state.search.isBlank() && state.statusFilter == StatusFilter.All
    val featured = if (exploring) state.characters.take(FEATURED_COUNT) else emptyList()
    val gridCharacters = state.characters.drop(featured.size)
    val pagerState = rememberPagerState { featured.size }

    // The room takes on the colour of whoever is on stage.
    val accent by rememberAccent(
        featured.getOrNull(pagerState.currentPage)?.image ?: gridCharacters.firstOrNull()?.image
    )
    val portalColors = remember(accent) { PortalColors.from(accent) }

    val shouldLoadMore by remember {
        derivedStateOf {
            val last = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = gridState.layoutInfo.totalItemsCount
            total > 0 && last >= total - LOAD_AHEAD
        }
    }
    LaunchedEffect(shouldLoadMore, state.characters.size) {
        if (shouldLoadMore) onLoadMore()
    }

    val refreshing = state.loading && state.characters.isNotEmpty()
    val contentAlpha by animateFloatAsState(if (refreshing) 0.45f else 1f, label = "refreshing")

    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val direction = LocalLayoutDirection.current
    val start = insets.calculateStartPadding(direction) + ScreenPadding
    val end = insets.calculateEndPadding(direction) + ScreenPadding

    Box(modifier.fillMaxSize()) {
        CosmicBackground(accent = accent, scroll = { gridState.travelled() })

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 150.dp),
            state = gridState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = start,
                end = end,
                top = insets.calculateTopPadding(),
                bottom = insets.calculateBottomPadding() + 24.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            fullWidth("header") {
                Header(
                    portalColors = portalColors,
                    scroll = { gridState.travelled() },
                    onRandomCharacter = onRandomCharacter
                )
            }
            fullWidth("search") { SearchField(value = state.search, onValueChange = onSearchChanged) }
            fullWidth("filters") {
                StatusFilterRow(
                    selected = state.statusFilter,
                    onSelect = onStatusFilterChanged,
                    contentPadding = ScreenPadding,
                    modifier = Modifier.bleed(ScreenPadding)
                )
            }

            when {
                state.loading && state.characters.isEmpty() -> skeletons(exploring)

                state.error != null && state.characters.isEmpty() -> fullWidth("error") {
                    ErrorState(error = state.error, onRetry = onRetry)
                }

                state.characters.isEmpty() -> fullWidth("empty") {
                    EmptyState(
                        title = "Nobody's home, Morty",
                        message = "No one in the multiverse matches that. Try another name or status."
                    )
                }

                else -> {
                    if (featured.isNotEmpty()) {
                        fullWidth("featured") {
                            FeaturedCarousel(
                                characters = featured,
                                pagerState = pagerState,
                                onCharacterClick = onCharacterClick,
                                sharedTransitionScope = sharedTransitionScope,
                                animatedVisibilityScope = animatedVisibilityScope,
                                modifier = Modifier
                                    .graphicsLayer { alpha = contentAlpha }
                                    .entrance(1)
                            )
                        }
                    }
                    itemsIndexed(
                        items = gridCharacters,
                        key = { _, character -> character.id },
                        contentType = { _, _ -> "character" }
                    ) { index, character ->
                        CharacterCard(
                            character = character,
                            onClick = { onCharacterClick(character) },
                            modifier = Modifier
                                .animateItem(fadeInSpec = null)
                                .graphicsLayer { alpha = contentAlpha }
                                .entrance(if (index < 4) index + 1 else index % 2),
                            imageModifier = Modifier.sharedPortrait(
                                sharedTransitionScope, animatedVisibilityScope,
                                character.id, corner = CARD_CORNER, otherCorner = CIRCLE_CORNER
                            )
                        )
                    }
                    if (state.loadingMore) {
                        fullWidth("more") {
                            Box(Modifier.padding(12.dp), contentAlignment = Alignment.Center) {
                                LoadingPortal(colors = portalColors)
                            }
                        }
                    }
                }
            }
        }

        val scrolled by remember { derivedStateOf { gridState.canScrollBackward } }
        val fade by animateFloatAsState(if (scrolled) 1f else 0f, label = "statusBarFade")
        StatusBarFade(Modifier.graphicsLayer { alpha = fade })
    }
}

private fun LazyGridScope.fullWidth(key: String, content: @Composable () -> Unit) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }, contentType = key) { content() }
}

private fun LazyGridScope.skeletons(withFeatured: Boolean) {
    if (withFeatured) {
        fullWidth("featured-skeleton") {
            SkeletonCard(
                Modifier
                    .padding(horizontal = PagerPeek - ScreenPadding)
                    .fillMaxWidth()
                    .aspectRatio(0.84f),
                MaterialTheme.shapes.extraLarge
            )
        }
    }
    items(count = 6, key = { "skeleton-$it" }) { SkeletonCard(Modifier.aspectRatio(0.76f)) }
}

/** Pixels scrolled so far. Approximate past the first rows, which is all a backdrop needs. */
private fun LazyGridState.travelled(): Float =
    firstVisibleItemIndex * 320f + firstVisibleItemScrollOffset

@Composable
private fun Header(
    portalColors: PortalColors,
    scroll: () -> Float,
    onRandomCharacter: () -> Unit
) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(204.dp)
    ) {
        Portal(
            colors = portalColors,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 62.dp)
                .size(236.dp)
                .graphicsLayer {
                    translationY = scroll() * 0.4f
                    val shrink = 1f - (scroll() / size.height * 0.3f).coerceIn(0f, 0.5f)
                    scaleX = shrink
                    scaleY = shrink
                }
        )
        Column(
            Modifier
                .align(Alignment.CenterStart)
                .padding(start = 4.dp)
        ) {
            Text(
                text = "Rick &\nMorty",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onRandomCharacter,
                modifier = Modifier.height(48.dp),
                contentPadding = PaddingValues(horizontal = 18.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text("Surprise me")
            }
        }
    }
}

/** Widens the element past its parent's side padding, so that swiped cards reach the screen edge. */
private fun Modifier.bleed(side: Dp) = layout { measurable, constraints ->
    val extra = side.roundToPx()
    val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = constraints.maxWidth + extra * 2))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-extra, 0) }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FeaturedCarousel(
    characters: List<Character>,
    pagerState: PagerState,
    onCharacterClick: (Character) -> Unit,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .drop(1)
            .collect { haptics.performHapticFeedback(HapticFeedbackType.SegmentTick) }
    }

    HorizontalPager(
        state = pagerState,
        contentPadding = PaddingValues(horizontal = PagerPeek),
        beyondViewportPageCount = 1,
        key = { characters.getOrNull(it)?.id ?: -it },
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .bleed(ScreenPadding)
            .padding(vertical = 8.dp)
    ) { page ->
        val character = characters.getOrNull(page) ?: return@HorizontalPager
        val offset = { pagerState.getOffsetDistanceInPages(page) }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            FeaturedCard(
                character = character,
                pageOffset = offset,
                onClick = { onCharacterClick(character) },
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
                    .aspectRatio(0.84f)
                    .graphicsLayer {
                        // Cards stand around the viewer like the walls of a round room.
                        val distance = offset().coerceIn(-1f, 1f)
                        rotationY = distance * -30f
                        val scale = 1f - distance.absoluteValue * 0.14f
                        scaleX = scale
                        scaleY = scale
                        alpha = 1f - distance.absoluteValue * 0.45f
                        translationX = distance * -34f * density
                        cameraDistance = 14f
                    },
                imageModifier = Modifier.sharedPortrait(
                    sharedTransitionScope, animatedVisibilityScope,
                    character.id, corner = CARD_CORNER, otherCorner = CIRCLE_CORNER
                )
            )
        }
    }
}
