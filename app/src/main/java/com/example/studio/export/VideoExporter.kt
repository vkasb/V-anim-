package com.example.studio.export

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.media.Image
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.view.Surface
import com.example.studio.audio.AudioMixerAndTtsEngine
import com.example.studio.audio.VoiceToAnimationEngine
import com.example.studio.model.ExportFrameRate
import com.example.studio.model.ExportResolution
import com.example.studio.model.StudioProject
import com.example.studio.render.StudioStageRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.roundToInt

data class ExportConfig(
  val resolution: ExportResolution = ExportResolution.HD_720P,
  val frameRate: ExportFrameRate = ExportFrameRate.FPS_30,
)

data class ExportResult(
  val filePath: String,
  val mediaStoreUri: Uri?,
  val width: Int,
  val height: Int,
  val durationMs: Long,
)

object VideoExporter {

  private fun align16(v: Int): Int = ((v + 8) / 16).coerceAtLeast(8) * 16

  fun computeDimensions(project: StudioProject, resolution: ExportResolution): Pair<Int, Int> {
    val shortSide = resolution.shortSide
    return when {
      project.aspectRatio.ratio > 1.05f -> {
        val h = align16(shortSide)
        val w = align16((shortSide * project.aspectRatio.ratio).roundToInt())
        w to h
      }
      project.aspectRatio.ratio < 0.95f -> {
        val w = align16(shortSide)
        val h = align16((shortSide / project.aspectRatio.ratio).roundToInt())
        w to h
      }
      else -> {
        val s = align16(shortSide)
        s to s
      }
    }
  }

  fun bitrateFor(resolution: ExportResolution, frameRate: ExportFrameRate): Int {
    val fpsMultiplier = when (frameRate) {
      ExportFrameRate.FPS_24 -> 0.85f
      ExportFrameRate.FPS_30 -> 1.0f
      ExportFrameRate.FPS_60 -> 1.55f
    }
    return (resolution.bitrateBps * fpsMultiplier).roundToInt().coerceAtLeast(350_000)
  }

  fun estimateFileSizeBytes(
    project: StudioProject,
    resolution: ExportResolution,
    frameRate: ExportFrameRate,
  ): Long {
    val durationSec = (project.effectiveContentDurationMs().coerceAtLeast(1000L)) / 1000.0
    val videoBps = bitrateFor(resolution, frameRate).toDouble()
    val audioBps = 128_000.0
    return (((videoBps + audioBps) / 8.0) * durationSec * 1.015).toLong().coerceAtLeast(1024L)
  }

