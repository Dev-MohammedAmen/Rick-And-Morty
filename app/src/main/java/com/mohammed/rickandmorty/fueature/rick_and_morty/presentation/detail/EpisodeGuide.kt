package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.detail

/** The API numbers episodes in one running count; this maps that count back to seasons. */
object EpisodeGuide {

    /** Episodes per season, in order, for the seasons the API covers. */
    val seasonLengths = listOf(11, 10, 10, 10, 10)

    val total = seasonLengths.sum()

    /** "S2 E3" for a running number, or "Episode 60" when it lies past the known seasons. */
    fun label(number: Int): String {
        var remaining = number
        seasonLengths.forEachIndexed { season, length ->
            if (remaining in 1..length) return "S${season + 1} E$remaining"
            remaining -= length
        }
        return "Episode $number"
    }

    /** The running number of the first episode of a season, counted from zero. */
    fun firstOf(seasonIndex: Int): Int = seasonLengths.take(seasonIndex).sum() + 1
}
