package com.example.huangli.ui.ledger

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

data class CapturedVoucherScan(
    val localFileName: String,
    val ocrResult: VoucherOcrResult,
)

/**
 * Strictly local-only voucher image storage & offline ML Kit OCR scanner.
 *
 * Privacy & Localization Guarantees:
 * 1. Voucher images are stored ONLY in app-private `filesDir/local_voucher_photos/`.
 * 2. Images are NEVER uploaded to any remote server and NEVER included in `exportForBackup()`.
 * 3. OCR runs 100% on-device via bundled ML Kit Chinese+Latin recognizer (zero network requests).
 */
object LocalVoucherPhotoStore {
    private const val LOCAL_PHOTO_DIR = "local_voucher_photos"
    private const val TEMP_CAPTURE_DIR = "voucher_scans"
    private const val MAX_IMAGE_EDGE_PX = 2048
    private const val JPEG_QUALITY = 86

    fun createTempCameraCapture(context: Context): Pair<File, Uri> {
        val dir = File(context.cacheDir, TEMP_CAPTURE_DIR).apply { mkdirs() }
        // Clean stale temp captures older than 1 hour
        val cutoff = System.currentTimeMillis() - 3_600_000L
        dir.listFiles()?.forEach { f ->
            if (f.lastModified() < cutoff) runCatching { f.delete() }
        }
        val tempFile = File(dir, "capture_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", tempFile)
        return tempFile to uri
    }

    fun resolveLocalPhotoFile(context: Context, fileName: String): File? {
        val clean = fileName.trim()
        if (clean.isBlank() || clean.contains('/') || clean.contains('\\') || clean.contains("..")) return null
        val file = File(File(context.filesDir, LOCAL_PHOTO_DIR), clean)
        return file.takeIf { it.isFile && it.exists() }
    }

    fun deleteLocalPhoto(context: Context, fileName: String) {
        val clean = fileName.trim()
        if (clean.isBlank() || clean.contains('/') || clean.contains('\\') || clean.contains("..")) return
        runCatching {
            File(File(context.filesDir, LOCAL_PHOTO_DIR), clean).delete()
        }
    }

