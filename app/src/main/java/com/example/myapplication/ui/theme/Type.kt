package com.example.myapplication.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.myapplication.R

private val gothicA1 = FontFamily(
    Font(R.font.gothica1_thin, weight = FontWeight.Thin),
    Font(R.font.gothica1_extralight, weight = FontWeight.ExtraLight),
    Font(R.font.gothica1_light, weight = FontWeight.Light),
    Font(R.font.gothica1_regular, weight = FontWeight.Normal),
    Font(R.font.gothica1_medium, weight = FontWeight.Medium),
    Font(R.font.gothica1_semibold, weight = FontWeight.SemiBold),
    Font(R.font.gothica1_bold, weight = FontWeight.Bold),
    Font(R.font.gothica1_extrabold, weight = FontWeight.ExtraBold),
    Font(R.font.gothica1_black, weight = FontWeight.Black)
)

private val baseline = Typography()

val AppTypography = Typography(
    displayLarge = baseline.displayLarge.copy(fontFamily = gothicA1),
    displayMedium = baseline.displayMedium.copy(fontFamily = gothicA1),
    displaySmall = baseline.displaySmall.copy(fontFamily = gothicA1),

    headlineLarge = baseline.headlineLarge.copy(fontFamily = gothicA1),
    headlineMedium = baseline.headlineMedium.copy(fontFamily = gothicA1, fontWeight = FontWeight.Bold),
    headlineSmall = baseline.headlineSmall.copy(fontFamily = gothicA1),

    titleLarge = baseline.titleLarge.copy(fontFamily = gothicA1, fontWeight = FontWeight.Bold),
    titleMedium = baseline.titleMedium.copy(fontFamily = gothicA1,fontWeight = FontWeight.SemiBold),
    titleSmall = baseline.titleSmall.copy(fontFamily = gothicA1),

    bodyLarge = baseline.bodyLarge.copy(fontFamily = gothicA1),
    bodyMedium = baseline.bodyMedium.copy(fontFamily = gothicA1),
    bodySmall = baseline.bodySmall.copy(fontFamily = gothicA1),

    labelLarge = baseline.labelLarge.copy(fontFamily = gothicA1),
    labelMedium = baseline.labelMedium.copy(fontFamily = gothicA1),
    labelSmall = baseline.labelSmall.copy(fontFamily = gothicA1)


)
