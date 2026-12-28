package com.example.studio.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.studio.data.AppOrientationMode
import com.example.studio.data.AppSettings
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldAudio
import com.example.ui.theme.RoseAlert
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

private enum class ContactAppKind(val label: String, val accent: Color) {
  TELEGRAM("Telegram", Color(0xFF26A5E4)),
  EMAIL("Email", Color(0xFFEA4335)),
  INSTAGRAM("Instagram", Color(0xFFE1306C)),
  YOUTUBE("YouTube", Color(0xFFFF0000)),
}

private const val SECRET_CREATOR_PIN = "888130036146"
private const val SECRET_REQUIRED_TAPS = 10
private const val SECRET_TAP_RESET_MS = 4_500L

@Composable
fun StudioSettingsDialog(
  settings: AppSettings,
  licenseLabel: String,
  onUpdateSettings: (AppSettings) -> Unit,
  onOpenLicenseInfo: () -> Unit,
  onDismiss: () -> Unit,
  onSecretCreatorUnlock: () -> Unit = {},
) {
  var subPage by remember { mutableStateOf(SettingsSubPage.NONE) }
  var secretTapCount by remember { mutableIntStateOf(0) }
  var lastSecretTapMs by remember { mutableLongStateOf(0L) }
  var showSecretPasswordDialog by remember { mutableStateOf(false) }
  var secretPasswordInput by remember { mutableStateOf("") }
  var secretPasswordError by remember { mutableStateOf<String?>(null) }

  val context = LocalContext.current

  fun openContactLink(kind: ContactAppKind) {
    val intent = when (kind) {
      ContactAppKind.TELEGRAM -> Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/perfectkeshav"))
      ContactAppKind.EMAIL -> Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:vkasb01@gmail.com"))
      ContactAppKind.INSTAGRAM -> Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/perfectkeshav"))
      ContactAppKind.YOUTUBE -> Intent(Intent.ACTION_VIEW, Uri.parse("https://youtube.com/@nbooster?si=bc-3DOuIS9P9Y3Ey"))
    }
    runCatching {
      context.startActivity(intent)
    }.onFailure {
      val fallbackMsg = if (kind == ContactAppKind.EMAIL) "No email app found." else "Unable to open ${kind.label}."
      Toast.makeText(context, fallbackMsg, Toast.LENGTH_SHORT).show()
    }
  }

  if (showSecretPasswordDialog) {
    AlertDialog(
      onDismissRequest = {
        showSecretPasswordDialog = false
        secretPasswordInput = ""
        secretPasswordError = null
      },
      containerColor = StudioSurfaceElevated,
      icon = { Icon(Icons.Default.Lock, contentDescription = null, tint = VioletRig) },
      title = { Text("Enter Password", color = TextPrimary, fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = secretPasswordInput,
            onValueChange = {
              secretPasswordInput = it
              secretPasswordError = null
            },
            label = { Text("Password") },
            singleLine = true,
            isError = secretPasswordError != null,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            supportingText = secretPasswordError?.let { err ->
              { Text(err, color = RoseAlert, fontSize = 11.sp) }
            },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("secret_password_input"),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (secretPasswordInput.trim() == SECRET_CREATOR_PIN) {
              showSecretPasswordDialog = false
              secretPasswordInput = ""
              secretPasswordError = null
              subPage = SettingsSubPage.NONE
              onUpdateSettings(settings.copy(isCreatorUnlocked = true))
              onDismiss()
              onSecretCreatorUnlock()
            } else {
              secretPasswordError = "Incorrect password"
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldAudio, contentColor = StudioVoid),
          modifier = Modifier.testTag("secret_password_submit"),
        ) {
          Text("Unlock", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(
          onClick = {
            showSecretPasswordDialog = false
            secretPasswordInput = ""
            secretPasswordError = null
          },
        ) {
          Text("Cancel", color = TextSecondary)
        }
      },
    )
    return
  }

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
        onDismissRequest = {
          secretTapCount = 0
          subPage = SettingsSubPage.NONE
        },
        containerColor = StudioSurfaceElevated,
        icon = { Icon(Icons.Default.Info, contentDescription = null, tint = VioletRig) },
        title = { Text("About Us", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
          Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text("VectorAnim Studio", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = CyanElectric)
            Text("Version ${BuildConfig.VERSION_NAME}", fontSize = 12.sp, color = TextSecondary)
            Text(
              text = "An offline 2D cartoon animation, character rig, lip-sync voice recording, and multi-track timeline studio built for creators on Android.",
              fontSize = 12.sp,
              color = TextPrimary,
            )
            Spacer(Modifier.height(6.dp))
            HorizontalDivider(color = StudioBorder)
            Spacer(Modifier.height(2.dp))
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(StudioSurface)
                .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "Prompted By :-",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CyanElectric,
                textAlign = TextAlign.Center,
              )
              Text(
                text = "Vinod Kumar Keshav",
                fontSize = 22.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Black,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("about_prompted_by_name")
                  .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                  ) {
                    val now = System.currentTimeMillis()
                    secretTapCount = if (now - lastSecretTapMs > SECRET_TAP_RESET_MS) 1 else secretTapCount + 1
                    lastSecretTapMs = now
                    if (secretTapCount >= SECRET_REQUIRED_TAPS) {
                      secretTapCount = 0
                      if (settings.isCreatorUnlocked) {
                        subPage = SettingsSubPage.NONE
                        onDismiss()
                        onSecretCreatorUnlock()
                      } else {
                        secretPasswordInput = ""
                        secretPasswordError = null
                        showSecretPasswordDialog = true
                      }
                    }
                  }
                  .padding(horizontal = 6.dp, vertical = 4.dp),
              )
            }
          }
        },
        confirmButton = {
          TextButton(
            onClick = {
              secretTapCount = 0
              subPage = SettingsSubPage.NONE
            },
          ) {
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
        title = { Text("Contacts", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              ContactLogoBlock(
                kind = ContactAppKind.TELEGRAM,
                testTag = "contact_block_telegram",
                modifier = Modifier.weight(1f),
                onClick = { openContactLink(ContactAppKind.TELEGRAM) },
              )
              ContactLogoBlock(
                kind = ContactAppKind.EMAIL,
                testTag = "contact_block_email",
                modifier = Modifier.weight(1f),
                onClick = { openContactLink(ContactAppKind.EMAIL) },
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              ContactLogoBlock(
                kind = ContactAppKind.INSTAGRAM,
                testTag = "contact_block_instagram",
                modifier = Modifier.weight(1f),
                onClick = { openContactLink(ContactAppKind.INSTAGRAM) },
              )
              ContactLogoBlock(
                kind = ContactAppKind.YOUTUBE,
                testTag = "contact_block_youtube",
                modifier = Modifier.weight(1f),
                onClick = { openContactLink(ContactAppKind.YOUTUBE) },
              )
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
        ) {
          secretTapCount = 0
          subPage = SettingsSubPage.ABOUT
        }
        SettingsRowItem(
          title = "Contacts",
          subtitle = "Telegram • Email • Instagram • YouTube",
          icon = Icons.Default.Email,
          accent = EmeraldAudio,
          testTag = "settings_contact_row",
        ) { subPage = SettingsSubPage.CONTACT }
        if (settings.isCreatorUnlocked) {
          SettingsRowItem(
            title = "Custom Packs & Tools",
            subtitle = "Import ZIP, Scene, Vehicle & Export",
            icon = Icons.Default.AccessibilityNew,
            accent = VioletRig,
            testTag = "settings_creator_row",
          ) {
            onDismiss()
            onSecretCreatorUnlock()
          }
        }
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
private fun ContactLogoBlock(
  kind: ContactAppKind,
  testTag: String,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = StudioSurface,
    tonalElevation = 2.dp,
    modifier = modifier
      .height(104.dp)
      .border(1.2.dp, kind.accent.copy(alpha = 0.50f), RoundedCornerShape(14.dp))
      .clip(RoundedCornerShape(14.dp))
      .testTag(testTag)
      .clickable(onClick = onClick),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      ContactBrandLogo(kind = kind, modifier = Modifier.size(46.dp))
      Text(
        text = kind.label,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun ContactBrandLogo(
  kind: ContactAppKind,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.size(46.dp)) {
      val w = size.width
      val h = size.height
      when (kind) {
        ContactAppKind.TELEGRAM -> {
          drawCircle(color = Color(0xFF26A5E4))
          val plane = Path().apply {
            moveTo(w * 0.22f, h * 0.50f)
            lineTo(w * 0.76f, h * 0.28f)
            lineTo(w * 0.66f, h * 0.74f)
            lineTo(w * 0.49f, h * 0.60f)
            lineTo(w * 0.39f, h * 0.68f)
            lineTo(w * 0.41f, h * 0.54f)
            close()
          }
          drawPath(plane, color = Color.White)
          val fold = Path().apply {
            moveTo(w * 0.41f, h * 0.54f)
            lineTo(w * 0.70f, h * 0.34f)
            lineTo(w * 0.49f, h * 0.60f)
            close()
          }
          drawPath(fold, color = Color(0xFFC8DAEA))
        }

        ContactAppKind.EMAIL -> {
          drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.06f, h * 0.16f),
            size = Size(w * 0.88f, h * 0.68f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
          )
          val leftEdge = Path().apply {
            moveTo(w * 0.12f, h * 0.26f)
            lineTo(w * 0.50f, h * 0.55f)
            lineTo(w * 0.88f, h * 0.26f)
          }
          drawPath(
            path = leftEdge,
            color = Color(0xFFEA4335),
            style = Stroke(width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round),
          )
          drawLine(
            color = Color(0xFF4285F4),
            start = Offset(w * 0.13f, h * 0.27f),
            end = Offset(w * 0.13f, h * 0.75f),
            strokeWidth = w * 0.11f,
            cap = StrokeCap.Round,
          )
          drawLine(
            color = Color(0xFF34A853),
            start = Offset(w * 0.87f, h * 0.27f),
            end = Offset(w * 0.87f, h * 0.75f),
            strokeWidth = w * 0.11f,
            cap = StrokeCap.Round,
          )
        }

        ContactAppKind.INSTAGRAM -> {
          drawRoundRect(
            brush = Brush.linearGradient(
              colors = listOf(Color(0xFFFEDA75), Color(0xFFFA7E1E), Color(0xFFD62976), Color(0xFF962FBF), Color(0xFF4F5BD5)),
              start = Offset(0f, h),
              end = Offset(w, 0f),
            ),
            topLeft = Offset(w * 0.04f, h * 0.04f),
            size = Size(w * 0.92f, h * 0.92f),
            cornerRadius = CornerRadius(w * 0.26f, w * 0.26f),
          )
          drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.20f, h * 0.20f),
            size = Size(w * 0.60f, h * 0.60f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
            style = Stroke(width = w * 0.065f),
          )
          drawCircle(
            color = Color.White,
            radius = w * 0.145f,
            center = Offset(w * 0.50f, h * 0.50f),
            style = Stroke(width = w * 0.065f),
          )
          drawCircle(
            color = Color.White,
            radius = w * 0.042f,
            center = Offset(w * 0.665f, h * 0.335f),
          )
        }

        ContactAppKind.YOUTUBE -> {
          drawRoundRect(
            color = Color(0xFFFF0000),
            topLeft = Offset(w * 0.04f, h * 0.18f),
            size = Size(w * 0.92f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.20f, w * 0.20f),
          )
          val play = Path().apply {
            moveTo(w * 0.41f, h * 0.35f)
            lineTo(w * 0.67f, h * 0.50f)
            lineTo(w * 0.41f, h * 0.65f)
            close()
          }
          drawPath(play, color = Color.White)
        }
      }
    }
  }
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
