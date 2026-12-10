package com.example.ui

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.GeomancyCatalogRepository
import com.example.data.local.GeomancyPdfExporter
import com.example.data.local.SavedThemeEntity
import com.example.data.local.SavedThemeRepository
import com.example.data.remote.SavedReadingDoc
import com.example.data.remote.UserGeomancyRepository
import com.example.data.remote.UserProgressDoc
import com.example.domain.AcademicRank
import com.example.domain.AcademyModule
import com.example.domain.CastingMethod
import com.example.domain.GeomancyChart
import com.example.domain.GeomancyEngine
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyHouse
import com.example.domain.GeomancyInterpretation
import com.example.domain.TaskinType
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

class GeomancyViewModel(
  private val catalogRepository: GeomancyCatalogRepository,
  private val savedThemeRepository: SavedThemeRepository,
  private val userRepository: UserGeomancyRepository,
  private val currentUserId: String,
  private val initialDisplayName: String,
) : ViewModel() {

  val figures: StateFlow<List<GeomancyFigure>> = catalogRepository.observeFiguresWithRoles()
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = emptyList(),
    )

  val houses: StateFlow<List<GeomancyHouse>> = catalogRepository.observeHouses()
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = emptyList(),
    )

  val userProgress: StateFlow<UiState<UserProgressDoc>> = userRepository.observeProgress(currentUserId)
    .map<UserProgressDoc, UiState<UserProgressDoc>> { UiState.Success(it) }
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      val rootError = firestoreError ?: error
      Log.w(TAG, "Error observing user progress", rootError)
      emit(UiState.Error(rootError.localizedMessage ?: "Erreur de chargement du parcours"))
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = UiState.Loading,
    )

  val savedReadings: StateFlow<UiState<List<SavedReadingDoc>>> = userRepository.observeReadings(currentUserId)
    .map<List<SavedReadingDoc>, UiState<List<SavedReadingDoc>>> { UiState.Success(it) }
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      val rootError = firestoreError ?: error
      Log.w(TAG, "Error observing saved readings", rootError)
      emit(UiState.Error(rootError.localizedMessage ?: "Erreur de chargement du journal"))
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = UiState.Loading,
    )

  val localSavedThemes: StateFlow<List<SavedThemeEntity>> = savedThemeRepository.allThemes
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = emptyList(),
    )

  private val _activeChart = MutableStateFlow<GeomancyChart?>(null)
  val activeChart: StateFlow<GeomancyChart?> = _activeChart.asStateFlow()

  private val _activeInterpretation = MutableStateFlow<GeomancyInterpretation?>(null)
  val activeInterpretation: StateFlow<GeomancyInterpretation?> = _activeInterpretation.asStateFlow()

  private val _activeCastingMethod = MutableStateFlow(CastingMethod.SAND_TAP)
  val activeCastingMethod: StateFlow<CastingMethod> = _activeCastingMethod.asStateFlow()

  private val _activeTaskin = MutableStateFlow(TaskinType.WEST_AFRICAN_BAMANANKAN)
  val activeTaskin: StateFlow<TaskinType> = _activeTaskin.asStateFlow()

  private val _activeThemeName = MutableStateFlow("")
  val activeThemeName: StateFlow<String> = _activeThemeName.asStateFlow()

  private val _rawJsonSchema = MutableStateFlow("")
  val rawJsonSchema: StateFlow<String> = _rawJsonSchema.asStateFlow()

  private val _statusMessage = MutableStateFlow<String?>(null)
  val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

  private val _isSavingReading = MutableStateFlow(false)
  val isSavingReading: StateFlow<Boolean> = _isSavingReading.asStateFlow()

  private val _isExportingPdf = MutableStateFlow(false)
  val isExportingPdf: StateFlow<Boolean> = _isExportingPdf.asStateFlow()

  init {
    viewModelScope.launch {
      catalogRepository.ensureSeeded()
      _rawJsonSchema.value = catalogRepository.readRawDatabaseJson()
    }
    viewModelScope.launch {
      userRepository.ensureUserProfile(currentUserId, initialDisplayName)
    }
  }

  fun clearStatusMessage() {
    _statusMessage.value = null
  }

  fun castQuickTheme(question: String, questionHouse: Int) {
    val allFigures = figures.value
    if (allFigures.size < 16) return
    val mothers = GeomancyEngine.generateRandomMothers(allFigures)
    castFromMothers(mothers, question, questionHouse, CastingMethod.QUICK_CAST)
  }

  fun castFromTapMatrix(
    tapCountsPerMother: List<List<Int>>,
    question: String,
    questionHouse: Int,
  ) {
    val allFigures = figures.value
    if (allFigures.size < 16 || tapCountsPerMother.size != 4) return
    val byBinary = allFigures.associateBy { it.binaryCode }
    val mothers = tapCountsPerMother.map { rowCounts ->
      val parityRows = GeomancyEngine.rowsFromTapCounts(rowCounts)
      val code = GeomancyEngine.binaryFromRows(parityRows)
      byBinary.getValue(code)
    }
    castFromMothers(mothers, question, questionHouse, CastingMethod.SAND_TAP)
  }

  fun selectTaskin(taskin: TaskinType) {
    _activeTaskin.value = taskin
    val chart = _activeChart.value ?: return
    val currentInterp = _activeInterpretation.value ?: return
    val allFigures = figures.value
    val allHouses = houses.value
    if (allFigures.size < 16) return
    val byBinary = allFigures.associateBy { it.binaryCode }
    val housesMap = allHouses.associateBy { it.number }
    _activeInterpretation.value = GeomancyEngine.interpretChart(
      chart = chart,
      housesCatalog = housesMap,
      figuresByBinary = byBinary,
      question = currentInterp.question,
      questionHouse = currentInterp.questionHouse,
      taskin = taskin,
    )
  }

  fun castFromMothers(
    mothers: List<GeomancyFigure>,
    question: String,
    questionHouse: Int,
    method: CastingMethod = CastingMethod.MANUAL,
  ) {
    val allFigures = figures.value
    val allHouses = houses.value
    if (allFigures.size < 16 || mothers.size != 4) return

    val byBinary = allFigures.associateBy { it.binaryCode }
    val housesMap = allHouses.associateBy { it.number }
    val chart = GeomancyEngine.castChartFromMothers(mothers, byBinary)
    val interpretation = GeomancyEngine.interpretChart(
      chart = chart,
      housesCatalog = housesMap,
      figuresByBinary = byBinary,
      question = question,
      questionHouse = questionHouse,
      taskin = _activeTaskin.value,
    )
    _activeCastingMethod.value = method
    _activeChart.value = chart
    _activeInterpretation.value = interpretation
    _activeThemeName.value = ""
  }

  /**
   * Tahlif al-Khatt (Al-Fulak al-Mashhun pp. 131, 145-146):
   * Casts a confirmation chart using the 4 Awtad (M1, M4, M7, M10) as the new Mothers.
   */
  fun castTahlifFromAwtad() {
    val chart = _activeChart.value ?: return
    val interp = _activeInterpretation.value ?: return
    val awtadMothers = listOf(1, 4, 7, 10).map { chart.housesFigures.getValue(it) }
    castFromMothers(
      mothers = awtadMothers,
      question = "${interp.question} [Tahlif Awtad]",
      questionHouse = interp.questionHouse,
      method = CastingMethod.MANUAL,
    )
    _statusMessage.value = "Thème de confirmation (Tahlif al-Awtad : M1, M4, M7, M10) généré."
  }

  /**
   * Tariqat al-Inqilab (Al-Fulak al-Mashhun p. 155):
   * Casts a chart from (M1⊕M5, M2⊕M6, M3⊕M7, M4⊕M8), where M15 always yields Al-Jama'a (2222).
   */
  fun castInqilabChart() {
    val chart = _activeChart.value ?: return
    val interp = _activeInterpretation.value ?: return
    val allFigures = figures.value
    if (allFigures.size < 16) return
    val byBinary = allFigures.associateBy { it.binaryCode }
    val inqilabMothers = (1..4).map { idx ->
      GeomancyEngine.copulate(
        chart.housesFigures.getValue(idx),
        chart.housesFigures.getValue(idx + 4),
        byBinary,
      )
    }
    castFromMothers(
      mothers = inqilabMothers,
      question = "${interp.question} [Inqilab]",
      questionHouse = interp.questionHouse,
      method = CastingMethod.MANUAL,
    )
    _statusMessage.value = "Thème d'Inqilab généré : le Juge M15 reflète Moussa / Al-Jama'a (2222)."
  }

  /**
   * Al-Fulak al-Mashhun (pp. 77-79, 304):
   * Casts a synthesis chart using the 4 Pure Essences (Nar, Hawa', Ma', Turab) as new Mothers.
   */
  fun castFourEssencesChart() {
    val interp = _activeInterpretation.value ?: return
    val essences = interp.fourEssencesReport
    val mothers = listOf(
      essences.narAlNar,
      essences.hawaAlHawa,
      essences.maAlMa,
      essences.turabAlTurab,
    )
    castFromMothers(
      mothers = mothers,
      question = "${interp.question} [4 Essences]",
      questionHouse = interp.questionHouse,
      method = CastingMethod.MANUAL,
    )
    _statusMessage.value = "Thème des 4 Essences Pures (Nar, Hawa', Ma', Turab) généré."
  }

  /**
   * Bulugh al-Amal (Bab 40, p. 41):
   * Casts an independent secondary theme using {M13, M10, M11, M14} as the 4 Mothers.
   */
  fun castBulughSecondaryChart() {
    val chart = _activeChart.value ?: return
    val interp = _activeInterpretation.value ?: return
    val secondaryMothers = listOf(13, 10, 11, 14).map { chart.housesFigures.getValue(it) }
    castFromMothers(
      mothers = secondaryMothers,
      question = "${interp.question} [Bulugh M13·10·11·14]",
      questionHouse = interp.questionHouse,
      method = CastingMethod.MANUAL,
    )
    _statusMessage.value = "Thème secondaire (Bulugh al-Amal : M13, M10, M11, M14) généré."
  }

  fun saveActiveReading() {
    val chart = _activeChart.value ?: return
    val interpretation = _activeInterpretation.value ?: return
    val method = _activeCastingMethod.value
    viewModelScope.launch {
      _isSavingReading.value = true
      val result = userRepository.saveReading(currentUserId, chart, interpretation, method)
      _isSavingReading.value = false
      _statusMessage.value = if (result.isSuccess) {
        "Tirage enregistré dans votre Journal sacré."
      } else {
        result.exceptionOrNull()?.localizedMessage ?: "Impossible d'enregistrer le tirage."
      }
    }
  }

  fun deleteSavedReading(readingId: String) {
    viewModelScope.launch {
      val result = userRepository.deleteReading(currentUserId, readingId)
      if (result.isFailure) {
        _statusMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Erreur lors de la suppression."
      }
    }
  }

  fun reopenSavedReading(doc: SavedReadingDoc) {
    val allFigures = figures.value
    if (allFigures.size < 16 || doc.mothersBinary.size != 4) return
    val byBinary = allFigures.associateBy { it.binaryCode }
    val mothers = doc.mothersBinary.mapNotNull { byBinary[it] }
    if (mothers.size == 4) {
      castFromMothers(
        mothers = mothers,
        question = doc.question,
        questionHouse = doc.questionHouse.toInt(),
        method = CastingMethod.fromName(doc.castingMethod),
      )
    }
  }

  fun saveActiveThemeLocally(customName: String) {
    val chart = _activeChart.value ?: return
    val interpretation = _activeInterpretation.value ?: return
    val method = _activeCastingMethod.value
    val resolvedName = customName.trim().ifBlank {
      interpretation.question.trim().ifBlank { "Thème M${interpretation.questionHouse}" }
    }
    viewModelScope.launch {
      savedThemeRepository.saveTheme(
        title = resolvedName,
        chart = chart,
        interpretation = interpretation,
        method = method,
      )
      _activeThemeName.value = resolvedName
      _statusMessage.value = "Thème « $resolvedName » enregistré dans la base locale."
    }
  }

  fun renameLocalTheme(themeId: Long, newTitle: String) {
    val trimmed = newTitle.trim()
    if (trimmed.isEmpty()) return
    viewModelScope.launch {
      savedThemeRepository.renameTheme(themeId, trimmed)
      _statusMessage.value = "Thème renommé en « $trimmed »."
    }
  }

  fun deleteLocalTheme(themeId: Long) {
    viewModelScope.launch {
      savedThemeRepository.deleteTheme(themeId)
      _statusMessage.value = "Thème local supprimé."
    }
  }

  fun buildLocalThemeChartAndInterpretation(
    entity: SavedThemeEntity,
  ): Pair<GeomancyChart, GeomancyInterpretation>? {
    val allFigures = figures.value
    val allHouses = houses.value
    val motherCodes = entity.mothersBinaryList()
    if (allFigures.size < 16 || motherCodes.size != 4) return null
    val byBinary = allFigures.associateBy { it.binaryCode }
    val mothers = motherCodes.mapNotNull { byBinary[it] }
    if (mothers.size != 4) return null
    val housesMap = allHouses.associateBy { it.number }
    val taskin = TaskinType.entries.firstOrNull { it.name == entity.taskinName }
      ?: TaskinType.WEST_AFRICAN_BAMANANKAN
    val chart = GeomancyEngine.castChartFromMothers(mothers, byBinary)
    val interp = GeomancyEngine.interpretChart(
      chart = chart,
      housesCatalog = housesMap,
      figuresByBinary = byBinary,
      question = entity.question,
      questionHouse = entity.questionHouse,
      taskin = taskin,
    )
    return chart to interp
  }

  fun reopenLocalTheme(entity: SavedThemeEntity) {
    val allFigures = figures.value
    val motherCodes = entity.mothersBinaryList()
    if (allFigures.size < 16 || motherCodes.size != 4) return
    val byBinary = allFigures.associateBy { it.binaryCode }
    val mothers = motherCodes.mapNotNull { byBinary[it] }
    if (mothers.size == 4) {
      val taskin = TaskinType.entries.firstOrNull { it.name == entity.taskinName }
        ?: TaskinType.WEST_AFRICAN_BAMANANKAN
      _activeTaskin.value = taskin
      castFromMothers(
        mothers = mothers,
        question = entity.question,
        questionHouse = entity.questionHouse,
        method = CastingMethod.fromName(entity.castingMethod),
      )
      _activeThemeName.value = entity.title
    }
  }

  fun exportActiveThemePdf(context: Context, uri: Uri, themeTitle: String = "") {
    val chart = _activeChart.value ?: return
    val interpretation = _activeInterpretation.value ?: return
    val housesSnapshot = houses.value
    val resolvedTitle = themeTitle.trim()
      .ifBlank { _activeThemeName.value }
      .ifBlank { interpretation.question.ifBlank { "Thème Géomantique" } }
    val appContext = context.applicationContext
    viewModelScope.launch {
      _isExportingPdf.value = true
      val result = GeomancyPdfExporter.exportChartPdfToUri(
        context = appContext,
        uri = uri,
        themeTitle = resolvedTitle,
        chart = chart,
        interpretation = interpretation,
        houses = housesSnapshot,
      )
      _isExportingPdf.value = false
      _statusMessage.value = if (result.isSuccess) {
        "PDF exporté avec succès."
      } else {
        result.exceptionOrNull()?.localizedMessage ?: "Échec de l'export PDF."
      }
    }
  }

  fun exportLocalThemePdf(context: Context, uri: Uri, entity: SavedThemeEntity) {
    val pair = buildLocalThemeChartAndInterpretation(entity) ?: return
    val housesSnapshot = houses.value
    val appContext = context.applicationContext
    viewModelScope.launch {
      _isExportingPdf.value = true
      val result = GeomancyPdfExporter.exportChartPdfToUri(
        context = appContext,
        uri = uri,
        themeTitle = entity.title,
        chart = pair.first,
        interpretation = pair.second,
        houses = housesSnapshot,
        timestampMillis = entity.createdAtMillis,
      )
      _isExportingPdf.value = false
      _statusMessage.value = if (result.isSuccess) {
        "PDF « ${entity.title} » exporté."
      } else {
        result.exceptionOrNull()?.localizedMessage ?: "Échec de l'export PDF."
      }
    }
  }

  fun completeModule(module: AcademyModule) {
    viewModelScope.launch {
      val result = userRepository.recordModuleCompleted(currentUserId, module.id, module.xpReward)
      _statusMessage.value = if (result.isSuccess) {
        "Leçon validée ! +${module.xpReward} XP"
      } else {
        result.exceptionOrNull()?.localizedMessage ?: "Erreur lors de la sauvegarde."
      }
    }
  }

  fun passRankQuiz(rank: AcademicRank) {
    viewModelScope.launch {
      val result = userRepository.recordQuizPassed(currentUserId, rank)
      _statusMessage.value = if (result.isSuccess) {
        if (rank == AcademicRank.DOCTORAT) {
          "Félicitations ! Vous avez obtenu le titre de Docteur en Géomancie (Soma) !"
        } else {
          "Examen ${rank.title} réussi ! Rang supérieur débloqué."
        }
      } else {
        result.exceptionOrNull()?.localizedMessage ?: "Erreur lors de la validation."
      }
    }
  }

  private companion object {
    const val TAG = "GeomancyVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
