package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.GeomancyCatalogRepository
import com.example.data.local.SavedThemeEntity
import com.example.data.local.SavedThemeRepository
import com.example.data.local.buildThemePairFromCloudReading
import com.example.data.local.buildThemePairFromMotherCodes
import com.example.data.local.buildThemePairFromSavedEntity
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
import com.example.ui.components.SaveDestination
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    .asUiState(TAG, "Error observing user progress", "Erreur de chargement du parcours")
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = UiState.Loading,
    )

  val savedReadings: StateFlow<UiState<List<SavedReadingDoc>>> = userRepository.observeReadings(currentUserId)
    .asUiState(TAG, "Error observing saved readings", "Erreur de chargement du journal")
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

  fun castTahlifFromAwtad() {
    val chart = _activeChart.value ?: return
    val interp = _activeInterpretation.value ?: return
    castFromMothers(
      mothers = ChartVariantMothersBuilder.awtadMothers(chart),
      question = "${interp.question} [Tahlif Awtad]",
      questionHouse = interp.questionHouse,
      method = CastingMethod.MANUAL,
    )
    _statusMessage.value = "Thème de confirmation (Tahlif al-Awtad : M1, M4, M7, M10) généré."
  }

  fun castInqilabChart() {
    val chart = _activeChart.value ?: return
    val interp = _activeInterpretation.value ?: return
    val allFigures = figures.value
    if (allFigures.size < 16) return
    val byBinary = allFigures.associateBy { it.binaryCode }
    castFromMothers(
      mothers = ChartVariantMothersBuilder.inqilabMothers(chart, byBinary),
      question = "${interp.question} [Inqilab]",
      questionHouse = interp.questionHouse,
      method = CastingMethod.MANUAL,
    )
    _statusMessage.value = "Thème d'Inqilab généré : le Juge M15 reflète Moussa / Al-Jama'a (2222)."
  }

  fun castFourEssencesChart() {
    val interp = _activeInterpretation.value ?: return
    castFromMothers(
      mothers = ChartVariantMothersBuilder.fourEssencesMothers(interp),
      question = "${interp.question} [4 Essences]",
      questionHouse = interp.questionHouse,
      method = CastingMethod.MANUAL,
    )
    _statusMessage.value = "Thème des 4 Essences Pures (Nar, Hawa', Ma', Turab) généré."
  }

  fun castBulughSecondaryChart() {
    val chart = _activeChart.value ?: return
    val interp = _activeInterpretation.value ?: return
    castFromMothers(
      mothers = ChartVariantMothersBuilder.bulughSecondaryMothers(chart),
      question = "${interp.question} [Bulugh M13·10·11·14]",
      questionHouse = interp.questionHouse,
      method = CastingMethod.MANUAL,
    )
    _statusMessage.value = "Thème secondaire (Bulugh al-Amal : M13, M10, M11, M14) généré."
  }

  fun saveActiveThemeWithDestination(
    customTitle: String,
    interpretationNotes: String,
    destination: SaveDestination,
  ) {
    val chart = _activeChart.value ?: return
    val interpretation = _activeInterpretation.value ?: return
    persistTheme(chart, interpretation, _activeCastingMethod.value, customTitle, interpretationNotes, destination)
  }

  fun saveShaklaMothersWithNotes(
    mothers: List<GeomancyFigure>,
    question: String,
    questionHouse: Int,
    customTitle: String,
    interpretationNotes: String,
    destination: SaveDestination,
  ) {
    val allFigures = figures.value
    if (allFigures.size < 16 || mothers.size != 4) return
    val byBinary = allFigures.associateBy { it.binaryCode }
    val housesMap = houses.value.associateBy { it.number }
    val chart = GeomancyEngine.castChartFromMothers(mothers, byBinary)
    val interp = GeomancyEngine.interpretChart(
      chart = chart,
      housesCatalog = housesMap,
      figuresByBinary = byBinary,
      question = question,
      questionHouse = questionHouse,
      taskin = _activeTaskin.value,
    )
    _activeCastingMethod.value = CastingMethod.MANUAL
    _activeChart.value = chart
    _activeInterpretation.value = interp
    persistTheme(chart, interp, CastingMethod.MANUAL, customTitle, interpretationNotes, destination)
  }

  private fun persistTheme(
    chart: GeomancyChart,
    interpretation: GeomancyInterpretation,
    method: CastingMethod,
    customTitle: String,
    interpretationNotes: String,
    destination: SaveDestination,
  ) {
    val resolvedName = customTitle.trim().ifBlank {
      interpretation.question.trim().ifBlank { "Thème M${interpretation.questionHouse}" }
    }
    viewModelScope.launch {
      if (destination == SaveDestination.LOCAL || destination == SaveDestination.BOTH) {
        savedThemeRepository.saveTheme(
          title = resolvedName,
          chart = chart,
          interpretation = interpretation,
          method = method,
          interpretationNotes = interpretationNotes,
        )
      }
      var cloudError: String? = null
      if (destination == SaveDestination.CLOUD || destination == SaveDestination.BOTH) {
        _isSavingReading.value = true
        val res = userRepository.saveReading(
          userId = currentUserId,
          chart = chart,
          interpretation = interpretation,
          castingMethod = method,
          customTitle = resolvedName,
          interpretationNotes = interpretationNotes,
        )
        _isSavingReading.value = false
        if (res.isFailure) cloudError = res.exceptionOrNull()?.localizedMessage ?: "Échec Firestore."
      }
      _activeThemeName.value = resolvedName
      _statusMessage.value = when {
        destination == SaveDestination.LOCAL -> "Thème « $resolvedName » et notes enregistrés en local."
        destination == SaveDestination.CLOUD && cloudError == null -> "Thème « $resolvedName » et notes enregistrés sur Firestore."
        destination == SaveDestination.BOTH && cloudError == null -> "Thème « $resolvedName » enregistré en local et sur Firestore."
        else -> "Sauvegarde locale OK, erreur Firestore : $cloudError"
      }
    }
  }

  fun updateLocalThemeNotes(themeId: Long, notes: String) {
    viewModelScope.launch {
      savedThemeRepository.updateNotes(themeId, notes)
      _statusMessage.value = "Notes d'interprétation locales mises à jour."
    }
  }

  fun updateCloudReadingNotes(readingId: String, title: String, question: String, notes: String) {
    viewModelScope.launch {
      val res = userRepository.updateReadingNotes(currentUserId, readingId, title, question, notes)
      _statusMessage.value = if (res.isSuccess) {
        "Notes mises à jour dans Firestore."
      } else {
        res.exceptionOrNull()?.localizedMessage ?: "Impossible de mettre à jour les notes Firestore."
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
      val taskin = TaskinType.entries.firstOrNull { it.name == doc.taskinName }
        ?: TaskinType.WEST_AFRICAN_BAMANANKAN
      _activeTaskin.value = taskin
      castFromMothers(
        mothers = mothers,
        question = doc.question,
        questionHouse = doc.questionHouse.toInt(),
        method = CastingMethod.fromName(doc.castingMethod),
      )
      _activeThemeName.value = doc.title.ifBlank { doc.question }
    }
  }

  fun saveActiveThemeLocally(customName: String, interpretationNotes: String = "") {
    saveActiveThemeWithDestination(customName, interpretationNotes, SaveDestination.LOCAL)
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
  ): Pair<GeomancyChart, GeomancyInterpretation>? =
    buildThemePairFromSavedEntity(entity, figures.value, houses.value)

  fun reopenLocalTheme(entity: SavedThemeEntity) {
    val allFigures = figures.value
    val motherCodes = entity.mothersBinaryList()
    if (allFigures.size < 16 || motherCodes.size != 4) return
    val byBinary = allFigures.associateBy { it.binaryCode }
    val mothers = motherCodes.mapNotNull { byBinary[it] }
    if (mothers.size == 4) {
      _activeTaskin.value = TaskinType.entries.firstOrNull { it.name == entity.taskinName }
        ?: TaskinType.WEST_AFRICAN_BAMANANKAN
      castFromMothers(mothers, entity.question, entity.questionHouse, CastingMethod.fromName(entity.castingMethod))
      _activeThemeName.value = entity.title
    }
  }

  fun exportActiveThemePdf(context: Context, uri: Uri, themeTitle: String = "") {
    val chart = _activeChart.value ?: return
    val interp = _activeInterpretation.value ?: return
    dispatchSavePdf(context, uri, resolveActivePdfTitle(themeTitle, interp), chart, interp, System.currentTimeMillis(), "", "PDF exporté avec succès.")
  }

  fun shareActiveThemePdf(context: Context, themeTitle: String = "") {
    val chart = _activeChart.value ?: return
    val interp = _activeInterpretation.value ?: return
    dispatchSharePdf(context, resolveActivePdfTitle(themeTitle, interp), chart, interp, System.currentTimeMillis(), "")
  }

  fun exportLocalThemePdf(context: Context, uri: Uri, entity: SavedThemeEntity) {
    val (chart, interp) = buildLocalThemeChartAndInterpretation(entity) ?: return
    dispatchSavePdf(context, uri, entity.title, chart, interp, entity.createdAtMillis, entity.interpretationNotes, "PDF « ${entity.title} » exporté.")
  }

  fun shareLocalThemePdf(context: Context, entity: SavedThemeEntity) {
    val (chart, interp) = buildLocalThemeChartAndInterpretation(entity) ?: return
    dispatchSharePdf(context, entity.title, chart, interp, entity.createdAtMillis, entity.interpretationNotes)
  }

  fun exportCloudReadingPdf(context: Context, uri: Uri, reading: SavedReadingDoc) {
    val (chart, interp) = buildThemePairFromCloudReading(reading, figures.value, houses.value) ?: return
    val title = reading.title.ifBlank { reading.question }.ifBlank { "Thème Cloud" }
    val ts = reading.createdAt?.toDate()?.time ?: System.currentTimeMillis()
    dispatchSavePdf(context, uri, title, chart, interp, ts, reading.interpretationNotes, "PDF « $title » exporté.")
  }

  fun shareCloudReadingPdf(context: Context, reading: SavedReadingDoc) {
    val (chart, interp) = buildThemePairFromCloudReading(reading, figures.value, houses.value) ?: return
    val title = reading.title.ifBlank { reading.question }.ifBlank { "Thème Cloud" }
    val ts = reading.createdAt?.toDate()?.time ?: System.currentTimeMillis()
    dispatchSharePdf(context, title, chart, interp, ts, reading.interpretationNotes)
  }

  fun exportShaklaMothersPdf(context: Context, uri: Uri, mothers: List<GeomancyFigure>, title: String, question: String, questionHouse: Int) {
    val (chart, interp) = buildThemePairFromMotherCodes(mothers.map { it.binaryCode }, question, questionHouse, _activeTaskin.value.name, figures.value, houses.value) ?: return
    dispatchSavePdf(context, uri, title, chart, interp, System.currentTimeMillis(), "", "Rapport PDF « $title » exporté.")
  }

  fun shareShaklaMothersPdf(context: Context, mothers: List<GeomancyFigure>, title: String, question: String, questionHouse: Int) {
    val (chart, interp) = buildThemePairFromMotherCodes(mothers.map { it.binaryCode }, question, questionHouse, _activeTaskin.value.name, figures.value, houses.value) ?: return
    dispatchSharePdf(context, title, chart, interp, System.currentTimeMillis(), "")
  }

  private fun dispatchSavePdf(context: Context, uri: Uri, title: String, chart: GeomancyChart, interp: GeomancyInterpretation, ts: Long, notes: String, msg: String) =
    GeomancyPdfActions.launchSavePdf(viewModelScope, _isExportingPdf, _statusMessage, context, uri, title, chart, interp, houses.value, ts, notes, msg)

  private fun dispatchSharePdf(context: Context, title: String, chart: GeomancyChart, interp: GeomancyInterpretation, ts: Long, notes: String) =
    GeomancyPdfActions.launchSharePdf(viewModelScope, _isExportingPdf, _statusMessage, context, title, chart, interp, houses.value, ts, notes)

  private fun resolveActivePdfTitle(themeTitle: String, interpretation: GeomancyInterpretation): String =
    themeTitle.trim().ifBlank { _activeThemeName.value }.ifBlank { interpretation.question.ifBlank { "Thème Géomantique" } }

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
