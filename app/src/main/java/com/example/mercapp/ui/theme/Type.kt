package com.example.mercapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.mercapp.R


val PlusJakartaFontFamily = FontFamily(
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(650))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(750))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(800))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Black,
        variationSettings = FontVariation.Settings(FontVariation.weight(800))
    )
)

private val BaseTypography = Typography()

val Typography = Typography(
    displayLarge = BaseTypography.displayLarge.copy(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Black,
        letterSpacing = (-0.8).sp
    ),
    displayMedium = BaseTypography.displayMedium.copy(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Black,
        letterSpacing = (-0.6).sp
    ),
    displaySmall = BaseTypography.displaySmall.copy(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Black,
        letterSpacing = (-0.4).sp
    ),
    headlineLarge = BaseTypography.headlineLarge.copy(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Black,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = BaseTypography.headlineMedium.copy(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = BaseTypography.headlineSmall.copy(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.ExtraBold
    ),
    titleLarge = BaseTypography.titleLarge.copy(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.ExtraBold
    ),
    titleMedium = BaseTypography.titleMedium.copy(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Bold
    ),
    titleSmall = BaseTypography.titleSmall.copy(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Bold
    ),
    bodyLarge = BaseTypography.bodyLarge.copy(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.SemiBold
    ),
    bodyMedium = BaseTypography.bodyMedium.copy(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.SemiBold
    ),
    bodySmall = BaseTypography.bodySmall.copy(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Medium
    ),
    labelLarge = BaseTypography.labelLarge.copy(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.ExtraBold
    ),
    labelMedium = BaseTypography.labelMedium.copy(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Bold
    ),
    labelSmall = BaseTypography.labelSmall.copy(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Bold
    )
)