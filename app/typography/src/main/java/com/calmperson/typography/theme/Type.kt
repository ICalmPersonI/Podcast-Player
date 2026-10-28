package com.calmperson.typography.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Typography = Typography(

    // --------------------------------------------------
    // DISPLAY
    // --------------------------------------------------

    displayLarge = TextStyle(
        fontFamily = interFamily,
        fontWeight = FontWeight.Normal,
        fontSize = TextSize.DisplayLarge,  // 57sp
        lineHeight = 64.sp,
        letterSpacing = (-0.25).sp,
    ),

    displayMedium = TextStyle(
        fontFamily = interFamily,
        fontWeight = FontWeight.Normal,
        fontSize = TextSize.DisplayMedium, // 45sp
        lineHeight = 52.sp,
        letterSpacing = 0.sp,
    ),

    displaySmall = TextStyle(
        fontFamily = interFamily,
        fontWeight = FontWeight.Normal,
        fontSize = TextSize.DisplaySmall,  // 36sp
        lineHeight = 44.sp,
        letterSpacing = 0.sp,
    ),

    // --------------------------------------------------
    // HEADLINE
    // --------------------------------------------------

    headlineLarge = TextStyle(
        fontFamily = interFamily,
        fontWeight = FontWeight.Normal,
        fontSize = TextSize.HeadlineLarge,  // 32sp
        lineHeight = 40.sp,
        letterSpacing = 0.sp,
    ),

    headlineMedium = TextStyle(
        fontFamily = interFamily,
        fontWeight = FontWeight.Normal,
        fontSize = TextSize.HeadlineMedium, // 28sp
        lineHeight = 36.sp,
        letterSpacing = 0.sp,
    ),

    headlineSmall = TextStyle(
        fontFamily = interFamily,
        fontWeight = FontWeight.Normal,
        fontSize = TextSize.HeadlineSmall,  // 24sp
        lineHeight = 32.sp,
        letterSpacing = 0.sp,
    ),

    // --------------------------------------------------
    // TITLE
    // --------------------------------------------------

    titleLarge = TextStyle(
        fontFamily = interFamily,
        fontWeight = FontWeight.Normal,
        fontSize = TextSize.TitleLarge,     // 22sp
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
    ),

    titleMedium = TextStyle(
        fontFamily = interFamily,
        fontWeight = FontWeight.Medium,
        fontSize = TextSize.TitleMedium,    // 16sp
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp,
    ),

    titleSmall = TextStyle(
        fontFamily = interFamily,
        fontWeight = FontWeight.Medium,
        fontSize = TextSize.TitleSmall,     // 14sp
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),

    // --------------------------------------------------
    // BODY
    // --------------------------------------------------

    bodyLarge = TextStyle(
        fontFamily = interFamily,
        fontWeight = FontWeight.Normal,
        fontSize = TextSize.BodyLarge,      // 16sp
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp,
    ),

    bodyMedium = TextStyle(
        fontFamily = interFamily,
        fontWeight = FontWeight.Normal,
        fontSize = TextSize.BodyMedium,     // 14sp
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp,
    ),

    bodySmall = TextStyle(
        fontFamily = interFamily,
        fontWeight = FontWeight.Normal,
        fontSize = TextSize.BodySmall,      // 12sp
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp,
    ),

    // --------------------------------------------------
    // LABEL
    // --------------------------------------------------

    labelLarge = TextStyle(
        fontFamily = interFamily,
        fontWeight = FontWeight.Medium,
        fontSize = TextSize.LabelLarge,     // 14sp
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),

    labelMedium = TextStyle(
        fontFamily = interFamily,
        fontWeight = FontWeight.Medium,
        fontSize = TextSize.LabelMedium,    // 12sp
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp,
    ),

    labelSmall = TextStyle(
        fontFamily = interFamily,
        fontWeight = FontWeight.Medium,
        fontSize = TextSize.LabelSmall,     // 11sp
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp,
    )
)