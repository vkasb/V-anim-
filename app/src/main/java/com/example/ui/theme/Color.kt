package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// Dynamic Broadcast Studio Palette (switches cleanly between Dark and Light mode)
var StudioVoid by mutableStateOf(Color(0xFF0A0D14))
  private set
var StudioSurface by mutableStateOf(Color(0xFF121722))
  private set
var StudioSurfaceElevated by mutableStateOf(Color(0xFF1A2232))
  private set
var StudioSurfaceHighest by mutableStateOf(Color(0xFF232D42))
  private set
var StudioBorder by mutableStateOf(Color(0xFF2E3B54))
  private set

var CyanElectric by mutableStateOf(Color(0xFF22D3EE))
  private set
var CyanContainer by mutableStateOf(Color(0xFF0E4A5C))
  private set
var CoralAccent by mutableStateOf(Color(0xFFFF6B4A))
  private set
var CoralContainer by mutableStateOf(Color(0xFF5C2217))
  private set
var AmberKeyframe by mutableStateOf(Color(0xFFFBBF24))
  private set
var EmeraldAudio by mutableStateOf(Color(0xFF34D399))
  private set
var VioletRig by mutableStateOf(Color(0xFFA78BFA))
  private set
var RoseAlert by mutableStateOf(Color(0xFFFB7185))
  private set

var TextPrimary by mutableStateOf(Color(0xFFF1F5F9))
  private set
var TextSecondary by mutableStateOf(Color(0xFF94A3B8))
  private set
var TextMuted by mutableStateOf(Color(0xFF64748B))
  private set

object StudioPaletteController {
  fun apply(isLightMode: Boolean) {
    if (isLightMode) {
      StudioVoid = Color(0xFFF1F5F9)
      StudioSurface = Color(0xFFFFFFFF)
      StudioSurfaceElevated = Color(0xFFF8FAFC)
      StudioSurfaceHighest = Color(0xFFE2E8F0)
      StudioBorder = Color(0xFFCBD5E1)

      CyanElectric = Color(0xFF0284C7)
      CyanContainer = Color(0xFFE0F2FE)
      CoralAccent = Color(0xFFEA580C)
      CoralContainer = Color(0xFFFFEDD5)
      AmberKeyframe = Color(0xFFD97706)
      EmeraldAudio = Color(0xFF059669)
      VioletRig = Color(0xFF7C3AED)
      RoseAlert = Color(0xFFE11D48)

      TextPrimary = Color(0xFF0F172A)
      TextSecondary = Color(0xFF334155)
      TextMuted = Color(0xFF64748B)
    } else {
      StudioVoid = Color(0xFF0A0D14)
      StudioSurface = Color(0xFF121722)
      StudioSurfaceElevated = Color(0xFF1A2232)
      StudioSurfaceHighest = Color(0xFF232D42)
      StudioBorder = Color(0xFF2E3B54)

      CyanElectric = Color(0xFF22D3EE)
      CyanContainer = Color(0xFF0E4A5C)
      CoralAccent = Color(0xFFFF6B4A)
      CoralContainer = Color(0xFF5C2217)
      AmberKeyframe = Color(0xFFFBBF24)
      EmeraldAudio = Color(0xFF34D399)
      VioletRig = Color(0xFFA78BFA)
      RoseAlert = Color(0xFFFB7185)

      TextPrimary = Color(0xFFF1F5F9)
      TextSecondary = Color(0xFF94A3B8)
      TextMuted = Color(0xFF64748B)
    }
  }
}
