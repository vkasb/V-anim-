package com.example.studio.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.LruCache
import com.example.studio.model.AudioClipTrack
import com.example.studio.model.VoiceEffect
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.abs

class AudioMixerAndTtsEngine(private val context: Context) {

  private val pcmCache = object : LruCache<String, DecodedPcm>(24 * 1024 * 1024) {
    override fun sizeOf(key: String, value: DecodedPcm): Int {
      return (value.samples.size.toLong() * 2L).coerceIn(1L, Int.MAX_VALUE.toLong()).toInt()
    }
  }
  private var playbackJob: Job? = null
  private var audioTrack: AudioTrack? = null
  private val trackLock = Any()
  private val playbackGeneration = AtomicLong(0L)

  /**
   * Processes recorded microphone PCM with the selected offline Voice Changer DSP,
   * preserves the clean raw WAV so voice effects can be switched non-destructively later,
   * and returns an AudioClipTrack bound to the selected character.
   */
  suspend fun saveRecordedMicToTrack(
    rawSamples: ShortArray,
    voiceEffect: VoiceEffect,
    boundCharacterId: String?,
    startMs: Long,
  ): Result<AudioClipTrack> = withContext(Dispatchers.IO) {
    if (rawSamples.size < 800) {
      return@withContext Result.failure(IllegalArgumentException("Recording too short"))
    }
    val sr = VoiceToAnimationEngine.DEFAULT_SAMPLE_RATE
    val cleanedRaw = VoiceToAnimationEngine.cleanVoicePcm(rawSamples, sr)
    val audioDir = File(context.filesDir, "audio").apply { mkdirs() }
    val rawWav = File(audioDir, "raw_mic_${UUID.randomUUID()}.wav")
    VoiceToAnimationEngine.writeWavFile(rawWav, cleanedRaw, sr, 1)
    pcmCache.put(rawWav.absolutePath, DecodedPcm(cleanedRaw, sr, 1))

    val processed = VoiceToAnimationEngine.applyVoiceEffect(cleanedRaw, sr, voiceEffect)
    val wavFile = File(audioDir, "mic_${UUID.randomUUID()}.wav")
    VoiceToAnimationEngine.writeWavFile(wavFile, processed, sr, 1)

    val durationMs = ((processed.size.toLong() * 1000L) / sr).coerceAtLeast(250L)
    val envelope = VoiceToAnimationEngine.computeAmplitudeEnvelope(processed, sr, 1)
    pcmCache.put(wavFile.absolutePath, DecodedPcm(processed, sr, 1))

    Result.success(
      AudioClipTrack(
        name = "Mic (${voiceEffect.label})",
        filePath = wavFile.absolutePath,
        rawFilePath = rawWav.absolutePath,
        voiceEffect = voiceEffect,
        boundCharacterId = boundCharacterId,
        startMs = startMs,
        durationMs = durationMs,
        trimStartMs = 0L,
        trimEndMs = durationMs,
        sourceLabel = "Mic • ${voiceEffect.label}",
        amplitudeEnvelope = envelope,
      )
    )
  }

  /**
   * Imports a local audio file (MP3/WAV/M4A) into internal WAV storage, preserves clean raw WAV,
   * applies optional VoiceEffect DSP, and extracts lip-sync envelope.
   */
  suspend fun importLocalAudioToTrack(
    sourcePath: String,
    displayName: String,
    boundCharacterId: String?,
    startMs: Long,
    voiceEffect: VoiceEffect = VoiceEffect.NORMAL,
  ): Result<AudioClipTrack> = withContext(Dispatchers.IO) {
    val decoded = VoiceToAnimationEngine.decodeAudioFileToMonoPcm(sourcePath)
      ?: return@withContext Result.failure(IllegalStateException("Unsupported or unreadable audio file"))
    val audioDir = File(context.filesDir, "audio").apply { mkdirs() }
    val rawWav = File(audioDir, "raw_imp_${UUID.randomUUID()}.wav")
    VoiceToAnimationEngine.writeWavFile(rawWav, decoded.samples, decoded.sampleRate, 1)
    pcmCache.put(rawWav.absolutePath, decoded)

    val processed = VoiceToAnimationEngine.applyVoiceEffect(decoded.samples, decoded.sampleRate, voiceEffect)
    val wavFile = if (voiceEffect == VoiceEffect.NORMAL) {
      rawWav
    } else {
      File(audioDir, "imp_${UUID.randomUUID()}.wav").also {
        VoiceToAnimationEngine.writeWavFile(it, processed, decoded.sampleRate, 1)
      }
    }

    val durationMs = ((processed.size.toLong() * 1000L) / decoded.sampleRate).coerceAtLeast(300L)
    val envelope = VoiceToAnimationEngine.computeAmplitudeEnvelope(processed, decoded.sampleRate, 1)
    pcmCache.put(wavFile.absolutePath, DecodedPcm(processed, decoded.sampleRate, 1))

    Result.success(
      AudioClipTrack(
        name = displayName.take(24),
        filePath = wavFile.absolutePath,
        rawFilePath = rawWav.absolutePath,
        voiceEffect = voiceEffect,
        boundCharacterId = boundCharacterId,
        startMs = startMs,
        durationMs = durationMs,
        trimStartMs = 0L,
        trimEndMs = durationMs,
        sourceLabel = "Local Audio • ${voiceEffect.label}",
        amplitudeEnvelope = envelope,
      )
    )
  }

