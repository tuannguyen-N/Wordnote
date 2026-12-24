package com.example.wordnote.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.wordnote.R
import com.example.wordnote.ui.theme.MinTouchTarget
import com.example.wordnote.ui.theme.Spacing
import com.example.wordnote.ui.theme.WordnoteTextStyles
import com.example.wordnote.ui.theme.WordnoteTheme

@Composable
fun TabHeader(
    title: String,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(vertical = Spacing.s),
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        actions()
    }
}

@Composable
fun ScreenHeader(
    navigationIcon: ImageVector,
    navigationDescription: String,
    onNavigate: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(Spacing.s),
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircleIconButton(navigationIcon, navigationDescription, onNavigate)
        Box(Modifier.weight(1f)) {
            if (title != null) {
                Text(
                    text = title,
                    style = WordnoteTextStyles.screenTitle,
                    modifier = Modifier.semantics { heading() },
                )
            }
        }
        actions()
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: String? = null,
    onTrailingClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = MinTouchTarget),
        horizontalArrangement = Arrangement.spacedBy(Spacing.m),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        if (trailing != null) {
            if (onTrailingClick != null) {
                WordnoteTextButton(trailing, onTrailingClick)
            } else {
                Text(
                    text = trailing,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

data class MenuAction(
    val label: String,
    val onClick: () -> Unit,
    val icon: ImageVector? = null,
)

@Composable
fun OverflowMenu(actions: List<MenuAction>, modifier: Modifier = Modifier) {
    var open by rememberSaveable { mutableStateOf(false) }
    Box(modifier) {
        CircleIconButton(
            icon = WordnoteIcons.More,
            contentDescription = stringResource(R.string.more_options),
            onClick = { open = true },
        )
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            modifier = Modifier.widthIn(min = 208.dp),
            containerColor = WordnoteTheme.colors.menu,
            shape = MaterialTheme.shapes.medium,
        ) {
            actions.forEach { action ->
                DropdownMenuItem(
                    text = { Text(action.label, style = MaterialTheme.typography.labelLarge) },
                    leadingIcon = action.icon?.let { icon -> { Icon(icon, null) } },
                    colors = MenuDefaults.itemColors(
                        leadingIconColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    onClick = {
                        open = false
                        action.onClick()
                    },
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun HeadersPreview() = ComponentPreview {
    Column {
        TabHeader("Từ vựng")
        ScreenHeader(WordnoteIcons.Close, "Đóng", {}, title = "Thêm từ")
        ScreenHeader(WordnoteIcons.Back, "Quay lại", {}) {
            CircleIconButton(WordnoteIcons.Edit, "Sửa", {})
            OverflowMenu(emptyList())
        }
        SectionHeader("Bộ từ", trailing = "Xem tất cả", onTrailingClick = {})
        SectionHeader("Từ", trailing = "104 từ")
    }
}
