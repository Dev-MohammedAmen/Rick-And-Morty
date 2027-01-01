package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.navigation

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlin.random.Random
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.detail.CharacterDetailScreen
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.list.CharacterListScreen

private const val TRANSITION_DURATION = 420

/** Characters published by the API, numbered from 1 without gaps. */
private const val KNOWN_CHARACTERS = 826

@Composable
fun RickAndMortyNavHost(
    sharedTransitionScope: SharedTransitionScope,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = CharactersRoute,
        modifier = modifier,
        // Going deeper flies the camera forward through the portal; back pulls it out again.
        enterTransition = {
            scaleIn(tween(TRANSITION_DURATION), initialScale = 0.86f) + fadeIn(tween(TRANSITION_DURATION))
        },
        exitTransition = {
            scaleOut(tween(TRANSITION_DURATION), targetScale = 1.18f) + fadeOut(tween(TRANSITION_DURATION / 2))
        },
        popEnterTransition = {
            scaleIn(tween(TRANSITION_DURATION), initialScale = 1.18f) + fadeIn(tween(TRANSITION_DURATION))
        },
        popExitTransition = {
            scaleOut(tween(TRANSITION_DURATION), targetScale = 0.86f) + fadeOut(tween(TRANSITION_DURATION / 2))
        }
    ) {
        composable<CharactersRoute> {
            CharacterListScreen(
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = this,
                onCharacterClick = { character ->
                    navController.navigate(
                        CharacterDetailRoute(
                            id = character.id,
                            name = character.name,
                            image = character.image
                        )
                    )
                },
                onRandomCharacter = {
                    val id = Random.nextInt(1, KNOWN_CHARACTERS + 1)
                    navController.navigate(
                        CharacterDetailRoute(
                            id = id,
                            name = "",
                            image = "https://rickandmortyapi.com/api/character/avatar/$id.jpeg"
                        )
                    )
                }
            )
        }
        composable<CharacterDetailRoute> {
            CharacterDetailScreen(
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = this,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
