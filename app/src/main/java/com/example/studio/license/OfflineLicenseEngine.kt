package com.example.studio.license

import java.io.ByteArrayOutputStream
import java.security.KeyFactory
import java.security.MessageDigest
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.math.ceil

data class VerifiedLicensePayload(
  val version: Int,
  val deviceIdBytes: ByteArray,
  val issuedAtSec: Long,
  val expiresAtSec: Long,
  val flags: Int,
  val tokenHashHex: String,
  val normalizedToken: String,
) {
  val issuedAtMs: Long get() = issuedAtSec * 1000L
  val expiresAtMs: Long get() = if (expiresAtSec == 0L) 0L else expiresAtSec * 1000L
  val isLifetime: Boolean get() = expiresAtSec == 0L
}

data class PersistedLicenseState(
  val token: String = "",
  val highWaterMs: Long = 0L,
  val lastWallMs: Long = 0L,
  val lastElapsedMs: Long = 0L,
  val lastBootCount: Int = -1,
  val expiredTokenHashes: Set<String> = emptySet(),
  val hasIntegrityFailure: Boolean = false,
)

sealed class LicenseStatus {
  abstract val deviceId: String

  data class Activated(
    override val deviceId: String,
    val issuedAtMs: Long,
    val expiresAtMs: Long,
    val remainingDays: Int?,
    val isLifetime: Boolean,
    val planLabel: String,
  ) : LicenseStatus()

  data class NotActivated(
    override val deviceId: String,
    val message: String? = null,
  ) : LicenseStatus()

  data class Expired(
    override val deviceId: String,
    val expiredAtMs: Long,
    val message: String,
  ) : LicenseStatus()

  data class ClockTampered(
    override val deviceId: String,
    val highWaterMs: Long,
    val currentWallMs: Long,
    val message: String,
  ) : LicenseStatus()
}

data class LicenseEvaluationResult(
  val status: LicenseStatus,
  val updatedState: PersistedLicenseState,
  val shouldPersist: Boolean,
)

sealed class ActivationAttemptResult {
  data class Success(
    val status: LicenseStatus.Activated,
    val updatedState: PersistedLicenseState,
  ) : ActivationAttemptResult()

  data class Rejected(
    val reason: String,
    val updatedState: PersistedLicenseState,
  ) : ActivationAttemptResult()
}

object OfflineLicenseEngine {
  // Public ECDSA P-256 key (SPKI DER, Base64). Cannot be used to forge activation keys.
  const val PUBLIC_KEY_SPKI_B64: String =
    "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAEv98axpFLP+HFo+lFjY+1XmwHwLzJNvzgCljWlavnAH9ok4ohVJGGYK6SzGwHZsoGX3caLe53RmxyfcmpFLDJqw=="

  const val TOKEN_PREFIX = "VA1."
  const val LICENSE_VERSION = 1
  const val DEVICE_ID_BYTES = 6
  const val PAYLOAD_SIZE = 16
  const val RAW_SIG_SIZE = 64
  const val FULL_TOKEN_BYTES = PAYLOAD_SIZE + RAW_SIG_SIZE

  const val ROLLBACK_TOLERANCE_MS = 120_000L // 2 min tolerance for minor NTP drift
  const val SAME_BOOT_TOLERANCE_MS = 60_000L // 1 min tolerance for runtime clock jumps
  const val ACTIVATE_ISSUED_TOLERANCE_MS = 300_000L // 5 min tolerance when pasting a fresh key

  private const val DEVICE_SEED_TAG = "VAS_DEV_V1:"
  private const val INTEGRITY_TAG = "VAS_INT_V1:"
  private const val MS_PER_DAY = 86_400_000L

  fun computeDeviceIdBytes(rawSeed: String): ByteArray {
    val safeSeed = rawSeed.trim().ifEmpty { "unknown-device" }
    val digest = sha256((DEVICE_SEED_TAG + safeSeed).toByteArray(Charsets.UTF_8))
    return digest.copyOfRange(0, DEVICE_ID_BYTES)
  }

  fun formatDeviceId(deviceIdBytes: ByteArray): String {
    val hex = bytesToHexUpper(deviceIdBytes)
    val g1 = hex.substring(0, 4)
    val g2 = hex.substring(4, 8)
    val g3 = hex.substring(8, 12)
    return "VAS-$g1-$g2-$g3"
  }

