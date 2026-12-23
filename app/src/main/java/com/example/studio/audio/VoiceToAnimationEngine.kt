package com.example.studio.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaRecorder
import android.media.audiofx.NoiseSuppressor
import com.example.studio.model.AudioClipTrack
import com.example.studio.model.MouthShape
import com.example.studio.model.VoiceEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

data class DecodedPcm(
  val samples: ShortArray,
  val sampleRate: Int,
  val channels: Int,
)

object VoiceToAnimationEngine {

  const val DEFAULT_SAMPLE_RATE = 44100
  private const val ENVELOPE_BUCKET_MS = 16L

  /**
   * Samples the active AudioClipTrack bound to [characterId] at [timeMs]
   * and returns the current MouthShape + normalized speaking energy (0f..1f)
   * using interpolated 60Hz RMS energy and syllable onset flux with zero lag.
   */
  fun sampleLipSync(
    audioTracks: List<AudioClipTrack>,
    characterId: String,
    timeMs: Long,
  ): Pair<MouthShape, Float> {
    val active = audioTracks.firstOrNull {
      !it.muted && it.boundCharacterId == characterId && timeMs in it.startMs..it.endMs
    } ?: return MouthShape.CLOSED to 0f

    val env = active.amplitudeEnvelope
    if (env.isEmpty()) return MouthShape.CLOSED to 0f

    val relTimelineMs = (timeMs - active.startMs).coerceAtLeast(0L)
    val playbackSpeed = (active.speed / active.dspSpeedApplied.coerceIn(0.25f, 4f)).coerceIn(0.25f, 4f)
    val sourceMs = active.trimStartMs + (relTimelineMs * playbackSpeed).toLong()
    val estimatedDur = active.durationMs.coerceAtLeast(100L).toFloat()
    val bucketMs = if (env.size > 1 && (estimatedDur / env.size) > 24f) 33f else ENVELOPE_BUCKET_MS.toFloat()
    val exactIdx = (sourceMs.toFloat() / bucketMs).coerceIn(0f, env.lastIndex.toFloat())
    val idx0 = exactIdx.toInt().coerceIn(0, env.lastIndex)
    val idx1 = (idx0 + 1).coerceIn(0, env.lastIndex)
    val frac = exactIdx - idx0
    val rawAmp = env[idx0] * (1f - frac) + env[idx1] * frac
    val amp = (rawAmp * active.volume).coerceIn(0f, 1.5f)
    val prevAmp = if (idx0 > 0) (env[idx0 - 1] * active.volume) else amp
    val nextAmp = if (idx0 < env.lastIndex) (env[idx0 + 1] * active.volume) else amp
    val flux = amp - prevAmp
    val isSyllablePeak = amp >= prevAmp && amp >= nextAmp && amp > 0.28f

    val shape = when {
      amp < 0.045f -> MouthShape.CLOSED
      isSyllablePeak && amp > 0.50f -> MouthShape.WIDE_OPEN
      amp > 0.58f -> MouthShape.WIDE_OPEN
      flux > 0.09f -> MouthShape.ROUND_O
      amp > 0.22f && idx0 % 3 == 0 -> MouthShape.SMILE_E
      else -> MouthShape.SMALL_OPEN
    }
    return shape to amp.coerceIn(0f, 1f)
  }

  /**
   * Computes ~30Hz amplitude envelope (0f..1f) from mono/stereo 16-bit PCM samples.
   */
  fun computeAmplitudeEnvelope(samples: ShortArray, sampleRate: Int, channels: Int = 1): List<Float> {
    if (samples.isEmpty() || sampleRate <= 0) return emptyList()
    val stepSamples = ((sampleRate * ENVELOPE_BUCKET_MS) / 1000L).toInt().coerceAtLeast(1) * channels
    val out = ArrayList<Float>(samples.size / stepSamples + 1)
    var peakMax = 0.05f
    val raw = ArrayList<Float>()
    var i = 0
    while (i < samples.size) {
      val end = (i + stepSamples).coerceAtMost(samples.size)
      var sumSq = 0.0
      var count = 0
      for (j in i until end step channels) {
        val v = samples[j] / 32768.0
        sumSq += v * v
        count++
      }
      val rms = if (count > 0) sqrt(sumSq / count).toFloat() else 0f
      if (rms > peakMax) peakMax = rms
      raw.add(rms)
      i = end
    }
    val norm = peakMax.coerceAtLeast(0.08f)
    for (v in raw) {
      out.add((v / norm).coerceIn(0f, 1f))
    }
    return out
  }