  /**
   * Non-destructively re-processes an existing AudioClipTrack from its clean [AudioClipTrack.rawFilePath]
   * using any VoiceEffect preset plus independent pitch semitones & WSOLA speed, regenerating WAV and lip-sync envelope.
   */
  suspend fun reprocessTrackWithEffect(
    track: AudioClipTrack,
    newEffect: VoiceEffect,
    newPitchSemitones: Float = track.pitchSemitones,
    newSpeed: Float = track.speed,
  ): Result<AudioClipTrack> = withContext(Dispatchers.IO) {
    val srcPath = track.rawFilePath.ifBlank { track.filePath }
    val raw = loadPcmCached(srcPath)
      ?: return@withContext Result.failure(IllegalStateException("Original audio file not found"))

    val clampedSemi = newPitchSemitones.coerceIn(-12f, 12f)
    val clampedSpeed = newSpeed.coerceIn(0.25f, 4.0f)
    val processed = VoiceToAnimationEngine.processVoiceAudio(
      input = raw.samples,
      sampleRate = raw.sampleRate,
      effect = newEffect,
      pitchSemitones = clampedSemi,
      speed = clampedSpeed,
    )
    val audioDir = File(context.filesDir, "audio").apply { mkdirs() }
    val outFile = File(audioDir, "fx_${UUID.randomUUID()}.wav")
    VoiceToAnimationEngine.writeWavFile(outFile, processed, raw.sampleRate, 1)

    val durationMs = ((processed.size.toLong() * 1000L) / raw.sampleRate).coerceAtLeast(250L)
    val envelope = VoiceToAnimationEngine.computeAmplitudeEnvelope(processed, raw.sampleRate, 1)
    pcmCache.put(outFile.absolutePath, DecodedPcm(processed, raw.sampleRate, 1))

    val baseOrigin = if (track.sourceLabel.startsWith("Mic")) "Mic" else "Local Audio"
    Result.success(
      track.copy(
        filePath = outFile.absolutePath,
        rawFilePath = srcPath,
        voiceEffect = newEffect,
        pitchSemitones = clampedSemi,
        speed = clampedSpeed,
        dspSpeedApplied = clampedSpeed,
        durationMs = durationMs,
        trimStartMs = 0L,
        trimEndMs = durationMs,
        sourceLabel = "$baseOrigin • ${newEffect.label}",
        amplitudeEnvelope = envelope,
      )
    )
  }

  private suspend fun loadPcmCached(path: String): DecodedPcm? {
    pcmCache.get(path)?.let { return it }
    val loaded = VoiceToAnimationEngine.decodeAudioFileToMonoPcm(path) ?: return null
    pcmCache.put(path, loaded)
    return loaded
  }

  /**
   * Evaluates volume envelope for an AudioClipTrack at relative clip time.
   */
  private fun evaluateTrackGain(track: AudioClipTrack, timeMs: Long): Float {
    if (track.muted) return 0f
    val env = track.volumeEnvelope
    if (env.isEmpty()) return track.volume
    val sorted = env.sortedBy { it.timeMs }
    val relMs = timeMs - track.startMs
    if (relMs <= sorted.first().timeMs) return track.volume * sorted.first().volume
    if (relMs >= sorted.last().timeMs) return track.volume * sorted.last().volume
    val idx = sorted.indexOfLast { it.timeMs <= relMs }.coerceIn(0, sorted.lastIndex - 1)
    val a = sorted[idx]
    val b = sorted[idx + 1]
    val t = (relMs - a.timeMs).toFloat() / (b.timeMs - a.timeMs).coerceAtLeast(1L).toFloat()
    return track.volume * (a.volume + (b.volume - a.volume) * t)
  }

