package com.example.koperasiku.data.local

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.koperasiku.domain.FinanceCalculator
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class SavedReportFile(
    val name: String,
    val path: String,
    val sizeBytes: Long,
    val lastModifiedMillis: Long
)

class ReportFileManager(private val context: Context) {
    private val relativeDocsPath = "${Environment.DIRECTORY_DOCUMENTS}/KoperasiKu"

    private val fallbackExportDir: File
        get() {
            val baseDocs = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                ?: File(context.filesDir, "Documents")
            return File(baseDocs, "KoperasiKu").apply { if (!exists()) mkdirs() }
        }

    fun saveCsvReport(reportSlug: String, csvContent: String): SavedReportFile {
        val timestamp = LocalDateTime.now(FinanceCalculator.JAKARTA_ZONE)
            .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
        val fileName = "laporan_${reportSlug}_$timestamp.csv"
        val bytes = csvContent.toByteArray(Charsets.UTF_8)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val saved = saveViaMediaStore(fileName, bytes)
            if (saved != null) return saved
        }

        val file = File(fallbackExportDir, fileName)
        file.writeBytes(bytes)
        return SavedReportFile(
            name = file.name,
            path = file.absolutePath,
            sizeBytes = file.length(),
            lastModifiedMillis = file.lastModified()
        )
    }

    private fun saveViaMediaStore(fileName: String, bytes: ByteArray): SavedReportFile? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "text/csv")
            put(MediaStore.MediaColumns.RELATIVE_PATH, relativeDocsPath)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val collection = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val uri = resolver.insert(collection, values) ?: return null
        return try {
            resolver.openOutputStream(uri)?.use { out ->
                out.write(bytes)
                out.flush()
            } ?: error("Gagal membuka stream MediaStore")
            val doneValues = ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }
            resolver.update(uri, doneValues, null, null)
            SavedReportFile(
                name = fileName,
                path = uri.toString(),
                sizeBytes = bytes.size.toLong(),
                lastModifiedMillis = System.currentTimeMillis()
            )
        } catch (_: Exception) {
            runCatching { resolver.delete(uri, null, null) }
            null
        }
    }

    fun listSavedReports(): List<SavedReportFile> {
        val result = mutableListOf<SavedReportFile>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            result.addAll(listFromMediaStore())
        }
        val legacyFiles = fallbackExportDir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".csv", ignoreCase = true) }
            ?.map {
                SavedReportFile(
                    name = it.name,
                    path = it.absolutePath,
                    sizeBytes = it.length(),
                    lastModifiedMillis = it.lastModified()
                )
            }
            .orEmpty()
        result.addAll(legacyFiles)
        return result.sortedByDescending { it.lastModifiedMillis }
    }

    private fun listFromMediaStore(): List<SavedReportFile> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return emptyList()
        val items = mutableListOf<SavedReportFile>()
        val collection = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DATE_MODIFIED,
            MediaStore.MediaColumns.RELATIVE_PATH
        )
        val selection = "${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ? AND ${MediaStore.MediaColumns.DISPLAY_NAME} LIKE ?"
        val selectionArgs = arrayOf("$relativeDocsPath%", "%.csv")
        val sortOrder = "${MediaStore.MediaColumns.DATE_MODIFIED} DESC"

        runCatching {
            context.contentResolver.query(collection, projection, selection, selectionArgs, sortOrder)?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
                val modCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_MODIFIED)
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val name = cursor.getString(nameCol) ?: continue
                    val size = cursor.getLong(sizeCol)
                    val modSec = cursor.getLong(modCol)
                    val uri = ContentUris.withAppendedId(collection, id)
                    items.add(
                        SavedReportFile(
                            name = name,
                            path = uri.toString(),
                            sizeBytes = size,
                            lastModifiedMillis = modSec * 1000L
                        )
                    )
                }
            }
        }
        return items
    }

    fun readReportContent(filePath: String): String {
        return if (filePath.startsWith("content://")) {
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(filePath))
                    ?.bufferedReader(Charsets.UTF_8)
                    ?.use { it.readText() }
                    .orEmpty()
            }.getOrDefault("")
        } else {
            val file = File(filePath)
            if (file.exists()) file.readText(Charsets.UTF_8) else ""
        }
    }

    fun deleteReport(filePath: String): Boolean {
        return if (filePath.startsWith("content://")) {
            runCatching {
                context.contentResolver.delete(Uri.parse(filePath), null, null) > 0
            }.getOrDefault(false)
        } else {
            val file = File(filePath)
            if (file.exists()) file.delete() else false
        }
    }

    fun shareReportIntent(filePath: String): Intent {
        val uri = if (filePath.startsWith("content://")) {
            Uri.parse(filePath)
        } else {
            val file = File(filePath)
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        }
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}