package com.example.wordnote.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.wordnote.R

val BeVietnamPro = FontFamily(
    Font(R.font.be_vietnam_pro_regular, FontWeight.Normal),
    Font(R.font.be_vietnam_pro_medium, FontWeight.Medium),
    Font(R.font.be_vietnam_pro_semibold, FontWeight.SemiBold),
    Font(R.font.be_vietnam_pro_bold, FontWeight.Bold),
)

/** Used only for phonetic spellings, so that one IPA string never mixes two fonts. */
@OptIn(ExperimentalTextApi::class)
val NotoSans = FontFamily(
    Font(
        R.font.noto_sans,
        FontWeight.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(400),
            FontVariation.width(100f),
        ),
    ),
)

private fun style(
    size: Int,
    lineHeight: Int,
    weight: FontWeight,
    letterSpacing: TextUnit = 0.sp,
) = TextStyle(
    fontFamily = BeVietnamPro,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing,
)

internal val WordnoteTypography = Typography(
    displayLarge = style(52, 57, FontWeight.Bold),
    displayMedium = style(52, 57, FontWeight.Bold).copy(fontFeatureSettings = "tnum"),
    displaySmall = style(40, 46, FontWeight.Bold),
    headlineLarge = style(32, 38, FontWeight.Bold),
    headlineMedium = style(28, 35, FontWeight.Bold, (-0.01).em),
    headlineSmall = style(20, 27, FontWeight.SemiBold),
    titleLarge = style(20, 27, FontWeight.SemiBold),
    titleMedium = style(17, 24, FontWeight.SemiBold),
    titleSmall = style(15, 21, FontWeight.SemiBold),
    bodyLarge = style(16, 24, FontWeight.Normal),
    bodyMedium = style(14, 20, FontWeight.Normal),
    bodySmall = style(14, 20, FontWeight.Normal),
    labelLarge = style(16, 21, FontWeight.SemiBold),
    labelMedium = style(13, 16, FontWeight.Medium),
    labelSmall = style(13, 16, FontWeight.Medium),
)

/** Styles from the mockups that have no Material 3 role. */
object WordnoteTextStyles {
    val chip = style(15, 21, FontWeight.Medium)
    val screenTitle = style(18, 24, FontWeight.SemiBold)
    val headwordInput = style(22, 30, FontWeight.Bold)
    val warningBody = style(15, 22, FontWeight.Normal)
    val phonetic = style(16, 24, FontWeight.Normal).copy(fontFamily = NotoSans)
}
