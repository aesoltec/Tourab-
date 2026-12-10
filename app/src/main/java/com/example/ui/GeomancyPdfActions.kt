package com.example.ui

import android.content.Context
import android.net.Uri
import com.example.data.local.GeomancyPdfExporter
import com.example.domain.GeomancyChart
import com.example.domain.GeomancyHouse
import com.example.domain.GeomancyInterpretation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

internal object GeomancyPdfActions {

  fun launchSavePdf(
    scope: CoroutineScope,
    isExportingState: MutableStateFlow<Boolean>,
    statusState: MutableStateFlow<String?>,
    context: Context,
    uri: Uri,
    title: String,
    chart: GeomancyChart,
    interpretation: GeomancyInterpretation,
    houses: List<GeomancyHouse>,
    timestampMillis: Long,
    personalNotes: String,
    successMessage: String,
  ) {
    val appContext = context.applicationContext
    scope.launch {
      isExportingState.value = true
      val result = GeomancyPdfExporter.exportChartPdfToUri(
        context = appContext,
        uri = uri,
        themeTitle = title,
        chart = chart,
        interpretation = interpretation,
        houses = houses,
        timestampMillis = timestampMillis,
        personalNotes = personalNotes,
      )
      isExportingState.value = false
      statusState.value = if (result.isSuccess) successMessage
      else result.exceptionOrNull()?.localizedMessage ?: "Échec de l'export PDF."
    }
  }

  fun launchSharePdf(
    scope: CoroutineScope,
    isExportingState: MutableStateFlow<Boolean>,
    statusState: MutableStateFlow<String?>,
    context: Context,
    title: String,
    chart: GeomancyChart,
    interpretation: GeomancyInterpretation,
    houses: List<GeomancyHouse>,
    timestampMillis: Long,
    personalNotes: String,
  ) {
    scope.launch {
      isExportingState.value = true
      val uriResult = GeomancyPdfExporter.createShareablePdfUri(
        context = context.applicationContext,
        themeTitle = title,
        chart = chart,
        interpretation = interpretation,
        houses = houses,
        timestampMillis = timestampMillis,
        personalNotes = personalNotes,
      )
      isExportingState.value = false
      if (uriResult.isSuccess) {
        runCatching {
          GeomancyPdfExporter.sharePdfViaChooser(
            context = context,
            pdfUri = uriResult.getOrThrow(),
            themeTitle = title,
            question = interpretation.question,
          )
        }.onFailure { err ->
          statusState.value = err.localizedMessage ?: "Aucune application trouvée pour partager le PDF."
        }
      } else {
        statusState.value = uriResult.exceptionOrNull()?.localizedMessage ?: "Échec de la préparation du rapport PDF."
      }
    }
  }
}
