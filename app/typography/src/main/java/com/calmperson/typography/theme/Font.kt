package com.calmperson.typography.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.calmperson.typography.R

val interFamily = FontFamily(
    Font(R.font.inter_24pt_light, FontWeight.Light),
    Font(R.font.inter_24pt_regular, FontWeight.Normal),
    Font(R.font.inter_24pt_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.inter_24pt_medium, FontWeight.Medium),
    Font(R.font.inter_28pt_bold, FontWeight.Bold)
)