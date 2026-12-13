package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val KairosLightScheme = lightColorScheme(
  primary = CobaltPrimary,
  onPrimary = Color.White,
  primaryContainer = CobaltContainer,
  onPrimaryContainer = Color(0xFF0E1D59),
  secondary = CoralSecondary,
  onSecondary = Color.White,
  secondaryContainer = CoralContainer,
  onSecondaryContainer = Color(0xFF5C1D0C),
  tertiary = SageTertiary,
  onTertiary = Color.White,
  tertiaryContainer = SageContainer,
  onTertiaryContainer = Color(0xFF073B2B),
  background = IvoryBackground,
  onBackground = InkOnSurface,
  surface = IvorySurface,
  onSurface = InkOnSurface,
  surfaceVariant = IvorySurfaceVariant,
  onSurfaceVariant = InkMuted,
  outline = WarmOutline,
  error = MasteryLow,
  onError = Color.White,
  errorContainer = MasteryLowBg,
  onErrorContainer = Color(0xFF6B140C),
)

private val KairosDarkScheme = darkColorScheme(
  primary = CobaltPrimaryDark,
  onPrimary = Color(0xFF0D1D5C),
  primaryContainer = CobaltContainerDark,
  onPrimaryContainer = CobaltContainer,
  secondary = CoralSecondaryDark,
  onSecondary = Color(0xFF4F1808),
  secondaryContainer = CoralContainerDark,
  onSecondaryContainer = CoralContainer,
  tertiary = SageTertiaryDark,
  onTertiary = Color(0xFF063829),
  tertiaryContainer = SageContainerDark,
  onTertiaryContainer = SageContainer,
  background = SlateBackgroundDark,
  onBackground = LightInkDark,
  surface = SlateSurfaceDark,
  onSurface = LightInkDark,
  surfaceVariant = SlateSurfaceVariantDark,
  onSurfaceVariant = MutedInkDark,
  outline = SlateOutlineDark,
  error = Color(0xFFFF8A80),
  onError = Color(0xFF5A1109),
  errorContainer = Color(0xFF6B1E17),
  onErrorContainer = Color(0xFFFFDAD6),
)

private val KairosHighContrastScheme = lightColorScheme(
  primary = HighContrastPrimary,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFD6E0FF),
  onPrimaryContainer = Color.Black,
  secondary = Color(0xFFA83214),
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFFFDBD1),
  onSecondaryContainer = Color.Black,
  tertiary = Color(0xFF0B5C44),
  onTertiary = Color.White,
  tertiaryContainer = Color(0xFFC8F7E6),
  onTertiaryContainer = Color.Black,
  background = HighContrastBg,
  onBackground = HighContrastInk,
  surface = HighContrastSurface,
  onSurface = HighContrastInk,
  surfaceVariant = Color(0xFFE7E9F0),
  onSurfaceVariant = HighContrastInk,
  outline = HighContrastOutline,
  error = Color(0xFFA61B11),
  onError = Color.White,
  errorContainer = Color(0xFFFFD6D2),
  onErrorContainer = Color.Black,
)

val KairosShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun KairosEduTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  highContrast: Boolean = false,
  textScale: Float = 1.0f,
  dyslexiaMode: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = when {
    highContrast -> KairosHighContrastScheme
    darkTheme -> KairosDarkScheme
    else -> KairosLightScheme
  }
  val typography = buildKairosTypography(textScale = textScale, dyslexiaMode = dyslexiaMode)

  MaterialTheme(
    colorScheme = colorScheme,
    typography = typography,
    shapes = KairosShapes,
    content = content,
  )
}
