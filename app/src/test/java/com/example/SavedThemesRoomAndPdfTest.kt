package com.example

import com.example.data.local.GeomancyPdfExporter
import com.example.data.local.GeomancyRoomDatabase
import com.example.data.local.SavedThemeDao
import com.example.data.local.SavedThemeEntity
import com.example.data.local.SavedThemeRepository
import com.example.data.local.ThemeSyncStatus
import com.example.domain.CastingMethod
import com.example.domain.FigureNature
import com.example.domain.GeomancyElement
import com.example.domain.GeomancyEngine
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyHouse
import com.example.domain.GeomanticFigure
import com.example.domain.TaskinType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SavedThemesRoomAndPdfTest {

  private class InMemorySavedThemeDao : SavedThemeDao {
    private val items = MutableStateFlow<List<SavedThemeEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAllThemes(): Flow<List<SavedThemeEntity>> =
      items.map { list -> list.sortedByDescending { it.createdAtMillis } }

    override suspend fun getAllThemesOnce(): List<SavedThemeEntity> =
      items.value.sortedByDescending { it.createdAtMillis }

    override fun observePendingSyncCount(): Flow<Int> =
      items.map { list -> list.count { it.syncStatus == ThemeSyncStatus.PENDING_SYNC.name } }

    override suspend fun getPendingSyncThemes(): List<SavedThemeEntity> =
      items.value.filter { it.syncStatus == ThemeSyncStatus.PENDING_SYNC.name }.sortedBy { it.createdAtMillis }

    override fun searchThemes(query: String): Flow<List<SavedThemeEntity>> =
      items.map { list ->
        list.filter {
          it.title.contains(query, ignoreCase = true) ||
            it.question.contains(query, ignoreCase = true) ||
            it.judgeName.contains(query, ignoreCase = true) ||
            it.interpretationNotes.contains(query, ignoreCase = true)
        }.sortedByDescending { it.createdAtMillis }
      }

    override suspend fun getById(id: Long): SavedThemeEntity? =
      items.value.firstOrNull { it.id == id }

    override suspend fun getByCloudReadingId(cloudId: String): SavedThemeEntity? =
      items.value.firstOrNull { it.cloudReadingId == cloudId }

    override suspend fun insertTheme(theme: SavedThemeEntity): Long {
      val assignedId = if (theme.id == 0L) nextId++ else theme.id
      val stored = theme.copy(id = assignedId)
      items.value = items.value.filterNot { it.id == assignedId } + stored
      return assignedId
    }

    override suspend fun renameTheme(id: Long, newTitle: String, updatedAtMillis: Long) {
      items.value = items.value.map {
        if (it.id == id) it.copy(title = newTitle, updatedAtMillis = updatedAtMillis) else it
      }
    }

    override suspend fun updateNotes(id: Long, notes: String, updatedAtMillis: Long) {
      items.value = items.value.map {
        if (it.id == id) it.copy(interpretationNotes = notes, updatedAtMillis = updatedAtMillis) else it
      }
    }

    override suspend fun markSynced(id: Long, cloudId: String, updatedAtMillis: Long) {
      items.value = items.value.map {
        if (it.id == id) it.copy(
          cloudReadingId = cloudId,
          syncStatus = ThemeSyncStatus.SYNCED.name,
          updatedAtMillis = updatedAtMillis,
        ) else it
      }
    }

    override suspend fun updateSyncStatus(id: Long, status: String, updatedAtMillis: Long) {
      items.value = items.value.map {
        if (it.id == id) it.copy(syncStatus = status, updatedAtMillis = updatedAtMillis) else it
      }
    }

    override suspend fun updateFromCloud(
      id: Long,
      title: String,
      question: String,
      notes: String,
      updatedAtMillis: Long,
    ) {
      items.value = items.value.map {
        if (it.id == id) it.copy(
          title = title,
          question = question,
          interpretationNotes = notes,
          syncStatus = ThemeSyncStatus.SYNCED.name,
          updatedAtMillis = updatedAtMillis,
        ) else it
      }
    }

    override suspend fun deleteById(id: Long) {
      items.value = items.value.filterNot { it.id == id }
    }
  }

  private lateinit var repository: SavedThemeRepository

  private fun buildCatalogFigures(): List<GeomancyFigure> =
    GeomanticFigure.standardSixteen.map { std ->
      GeomancyFigure(
        id = std.id,
        restingHouse = std.restingHouse,
        traditionalName = std.traditionalName,
        bamanankanAliases = std.traditionalName,
        classicalName = std.classicalName,
        binaryCode = std.binaryCode,
        rows = std.rows,
        element = std.element,
        polarity = std.nature.label,
        nature = FigureNature.FAVORABLE,
        direction = "Est",
        planet = "Soleil",
        symbolColor = "Or",
        keywords = listOf("Clarté"),
        deepMeaning = "Signification ${std.traditionalName}",
        traditionalSacrifice = "Saraka ${std.traditionalName}",
        houseRoles = (1..12).associateWith { h -> "Rôle ${std.traditionalName} en M$h" },
      )
    }

  private fun buildCatalogHouses(): Map<Int, GeomancyHouse> =
    (1..16).associateWith { h ->
      GeomancyHouse(h, "Maison $h", "Domaine $h", GeomancyElement.FEU, "Description M$h")
    }

  @Before
  fun setUp() {
    repository = SavedThemeRepository(InMemorySavedThemeDao())
  }

  @Test
  fun savedThemeRepositorySavesNamesSearchesRenamesAndDeletesGeomanticThemes() = runTest {
    val figures = buildCatalogFigures()
    val byBinary = figures.associateBy { it.binaryCode }
    val mothers = listOf("1121", "1222", "2111", "2212").map { byBinary.getValue(it) }
    val chart = GeomancyEngine.castChartFromMothers(mothers, byBinary)
    val interp = GeomancyEngine.interpretChart(
      chart = chart,
      housesCatalog = buildCatalogHouses(),
      figuresByBinary = byBinary,
      question = "Mon commerce va-t-il décoller ?",
      questionHouse = 2,
      taskin = TaskinType.WEST_AFRICAN_BAMANANKAN,
    )

    val id = repository.saveTheme(
      title = "Boutique Décembre",
      chart = chart,
      interpretation = interp,
      method = CastingMethod.MANUAL,
      interpretationNotes = "M2 favorable, offrande de lait frais conseillée.",
    )
    assertTrue(id > 0L)

    val all = repository.allThemes.first()
    assertEquals(1, all.size)
    val saved = all.first()
    assertEquals("Boutique Décembre", saved.title)
    assertEquals(4, saved.mothersBinaryList().size)
    assertEquals(16, saved.allHousesBinaryList().size)
    assertEquals(2, saved.questionHouse)
    assertEquals(TaskinType.WEST_AFRICAN_BAMANANKAN.name, saved.taskinName)
    assertEquals("M2 favorable, offrande de lait frais conseillée.", saved.interpretationNotes)

    val searchHit = repository.searchThemes("Boutique").first()
    assertEquals(1, searchHit.size)
    assertTrue(repository.searchThemes("Inexistant").first().isEmpty())

    repository.renameTheme(saved.id, "Boutique Janvier")
    repository.updateNotes(saved.id, "Résultat confirmé après 7 jours.")
    val updated = repository.allThemes.first().first()
    assertEquals("Boutique Janvier", updated.title)
    assertEquals("Résultat confirmé après 7 jours.", updated.interpretationNotes)

    repository.deleteTheme(saved.id)
    assertTrue(repository.allThemes.first().isEmpty())
  }

  @Test
  fun pdfSuggestedFilenameAndRoomMigrationVersionConfigured() {
    val fileName = GeomancyPdfExporter.suggestedPdfFileName("Voyage d'Étude 2026!")
    assertTrue(fileName.startsWith("geomancie_voyage_d_tude_2026_"))
    assertTrue(fileName.endsWith(".pdf"))

    assertEquals(1, GeomancyRoomDatabase.MIGRATION_1_2.startVersion)
    assertEquals(2, GeomancyRoomDatabase.MIGRATION_1_2.endVersion)

    assertEquals(2, GeomancyRoomDatabase.MIGRATION_2_3.startVersion)
    assertEquals(3, GeomancyRoomDatabase.MIGRATION_2_3.endVersion)

    assertEquals(3, GeomancyRoomDatabase.MIGRATION_3_4.startVersion)
    assertEquals(4, GeomancyRoomDatabase.MIGRATION_3_4.endVersion)

    assertEquals(5, GeomancyRoomDatabase.MIGRATION_5_6.startVersion)
    assertEquals(6, GeomancyRoomDatabase.MIGRATION_5_6.endVersion)

    val figures = buildCatalogFigures()
    val houses = buildCatalogHouses().values.toList()
    val cloudDoc = com.example.data.remote.SavedReadingDoc(
      id = "cloud_1",
      title = "Consultation Cloud",
      question = "Projet d'alliance ?",
      questionHouse = 7L,
      taskinName = TaskinType.WEST_AFRICAN_BAMANANKAN.name,
      mothersBinary = listOf("1121", "1222", "2111", "2212"),
    )
    val rebuilt = com.example.data.local.buildThemePairFromCloudReading(cloudDoc, figures, houses)
    assertTrue(rebuilt != null)
    assertEquals(16, rebuilt?.first?.housesFigures?.size)
    assertEquals(7, rebuilt?.second?.questionHouse)

    val (chart, interp) = rebuilt!!
    val summaryLines = com.example.data.local.GeomancyPdfReportData.buildPageOneSummaryLines(chart, interp)
    assertEquals(4, summaryLines.size)

    val houseRows = com.example.data.local.GeomancyPdfReportData.buildHouseDetailRows(chart, houses, 7)
    assertEquals(16, houseRows.size)
    assertEquals(1, houseRows.count { it.isTarget })
    assertTrue(houseRows[6].headerLeft.contains("★ CIBLE"))

    val sections = com.example.data.local.GeomancyPdfReportData.buildInterpretationSections(
      chart = chart,
      interpretation = interp,
      personalNotes = "Offrande blanche prévue vendredi.",
    )
    assertEquals(13, sections.size)
    assertTrue(sections.any { it.first.contains("Shaklas") })
    assertTrue(sections.any { it.first.contains("Sakira") })
    assertTrue(sections.last().second == "Offrande blanche prévue vendredi.")
  }

  @Test
  fun structuredReadingNotesRoundTripsAndKeepsLegacyPlainNotes() {
    val notes = com.example.domain.StructuredReadingNotes(
      contextTags = listOf("Prière / Méditation", "Aube / Matin"),
      castingContext = "Tirage au lever du jour avant le départ.",
      spiritualReflection = "Présence forte de Nounkoro en M15 : gratitude et constance.",
      generalNotes = "Confirmation reçue le troisième jour.",
    )
    val formatted = notes.toFormattedString()
    assertTrue(formatted.contains("[Contexte du tirage]"))
    assertTrue(formatted.contains("[Réflexions spirituelles]"))

    val parsed = com.example.domain.StructuredReadingNotes.parse(formatted)
    assertEquals(notes.contextTags, parsed.contextTags)
    assertEquals(notes.castingContext, parsed.castingContext)
    assertEquals(notes.spiritualReflection, parsed.spiritualReflection)
    assertEquals(notes.generalNotes, parsed.generalNotes)

    val legacy = com.example.domain.StructuredReadingNotes.parse("Note simple sans balises.")
    assertEquals("Note simple sans balises.", legacy.generalNotes)
    assertTrue(legacy.contextTags.isEmpty())
    assertTrue(legacy.castingContext.isEmpty())
  }

  @Test
  fun readingStatisticsEngineComputesFrequenciesAcrossLocalAndCloudSnapshots() {
    val figures = buildCatalogFigures()
    val byBinary = figures.associateBy { it.binaryCode }
    val mothersA = listOf("1121", "1222", "2111", "2212").map { byBinary.getValue(it) }
    val chartA = GeomancyEngine.castChartFromMothers(mothersA, byBinary)
    val localEntity = SavedThemeEntity(
      id = 1L,
      title = "Thème Local A",
      question = "Commerce ?",
      questionHouse = 2,
      taskinName = TaskinType.WEST_AFRICAN_BAMANANKAN.name,
      castingMethod = CastingMethod.MANUAL.name,
      mothersBinaryJoined = chartA.mothers.joinToString(",") { it.binaryCode },
      allHousesBinaryJoined = (1..16).joinToString(",") { chartA.housesFigures.getValue(it).binaryCode },
      judgeName = chartA.judge.traditionalName,
      sentenceName = chartA.sentence.traditionalName,
      harmonyScore = 80,
      verdictTitle = "Favorable",
      compactSummary = "Synthèse A",
      createdAtMillis = 1000L,
    )
    val cloudDoc = com.example.data.remote.SavedReadingDoc(
      id = "cloud_stat_1",
      title = "Thème Cloud B",
      question = "Voyage ?",
      questionHouse = 9L,
      taskinName = TaskinType.WEST_AFRICAN_BAMANANKAN.name,
      mothersBinary = listOf("2211", "1221", "2112", "2222"),
      harmonyScore = 60L,
    )

    val snapshots = com.example.domain.ReadingStatisticsEngine.snapshotsFrom(
      localThemes = listOf(localEntity),
      cloudReadings = listOf(cloudDoc),
    )
    assertEquals(2, snapshots.size)

    val allStats = com.example.domain.ReadingStatisticsEngine.compute(
      snapshots = snapshots,
      sourceFilter = com.example.domain.StatsSourceFilter.ALL,
      houseScope = com.example.domain.StatsHouseScope.ALL_16,
      figuresByBinary = byBinary,
    )
    assertEquals(2, allStats.totalReadings)
    assertEquals(1, allStats.localCount)
    assertEquals(1, allStats.cloudCount)
    assertEquals(32, allStats.totalFigureOccurrences)
    assertEquals(70, allStats.averageHarmony)
    assertEquals(80, allStats.highestHarmony)
    assertEquals(60, allStats.lowestHarmony)
    assertEquals(32, allStats.elementDistribution.sumOf { it.count })
    assertEquals(32, allStats.spiritRealmDistribution.sumOf { it.count })

    val judgeStats = com.example.domain.ReadingStatisticsEngine.compute(
      snapshots = snapshots,
      sourceFilter = com.example.domain.StatsSourceFilter.LOCAL,
      houseScope = com.example.domain.StatsHouseScope.JUDGE_M15,
      figuresByBinary = byBinary,
    )
    assertEquals(1, judgeStats.totalReadings)
    assertEquals(1, judgeStats.totalFigureOccurrences)
    assertEquals(chartA.judge.binaryCode, judgeStats.mostFrequentJudge?.binaryCode)
  }

  @Test
  fun sandExerciseEngineReducesStrokesByPairsAndResolvesFigure() {
    val red1 = com.example.domain.SandExerciseEngine.reduceStrokes(1)
    assertEquals(0, red1.pairCount)
    assertEquals(1, red1.remainderDots)

    val red2 = com.example.domain.SandExerciseEngine.reduceStrokes(2)
    assertEquals(0, red2.pairCount)
    assertEquals(2, red2.remainderDots)

    val red7 = com.example.domain.SandExerciseEngine.reduceStrokes(7)
    assertEquals(3, red7.pairCount)
    assertEquals(1, red7.remainderDots)
    assertTrue(red7.groupedRepresentation.contains("[||]"))

    val red8 = com.example.domain.SandExerciseEngine.reduceStrokes(8)
    assertEquals(3, red8.pairCount)
    assertEquals(2, red8.remainderDots)

    val byBinary = buildCatalogFigures().associateBy { it.binaryCode }
    val (std, catalog) = com.example.domain.SandExerciseEngine.resolveFigure(listOf(7, 6, 5, 8), byBinary)
    assertEquals("1212", std.binaryCode)
    assertEquals(std.binaryCode, catalog?.binaryCode)
    assertEquals(4, com.example.domain.SandExerciseEngine.motherPrompts.size)
  }

  @Test
  fun readingStatisticsTimeSeriesAggregatesWeeklyAndMonthlyFrequencies() {
    val figures = buildCatalogFigures()
    val byBinary = figures.associateBy { it.binaryCode }
    val mothersA = listOf("1121", "1222", "2111", "2212").map { byBinary.getValue(it) }
    val chartA = GeomancyEngine.castChartFromMothers(mothersA, byBinary)
    val all16A = (1..16).map { chartA.housesFigures.getValue(it).binaryCode }
    val judgeA = chartA.judge.binaryCode

    fun utcMillis(year: Int, monthZeroBased: Int, day: Int): Long =
      java.util.Calendar.getInstance(java.util.Locale.FRANCE).apply {
        set(year, monthZeroBased, day, 12, 0, 0)
        set(java.util.Calendar.MILLISECOND, 0)
      }.timeInMillis

    val octMillis = utcMillis(2026, java.util.Calendar.OCTOBER, 15)
    val novMillis = utcMillis(2026, java.util.Calendar.NOVEMBER, 18)
    val decWeek1 = utcMillis(2026, java.util.Calendar.DECEMBER, 2)
    val decWeek2 = utcMillis(2026, java.util.Calendar.DECEMBER, 16)

    val snapshots = listOf(
      com.example.domain.RecordedThemeSnapshot("s1", com.example.domain.RecordSource.LOCAL, "Oct", 70, octMillis, all16A),
      com.example.domain.RecordedThemeSnapshot("s2", com.example.domain.RecordSource.LOCAL, "Nov", 65, novMillis, all16A),
      com.example.domain.RecordedThemeSnapshot("s3", com.example.domain.RecordSource.LOCAL, "Dec1", 80, decWeek1, all16A),
      com.example.domain.RecordedThemeSnapshot("s4", com.example.domain.RecordSource.CLOUD, "Dec2a", 75, decWeek2, all16A),
      com.example.domain.RecordedThemeSnapshot("s5", com.example.domain.RecordSource.CLOUD, "Dec2b", 85, decWeek2 + 3_600_000L, all16A),
    )

    val weeklyVolume = com.example.domain.ReadingStatisticsEngine.computeTimeSeries(
      snapshots = snapshots,
      granularity = com.example.domain.TimeSeriesGranularity.WEEKLY,
      sourceFilter = com.example.domain.StatsSourceFilter.ALL,
      houseScope = com.example.domain.StatsHouseScope.ALL_16,
      targetFigureBinary = null,
      referenceNowMillis = decWeek2,
      maxBuckets = 6,
    )
    assertEquals(6, weeklyVolume.size)
    assertEquals(2, weeklyVolume.last().readingsCount)
    assertTrue(weeklyVolume.last().dominantFigure != null)

    val weeklyJudgeFreq = com.example.domain.ReadingStatisticsEngine.computeTimeSeries(
      snapshots = snapshots,
      granularity = com.example.domain.TimeSeriesGranularity.WEEKLY,
      sourceFilter = com.example.domain.StatsSourceFilter.ALL,
      houseScope = com.example.domain.StatsHouseScope.JUDGE_M15,
      targetFigureBinary = judgeA,
      referenceNowMillis = decWeek2,
      maxBuckets = 6,
    )
    assertEquals(2, weeklyJudgeFreq.last().figureOccurrences)
    assertEquals(100f, weeklyJudgeFreq.last().sharePercentage, 0.1f)

    val monthly = com.example.domain.ReadingStatisticsEngine.computeTimeSeries(
      snapshots = snapshots,
      granularity = com.example.domain.TimeSeriesGranularity.MONTHLY,
      sourceFilter = com.example.domain.StatsSourceFilter.ALL,
      houseScope = com.example.domain.StatsHouseScope.JUDGE_M15,
      targetFigureBinary = judgeA,
      referenceNowMillis = decWeek2,
      maxBuckets = 6,
    )
    assertEquals(6, monthly.size)
    val decBucket = monthly.last()
    val novBucket = monthly[monthly.size - 2]
    val octBucket = monthly[monthly.size - 3]
    assertEquals(3, decBucket.readingsCount)
    assertEquals(3, decBucket.figureOccurrences)
    assertEquals(1, novBucket.readingsCount)
    assertEquals(1, octBucket.readingsCount)
  }
}
