package com.maese.cameraviewer.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Typography
import com.maese.cameraviewer.R

/** Titles and headings. */
val SpaceGrotesk = FontFamily(
    Font(R.font.space_grotesk_semibold, FontWeight.SemiBold),
    Font(R.font.space_grotesk_bold, FontWeight.Bold),
)

/** Body text and buttons. */
val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

/** IP addresses and times. */
val JetBrainsMono = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
)

private fun heading(size: TextUnit, weight: FontWeight = FontWeight.SemiBold) = TextStyle(
    fontFamily = SpaceGrotesk,
    fontWeight = weight,
    fontSize = size,
    lineHeight = size * 1.2f,
)

private fun text(size: TextUnit, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = Inter,
    fontWeight = weight,
    fontSize = size,
    lineHeight = size * 1.4f,
)

/** Monospaced style for IP addresses and times. */
val MonoTextStyle = TextStyle(
    fontFamily = JetBrainsMono,
    fontWeight = FontWeight.Normal,
    fontSize = 18.sp,
    lineHeight = 24.sp,
)

// Readable at 3 m: nothing below 16sp.
@OptIn(ExperimentalTvMaterial3Api::class)
val Typography = Typography(
    displayLarge = heading(48.sp, FontWeight.Bold),
    displayMedium = heading(40.sp, FontWeight.Bold),
    displaySmall = heading(34.sp, FontWeight.Bold),
    headlineLarge = heading(32.sp),
    headlineMedium = heading(28.sp),
    headlineSmall = heading(24.sp),
    titleLarge = heading(22.sp, FontWeight.Bold),
    titleMedium = text(20.sp, FontWeight.SemiBold),
    titleSmall = text(18.sp, FontWeight.SemiBold),
    bodyLarge = text(20.sp),
    bodyMedium = text(18.sp),
    bodySmall = text(16.sp),
    labelLarge = text(18.sp, FontWeight.Bold),
    labelMedium = text(16.sp, FontWeight.SemiBold),
    labelSmall = text(16.sp, FontWeight.Medium),
)
