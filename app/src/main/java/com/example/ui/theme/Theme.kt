package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color

private val StudioDarkColorScheme = darkColorScheme(
  primary = Color(0xFF22D3EE),
  onPrimary = Color(0xFF001F28),
  primaryContainer = Color(0xFF0E4A5C),
  onPrimaryContainer = Color(0xFFB5F2FF),
  secondary = Color(0xFFFF6B4A),
  onSecondary = Color(0xFF2D0A00),
  secondaryContainer = Color(0xFF5C2217),
  onSecondaryContainer = Color(0xFFFFDAD2),
  tertiary = Color(0xFFFBBF24),
  onTertiary = Color(0xFF281B00),
  background = Color(0xFF0A0D14),
  onBackground = Color(0xFFF1F5F9),
  surface = Color(0xFF121722),
  onSurface = Color(0xFFF1F5F9),
  surfaceVariant = Color(0xFF1A2232),
  onSurfaceVariant = Color(0xFF94A3B8),
  surfaceContainerHighest = Color(0xFF232D42),
  outline = Color(0xFF2E3B54),
  error = Color(0xFFFB7185),
  onError = Color(0xFF31000B),
)

private val StudioLightColorScheme = lightColorScheme(
  primary = Color(0xFF0284C7),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFE0F2FE),
  onPrimaryContainer = Color(0xFF0C4A6E),
  secondary = Color(0xFFEA580C),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFFFEDD5),
  onSecondaryContainer = Color(0xFF7C2D12),
  tertiary = Color(0xFFD97706),
  onTertiary = Color(0xFFFFFFFF),
  background = Color(0xFFF1F5F9),
  onBackground = Color(0xFF0F172A),
  surface = Color(0xFFFFFFFF),
  onSurface = Color(0xFF0F172A),
  surfaceVariant = Color(0xFFF8FAFC),
  onSurfaceVariant = Color(0xFF334155),
  surfaceContainerHighest = Color(0xFFE2E8F0),
  outline = Color(0xFFCBD5E1),
  error = Color(0xFFE11D48),
  onError = Color(0xFFFFFFFF),
)

@Composable
fun VectorAnimTheme(
  isLightMode: Boolean = false,
  content: @Composable () -> Unit,
) {
  StudioPaletteController.apply(isLightMode)
  SideEffect {
    StudioPaletteController.apply(isLightMode)
  }
  MaterialTheme(
    colorScheme = if (isLightMode) StudioLightColorScheme else StudioDarkColorScheme,
    typography = StudioTypography,
    content = content,
  )
}
