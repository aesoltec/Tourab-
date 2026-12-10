package com.example.ui

import android.util.Log
import com.example.domain.GeomancyChart
import com.example.domain.GeomancyEngine
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyInterpretation
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal fun <T> Flow<T>.asUiState(
  logTag: String,
  logContext: String,
  fallbackMessage: String,
): Flow<UiState<T>> =
  map<T, UiState<T>> { UiState.Success(it) }
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      val rootError = firestoreError ?: error
      Log.w(logTag, logContext, rootError)
      emit(UiState.Error(rootError.localizedMessage ?: fallbackMessage))
    }

internal object ChartVariantMothersBuilder {
  fun awtadMothers(chart: GeomancyChart): List<GeomancyFigure> =
    listOf(1, 4, 7, 10).map { chart.housesFigures.getValue(it) }

  fun inqilabMothers(
    chart: GeomancyChart,
    byBinary: Map<String, GeomancyFigure>,
  ): List<GeomancyFigure> =
    (1..4).map { idx ->
      GeomancyEngine.copulate(
        chart.housesFigures.getValue(idx),
        chart.housesFigures.getValue(idx + 4),
        byBinary,
      )
    }

  fun fourEssencesMothers(interp: GeomancyInterpretation): List<GeomancyFigure> {
    val essences = interp.fourEssencesReport
    return listOf(
      essences.narAlNar,
      essences.hawaAlHawa,
      essences.maAlMa,
      essences.turabAlTurab,
    )
  }

  fun bulughSecondaryMothers(chart: GeomancyChart): List<GeomancyFigure> =
    listOf(13, 10, 11, 14).map { chart.housesFigures.getValue(it) }
}
