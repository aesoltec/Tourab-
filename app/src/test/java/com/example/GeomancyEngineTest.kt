package com.example

import com.example.domain.AcademyCurriculum
import com.example.domain.AcademicRank
import com.example.domain.FigureNature
import com.example.domain.GeomancyElement
import com.example.domain.GeomancyEngine
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyHouse
import com.example.domain.TaskinAnalyzer
import com.example.domain.TaskinType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeomancyEngineTest {

  private fun buildAll16Figures(): List<GeomancyFigure> {
    val codes = listOf(
      "1121" to "Youssouf",
      "1222" to "Adama",
      "2111" to "Malejou",
      "2212" to "Albayada",
      "1111" to "Tariki",
      "1212" to "Ngansa",
      "2122" to "Lomara",
      "2221" to "Mankoussi",
      "1122" to "Kalalaw",
      "1221" to "Mansa Solomani",
      "2112" to "Badra Aliou",
      "2211" to "Nounkoro",
      "1112" to "Loussine",
      "1211" to "Tontigui",
      "2121" to "Mori Zoumana",
      "2222" to "Moussa",
    )
    return codes.mapIndexed { idx, (code, name) ->
      GeomancyFigure(
        id = idx + 1,
        restingHouse = idx + 1,
        traditionalName = name,
        bamanankanAliases = name,
        classicalName = name,
        binaryCode = code,
        rows = code.map { if (it == '1') 1 else 2 },
        element = GeomancyElement.entries[idx % 4],
        polarity = if (idx % 2 == 0) "Entrante" else "Sortante",
        nature = FigureNature.FAVORABLE,
        direction = "Est",
        planet = "Soleil",
        symbolColor = "Or",
        keywords = listOf("Test"),
        deepMeaning = "Signification $name",
        traditionalSacrifice = "Saraka $name",
        houseRoles = (1..12).associateWith { h -> "Rôle $name en M$h" },
      )
    }
  }

  @Test
  fun allTwelveTaskinsContainAll16UniqueBinaryFiguresAndCompleteDocumentation() {
    val expectedCodes = buildAll16Figures().map { it.binaryCode }.toSet()
    assertEquals(16, expectedCodes.size)
    assertEquals(TaskinType.TOTAL_TRADITIONAL_TASKINS, TaskinType.entries.size)
    assertEquals(12, TaskinType.entries.size)
    TaskinType.entries.forEachIndexed { index, taskin ->
      assertEquals(index + 1, taskin.number)
      assertTrue(taskin.context.isNotBlank())
      assertTrue(taskin.method.isNotBlank())
      assertTrue(taskin.procedures.size >= 4)
      assertTrue(taskin.purpose.isNotBlank())
      assertEquals("Taskin ${taskin.name} should have 16 positions", 16, taskin.orderedBinaryCodes.size)
      assertEquals("Taskin ${taskin.name} should cover all 16 unique codes", expectedCodes, taskin.orderedBinaryCodes.toSet())
    }
  }

  @Test
  fun manuscriptFormulasMatchTaskinPositionsAndTriangularMudda() {
    buildAll16Figures().forEach { fig ->
      assertEquals(
        "Bazdah 2-7-4-8 must match West African Bamanankan resting house for ${fig.binaryCode}",
        TaskinAnalyzer.computeBazdahRank(fig.rows),
        TaskinType.WEST_AFRICAN_BAMANANKAN.restingHouseOf(fig.binaryCode),
      )
      assertEquals(
        "Abdah 1-2-4-8 must match ABDAH_HISABI_JAWZ rank for ${fig.binaryCode}",
        TaskinAnalyzer.computeAbdahRank(fig.rows),
        TaskinType.ABDAH_HISABI_JAWZ.restingHouseOf(fig.binaryCode),
      )
      assertEquals(
        "Ayqa'gh 1-10-100-1000 must match AYQAGH_MARATIB rank for ${fig.binaryCode}",
        TaskinAnalyzer.computeAyqaghRank(fig.rows),
        TaskinType.AYQAGH_MARATIB.restingHouseOf(fig.binaryCode),
      )
    }
    assertEquals(1, TaskinAnalyzer.triangularMudda(1))
    assertEquals(55, TaskinAnalyzer.triangularMudda(10))
    assertEquals(136, TaskinAnalyzer.triangularMudda(16))
  }

  @Test
  fun curriculumHas21ModulesAnd21QuizQuestionsAcrossAll7Ranks() {
    assertEquals(21, AcademyCurriculum.modules.size)
    AcademicRank.entries.forEach { rank ->
      assertEquals("Rank ${rank.name} must have 3 lessons", 3, AcademyCurriculum.modulesForRank(rank).size)
      assertEquals("Rank ${rank.name} must have 3 quiz questions", 3, AcademyCurriculum.quizzesByRank[rank]?.size)
    }
  }

  @Test
  fun judgeAlwaysHasEvenPointSumMizanBatinSidqNazarAndWayOfPointAcrossAllTaskins() {
    val figures = buildAll16Figures()
    val byBinary = figures.associateBy { it.binaryCode }
    val houses = (1..12).associateWith { h ->
      GeomancyHouse(h, "Maison $h", "Domaine $h", GeomancyElement.TERRE, "Desc $h")
    }

    TaskinType.entries.forEach { taskin ->
      repeat(5) {
        val mothers = GeomancyEngine.generateRandomMothers(figures)
        val chart = GeomancyEngine.castChartFromMothers(mothers, byBinary)
        assertEquals(16, chart.housesFigures.size)

        val mizan = GeomancyEngine.computeMizan(chart)
        assertTrue("Judge M15 dot sum must be even, was ${mizan.judgePoints}", mizan.isParityValid)

        val way = GeomancyEngine.computeWayOfPoint(chart)
        assertTrue(way.sourceMotherHouse in 1..8)
        assertEquals(4, way.tracedPath.size)

        val interp = GeomancyEngine.interpretChart(
          chart = chart,
          housesCatalog = houses,
          figuresByBinary = byBinary,
          question = "Test de thème",
          questionHouse = 10,
          taskin = taskin,
        )
        assertTrue(interp.harmonyScore in 12..98)
        assertEquals(taskin, interp.taskinUsed)
        assertEquals(16, interp.batinHouses.size)
        assertTrue(interp.sidqReport.summary.isNotBlank())
        assertTrue(interp.muddaEstimation.contains("Awtad"))
        assertTrue(interp.compactSummary.isNotBlank())
        assertTrue(interp.aspectAndAffinityNote.contains("Carré"))
      }
    }
  }

  @Test
  fun inqilabAlwaysYieldsJamaaInJudge() {
    val figures = buildAll16Figures()
    val byBinary = figures.associateBy { it.binaryCode }
    repeat(10) {
      val baseChart = GeomancyEngine.castChartFromMothers(GeomancyEngine.generateRandomMothers(figures), byBinary)
      val inqilabMothers = (1..4).map { i ->
        GeomancyEngine.copulate(baseChart.housesFigures.getValue(i), baseChart.housesFigures.getValue(i + 4), byBinary)
      }
      val inqilabChart = GeomancyEngine.castChartFromMothers(inqilabMothers, byBinary)
      assertEquals("2222", inqilabChart.judge.binaryCode)
    }
  }

  @Test
  fun elementalAffinityDetectsFriendshipAndEnmity() {
    val (fireAirTitle, _) = TaskinAnalyzer.elementalRelationship(GeomancyElement.FEU, GeomancyElement.AIR)
    assertTrue(fireAirTitle.startsWith("Amitié"))
    val (fireWaterTitle, _) = TaskinAnalyzer.elementalRelationship(GeomancyElement.FEU, GeomancyElement.EAU)
    assertTrue(fireWaterTitle.startsWith("Inimitié"))
  }
}
