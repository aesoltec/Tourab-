package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.CachedReadingRepository
import com.example.data.local.GeomancyCatalogRepository
import com.example.data.local.GeomancyPdfExporter
import com.example.data.local.GeomancyRoomDatabase
import com.example.data.local.NetworkStatusMonitor
import com.example.data.local.PersonalNoteRepository
import com.example.data.local.RitualGuideRepository
import com.example.data.local.SavedThemeEntity
import com.example.data.local.SavedThemeRepository
import com.example.data.remote.SavedReadingDoc
import com.example.data.remote.UserGeomancyRepository
import com.example.data.remote.authStateFlow
import com.example.data.remote.signOutUser
import com.example.domain.GeomancyFigure
import com.example.ui.GeomancyViewModel
import com.example.ui.components.MysticTopHeaderBar
import com.example.ui.screens.AcademyScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CastingStudioScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.JournalTabIndex
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LibraryTabIndex
import com.example.ui.screens.ShaklaStudioScreen
import com.example.ui.theme.GeomancieTheme
import com.example.ui.theme.ThemePreferences
import android.content.Intent
import com.example.widget.DailyFigureWidgetProvider
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  private var launchDailyFigureBinary by mutableStateOf<String?>(null)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    launchDailyFigureBinary = intent?.getStringExtra(DailyFigureWidgetProvider.EXTRA_DAILY_FIGURE_BINARY)
    enableEdgeToEdge()
    setContent {
      val context = LocalContext.current
      var isDarkMysticTheme by remember { mutableStateOf(ThemePreferences.isDarkMysticTheme(context)) }
      GeomancieTheme(darkTheme = isDarkMysticTheme) {
        AppNavigation(
          isDarkMysticTheme = isDarkMysticTheme,
          requestedDailyFigureBinary = launchDailyFigureBinary,
          onConsumeDailyFigureBinary = { launchDailyFigureBinary = null },
          onToggleTheme = {
            val next = !isDarkMysticTheme
            isDarkMysticTheme = next
            ThemePreferences.setDarkMysticTheme(context, next)
          },
        )
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    val binary = intent.getStringExtra(DailyFigureWidgetProvider.EXTRA_DAILY_FIGURE_BINARY)
    if (!binary.isNullOrBlank()) {
      launchDailyFigureBinary = binary
    }
  }
}

