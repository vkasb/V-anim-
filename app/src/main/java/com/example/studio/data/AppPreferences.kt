package com.example.studio.data

import android.content.Context
import android.content.pm.ActivityInfo

enum class AppOrientationMode(val label: String, val activityInfo: Int) {
  AUTO("Auto", ActivityInfo.SCREEN_ORIENTATION_FULL_USER),
  PORTRAIT("Portrait", ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT),
  LANDSCAPE("Landscape", ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE),
}

data class AppSettings(
  val isLightMode: Boolean = false,
  val orientationMode: AppOrientationMode = AppOrientationMode.AUTO,
  val isCreatorUnlocked: Boolean = false,
)

object AppPreferences {
  private const val PREFS_NAME = "vas_app_settings"
  private const val KEY_LIGHT_MODE = "light_mode"
  private const val KEY_ORIENTATION = "orientation_mode"
  private const val KEY_CREATOR_UNLOCKED = "creator_unlocked"

  fun load(context: Context): AppSettings {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val isLight = prefs.getBoolean(KEY_LIGHT_MODE, false)
    val orientName = prefs.getString(KEY_ORIENTATION, AppOrientationMode.AUTO.name)
    val orient = runCatching { AppOrientationMode.valueOf(orientName ?: AppOrientationMode.AUTO.name) }
      .getOrDefault(AppOrientationMode.AUTO)
    val creatorUnlocked = prefs.getBoolean(KEY_CREATOR_UNLOCKED, false)
    return AppSettings(
      isLightMode = isLight,
      orientationMode = orient,
      isCreatorUnlocked = creatorUnlocked,
    )
  }

  fun save(context: Context, settings: AppSettings) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putBoolean(KEY_LIGHT_MODE, settings.isLightMode)
      .putString(KEY_ORIENTATION, settings.orientationMode.name)
      .putBoolean(KEY_CREATOR_UNLOCKED, settings.isCreatorUnlocked)
      .apply()
  }
}
