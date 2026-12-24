package com.example.wordnote.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.wordnote.ui.theme.MinTouchTarget
import com.example.wordnote.ui.theme.Spacing
import com.example.wordnote.ui.theme.WordnoteTextStyles

@Composable
fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ChipContent(
        label = label,
        selected = selected,
        container = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        content = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        icon = null,
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
    )
}

@Composable
fun DeckChip(
    label: String,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    ChipContent(
        label = label,
        selected = selected,
        container = if (selected) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        content = MaterialTheme.colorScheme.onSurface,
        icon = WordnoteIcons.Check.takeIf { selected },
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .toggleable(value = selected, onValueChange = onSelectedChange, role = Role.Checkbox),
    )
}

@Composable
fun ActionChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    ChipContent(
        label = label,
        selected = false,
        container = MaterialTheme.colorScheme.surfaceContainer,
        content = MaterialTheme.colorScheme.onSurface,
        icon = icon,
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .clickable(role = Role.Button, onClick = onClick),
    )
}

@Composable
fun LabelChip(label: String, modifier: Modifier = Modifier) {
    ChipContent(
        label = label,
        selected = false,
        container = MaterialTheme.colorScheme.surfaceContainer,
        content = MaterialTheme.colorScheme.onSurface,
        icon = null,
        modifier = modifier.clip(MaterialTheme.shapes.large),
    )
}

@Composable
private fun ChipContent(
    label: String,
    selected: Boolean,
    container: Color,
    content: Color,
    icon: ImageVector?,
    modifier: Modifier,
) {
    Row(
        modifier = modifier
            .background(container)
            .heightIn(min = MinTouchTarget)
            .padding(horizontal = 18.dp, vertical = Spacing.s),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = content)
        }
        Text(
            text = label,
            color = content,
            style = WordnoteTextStyles.chip,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@PreviewLightDark
@Composable
private fun ChipsPreview() = ComponentPreview {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        FilterChip("Tất cả", selected = true, onClick = {})
        FilterChip("Chưa có nghĩa Việt", selected = false, onClick = {})
        DeckChip("Du lịch", selected = true, onSelectedChange = {})
        DeckChip("Từ trong sách", selected = false, onSelectedChange = {})
        ActionChip("Bộ mới", onClick = {}, icon = WordnoteIcons.Add)
        LabelChip("Công việc")
    }
}
