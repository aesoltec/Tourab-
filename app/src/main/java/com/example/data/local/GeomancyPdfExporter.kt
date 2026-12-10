package com.example.data.local

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.domain.GeomancyChart
import com.example.domain.GeomancyHouse
import com.example.domain.GeomancyInterpretation
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object GeomancyPdfExporter {

  private const val SHARED_PDF_DIR = "shared_pdfs"
  private const val MAX_CACHE_AGE_MS = 24L * 60L * 60L * 1000L

  fun suggestedPdfFileName(titleOrQuestion: String): String {
    val slug = titleOrQuestion
      .lowercase(Locale.FRENCH)
      .replace(Regex("[^a-z0-9]+"), "_")
      .trim('_')
      .take(28)
      .ifBlank { "theme" }
    val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
    return "geomancie_${slug}_$stamp.pdf"
  }

  suspend fun exportChartPdfToUri(
    context: Context,
    uri: Uri,
    themeTitle: String,
    chart: GeomancyChart,
    interpretation: GeomancyInterpretation,
    houses: List<GeomancyHouse>,
    timestampMillis: Long = System.currentTimeMillis(),
    personalNotes: String = "",
  ): Result<Unit> = withContext(Dispatchers.IO) {
    runCatching {
      val stream = context.contentResolver.openOutputStream(uri)
        ?: error("Impossible d'ouvrir le fichier de destination.")
      stream.use { out ->
        writeChartPdfToStream(
          outputStream = out,
          themeTitle = themeTitle,
          chart = chart,
          interpretation = interpretation,
          houses = houses,
          timestampMillis = timestampMillis,
          personalNotes = personalNotes,
        )
      }
    }
  }

  suspend fun createShareablePdfUri(
    context: Context,
    themeTitle: String,
    chart: GeomancyChart,
    interpretation: GeomancyInterpretation,
    houses: List<GeomancyHouse>,
    timestampMillis: Long = System.currentTimeMillis(),
    personalNotes: String = "",
  ): Result<Uri> = withContext(Dispatchers.IO) {
    runCatching {
      val dir = File(context.cacheDir, SHARED_PDF_DIR).apply { mkdirs() }
      pruneOldSharedPdfs(dir)
      val fileName = suggestedPdfFileName(themeTitle.ifBlank { interpretation.question })
      val outFile = File(dir, fileName)
      FileOutputStream(outFile).use { fos ->
        writeChartPdfToStream(
          outputStream = fos,
          themeTitle = themeTitle,
          chart = chart,
          interpretation = interpretation,
          houses = houses,
          timestampMillis = timestampMillis,
          personalNotes = personalNotes,
        )
      }
      val authority = "${context.packageName}.fileprovider"
      FileProvider.getUriForFile(context, authority, outFile)
    }
  }

  fun sharePdfViaChooser(
    context: Context,
    pdfUri: Uri,
    themeTitle: String,
    question: String = "",
  ) {
    val resolvedTitle = themeTitle.trim().ifBlank { question.trim().ifBlank { "Thème Géomantique" } }
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
      type = "application/pdf"
      putExtra(Intent.EXTRA_STREAM, pdfUri)
      putExtra(Intent.EXTRA_SUBJECT, "Rapport Géomantique — $resolvedTitle")
      putExtra(
        Intent.EXTRA_TEXT,
        "Voici le rapport PDF complet du thème géomantique « $resolvedTitle » (grille 8/4/2/2, 16 maisons, interprétations et conseils).",
      )
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(sendIntent, "Partager le rapport PDF").apply {
      if (context !is Activity) {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(chooser)
  }

  fun writeChartPdfToStream(
    outputStream: OutputStream,
    themeTitle: String,
    chart: GeomancyChart,
    interpretation: GeomancyInterpretation,
    houses: List<GeomancyHouse>,
    timestampMillis: Long = System.currentTimeMillis(),
    personalNotes: String = "",
  ) {
    val document = PdfDocument()
    try {
      val dateLabel = SimpleDateFormat("dd/MM/yyyy 'à' HH:mm", Locale.FRENCH).format(Date(timestampMillis))
      val resolvedTitle = themeTitle.trim().ifBlank {
        interpretation.question.trim().ifBlank { "Thème Géomantique" }
      }

      // Page 1 : Tableau complet 8/4/2/2 + Synthèse & Mizan
      val page1 = document.startPage(
        PdfDocument.PageInfo.Builder(GeomancyPdfPages.PAGE_WIDTH, GeomancyPdfPages.PAGE_HEIGHT, 1).create(),
      )
      GeomancyPdfPages.drawPageOneBoard(
        canvas = page1.canvas,
        themeTitle = resolvedTitle,
        dateLabel = dateLabel,
        chart = chart,
        interpretation = interpretation,
        houses = houses,
      )
      document.finishPage(page1)

      // Page 2 : Détail complet des 16 Maisons (M1..M16)
      val page2 = document.startPage(
        PdfDocument.PageInfo.Builder(GeomancyPdfPages.PAGE_WIDTH, GeomancyPdfPages.PAGE_HEIGHT, 2).create(),
      )
      GeomancyPdfPages.drawPageTwoHousesTable(
        canvas = page2.canvas,
        themeTitle = resolvedTitle,
        dateLabel = dateLabel,
        chart = chart,
        houses = houses,
        questionHouse = interpretation.questionHouse,
      )
      document.finishPage(page2)

      // Pages 3+ : Interprétations complètes, Shaklas, Sakira & Notes personnelles
      GeomancyPdfPages.drawInterpretationPages(
        document = document,
        startPageNumber = 3,
        themeTitle = resolvedTitle,
        dateLabel = dateLabel,
        chart = chart,
        interpretation = interpretation,
        personalNotes = personalNotes,
      )

      document.writeTo(outputStream)
      outputStream.flush()
    } finally {
      document.close()
    }
  }

  private fun pruneOldSharedPdfs(dir: File) {
    val cutoff = System.currentTimeMillis() - MAX_CACHE_AGE_MS
    dir.listFiles()?.forEach { file ->
      if (file.isFile && file.lastModified() < cutoff) {
        file.delete()
      }
    }
  }
}
