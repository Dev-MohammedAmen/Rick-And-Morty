package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.detail

import org.junit.Assert.assertEquals
import org.junit.Test

class EpisodeGuideTest {

    @Test
    fun `running numbers map to season and episode`() {
        assertEquals("S1 E1", EpisodeGuide.label(1))
        assertEquals("S1 E11", EpisodeGuide.label(11))
        assertEquals("S2 E1", EpisodeGuide.label(12))
        assertEquals("S5 E10", EpisodeGuide.label(51))
    }

    @Test
    fun `numbers past the known seasons keep their running count`() {
        assertEquals("Episode 52", EpisodeGuide.label(52))
    }

    @Test
    fun `every season starts right after the previous one`() {
        assertEquals(listOf(1, 12, 22, 32, 42), EpisodeGuide.seasonLengths.indices.map(EpisodeGuide::firstOf))
        assertEquals(51, EpisodeGuide.total)
    }
}
