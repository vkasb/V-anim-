package com.example.studio.license

import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import java.io.File

/**
 * Dual-copy tamper-evident offline license & monotonic clock store.
 * Stores state in both private SharedPreferences and a no-backup internal guard file,
 * protected with a device-bound HMAC-SHA256 integrity tag.
 */
class OfflineLicenseStore(private val context: Context) {
  private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
  private val guardFile = File(context.noBackupFilesDir, GUARD_FILE_NAME)

  val deviceIdBytes: ByteArray by lazy {
    val androidId = runCatching {
      Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    }.getOrNull().orEmpty()
    val fallbackSeed = if (androidId.isNotBlank()) {
      androidId
    } else {
      "fb:${Build.BRAND}:${Build.MODEL}:${Build.HARDWARE}:${Build.BOARD}"
    }
    OfflineLicenseEngine.computeDeviceIdBytes(fallbackSeed)
  }

  val deviceId: String by lazy {
    OfflineLicenseEngine.formatDeviceId(deviceIdBytes)
  }

  fun checkStatus(): LicenseStatus {
    val currentWallMs = System.currentTimeMillis()
    val elapsedNowMs = SystemClock.elapsedRealtime()
    val bootCount = readBootCount()
    val state = loadMergedState()
    val result = OfflineLicenseEngine.evaluateState(
      state = state,
      expectedDeviceIdBytes = deviceIdBytes,
      currentWallMs = currentWallMs,
      elapsedNowMs = elapsedNowMs,
      bootCount = bootCount,
    )
    if (result.shouldPersist) {
      saveState(result.updatedState)
    }
    return result.status
  }

  fun activate(rawKey: String): Pair<LicenseStatus, String?> {
    val currentWallMs = System.currentTimeMillis()
    val elapsedNowMs = SystemClock.elapsedRealtime()
    val bootCount = readBootCount()
    val state = loadMergedState()
    return when (
      val res = OfflineLicenseEngine.attemptActivation(
        rawToken = rawKey,
        state = state,
        expectedDeviceIdBytes = deviceIdBytes,
        currentWallMs = currentWallMs,
        elapsedNowMs = elapsedNowMs,
        bootCount = bootCount,
      )
    ) {
      is ActivationAttemptResult.Success -> {
        saveState(res.updatedState)
        res.status to null
      }
      is ActivationAttemptResult.Rejected -> {
        if (res.updatedState != state) {
          saveState(res.updatedState)
        }
        val refreshed = OfflineLicenseEngine.evaluateState(
          state = res.updatedState,
          expectedDeviceIdBytes = deviceIdBytes,
          currentWallMs = currentWallMs,
          elapsedNowMs = elapsedNowMs,
          bootCount = bootCount,
        ).status
        refreshed to res.reason
      }
    }
  }

  private fun readBootCount(): Int {
    return runCatching {
      Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, -1)
    }.getOrDefault(-1)
  }

  private fun loadMergedState(): PersistedLicenseState {
    val rawPrefs = prefs.getString(KEY_RECORD, null)
    val rawFile = runCatching { if (guardFile.exists()) guardFile.readText(Charsets.UTF_8) else null }.getOrNull()

    val sPrefs = decodeRecord(rawPrefs)
    val sFile = decodeRecord(rawFile)

    if (sPrefs == null && sFile == null) {
      val tampered = (rawPrefs != null || rawFile != null)
      return PersistedLicenseState(hasIntegrityFailure = tampered)
    }

    val p = sPrefs ?: sFile!!
    val f = sFile ?: sPrefs!!

    // Prefer the record with the highest water-mark while keeping union of expired hashes.
    val pick = when {
      p.token.isNotBlank() && f.token.isBlank() -> p
      f.token.isNotBlank() && p.token.isBlank() -> f
      p.highWaterMs >= f.highWaterMs -> p
      else -> f
    }

    val maxHigh = maxOf(p.highWaterMs, f.highWaterMs)
    val sameBootMax = if (p.lastBootCount == f.lastBootCount && p.lastBootCount >= 0) {
      if (p.lastElapsedMs >= f.lastElapsedMs) p else f
    } else {
      pick
    }

    val intactMismatch = (rawPrefs != null && sPrefs == null) || (rawFile != null && sFile == null)

    return PersistedLicenseState(
      token = pick.token,
      highWaterMs = maxHigh,
      lastWallMs = sameBootMax.lastWallMs,
      lastElapsedMs = sameBootMax.lastElapsedMs,
      lastBootCount = sameBootMax.lastBootCount,
      expiredTokenHashes = p.expiredTokenHashes + f.expiredTokenHashes,
      hasIntegrityFailure = intactMismatch && pick.token.isBlank(),
    )
  }

  private fun saveState(state: PersistedLicenseState) {
    val serialized = encodeRecord(state)
    prefs.edit().putString(KEY_RECORD, serialized).apply()
    runCatching {
      guardFile.parentFile?.mkdirs()
      guardFile.writeText(serialized, Charsets.UTF_8)
    }
  }

  private fun encodeRecord(state: PersistedLicenseState): String {
    val hashesCsv = state.expiredTokenHashes.take(MAX_EXPIRED_HASHES).joinToString(",")
    val payload = listOf(
      RECORD_VERSION,
      state.token,
      state.highWaterMs.toString(),
      state.lastWallMs.toString(),
      state.lastElapsedMs.toString(),
      state.lastBootCount.toString(),
      hashesCsv,
    ).joinToString("|")
    val mac = OfflineLicenseEngine.computeStateMac(deviceIdBytes, payload)
    return "$payload|$mac"
  }

  private fun decodeRecord(raw: String?): PersistedLicenseState? {
    if (raw.isNullOrBlank()) return null
    val parts = raw.split("|")
    if (parts.size != 8) return null
    if (parts[0] != RECORD_VERSION) return null
    val payload = parts.subList(0, 7).joinToString("|")
    val storedMac = parts[7]
    val expectedMac = OfflineLicenseEngine.computeStateMac(deviceIdBytes, payload)
    if (!constantTimeEquals(storedMac, expectedMac)) return null

    val highWaterMs = parts[2].toLongOrNull() ?: return null
    val lastWallMs = parts[3].toLongOrNull() ?: return null
    val lastElapsedMs = parts[4].toLongOrNull() ?: return null
    val lastBootCount = parts[5].toIntOrNull() ?: -1
    val hashes = parts[6]
      .split(",")
      .map { it.trim() }
      .filter { it.isNotEmpty() }
      .toSet()

    return PersistedLicenseState(
      token = parts[1],
      highWaterMs = highWaterMs,
      lastWallMs = lastWallMs,
      lastElapsedMs = lastElapsedMs,
      lastBootCount = lastBootCount,
      expiredTokenHashes = hashes,
      hasIntegrityFailure = false,
    )
  }

  private fun constantTimeEquals(a: String, b: String): Boolean {
    if (a.length != b.length) return false
    var diff = 0
    for (i in a.indices) {
      diff = diff or (a[i].code xor b[i].code)
    }
    return diff == 0
  }

  companion object {
    private const val PREFS_NAME = "vas_license_store"
    private const val GUARD_FILE_NAME = ".vas_clock_guard"
    private const val KEY_RECORD = "lic_record_v1"
    private const val RECORD_VERSION = "L1"
    private const val MAX_EXPIRED_HASHES = 32
  }
}