  fun parseDeviceIdHex(input: String): ByteArray? {
    val clean = input.uppercase(Locale.US)
      .replace("VAS", "")
      .replace("-", "")
      .replace(" ", "")
      .trim()
    if (clean.length != DEVICE_ID_BYTES * 2) return null
    val out = ByteArray(DEVICE_ID_BYTES)
    for (i in 0 until DEVICE_ID_BYTES) {
      val hi = hexVal(clean[i * 2])
      val lo = hexVal(clean[i * 2 + 1])
      if (hi < 0 || lo < 0) return null
      out[i] = ((hi shl 4) or lo).toByte()
    }
    return out
  }

  fun normalizeToken(rawInput: String): String {
    return rawInput
      .replace("\n", "")
      .replace("\r", "")
      .replace("\t", "")
      .replace(" ", "")
      .trim()
  }

  fun verifyToken(
    rawToken: String,
    expectedDeviceIdBytes: ByteArray,
    publicKeySpkiB64: String = PUBLIC_KEY_SPKI_B64,
  ): VerifiedLicensePayload? {
    val clean = normalizeToken(rawToken)
    if (!clean.startsWith(TOKEN_PREFIX)) return null
    val b64Part = clean.substring(TOKEN_PREFIX.length)
    val decoded = decodeBase64UrlNoPad(b64Part) ?: return null
    if (decoded.size != FULL_TOKEN_BYTES) return null

    val payload = decoded.copyOfRange(0, PAYLOAD_SIZE)
    val rawSig = decoded.copyOfRange(PAYLOAD_SIZE, FULL_TOKEN_BYTES)

    if (payload[0].toInt() and 0xFF != LICENSE_VERSION) return null
    val tokenDev = payload.copyOfRange(1, 1 + DEVICE_ID_BYTES)
    if (!tokenDev.contentEquals(expectedDeviceIdBytes)) return null

    val derSig = rawEcdsaToDer(rawSig) ?: return null
    val verified = verifyEcdsaSha256(payload, derSig, publicKeySpkiB64)
    if (!verified) return null

    val issuedAtSec = readUint32BE(payload, 7)
    val expiresAtSec = readUint32BE(payload, 11)
    val flags = payload[15].toInt() and 0xFF
    val tokenHash = bytesToHexLower(sha256(clean.toByteArray(Charsets.UTF_8)))

    return VerifiedLicensePayload(
      version = LICENSE_VERSION,
      deviceIdBytes = tokenDev,
      issuedAtSec = issuedAtSec,
      expiresAtSec = expiresAtSec,
      flags = flags,
      tokenHashHex = tokenHash,
      normalizedToken = clean,
    )
  }