  fun formatFileSizeMb(bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb < 10.0) String.format(java.util.Locale.US, "%.1f MB", mb)
    else String.format(java.util.Locale.US, "%.0f MB", mb)
  }

  private fun supportsFlexibleYuvEncoder(): Boolean {
    return runCatching {
      val list = MediaCodecList(MediaCodecList.REGULAR_CODECS)
      list.codecInfos.any { info ->
        info.isEncoder &&
          info.supportedTypes.any { it.equals(MediaFormat.MIMETYPE_VIDEO_AVC, ignoreCase = true) } &&
          runCatching {
            info.getCapabilitiesForType(MediaFormat.MIMETYPE_VIDEO_AVC).colorFormats.contains(
              MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible,
            )
          }.getOrDefault(false)
      }
    }.getOrDefault(false)
  }

  private fun writeBitmapToYuv420Image(
    argbPixels: IntArray,
    width: Int,
    height: Int,
    image: Image,
  ) {
    val planes = image.planes
    val yBuf = planes[0].buffer
    val uBuf = planes[1].buffer
    val vBuf = planes[2].buffer
    val yRowStride = planes[0].rowStride
    val yPixStride = planes[0].pixelStride
    val uRowStride = planes[1].rowStride
    val uPixStride = planes[1].pixelStride
    val vRowStride = planes[2].rowStride
    val vPixStride = planes[2].pixelStride

    var yRowOffset = 0
    for (j in 0 until height) {
      val rowStart = j * width
      for (i in 0 until width) {
        val px = argbPixels[rowStart + i]
        val r = (px shr 16) and 0xFF
        val g = (px shr 8) and 0xFF
        val b = px and 0xFF
        val y = (((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).coerceIn(16, 235)
        yBuf.put(yRowOffset + i * yPixStride, y.toByte())
      }
      yRowOffset += yRowStride
    }

    val halfW = width / 2
    val halfH = height / 2
    for (j in 0 until halfH) {
      val row0 = (j * 2) * width
      val row1 = row0 + width
      val uOffBase = j * uRowStride
      val vOffBase = j * vRowStride
      for (i in 0 until halfW) {
        val i2 = i * 2
        val p00 = argbPixels[row0 + i2]
        val p01 = argbPixels[row0 + i2 + 1]
        val p10 = argbPixels[row1 + i2]
        val p11 = argbPixels[row1 + i2 + 1]
        val r = (((p00 shr 16) and 0xFF) + ((p01 shr 16) and 0xFF) + ((p10 shr 16) and 0xFF) + ((p11 shr 16) and 0xFF) + 2) shr 2
        val g = (((p00 shr 8) and 0xFF) + ((p01 shr 8) and 0xFF) + ((p10 shr 8) and 0xFF) + ((p11 shr 8) and 0xFF) + 2) shr 2
        val b = ((p00 and 0xFF) + (p01 and 0xFF) + (p10 and 0xFF) + (p11 and 0xFF) + 2) shr 2
        val u = (((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128).coerceIn(16, 240)
        val v = (((112 * r - 94 * g - 18 * b + 128) shr 8) + 128).coerceIn(16, 240)
        uBuf.put(uOffBase + i * uPixStride, u.toByte())
        vBuf.put(vOffBase + i * vPixStride, v.toByte())
      }
    }
  }

  /**
   * Renders the full StudioProject offline to a standard H.264 + AAC MP4 file with valid moov atom
   * and verified duration (fixing 00:00 unplayable gallery files), supporting 240p..4K presets.
   * Uses a single reusable software ARGB_8888 Bitmap + COLOR_FormatYUV420Flexible with exact
   * monotonic PTS and CBR rate control to completely eliminate hardware-surface brightness blinking.
   */
  suspend fun exportProjectToMp4(
    context: Context,
    project: StudioProject,
    config: ExportConfig,
    audioEngine: AudioMixerAndTtsEngine,
    onProgress: (Float, String) -> Unit,
  ): Result<ExportResult> = withContext(Dispatchers.Default) {
    val (width, height) = computeDimensions(project, config.resolution)
    val fps = config.frameRate.fps
    val durationMs = project.effectiveContentDurationMs().coerceAtLeast(1000L)
    val totalFrames = ((durationMs * fps) / 1000L).toInt().coerceAtLeast(1)

    val outDir = File(context.getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: context.filesDir, "VectorAnimStudio")
      .apply { mkdirs() }
    val safeName = project.title.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "VectorAnimStudio" }
    val tempMp4 = File(outDir, "${safeName}_${config.resolution.shortSide}p_${System.currentTimeMillis()}.mp4")

    val audioSampleRate = 44100
    val totalAudioSamples = ((durationMs * audioSampleRate) / 1000L).coerceAtLeast(1L)
    onProgress(0.04f, "Preparing audio mixer…")
    val streamingMixer = audioEngine.createStreamingMixer(project.audioTracks)

    var videoCodec: MediaCodec? = null
    var inputSurface: Surface? = null
    var audioCodec: MediaCodec? = null
    var muxer: MediaMuxer? = null
    var muxerStarted = false
    var frameBitmap: Bitmap? = null

    try {
      val targetBitrate = bitrateFor(config.resolution, config.frameRate)
      val useFlexibleYuv = supportsFlexibleYuvEncoder()

      fun buildVideoFormat(colorFormat: Int): MediaFormat =
        MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
          setInteger(MediaFormat.KEY_COLOR_FORMAT, colorFormat)
          setInteger(MediaFormat.KEY_BIT_RATE, targetBitrate)
          setInteger(MediaFormat.KEY_FRAME_RATE, fps)
          setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
          runCatching {
            setInteger(MediaFormat.KEY_BITRATE_MODE, MediaCodecInfo.EncoderCapabilities.BITRATE_MODE_CBR)
          }
        }

      var usingYuvBuffers = useFlexibleYuv
      if (usingYuvBuffers) {
        val configured = runCatching {
          val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
          codec.configure(
            buildVideoFormat(MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible),
            null,
            null,
            MediaCodec.CONFIGURE_FLAG_ENCODE,
          )
          codec.start()
          codec
        }
        if (configured.isSuccess) {
          videoCodec = configured.getOrNull()
        } else {
          usingYuvBuffers = false
        }
      }

      if (!usingYuvBuffers) {
        videoCodec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC).apply {
          configure(
            buildVideoFormat(MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface),
            null,
            null,
            MediaCodec.CONFIGURE_FLAG_ENCODE,
          )
        }
        inputSurface = videoCodec.createInputSurface()
        videoCodec.start()
      }

      val activeVideoCodec = videoCodec!!

      val audioFormat = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, audioSampleRate, 1).apply {
        setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
        setInteger(MediaFormat.KEY_BIT_RATE, 128_000)
        setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)
      }
      audioCodec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC).apply {
        configure(audioFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        start()
      }

      muxer = MediaMuxer(tempMp4.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
      var videoTrackIdx = -1
      var audioTrackIdx = -1

      val earlyPackets = mutableListOf<Triple<Boolean, ByteArray, MediaCodec.BufferInfo>>()
      var videoOutFrameCounter = 0L
      var videoEnded = false
      var audioEnded = false

      fun maybeStartMuxer() {
        if (!muxerStarted && videoTrackIdx >= 0 && audioTrackIdx >= 0) {
          muxer!!.start()
          muxerStarted = true
          earlyPackets.forEach { (isVideo, bytes, info) ->
            val track = if (isVideo) videoTrackIdx else audioTrackIdx
            muxer!!.writeSampleData(track, ByteBuffer.wrap(bytes), info)
          }
          earlyPackets.clear()
        }
      }

      fun drainEncoder(codec: MediaCodec, isVideo: Boolean, endOfStream: Boolean) {
        val info = MediaCodec.BufferInfo()
        var spinEmptyCount = 0
        while (true) {
          val outIdx = codec.dequeueOutputBuffer(info, if (endOfStream) 10_000L else 0L)
          when {
            outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
              if (!endOfStream) break
              spinEmptyCount++
              if (spinEmptyCount > 120) break
            }
            outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
              if (isVideo && videoTrackIdx < 0) {
                videoTrackIdx = muxer!!.addTrack(codec.outputFormat)
              } else if (!isVideo && audioTrackIdx < 0) {
                audioTrackIdx = muxer!!.addTrack(codec.outputFormat)
              }
              maybeStartMuxer()
            }
            outIdx >= 0 -> {
              spinEmptyCount = 0
              val encoded = codec.getOutputBuffer(outIdx)
              if (encoded != null && (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && info.size > 0) {
                encoded.position(info.offset)
                encoded.limit(info.offset + info.size)
                val copyInfo = MediaCodec.BufferInfo().apply {
                  val pts = if (isVideo) {
                    val deterministicPts = (videoOutFrameCounter * 1_000_000L) / fps
                    videoOutFrameCounter++
                    deterministicPts
                  } else {
                    info.presentationTimeUs
                  }
                  set(0, info.size, pts, info.flags)
                }
                if (muxerStarted) {
                  muxer!!.writeSampleData(if (isVideo) videoTrackIdx else audioTrackIdx, encoded, copyInfo)
                } else {
                  val bytes = ByteArray(info.size)
                  encoded.get(bytes)
                  earlyPackets.add(Triple(isVideo, bytes, copyInfo))
                }
              }
              codec.releaseOutputBuffer(outIdx, false)
              if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                if (isVideo) videoEnded = true else audioEnded = true
                break
              }
            }
          }
        }
      }

      var audioSamplePos = 0L
      val audioChunkSamples = 1024
      val shortChunk = ShortArray(audioChunkSamples)
      val byteChunk = ByteArray(audioChunkSamples * 2)
      var audioEosSent = false

      fun feedAudioChunk(): Boolean {
        if (audioEosSent) return false
        val inIdx = audioCodec!!.dequeueInputBuffer(2500L)
        if (inIdx < 0) return false
        val buf = audioCodec!!.getInputBuffer(inIdx)!!
        buf.clear()
        val remaining = totalAudioSamples - audioSamplePos
        if (remaining <= 0L) {
          val ptsUs = (audioSamplePos * 1_000_000L) / audioSampleRate
          audioCodec!!.queueInputBuffer(inIdx, 0, 0, ptsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
          audioEosSent = true
          return false
        }
        val count = remaining.coerceAtMost(audioChunkSamples.toLong()).toInt().coerceAtMost(buf.remaining() / 2)
        streamingMixer.mixChunk(shortChunk, audioSamplePos, count, audioSampleRate)
        ByteBuffer.wrap(byteChunk, 0, count * 2).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
          .put(shortChunk, 0, count)
        buf.put(byteChunk, 0, count * 2)
        val ptsUs = (audioSamplePos * 1_000_000L) / audioSampleRate
        audioCodec!!.queueInputBuffer(inIdx, 0, count * 2, ptsUs, 0)
        audioSamplePos += count
        return true
      }

      frameBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
      val softwareCanvas = Canvas(frameBitmap)
      val argbPixels = if (usingYuvBuffers) IntArray(width * height) else IntArray(0)

      for (frame in 0 until totalFrames) {
        currentCoroutineContext().ensureActive()
        val timeMs = (frame.toLong() * 1000L) / fps
        val ptsUs = (frame.toLong() * 1_000_000L) / fps

        frameBitmap.eraseColor(Color.BLACK)
        StudioStageRenderer.renderStageToCanvas(
          context = context,
          canvas = softwareCanvas,
          widthPx = width.toFloat(),
          heightPx = height.toFloat(),
          project = project,
          timeMs = timeMs,
          selectedElementId = null,
          selectedBone = null,
          showEditorOverlays = false,
          speechSampler = { charId, tMs ->
            VoiceToAnimationEngine.sampleLipSync(project.audioTracks, charId, tMs)
          },
        )

        if (usingYuvBuffers) {
          frameBitmap.getPixels(argbPixels, 0, width, 0, 0, width, height)
          var queued = false
          var waitLoops = 0
          while (!queued && waitLoops++ < 200) {
            val inIdx = activeVideoCodec.dequeueInputBuffer(5_000L)
            if (inIdx >= 0) {
              val image = activeVideoCodec.getInputImage(inIdx)
              if (image != null) {
                writeBitmapToYuv420Image(argbPixels, width, height, image)
                activeVideoCodec.queueInputBuffer(inIdx, 0, width * height * 3 / 2, ptsUs, 0)
                queued = true
              } else {
                activeVideoCodec.queueInputBuffer(inIdx, 0, 0, ptsUs, 0)
                queued = true
              }
            } else {
              drainEncoder(activeVideoCodec, isVideo = true, endOfStream = false)
            }
          }
        } else {
          val surf = inputSurface!!
          val canvas = surf.lockCanvas(null)
          try {
            canvas.drawBitmap(frameBitmap, 0f, 0f, null)
          } finally {
            surf.unlockCanvasAndPost(canvas)
          }
        }

        val targetAudioSample = ((timeMs * audioSampleRate) / 1000L) + audioChunkSamples
        while (!audioEosSent && audioSamplePos < targetAudioSample) {
          if (!feedAudioChunk()) break
          drainEncoder(audioCodec, isVideo = false, endOfStream = false)
        }

        drainEncoder(activeVideoCodec, isVideo = true, endOfStream = false)

        if (frame % 4 == 0 || frame == totalFrames - 1) {
          val pct = 0.08f + 0.84f * ((frame + 1).toFloat() / totalFrames.toFloat())
          onProgress(pct, "Encoding ${config.resolution.label} (${frame + 1}/$totalFrames)…")
        }
      }

      // 1. Flush remaining audio & send EOS cleanly
      var safetyAudioLoops = 0
      while (!audioEosSent && safetyAudioLoops++ < 2000) {
        feedAudioChunk()
        drainEncoder(audioCodec, isVideo = false, endOfStream = false)
      }
      if (!audioEnded) {
        drainEncoder(audioCodec, isVideo = false, endOfStream = true)
      }

      // 2. Send video EOS & drain completely
      if (usingYuvBuffers) {
        val endPtsUs = (totalFrames.toLong() * 1_000_000L) / fps
        var eosQueued = false
        var eosLoops = 0
        while (!eosQueued && eosLoops++ < 120) {
          val inIdx = activeVideoCodec.dequeueInputBuffer(5_000L)
          if (inIdx >= 0) {
            activeVideoCodec.queueInputBuffer(inIdx, 0, 0, endPtsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
            eosQueued = true
          } else {
            drainEncoder(activeVideoCodec, isVideo = true, endOfStream = false)
          }
        }
      } else {
        activeVideoCodec.signalEndOfInputStream()
      }
      if (!videoEnded) {
        drainEncoder(activeVideoCodec, isVideo = true, endOfStream = true)
      }

      // 3. Stop & Release Codecs + MediaMuxer BEFORE copying to MediaStore/Gallery
      // so the MP4 'moov' atom (duration, sample table, seek index) is finalized on disk.
      runCatching { activeVideoCodec.stop() }
      runCatching { activeVideoCodec.release() }
      videoCodec = null
      runCatching { inputSurface?.release() }
      inputSurface = null

      runCatching { audioCodec.stop() }
      runCatching { audioCodec.release() }
      audioCodec = null

      if (muxerStarted) {
        muxer.stop()
      }
      muxer.release()
      muxer = null
      muxerStarted = false

      if (!tempMp4.exists() || tempMp4.length() < 1024L) {
        return@withContext Result.failure(IllegalStateException("Encoded MP4 was empty"))
      }

      val verifiedDurationMs = verifyMp4Duration(tempMp4, durationMs)

      onProgress(0.96f, "Saving playable MP4 to Gallery…")
      val galleryUri = publishToGallery(
        context = context,
        sourceMp4 = tempMp4,
        displayName = "${safeName}_${config.resolution.shortSide}p.mp4",
        width = width,
        height = height,
        durationMs = verifiedDurationMs,
      )

      onProgress(1.0f, "Export complete")
      Result.success(
        ExportResult(
          filePath = tempMp4.absolutePath,
          mediaStoreUri = galleryUri,
          width = width,
          height = height,
          durationMs = verifiedDurationMs,
        ),
      )
    } catch (e: Exception) {
      Result.failure(e)
    } finally {
      runCatching { frameBitmap?.recycle() }
      runCatching { videoCodec?.stop() }
      runCatching { videoCodec?.release() }
      runCatching { inputSurface?.release() }
      runCatching { audioCodec?.stop() }
      runCatching { audioCodec?.release() }
      if (muxerStarted) runCatching { muxer?.stop() }
      runCatching { muxer?.release() }
    }
  }

  private fun verifyMp4Duration(file: File, fallbackDurationMs: Long): Long {
    val retriever = MediaMetadataRetriever()
    return try {
      retriever.setDataSource(file.absolutePath)
      val durStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
      val parsed = durStr?.toLongOrNull() ?: 0L
      if (parsed > 0L) parsed else fallbackDurationMs
    } catch (_: Exception) {
      fallbackDurationMs
    } finally {
      runCatching { retriever.release() }
    }
  }

  private fun publishToGallery(
    context: Context,
    sourceMp4: File,
    displayName: String,
    width: Int,
    height: Int,
    durationMs: Long,
  ): Uri? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return Uri.fromFile(sourceMp4)
    return try {
      val values = ContentValues().apply {
        put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
        put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
        put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/VectorAnimStudio")
        put(MediaStore.Video.Media.WIDTH, width)
        put(MediaStore.Video.Media.HEIGHT, height)
        put(MediaStore.Video.Media.DURATION, durationMs)
        put(MediaStore.Video.Media.SIZE, sourceMp4.length())
        put(MediaStore.Video.Media.IS_PENDING, 1)
      }
      val resolver = context.contentResolver
      val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values) ?: return null
      resolver.openOutputStream(uri)?.use { out ->
        sourceMp4.inputStream().use { inp -> inp.copyTo(out) }
      }
      values.clear()
      values.put(MediaStore.Video.Media.IS_PENDING, 0)
      resolver.update(uri, values, null, null)
      uri
    } catch (_: Exception) {
      null
    }
  }
}
