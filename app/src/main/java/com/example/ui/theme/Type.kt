package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.R

val PlusJakartaFamily = FontFamily(
  Font(R.font.plus_jakarta_sans, FontWeight.Normal),
  Font(R.font.plus_jakarta_sans, FontWeight.Medium),
  Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
  Font(R.font.plus_jakarta_sans, FontWeight.Bold),
)

val LexendFamily = FontFamily(
  Font(R.font.lexend, FontWeight.Normal),
  Font(R.font.lexend, FontWeight.Medium),
  Font(R.font.lexend, FontWeight.SemiBold),
  Font(R.font.lexend, FontWeight.Bold),
)

fun buildKairosTypography(
  textScale: Float = 1.0f,
  dyslexiaMode: Boolean = false,
): Typography {
  val bodyFamily = if (dyslexiaMode) LexendFamily else PlusJakartaFamily
  val displayFamily = if (dyslexiaMode) LexendFamily else PlusJakartaFamily
  val extraTracking = if (dyslexiaMode) 0.9.sp else 0.15.sp
  val lineMultiplier = if (dyslexiaMode) 1.2f else 1.0f

  fun sz(base: Float): TextUnit = (base * textScale).sp
  fun lh(base: Float): TextUnit = (base * textScale * lineMultiplier).sp

  return Typography(
    displaySmall = TextStyle(
      fontFamily = displayFamily,
      fontWeight = FontWeight.Bold,
      fontSize = sz(28f),
      lineHeight = lh(36f),
      letterSpacing = if (dyslexiaMode) 0.6.sp else 0.sp,
    ),
    headlineMedium = TextStyle(
      fontFamily = displayFamily,
      fontWeight = FontWeight.Bold,
      fontSize = sz(24f),
      lineHeight = lh(32f),
      letterSpacing = extraTracking,
    ),
    headlineSmall = TextStyle(
      fontFamily = displayFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = sz(20f),
      lineHeight = lh(28f),
      letterSpacing = extraTracking,
    ),
    titleLarge = TextStyle(
      fontFamily = displayFamily,
      fontWeight = FontWeight.Bold,
      fontSize = sz(18f),
      lineHeight = lh(26f),
      letterSpacing = extraTracking,
    ),
    titleMedium = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = sz(16f),
      lineHeight = lh(24f),
      letterSpacing = extraTracking,
    ),
    bodyLarge = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Normal,
      fontSize = sz(16f),
      lineHeight = lh(25f),
      letterSpacing = extraTracking,
    ),
    bodyMedium = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Normal,
      fontSize = sz(14f),
      lineHeight = lh(22f),
      letterSpacing = extraTracking,
    ),
    labelLarge = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = sz(14f),
      lineHeight = lh(20f),
      letterSpacing = if (dyslexiaMode) 0.8.sp else 0.2.sp,
    ),
    labelMedium = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Medium,
      fontSize = sz(12f),
      lineHeight = lh(18f),
      letterSpacing = extraTracking,
    ),
  )
}
