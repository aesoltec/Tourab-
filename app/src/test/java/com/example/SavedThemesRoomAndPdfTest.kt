package com.example

import com.example.data.local.GeomancyPdfExporter
import com.example.data.local.GeomancyRoomDatabase
import com.example.data.local.SavedThemeDao
import com.example.data.local.SavedThemeEntity
import com.example.data.local.SavedThemeRepository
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

    override fun searchThemes(query: String): Flow<List<SavedThemeEntity>> =
      items.map { list ->
        list.filter {
          it.title.contains(query, ignoreCase = true) ||
            it.question.contains(query, ignoreCase = true) ||
            it.judgeName.contains(query, ignoreCase = true)
        }.sortedByDescending { it.createdAtMillis }
      }

    override suspend fun getById(id: Long): SavedThemeEntity? =
      items.value.firstOrNull { it.id == id }

    override suspend fun insertTheme(theme: SavedThemeEntity): Long {
      val assignedId = if (theme.id == 0L) nextId++ else theme.id
      val stored = theme.copy(id = assignedId)
      items.value = items.value.filterNot { it.id == assignedId } + stored
      return assignedId
    }

    override suspend fun renameTheme(id: Long, newTitle: String) {
      items.value = items.value.map { if (it.id == id) it.copy(title = newTitle) else it }
    }

    override suspend fun updateNotes(id: Long, notes: String) {
      items.value = items.value.map { if (it.id == id) it.copy(interpretationNotes = notes) else it }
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
}