    suspend fun loadThumbnailBitmap(context: Context, fileName: String, maxEdgePx: Int = 960): Bitmap? =
        withContext(Dispatchers.IO) {
            val file = resolveLocalPhotoFile(context, fileName) ?: return@withContext null
            runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.absolutePath, bounds)
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
                var sample = 1
                while (bounds.outWidth / sample > maxEdgePx * 2 || bounds.outHeight / sample > maxEdgePx * 2) {
                    sample *= 2
                }
                BitmapFactory.decodeFile(
                    file.absolutePath,
                    BitmapFactory.Options().apply { inSampleSize = sample },
                )
            }.getOrNull()
        }

    /**
     * Imports a captured or gallery-picked image Uri into local-only storage (upright & compressed),
     * runs offline OCR on-device, and returns both the saved local filename and recognized fields.
     */
    suspend fun saveLocallyAndScan(
        context: Context,
        sourceUri: Uri,
        tempCaptureFileToDelete: File? = null,
        previousLocalFileToReplace: String = "",
    ): CapturedVoucherScan? = withContext(Dispatchers.IO) {
        try {
            val appContext = context.applicationContext
            val bitmap = decodeUprightScaledBitmap(appContext, sourceUri, MAX_IMAGE_EDGE_PX)
                ?: return@withContext null

            val dir = File(appContext.filesDir, LOCAL_PHOTO_DIR).apply { mkdirs() }
            val fileName = "voucher_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.jpg"
            val destFile = File(dir, fileName)
            FileOutputStream(destFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
                out.flush()
            }

            if (previousLocalFileToReplace.isNotBlank() && previousLocalFileToReplace != fileName) {
                deleteLocalPhoto(appContext, previousLocalFileToReplace)
            }

            val recognizedRaw = runCatching { recognizeTextOffline(bitmap) }
                .onFailure { Log.e("LocalVoucherPhotoStore", "Offline OCR failed", it) }
                .getOrDefault("")
            bitmap.recycle()

            val parsed = VoucherOcrParser.parse(recognizedRaw)
            CapturedVoucherScan(
                localFileName = fileName,
                ocrResult = parsed,
            )
        } finally {
            tempCaptureFileToDelete?.let { runCatching { it.delete() } }
        }
    }

    suspend fun rescanExistingLocalPhoto(context: Context, fileName: String): VoucherOcrResult? =
        withContext(Dispatchers.IO) {
            val bmp = loadThumbnailBitmap(context, fileName, MAX_IMAGE_EDGE_PX) ?: return@withContext null
            try {
                val raw = runCatching { recognizeTextOffline(bmp) }.getOrDefault("")
                VoucherOcrParser.parse(raw)
            } finally {
                bmp.recycle()
            }
        }

    private suspend fun recognizeTextOffline(bitmap: Bitmap): String =
        suspendCancellableCoroutine { cont ->
            val recognizer = TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
            cont.invokeOnCancellation { runCatching { recognizer.close() } }
            val image = InputImage.fromBitmap(bitmap, 0)
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    val joined = mergeVisualRows(visionText)
                    runCatching { recognizer.close() }
                    if (cont.isActive) cont.resume(joined)
                }
                .addOnFailureListener { err ->
                    Log.e("LocalVoucherPhotoStore", "ML Kit text recognition error", err)
                    runCatching { recognizer.close() }
                    if (cont.isActive) cont.resume("")
                }
        }

    /**
     * Groups ML Kit Text.Line elements that sit on the same horizontal visual row (even across
     * wide multi-column receipts or slightly curved paper) and joins columns with spaces instead
     * of splitting "合计:" / "5" / "42.29" onto separate newline-delimited lines.
     */
    private fun mergeVisualRows(visionText: com.google.mlkit.vision.text.Text): String {
        val rawLines = visionText.textBlocks.flatMap { it.lines }
        if (rawLines.isEmpty()) return visionText.text

        data class PositionedLine(
            val text: String,
            val left: Int,
            val centerY: Float,
            val height: Float,
        )

        val positioned = rawLines.mapNotNull { line ->
            val t = line.text.trim()
            if (t.isEmpty()) return@mapNotNull null
            val box = line.boundingBox
            if (box == null) {
                PositionedLine(t, 0, Float.MAX_VALUE, 28f)
            } else {
                PositionedLine(
                    text = t,
                    left = box.left,
                    centerY = (box.top + box.bottom) * 0.5f,
                    height = (box.bottom - box.top).coerceAtLeast(16).toFloat(),
                )
            }
        }.sortedBy { it.centerY }

        if (positioned.isEmpty()) return visionText.text

        class VisualRow(first: PositionedLine) {
            val items = mutableListOf(first)
            var avgCenterY = first.centerY
            var maxHeight = first.height

            fun canMerge(candidate: PositionedLine): Boolean {
                if (avgCenterY == Float.MAX_VALUE || candidate.centerY == Float.MAX_VALUE) return false
                val tolerance = maxOf(maxHeight, candidate.height) * 0.72f
                return kotlin.math.abs(candidate.centerY - avgCenterY) <= tolerance
            }

            fun add(candidate: PositionedLine) {
                items.add(candidate)
                avgCenterY = items.map { it.centerY }.average().toFloat()
                if (candidate.height > maxHeight) maxHeight = candidate.height
            }
        }

        val rows = mutableListOf<VisualRow>()
        for (item in positioned) {
            val matchingRow = rows.lastOrNull()?.takeIf { it.canMerge(item) }
            if (matchingRow != null) {
                matchingRow.add(item)
            } else {
                rows.add(VisualRow(item))
            }
        }

        return rows.joinToString("\n") { row ->
            row.items.sortedBy { it.left }.joinToString("  ") { it.text }
        }
    }

    private fun decodeUprightScaledBitmap(context: Context, uri: Uri, maxEdge: Int): Bitmap? {
        val resolver = context.contentResolver
        val rotationDegrees = runCatching {
            resolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        }.getOrDefault(0f)

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (bounds.outWidth / sample > maxEdge * 2 || bounds.outHeight / sample > maxEdge * 2) {
            sample *= 2
        }

        val rawBitmap = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return null

        val longest = maxOf(rawBitmap.width, rawBitmap.height)
        val scale = if (longest > maxEdge) maxEdge.toFloat() / longest.toFloat() else 1f
        if (rotationDegrees == 0f && scale >= 0.999f) {
            return rawBitmap
        }

        val matrix = Matrix().apply {
            if (scale < 0.999f) postScale(scale, scale)
            if (rotationDegrees != 0f) postRotate(rotationDegrees)
        }
        val transformed = Bitmap.createBitmap(rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, matrix, true)
        if (transformed !== rawBitmap) {
            rawBitmap.recycle()
        }
        return transformed
    }
}
