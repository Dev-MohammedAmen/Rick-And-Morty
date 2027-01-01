package com.mohammed.rickandmorty.screenshots

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import coil3.ImageLoader
import coil3.SingletonImageLoader
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.RoborazziTaskType
import com.github.takahirom.roborazzi.captureRoboImage
import com.mohammed.rickandmorty.fueature.rick_and_morty.data.data_source.local.db.entity.Character
import com.mohammed.rickandmorty.fueature.rick_and_morty.data.util.Error
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.detail.CharacterDetailContent
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.detail.CharacterDetailState
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.LocalShaderPortals
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.PortalIntro
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.list.CharacterListContent
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.list.CharacterListState
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.list.StatusFilter
import com.mohammed.rickandmorty.ui.theme.RickAndMortyTheme
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.ConscryptMode
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * Renders the README gallery without a device. Portraits come from the network, so it only
 * runs when asked: `./gradlew testDebugUnitTest --tests "*ScreenshotGenerator" -Pscreenshots`
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk = [34], qualifiers = "w400dp-h860dp-xhdpi", application = android.app.Application::class)
class ScreenshotGenerator {

    @get:Rule
    val compose = createComposeRule()

    @Before
    fun onlyOnRequest() {
        assumeTrue(System.getProperty("screenshots") == "true")
        SingletonImageLoader.setUnsafe(
            ImageLoader.Builder(ApplicationProvider.getApplicationContext())
                .build()
        )
    }

    @Test fun homeDark() = shoot("home-dark", true) { List(home) }
    @Test fun homeLight() = shoot("home-light", false) { List(home) }
    @Test fun gridDark() = shoot("grid-dark", true, scroll = true) { List(home) }
    @Test fun gridLight() = shoot("grid-light", false, scroll = true) { List(home) }
    @Test fun searchDark() = shoot("search-dark", true) { List(search) }
    @Test fun searchLight() = shoot("search-light", false) { List(search) }
    @Test fun loadingDark() = shoot("loading-dark", true) { List(CharacterListState(loading = true)) }
    @Test fun loadingLight() = shoot("loading-light", false) { List(CharacterListState(loading = true)) }
    @Test fun errorDark() = shoot("error-dark", true) { List(CharacterListState(error = Error.Remote.NoInternet)) }
    @Test fun errorLight() = shoot("error-light", false) { List(CharacterListState(error = Error.Remote.NoInternet)) }
    @Test fun detailDark() = shoot("detail-dark", true) { Detail(cast[0]) }
    @Test fun detailLight() = shoot("detail-light", false) { Detail(cast[0]) }
    @Test fun dossierDark() = shoot("dossier-dark", true, scroll = true) { Detail(cast[2]) }
    @Test fun dossierLight() = shoot("dossier-light", false, scroll = true) { Detail(cast[2]) }

    @Test fun introOpening() = shoot("intro-open", true, millis = 1400) { Intro() }
    @Test fun introDive() = shoot("intro-dive", true, millis = 2020) { Intro() }

    @OptIn(ExperimentalRoborazziApi::class, ExperimentalTestApi::class)
    private fun shoot(
        name: String,
        dark: Boolean,
        scroll: Boolean = false,
        millis: Long = 4000,
        content: @Composable () -> Unit
    ) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            // Robolectric hands shaders corrupted uniforms, so the gallery shows the canvas portal.
            CompositionLocalProvider(LocalShaderPortals provides false) {
                RickAndMortyTheme(darkTheme = dark, content = content)
            }
        }
        val timed = millis < 4000
        if (timed) {
            compose.mainClock.advanceTimeBy(millis)
        } else {
            // Real time for the portraits to download, test time for the motion to play out.
            repeat(20) {
                compose.mainClock.advanceTimeBy(200)
                Thread.sleep(150)
                ShadowLooper.idleMainLooper()
            }
        }
        if (scroll) {
            compose.onRoot().performTouchInput { swipeUp(startY = height * 0.92f, endY = height * 0.12f, durationMillis = 500) }
            repeat(26) {
                compose.mainClock.advanceTimeBy(200)
                Thread.sleep(150)
                ShadowLooper.idleMainLooper()
            }
        }
        compose.onRoot().captureRoboImage(
            filePath = "../docs/screenshots/$name.png",
            roborazziOptions = RoborazziOptions(taskType = RoborazziTaskType.Record)
        )
    }

    @Composable
    private fun List(state: CharacterListState) = CharacterListContent(
        state = state,
        onSearchChanged = {},
        onStatusFilterChanged = {},
        onRetry = {},
        onLoadMore = {},
        onCharacterClick = {},
        onRandomCharacter = {}
    )

    @Composable
    private fun Detail(character: Character) = CharacterDetailContent(
        state = CharacterDetailState(character.id, character.name, character.image, character, loading = false),
        onRetry = {},
        onBack = {}
    )

    @Composable
    private fun Intro() {
        List(home)
        PortalIntro(onReveal = {}, onFinished = {})
    }

    private val cast = listOf(
        character(1, "Rick Sanchez", "Alive", "Human", "Earth (C-137)", "Citadel of Ricks", (1..51).toList()),
        character(2, "Morty Smith", "Alive", "Human", "unknown", "Citadel of Ricks", (1..51).toList()),
        character(47, "Birdperson", "Alive", "Alien", "Bird World", "Planet Squanch", listOf(11, 16, 21, 22, 27, 41)),
        character(242, "Mr. Meeseeks", "unknown", "Humanoid", "Mr. Meeseeks Box", "unknown", listOf(5)),
        character(265, "Pickle Rick", "Alive", "unknown", "Earth (Replacement Dimension)", "Earth (Replacement Dimension)", listOf(24)),
        character(3, "Summer Smith", "Alive", "Human", "Earth (Replacement Dimension)", "Earth (Replacement Dimension)", (6..51).toList()),
        character(4, "Beth Smith", "Alive", "Human", "Earth (Replacement Dimension)", "Earth (Replacement Dimension)", (6..51).toList()),
        character(5, "Jerry Smith", "Alive", "Human", "Earth (Replacement Dimension)", "Earth (Replacement Dimension)", (6..51).toList()),
        character(6, "Abadango Cluster Princess", "Alive", "Alien", "Abadango", "Abadango", listOf(27)),
        character(7, "Abradolf Lincler", "unknown", "Human", "Earth (Replacement Dimension)", "Testicle Monster Dimension", listOf(10, 11)),
        character(8, "Adjudicator Rick", "Dead", "Human", "unknown", "Citadel of Ricks", listOf(28)),
        character(9, "Agency Director", "Dead", "Human", "Earth (Replacement Dimension)", "Earth (Replacement Dimension)", listOf(24))
    )

    private val home = CharacterListState(characters = cast)
    private val search = CharacterListState(
        characters = listOf(cast[7]) + listOf(cast[5], cast[6], cast[1]),
        search = "smith",
        statusFilter = StatusFilter.Alive
    )

    private fun character(
        id: Int, name: String, status: String, species: String, origin: String, location: String, episodes: List<Int>
    ) = Character(
        id = id,
        name = name,
        status = status,
        species = species,
        gender = "Male",
        origin = origin,
        location = location,
        image = "https://rickandmortyapi.com/api/character/avatar/$id.jpeg",
        page = 1,
        created = "2017-11-04T18:48:46.250Z",
        episode = episodes
    )
}
