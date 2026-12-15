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

private val TelegramDarkColorScheme = darkColorScheme(
  primary = TelegramNightAccent,
  onPrimary = Color.White,
  primaryContainer = TelegramNightAccentContainer,
  onPrimaryContainer = Color(0xFFD6ECFF),
  secondary = TelegramCyan,
  onSecondary = Color(0xFF05273A),
  secondaryContainer = Color(0xFF1E3B52),
  onSecondaryContainer = Color(0xFFCCE8FF),
  tertiary = Color(0xFF66B966),
  onTertiary = Color(0xFF072807),
  tertiaryContainer = TelegramNightBubbleOut,
  onTertiaryContainer = Color(0xFFE2F1FF),
  background = TelegramNightBg,
  onBackground = TelegramNightInk,
  surface = TelegramNightBg,
  onSurface = TelegramNightInk,
  surfaceVariant = TelegramNightSurface,
  onSurfaceVariant = TelegramNightMuted,
  surfaceContainerLowest = TelegramNightBubbleIn,
  surfaceContainerLow = TelegramNightSurface,
  surfaceContainer = TelegramNightHeader,
  surfaceContainerHigh = Color(0xFF273747),
  outline = TelegramNightDivider,
  outlineVariant = Color(0xFF23303F),
)

private val TelegramLightColorScheme = lightColorScheme(
  primary = TelegramSkyAccent,
  onPrimary = Color.White,
  primaryContainer = TelegramSkySoft,
  onPrimaryContainer = TelegramInkBlue,
  secondary = TelegramBlue,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFE3EFF9),
  onSecondaryContainer = Color(0xFF1A3A54),
  tertiary = TelegramTimestampOutLight,
  onTertiary = Color.White,
  tertiaryContainer = TelegramBubbleOutLight,
  onTertiaryContainer = Color(0xFF1B441B),
  background = TelegramLightBg,
  onBackground = TelegramLightInk,
  surface = TelegramLightBg,
  onSurface = TelegramLightInk,
  surfaceVariant = TelegramLightSurface,
  onSurfaceVariant = TelegramLightMuted,
  surfaceContainerLowest = Color.White,
  surfaceContainerLow = TelegramLightSurface,
  surfaceContainer = Color(0xFFECEEF1),
  surfaceContainerHigh = Color(0xFFE3E6EA),
  outline = TelegramLightDivider,
  outlineVariant = Color(0xFFE8EAED),
)

val CommonsShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CommonsTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) TelegramDarkColorScheme else TelegramLightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = CommonsTypography,
    shapes = CommonsShapes,
    content = content,
  )
}
