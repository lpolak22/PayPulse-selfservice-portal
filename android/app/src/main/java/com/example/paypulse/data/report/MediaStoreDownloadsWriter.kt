package com.example.paypulse.data.report

import android.content.ContentResolver
import android.content.ContentValues
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import java.io.File
import java.io.IOException

class MediaStoreDownloadsWriter(private val contentResolver: ContentResolver) : DownloadsWriter {

    override val isAvailable: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

    override fun write(fileName: String, mimeType: String, source: File): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            throw UnsupportedOperationException("Saving to Downloads needs Android 10 or newer")
        }
        return writeToDownloads(fileName, mimeType, source)
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun writeToDownloads(fileName: String, mimeType: String, source: File): String {
        val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, pendingEntry(fileName, mimeType))
            ?: throw IOException("Downloads entry was not created")
        try {
            copy(source, uri)
            contentResolver.update(uri, ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }, null, null)
        } catch (error: Exception) {
            contentResolver.delete(uri, null, null)
            throw error
        }
        return displayName(uri) ?: fileName
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun pendingEntry(fileName: String, mimeType: String): ContentValues = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
        put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
        put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        put(MediaStore.MediaColumns.IS_PENDING, 1)
    }

    private fun copy(source: File, uri: Uri) {
        val output = contentResolver.openOutputStream(uri) ?: throw IOException("Downloads file could not be opened")
        output.use { target -> source.inputStream().use { it.copyTo(target) } }
    }

    private fun displayName(uri: Uri): String? =
        contentResolver.query(uri, arrayOf(MediaStore.MediaColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
}
