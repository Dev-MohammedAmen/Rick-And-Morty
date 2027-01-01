package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.list.StatusFilter

@Composable
fun StatusFilterRow(
    selected: StatusFilter,
    onSelect: (StatusFilter) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: Dp = 0.dp
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .selectableGroup()
            .padding(horizontal = contentPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatusFilter.entries.forEach { filter ->
            val isSelected = filter == selected
            val colors = MaterialTheme.colorScheme
            val fill = if (filter == StatusFilter.All) colors.primary else statusColor(filter.query)
            val container by animateColorAsState(
                if (isSelected) fill else colors.surface.copy(alpha = 0.72f), label = "filter"
            )
            val content by animateColorAsState(
                if (isSelected) colors.onPrimary else colors.onSurface, label = "filterText"
            )
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .background(container)
                    .border(1.dp, if (isSelected) fill else colors.outline.copy(alpha = 0.6f), CircleShape)
                    .selectable(isSelected, role = Role.RadioButton) { onSelect(filter) }
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(filter.name, style = MaterialTheme.typography.labelLarge, color = content)
            }
        }
    }
}
