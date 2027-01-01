package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.mohammed.rickandmorty.ui.theme.PortalGreen
import com.mohammed.rickandmorty.ui.theme.Void
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccentTest {

    private val blue = 0xFF3060F0.toInt()
    private val skin = 0xFFD8B090.toInt()
    private val grey = 0xFF808080.toInt()

    @Test
    fun `a vivid colour wins over a larger area of skin`() {
        val accent = dominantAccent(IntArray(100) { if (it < 30) blue else skin })
        assertTrue(accent.blue > accent.red && accent.blue > accent.green)
    }

    @Test
    fun `a portrait without colour falls back to portal green`() {
        assertEquals(PortalGreen, dominantAccent(IntArray(100) { grey }))
    }

    @Test
    fun `legible colours reach the requested contrast on both themes`() {
        for (background in listOf(Void, Color.White)) {
            val a = dominantAccent(IntArray(4) { blue }).legibleOn(background).luminance() + 0.05f
            val b = background.luminance() + 0.05f
            assertTrue(maxOf(a, b) / minOf(a, b) >= 4.5f)
        }
    }
}
