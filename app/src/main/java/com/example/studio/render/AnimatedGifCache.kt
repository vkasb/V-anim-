package com.example.studio.render

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.Rect
import com.example.studio.model.isAnimatedGifPath
import java.io.File
import java.util.LinkedHashMap

/**
 * Lightweight, zero-dependency, API 24+ pure-Kotlin animated GIF decoder and bounded memory cache.
 * Designed for live playback of imported particle/smoke/sparkle/overlay GIFs synced to timeline
 * timeMs and element speed. Supports random-access frame selection (`frameAt(timeMs)`) with
 * Graphic Control Extension delays, transparency, local color tables, interlacing, and disposal
 * methods 0/1/2/3.
 */
object AnimatedGifCache {

  private const val MAX_CACHED_GIFS = 6
  private const val MAX_FRAMES_PER_GIF = 60
  private const val MAX_DIM_PX = 384
  private const val MAX_FRAME_PIXELS = 1_048_576L

  data class DecodedGif(
    val frames: List<Bitmap>,
    val delaysMs: LongArray,
    val totalDurationMs: Long,
    val width: Int,
    val height: Int,
  ) {
    fun frameAt(timeMs: Long): Bitmap? {
      if (frames.isEmpty()) return null
      val candidate = if (frames.size == 1 || totalDurationMs <= 0L) {
        frames.first()
      } else {
        val mod = ((timeMs % totalDurationMs) + totalDurationMs) % totalDurationMs
        var acc = 0L
        var picked: Bitmap? = null
        for (i in frames.indices) {
          acc += delaysMs[i]
          if (mod < acc) {
            picked = frames[i]
            break
          }
        }
        picked ?: frames.last()
      }
      return candidate.takeIf { !it.isRecycled && it.width > 0 && it.height > 0 }
    }
  }

