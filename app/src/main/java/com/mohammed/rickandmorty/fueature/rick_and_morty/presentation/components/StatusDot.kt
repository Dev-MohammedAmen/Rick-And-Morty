package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mohammed.rickandmorty.ui.theme.LocalDarkTheme
import com.mohammed.rickandmorty.ui.theme.StatusAlive
import com.mohammed.rickandmorty.ui.theme.StatusAliveOnLight
import com.mohammed.rickandmorty.ui.theme.StatusDead
import com.mohammed.rickandmorty.ui.theme.StatusDeadOnLight
import com.mohammed.rickandmorty.ui.theme.StatusUnknown
import com.mohammed.rickandmorty.ui.theme.StatusUnknownOnLight

@Composable
fun statusColor(status: String, onDark: Boolean = LocalDarkTheme.current): Color =
    when (status.lowercase()) {
        "alive" -> if (onDark) StatusAlive else StatusAliveOnLight
        "dead" -> if (onDark) StatusDead else StatusDeadOnLight
        else -> if (onDark) StatusUnknown else StatusUnknownOnLight
    }

fun String.orUnknown(): String =
    if (isBlank() || equals("unknown", ignoreCase = true)) "Unknown" else this

/** Status over artwork: a tiny vital-signs trace next to the word, so colour is never alone. */
@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xD90D0B1E))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        VitalSigns(
            status = status,
            color = statusColor(status, onDark = true),
            strokeWidth = 1.5.dp,
            fps = 20,
            modifier = Modifier
                .width(26.dp)
                .height(14.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = status.orUnknown(),
            color = Color.White,
            style = MaterialTheme.typography.labelMedium
        )
    }
}