  fun evaluateState(
    state: PersistedLicenseState,
    expectedDeviceIdBytes: ByteArray,
    currentWallMs: Long,
    elapsedNowMs: Long,
    bootCount: Int,
    publicKeySpkiB64: String = PUBLIC_KEY_SPKI_B64,
  ): LicenseEvaluationResult {
    val deviceId = formatDeviceId(expectedDeviceIdBytes)

    // Integrity check: if someone edited stored preferences manually, wipe token while keeping highWaterMs.
    val workingState = if (state.hasIntegrityFailure) {
      state.copy(token = "", hasIntegrityFailure = false)
    } else {
      state
    }

    // Monotonic elapsed-time projection inside the same boot session catches mid-session date rollbacks.
    val sameBoot = bootCount >= 0 && workingState.lastBootCount == bootCount &&
      workingState.lastWallMs > 0L && elapsedNowMs >= workingState.lastElapsedMs
    val expectedNowMs = if (sameBoot) {
      workingState.lastWallMs + (elapsedNowMs - workingState.lastElapsedMs)
    } else {
      0L
    }

    val rolledBackSameBoot = sameBoot && (currentWallMs + SAME_BOOT_TOLERANCE_MS < expectedNowMs)
    val rolledBackGlobal = workingState.highWaterMs > 0L &&
      (currentWallMs + ROLLBACK_TOLERANCE_MS < workingState.highWaterMs)

    val effectiveNowMs = maxOf(currentWallMs, workingState.highWaterMs, expectedNowMs)

    if (workingState.token.isBlank()) {
      val nextHigh = maxOf(workingState.highWaterMs, effectiveNowMs)
      val updated = if (rolledBackSameBoot || rolledBackGlobal) {
        workingState.copy(highWaterMs = nextHigh)
      } else {
        workingState.copy(
          highWaterMs = nextHigh,
          lastWallMs = currentWallMs,
          lastElapsedMs = elapsedNowMs,
          lastBootCount = bootCount,
        )
      }
      val shouldSave = updated != state
      val msg = if (state.hasIntegrityFailure) {
        "License data tamper hua tha. Kripya apni Activation Key dubara daalein."
      } else {
        null
      }
      return LicenseEvaluationResult(
        status = LicenseStatus.NotActivated(deviceId, msg),
        updatedState = updated,
        shouldPersist = shouldSave,
      )
    }

    val payload = verifyToken(workingState.token, expectedDeviceIdBytes, publicKeySpkiB64)
    if (payload == null) {
      val updated = workingState.copy(
        token = "",
        highWaterMs = maxOf(workingState.highWaterMs, effectiveNowMs),
      )
      return LicenseEvaluationResult(
        status = LicenseStatus.NotActivated(
          deviceId = deviceId,
          message = "Activation key invalid hai. Kripya sahi key daalein.",
        ),
        updatedState = updated,
        shouldPersist = true,
      )
    }

    val effectiveWithIssuedMs = maxOf(effectiveNowMs, payload.issuedAtMs)
    val rolledBackBeforeIssued = currentWallMs + ACTIVATE_ISSUED_TOLERANCE_MS < payload.issuedAtMs

    // Once a key is marked expired or reached expiry under effectiveNowMs, lock it permanently even if date is reversed.
    val alreadyRecordedExpired = workingState.expiredTokenHashes.contains(payload.tokenHashHex)
    val expiredNow = !payload.isLifetime && effectiveWithIssuedMs >= payload.expiresAtMs
    if (alreadyRecordedExpired || expiredNow) {
      val updatedHashes = workingState.expiredTokenHashes + payload.tokenHashHex
      val updated = workingState.copy(
        highWaterMs = maxOf(workingState.highWaterMs, effectiveWithIssuedMs),
        lastWallMs = if (rolledBackSameBoot || rolledBackGlobal || rolledBackBeforeIssued) workingState.lastWallMs else currentWallMs,
        lastElapsedMs = if (rolledBackSameBoot || rolledBackGlobal || rolledBackBeforeIssued) workingState.lastElapsedMs else elapsedNowMs,
        lastBootCount = if (rolledBackSameBoot || rolledBackGlobal || rolledBackBeforeIssued) workingState.lastBootCount else bootCount,
        expiredTokenHashes = updatedHashes,
      )
      val expText = formatDateReadable(payload.expiresAtMs)
      return LicenseEvaluationResult(
        status = LicenseStatus.Expired(
          deviceId = deviceId,
          expiredAtMs = payload.expiresAtMs,
          message = "Aapki activation key $expText ko expire ho chuki hai. Kripya nayi key daalein.",
        ),
        updatedState = updated,
        shouldPersist = updated != state,
      )
    }

    // Active license — now block any clock rollback!
    if (rolledBackSameBoot || rolledBackGlobal || rolledBackBeforeIssued) {
      val guardFloor = maxOf(workingState.highWaterMs, expectedNowMs, payload.issuedAtMs)
      val updated = workingState.copy(highWaterMs = guardFloor)
      return LicenseEvaluationResult(
        status = LicenseStatus.ClockTampered(
          deviceId = deviceId,
          highWaterMs = guardFloor,
          currentWallMs = currentWallMs,
          message = "Phone ki date/time piche ki gayi hai! Settings mein 'Automatic Date & Time' ON karke ${formatDateReadable(guardFloor)} ya sahi samay set karein.",
        ),
        updatedState = updated,
        shouldPersist = updated != state,
      )
    }

    // Clock is valid and license is active — advance high-water mark cleanly.
    val nextHigh = maxOf(workingState.highWaterMs, effectiveWithIssuedMs)
    val updated = workingState.copy(
      highWaterMs = nextHigh,
      lastWallMs = currentWallMs,
      lastElapsedMs = elapsedNowMs,
      lastBootCount = bootCount,
    )
    val activated = buildActivatedStatus(deviceId, payload, nextHigh)
    return LicenseEvaluationResult(
      status = activated,
      updatedState = updated,
      shouldPersist = updated != state,
    )
  }

