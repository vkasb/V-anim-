package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StudioDarkColorScheme = darkColorScheme(
  primary = CyanElectric,
  onPrimary = Color(0xFF001F28),
  primaryContainer = CyanContainer,
  onPrimaryContainer = Color(0xFFB5F2FF),
  secondary = CoralAccent,
  onSecondary = Color(0xFF2D0A00),
  secondaryContainer = CoralContainer,
  onSecondaryContainer = Color(0xFFFFDAD2),
  tertiary = AmberKeyframe,
  onTertiary = Color(0xFF281B00),
  background = StudioVoid,
  onBackground = TextPrimary,
  surface = StudioSurface,
  onSurface = TextPrimary,
  surfaceVariant = StudioSurfaceElevated,
  onSurfaceVariant = TextSecondary,
  surfaceContainerHighest = StudioSurfaceHighest,
  outline = StudioBorder,
  error = RoseAlert,
  onError = Color(0xFF31000B),
)

@Composable
fun VectorAnimTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = StudioDarkColorScheme,
    typography = StudioTypography,
    content = content,
  )
}
