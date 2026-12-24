package com.example.wordnote.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.wordnote.R
import com.example.wordnote.ui.theme.Spacing
import com.example.wordnote.ui.theme.WordnoteTheme

data class NavigationItem(val label: String, val icon: ImageVector)

/**
 * The bottom bar of the four tabs. The current tab is bold and underlined, not only recoloured.
 * It handles the system navigation bar inset itself.
 */
@Composable
fun WordnoteNavigationBar(
    items: List<NavigationItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .dropShadow(
                shape,
                Shadow(
                    radius = 24.dp,
                    color = WordnoteTheme.colors.navigationShadow,
                    offset = DpOffset(0.dp, (-4).dp),
                ),
            )
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = Spacing.s, end = Spacing.s, top = Spacing.s)
            .selectableGroup(),
    ) {
        // The design caps the label at 17dp, whatever the font scale.
        val labelStyle = MaterialTheme.typography.labelMedium
        val labelSize = with(LocalDensity.current) {
            if (labelStyle.fontSize.toDp() > 17.dp) 17.dp.toSp() else labelStyle.fontSize
        }
        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            val color = if (selected) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .selectable(selected = selected, role = Role.Tab) { onSelect(index) }
                    .heightIn(min = 60.dp)
                    .padding(start = 2.dp, end = 2.dp, top = Spacing.s, bottom = Spacing.xs),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                Icon(item.icon, contentDescription = null, tint = color)
                Text(
                    text = item.label,
                    color = color,
                    style = labelStyle.copy(
                        fontSize = labelSize,
                        lineHeight = labelSize * 1.25f,
                    ),
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (selected) {
                    Column(
                        Modifier
                            .size(width = 18.dp, height = 3.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(color),
                    ) {}
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun NavigationBarPreview() = ComponentPreview {
    WordnoteNavigationBar(
        items = listOf(
            NavigationItem(stringResource(R.string.tab_today), WordnoteIcons.Today),
            NavigationItem(stringResource(R.string.tab_vocabulary), WordnoteIcons.Vocabulary),
            NavigationItem(stringResource(R.string.tab_practice), WordnoteIcons.Practice),
            NavigationItem(stringResource(R.string.tab_reading), WordnoteIcons.Reading),
        ),
        selectedIndex = 1,
        onSelect = {},
    )
}