  /**
   * Soft-knee limiter that prevents harsh digital clipping/crackling above 85% full scale.
   */
  fun softLimitSample(v: Float): Short {
    val norm = v / 32767f
    val limited = if (abs(norm) <= 0.85f) {
      norm
    } else {
      val excess = (abs(norm) - 0.85f) / 0.15f
      val sign = if (norm >= 0f) 1f else -1f
      sign * (0.85f + 0.145f * tanh(excess.toDouble()).toFloat())
    }
    return (limited * 32767f).roundToInt().coerceIn(-32767, 32767).toShort()
  }

  /**
   * Conditions raw microphone PCM for crystal-clear dialogue:
   * 1) 85 Hz 1st-order high-pass filter (removes DC offset & mic thumps)
   * 2) Subtle ~10 kHz de-hiss smoothing
   * 3) Adaptive smooth noise gate (suppresses room hum without choppy cuts)
   * 4) Safe normalization + soft limiting + 12ms boundary fades
   */
  fun cleanVoicePcm(samples: ShortArray, sampleRate: Int = DEFAULT_SAMPLE_RATE): ShortArray {
    if (samples.size < 32 || sampleRate <= 0) return samples

    // 1. High-pass filter (~100 Hz) + mild de-hiss LPF (~9.5 kHz)
    val dt = 1.0 / sampleRate.toDouble()
    val rcHp = 1.0 / (2.0 * PI * 100.0)
    val alphaHp = (rcHp / (rcHp + dt)).toFloat()
    val rcLp = 1.0 / (2.0 * PI * 9_500.0)
    val alphaLp = (dt / (rcLp + dt)).toFloat()

    val filtered = FloatArray(samples.size)
    var prevX = samples[0].toFloat()
    var prevHp = 0f
    var prevLp = 0f
    var peakAbs = 0f
    for (i in samples.indices) {
      val x = samples[i].toFloat()
      val hp = alphaHp * (prevHp + x - prevX)
      prevX = x
      prevHp = hp
      val lp = prevLp + alphaLp * (hp - prevLp)
      prevLp = lp
      filtered[i] = lp
      val a = abs(lp)
      if (a > peakAbs) peakAbs = a
    }

    // 2. Estimate noise floor across 20ms blocks
    val blockLen = (sampleRate / 50).coerceAtLeast(16)
    val blockRms = ArrayList<Float>(filtered.size / blockLen + 1)
    var idx = 0
    while (idx < filtered.size) {
      val end = (idx + blockLen).coerceAtMost(filtered.size)
      var sumSq = 0.0
      for (j in idx until end) {
        val v = filtered[j].toDouble()
        sumSq += v * v
      }
      blockRms.add(sqrt(sumSq / (end - idx).coerceAtLeast(1)).toFloat())
      idx = end
    }
    val sortedRms = blockRms.sorted()
    val lowP = sortedRms[(sortedRms.size * 0.12f).toInt().coerceIn(0, sortedRms.lastIndex)]
    val highP = sortedRms[(sortedRms.size * 0.92f).toInt().coerceIn(0, sortedRms.lastIndex)]
    val applyGate = highP > lowP * 2.2f && lowP < 1200f
    val gateThreshold = (lowP * 1.45f).coerceIn(70f, 820f)

    // 3. Smooth envelope-following soft gate
    val attack = (1.0 - kotlin.math.exp(-1.0 / (sampleRate * 0.004))).toFloat()
    val release = (1.0 - kotlin.math.exp(-1.0 / (sampleRate * 0.095))).toFloat()
    var env = 0f
    var gateGain = if (applyGate) 0.10f else 1.0f
    var postPeak = 1f

    if (applyGate) {
      for (i in filtered.indices) {
        val a = abs(filtered[i])
        env += if (a > env) attack * (a - env) else release * (a - env)
        val targetGain = when {
          env >= gateThreshold * 1.35f -> 1.0f
          env <= gateThreshold * 0.55f -> 0.08f
          else -> {
            val t = (env - gateThreshold * 0.55f) / (gateThreshold * 0.80f)
            0.08f + 0.92f * t * t * (3f - 2f * t)
          }
        }
        gateGain += if (targetGain > gateGain) 0.015f * (targetGain - gateGain) else 0.004f * (targetGain - gateGain)
        filtered[i] *= gateGain
        val pa = abs(filtered[i])
        if (pa > postPeak) postPeak = pa
      }
    } else {
      postPeak = peakAbs.coerceAtLeast(1f)
    }

    // 4. Safe level normalization + 12ms boundary fades + soft limiter (gentle gain cap to keep noise floor quiet)
    val targetPeak = 32767f * 0.80f
    val normGain = if (postPeak > 1100f) (targetPeak / postPeak).coerceIn(0.6f, 2.2f) else 1.0f
    val fadeLen = ((sampleRate * 12) / 1000).coerceAtMost(filtered.size / 4).coerceAtLeast(1)

    return ShortArray(filtered.size) { i ->
      val fadeIn = if (i < fadeLen) i.toFloat() / fadeLen else 1f
      val fadeOut = if (i >= filtered.size - fadeLen) (filtered.size - 1 - i).toFloat() / fadeLen else 1f
      softLimitSample(filtered[i] * normGain * minOf(fadeIn, fadeOut))
    }
  }

