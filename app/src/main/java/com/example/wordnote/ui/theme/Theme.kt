package com.example.wordnote.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalWordnoteColors = staticCompositionLocalOf { LightWordnoteColors }

/** No dynamic colour: it would break the fixed palette of the design. */
@Composable
fun WordnoteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalWordnoteColors provides if (darkTheme) DarkWordnoteColors else LightWordnoteColors,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = WordnoteTypography,
            shapes = WordnoteShapes,
            content = content,
        )
    }
}

object WordnoteTheme {
    val colors: WordnoteColors
        @Composable
        @ReadOnlyComposable
        get() = LocalWordnoteColors.current
}