  /**
   * Mixes all project AudioClipTracks across [0..totalDurationMs] into a single mono PCM buffer
   * at [targetSampleRate] (used by offline MP4 VideoExporter).
   */
  suspend fun mixProjectAudioToPcm(
    tracks: List<AudioClipTrack>,
    totalDurationMs: Long,
    targetSampleRate: Int = 44100,
  ): ShortArray = withContext(Dispatchers.IO) {
    val totalSamples = ((totalDurationMs * targetSampleRate) / 1000L).toInt().coerceAtLeast(1)
    val mix = FloatArray(totalSamples)

    for (track in tracks) {
      if (track.muted) continue
      val pcm = loadPcmCached(track.filePath) ?: continue
      val startSample = ((track.startMs * targetSampleRate) / 1000L).toInt().coerceAtLeast(0)
      val endSample = ((track.endMs * targetSampleRate) / 1000L).toInt().coerceAtMost(totalSamples)
      val playbackSpeed = (track.speed / track.dspSpeedApplied.coerceIn(0.25f, 4f)).coerceIn(0.25f, 4f)
      val ratio = (pcm.sampleRate.toFloat() / targetSampleRate.toFloat()) * playbackSpeed
      val trimStartSrc = (track.trimStartMs * pcm.sampleRate) / 1000f
      val trimEndSrc = (track.trimEndMs * pcm.sampleRate) / 1000f

      for (outIdx in startSample until endSample) {
        val relOut = outIdx - startSample
        val srcPos = trimStartSrc + relOut * ratio
        if (srcPos >= trimEndSrc || srcPos >= pcm.samples.size - 1) break
        val i0 = srcPos.toInt().coerceIn(0, pcm.samples.lastIndex)
        val i1 = (i0 + 1).coerceIn(0, pcm.samples.lastIndex)
        val frac = srcPos - i0
        val sampleVal = pcm.samples[i0] * (1f - frac) + pcm.samples[i1] * frac
        val timeMs = (outIdx.toLong() * 1000L) / targetSampleRate
        mix[outIdx] += sampleVal * evaluateTrackGain(track, timeMs)
      }
    }

    ShortArray(totalSamples) { i ->
      VoiceToAnimationEngine.softLimitSample(mix[i])
    }
  }

  class StreamingAudioMixer(
    private val entries: List<Pair<AudioClipTrack, DecodedPcm>>,
    private val evaluateGain: (AudioClipTrack, Long) -> Float,
  ) {
    fun mixChunk(
      outShorts: ShortArray,
      startSampleIndex: Long,
      sampleCount: Int,
      targetSampleRate: Int,
    ) {
      if (entries.isEmpty()) {
        java.util.Arrays.fill(outShorts, 0, sampleCount, 0.toShort())
        return
      }
      for (i in 0 until sampleCount) {
        val globalSample = startSampleIndex + i
        val timeMs = (globalSample * 1000L) / targetSampleRate
        var sum = 0f
        for ((track, pcm) in entries) {
          if (timeMs in track.startMs..track.endMs) {
            val relOut = globalSample - ((track.startMs * targetSampleRate) / 1000L)
            if (relOut >= 0L) {
              val playbackSpeed = (track.speed / track.dspSpeedApplied.coerceIn(0.25f, 4f)).coerceIn(0.25f, 4f)
              val ratio = (pcm.sampleRate.toFloat() / targetSampleRate.toFloat()) * playbackSpeed
              val trimStartSrc = (track.trimStartMs * pcm.sampleRate) / 1000f
              val trimEndSrc = (track.trimEndMs * pcm.sampleRate) / 1000f
              val srcPos = trimStartSrc + relOut * ratio
              if (srcPos in 0f..trimEndSrc && srcPos < pcm.samples.size - 1) {
                val i0 = srcPos.toInt().coerceIn(0, pcm.samples.lastIndex)
                val i1 = (i0 + 1).coerceIn(0, pcm.samples.lastIndex)
                val frac = srcPos - i0
                val sampleVal = pcm.samples[i0] * (1f - frac) + pcm.samples[i1] * frac
                sum += sampleVal * evaluateGain(track, timeMs)
              }
            }
          }
        }
        outShorts[i] = VoiceToAnimationEngine.softLimitSample(sum)
      }
    }
  }

  suspend fun createStreamingMixer(tracks: List<AudioClipTrack>): StreamingAudioMixer = withContext(Dispatchers.IO) {
    val entries = tracks.mapNotNull { t ->
      if (t.muted) null else loadPcmCached(t.filePath)?.let { t to it }
    }
    StreamingAudioMixer(entries, ::evaluateTrackGain)
  }