  /**
   * Applies crisp offline DSP Voice Changer effects (75%-overlap WSOLA pitch shift,
   * clean vocoder for Robot, and smooth reverb/tremolo) to mono 16-bit PCM.
   */
  fun applyVoiceEffect(
    input: ShortArray,
    sampleRate: Int,
    effect: VoiceEffect,
  ): ShortArray = processVoiceAudio(input, sampleRate, effect, pitchSemitones = 0f, speed = 1f)

  /**
   * Independent Pitch (semitones: -12f..+12f) + WSOLA Speed (0.25f..4.0f) + VoiceEffect DSP.
   * Pitch changes do not alter clip duration, and speed changes preserve vocal pitch.
   */
  fun processVoiceAudio(
    input: ShortArray,
    sampleRate: Int,
    effect: VoiceEffect,
    pitchSemitones: Float = 0f,
    speed: Float = 1f,
  ): ShortArray {
    if (input.isEmpty()) return input
    val clampedSemi = pitchSemitones.coerceIn(-12f, 12f)
    val clampedSpeed = speed.coerceIn(0.25f, 4.0f)
    if (effect == VoiceEffect.NORMAL && abs(clampedSemi) < 0.05f && abs(clampedSpeed - 1f) < 0.02f) {
      return input
    }

    val workingInput: ShortArray = if (effect == VoiceEffect.ROBOT) {
      val out = ShortArray(input.size)
      val modFreq = 72.0
      val combDelay = (sampleRate / 380).coerceIn(40, 240)
      var prevLp = 0f
      val fadeLen = ((sampleRate * 8) / 1000).coerceAtMost(input.size / 6).coerceAtLeast(1)
      for (i in input.indices) {
        val t = i.toDouble() / sampleRate
        val carrier = (0.68 + 0.32 * sin(2.0 * PI * modFreq * t)).toFloat()
        val comb = if (i >= combDelay) input[i - combDelay] * 0.24f else 0f
        val raw = input[i] * carrier + comb
        prevLp = prevLp * 0.18f + raw * 0.82f
        val fadeIn = if (i < fadeLen) i.toFloat() / fadeLen else 1f
        val fadeOut = if (i >= input.size - fadeLen) (input.size - 1 - i).toFloat() / fadeLen else 1f
        out[i] = softLimitSample(prevLp * minOf(fadeIn, fadeOut))
      }
      if (abs(clampedSemi) < 0.05f && abs(clampedSpeed - 1f) < 0.02f) return out
      out
    } else input

    val semiFactor = 2.0.pow((clampedSemi / 12.0)).toFloat()
    val pitch = ((if (effect == VoiceEffect.ROBOT) 1f else effect.pitchMultiplier) * semiFactor).coerceIn(0.35f, 3.0f)
    val totalSpeed = ((if (effect == VoiceEffect.ROBOT) 1f else effect.speedMultiplier) * clampedSpeed).coerceIn(0.25f, 4.0f)

    // Step 1: High-precision 4-point cubic Hermite resampling by pitch factor
    val resampledLen = (workingInput.size / pitch).toInt().coerceAtLeast(1)
    val resampled = FloatArray(resampledLen)
    for (i in 0 until resampledLen) {
      val srcPos = i * pitch
      val idx1 = srcPos.toInt().coerceIn(0, workingInput.lastIndex)
      val idx0 = (idx1 - 1).coerceAtLeast(0)
      val idx2 = (idx1 + 1).coerceAtMost(workingInput.lastIndex)
      val idx3 = (idx1 + 2).coerceAtMost(workingInput.lastIndex)
      val t = srcPos - idx1
      val y0 = workingInput[idx0].toFloat()
      val y1 = workingInput[idx1].toFloat()
      val y2 = workingInput[idx2].toFloat()
      val y3 = workingInput[idx3].toFloat()
      val c0 = y1
      val c1 = 0.5f * (y2 - y0)
      val c2 = y0 - 2.5f * y1 + 2.0f * y2 - 0.5f * y3
      val c3 = 0.5f * (y3 - y0) + 1.5f * (y1 - y2)
      resampled[i] = ((c3 * t + c2) * t + c1) * t + c0
    }

    // Step 2: 75%-overlap WSOLA (Waveform Similarity Overlap-Add)
    val targetLen = (workingInput.size / totalSpeed).toInt().coerceAtLeast(1)
    val timeStretch = targetLen.toFloat() / resampledLen.toFloat()
    val rawGrain = (sampleRate * 0.036f).toInt().coerceAtLeast(512)
    val grainSize = ((rawGrain + 3) / 4) * 4
    val hopOut = grainSize / 4
    val hopIn = (hopOut / timeStretch).coerceAtLeast(8f)
    val searchRadius = (grainSize / 4).coerceAtMost(240)
    val overlapLen = grainSize / 2

    val accum = FloatArray(targetLen + grainSize)
    val norm = FloatArray(targetLen + grainSize)
    val hann = FloatArray(grainSize) { n ->
      (0.5 * (1.0 - cos(2.0 * PI * n / (grainSize - 1)))).toFloat()
    }

    var inPos = 0f
    var outPos = 0
    var lastChosenIn = 0
    while (outPos < targetLen && inPos.toInt() < resampledLen) {
      val expectedIn = inPos.toInt().coerceIn(0, resampledLen - 1)
      var bestIn = expectedIn

      // Waveform similarity alignment against previous frame's natural continuation
      if (outPos > 0 && resampledLen > expectedIn + overlapLen + searchRadius) {
        val refStart = (lastChosenIn + hopOut).coerceIn(0, resampledLen - overlapLen - 1)
        val searchMin = (expectedIn - searchRadius).coerceAtLeast(0)
        val searchMax = (expectedIn + searchRadius).coerceAtMost(resampledLen - overlapLen - 1)
        var bestScore = Float.NEGATIVE_INFINITY
        var cand = searchMin
        while (cand <= searchMax) {
          var dot = 0f
          var eA = 1f
          var eB = 1f
          var k = 0
          while (k < overlapLen) {
            val a = resampled[refStart + k]
            val b = resampled[cand + k]
            dot += a * b
            eA += a * a
            eB += b * b
            k += 3
          }
          val score = dot / sqrt(eA * eB)
          if (score > bestScore) {
            bestScore = score
            bestIn = cand
          }
          cand += 2
        }
      }

      for (k in 0 until grainSize) {
        val sIdx = bestIn + k
        if (sIdx < resampledLen) {
          val w = hann[k]
          accum[outPos + k] += resampled[sIdx] * w
          norm[outPos + k] += w
        }
      }
      lastChosenIn = bestIn
      inPos += hopIn
      outPos += hopOut
    }

    val baseOut = FloatArray(targetLen) { idx ->
      val d = norm[idx]
      if (d > 0.001f) accum[idx] / d else 0f
    }

    val fadeLen = ((sampleRate * 10) / 1000).coerceAtMost(targetLen / 6).coerceAtLeast(1)
    return when (effect) {
      VoiceEffect.OLD_MAN -> {
        var prev = 0f
        ShortArray(targetLen) { i ->
          val tremor = 0.90f + 0.10f * sin(2.0 * PI * 4.8 * (i.toDouble() / sampleRate)).toFloat()
          val smoothed = prev * 0.22f + baseOut[i] * 0.78f
          prev = smoothed
          val fadeIn = if (i < fadeLen) i.toFloat() / fadeLen else 1f
          val fadeOut = if (i >= targetLen - fadeLen) (targetLen - 1 - i).toFloat() / fadeLen else 1f
          softLimitSample(smoothed * tremor * minOf(fadeIn, fadeOut))
        }
      }
      VoiceEffect.GHOST -> {
        val d1 = (sampleRate * 0.10f).toInt().coerceAtLeast(1)
        val d2 = (sampleRate * 0.21f).toInt().coerceAtLeast(1)
        val d3 = (sampleRate * 0.33f).toInt().coerceAtLeast(1)
        ShortArray(targetLen) { i ->
          var s = baseOut[i] * 0.80f
          if (i >= d1) s += baseOut[i - d1] * 0.36f
          if (i >= d2) s += baseOut[i - d2] * 0.20f
          if (i >= d3) s += baseOut[i - d3] * 0.11f
          val fadeIn = if (i < fadeLen) i.toFloat() / fadeLen else 1f
          val fadeOut = if (i >= targetLen - fadeLen) (targetLen - 1 - i).toFloat() / fadeLen else 1f
          softLimitSample(s * minOf(fadeIn, fadeOut))
        }
      }
      else -> ShortArray(targetLen) { i ->
        val fadeIn = if (i < fadeLen) i.toFloat() / fadeLen else 1f
        val fadeOut = if (i >= targetLen - fadeLen) (targetLen - 1 - i).toFloat() / fadeLen else 1f
        softLimitSample(baseOut[i] * minOf(fadeIn, fadeOut))
      }
    }
  }

