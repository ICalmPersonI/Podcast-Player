package com.calmperson.typography.theme

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Spacing, sizing, shapes and strokes.
 *
 * Use semantic aliases in UI components where possible.
 */
object Dimens {

    // --------------------------------------------------
    // COMPONENT SIZES
    // --------------------------------------------------

    val IconSizeS = 48.dp
    val IconSizeM = 56.dp
    val IconSizeL = 84.dp

    val MinClickableItemSize = 48.dp

    // Slider
    val SliderThumbRadius = 4.dp
    val SliderThumbWidth = 34.dp
    val SliderThumbHeight = 44.dp

    // --------------------------------------------------
    // STROKES
    // --------------------------------------------------

    val StrokeWidthS = 1.dp
    val StrokeWidthM = 2.dp
    val StrokeWidthL = 4.dp
    val StrokeWidthXL = 6.dp

    // --------------------------------------------------
    // CORNER RADII
    // --------------------------------------------------

    val RadiusS = 4.dp
    val RadiusM = 8.dp
    val RadiusL = 12.dp
    val RadiusXL = 16.dp
    val Radius2XL = 28.dp

    // --------------------------------------------------
    // SPACING SCALE
    // --------------------------------------------------

    val Spacing3XS = 2.dp
    val Spacing2XS = 4.dp
    val SpacingXS = 8.dp
    val SpacingS = 12.dp
    val SpacingM = 16.dp
    val SpacingL = 24.dp
    val SpacingXL = 32.dp
    val Spacing2XL = 40.dp
    val Spacing3XL = 48.dp

    // --------------------------------------------------
    // SEMANTIC SPACING
    // --------------------------------------------------

    // Inside a component: icon-text, label-input
    val SpacingInternal = SpacingXS

    // Between elements in the same content group
    val SpacingContent = SpacingM

    // Between sections or distinct content blocks
    val SpacingSection = SpacingL

    // Root layouts
    val SpacingScreenHorizontal = SpacingM
    val SpacingSurface = SpacingM
}

/**
 * Typography sizes.
 *
 * For production Material 3 typography, define TextStyle
 * and lineHeight in Type.kt using MaterialTheme.typography.
 */
object TextSize {

    // Display
    val DisplayLarge = 57.sp
    val DisplayMedium = 45.sp
    val DisplaySmall = 36.sp

    // Headline
    val HeadlineLarge = 32.sp
    val HeadlineMedium = 28.sp
    val HeadlineSmall = 24.sp

    // Title
    val TitleLarge = 22.sp
    val TitleMedium = 16.sp
    val TitleSmall = 14.sp

    // Body
    val BodyLarge = 16.sp
    val BodyMedium = 14.sp
    val BodySmall = 12.sp

    // Label
    val LabelLarge = 14.sp
    val LabelMedium = 12.sp
    val LabelSmall = 11.sp
}
