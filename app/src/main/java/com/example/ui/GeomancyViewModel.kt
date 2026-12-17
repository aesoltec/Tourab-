package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CachedReadingRepository
import com.example.data.local.GeomancyCatalogRepository
import com.example.data.local.NetworkStatusMonitor
import com.example.data.local.PersonalNoteCategory
import com.example.data.local.PersonalNoteEntity
import com.example.data.local.PersonalNoteRepository
import com.example.data.local.RitualGuideRepository
import com.example.data.local.SavedThemeEntity
import com.example.data.local.SavedThemeRepository
import com.example.data.local.ThemeSyncStatus
import com.example.data.local.buildThemePairFromCloudReading
import com.example.data.local.buildThemePairFromMotherCodes
import com.example.data.local.buildThemePairFromSavedEntity
import com.example.data.remote.SavedReadingDoc
import com.example.data.remote.UserGeomancyRepository
import com.example.data.remote.UserProgressDoc
import com.example.domain.AcademicRank
import com.example.domain.AcademyModule
import com.example.domain.CastingMethod
import com.example.domain.CeremonialStage
import com.example.domain.FigureRitualProfile
import com.example.domain.GeomancyChart
import com.example.domain.GeomancyEngine
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyHouse
import com.example.domain.GeomancyInterpretation
import com.example.domain.GeomancyRitualCatalog
import com.example.domain.StructuredReadingNotes
import com.example.domain.TaskinType
import com.example.ui.components.SaveDestination
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

data class OfflineCacheStatus(
  val cachedFiguresCount: Int = 0,
  val cachedRitualsCount: Int = 0,
  val localThemesCount: Int = 0,
  val cachedCloudThemesCount: Int = 0,
  val personalNotesCount: Int = 0,
  val syncedThemesCount: Int = 0,
  val pendingSyncCount: Int = 0,
  val isOnline: Boolean = true,
  val isServingCloudFromCache: Boolean = false,
  val isOfflineGuestSession: Boolean = false,
  val isSyncing: Boolean = false,
  val lastCloudSyncMillis: Long? = null,
)

