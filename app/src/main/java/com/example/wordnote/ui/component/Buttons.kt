package com.example.wordnote.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.wordnote.R
import com.example.wordnote.ui.theme.MinTouchTarget
import com.example.wordnote.ui.theme.Spacing
import com.example.wordnote.ui.theme.WordnoteTheme

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    FilledButton(
        text = text,
        icon = icon,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = buttonColors(
            container = MaterialTheme.colorScheme.primary,
            content = MaterialTheme.colorScheme.onPrimary,
        ),
    )
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    FilledButton(
        text = text,
        icon = icon,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = buttonColors(
            container = MaterialTheme.colorScheme.surfaceContainer,
            content = MaterialTheme.colorScheme.onSurface,
        ),
    )
}

@Composable
fun WordnoteTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = MinTouchTarget),
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

@Composable
fun CircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Transparent,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(MinTouchTarget),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = containerColor,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Icon(icon, contentDescription)
    }
}

@Composable
fun AddButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = stringResource(R.string.add_word),
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .size(60.dp)
            .dropShadow(
                CircleShape,
                Shadow(
                    radius = 20.dp,
                    color = WordnoteTheme.colors.fabShadow,
                    offset = DpOffset(0.dp, 6.dp),
                ),
            ),
        shape = CircleShape,
        color = WordnoteTheme.colors.fab,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(WordnoteIcons.Add, contentDescription, Modifier.size(28.dp))
        }
    }
}

@Composable
private fun FilledButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    colors: ButtonColors,
    icon: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp),
        enabled = enabled,
        shape = MaterialTheme.shapes.extraLarge,
        colors = colors,
        contentPadding = PaddingValues(horizontal = Spacing.xl, vertical = Spacing.m),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, Modifier.padding(end = Spacing.s))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

@Composable
private fun buttonColors(container: Color, content: Color) = ButtonDefaults.buttonColors(
    containerColor = container,
    contentColor = content,
    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
)

@PreviewLightDark
@Composable
private fun ButtonsPreview() = ComponentPreview {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        PrimaryButton("Lưu từ", {}, Modifier.fillMaxWidth())
        Spacer(Modifier.height(Spacing.s))
        SecondaryButton("Chọn từ có sẵn", {}, Modifier.fillMaxWidth())
        Spacer(Modifier.height(Spacing.s))
        PrimaryButton("Lưu từ", {}, Modifier.fillMaxWidth(), enabled = false)
        WordnoteTextButton("Xem tất cả", {})
        Row {
            CircleIconButton(WordnoteIcons.Close, "Đóng", {})
            Spacer(Modifier.width(Spacing.xl))
            AddButton({})
        }
    }
}
