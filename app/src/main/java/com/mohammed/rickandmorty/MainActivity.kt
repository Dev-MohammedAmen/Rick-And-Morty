package com.mohammed.rickandmorty

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.LocalDeviceTilt
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.LocalReducedMotion
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.LocalStageReady
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.PortalIntro
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.rememberDeviceTilt
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects.rememberSystemReducedMotion
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.navigation.RickAndMortyNavHost
import com.mohammed.rickandmorty.ui.theme.RickAndMortyTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RickAndMortyTheme {
                ImmersiveStage {
                    SharedTransitionLayout {
                        RickAndMortyNavHost(sharedTransitionScope = this)
                    }
                }
            }
        }
    }
}

/** Sets up what every screen relies on (motion settings, phone tilt) and plays the intro. */
@Composable
private fun ImmersiveStage(content: @Composable () -> Unit) {
    val reducedMotion = rememberSystemReducedMotion()
    var introFinished by rememberSaveable { mutableStateOf(reducedMotion) }
    var stageReady by remember { mutableStateOf(introFinished) }

    CompositionLocalProvider(
        LocalReducedMotion provides reducedMotion,
        // All copy is English, so the layout reads left to right on every phone.
        LocalLayoutDirection provides LayoutDirection.Ltr
    ) {
        CompositionLocalProvider(
            LocalDeviceTilt provides rememberDeviceTilt(),
            LocalStageReady provides stageReady
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Composed early so that it is ready, but not drawn while the intro still hides it.
                Box(Modifier.drawWithContent { if (stageReady) drawContent() }) { content() }
                if (!introFinished) {
                    PortalIntro(
                        onReveal = { stageReady = true },
                        onFinished = {
                            stageReady = true
                            introFinished = true
                        }
                    )
                }
            }
        }
    }
}
