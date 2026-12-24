package com.example.wordnote.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Colour roles that Material 3 does not have. */
@Immutable
data class WordnoteColors(
    val sessionHeader: Color,
    val onSessionHeader: Color,
    val sessionTrack: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    /** Background of the floating add button. */
    val fab: Color,
    val fabShadow: Color,
    /** Soft shadow under cards. Transparent in the dark theme. */
    val cardShadow: Color,
    val navigationShadow: Color,
    /** The three colours of the ink illustrations. */
    val ink: Color,
    val paper: Color,
    val shade: Color,
)

internal val LightWordnoteColors = WordnoteColors(
    sessionHeader = Color(0xFF29292D),
    onSessionHeader = Color(0xFFFFFFFF),
    sessionTrack = Color(0xFF787882),
    warningContainer = Color(0xFFFBEBCB),
    onWarningContainer = Color(0xFF5F3D00),
    fab = Color(0xFFFFFFFF),
    fabShadow = Color(0x33232327),
    cardShadow = Color(0x12232327),
    navigationShadow = Color(0x0F232327),
    ink = Color(0xFF232327),
    paper = Color(0xFFFFFFFF),
    shade = Color(0xFFD9D9E0),
)

internal val DarkWordnoteColors = WordnoteColors(
    sessionHeader = Color(0xFF1E2029),
    onSessionHeader = Color(0xFFDCD2C1),
    sessionTrack = Color(0xFF76828B),
    warningContainer = Color(0xFF3F3420),
    onWarningContainer = Color(0xFFFBDFA6),
    fab = Color(0xFF4F5B64),
    fabShadow = Color(0x73000000),
    cardShadow = Color.Transparent,
    navigationShadow = Color.Transparent,
    ink = Color(0xFFDCD2C1),
    paper = Color(0xFF2A343B),
    shade = Color(0xFF4F5B64),
)

internal val LightColorScheme: ColorScheme = lightColorScheme().withWordnoteRoles(
    surface = Color(0xFFF1F1F4),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFE8E8ED),
    surfaceContainerHigh = Color(0xFFDCDCE3),
    onSurface = Color(0xFF232327),
    onSurfaceVariant = Color(0xFF5C5C64),
    outline = Color(0xFF7C7C86),
    primary = Color(0xFF29292D),
    onPrimary = Color(0xFFFFFFFF),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
)

internal val DarkColorScheme: ColorScheme = darkColorScheme().withWordnoteRoles(
    surface = Color(0xFF1E2029),
    surfaceContainerLowest = Color(0xFF2A343B),
    surfaceContainer = Color(0xFF3A464E),
    surfaceContainerHigh = Color(0xFF4F5B64),
    onSurface = Color(0xFFDCD2C1),
    onSurfaceVariant = Color(0xFFBDB6AA),
    outline = Color(0xFF8A949B),
    primary = Color(0xFFDCD2C1),
    onPrimary = Color(0xFF1E2029),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF1E2029),
)

/**
 * Fills every Material role from the design roles, so that no default Material colour can show up
 * in dialogs, menus or snackbars.
 */
private fun ColorScheme.withWordnoteRoles(
    surface: Color,
    surfaceContainerLowest: Color,
    surfaceContainer: Color,
    surfaceContainerHigh: Color,
    onSurface: Color,
    onSurfaceVariant: Color,
    outline: Color,
    primary: Color,
    onPrimary: Color,
    error: Color,
    onError: Color,
): ColorScheme = copy(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primary,
    onPrimaryContainer = onPrimary,
    inversePrimary = surface,
    secondary = primary,
    onSecondary = onPrimary,
    secondaryContainer = surfaceContainerHigh,
    onSecondaryContainer = onSurface,
    tertiary = primary,
    onTertiary = onPrimary,
    tertiaryContainer = surfaceContainerHigh,
    onTertiaryContainer = onSurface,
    background = surface,
    onBackground = onSurface,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = surfaceContainer,
    onSurfaceVariant = onSurfaceVariant,
    surfaceTint = primary,
    inverseSurface = onSurface,
    inverseOnSurface = surface,
    error = error,
    onError = onError,
    errorContainer = error,
    onErrorContainer = onError,
    outline = outline,
    outlineVariant = surfaceContainerHigh,
    surfaceBright = surfaceContainerLowest,
    surfaceDim = surface,
    surfaceContainerLowest = surfaceContainerLowest,
    surfaceContainerLow = surfaceContainerLowest,
    surfaceContainer = surfaceContainer,
    surfaceContainerHigh = surfaceContainerHigh,
    surfaceContainerHighest = surfaceContainerHigh,
)