  private val cache = object : LinkedHashMap<String, DecodedGif>(12, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, DecodedGif>?): Boolean {
      return size > MAX_CACHED_GIFS
    }
  }
  private val failedPaths = HashSet<String>()

  @Synchronized
  fun evict(path: String?) {
    if (path.isNullOrBlank()) return
    cache.remove(path)
    failedPaths.remove(path)
  }

  @Synchronized
  fun clear() {
    cache.clear()
    failedPaths.clear()
  }

  /**
   * Returns the live frame bitmap for [path] at [timeMs] (looping seamlessly), or falls back to
   * standard single-frame decoding if [path] is not a valid multi-frame GIF.
   */
  fun getFrame(path: String?, timeMs: Long): Bitmap? {
    if (!isAnimatedGifPath(path)) return null
    val safePath = path!!
    val cached = synchronized(this) {
      if (failedPaths.contains(safePath)) return null
      cache[safePath]
    }
    if (cached != null) return cached.frameAt(timeMs)

    val file = File(safePath)
    if (!file.exists() || !file.canRead()) {
      synchronized(this) { failedPaths.add(safePath) }
      return null
    }
    val decoded = try {
      val bytes = if (file.length() <= 24L * 1024L * 1024L) file.readBytes() else null
      if (bytes != null) {
        decodeGifBytes(bytes, maxFrames = MAX_FRAMES_PER_GIF, maxDimPx = MAX_DIM_PX)
      } else null
    } catch (_: OutOfMemoryError) {
      clear()
      null
    } catch (_: Throwable) {
      null
    }

    return if (decoded != null && decoded.frames.isNotEmpty()) {
      synchronized(this) { cache[safePath] = decoded }
      decoded.frameAt(timeMs)
    } else {
      val fallback = try {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(safePath, opts)
        var sample = 1
        val largest = maxOf(opts.outWidth, opts.outHeight)
        while (largest / sample > MAX_DIM_PX * 2 && sample < 16) sample *= 2
        BitmapFactory.decodeFile(safePath, BitmapFactory.Options().apply { inSampleSize = sample })
      } catch (_: OutOfMemoryError) {
        clear()
        null
      } catch (_: Throwable) {
        null
      }
      if (fallback != null && !fallback.isRecycled && fallback.width > 0 && fallback.height > 0) {
        val single = DecodedGif(
          frames = listOf(fallback),
          delaysMs = longArrayOf(100L),
          totalDurationMs = 100L,
          width = fallback.width,
          height = fallback.height,
        )
        synchronized(this) { cache[safePath] = single }
        fallback
      } else {
        synchronized(this) { failedPaths.add(safePath) }
        null
      }
    }
  }

  /** Returns frame count + duration metadata without retaining bitmaps longer than needed. */
  fun getMeta(path: String?): Pair<Int, Long>? {
    if (!isAnimatedGifPath(path)) return null
    val safePath = path!!
    synchronized(this) {
      cache[safePath]?.let { return it.frames.size to it.totalDurationMs }
    }
    return if (getFrame(safePath, 0L) != null) {
      synchronized(this) { cache[safePath]?.let { it.frames.size to it.totalDurationMs } }
    } else null
  }

  /** Pure frame metadata parser (no Android Bitmap dependency — ideal for fast unit tests). */
  data class ParsedGifFrameMeta(
    val left: Int,
    val top: Int,
    val width: Int,
    val height: Int,
    val delayMs: Long,
    val disposal: Int,
    val transparentIndex: Int,
    val pixels: IntArray,
  )

  data class ParsedGifData(
    val width: Int,
    val height: Int,
    val frames: List<ParsedGifFrameMeta>,
  )

  fun decodeGifBytes(bytes: ByteArray, maxFrames: Int = MAX_FRAMES_PER_GIF, maxDimPx: Int = MAX_DIM_PX): DecodedGif? {
    val parsed = parseGifFrames(bytes, maxFrames = maxFrames) ?: return null
    if (parsed.width <= 0 || parsed.height <= 0 || parsed.frames.isEmpty()) return null

    val scale = minOf(
      1f,
      maxDimPx.toFloat() / parsed.width.coerceAtLeast(1).toFloat(),
      maxDimPx.toFloat() / parsed.height.coerceAtLeast(1).toFloat(),
    )
    val outW = (parsed.width * scale).toInt().coerceAtLeast(1)
    val outH = (parsed.height * scale).toInt().coerceAtLeast(1)
    val srcRect = Rect(0, 0, parsed.width, parsed.height)
    val dstRect = Rect(0, 0, outW, outH)
    val filterPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    val master = Bitmap.createBitmap(parsed.width, parsed.height, Bitmap.Config.ARGB_8888)
    val masterCanvas = Canvas(master)
    var prevBackup: Bitmap? = null
    val outputFrames = ArrayList<Bitmap>(parsed.frames.size)
    val delays = LongArray(parsed.frames.size)
    var totalMs = 0L

    for ((idx, frame) in parsed.frames.withIndex()) {
      if (frame.disposal == 3) {
        prevBackup = master.copy(Bitmap.Config.ARGB_8888, true)
      }
      val fw = frame.width.coerceAtLeast(1)
      val fh = frame.height.coerceAtLeast(1)
      if (frame.left >= 0 && frame.top >= 0 && frame.left + fw <= parsed.width && frame.top + fh <= parsed.height && frame.pixels.size >= fw * fh) {
        val patch = Bitmap.createBitmap(frame.pixels, fw, fh, Bitmap.Config.ARGB_8888)
        masterCanvas.drawBitmap(patch, frame.left.toFloat(), frame.top.toFloat(), null)
        patch.recycle()
      }

      val outBmp = if (outW == parsed.width && outH == parsed.height) {
        master.copy(Bitmap.Config.ARGB_8888, false)
      } else {
        val scaled = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        Canvas(scaled).drawBitmap(master, srcRect, dstRect, filterPaint)
        scaled
      }
      outputFrames.add(outBmp)
      val d = frame.delayMs.coerceIn(20L, 5_000L)
      delays[idx] = d
      totalMs += d

      // Apply disposal method for the *next* frame
      when (frame.disposal) {
        2 -> {
          val clearPaint = Paint().apply {
            color = Color.TRANSPARENT
            xfermode = android.graphics.PorterDuffXfermode(PorterDuff.Mode.CLEAR)
          }
          masterCanvas.drawRect(
            frame.left.toFloat(),
            frame.top.toFloat(),
            (frame.left + fw).toFloat(),
            (frame.top + fh).toFloat(),
            clearPaint,
          )
        }
        3 -> {
          masterCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
          prevBackup?.let {
            masterCanvas.drawBitmap(it, 0f, 0f, null)
            it.recycle()
          }
          prevBackup = null
        }
      }
    }
    prevBackup?.recycle()
    master.recycle()

    return DecodedGif(
      frames = outputFrames,
      delaysMs = delays,
      totalDurationMs = totalMs.coerceAtLeast(20L),
      width = outW,
      height = outH,
    )
  }

  /** Parses GIF87a/GIF89a byte streams into raw ARGB frame patches + delays. */
  fun parseGifFrames(bytes: ByteArray, maxFrames: Int = MAX_FRAMES_PER_GIF): ParsedGifData? {
    if (bytes.size < 14) return null
    val header = String(bytes, 0, 6, Charsets.US_ASCII)
    if (header != "GIF87a" && header != "GIF89a") return null

    var pos = 6
    fun readU8(): Int = if (pos < bytes.size) bytes[pos++].toInt() and 0xFF else 0
    fun readU16(): Int {
      val lo = readU8()
      val hi = readU8()
      return lo or (hi shl 8)
    }

    fun readColorTable(count: Int): IntArray {
      val table = IntArray(count)
      for (i in 0 until count) {
        if (pos + 2 >= bytes.size) break
        val r = bytes[pos++].toInt() and 0xFF
        val g = bytes[pos++].toInt() and 0xFF
        val b = bytes[pos++].toInt() and 0xFF
        table[i] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
      }
      return table
    }

    fun skipSubBlocks() {
      while (pos < bytes.size) {
        val size = readU8()
        if (size == 0) break
        pos = (pos + size).coerceAtMost(bytes.size)
      }
    }

    fun readSubBlocksData(): ByteArray {
      val out = java.io.ByteArrayOutputStream()
      while (pos < bytes.size) {
        val size = readU8()
        if (size == 0) break
        val avail = (bytes.size - pos).coerceAtMost(size)
        if (avail <= 0) break
        out.write(bytes, pos, avail)
        pos += avail
      }
      return out.toByteArray()
    }

    val canvasW = readU16()
    val canvasH = readU16()
    if (canvasW <= 0 || canvasH <= 0 || canvasW > 2048 || canvasH > 2048 || canvasW.toLong() * canvasH.toLong() > MAX_FRAME_PIXELS * 2L) return null
    val packed = readU8()
    val hasGct = (packed and 0x80) != 0
    val gctSize = 1 shl ((packed and 0x07) + 1)
    /* bgIndex */ readU8()
    /* pixelAspect */ readU8()
    val gct = if (hasGct) readColorTable(gctSize) else IntArray(256)

    var pendingDelayMs = 100L
    var pendingDisposal = 0
    var pendingTransIndex = -1
    val frames = ArrayList<ParsedGifFrameMeta>()

    while (pos < bytes.size && frames.size < maxFrames) {
      when (readU8()) {
        0x3B -> break // Trailer
        0x21 -> { // Extension
          val label = readU8()
          if (label == 0xF9) { // Graphic Control Extension
            val blockSize = readU8()
            if (blockSize >= 4 && pos + 3 < bytes.size) {
              val gcePacked = readU8()
              pendingDisposal = (gcePacked shr 2) and 0x07
              val hasTrans = (gcePacked and 0x01) != 0
              val delayCs = readU16()
              val transIdx = readU8()
              pendingDelayMs = if (delayCs <= 1) 100L else delayCs * 10L
              pendingTransIndex = if (hasTrans) transIdx else -1
              val rem = blockSize - 4
              if (rem > 0) pos = (pos + rem).coerceAtMost(bytes.size)
              readU8() // terminator
            } else {
              if (blockSize > 0) pos = (pos + blockSize).coerceAtMost(bytes.size)
              skipSubBlocks()
            }
          } else {
            skipSubBlocks()
          }
        }
        0x2C -> { // Image Descriptor
          val left = readU16()
          val top = readU16()
          val iw = readU16()
          val ih = readU16()
          val ipacked = readU8()
          val hasLct = (ipacked and 0x80) != 0
          val interlaced = (ipacked and 0x40) != 0
          val lctSize = 1 shl ((ipacked and 0x07) + 1)
          val colorTable = if (hasLct) readColorTable(lctSize) else gct
          val lzwMinCodeSize = readU8()
          val compressed = readSubBlocksData()

          if (iw > 0 && ih > 0 && iw <= canvasW && ih <= canvasH && iw.toLong() * ih.toLong() <= MAX_FRAME_PIXELS && lzwMinCodeSize in 2..8) {
            val indices = decodeLzw(compressed, lzwMinCodeSize, iw * ih)
            val pixels = IntArray(iw * ih)
            if (interlaced) {
              val starts = intArrayOf(0, 4, 2, 1)
              val steps = intArrayOf(8, 8, 4, 2)
              var srcRow = 0
              for (pass in 0..3) {
                var dstY = starts[pass]
                while (dstY < ih && srcRow < ih) {
                  val sOff = srcRow * iw
                  val dOff = dstY * iw
                  for (x in 0 until iw) {
                    val idx = indices[sOff + x].toInt() and 0xFF
                    pixels[dOff + x] = if (idx == pendingTransIndex) Color.TRANSPARENT else if (idx < colorTable.size) colorTable[idx] else Color.TRANSPARENT
                  }
                  srcRow++
                  dstY += steps[pass]
                }
              }
            } else {
              for (i in 0 until (iw * ih)) {
                val idx = indices[i].toInt() and 0xFF
                pixels[i] = if (idx == pendingTransIndex) Color.TRANSPARENT else if (idx < colorTable.size) colorTable[idx] else Color.TRANSPARENT
              }
            }
            frames.add(
              ParsedGifFrameMeta(
                left = left,
                top = top,
                width = iw,
                height = ih,
                delayMs = pendingDelayMs,
                disposal = pendingDisposal,
                transparentIndex = pendingTransIndex,
                pixels = pixels,
              ),
            )
          }
          // Reset GCE state after each image block
          pendingDelayMs = 100L
          pendingDisposal = 0
          pendingTransIndex = -1
        }
        else -> {
          // Unknown introducer: bail safely
          break
        }
      }
    }
    return ParsedGifData(canvasW, canvasH, frames)
  }

  private fun decodeLzw(data: ByteArray, minCodeSize: Int, expectedPixels: Int): ByteArray {
    val maxStack = 4096
    val clearCode = 1 shl minCodeSize
    val endCode = clearCode + 1
    var codeSize = minCodeSize + 1
    var codeMask = (1 shl codeSize) - 1
    var available = clearCode + 2

    val prefix = IntArray(maxStack)
    val suffix = ByteArray(maxStack)
    val pixelStack = ByteArray(maxStack + 1)
    for (i in 0 until clearCode) {
      suffix[i] = i.toByte()
    }

    val output = ByteArray(expectedPixels)
    var outPos = 0
    var oldCode = -1
    var first = 0
    var top = 0

    var datum = 0
    var bits = 0
    var dataPos = 0

    while (outPos < expectedPixels) {
      if (top == 0) {
        while (bits < codeSize) {
          if (dataPos >= data.size) return output
          datum += (data[dataPos++].toInt() and 0xFF) shl bits
          bits += 8
        }
        var code = datum and codeMask
        datum = datum shr codeSize
        bits -= codeSize

        if (code < 0 || code > available || code >= maxStack || code == endCode) break
        if (code == clearCode) {
          codeSize = minCodeSize + 1
          codeMask = (1 shl codeSize) - 1
          available = clearCode + 2
          oldCode = -1
          continue
        }
        if (oldCode == -1) {
          pixelStack[top++] = suffix[code]
          oldCode = code
          first = suffix[code].toInt() and 0xFF
          continue
        }
        val inCode = code
        if (code == available) {
          if (top < maxStack) pixelStack[top++] = first.toByte()
          code = oldCode
        }
        while (code > clearCode && code < maxStack && top < maxStack) {
          pixelStack[top++] = suffix[code]
          code = prefix[code]
        }
        if (code < 0 || code >= maxStack) break
        first = suffix[code].toInt() and 0xFF
        if (top < maxStack) pixelStack[top++] = first.toByte()

        if (available < maxStack && oldCode in 0 until maxStack) {
          prefix[available] = oldCode
          suffix[available] = first.toByte()
          available++
          if ((available and codeMask) == 0 && available < maxStack && codeSize < 12) {
            codeSize++
            codeMask += available
          }
        }
        oldCode = inCode
      }
      top--
      output[outPos++] = pixelStack[top]
    }
    return output
  }
}
