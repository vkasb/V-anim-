package com.example.studio.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.studio.data.AppOrientationMode
import com.example.studio.data.AppSettings
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldAudio
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletRig

private enum class SettingsSubPage {
  NONE, PRIVACY, ABOUT, CONTACT
}

@Composable
fun StudioSettingsDialog(
  settings: AppSettings,
  licenseLabel: String,
  onUpdateSettings: (AppSettings) -> Unit,
  onOpenLicenseInfo: () -> Unit,
  onDismiss: () -> Unit,
) {
  var subPage by remember { mutableStateOf(SettingsSubPage.NONE) }
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current
  val contactEmail = "vkasb07@gmail.com"

  when (subPage) {
    SettingsSubPage.PRIVACY -> {
      AlertDialog(
        onDismissRequest = { subPage = SettingsSubPage.NONE },
        containerColor = StudioSurfaceElevated,
        icon = { Icon(Icons.Default.PrivacyTip, contentDescription = null, tint = CyanElectric) },
        title = { Text("Privacy Policy", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
          Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "VectorAnim Studio is a 100% offline creative application. It does not require an internet connection and does not send your personal data, projects, audio recordings, images, or videos to any external server.",
              fontSize = 12.sp,
              color = TextPrimary,
            )
            Text(
              text = "• Microphone permission is used strictly on-device when you record voice tracks.\n• Files selected via the system file picker remain solely inside your device storage and local app projects.\n• Activation verification runs offline using a device-bound identifier.",
              fontSize = 12.sp,
              color = TextSecondary,
            )
          }
        },
        confirmButton = {
          TextButton(onClick = { subPage = SettingsSubPage.NONE }) {
            Text("Back", color = CyanElectric, fontWeight = FontWeight.Bold)
          }
        },
      )
      return
    }
    SettingsSubPage.ABOUT -> {
      AlertDialog(
        onDismissRequest = { subPage = SettingsSubPage.NONE },
        containerColor = StudioSurfaceElevated,
        icon = { Icon(Icons.Default.Info, contentDescription = null, tint = VioletRig) },
        title = { Text("About Us", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("VectorAnim Studio", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = CyanElectric)
            Text("Version ${BuildConfig.VERSION_NAME}", fontSize = 12.sp, color = TextSecondary)
            Text(
              text = "An offline 2D cartoon animation, character rig, lip-sync voice recording, and multi-track timeline studio built for creators on Android.",
              fontSize = 12.sp,
              color = TextPrimary,
            )
          }
        },
        confirmButton = {
          TextButton(onClick = { subPage = SettingsSubPage.NONE }) {
            Text("Back", color = CyanElectric, fontWeight = FontWeight.Bold)
          }
        },
      )
      return
    }
    SettingsSubPage.CONTACT -> {
      AlertDialog(
        onDismissRequest = { subPage = SettingsSubPage.NONE },
        containerColor = StudioSurfaceElevated,
        icon = { Icon(Icons.Default.Email, contentDescription = null, tint = EmeraldAudio) },
        title = { Text("Contact", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "Support, activation key, ya feedback ke liye neeche email par sampark karein:",
              fontSize = 12.sp,
              color = TextSecondary,
            )
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(StudioSurface)
                .border(0.8.dp, StudioBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(contactEmail, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CyanElectric, modifier = Modifier.weight(1f))
              IconButton(
                onClick = {
                  clipboard.setText(AnnotatedString(contactEmail))
                  Toast.makeText(context, "Email copied!", Toast.LENGTH_SHORT).show()
                },
              ) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Copy email", tint = CyanElectric, modifier = Modifier.size(18.dp))
              }
            }
            TextButton(
              onClick = {
                runCatching {
                  context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$contactEmail")))
                }.onFailure {
                  Toast.makeText(context, "No email app found.", Toast.LENGTH_SHORT).show()
                }
              },
              modifier = Modifier.fillMaxWidth(),
            ) {
              Icon(Icons.Default.Email, contentDescription = null, tint = EmeraldAudio, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Open Email App", color = EmeraldAudio, fontWeight = FontWeight.Bold)
            }
          }
        },
        confirmButton = {
          TextButton(onClick = { subPage = SettingsSubPage.NONE }) {
            Text("Back", color = CyanElectric, fontWeight = FontWeight.Bold)
          }
        },
      )
      return
    }
    SettingsSubPage.NONE -> Unit
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = StudioSurfaceElevated,
    icon = { Icon(Icons.Default.Settings, contentDescription = null, tint = CyanElectric) },
    title = { Text("Settings", color = TextPrimary, fontWeight = FontWeight.ExtraBold) },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Theme toggle (Dark / Light)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(StudioSurface)
            .border(0.8.dp, StudioBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
          ) {
            Icon(
              imageVector = if (settings.isLightMode) Icons.Default.LightMode else Icons.Default.DarkMode,
              contentDescription = null,
              tint = CyanElectric,
              modifier = Modifier.size(20.dp),
            )
            Column {
              Text("Appearance", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
              Text(
                text = if (settings.isLightMode) "Light Mode" else "Dark Mode",
                fontSize = 11.sp,
                color = TextSecondary,
              )
            }
          }
          Switch(
            checked = settings.isLightMode,
            onCheckedChange = { onUpdateSettings(settings.copy(isLightMode = it)) },
            modifier = Modifier.testTag("settings_theme_switch"),
          )
        }

        // Screen Orientation selector (Auto / Portrait / Landscape)
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(StudioSurface)
            .border(0.8.dp, StudioBorder, RoundedCornerShape(12.dp))
            .padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Default.ScreenRotation, contentDescription = null, tint = VioletRig, modifier = Modifier.size(18.dp))
            Text("Screen Orientation", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            AppOrientationMode.entries.forEach { mode ->
              val selected = settings.orientationMode == mode
              FilterChip(
                selected = selected,
                onClick = { onUpdateSettings(settings.copy(orientationMode = mode)) },
                label = { Text(mode.label, fontSize = 10.sp, maxLines = 1) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = CyanElectric,
                  selectedLabelColor = StudioVoid,
                ),
                modifier = Modifier
                  .weight(1f)
                  .testTag("settings_orient_${mode.name.lowercase()}"),
              )
            }
          }
        }

        HorizontalDivider(color = StudioBorder)

        SettingsRowItem(
          title = "License & Activation",
          subtitle = licenseLabel,
          icon = Icons.Default.VerifiedUser,
          accent = EmeraldAudio,
          testTag = "settings_license_row",
        ) {
          onDismiss()
          onOpenLicenseInfo()
        }
        SettingsRowItem(
          title = "Privacy Policy",
          subtitle = "100% offline data privacy details",
          icon = Icons.Default.PrivacyTip,
          accent = CyanElectric,
          testTag = "settings_privacy_row",
        ) { subPage = SettingsSubPage.PRIVACY }
        SettingsRowItem(
          title = "About Us",
          subtitle = "VectorAnim Studio v${BuildConfig.VERSION_NAME}",
          icon = Icons.Default.Info,
          accent = VioletRig,
          testTag = "settings_about_row",
        ) { subPage = SettingsSubPage.ABOUT }
        SettingsRowItem(
          title = "Contact",
          subtitle = contactEmail,
          icon = Icons.Default.Email,
          accent = EmeraldAudio,
          testTag = "settings_contact_row",
        ) { subPage = SettingsSubPage.CONTACT }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("Close", color = CyanElectric, fontWeight = FontWeight.Bold)
      }
    },
  )
}

@Composable
private fun SettingsRowItem(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accent: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = StudioSurface,
    modifier = Modifier
      .fillMaxWidth()
      .border(0.8.dp, StudioBorder, RoundedCornerShape(10.dp))
      .clip(RoundedCornerShape(10.dp))
      .testTag(testTag)
      .clickable { onClick() },
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(50.dp)
        .padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1)
        Text(subtitle, fontSize = 10.sp, color = TextSecondary, maxLines = 1)
      }
    }
  }
}
