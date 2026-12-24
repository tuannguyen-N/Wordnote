package com.example.wordnote.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

internal val WordnoteShapes = Shapes(
    extraSmall = RoundedCornerShape(5.dp), // marked word
    small = RoundedCornerShape(18.dp), // deck cover
    medium = RoundedCornerShape(20.dp), // text field, warning block
    large = RoundedCornerShape(24.dp), // deck card
    extraLarge = RoundedCornerShape(28.dp), // large card, button
)
