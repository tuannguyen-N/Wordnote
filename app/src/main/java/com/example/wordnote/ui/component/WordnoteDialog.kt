package com.example.wordnote.ui.component

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.example.wordnote.ui.theme.Spacing
import com.example.wordnote.ui.theme.WordnoteTheme

@Composable
fun WordnoteDialog(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        val dim = WordnoteTheme.colors.dialogDim
        SideEffect { window?.setDimAmount(dim) }
        val currentOnDismiss by rememberUpdatedState(onDismiss)
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) { detectTapGestures { currentOnDismiss() } }
                .safeDrawingPadding()
                .padding(Spacing.screen),
            contentAlignment = Alignment.Center,
        ) {
            DialogCard(title, content = content)
        }
    }
}

@Composable
internal fun DialogCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .semantics { paneTitle = title }
            .pointerInput(Unit) { detectTapGestures {} },
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(Spacing.xl),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
            content()
        }
    }
}

@Composable
fun DialogMessage(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(top = Spacing.s),
    )
}

@Composable
fun StackedDialogActions(
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String,
    onSecondary: () -> Unit,
) {
    Column(
        Modifier.padding(top = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        PrimaryButton(primaryLabel, onPrimary, Modifier.fillMaxWidth())
        SecondaryButton(secondaryLabel, onSecondary, Modifier.fillMaxWidth())
    }
}

@Composable
fun PairedDialogActions(
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String,
    onSecondary: () -> Unit,
    primaryEnabled: Boolean = true,
) {
    BoxWithConstraints(Modifier.fillMaxWidth().padding(top = Spacing.screen)) {
        val minButtonWidth = 128.dp * LocalDensity.current.fontScale
        if (maxWidth >= minButtonWidth * 2 + Spacing.s) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                SecondaryButton(secondaryLabel, onSecondary, Modifier.weight(1f))
                PrimaryButton(primaryLabel, onPrimary, Modifier.weight(1f), primaryEnabled)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                SecondaryButton(secondaryLabel, onSecondary, Modifier.fillMaxWidth())
                PrimaryButton(primaryLabel, onPrimary, Modifier.fillMaxWidth(), primaryEnabled)
            }
        }
    }
}
