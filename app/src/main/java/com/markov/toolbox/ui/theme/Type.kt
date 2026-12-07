package com.markov.toolbox.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// M3 Expressive type: the fifteen Material styles plus their emphasized twins,
// which are the same size and line height at a heavier weight. One family (the
// system sans) keeps the utility app plain; emphasis carries the hierarchy.
private val Sans = FontFamily.SansSerif

val MarkovTypography = Typography(
    displayLarge = TextStyle(fontFamily = Sans, fontSize = 57.sp, lineHeight = 64.sp, fontWeight = FontWeight(600), letterSpacing = (-0.5).sp),
    displayMedium = TextStyle(fontFamily = Sans, fontSize = 45.sp, lineHeight = 52.sp, fontWeight = FontWeight(600), letterSpacing = (-0.25).sp),
    displaySmall = TextStyle(fontFamily = Sans, fontSize = 36.sp, lineHeight = 44.sp, fontWeight = FontWeight(600), letterSpacing = 0.sp),
    headlineLarge = TextStyle(fontFamily = Sans, fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight(700), letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontFamily = Sans, fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight(600), letterSpacing = 0.sp),
    headlineSmall = TextStyle(fontFamily = Sans, fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight(600), letterSpacing = 0.sp),
    titleLarge = TextStyle(fontFamily = Sans, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight(600), letterSpacing = 0.sp),
    titleMedium = TextStyle(fontFamily = Sans, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight(600), letterSpacing = (0.1).sp),
    titleSmall = TextStyle(fontFamily = Sans, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight(600), letterSpacing = (0.1).sp),
    bodyLarge = TextStyle(fontFamily = Sans, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight(400), letterSpacing = 0.sp),
    bodyMedium = TextStyle(fontFamily = Sans, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight(400), letterSpacing = (0.25).sp),
    bodySmall = TextStyle(fontFamily = Sans, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight(400), letterSpacing = (0.4).sp),
    labelLarge = TextStyle(fontFamily = Sans, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight(600), letterSpacing = (0.1).sp),
    labelMedium = TextStyle(fontFamily = Sans, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight(600), letterSpacing = (0.5).sp),
    labelSmall = TextStyle(fontFamily = Sans, fontSize = 11.sp, lineHeight = 16.sp, fontWeight = FontWeight(600), letterSpacing = (0.5).sp),

    displayLargeEmphasized = TextStyle(fontFamily = Sans, fontSize = 57.sp, lineHeight = 64.sp, fontWeight = FontWeight(700), letterSpacing = (-0.5).sp),
    displayMediumEmphasized = TextStyle(fontFamily = Sans, fontSize = 45.sp, lineHeight = 52.sp, fontWeight = FontWeight(700), letterSpacing = (-0.25).sp),
    displaySmallEmphasized = TextStyle(fontFamily = Sans, fontSize = 36.sp, lineHeight = 44.sp, fontWeight = FontWeight(700), letterSpacing = 0.sp),
    headlineLargeEmphasized = TextStyle(fontFamily = Sans, fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight(800), letterSpacing = (-0.5).sp),
    headlineMediumEmphasized = TextStyle(fontFamily = Sans, fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight(700), letterSpacing = 0.sp),
    headlineSmallEmphasized = TextStyle(fontFamily = Sans, fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight(700), letterSpacing = 0.sp),
    titleLargeEmphasized = TextStyle(fontFamily = Sans, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight(700), letterSpacing = 0.sp),
    titleMediumEmphasized = TextStyle(fontFamily = Sans, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight(700), letterSpacing = (0.1).sp),
    titleSmallEmphasized = TextStyle(fontFamily = Sans, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight(700), letterSpacing = (0.1).sp),
    bodyLargeEmphasized = TextStyle(fontFamily = Sans, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight(500), letterSpacing = 0.sp),
    bodyMediumEmphasized = TextStyle(fontFamily = Sans, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight(500), letterSpacing = (0.25).sp),
    bodySmallEmphasized = TextStyle(fontFamily = Sans, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight(500), letterSpacing = (0.4).sp),
    labelLargeEmphasized = TextStyle(fontFamily = Sans, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight(700), letterSpacing = (0.1).sp),
    labelMediumEmphasized = TextStyle(fontFamily = Sans, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight(700), letterSpacing = (0.5).sp),
    labelSmallEmphasized = TextStyle(fontFamily = Sans, fontSize = 11.sp, lineHeight = 16.sp, fontWeight = FontWeight(700), letterSpacing = (0.5).sp)
)