class GeomancyViewModel(
  private val catalogRepository: GeomancyCatalogRepository,
  private val savedThemeRepository: SavedThemeRepository,
  private val ritualGuideRepository: RitualGuideRepository,
  private val cachedReadingRepository: CachedReadingRepository,
  private val personalNoteRepository: PersonalNoteRepository,
  private val networkStatusMonitor: NetworkStatusMonitor,
  private val userRepository: UserGeomancyRepository,
  private val currentUserId: String,
  private val initialDisplayName: String,
) : ViewModel() {

  val isOnline: StateFlow<Boolean> = networkStatusMonitor.isOnlineFlow
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = networkStatusMonitor.isCurrentlyOnline(),
    )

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

  val ritualProfiles: StateFlow<List<FigureRitualProfile>> = ritualGuideRepository.allRituals
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = GeomancyRitualCatalog.allRituals,
    )

  val ceremonialStages: StateFlow<List<CeremonialStage>> = ritualGuideRepository.ceremonialStages
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = GeomancyRitualCatalog.ceremonialProtocol,
    )

  val userProgress: StateFlow<UiState<UserProgressDoc>> = (
    if (currentUserId.isBlank()) {
      flowOf(UiState.Success(UserProgressDoc(displayName = initialDisplayName)))
    } else {
      userRepository.observeProgress(currentUserId)
        .asUiState(TAG, "Error observing user progress", "Mode hors ligne • Progression locale")
    }
    ).stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
    initialValue = UiState.Loading,
  )

  private val cachedCloudReadings: StateFlow<List<SavedReadingDoc>> =
    cachedReadingRepository.observeCachedReadings(currentUserId)
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList(),
      )

  private val syncMutex = Mutex()
  private val _isSyncingCloud = MutableStateFlow(false)
  val isSyncingCloud: StateFlow<Boolean> = _isSyncingCloud.asStateFlow()

  private val _lastCloudSyncMillis = MutableStateFlow<Long?>(null)
  val lastCloudSyncMillis: StateFlow<Long?> = _lastCloudSyncMillis.asStateFlow()

  private val remoteReadingsState: StateFlow<UiState<List<SavedReadingDoc>>> = (
    if (currentUserId.isBlank()) {
      flowOf(UiState.Success(emptyList()))
    } else {
      userRepository.observeReadings(currentUserId)
        .onEach { docs ->
          cachedReadingRepository.syncFromCloud(currentUserId, docs)
          docs.forEach { doc ->
            savedThemeRepository.updateLinkedThemeFromCloud(
              cloudReadingId = doc.id,
              title = doc.title,
              question = doc.question,
              notes = doc.interpretationNotes,
              remoteUpdatedAtMillis = doc.updatedAt?.toDate()?.time ?: System.currentTimeMillis(),
            )
          }
          _lastCloudSyncMillis.value = System.currentTimeMillis()
        }
        .asUiState(TAG, "Error observing saved readings", "Mode hors ligne • Cache Room actif")
    }
    ).stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
    initialValue = UiState.Loading,
  )

  val savedReadings: StateFlow<UiState<List<SavedReadingDoc>>> = combine(
    remoteReadingsState,
    cachedCloudReadings,
    isOnline,
  ) { remote, cached, online ->
    when {
      currentUserId.isBlank() -> UiState.Success(emptyList())
      remote is UiState.Success -> remote
      cached.isNotEmpty() || !online -> UiState.Success(cached)
      else -> remote
    }
  }.stateIn(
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

  val personalNotes: StateFlow<List<PersonalNoteEntity>> = personalNoteRepository.activeNotes
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = emptyList(),
    )

  private val pendingNotesSyncCount: StateFlow<Int> = personalNoteRepository.pendingSyncCount
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = 0,
    )

  private val baseCacheCounts = combine(
    figures,
    ritualProfiles,
    localSavedThemes,
    cachedCloudReadings,
    personalNotes,
  ) { figs, rits, locals, cachedCloud, notes ->
    BaseCacheMetrics(
      figuresCount = figs.size,
      ritualsCount = rits.size,
      localThemesCount = locals.size,
      cachedCloudCount = cachedCloud.size,
      personalNotesCount = notes.size,
      syncedThemesCount = locals.count { it.resolvedSyncStatus() == ThemeSyncStatus.SYNCED },
      unsyncedThemesCount = locals.count { it.resolvedSyncStatus() != ThemeSyncStatus.SYNCED },
    )
  }

  val offlineCacheStatus: StateFlow<OfflineCacheStatus> = combine(
    baseCacheCounts,
    pendingNotesSyncCount,
    isOnline,
    _isSyncingCloud,
    _lastCloudSyncMillis,
  ) { metrics, pendingNotes, online, syncing, lastSync ->
    val remoteState = remoteReadingsState.value
    val servingCached = currentUserId.isNotBlank() &&
      remoteState !is UiState.Success &&
      (metrics.cachedCloudCount > 0 || !online)
    val unsyncedNotes = personalNotes.value.count { it.resolvedSyncStatus() != ThemeSyncStatus.SYNCED }
    val pendingTotal = maxOf(metrics.unsyncedThemesCount + unsyncedNotes, pendingNotes)
    OfflineCacheStatus(
      cachedFiguresCount = metrics.figuresCount,
      cachedRitualsCount = metrics.ritualsCount,
      localThemesCount = metrics.localThemesCount,
      cachedCloudThemesCount = metrics.cachedCloudCount,
      personalNotesCount = metrics.personalNotesCount,
      syncedThemesCount = metrics.syncedThemesCount,
      pendingSyncCount = pendingTotal,
      isOnline = online,
      isServingCloudFromCache = servingCached,
      isOfflineGuestSession = currentUserId.isBlank(),
      isSyncing = syncing,
      lastCloudSyncMillis = lastSync,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
    initialValue = OfflineCacheStatus(
      isOnline = networkStatusMonitor.isCurrentlyOnline(),
      isOfflineGuestSession = currentUserId.isBlank(),
    ),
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

  private val _activeNotesDraft = MutableStateFlow(StructuredReadingNotes())
  val activeNotesDraft: StateFlow<StructuredReadingNotes> = _activeNotesDraft.asStateFlow()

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
      ritualGuideRepository.ensureSeeded()
      _rawJsonSchema.value = catalogRepository.readRawDatabaseJson()
    }
    if (currentUserId.isNotBlank()) {
      viewModelScope.launch {
        userRepository.observePersonalNotes(currentUserId)
          .catch { err ->
            if (err is CancellationException) throw err
          }
          .collect { docs ->
            personalNoteRepository.mergeFromRemote(currentUserId, docs)
            _lastCloudSyncMillis.value = System.currentTimeMillis()
          }
      }
      viewModelScope.launch {
        isOnline.collect { online ->
          if (online) {
            userRepository.ensureUserProfile(currentUserId, initialDisplayName)
            syncAllPendingInternal(includeLocalOnly = false, notifyUser = false)
          }
        }
      }
    }
  }

  fun clearStatusMessage() {
    _statusMessage.value = null
  }

  fun updateActiveNotesDraft(notes: StructuredReadingNotes) {
    _activeNotesDraft.value = notes
  }

  fun clearActiveNotesDraft() {
    _activeNotesDraft.value = StructuredReadingNotes()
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
    _activeNotesDraft.value = StructuredReadingNotes()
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
    _activeNotesDraft.value = StructuredReadingNotes.parse(interpretationNotes)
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
    val wantsCloud = destination == SaveDestination.CLOUD || destination == SaveDestination.BOTH
    val wantsLocal = destination == SaveDestination.LOCAL || destination == SaveDestination.BOTH ||
      (wantsCloud && (currentUserId.isBlank() || !networkStatusMonitor.isCurrentlyOnline()))

    viewModelScope.launch {
      val savedLocalId = if (wantsLocal) {
        savedThemeRepository.saveTheme(
          title = resolvedName,
          chart = chart,
          interpretation = interpretation,
          method = method,
          interpretationNotes = interpretationNotes,
          syncStatus = if (wantsCloud && currentUserId.isNotBlank()) ThemeSyncStatus.PENDING_SYNC else ThemeSyncStatus.LOCAL_ONLY,
        )
      } else {
        null
      }

      var cloudError: String? = null
      if (wantsCloud && currentUserId.isNotBlank() && networkStatusMonitor.isCurrentlyOnline()) {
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
        val docId = res.getOrNull()
        if (docId != null) {
          _lastCloudSyncMillis.value = System.currentTimeMillis()
          if (savedLocalId != null) {
            savedThemeRepository.markSynced(savedLocalId, docId)
          }
        } else {
          cloudError = res.exceptionOrNull()?.localizedMessage ?: "Échec Firestore."
        }
      }

      _activeThemeName.value = resolvedName
      _statusMessage.value = when {
        currentUserId.isBlank() && wantsCloud ->
          "Mode hors ligne : « $resolvedName » enregistré localement (connectez-vous pour synchroniser sur Firestore)."
        wantsCloud && !networkStatusMonitor.isCurrentlyOnline() ->
          "Connexion absente : « $resolvedName » enregistré en file d'attente et sera synchronisé automatiquement."
        destination == SaveDestination.LOCAL ->
          "Thème « $resolvedName » et notes enregistrés en local (Room)."
        destination == SaveDestination.CLOUD && cloudError == null ->
          "Thème « $resolvedName » et notes synchronisés sur Firestore."
        destination == SaveDestination.BOTH && cloudError == null ->
          "Thème « $resolvedName » enregistré en local et synchronisé sur Firestore."
        else -> "Sauvegarde locale Room OK, synchronisation Firestore différée : $cloudError"
      }
    }
  }

  fun updateLocalThemeNotes(themeId: Long, notes: String) {
    viewModelScope.launch {
      savedThemeRepository.updateNotes(themeId, notes)
      val entity = savedThemeRepository.getById(themeId)
      val cloudId = entity?.cloudReadingId
      if (cloudId != null) {
        if (currentUserId.isNotBlank() && networkStatusMonitor.isCurrentlyOnline()) {
          val res = userRepository.updateReadingNotes(
            userId = currentUserId,
            readingId = cloudId,
            title = entity.title,
            question = entity.question,
            interpretationNotes = entity.interpretationNotes,
          )
          if (res.isSuccess) {
            savedThemeRepository.markSynced(themeId, cloudId)
            _lastCloudSyncMillis.value = System.currentTimeMillis()
            _statusMessage.value = "Notes mises à jour et synchronisées avec Firestore."
          } else {
            savedThemeRepository.markSyncStatus(themeId, ThemeSyncStatus.PENDING_SYNC)
            _statusMessage.value = "Notes enregistrées localement (synchronisation Cloud en attente)."
          }
        } else {
          savedThemeRepository.markSyncStatus(themeId, ThemeSyncStatus.PENDING_SYNC)
          _statusMessage.value = "Notes enregistrées localement (seront synchronisées au retour du réseau)."
        }
      } else {
        _statusMessage.value = "Notes d'interprétation locales mises à jour."
      }
    }
  }

  fun updateCloudReadingNotes(readingId: String, title: String, question: String, notes: String) {
    if (currentUserId.isBlank()) {
      _statusMessage.value = "Connectez-vous avec Google pour modifier un tirage Cloud."
      return
    }
    viewModelScope.launch {
      val res = userRepository.updateReadingNotes(currentUserId, readingId, title, question, notes)
      if (res.isSuccess) {
        savedThemeRepository.updateLinkedThemeFromCloud(
          cloudReadingId = readingId,
          title = title,
          question = question,
          notes = notes,
          remoteUpdatedAtMillis = System.currentTimeMillis(),
        )
        _lastCloudSyncMillis.value = System.currentTimeMillis()
        _statusMessage.value = "Notes mises à jour et synchronisées sur tous vos appareils."
      } else {
        _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Impossible de mettre à jour les notes Firestore."
      }
    }
  }

  fun deleteSavedReading(readingId: String) {
    if (currentUserId.isBlank()) return
    viewModelScope.launch {
      val result = userRepository.deleteReading(currentUserId, readingId)
      if (result.isSuccess) {
        cachedReadingRepository.deleteCachedReading(readingId)
      } else {
        _statusMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Erreur lors de la suppression."
      }
    }
  }

  fun syncSingleLocalThemeToCloud(themeId: Long) {
    if (currentUserId.isBlank()) {
      _statusMessage.value = "Connectez-vous avec Google pour synchroniser ce tirage."
      return
    }
    if (!networkStatusMonitor.isCurrentlyOnline()) {
      viewModelScope.launch {
        savedThemeRepository.markSyncStatus(themeId, ThemeSyncStatus.PENDING_SYNC)
      }
      _statusMessage.value = "Hors ligne : tirage placé en file de synchronisation automatique."
      return
    }
    viewModelScope.launch {
      val entity = savedThemeRepository.getById(themeId) ?: return@launch
      _isSyncingCloud.value = true
      val ok = pushLocalThemeEntityToCloud(entity)
      _isSyncingCloud.value = false
      if (ok) {
        _lastCloudSyncMillis.value = System.currentTimeMillis()
        _statusMessage.value = "Tirage « ${entity.title} » et ses notes synchronisés avec Firestore."
      } else {
        _statusMessage.value = "Impossible de synchroniser « ${entity.title} » pour le moment."
      }
    }
  }

  fun syncAllPendingToCloud(includeLocalOnly: Boolean = true) {
    if (currentUserId.isBlank()) {
      _statusMessage.value = "Connectez-vous avec Google pour synchroniser vos tirages et notes."
      return
    }
    if (!networkStatusMonitor.isCurrentlyOnline()) {
      _statusMessage.value = "Connexion internet requise pour synchroniser avec Firestore."
      return
    }
    viewModelScope.launch {
      syncAllPendingInternal(includeLocalOnly = includeLocalOnly, notifyUser = true)
    }
  }

  private suspend fun syncAllPendingInternal(includeLocalOnly: Boolean, notifyUser: Boolean) {
    if (currentUserId.isBlank() || !networkStatusMonitor.isCurrentlyOnline()) return
    syncMutex.withLock {
      _isSyncingCloud.value = true
      try {
        var syncedCount = 0
        val themeCandidates = if (includeLocalOnly) {
          savedThemeRepository.getAllThemesOnce().filter { it.resolvedSyncStatus() != ThemeSyncStatus.SYNCED }
        } else {
          savedThemeRepository.getPendingSyncThemes()
        }
        for (entity in themeCandidates) {
          if (pushLocalThemeEntityToCloud(entity)) syncedCount++
        }

        val notePushCandidates = if (includeLocalOnly) {
          personalNoteRepository.getAllUnsyncedNotes()
        } else {
          personalNoteRepository.getPendingPushNotes()
        }
        for (note in notePushCandidates) {
          val res = userRepository.upsertPersonalNote(
            userId = currentUserId,
            noteId = note.localId,
            title = note.title,
            content = note.content,
            category = note.category,
            linkedFigureBinary = note.linkedFigureBinary,
            linkedReadingTitle = note.linkedReadingTitle,
            pinned = note.pinned,
          )
          if (res.isSuccess) {
            personalNoteRepository.markSynced(note.localId, currentUserId)
            syncedCount++
          }
        }

        for (deletedNote in personalNoteRepository.getPendingDeleteNotes()) {
          val delRes = userRepository.deletePersonalNote(currentUserId, deletedNote.localId)
          if (delRes.isSuccess) {
            personalNoteRepository.hardDelete(deletedNote.localId)
            syncedCount++
          }
        }

        if (syncedCount > 0 || notifyUser) {
          _lastCloudSyncMillis.value = System.currentTimeMillis()
        }
        if (notifyUser) {
          _statusMessage.value = if (syncedCount > 0) {
            "$syncedCount élément(s) synchronisé(s) sur votre compte Firestore."
          } else {
            "Tous vos tirages et notes sont déjà à jour sur Firestore."
          }
        }
      } finally {
        _isSyncingCloud.value = false
      }
    }
  }

  private suspend fun pushLocalThemeEntityToCloud(entity: SavedThemeEntity): Boolean {
    val existingCloudId = entity.cloudReadingId
    return if (!existingCloudId.isNullOrBlank()) {
      val res = userRepository.updateReadingNotes(
        userId = currentUserId,
        readingId = existingCloudId,
        title = entity.title,
        question = entity.question,
        interpretationNotes = entity.interpretationNotes,
      )
      if (res.isSuccess) {
        savedThemeRepository.markSynced(entity.id, existingCloudId)
        true
      } else {
        savedThemeRepository.markSyncStatus(entity.id, ThemeSyncStatus.PENDING_SYNC)
        false
      }
    } else {
      val res = userRepository.saveReadingFromLocalData(
        userId = currentUserId,
        title = entity.title,
        question = entity.question,
        questionHouse = entity.questionHouse,
        taskinName = entity.taskinName,
        castingMethod = entity.castingMethod,
        mothersBinary = entity.mothersBinaryList(),
        allHousesBinary = entity.allHousesBinaryList(),
        judgeName = entity.judgeName,
        sentenceName = entity.sentenceName,
        harmonyScore = entity.harmonyScore,
        summaryVerdict = entity.compactSummary,
        interpretationNotes = entity.interpretationNotes,
      )
      val newDocId = res.getOrNull()
      if (newDocId != null) {
        savedThemeRepository.markSynced(entity.id, newDocId)
        true
      } else {
        savedThemeRepository.markSyncStatus(entity.id, ThemeSyncStatus.PENDING_SYNC)
        false
      }
    }
  }

  fun savePersonalNote(
    existingId: String?,
    title: String,
    content: String,
    category: PersonalNoteCategory,
    linkedFigureBinary: String = "",
    linkedReadingTitle: String = "",
    pinned: Boolean = false,
  ) {
    viewModelScope.launch {
      val saved = personalNoteRepository.saveOrUpdateNote(
        existingId = existingId,
        userId = currentUserId,
        title = title,
        content = content,
        category = category,
        linkedFigureBinary = linkedFigureBinary,
        linkedReadingTitle = linkedReadingTitle,
        pinned = pinned,
        markPendingIfSignedIn = true,
      )
      if (currentUserId.isNotBlank() && networkStatusMonitor.isCurrentlyOnline()) {
        val res = userRepository.upsertPersonalNote(
          userId = currentUserId,
          noteId = saved.localId,
          title = saved.title,
          content = saved.content,
          category = saved.category,
          linkedFigureBinary = saved.linkedFigureBinary,
          linkedReadingTitle = saved.linkedReadingTitle,
          pinned = saved.pinned,
        )
        if (res.isSuccess) {
          personalNoteRepository.markSynced(saved.localId, currentUserId)
          _lastCloudSyncMillis.value = System.currentTimeMillis()
          _statusMessage.value = "Note « ${saved.title} » enregistrée et synchronisée sur Firestore."
        } else {
          _statusMessage.value = "Note enregistrée localement (synchronisation Cloud en attente)."
        }
      } else {
        _statusMessage.value = if (currentUserId.isNotBlank()) {
          "Note enregistrée hors ligne (synchronisation automatique dès reconnexion)."
        } else {
          "Note enregistrée en local dans Room."
        }
      }
    }
  }

  fun togglePersonalNotePin(localId: String) {
    viewModelScope.launch {
      val updated = personalNoteRepository.togglePinned(localId, currentUserId.isNotBlank()) ?: return@launch
      if (currentUserId.isNotBlank() && networkStatusMonitor.isCurrentlyOnline()) {
        val res = userRepository.upsertPersonalNote(
          userId = currentUserId,
          noteId = updated.localId,
          title = updated.title,
          content = updated.content,
          category = updated.category,
          linkedFigureBinary = updated.linkedFigureBinary,
          linkedReadingTitle = updated.linkedReadingTitle,
          pinned = updated.pinned,
        )
        if (res.isSuccess) {
          personalNoteRepository.markSynced(updated.localId, currentUserId)
          _lastCloudSyncMillis.value = System.currentTimeMillis()
        }
      }
    }
  }

  fun deletePersonalNote(localId: String) {
    viewModelScope.launch {
      val needsRemoteDelete = personalNoteRepository.markDeleted(localId, currentUserId.isNotBlank())
      if (needsRemoteDelete && currentUserId.isNotBlank() && networkStatusMonitor.isCurrentlyOnline()) {
        val res = userRepository.deletePersonalNote(currentUserId, localId)
        if (res.isSuccess) {
          personalNoteRepository.hardDelete(localId)
          _lastCloudSyncMillis.value = System.currentTimeMillis()
        }
      }
      _statusMessage.value = "Note supprimée."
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
      _activeNotesDraft.value = StructuredReadingNotes.parse(doc.interpretationNotes)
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
      val entity = savedThemeRepository.getById(themeId)
      val cloudId = entity?.cloudReadingId
      if (cloudId != null) {
        if (currentUserId.isNotBlank() && networkStatusMonitor.isCurrentlyOnline()) {
          val res = userRepository.updateReadingNotes(
            userId = currentUserId,
            readingId = cloudId,
            title = entity.title,
            question = entity.question,
            interpretationNotes = entity.interpretationNotes,
          )
          if (res.isSuccess) {
            savedThemeRepository.markSynced(themeId, cloudId)
            _lastCloudSyncMillis.value = System.currentTimeMillis()
            _statusMessage.value = "Thème renommé et synchronisé sur Firestore."
          } else {
            savedThemeRepository.markSyncStatus(themeId, ThemeSyncStatus.PENDING_SYNC)
            _statusMessage.value = "Thème renommé localement (synchro en attente)."
          }
        } else {
          savedThemeRepository.markSyncStatus(themeId, ThemeSyncStatus.PENDING_SYNC)
          _statusMessage.value = "Thème renommé localement (sera synchronisé en ligne)."
        }
      } else {
        _statusMessage.value = "Thème renommé en « $trimmed »."
      }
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
      _activeNotesDraft.value = StructuredReadingNotes.parse(entity.interpretationNotes)
    }
  }

  fun exportActiveThemePdf(context: Context, uri: Uri, themeTitle: String = "") {
    val chart = _activeChart.value ?: return
    val interp = _activeInterpretation.value ?: return
    dispatchSavePdf(
      context = context,
      uri = uri,
      title = resolveActivePdfTitle(themeTitle, interp),
      chart = chart,
      interp = interp,
      ts = System.currentTimeMillis(),
      notes = _activeNotesDraft.value.toFormattedString(),
      msg = "PDF exporté avec succès.",
    )
  }

  fun shareActiveThemePdf(context: Context, themeTitle: String = "") {
    val chart = _activeChart.value ?: return
    val interp = _activeInterpretation.value ?: return
    dispatchSharePdf(
      context = context,
      title = resolveActivePdfTitle(themeTitle, interp),
      chart = chart,
      interp = interp,
      ts = System.currentTimeMillis(),
      notes = _activeNotesDraft.value.toFormattedString(),
    )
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
    if (currentUserId.isBlank()) {
      _statusMessage.value = "Mode hors ligne : connectez-vous pour enregistrer votre XP en ligne."
      return
    }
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
    if (currentUserId.isBlank()) {
      _statusMessage.value = "Mode hors ligne : examen réussi localement (connectez-vous pour synchroniser le rang)."
      return
    }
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

  private data class BaseCacheMetrics(
    val figuresCount: Int,
    val ritualsCount: Int,
    val localThemesCount: Int,
    val cachedCloudCount: Int,
    val personalNotesCount: Int,
    val syncedThemesCount: Int,
    val unsyncedThemesCount: Int,
  )

  private companion object {
    const val TAG = "GeomancyVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
