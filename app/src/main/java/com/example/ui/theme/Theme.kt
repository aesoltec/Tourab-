package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GeomancieDarkColorScheme = darkColorScheme(
  primary = BurnishedGold,
  onPrimary = Color(0xFF241700),
  primaryContainer = BurnishedGoldContainer,
  onPrimaryContainer = Color(0xFFFFE7AE),
  secondary = TerracottaGlow,
  onSecondary = Color(0xFF2A1003),
  secondaryContainer = TerracottaDarkContainer,
  onSecondaryContainer = Color(0xFFFFDCC9),
  tertiary = NightIndigo,
  onTertiary = Color(0xFF0A1D36),
  tertiaryContainer = NightIndigoContainer,
  onTertiaryContainer = Color(0xFFD7E3F7),
  background = ObsidianBackground,
  onBackground = ParchmentText,
  surface = ObsidianSurface,
  onSurface = ParchmentText,
  surfaceVariant = ObsidianSurfaceVariant,
  onSurfaceVariant = WarmSandMutedText,
  outline = OutlineObsidian,
  outlineVariant = Color(0xFF392D1D),
)

private val GeomancieLightColorScheme = lightColorScheme(
  primary = TerracottaPrimary,
  onPrimary = Color.White,
  primaryContainer = TerracottaContainer,
  onPrimaryContainer = Color(0xFF3E1003),
  secondary = SacredGoldSecondary,
  onSecondary = Color.White,
  secondaryContainer = SacredGoldContainer,
  onSecondaryContainer = Color(0xFF2E1E00),
  tertiary = SahelIndigoTertiary,
  onTertiary = Color.White,
  tertiaryContainer = SahelIndigoContainer,
  onTertiaryContainer = Color(0xFF0F213B),
  background = SandBackground,
  onBackground = EspressoText,
  surface = SandSurface,
  onSurface = EspressoText,
  surfaceVariant = SandSurfaceVariant,
  onSurfaceVariant = EarthMutedText,
  outline = OutlineSand,
  outlineVariant = Color(0xFFE3D5C2),
)

private val GeomancieShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
)

@Composable
fun GeomancieTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) GeomancieDarkColorScheme else GeomancieLightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = GeomancieTypography,
    shapes = GeomancieShapes,
    content = content,
  )
}
