package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.GeomancyPdfExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Géomancie", appName)
  }

  @Test
  fun `fileprovider resolves shared pdf uri and sharePdfViaChooser configures send intent`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val sharedDir = java.io.File(context.cacheDir, "shared_pdfs").apply { mkdirs() }
    val samplePdf = java.io.File(sharedDir, "rapport_test.pdf").apply {
      writeText("%PDF-1.4\n%%EOF\n")
    }
    val uri = androidx.core.content.FileProvider.getUriForFile(
      context,
      "${context.packageName}.fileprovider",
      samplePdf,
    )
    assertEquals("content", uri.scheme)
    assertEquals("${context.packageName}.fileprovider", uri.authority)
    assertTrue(uri.toString().endsWith("rapport_test.pdf"))

    val shadowApp = org.robolectric.Shadows.shadowOf(context as android.app.Application)
    GeomancyPdfExporter.sharePdfViaChooser(
      context = context,
      pdfUri = uri,
      themeTitle = "Mon Thème",
      question = "Question test",
    )
    val launchedChooser = shadowApp.nextStartedActivity
    assertEquals(android.content.Intent.ACTION_CHOOSER, launchedChooser.action)
    @Suppress("DEPRECATION")
    val innerSend = launchedChooser.getParcelableExtra<android.content.Intent>(android.content.Intent.EXTRA_INTENT)
    assertEquals(android.content.Intent.ACTION_SEND, innerSend?.action)
    assertEquals("application/pdf", innerSend?.type)
    @Suppress("DEPRECATION")
    val streamUri = innerSend?.getParcelableExtra<android.net.Uri>(android.content.Intent.EXTRA_STREAM)
    assertEquals(uri, streamUri)
    assertTrue((innerSend?.flags ?: 0) and android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
  }
}
