package com.example.studio.license

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberKeyframe
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldAudio
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHighest
import com.example.ui.theme.StudioVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ActivationScreen(
  status: LicenseStatus,
  errorMessage: String?,
  onActivate: (String) -> Unit,
  onRecheckClock: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current
  var keyInput by remember { mutableStateOf("") }

  val isClockTampered = status is LicenseStatus.ClockTampered
  val isExpired = status is LicenseStatus.Expired
  val badgeColor = when (status) {
    is LicenseStatus.ClockTampered -> AmberKeyframe
    is LicenseStatus.Expired -> RoseAlert
    else -> CyanElectric
  }
  val badgeText = when (status) {
    is LicenseStatus.ClockTampered -> "CLOCK TAMPERED"
    is LicenseStatus.Expired -> "KEY EXPIRED"
    else -> "ACTIVATION REQUIRED"
  }
  val infoMessage = errorMessage ?: when (status) {
    is LicenseStatus.ClockTampered -> status.message
    is LicenseStatus.Expired -> status.message
    is LicenseStatus.NotActivated -> status.message
    is LicenseStatus.Activated -> null
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(StudioVoid)
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 480.dp)
        .clip(RoundedCornerShape(20.dp))
        .background(StudioSurface)
        .border(1.dp, StudioBorder, RoundedCornerShape(20.dp))
        .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier = Modifier
          .size(64.dp)
          .clip(CircleShape)
          .background(badgeColor.copy(alpha = 0.14f))
          .border(1.5.dp, badgeColor.copy(alpha = 0.55f), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = when {
            isClockTampered -> Icons.Default.Schedule
            isExpired -> Icons.Default.Warning
            else -> Icons.Default.Lock
          },
          contentDescription = badgeText,
          tint = badgeColor,
          modifier = Modifier.size(30.dp),
        )
      }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(99.dp),
          color = badgeColor.copy(alpha = 0.16f),
          modifier = Modifier.border(0.8.dp, badgeColor.copy(alpha = 0.6f), RoundedCornerShape(99.dp)),
        ) {
          Text(
            text = badgeText,
            color = badgeColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.8.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
          )
        }
        Text(
          text = "VectorAnim Studio",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.ExtraBold,
          color = TextPrimary,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "Is device ko unlock karne ke liye neeche diya gaya Device ID bhejein aur apni Activation Key daalein.",
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
          textAlign = TextAlign.Center,
        )
      }

      // Error / Clock Tamper Warning Banner
      if (!infoMessage.isNullOrBlank()) {
        val alertColor = if (isClockTampered) AmberKeyframe else RoseAlert
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(alertColor.copy(alpha = 0.12f))
            .border(1.dp, alertColor.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(12.dp)
            .testTag("activation_error_banner"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = if (isClockTampered) Icons.Default.Schedule else Icons.Default.Warning,
            contentDescription = null,
            tint = alertColor,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = infoMessage,
            color = TextPrimary,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium,
          )
        }
      }

      // Device ID Card
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(StudioSurfaceElevated)
          .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
          .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = "YOUR DEVICE ID",
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
          color = TextSecondary,
          letterSpacing = 0.7.sp,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = status.deviceId,
            fontFamily = FontFamily.Monospace,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = CyanElectric,
            modifier = Modifier
              .weight(1f)
              .testTag("activation_device_id"),
          )
          IconButton(
            onClick = {
              clipboard.setText(AnnotatedString(status.deviceId))
              Toast.makeText(context, "Device ID copied!", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.testTag("btn_copy_device_id"),
          ) {
            Icon(
              imageVector = Icons.Default.ContentCopy,
              contentDescription = "Copy Device ID",
              tint = CyanElectric,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      if (isClockTampered) {
        OutlinedButton(
          onClick = onRecheckClock,
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("btn_recheck_clock"),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberKeyframe),
        ) {
          Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text("Date Sahi Kar Di — Check Again", fontWeight = FontWeight.Bold)
        }
      }

      // Activation Key Input
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "ACTIVATION KEY",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            letterSpacing = 0.7.sp,
          )
          Surface(
            shape = RoundedCornerShape(99.dp),
            color = StudioSurfaceHighest,
            modifier = Modifier
              .border(0.8.dp, StudioBorder, RoundedCornerShape(99.dp))
              .clip(RoundedCornerShape(99.dp))
              .testTag("btn_paste_key")
              .clickable {
                val pasted = clipboard.getText()?.text.orEmpty()
                if (pasted.isNotBlank()) {
                  keyInput = pasted.trim()
                } else {
                  Toast.makeText(context, "Clipboard khali hai", Toast.LENGTH_SHORT).show()
                }
              },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Default.ContentPaste,
                contentDescription = "Paste activation key",
                tint = EmeraldAudio,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "Paste",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldAudio,
              )
            }
          }
        }

        OutlinedTextField(
          value = keyInput,
          onValueChange = { keyInput = it },
          placeholder = {
            Text("VA1.xxxxxxxx...", color = TextSecondary.copy(alpha = 0.6f), fontSize = 12.sp)
          },
          singleLine = false,
          maxLines = 4,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CyanElectric,
            unfocusedBorderColor = StudioBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = CyanElectric,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("activation_key_input"),
        )
      }

      Button(
        onClick = { onActivate(keyInput) },
        enabled = keyInput.isNotBlank(),
        colors = ButtonDefaults.buttonColors(
          containerColor = EmeraldAudio,
          contentColor = StudioVoid,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("btn_activate_app"),
      ) {
        Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Activate App", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
      }

      Text(
        text = "100% Offline • Anti-Date-Tamper Protection Active",
        fontSize = 10.sp,
        color = TextSecondary,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
fun LicenseInfoDialog(
  status: LicenseStatus.Activated,
  onRenewKey: (String) -> Pair<Boolean, String?>,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current
  var showRenewBox by remember { mutableStateOf(false) }
  var renewKey by remember { mutableStateOf("") }
  var renewError by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = StudioSurfaceElevated,
    icon = {
      Icon(
        imageVector = Icons.Default.VerifiedUser,
        contentDescription = null,
        tint = EmeraldAudio,
        modifier = Modifier.size(28.dp),
      )
    },
    title = {
      Text(
        text = "License Status",
        fontWeight = FontWeight.ExtraBold,
        color = TextPrimary,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = EmeraldAudio.copy(alpha = 0.14f),
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, EmeraldAudio.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = if (status.isLifetime) "Lifetime Pro (Active)" else "Active • ${status.planLabel}",
              color = EmeraldAudio,
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
            )
            Text(
              text = if (status.isLifetime) {
                "Expiry: Never"
              } else {
                "Expiry: ${OfflineLicenseEngine.formatDateReadable(status.expiresAtMs)}"
              },
              color = TextSecondary,
              fontSize = 11.sp,
            )
          }
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(StudioSurface)
            .border(0.8.dp, StudioBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("DEVICE ID", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
            Text(
              text = status.deviceId,
              fontFamily = FontFamily.Monospace,
              fontSize = 12.sp,
              color = CyanElectric,
              fontWeight = FontWeight.Bold,
            )
          }
          IconButton(
            onClick = {
              clipboard.setText(AnnotatedString(status.deviceId))
              Toast.makeText(context, "Device ID copied!", Toast.LENGTH_SHORT).show()
            },
          ) {
            Icon(Icons.Default.ContentCopy, contentDescription = "Copy Device ID", tint = CyanElectric, modifier = Modifier.size(18.dp))
          }
        }

        HorizontalDivider(color = StudioBorder)

        if (!showRenewBox) {
          TextButton(
            onClick = { showRenewBox = true },
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(Icons.Default.Key, contentDescription = null, tint = CyanElectric, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Enter New / Renewal Key", color = CyanElectric, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        } else {
          OutlinedTextField(
            value = renewKey,
            onValueChange = {
              renewKey = it
              renewError = null
            },
            placeholder = { Text("VA1.xxxxxxxx...", fontSize = 12.sp) },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth(),
          )
          renewError?.let { err ->
            Text(err, color = RoseAlert, fontSize = 11.sp)
          }
          Button(
            onClick = {
              val (ok, err) = onRenewKey(renewKey)
              if (ok) {
                Toast.makeText(context, "License updated!", Toast.LENGTH_SHORT).show()
                onDismiss()
              } else {
                renewError = err
              }
            },
            enabled = renewKey.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAudio, contentColor = StudioVoid),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp),
          ) {
            Text("Apply New Key", fontWeight = FontWeight.Bold)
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
