package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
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
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.GeomancyCatalogRepository
import com.example.data.local.GeomancyPdfExporter
import com.example.data.local.GeomancyRoomDatabase
import com.example.data.local.SavedThemeEntity
import com.example.data.local.SavedThemeRepository
import com.example.data.remote.UserGeomancyRepository
import com.example.data.remote.authStateFlow
import com.example.data.remote.signOutUser
import com.example.ui.GeomancyViewModel
import com.example.ui.screens.AcademyScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CastingStudioScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.theme.GeomancieTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      GeomancieTheme {
        AppNavigation()
      }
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
  FIGURES("Bibliothèque", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_figures"),
  JOURNAL("Journal", Icons.Filled.Book, Icons.Outlined.Book, "nav_journal"),
}

@Composable
fun AppNavigation() {
  val auth = remember { Firebase.auth }
  val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
  val user = currentUser

  if (user == null) {
    AuthScreen(onAuthSuccess = {})
  } else {
    key(user.uid) {
      AuthenticatedGeomancyShell(
        currentUserId = user.uid,
        displayName = user.displayName ?: "Apprenti",
      )
    }
  }
}

@Composable
private fun AuthenticatedGeomancyShell(
  currentUserId: String,
  displayName: String,
) {
  val viewModel: GeomancyViewModel = viewModel(
    key = currentUserId,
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
        val userRepo = UserGeomancyRepository(firestore)
        GeomancyViewModel(
          catalogRepository = catalogRepo,
          savedThemeRepository = savedThemeRepo,
          userRepository = userRepo,
          currentUserId = currentUserId,
          initialDisplayName = displayName,
        )
      }
    },
  )

  val figures by viewModel.figures.collectAsStateWithLifecycle()
  val houses by viewModel.houses.collectAsStateWithLifecycle()
  val progressState by viewModel.userProgress.collectAsStateWithLifecycle()
  val readingsState by viewModel.savedReadings.collectAsStateWithLifecycle()
  val localSavedThemes by viewModel.localSavedThemes.collectAsStateWithLifecycle()
  val activeChart by viewModel.activeChart.collectAsStateWithLifecycle()
  val activeInterpretation by viewModel.activeInterpretation.collectAsStateWithLifecycle()
  val activeTaskin by viewModel.activeTaskin.collectAsStateWithLifecycle()
  val activeThemeName by viewModel.activeThemeName.collectAsStateWithLifecycle()
  val rawJsonSchema by viewModel.rawJsonSchema.collectAsStateWithLifecycle()
  val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
  val isSavingReading by viewModel.isSavingReading.collectAsStateWithLifecycle()
  val isExportingPdf by viewModel.isExportingPdf.collectAsStateWithLifecycle()

  var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
  var pendingLocalPdfEntity by remember { mutableStateOf<SavedThemeEntity?>(null) }
  val snackbarHostState = remember { SnackbarHostState() }
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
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
                label = { Text(tab.label) },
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
                label = { Text(tab.label) },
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
          )

          GeomancyTab.STUDIO -> CastingStudioScreen(
            figures = figures,
            houses = houses,
            activeChart = activeChart,
            activeInterpretation = activeInterpretation,
            activeTaskin = activeTaskin,
            activeThemeName = activeThemeName,
            isSaving = isSavingReading,
            isExportingPdf = isExportingPdf,
            onSelectTaskin = viewModel::selectTaskin,
            onCastQuick = viewModel::castQuickTheme,
            onCastSandTap = viewModel::castFromTapMatrix,
            onCastManual = { mothers, q, house -> viewModel.castFromMothers(mothers, q, house) },
            onCastTahlif = viewModel::castTahlifFromAwtad,
            onCastInqilab = viewModel::castInqilabChart,
            onCastFourEssences = viewModel::castFourEssencesChart,
            onCastBulughSecondary = viewModel::castBulughSecondaryChart,
            onSaveReading = viewModel::saveActiveReading,
            onSaveLocalTheme = viewModel::saveActiveThemeLocally,
            onExportPdf = { suggestedName -> activePdfLauncher.launch(suggestedName) },
          )

          GeomancyTab.FIGURES -> LibraryScreen(
            figures = figures,
            houses = houses,
            rawJsonSchema = rawJsonSchema,
          )

          GeomancyTab.JOURNAL -> JournalScreen(
            progressState = progressState,
            readingsState = readingsState,
            localThemes = localSavedThemes,
            figuresByBinary = figuresByBinary,
            onOpenReading = { doc ->
              viewModel.reopenSavedReading(doc)
              selectedTabIndex = GeomancyTab.STUDIO.ordinal
            },
            onDeleteReading = viewModel::deleteSavedReading,
            onOpenLocalTheme = { entity ->
              viewModel.reopenLocalTheme(entity)
              selectedTabIndex = GeomancyTab.STUDIO.ordinal
            },
            onRenameLocalTheme = viewModel::renameLocalTheme,
            onDeleteLocalTheme = viewModel::deleteLocalTheme,
            onExportLocalThemePdf = { entity ->
              pendingLocalPdfEntity = entity
              savedLocalPdfLauncher.launch(GeomancyPdfExporter.suggestedPdfFileName(entity.title))
            },
            onOpenCastingStudio = { selectedTabIndex = GeomancyTab.STUDIO.ordinal },
            onSignOut = {
              signOutUser(credentialManager = credentialManager, scope = scope)
            },
          )
        }
      }
    }
  }
}
