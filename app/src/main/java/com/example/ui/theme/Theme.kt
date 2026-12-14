package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val CommonsDarkColorScheme = darkColorScheme(
  primary = SeafoamLight,
  onPrimary = InkTeal,
  primaryContainer = SeafoamDark,
  onPrimaryContainer = SoftMint,
  secondary = CoralSoft,
  onSecondary = DeepRust,
  secondaryContainer = CoralDark,
  onSecondaryContainer = WarmPeach,
  tertiary = GoldSoft,
  onTertiary = DeepBronze,
  tertiaryContainer = GoldDark,
  onTertiaryContainer = SoftHoney,
  background = ObsidianBg,
  onBackground = LightSandText,
  surface = ObsidianSurface,
  onSurface = LightSandText,
  surfaceVariant = ObsidianCard,
  onSurfaceVariant = MutedSageText,
  surfaceContainerLowest = ObsidianBg,
  surfaceContainerLow = ObsidianSurface,
  surfaceContainer = ObsidianCard,
  surfaceContainerHigh = ObsidianHigh,
  outline = DarkOutline,
  outlineVariant = Color(0xFF2D3532),
)

private val CommonsLightColorScheme = lightColorScheme(
  primary = DeepTeal,
  onPrimary = Color.White,
  primaryContainer = SoftMint,
  onPrimaryContainer = InkTeal,
  secondary = Terracotta,
  onSecondary = Color.White,
  secondaryContainer = WarmPeach,
  onSecondaryContainer = DeepRust,
  tertiary = AmberGold,
  onTertiary = DeepBronze,
  tertiaryContainer = SoftHoney,
  onTertiaryContainer = DeepBronze,
  background = WarmAlabaster,
  onBackground = CharcoalInk,
  surface = WarmAlabaster,
  onSurface = CharcoalInk,
  surfaceVariant = SoftSand,
  onSurfaceVariant = SlateMuted,
  surfaceContainerLowest = CardCream,
  surfaceContainerLow = SoftSand,
  surfaceContainer = Color(0xFFEDEAE2),
  surfaceContainerHigh = MutedStone,
  outline = HairlineWarm,
  outlineVariant = Color(0xFFE7E2D8),
)

val CommonsShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CommonsTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = when {
    dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
      val context = LocalContext.current
      if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    darkTheme -> CommonsDarkColorScheme
    else -> CommonsLightColorScheme
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = CommonsTypography,
    shapes = CommonsShapes,
    content = content,
  )
}