  fun attemptActivation(
    rawToken: String,
    state: PersistedLicenseState,
    expectedDeviceIdBytes: ByteArray,
    currentWallMs: Long,
    elapsedNowMs: Long,
    bootCount: Int,
    publicKeySpkiB64: String = PUBLIC_KEY_SPKI_B64,
  ): ActivationAttemptResult {
    val deviceId = formatDeviceId(expectedDeviceIdBytes)
    val payload = verifyToken(rawToken, expectedDeviceIdBytes, publicKeySpkiB64)
      ?: return ActivationAttemptResult.Rejected(
        reason = "Activation key galat hai ya is Device ID ($deviceId) ke liye nahi bani hai.",
        updatedState = state,
      )

    if (state.expiredTokenHashes.contains(payload.tokenHashHex)) {
      return ActivationAttemptResult.Rejected(
        reason = "Yeh key pehle hi expire ho chuki hai. Kripya nayi activation key lein.",
        updatedState = state,
      )
    }

    if (currentWallMs + ACTIVATE_ISSUED_TOLERANCE_MS < payload.issuedAtMs) {
      val raisedHigh = maxOf(state.highWaterMs, payload.issuedAtMs)
      return ActivationAttemptResult.Rejected(
        reason = "Phone ki date galat hai! Key ${formatDateReadable(payload.issuedAtMs)} ko bani hai. Sahi date/time set karke dubara try karein.",
        updatedState = state.copy(highWaterMs = raisedHigh),
      )
    }

    if (state.highWaterMs > 0L && currentWallMs + ROLLBACK_TOLERANCE_MS < state.highWaterMs) {
      return ActivationAttemptResult.Rejected(
        reason = "Phone ki date piche ki gayi hai! Kripya Automatic Date & Time ON karein (kam se kam ${formatDateReadable(state.highWaterMs)}).",
        updatedState = state,
      )
    }

    val effectiveNowMs = maxOf(currentWallMs, state.highWaterMs, payload.issuedAtMs)
    if (!payload.isLifetime && effectiveNowMs >= payload.expiresAtMs) {
      val updated = state.copy(
        highWaterMs = effectiveNowMs,
        expiredTokenHashes = state.expiredTokenHashes + payload.tokenHashHex,
      )
      return ActivationAttemptResult.Rejected(
        reason = "Yeh activation key ${formatDateReadable(payload.expiresAtMs)} ko expire ho chuki hai.",
        updatedState = updated,
      )
    }

    val updated = state.copy(
      token = payload.normalizedToken,
      highWaterMs = effectiveNowMs,
      lastWallMs = currentWallMs,
      lastElapsedMs = elapsedNowMs,
      lastBootCount = bootCount,
      hasIntegrityFailure = false,
    )
    return ActivationAttemptResult.Success(
      status = buildActivatedStatus(deviceId, payload, effectiveNowMs),
      updatedState = updated,
    )
  }

  fun computeStateMac(deviceIdBytes: ByteArray, serializedPayload: String): String {
    val keyBytes = sha256(deviceIdBytes + INTEGRITY_TAG.toByteArray(Charsets.UTF_8))
    val mac = Mac.getInstance("HmacSHA256")
    mac.init(SecretKeySpec(keyBytes, "HmacSHA256"))
    val digest = mac.doFinal(serializedPayload.toByteArray(Charsets.UTF_8))
    return bytesToHexLower(digest)
  }

  fun formatDateReadable(epochMs: Long): String {
    if (epochMs <= 0L) return "Lifetime"
    val fmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
    return fmt.format(Date(epochMs))
  }

  private fun buildActivatedStatus(
    deviceId: String,
    payload: VerifiedLicensePayload,
    nowMs: Long,
  ): LicenseStatus.Activated {
    if (payload.isLifetime) {
      return LicenseStatus.Activated(
        deviceId = deviceId,
        issuedAtMs = payload.issuedAtMs,
        expiresAtMs = 0L,
        remainingDays = null,
        isLifetime = true,
        planLabel = "Lifetime Pro",
      )
    }
    val remainingMs = (payload.expiresAtMs - nowMs).coerceAtLeast(0L)
    val days = ceil(remainingMs.toDouble() / MS_PER_DAY.toDouble()).toInt().coerceAtLeast(0)
    return LicenseStatus.Activated(
      deviceId = deviceId,
      issuedAtMs = payload.issuedAtMs,
      expiresAtMs = payload.expiresAtMs,
      remainingDays = days,
      isLifetime = false,
      planLabel = if (days == 1) "1 day left" else "$days days left",
    )
  }

