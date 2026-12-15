package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class PdfDocumentRepository(private val context: Context) {

  companion object {
    private const val ASSET_PDF_NAME = "atr600_booklet.pdf"
    private const val CACHED_PDF_NAME = "atr600_booklet.pdf"
  }

  private val renderMutex = Mutex()
  private var fileDescriptor: ParcelFileDescriptor? = null
  private var pdfRenderer: PdfRenderer? = null

  private val maxMemoryKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
  private val pageCache =
    object : LruCache<String, Bitmap>((maxMemoryKb / 6).coerceAtLeast(16 * 1024)) {
      override fun sizeOf(key: String, value: Bitmap): Int {
        return value.byteCount / 1024
      }
    }

  private val thumbCache =
    object : LruCache<Int, Bitmap>((maxMemoryKb / 14).coerceAtLeast(8 * 1024)) {
      override fun sizeOf(key: Int, value: Bitmap): Int {
        return value.byteCount / 1024
      }
    }

  suspend fun ensureLoaded(): Int =
    withContext(Dispatchers.IO) {
      renderMutex.withLock {
        if (pdfRenderer != null) {
          return@withLock pdfRenderer!!.pageCount
        }
        val targetFile = File(context.filesDir, CACHED_PDF_NAME)
        val expectedSize =
          try {
            context.assets.openFd(ASSET_PDF_NAME).use { it.length }
          } catch (_: Exception) {
            -1L
          }
        val needsCopy =
          !targetFile.exists() ||
            targetFile.length() == 0L ||
            (expectedSize > 0L && targetFile.length() != expectedSize)

        if (needsCopy) {
          context.assets.open(ASSET_PDF_NAME).use { input ->
            FileOutputStream(targetFile).use { output -> input.copyTo(output) }
          }
        }

        val pfd = ParcelFileDescriptor.open(targetFile, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = PdfRenderer(pfd)
        fileDescriptor = pfd
        pdfRenderer = renderer
        renderer.pageCount
      }
    }

  fun getCachedPage(pageIndex: Int, targetWidthPx: Int): Bitmap? {
    return pageCache.get(cacheKey(pageIndex, targetWidthPx))
  }

  fun getCachedThumbnail(pageIndex: Int): Bitmap? {
    return thumbCache.get(pageIndex)
  }

  suspend fun renderPage(pageIndex: Int, targetWidthPx: Int): Bitmap? =
    withContext(Dispatchers.IO) {
      try {
        val key = cacheKey(pageIndex, targetWidthPx)
        pageCache.get(key)?.let { return@withContext it }

        ensureLoaded()

        renderMutex.withLock {
          pageCache.get(key)?.let { return@withLock it }
          val renderer = pdfRenderer ?: return@withLock null
          if (pageIndex !in 0 until renderer.pageCount) return@withLock null

          renderer.openPage(pageIndex).use { page ->
            val safeWidth = targetWidthPx.coerceIn(360, 2200)
            val aspectRatio = page.height.toFloat() / page.width.toFloat().coerceAtLeast(1f)
            val targetHeight = (safeWidth * aspectRatio).toInt().coerceAtLeast(1)

            val bitmap = Bitmap.createBitmap(safeWidth, targetHeight, Bitmap.Config.ARGB_8888)
            Canvas(bitmap).drawColor(Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            pageCache.put(key, bitmap)
            bitmap
          }
        }
      } catch (_: Exception) {
        null
      } catch (_: LinkageError) {
        null
      }
    }

  suspend fun renderThumbnail(pageIndex: Int, targetWidthPx: Int = 280): Bitmap? =
    withContext(Dispatchers.IO) {
      try {
        thumbCache.get(pageIndex)?.let { return@withContext it }

        ensureLoaded()

        renderMutex.withLock {
          thumbCache.get(pageIndex)?.let { return@withLock it }
          val renderer = pdfRenderer ?: return@withLock null
          if (pageIndex !in 0 until renderer.pageCount) return@withLock null

          renderer.openPage(pageIndex).use { page ->
            val safeWidth = targetWidthPx.coerceIn(140, 400)
            val aspectRatio = page.height.toFloat() / page.width.toFloat().coerceAtLeast(1f)
            val targetHeight = (safeWidth * aspectRatio).toInt().coerceAtLeast(1)

            val bitmap = Bitmap.createBitmap(safeWidth, targetHeight, Bitmap.Config.ARGB_8888)
            Canvas(bitmap).drawColor(Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            thumbCache.put(pageIndex, bitmap)
            bitmap
          }
        }
      } catch (_: Exception) {
        null
      } catch (_: LinkageError) {
        null
      }
    }

  fun close() {
    try {
      pdfRenderer?.close()
    } catch (_: Exception) {}
    try {
      fileDescriptor?.close()
    } catch (_: Exception) {}
    pdfRenderer = null
    fileDescriptor = null
    pageCache.evictAll()
    thumbCache.evictAll()
  }

  private fun cacheKey(pageIndex: Int, targetWidthPx: Int): String = "$pageIndex@$targetWidthPx"
}
