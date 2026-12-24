package com.example.koperasiku.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class ProofFileManager(private val context: Context) {
    companion object {
        const val MAX_BYTES = 2 * 1024 * 1024 // 2 MB
    }

    private val proofsDir: File
        get() = File(context.filesDir, "proofs").apply { if (!exists()) mkdirs() }

    private val cameraCacheDir: File
        get() = File(context.cacheDir, "camera_tmp").apply { if (!exists()) mkdirs() }

    fun createCameraTempFile(): File {
        return File(cameraCacheDir, "cam_${UUID.randomUUID()}.jpg")
    }

    fun prepareProofImage(uri: Uri): Result<File> {
        return runCatching {
            val mime = context.contentResolver.getType(uri)?.lowercase().orEmpty()
            val isPng = mime.contains("png") || uri.toString().lowercase().endsWith(".png")
            val isJpg = mime.contains("jpeg") || mime.contains("jpg") ||
                    uri.toString().lowercase().endsWith(".jpg") || uri.toString().lowercase().endsWith(".jpeg")
            require(isPng || isJpg) { "Format bukti harus JPG atau PNG" }

            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Gagal membaca berkas gambar")

            val format = if (isPng) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
            val needsConversion = isPng && bytes.size > MAX_BYTES
            val outFormat = if (needsConversion) Bitmap.CompressFormat.JPEG else format
            val ext = if (isPng && !needsConversion) "png" else "jpg"
            val targetFile = File(proofsDir, "bukti_${UUID.randomUUID()}.$ext")

            val finalBytes = if (bytes.size <= MAX_BYTES) {
                bytes
            } else {
                compressUnderLimit(bytes, outFormat)
            }

            require(finalBytes.size <= MAX_BYTES) { "Ukuran bukti melebihi batas maksimal 2 MB" }

            FileOutputStream(targetFile).use { out ->
                out.write(finalBytes)
            }
            targetFile
        }
    }

    private fun compressUnderLimit(originalBytes: ByteArray, format: Bitmap.CompressFormat): ByteArray {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(originalBytes, 0, originalBytes.size, options)

        var sampleSize = 1
        while ((options.outWidth / sampleSize) > 1600 || (options.outHeight / sampleSize) > 1600) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        var bitmap = BitmapFactory.decodeByteArray(originalBytes, 0, originalBytes.size, decodeOpts)
            ?: error("Gagal memproses gambar bukti")

        var quality = 85
        var output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)

        while (output.toByteArray().size > MAX_BYTES && quality > 25) {
            output = ByteArrayOutputStream()
            quality -= 10
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)
        }

        // If still over limit, scale down dimensions further
        var scale = 0.75f
        while (output.toByteArray().size > MAX_BYTES && bitmap.width > 300 && bitmap.height > 300) {
            val scaled = Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * scale).toInt().coerceAtLeast(1),
                (bitmap.height * scale).toInt().coerceAtLeast(1),
                true
            )
            if (scaled !== bitmap) bitmap.recycle()
            bitmap = scaled
            output = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, output)
        }

        bitmap.recycle()
        return output.toByteArray()
    }
}