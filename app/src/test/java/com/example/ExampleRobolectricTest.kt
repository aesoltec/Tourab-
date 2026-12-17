package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.GeomancyPdfExporter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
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

  @Test
  fun `theme preferences default to dark mystic gold and persist toggle`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertTrue(com.example.ui.theme.ThemePreferences.isDarkMysticTheme(context))
    com.example.ui.theme.ThemePreferences.setDarkMysticTheme(context, false)
    assertEquals(false, com.example.ui.theme.ThemePreferences.isDarkMysticTheme(context))
    com.example.ui.theme.ThemePreferences.setDarkMysticTheme(context, true)
    assertTrue(com.example.ui.theme.ThemePreferences.isDarkMysticTheme(context))
  }

  @Test
  fun `daily figure oracle selects cycles and builds home widget remote views`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val cal = java.util.Calendar.getInstance().apply {
      set(2026, java.util.Calendar.DECEMBER, 17)
    }

    val initial = com.example.domain.DailyFigureOracle.getDailyFigure(context, cal)
    assertEquals(false, initial.isCustomSelection)
    assertTrue(initial.quickMeaning.isNotBlank())
    assertTrue(initial.keywordsLabel.isNotBlank())

    val cycled = com.example.domain.DailyFigureOracle.cycleNextFigureForToday(context, cal)
    assertTrue(cycled.isCustomSelection)
    assertTrue(cycled.standardFigure.binaryCode != initial.standardFigure.binaryCode)

    val persisted = com.example.domain.DailyFigureOracle.getDailyFigure(context, cal)
    assertEquals(cycled.standardFigure.binaryCode, persisted.standardFigure.binaryCode)

    val reset = com.example.domain.DailyFigureOracle.resetToCalendarFigure(context, cal)
    assertEquals(initial.standardFigure.binaryCode, reset.standardFigure.binaryCode)
    assertEquals(false, reset.isCustomSelection)

    val bitmap = com.example.widget.DailyFigureWidgetProvider.renderGeomancyGlyphBitmap(
      reset.standardFigure.rows,
    )
    assertEquals(132, bitmap.width)
    assertEquals(168, bitmap.height)

    val remoteViews = com.example.widget.DailyFigureWidgetProvider.buildRemoteViews(context, reset)
    val viewGroup = android.widget.FrameLayout(context)
    val inflated = remoteViews.apply(context, viewGroup)
    val nameText = inflated.findViewById<android.widget.TextView>(R.id.widget_figure_name).text.toString()
    val meaningText = inflated.findViewById<android.widget.TextView>(R.id.widget_figure_meaning).text.toString()
    assertEquals(reset.standardFigure.traditionalName, nameText)
    assertEquals(reset.quickMeaning, meaningText)
  }

  @Test
  fun `room offline cache stores figures rituals saved themes and cloud readings without network`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals(4, com.example.data.local.GeomancyRoomDatabase.MIGRATION_4_5.startVersion)
    assertEquals(5, com.example.data.local.GeomancyRoomDatabase.MIGRATION_4_5.endVersion)

    val db = androidx.room.Room.inMemoryDatabaseBuilder(
      context,
      com.example.data.local.GeomancyRoomDatabase::class.java,
    )
      .allowMainThreadQueries()
      .build()

    try {
      val catalogRepo = com.example.data.local.GeomancyCatalogRepository(context, db.geomancyDao())
      catalogRepo.ensureSeeded()
      val figures = catalogRepo.observeFiguresWithRoles().first()
      val houses = catalogRepo.observeHouses().first()
      assertEquals(16, figures.size)
      assertEquals(16, houses.size)
      assertTrue(figures.all { it.houseRoles.size == 12 })

      val ritualRepo = com.example.data.local.RitualGuideRepository(db.ritualGuideDao())
      ritualRepo.ensureSeeded()
      val cachedRituals = ritualRepo.allRituals.first()
      val cachedStages = ritualRepo.ceremonialStages.first()
      assertEquals(16, cachedRituals.size)
      assertEquals(4, cachedStages.size)
      assertTrue(cachedRituals.all { it.sarakaOfferings.isNotEmpty() && it.ritualSteps.isNotEmpty() })
      assertTrue(cachedStages.all { it.keyGestures.isNotEmpty() })

      val byBinary = figures.associateBy { it.binaryCode }
      val housesByNum = houses.associateBy { it.number }
      val mothers = listOf("1121", "1222", "2111", "2212").map { byBinary.getValue(it) }
      val chart = com.example.domain.GeomancyEngine.castChartFromMothers(mothers, byBinary)
      val interp = com.example.domain.GeomancyEngine.interpretChart(
        chart = chart,
        housesCatalog = housesByNum,
        figuresByBinary = byBinary,
        question = "Test cache hors ligne ?",
        questionHouse = 1,
        taskin = com.example.domain.TaskinType.WEST_AFRICAN_BAMANANKAN,
      )

      val savedThemeRepo = com.example.data.local.SavedThemeRepository(db.savedThemeDao())
      val savedId = savedThemeRepo.saveTheme(
        title = "Thème Hors Ligne",
        chart = chart,
        interpretation = interp,
        method = com.example.domain.CastingMethod.MANUAL,
        interpretationNotes = "Note conservée dans Room.",
      )
      assertTrue(savedId > 0L)
      val savedList = savedThemeRepo.allThemes.first()
      assertEquals(1, savedList.size)
      assertEquals("Thème Hors Ligne", savedList.first().title)

      val cachedReadingRepo = com.example.data.local.CachedReadingRepository(db.cachedReadingDao())
      val cloudDoc = com.example.data.remote.SavedReadingDoc(
        id = "doc_offline_1",
        userId = "user_test_1",
        title = "Tirage Synchronisé",
        question = "Voyage ?",
        questionHouse = 9L,
        taskinName = com.example.domain.TaskinType.WEST_AFRICAN_BAMANANKAN.name,
        castingMethod = com.example.domain.CastingMethod.SAND_TAP.name,
        mothersBinary = listOf("1121", "1222", "2111", "2212"),
        allHousesBinary = (1..16).map { chart.housesFigures.getValue(it).binaryCode },
        judgeName = chart.judge.traditionalName,
        sentenceName = chart.sentence.traditionalName,
        harmonyScore = interp.harmonyScore.toLong(),
        summaryVerdict = interp.verdictTitle,
        interpretationNotes = "Saraka effectué.",
        createdAt = com.google.firebase.Timestamp(java.util.Date(1_700_000_000_000L)),
        updatedAt = com.google.firebase.Timestamp(java.util.Date(1_700_000_500_000L)),
      )
      cachedReadingRepo.syncFromCloud("user_test_1", listOf(cloudDoc))
      val cachedCloudList = cachedReadingRepo.observeCachedReadings("user_test_1").first()
      assertEquals(1, cachedCloudList.size)
      assertEquals("Tirage Synchronisé", cachedCloudList.first().title)
      assertEquals(4, cachedCloudList.first().mothersBinary.size)
      assertEquals(16, cachedCloudList.first().allHousesBinary.size)
      assertEquals("Saraka effectué.", cachedCloudList.first().interpretationNotes)

      cachedReadingRepo.deleteCachedReading("doc_offline_1")
      assertTrue(cachedReadingRepo.observeCachedReadings("user_test_1").first().isEmpty())
    } finally {
      db.close()
    }
  }

  @Test
  fun `room v6 tracks saved theme cloud sync status and personal notes tombstones`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals(5, com.example.data.local.GeomancyRoomDatabase.MIGRATION_5_6.startVersion)
    assertEquals(6, com.example.data.local.GeomancyRoomDatabase.MIGRATION_5_6.endVersion)

    val db = androidx.room.Room.inMemoryDatabaseBuilder(
      context,
      com.example.data.local.GeomancyRoomDatabase::class.java,
    )
      .allowMainThreadQueries()
      .build()

    try {
      val catalogRepo = com.example.data.local.GeomancyCatalogRepository(context, db.geomancyDao())
      catalogRepo.ensureSeeded()
      val figures = catalogRepo.observeFiguresWithRoles().first()
      val houses = catalogRepo.observeHouses().first()
      val byBinary = figures.associateBy { it.binaryCode }
      val housesByNum = houses.associateBy { it.number }
      val mothers = listOf("1121", "1222", "2111", "2212").map { byBinary.getValue(it) }
      val chart = com.example.domain.GeomancyEngine.castChartFromMothers(mothers, byBinary)
      val interp = com.example.domain.GeomancyEngine.interpretChart(
        chart = chart,
        housesCatalog = housesByNum,
        figuresByBinary = byBinary,
        question = "Synchro multi-appareils ?",
        questionHouse = 10,
        taskin = com.example.domain.TaskinType.WEST_AFRICAN_BAMANANKAN,
      )

      val savedThemeRepo = com.example.data.local.SavedThemeRepository(db.savedThemeDao())
      val themeId = savedThemeRepo.saveTheme(
        title = "Thème Initial",
        chart = chart,
        interpretation = interp,
        method = com.example.domain.CastingMethod.MANUAL,
        interpretationNotes = "Note locale",
        syncStatus = com.example.data.local.ThemeSyncStatus.PENDING_SYNC,
      )
      assertEquals(1, savedThemeRepo.getPendingSyncThemes().size)

      savedThemeRepo.markSynced(themeId, "cloud_reading_99")
      assertEquals(0, savedThemeRepo.getPendingSyncThemes().size)
      val syncedTheme = savedThemeRepo.getById(themeId)!!
      assertEquals("cloud_reading_99", syncedTheme.cloudReadingId)
      assertEquals(com.example.data.local.ThemeSyncStatus.SYNCED, syncedTheme.resolvedSyncStatus())

      savedThemeRepo.updateLinkedThemeFromCloud(
        cloudReadingId = "cloud_reading_99",
        title = "Thème Mis à Jour Cloud",
        question = "Synchro multi-appareils confirmée ?",
        notes = "Note éditée sur un autre appareil",
        remoteUpdatedAtMillis = syncedTheme.updatedAtMillis + 5_000L,
      )
      val propagated = savedThemeRepo.getById(themeId)!!
      assertEquals("Thème Mis à Jour Cloud", propagated.title)
      assertEquals("Note éditée sur un autre appareil", propagated.interpretationNotes)

      val noteRepo = com.example.data.local.PersonalNoteRepository(db.personalNoteDao())
      val localNote = noteRepo.saveOrUpdateNote(
        existingId = null,
        userId = "user_sync_1",
        title = "Rêve de Lomara",
        content = "Observation spirituelle du vendredi",
        category = com.example.data.local.PersonalNoteCategory.REVE,
        linkedFigureBinary = "1121",
        linkedReadingTitle = "Thème Mis à Jour Cloud",
        pinned = false,
      )
      assertEquals(1, noteRepo.getPendingPushNotes().size)
      noteRepo.markSynced(localNote.localId, "user_sync_1")
      assertEquals(0, noteRepo.getPendingPushNotes().size)

      val toggled = noteRepo.togglePinned(localNote.localId, hasSignedInAccount = true)!!
      assertTrue(toggled.pinned)
      assertEquals(com.example.data.local.ThemeSyncStatus.PENDING_SYNC, toggled.resolvedSyncStatus())

      // Pending local note must NOT be overwritten by remote snapshot
      val remoteOther = com.example.data.remote.PersonalNoteDoc(
        id = "remote_note_2",
        userId = "user_sync_1",
        title = "Offrande Saraka",
        content = "Lait blanc donné le matin.",
        category = com.example.data.local.PersonalNoteCategory.SARAKA.name,
        pinned = false,
        createdAt = com.google.firebase.Timestamp(java.util.Date(1_700_000_000_000L)),
        updatedAt = com.google.firebase.Timestamp(java.util.Date(1_700_000_100_000L)),
      )
      val staleRemoteForLocal = com.example.data.remote.PersonalNoteDoc(
        id = localNote.localId,
        userId = "user_sync_1",
        title = "Ancien titre serveur",
        content = "Ancien contenu",
        category = com.example.data.local.PersonalNoteCategory.SPIRITUEL.name,
        pinned = false,
      )
      noteRepo.mergeFromRemote("user_sync_1", listOf(remoteOther, staleRemoteForLocal))
      val activeAfterMerge = noteRepo.activeNotes.first()
      assertEquals(2, activeAfterMerge.size)
      assertEquals("Rêve de Lomara", activeAfterMerge.first { it.localId == localNote.localId }.title)
      assertEquals("Offrande Saraka", activeAfterMerge.first { it.localId == "remote_note_2" }.title)

      // Deleting a SYNCED note creates a tombstone; deleting a synced-then-marked pending note resets properly
      noteRepo.markSynced(localNote.localId, "user_sync_1")
      val needsRemoteDelete = noteRepo.markDeleted(localNote.localId, hasSignedInAccount = true)
      assertTrue(needsRemoteDelete)
      assertEquals(1, noteRepo.getPendingDeleteNotes().size)
      assertEquals(1, noteRepo.activeNotes.first().size)

      noteRepo.hardDelete(localNote.localId)
      assertTrue(noteRepo.getPendingDeleteNotes().isEmpty())
    } finally {
      db.close()
    }
  }
}