  /**
   * Starts real-time synchronized multi-track AudioTrack playback from [startTimeMs].
   * Uses a generation token + synchronized lock so overlapping/double AudioTracks never occur,
   * and compares against hardware playbackHeadPosition to prevent write-ahead buffer echo/rewinds.
   */
  fun startRealtimePlayback(
    scope: CoroutineScope,
    tracks: List<AudioClipTrack>,
    startTimeMs: Long,
    currentTimeProvider: () -> Long,
  ) {
    stopRealtimePlayback()
    if (tracks.none { !it.muted }) return

    val myToken = playbackGeneration.get()
    playbackJob = scope.launch(Dispatchers.IO) {
      val sr = VoiceToAnimationEngine.DEFAULT_SAMPLE_RATE
      val loaded = tracks.mapNotNull { t ->
        if (t.muted) null else loadPcmCached(t.filePath)?.let { t to it }
      }
      if (loaded.isEmpty() || !isActive || playbackGeneration.get() != myToken) return@launch

      val minBuf = AudioTrack.getMinBufferSize(
        sr,
        AudioFormat.CHANNEL_OUT_MONO,
        AudioFormat.ENCODING_PCM_16BIT,
      ).coerceAtLeast(1764)

      val trackPlayer = AudioTrack.Builder()
        .setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build(),
        )
        .setAudioFormat(
          AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(sr)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build(),
        )
        .setBufferSizeInBytes((minBuf * 2).coerceAtLeast(3528))
        .setTransferMode(AudioTrack.MODE_STREAM)
        .build()

      synchronized(trackLock) {
        if (!isActive || playbackGeneration.get() != myToken) {
          runCatching { trackPlayer.release() }
          return@launch
        }
        audioTrack = trackPlayer
        runCatching { trackPlayer.play() }
      }

      try {
        val chunkSamples = ((sr * 20L) / 1000L).toInt().coerceAtLeast(882)
        val outShorts = ShortArray(chunkSamples)
        val maxSeekDriftSamples = (sr * 320L) / 1000L
        var anchorTimelineSample = (startTimeMs * sr) / 1000L
        var cursorSample = anchorTimelineSample

        while (isActive && playbackGeneration.get() == myToken) {
          val headFrames = runCatching {
            trackPlayer.playbackHeadPosition.toLong() and 0xFFFFFFFFL
          }.getOrDefault(0L)
          val actualPlayedSample = anchorTimelineSample + headFrames
          val targetSample = (currentTimeProvider() * sr) / 1000L
          if (abs(targetSample - actualPlayedSample) > maxSeekDriftSamples) {
            runCatching {
              trackPlayer.pause()
              trackPlayer.flush()
              trackPlayer.play()
            }
            val newHead = runCatching {
              trackPlayer.playbackHeadPosition.toLong() and 0xFFFFFFFFL
            }.getOrDefault(0L)
            anchorTimelineSample = targetSample - newHead
            cursorSample = targetSample
          }

          for (s in 0 until chunkSamples) {
            val globalSample = cursorSample + s
            val sampleTimeMs = (globalSample * 1000L) / sr
            var sum = 0f
            for ((clip, pcm) in loaded) {
              if (sampleTimeMs in clip.startMs..clip.endMs) {
                val relTimelineSec = (globalSample.toDouble() / sr) - (clip.startMs / 1000.0)
                if (relTimelineSec >= 0.0) {
                  val playbackSpeed = (clip.speed / clip.dspSpeedApplied.coerceIn(0.25f, 4f)).coerceIn(0.25f, 4f)
                  val srcPos = (clip.trimStartMs / 1000.0) * pcm.sampleRate + relTimelineSec * playbackSpeed * pcm.sampleRate
                  val trimEndSrc = (clip.trimEndMs / 1000.0) * pcm.sampleRate
                  if (srcPos >= 0.0 && srcPos <= trimEndSrc && srcPos < pcm.samples.size - 1) {
                    val i0 = srcPos.toInt().coerceIn(0, pcm.samples.lastIndex)
                    val i1 = (i0 + 1).coerceIn(0, pcm.samples.lastIndex)
                    val frac = (srcPos - i0).toFloat()
                    val sampleVal = pcm.samples[i0] * (1f - frac) + pcm.samples[i1] * frac
                    sum += sampleVal * evaluateTrackGain(clip, sampleTimeMs)
                  }
                }
              }
            }
            outShorts[s] = VoiceToAnimationEngine.softLimitSample(sum)
          }

          if (!isActive || playbackGeneration.get() != myToken) break
          val written = trackPlayer.write(outShorts, 0, chunkSamples)
          if (written < 0) break
          cursorSample += chunkSamples
        }
      } finally {
        synchronized(trackLock) {
          if (audioTrack === trackPlayer) {
            audioTrack = null
          }
        }
        runCatching { trackPlayer.pause() }
        runCatching { trackPlayer.flush() }
        runCatching { trackPlayer.stop() }
        runCatching { trackPlayer.release() }
      }
    }
  }

  fun stopRealtimePlayback() {
    playbackGeneration.incrementAndGet()
    val job = playbackJob
    playbackJob = null
    job?.cancel()
    synchronized(trackLock) {
      audioTrack?.let { tr ->
        runCatching { tr.pause() }
        runCatching { tr.flush() }
        runCatching { tr.stop() }
        runCatching { tr.release() }
      }
      audioTrack = null
    }
  }

  fun release() {
    stopRealtimePlayback()
    pcmCache.evictAll()
  }
}