  /**
   * Decodes WAV or compressed MP3/M4A/AAC file into mono 16-bit PCM.
   */
  suspend fun decodeAudioFileToMonoPcm(filePath: String): DecodedPcm? = withContext(Dispatchers.IO) {
    val file = File(filePath)
    if (!file.exists()) return@withContext null
    if (filePath.endsWith(".wav", ignoreCase = true)) {
      readWavFile(file)?.let { return@withContext toMono(it) }
    }
    decodeWithMediaCodec(filePath)?.let { return@withContext toMono(it) }
  }

  private fun toMono(decoded: DecodedPcm): DecodedPcm {
    if (decoded.channels <= 1) return decoded
    val ch = decoded.channels
    val mono = ShortArray(decoded.samples.size / ch)
    for (i in mono.indices) {
      var sum = 0
      for (c in 0 until ch) {
        sum += decoded.samples[i * ch + c].toInt()
      }
      mono[i] = (sum / ch).toShort()
    }
    return DecodedPcm(mono, decoded.sampleRate, 1)
  }

  fun readWavFile(file: File): DecodedPcm? {
    return try {
      FileInputStream(file).use { fis ->
        val header = ByteArray(44)
        if (fis.read(header) < 44) return null
        val bb = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN)
        val channels = bb.getShort(22).toInt().coerceAtLeast(1)
        val sampleRate = bb.getInt(24).coerceAtLeast(8000)
        // Find "data" chunk cleanly in case extra chunks exist
        val allBytes = file.readBytes()
        var dataOffset = 44
        var dataSize = (allBytes.size - 44).coerceAtLeast(0)
        var pos = 12
        while (pos + 8 <= allBytes.size) {
          val id = String(allBytes, pos, 4)
          val sz = ByteBuffer.wrap(allBytes, pos + 4, 4).order(ByteOrder.LITTLE_ENDIAN).int
          if (id == "data") {
            dataOffset = pos + 8
            dataSize = sz.coerceAtMost(allBytes.size - dataOffset)
            break
          }
          pos += 8 + sz.coerceAtLeast(0)
        }
        val sampleCount = dataSize / 2
        val shorts = ShortArray(sampleCount)
        ByteBuffer.wrap(allBytes, dataOffset, sampleCount * 2)
          .order(ByteOrder.LITTLE_ENDIAN)
          .asShortBuffer()
          .get(shorts)
        DecodedPcm(shorts, sampleRate, channels)
      }
    } catch (_: Exception) {
      null
    }
  }

  fun writeWavFile(file: File, samples: ShortArray, sampleRate: Int = DEFAULT_SAMPLE_RATE, channels: Int = 1) {
    file.parentFile?.mkdirs()
    val byteDataLen = samples.size * 2
    val totalDataLen = byteDataLen + 36
    val byteRate = sampleRate * channels * 2
    val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
      put("RIFF".toByteArray())
      putInt(totalDataLen)
      put("WAVE".toByteArray())
      put("fmt ".toByteArray())
      putInt(16) // PCM subchunk size
      putShort(1) // PCM format
      putShort(channels.toShort())
      putInt(sampleRate)
      putInt(byteRate)
      putShort((channels * 2).toShort())
      putShort(16) // bits per sample
      put("data".toByteArray())
      putInt(byteDataLen)
    }.array()

    val pcmBytes = ByteArray(byteDataLen)
    ByteBuffer.wrap(pcmBytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(samples)

    FileOutputStream(file).use { fos ->
      fos.write(header)
      fos.write(pcmBytes)
    }
  }

  private fun decodeWithMediaCodec(path: String): DecodedPcm? {
    val extractor = MediaExtractor()
    return try {
      extractor.setDataSource(path)
      var trackIndex = -1
      var format: MediaFormat? = null
      for (i in 0 until extractor.trackCount) {
        val f = extractor.getTrackFormat(i)
        val mime = f.getString(MediaFormat.KEY_MIME) ?: ""
        if (mime.startsWith("audio/")) {
          trackIndex = i
          format = f
          break
        }
      }
      if (trackIndex < 0 || format == null) return null
      extractor.selectTrack(trackIndex)
      val mime = format.getString(MediaFormat.KEY_MIME) ?: return null
      var sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
      var channels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)

      val codec = MediaCodec.createDecoderByType(mime)
      codec.configure(format, null, null, 0)
      codec.start()

      val pcmOut = ByteArrayOutputStream()
      val info = MediaCodec.BufferInfo()
      var sawInputEOS = false
      var sawOutputEOS = false

      while (!sawOutputEOS) {
        if (!sawInputEOS) {
          val inIdx = codec.dequeueInputBuffer(5000)
          if (inIdx >= 0) {
            val buf = codec.getInputBuffer(inIdx)!!
            val sampleSize = extractor.readSampleData(buf, 0)
            if (sampleSize < 0) {
              codec.queueInputBuffer(inIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
              sawInputEOS = true
            } else {
              codec.queueInputBuffer(inIdx, 0, sampleSize, extractor.sampleTime, 0)
              extractor.advance()
            }
          }
        }

        val outIdx = codec.dequeueOutputBuffer(info, 5000)
        if (outIdx >= 0) {
          val outBuf = codec.getOutputBuffer(outIdx)!!
          val chunk = ByteArray(info.size)
          outBuf.get(chunk)
          outBuf.clear()
          pcmOut.write(chunk)
          codec.releaseOutputBuffer(outIdx, false)
          if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
            sawOutputEOS = true
          }
        } else if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
          val newFormat = codec.outputFormat
          if (newFormat.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
            sampleRate = newFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
          }
          if (newFormat.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
            channels = newFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
          }
        }
      }

      codec.stop()
      codec.release()
      val bytes = pcmOut.toByteArray()
      val shorts = ShortArray(bytes.size / 2)
      ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(shorts)
      DecodedPcm(shorts, sampleRate, channels)
    } catch (_: Exception) {
      null
    } finally {
      extractor.release()
    }
  }
}