private enum class GeomancyTab(
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val tag: String,
) {
  ACADEMY("Académie", Icons.Filled.School, Icons.Outlined.School, "nav_academy"),
  STUDIO("Tirage", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_studio"),
  SHAKLA("Shaklas", Icons.Filled.Calculate, Icons.Outlined.Calculate, "nav_shakla"),
  FIGURES("Biblio", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_figures"),
  JOURNAL("Journal", Icons.Filled.Book, Icons.Outlined.Book, "nav_journal"),
}

@Composable
fun AppNavigation(
  isDarkMysticTheme: Boolean,
  requestedDailyFigureBinary: String? = null,
  onConsumeDailyFigureBinary: () -> Unit = {},
  onToggleTheme: () -> Unit,
) {
  val auth = remember { Firebase.auth }
  val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
  val user = currentUser
  var offlineGuestMode by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(user?.uid) {
    if (user != null) {
      offlineGuestMode = false
    }
  }

  if (user == null && !offlineGuestMode) {
    AuthScreen(
      onAuthSuccess = { offlineGuestMode = false },
      onContinueOffline = { offlineGuestMode = true },
    )
  } else {
    val activeUid = user?.uid ?: ""
    val activeName = user?.displayName ?: if (user == null) "Hors ligne (Cache Room)" else "Apprenti"
    key(activeUid.ifBlank { "offline_guest" }) {
      AuthenticatedGeomancyShell(
        currentUserId = activeUid,
        displayName = activeName,
        isDarkMysticTheme = isDarkMysticTheme,
        requestedDailyFigureBinary = requestedDailyFigureBinary,
        onConsumeDailyFigureBinary = onConsumeDailyFigureBinary,
        onExitOfflineGuest = { offlineGuestMode = false },
        onToggleTheme = onToggleTheme,
      )
    }
  }
}

@Composable
private fun AuthenticatedGeomancyShell(
  currentUserId: String,
  displayName: String,
  isDarkMysticTheme: Boolean,
  requestedDailyFigureBinary: String?,
  onConsumeDailyFigureBinary: () -> Unit,
  onExitOfflineGuest: () -> Unit,
  onToggleTheme: () -> Unit,
) {
  val viewModel: GeomancyViewModel = viewModel(
    key = currentUserId.ifBlank { "offline_guest" },
    factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY]) {
          "APPLICATION_KEY manquant dans CreationExtras"
        }
        val databaseId = app.getString(R.string.firestore_database_id)
        val firestore = FirebaseFirestore.getInstance(databaseId)
        val roomDb = GeomancyRoomDatabase.getInstance(app.applicationContext)
        val catalogRepo = GeomancyCatalogRepository(app.applicationContext, roomDb.geomancyDao())
        val savedThemeRepo = SavedThemeRepository(roomDb.savedThemeDao())
        val ritualGuideRepo = RitualGuideRepository(roomDb.ritualGuideDao())
        val cachedReadingRepo = CachedReadingRepository(roomDb.cachedReadingDao())
        val personalNoteRepo = PersonalNoteRepository(roomDb.personalNoteDao())
        val networkMonitor = NetworkStatusMonitor(app.applicationContext)
        val userRepo = UserGeomancyRepository(firestore)
        GeomancyViewModel(
          catalogRepository = catalogRepo,
          savedThemeRepository = savedThemeRepo,
          ritualGuideRepository = ritualGuideRepo,
          cachedReadingRepository = cachedReadingRepo,
          personalNoteRepository = personalNoteRepo,
          networkStatusMonitor = networkMonitor,
          userRepository = userRepo,
          currentUserId = currentUserId,
          initialDisplayName = displayName,
        )
      }
    },
  )

  val figures by viewModel.figures.collectAsStateWithLifecycle()
  val houses by viewModel.houses.collectAsStateWithLifecycle()
  val ritualProfiles by viewModel.ritualProfiles.collectAsStateWithLifecycle()
  val ceremonialStages by viewModel.ceremonialStages.collectAsStateWithLifecycle()
  val offlineCacheStatus by viewModel.offlineCacheStatus.collectAsStateWithLifecycle()
  val progressState by viewModel.userProgress.collectAsStateWithLifecycle()
  val readingsState by viewModel.savedReadings.collectAsStateWithLifecycle()
  val localSavedThemes by viewModel.localSavedThemes.collectAsStateWithLifecycle()
  val personalNotes by viewModel.personalNotes.collectAsStateWithLifecycle()
  val activeChart by viewModel.activeChart.collectAsStateWithLifecycle()
  val activeInterpretation by viewModel.activeInterpretation.collectAsStateWithLifecycle()
  val activeTaskin by viewModel.activeTaskin.collectAsStateWithLifecycle()
  val activeThemeName by viewModel.activeThemeName.collectAsStateWithLifecycle()
  val activeNotesDraft by viewModel.activeNotesDraft.collectAsStateWithLifecycle()
  val rawJsonSchema by viewModel.rawJsonSchema.collectAsStateWithLifecycle()
  val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
  val isSavingReading by viewModel.isSavingReading.collectAsStateWithLifecycle()
  val isExportingPdf by viewModel.isExportingPdf.collectAsStateWithLifecycle()

  var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
  var requestedLibrarySubTab by rememberSaveable { mutableIntStateOf(0) }
  var requestedJournalSubTab by rememberSaveable { mutableIntStateOf(0) }
  var pendingInspectFigureBinary by rememberSaveable { mutableStateOf<String?>(null) }
  var pendingLocalPdfEntity by remember { mutableStateOf<SavedThemeEntity?>(null) }
  var pendingCloudPdfDoc by remember { mutableStateOf<SavedReadingDoc?>(null) }
  var pendingShaklaPdfArgs by remember { mutableStateOf<ShaklaPdfPendingArgs?>(null) }
  val snackbarHostState = remember { SnackbarHostState() }
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  LaunchedEffect(requestedDailyFigureBinary) {
    if (!requestedDailyFigureBinary.isNullOrBlank()) {
      pendingInspectFigureBinary = requestedDailyFigureBinary
      requestedLibrarySubTab = LibraryTabIndex.FIGURES
      selectedTabIndex = GeomancyTab.FIGURES.ordinal
      onConsumeDailyFigureBinary()
    }
  }
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val figuresByBinary = remember(figures) { figures.associateBy { it.binaryCode } }

  val activePdfLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/pdf"),
  ) { uri ->
    if (uri != null) {
      viewModel.exportActiveThemePdf(context, uri, activeThemeName)
    }
  }

  val savedLocalPdfLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/pdf"),
  ) { uri ->
    val entity = pendingLocalPdfEntity
    pendingLocalPdfEntity = null
    if (uri != null && entity != null) {
      viewModel.exportLocalThemePdf(context, uri, entity)
    }
  }

  val cloudPdfLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/pdf"),
  ) { uri ->
    val doc = pendingCloudPdfDoc
    pendingCloudPdfDoc = null
    if (uri != null && doc != null) {
      viewModel.exportCloudReadingPdf(context, uri, doc)
    }
  }

  val shaklaPdfLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/pdf"),
  ) { uri ->
    val args = pendingShaklaPdfArgs
    pendingShaklaPdfArgs = null
    if (uri != null && args != null) {
      viewModel.exportShaklaMothersPdf(context, uri, args.mothers, args.title, args.question, args.questionHouse)
    }
  }

  LaunchedEffect(statusMessage) {
    val msg = statusMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    viewModel.clearStatusMessage()
  }

  if (selectedTabIndex != 0) {
    BackHandler { selectedTabIndex = 0 }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 680.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        MysticTopHeaderBar(
          isDarkMysticTheme = isDarkMysticTheme,
          isOnline = offlineCacheStatus.isOnline,
          isOfflineGuest = offlineCacheStatus.isOfflineGuestSession,
          onOpenCorrespondences = {
            requestedLibrarySubTab = LibraryTabIndex.CORRESPONDENCES
            selectedTabIndex = GeomancyTab.FIGURES.ordinal
          },
          onOpenSynastry = {
            requestedJournalSubTab = JournalTabIndex.SYNASTRY
            selectedTabIndex = GeomancyTab.JOURNAL.ordinal
          },
          onOpenStatistics = {
            requestedJournalSubTab = JournalTabIndex.STATS
            selectedTabIndex = GeomancyTab.JOURNAL.ordinal
          },
          onToggleTheme = onToggleTheme,
        )
      },
      bottomBar = {
        if (!useRail) {
          NavigationBar {
            GeomancyTab.entries.forEachIndexed { idx, tab ->
              val selected = selectedTabIndex == idx
              NavigationBarItem(
                selected = selected,
                onClick = { selectedTabIndex = idx },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag(tab.tag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useRail) {
          NavigationRail {
            GeomancyTab.entries.forEachIndexed { idx, tab ->
              val selected = selectedTabIndex == idx
              NavigationRailItem(
                selected = selected,
                onClick = { selectedTabIndex = idx },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag(tab.tag),
              )
            }
          }
        }

        when (GeomancyTab.entries[selectedTabIndex]) {
          GeomancyTab.ACADEMY -> AcademyScreen(
            progressState = progressState,
            figures = figures,
            onCompleteModule = viewModel::completeModule,
            onPassQuiz = viewModel::passRankQuiz,
            onOpenStudio = { selectedTabIndex = GeomancyTab.STUDIO.ordinal },
            onOpenGlossary = {
              requestedLibrarySubTab = LibraryTabIndex.GLOSSARY
              selectedTabIndex = GeomancyTab.FIGURES.ordinal
            },
            onOpenAudioPronunciation = {
              requestedLibrarySubTab = LibraryTabIndex.AUDIO
              selectedTabIndex = GeomancyTab.FIGURES.ordinal
            },
            onOpenRituals = {
              requestedLibrarySubTab = LibraryTabIndex.RITUALS
              selectedTabIndex = GeomancyTab.FIGURES.ordinal
            },
            onInspectDailyFigure = { binary ->
              pendingInspectFigureBinary = binary
              requestedLibrarySubTab = LibraryTabIndex.FIGURES
              selectedTabIndex = GeomancyTab.FIGURES.ordinal
            },
            onCastMothersInStudio = { mothers ->
              viewModel.castFromMothers(
                mothers = mothers,
                question = "Tirage tracé sur le sable (4 Mères)",
                questionHouse = 1,
              )
              selectedTabIndex = GeomancyTab.STUDIO.ordinal
            },
            onShowMessage = { msg ->
              scope.launch { snackbarHostState.showSnackbar(msg) }
            },
          )

          GeomancyTab.STUDIO -> CastingStudioScreen(
            figures = figures,
            houses = houses,
            activeChart = activeChart,
            activeInterpretation = activeInterpretation,
            activeTaskin = activeTaskin,
            activeThemeName = activeThemeName,
            activeNotesDraft = activeNotesDraft,
            isSaving = isSavingReading,
            isExportingPdf = isExportingPdf,
            onSelectTaskin = viewModel::selectTaskin,
            onUpdateNotesDraft = viewModel::updateActiveNotesDraft,
            onClearNotesDraft = viewModel::clearActiveNotesDraft,
            onCastQuick = viewModel::castQuickTheme,
            onCastSandTap = viewModel::castFromTapMatrix,
            onCastManual = { mothers, q, house -> viewModel.castFromMothers(mothers, q, house) },
            onCastTahlif = viewModel::castTahlifFromAwtad,
            onCastInqilab = viewModel::castInqilabChart,
            onCastFourEssences = viewModel::castFourEssencesChart,
            onCastBulughSecondary = viewModel::castBulughSecondaryChart,
            onSaveWithDestination = viewModel::saveActiveThemeWithDestination,
            onExportPdf = { suggestedName -> activePdfLauncher.launch(suggestedName) },
            onSharePdf = { viewModel.shareActiveThemePdf(context, activeThemeName) },
            onOpenRitualsGuide = {
              requestedLibrarySubTab = LibraryTabIndex.RITUALS
              selectedTabIndex = GeomancyTab.FIGURES.ordinal
            },
          )

          GeomancyTab.SHAKLA -> ShaklaStudioScreen(
            figures = figures,
            houses = houses,
            activeChart = activeChart,
            onApplyMothersToStudio = { mothers ->
              viewModel.castFromMothers(
                mothers = mothers,
                question = activeInterpretation?.question ?: "Calcul Shakla (Mères → Filles → F)",
                questionHouse = activeInterpretation?.questionHouse ?: 15,
              )
              selectedTabIndex = GeomancyTab.STUDIO.ordinal
            },
            onSaveShaklaTheme = viewModel::saveShaklaMothersWithNotes,
            onExportShaklaPdf = { mothers, title, question, qHouse ->
              pendingShaklaPdfArgs = ShaklaPdfPendingArgs(mothers, title, question, qHouse)
              shaklaPdfLauncher.launch(GeomancyPdfExporter.suggestedPdfFileName(title))
            },
            onShareShaklaPdf = { mothers, title, question, qHouse ->
              viewModel.shareShaklaMothersPdf(context, mothers, title, question, qHouse)
            },
          )

          GeomancyTab.FIGURES -> LibraryScreen(
            figures = figures,
            houses = houses,
            rituals = ritualProfiles,
            ceremonialStages = ceremonialStages,
            isOffline = !offlineCacheStatus.isOnline || offlineCacheStatus.isOfflineGuestSession,
            rawJsonSchema = rawJsonSchema,
            activeChart = activeChart,
            requestedSubTab = requestedLibrarySubTab,
            onSubTabConsumed = { requestedLibrarySubTab = 0 },
            requestedFigureBinary = pendingInspectFigureBinary,
            onFigureBinaryConsumed = { pendingInspectFigureBinary = null },
            onNotifyMessage = { msg ->
              scope.launch { snackbarHostState.showSnackbar(msg) }
            },
          )

          GeomancyTab.JOURNAL -> JournalScreen(
            progressState = progressState,
            readingsState = readingsState,
            localThemes = localSavedThemes,
            personalNotes = personalNotes,
            figures = figures,
            houses = houses,
            figuresByBinary = figuresByBinary,
            offlineCacheStatus = offlineCacheStatus,
            activeChart = activeChart,
            activeThemeName = activeThemeName,
            requestedSubTab = requestedJournalSubTab,
            onSubTabConsumed = { requestedJournalSubTab = 0 },
            onOpenReading = { doc ->
              viewModel.reopenSavedReading(doc)
              selectedTabIndex = GeomancyTab.STUDIO.ordinal
            },
            onUpdateReadingNotes = viewModel::updateCloudReadingNotes,
            onExportCloudReadingPdf = { doc ->
              pendingCloudPdfDoc = doc
              cloudPdfLauncher.launch(GeomancyPdfExporter.suggestedPdfFileName(doc.title.ifBlank { doc.question }))
            },
            onShareCloudReadingPdf = { doc -> viewModel.shareCloudReadingPdf(context, doc) },
            onDeleteReading = viewModel::deleteSavedReading,
            onOpenLocalTheme = { entity ->
              viewModel.reopenLocalTheme(entity)
              selectedTabIndex = GeomancyTab.STUDIO.ordinal
            },
            onRenameLocalTheme = viewModel::renameLocalTheme,
            onUpdateLocalThemeNotes = viewModel::updateLocalThemeNotes,
            onSyncLocalTheme = viewModel::syncSingleLocalThemeToCloud,
            onSyncAllToCloud = { viewModel.syncAllPendingToCloud(includeLocalOnly = true) },
            onDeleteLocalTheme = viewModel::deleteLocalTheme,
            onExportLocalThemePdf = { entity ->
              pendingLocalPdfEntity = entity
              savedLocalPdfLauncher.launch(GeomancyPdfExporter.suggestedPdfFileName(entity.title))
            },
            onShareLocalThemePdf = { entity -> viewModel.shareLocalThemePdf(context, entity) },
            onSavePersonalNote = viewModel::savePersonalNote,
            onTogglePersonalNotePin = viewModel::togglePersonalNotePin,
            onDeletePersonalNote = viewModel::deletePersonalNote,
            onOpenCastingStudio = { selectedTabIndex = GeomancyTab.STUDIO.ordinal },
            onRequestSignIn = onExitOfflineGuest,
            onSignOut = {
              if (currentUserId.isBlank()) {
                onExitOfflineGuest()
              } else {
                signOutUser(credentialManager = credentialManager, scope = scope)
              }
            },
          )
        }
      }
    }
  }
}

private data class ShaklaPdfPendingArgs(
  val mothers: List<GeomancyFigure>,
  val title: String,
  val question: String,
  val questionHouse: Int,
)
