package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SemanticColors(
  val correctText: Color,
  val correctContainer: Color,
  val wrongText: Color,
  val wrongContainer: Color,
  val headerBackground: Color,
  val accentGold: Color,
  val accentGoldContainer: Color,
)

val LocalSemanticColors = staticCompositionLocalOf {
  SemanticColors(
    correctText = EmeraldCorrect,
    correctContainer = EmeraldContainerLight,
    wrongText = CrimsonWrong,
    wrongContainer = CrimsonContainerLight,
    headerBackground = NavyDeep,
    accentGold = AmberGold,
    accentGoldContainer = AmberSoft,
  )
}

private val LightColorScheme =
  lightColorScheme(
    primary = NavyDeep,
    onPrimary = PureWhite,
    primaryContainer = CobaltLight,
    onPrimaryContainer = NavyDeep,
    secondary = AmberGold,
    onSecondary = PureWhite,
    secondaryContainer = AmberSoft,
    onSecondaryContainer = InkDark,
    tertiary = CobaltPrimary,
    onTertiary = PureWhite,
    background = AlabasterBg,
    onBackground = InkDark,
    surface = PureWhite,
    onSurface = InkDark,
    surfaceVariant = Color(0xFFEAF0F7),
    onSurfaceVariant = SlateMuted,
    outline = SlateBorder,
    error = CrimsonWrong,
    onError = PureWhite,
    errorContainer = CrimsonContainerLight,
    onErrorContainer = CrimsonWrong,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = DarkBg,
    primaryContainer = NavySurface,
    onPrimaryContainer = InkLight,
    secondary = AmberBright,
    onSecondary = DarkBg,
    secondaryContainer = Color(0xFF452806),
    onSecondaryContainer = AmberSoft,
    tertiary = Color(0xFF93C5FD),
    onTertiary = DarkBg,
    background = DarkBg,
    onBackground = InkLight,
    surface = DarkSurface,
    onSurface = InkLight,
    surfaceVariant = DarkCard,
    onSurfaceVariant = SlateMutedLight,
    outline = DarkBorder,
    error = CrimsonBright,
    onError = DarkBg,
    errorContainer = CrimsonContainerDark,
    onErrorContainer = CrimsonBright,
  )

private val AppShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun FutureVisionTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val semanticColors =
    if (darkTheme) {
      SemanticColors(
        correctText = EmeraldBright,
        correctContainer = EmeraldContainerDark,
        wrongText = CrimsonBright,
        wrongContainer = CrimsonContainerDark,
        headerBackground = NavyDeep,
        accentGold = AmberBright,
        accentGoldContainer = Color(0xFF452806),
      )
    } else {
      SemanticColors(
        correctText = EmeraldCorrect,
        correctContainer = EmeraldContainerLight,
        wrongText = CrimsonWrong,
        wrongContainer = CrimsonContainerLight,
        headerBackground = NavyDeep,
        accentGold = AmberGold,
        accentGoldContainer = AmberSoft,
      )
    }

  CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}