/**
 * Simple stateful offline microphone recorder using AudioRecord.
 */
class OfflineMicRecorder {
  private var recorder: AudioRecord? = null
  private var noiseSuppressor: NoiseSuppressor? = null
  @Volatile private var isRecording = false
  private val bufferStream = ByteArrayOutputStream()
  private var workerThread: Thread? = null

  @SuppressLint("MissingPermission")
  fun start(): Boolean {
    if (isRecording) return false
    val sr = VoiceToAnimationEngine.DEFAULT_SAMPLE_RATE
    val minBuf = AudioRecord.getMinBufferSize(
      sr,
      AudioFormat.CHANNEL_IN_MONO,
      AudioFormat.ENCODING_PCM_16BIT,
    ).coerceAtLeast(4096)

    var audioRecord = AudioRecord(
      MediaRecorder.AudioSource.VOICE_RECOGNITION,
      sr,
      AudioFormat.CHANNEL_IN_MONO,
      AudioFormat.ENCODING_PCM_16BIT,
      minBuf * 4,
    )
    if (audioRecord.state != AudioRecord.STATE_INITIALIZED) {
      audioRecord.release()
      audioRecord = AudioRecord(
        MediaRecorder.AudioSource.MIC,
        sr,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_16BIT,
        minBuf * 4,
      )
    }
    if (audioRecord.state != AudioRecord.STATE_INITIALIZED) {
      audioRecord.release()
      return false
    }
    noiseSuppressor = runCatching {
      if (NoiseSuppressor.isAvailable()) {
        NoiseSuppressor.create(audioRecord.audioSessionId)?.apply { enabled = true }
      } else null
    }.getOrNull()

    bufferStream.reset()
    recorder = audioRecord
    isRecording = true
    audioRecord.startRecording()

    workerThread = Thread {
      val readBuf = ByteArray(minBuf)
      while (isRecording) {
        val read = audioRecord.read(readBuf, 0, readBuf.size)
        if (read > 0) {
          synchronized(bufferStream) {
            bufferStream.write(readBuf, 0, read)
          }
        }
      }
    }.apply { start() }
    return true
  }

  fun stopAndGetPcm(): ShortArray {
    isRecording = false
    try {
      workerThread?.join(500)
    } catch (_: Exception) {
    }
    runCatching { noiseSuppressor?.release() }
    noiseSuppressor = null
    try {
      recorder?.stop()
    } catch (_: Exception) {
    }
    recorder?.release()
    recorder = null

    val bytes = synchronized(bufferStream) { bufferStream.toByteArray() }
    val shorts = ShortArray(bytes.size / 2)
    ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(shorts)
    return shorts
  }
}
