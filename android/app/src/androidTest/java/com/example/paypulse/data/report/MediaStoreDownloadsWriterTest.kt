package com.example.paypulse.data.report

import android.content.ContentUris
import android.os.Build
import android.provider.MediaStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class MediaStoreDownloadsWriterTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val resolver = context.contentResolver
    private val writer = MediaStoreDownloadsWriter(resolver)
    private val fileName = "paypulse_test_${UUID.randomUUID()}.csv"

    @Before
    fun requireAndroid10() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
    }

    @After
    fun deleteTheTestFile() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            resolver.delete(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                "${MediaStore.MediaColumns.DISPLAY_NAME} LIKE ?",
                arrayOf("paypulse_test_%")
            )
        }
    }

    @Test
    fun write_savesTheFileInDownloadsWithTheSameContent() {
        val source = File(context.cacheDir, "source.csv").apply { writeText("Datum i vrijeme;Iznos\r\nčćšžđ;12,50\r\n") }

        val savedName = writer.write(fileName, "text/csv", source)

        assertEquals(fileName, savedName)
        assertEquals(source.readText(), readFromDownloads(savedName))
    }

    private fun readFromDownloads(displayName: String): String {
        val projection = arrayOf(MediaStore.MediaColumns._ID)
        val selection = "${MediaStore.MediaColumns.DISPLAY_NAME} = ?"
        val id = resolver.query(MediaStore.Downloads.EXTERNAL_CONTENT_URI, projection, selection, arrayOf(displayName), null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getLong(0) else null }
            ?: error("$displayName is not in Downloads")
        val uri = ContentUris.withAppendedId(MediaStore.Downloads.EXTERNAL_CONTENT_URI, id)
        return resolver.openInputStream(uri)!!.use { it.readBytes().toString(Charsets.UTF_8) }
    }
}