  private fun verifyEcdsaSha256(
    message: ByteArray,
    derSignature: ByteArray,
    publicKeySpkiB64: String,
  ): Boolean {
    return try {
      val spkiBytes = decodeBase64Std(publicKeySpkiB64) ?: return false
      val pubKey = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(spkiBytes))
      val verifier = Signature.getInstance("SHA256withECDSA")
      verifier.initVerify(pubKey)
      verifier.update(message)
      verifier.verify(derSignature)
    } catch (_: Exception) {
      false
    }
  }

  private fun rawEcdsaToDer(raw64: ByteArray): ByteArray? {
    if (raw64.size != RAW_SIG_SIZE) return null
    val rDer = unsignedIntToDer(raw64.copyOfRange(0, 32))
    val sDer = unsignedIntToDer(raw64.copyOfRange(32, 64))
    val bodyLen = 2 + rDer.size + 2 + sDer.size
    if (bodyLen > 127) return null
    val out = ByteArrayOutputStream(bodyLen + 2)
    out.write(0x30)
    out.write(bodyLen)
    out.write(0x02)
    out.write(rDer.size)
    out.write(rDer)
    out.write(0x02)
    out.write(sDer.size)
    out.write(sDer)
    return out.toByteArray()
  }

  private fun unsignedIntToDer(bytes: ByteArray): ByteArray {
    var start = 0
    while (start < bytes.size - 1 && bytes[start].toInt() == 0) start++
    val trimmed = bytes.copyOfRange(start, bytes.size)
    return if ((trimmed[0].toInt() and 0x80) != 0) {
      byteArrayOf(0x00) + trimmed
    } else {
      trimmed
    }
  }

  private fun readUint32BE(buf: ByteArray, offset: Int): Long {
    val b0 = (buf[offset].toLong() and 0xFFL) shl 24
    val b1 = (buf[offset + 1].toLong() and 0xFFL) shl 16
    val b2 = (buf[offset + 2].toLong() and 0xFFL) shl 8
    val b3 = buf[offset + 3].toLong() and 0xFFL
    return b0 or b1 or b2 or b3
  }

  fun sha256(bytes: ByteArray): ByteArray {
    return MessageDigest.getInstance("SHA-256").digest(bytes)
  }

  private fun bytesToHexUpper(bytes: ByteArray): String {
    val chars = "0123456789ABCDEF"
    val sb = StringBuilder(bytes.size * 2)
    for (b in bytes) {
      val v = b.toInt() and 0xFF
      sb.append(chars[v ushr 4])
      sb.append(chars[v and 0x0F])
    }
    return sb.toString()
  }

  private fun bytesToHexLower(bytes: ByteArray): String {
    val chars = "0123456789abcdef"
    val sb = StringBuilder(bytes.size * 2)
    for (b in bytes) {
      val v = b.toInt() and 0xFF
      sb.append(chars[v ushr 4])
      sb.append(chars[v and 0x0F])
    }
    return sb.toString()
  }

  private fun hexVal(ch: Char): Int = when (ch) {
    in '0'..'9' -> ch - '0'
    in 'A'..'F' -> ch - 'A' + 10
    in 'a'..'f' -> ch - 'a' + 10
    else -> -1
  }

  fun decodeBase64UrlNoPad(input: String): ByteArray? {
    if (input.isEmpty()) return null
    val out = ByteArrayOutputStream((input.length * 3) / 4)
    var buffer = 0
    var bits = 0
    for (ch in input) {
      if (ch == '=') continue
      val v = when (ch) {
        in 'A'..'Z' -> ch - 'A'
        in 'a'..'z' -> ch - 'a' + 26
        in '0'..'9' -> ch - '0' + 52
        '-' -> 62
        '_' -> 63
        else -> return null
      }
      buffer = (buffer shl 6) or v
      bits += 6
      if (bits >= 8) {
        bits -= 8
        out.write((buffer shr bits) and 0xFF)
      }
    }
    return out.toByteArray()
  }

  private fun decodeBase64Std(input: String): ByteArray? {
    val clean = input.replace("\n", "").replace("\r", "").replace(" ", "")
    val urlStyle = clean.replace('+', '-').replace('/', '_').trimEnd('=')
    return decodeBase64UrlNoPad(urlStyle)
  }
}
