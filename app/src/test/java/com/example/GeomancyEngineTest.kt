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
    return com.example.domain.GeomanticFigure.standardSixteen.map { std ->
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
        keywords = listOf("Test"),
        deepMeaning = "Signification ${std.traditionalName}",
        traditionalSacrifice = "Saraka ${std.traditionalName}",
        houseRoles = (1..12).associateWith { h -> "Rôle ${std.traditionalName} en M$h" },
        gender = std.gender,
        spiritRealm = std.spiritRealm,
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

  @Test
  fun geomanticFigureDefinesAll16FiguresWithElementsAndStandardNatures() {
    val all16 = com.example.domain.GeomanticFigure.standardSixteen
    assertEquals(16, all16.size)
    assertEquals(16, all16.map { it.binaryCode }.toSet().size)
    assertTrue(all16.any { it.nature == com.example.domain.GeomanticNature.FIXE })
    assertTrue(all16.any { it.nature == com.example.domain.GeomanticNature.MOBILE })
    assertTrue(all16.any { it.nature == com.example.domain.GeomanticNature.ENTRANT })
    assertTrue(all16.any { it.nature == com.example.domain.GeomanticNature.SORTANT })
    assertEquals(GeomancyElement.entries.toSet(), all16.map { it.element }.toSet())
  }

  @Test
  fun themeCalculatorDerives12FiguresFrom4MothersForComplete16Houses() {
    val calculator = com.example.domain.ThemeCalculator()
    val mothers = listOf("1121", "1222", "2111", "2212").map {
      com.example.domain.GeomanticFigure.fromBinaryCode(it)
    }
    val theme = calculator.calculateTheme(mothers)
    assertEquals(4, theme.mothers.size)
    assertEquals(4, theme.daughters.size)
    assertEquals(4, theme.nieces.size)
    assertEquals(12, theme.derivedFigures.size)
    assertEquals(16, theme.houses.size)
    // Verify M5 (1st daughter) takes first rows of mothers: 1,1,2,2 -> 1122 (Kalalaw)
    assertEquals("1122", theme.houses.getValue(5).binaryCode)
    // Verify Judge M15 always has even dot count
    assertEquals(0, theme.judge.rows.sum() % 2)
    // Verify M16 = M15 ⊕ M1
    assertEquals(
      calculator.combineFigures(theme.judge, theme.mothers.first()).binaryCode,
      theme.sentence.binaryCode,
    )
  }

  @Test
  fun taskinElementsReflectBazdahQuartetsBamanankanCycleAndBuroojSigns() {
    // Bazdah Élémentaire (Taskin 5) : M1-4 Feu, M5-8 Air (incl. Tontigui 1211), M9-12 Eau, M13-16 Terre
    assertEquals(GeomancyElement.FEU, TaskinAnalyzer.positionElementForTaskin(TaskinType.BAZDAH_DAIRAH, 1))
    assertEquals(GeomancyElement.AIR, TaskinAnalyzer.positionElementForTaskin(TaskinType.BAZDAH_DAIRAH, 8))
    assertEquals(GeomancyElement.EAU, TaskinAnalyzer.positionElementForTaskin(TaskinType.BAZDAH_DAIRAH, 12))
    assertEquals(GeomancyElement.TERRE, TaskinAnalyzer.positionElementForTaskin(TaskinType.BAZDAH_DAIRAH, 13))

    val (tontiguiBazdahElem, _) = TaskinAnalyzer.figureElementInTaskin(
      TaskinType.BAZDAH_DAIRAH,
      "1211",
      GeomancyElement.AIR,
    )
    assertEquals(GeomancyElement.AIR, tontiguiBazdahElem)

    // Bamanankan (Taskin 1) : positions cycle 1-2-3-4 (Feu, Air, Eau, Terre) while figure retains traditional element
    assertEquals(GeomancyElement.FEU, TaskinAnalyzer.positionElementForTaskin(TaskinType.WEST_AFRICAN_BAMANANKAN, 1))
    assertEquals(GeomancyElement.AIR, TaskinAnalyzer.positionElementForTaskin(TaskinType.WEST_AFRICAN_BAMANANKAN, 2))
    assertEquals(GeomancyElement.EAU, TaskinAnalyzer.positionElementForTaskin(TaskinType.WEST_AFRICAN_BAMANANKAN, 3))
    assertEquals(GeomancyElement.TERRE, TaskinAnalyzer.positionElementForTaskin(TaskinType.WEST_AFRICAN_BAMANANKAN, 4))
    val (tontiguiTradElem, tontiguiNote) = TaskinAnalyzer.figureElementInTaskin(
      TaskinType.WEST_AFRICAN_BAMANANKAN,
      "1211",
      GeomancyElement.AIR,
    )
    assertEquals(GeomancyElement.AIR, tontiguiTradElem)
    assertTrue(tontiguiNote.contains("M14"))

    // Al-Burooj (Taskin 11) : M1 Feu, M2 Air, M3 Eau, M4 Terre
    assertEquals(GeomancyElement.FEU, TaskinAnalyzer.figureElementInTaskin(TaskinType.AL_BUROOJ_ZODIAC, "1121", GeomancyElement.FEU).first)
    assertEquals(GeomancyElement.AIR, TaskinAnalyzer.figureElementInTaskin(TaskinType.AL_BUROOJ_ZODIAC, "1211", GeomancyElement.AIR).first)
    assertEquals(GeomancyElement.EAU, TaskinAnalyzer.figureElementInTaskin(TaskinType.AL_BUROOJ_ZODIAC, "2112", GeomancyElement.AIR).first)
    assertEquals(GeomancyElement.TERRE, TaskinAnalyzer.figureElementInTaskin(TaskinType.AL_BUROOJ_ZODIAC, "2212", GeomancyElement.EAU).first)
  }

  @Test
  fun shaklaGuideCoversAll16FiguresManuscriptPartitionsTransformsAndCurriculum() {
    val all16 = com.example.domain.GeomanticFigure.standardSixteen
    val profiles = all16.map { com.example.domain.ShaklaGuide.analyze(it.rows) }

    // 7 Silencieuses (Samita) and 9 Parlantes (Natiqa)
    assertEquals(7, profiles.count { it.voice == com.example.domain.ShaklaVoice.SILENCIEUSE })
    assertEquals(9, profiles.count { it.voice == com.example.domain.ShaklaVoice.PARLANTE })

    // 7 Pleines & liées and 9 Vides & déliées
    assertEquals(7, profiles.count { it.container == com.example.domain.ShaklaContainer.PLEINE })
    assertEquals(9, profiles.count { it.container == com.example.domain.ShaklaContainer.VIDE })

    // 4 Symmetric figures (1111, 1221, 2112, 2222)
    assertEquals(setOf("1111", "1221", "2112", "2222"), profiles.filter { it.isSymmetric }.map { it.standardFigure.binaryCode }.toSet())

    // Binomial weights: C(4,0)=1 at 4 pts, C(4,1)=4 at 5 pts, C(4,2)=6 at 6 pts, C(4,3)=4 at 7 pts, C(4,4)=1 at 8 pts
    assertEquals(1, profiles.count { it.dotCount == 4 })
    assertEquals(4, profiles.count { it.dotCount == 5 })
    assertEquals(6, profiles.count { it.dotCount == 6 })
    assertEquals(4, profiles.count { it.dotCount == 7 })
    assertEquals(1, profiles.count { it.dotCount == 8 })

    // Temperament groups
    assertEquals("Ouverte et active", com.example.domain.ShaklaGuide.analyzeBinary("1121").temperamentTitle)
    assertEquals("Éclairée et posée", com.example.domain.ShaklaGuide.analyzeBinary("1222").temperamentTitle)
    assertEquals("Intérieure et agitée", com.example.domain.ShaklaGuide.analyzeBinary("2111").temperamentTitle)
    assertEquals("Fermée et calme", com.example.domain.ShaklaGuide.analyzeBinary("2212").temperamentTitle)

    // Transforms on Tariki (1111) and mirror/opposite on Adama (1222)
    val tariki = com.example.domain.ShaklaGuide.analyzeBinary("1111")
    assertEquals("2111", tariki.nazarBinary)
    assertEquals("1211", tariki.nutqBinary)
    assertEquals("1121", tariki.ittisalBinary)
    assertEquals("1112", tariki.infisalBinary)
    assertEquals("2222", tariki.oppositeBinary)

    val adama = com.example.domain.ShaklaGuide.analyzeBinary("1222")
    assertEquals("2221", adama.mirrorBinary)
    assertEquals("2111", adama.oppositeBinary)

    // Foundations, chart influence rules & all 16 Shaklas
    assertEquals(16, com.example.domain.ShaklaGuide.TOTAL_SHAKLAS)
    assertEquals(8, com.example.domain.ShaklaGuide.foundationSections.size)
    assertTrue(com.example.domain.ShaklaGuide.foundationSections.all { it.shortAnswer.isNotBlank() && it.details.isNotEmpty() })
    assertEquals(7, com.example.domain.ShaklaGuide.chartInfluenceRules.size)
    assertTrue(com.example.domain.ShaklaGuide.chartInfluenceRules.all { it.rule.isNotBlank() && it.concreteExample.isNotBlank() })
    val catalogProfiles = com.example.domain.ShaklaGuide.allSixteenProfiles()
    assertEquals(16, catalogProfiles.size)
    assertTrue(catalogProfiles.all { it.chartInfluenceSummary.isNotBlank() && it.recommendedTaskinUse.isNotBlank() })

    // Curriculum & Quiz
    assertEquals(9, com.example.domain.ShaklaGuide.chapters.size)
    assertTrue(com.example.domain.ShaklaGuide.chapters.all { it.keyTakeaways.isNotEmpty() && it.exampleBinary.length == 4 })
    assertEquals(10, com.example.domain.ShaklaGuide.quizQuestions.size)
    assertTrue(com.example.domain.ShaklaGuide.quizQuestions.all { it.correctIndex in it.options.indices })
  }

  @Test
  fun elementFilterReturnsAll16WhenNullAndExactPartitionsPerElement() {
    val all16Figures = com.example.domain.GeomanticFigure.standardSixteen.map { std ->
      com.example.domain.GeomancyFigure(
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
        keywords = listOf("Test"),
        deepMeaning = "Signification ${std.traditionalName}",
        traditionalSacrifice = "Saraka ${std.traditionalName}",
      )
    }

    assertEquals(16, TaskinAnalyzer.filterFiguresByElement(all16Figures, TaskinType.WEST_AFRICAN_BAMANANKAN, null).size)

    // In Bazdah 360°, each element contains exactly 4 figures
    GeomancyElement.entries.forEach { elem ->
      assertEquals(
        "Bazdah 360° should yield 4 figures for ${elem.label}",
        4,
        TaskinAnalyzer.filterFiguresByElement(all16Figures, TaskinType.BAZDAH_DAIRAH, elem).size,
      )
    }

    // In standard West African Bamanankan, total across the 4 elements equals 16
    val totalStandardFiltered = GeomancyElement.entries.sumOf { elem ->
      TaskinAnalyzer.filterFiguresByElement(all16Figures, TaskinType.WEST_AFRICAN_BAMANANKAN, elem).size
    }
    assertEquals(16, totalStandardFiltered)
  }

  @Test
  fun canonicalBalancedPartitionsMatchSacredTradition() {
    val all16 = com.example.domain.GeomanticFigure.standardSixteen
    assertEquals(16, all16.size)

    // 1. Exact 4 Figures per Element (4 × 4 = 16)
    assertEquals(4, all16.count { it.element == GeomancyElement.FEU })
    assertEquals(4, all16.count { it.element == GeomancyElement.AIR })
    assertEquals(4, all16.count { it.element == GeomancyElement.EAU })
    assertEquals(4, all16.count { it.element == GeomancyElement.TERRE })

    assertEquals(setOf("1121", "1212", "1122", "1112"), all16.filter { it.element == GeomancyElement.FEU }.map { it.binaryCode }.toSet())
    assertEquals(setOf("1222", "2112", "1211", "2121"), all16.filter { it.element == GeomancyElement.AIR }.map { it.binaryCode }.toSet())
    assertEquals(setOf("2212", "1111", "2122", "2222"), all16.filter { it.element == GeomancyElement.EAU }.map { it.binaryCode }.toSet())
    assertEquals(setOf("2111", "2221", "1221", "2211"), all16.filter { it.element == GeomancyElement.TERRE }.map { it.binaryCode }.toSet())

    // 2. Exact 4 Figures per Nature (4 × 4 = 16)
    assertEquals(4, all16.count { it.nature == com.example.domain.GeomanticNature.MOBILE })
    assertEquals(4, all16.count { it.nature == com.example.domain.GeomanticNature.FIXE })
    assertEquals(4, all16.count { it.nature == com.example.domain.GeomanticNature.ENTRANT })
    assertEquals(4, all16.count { it.nature == com.example.domain.GeomanticNature.SORTANT })

    assertEquals(setOf("1121", "1111", "1221", "1211"), all16.filter { it.nature == com.example.domain.GeomanticNature.MOBILE }.map { it.binaryCode }.toSet())
    assertEquals(setOf("2212", "2122", "2112", "2222"), all16.filter { it.nature == com.example.domain.GeomanticNature.FIXE }.map { it.binaryCode }.toSet())
    assertEquals(setOf("2111", "2221", "2211", "2121"), all16.filter { it.nature == com.example.domain.GeomanticNature.ENTRANT }.map { it.binaryCode }.toSet())
    assertEquals(setOf("1222", "1212", "1122", "1112"), all16.filter { it.nature == com.example.domain.GeomanticNature.SORTANT }.map { it.binaryCode }.toSet())

    // 3. Exact 4 Maisons per Element (4 × 4 = 16)
    assertEquals(listOf(1, 5, 9, 13), (1..16).filter { TaskinAnalyzer.positionElementForTaskin(TaskinType.WEST_AFRICAN_BAMANANKAN, it) == GeomancyElement.FEU })
    assertEquals(listOf(2, 6, 10, 14), (1..16).filter { TaskinAnalyzer.positionElementForTaskin(TaskinType.WEST_AFRICAN_BAMANANKAN, it) == GeomancyElement.AIR })
    assertEquals(listOf(3, 7, 11, 15), (1..16).filter { TaskinAnalyzer.positionElementForTaskin(TaskinType.WEST_AFRICAN_BAMANANKAN, it) == GeomancyElement.EAU })
    assertEquals(listOf(4, 8, 12, 16), (1..16).filter { TaskinAnalyzer.positionElementForTaskin(TaskinType.WEST_AFRICAN_BAMANANKAN, it) == GeomancyElement.TERRE })

    // 4. Exact 8 Mâles (1xxx) & 8 Femelles (2xxx)
    assertEquals(8, all16.count { it.gender == com.example.domain.FigureGender.MALE })
    assertEquals(8, all16.count { it.gender == com.example.domain.FigureGender.FEMALE })
    assertEquals(
      setOf("1121", "1222", "1111", "1212", "1122", "1221", "1112", "1211"),
      all16.filter { it.gender == com.example.domain.FigureGender.MALE }.map { it.binaryCode }.toSet(),
    )
    assertEquals(
      setOf("2111", "2212", "2122", "2221", "2112", "2211", "2121", "2222"),
      all16.filter { it.gender == com.example.domain.FigureGender.FEMALE }.map { it.binaryCode }.toSet(),
    )
    all16.forEach { fig ->
      val expectedGender = if (fig.binaryCode.startsWith("1")) com.example.domain.FigureGender.MALE else com.example.domain.FigureGender.FEMALE
      assertEquals("Gender for ${fig.binaryCode}", expectedGender, fig.gender)
    }

    // 5. Exact 8 Humaines (somme paire : 4, 6, 8 pts) & 8 Djinns (somme impaire : 5, 7 pts)
    assertEquals(8, all16.count { it.spiritRealm == com.example.domain.FigureSpiritRealm.HUMAINE })
    assertEquals(8, all16.count { it.spiritRealm == com.example.domain.FigureSpiritRealm.DJINN })
    assertEquals(setOf("1121", "2111", "1211", "1112"), all16.filter { it.spiritRealm == com.example.domain.FigureSpiritRealm.DJINN && it.rows.sum() == 5 }.map { it.binaryCode }.toSet())
    assertEquals(setOf("1222", "2212", "2122", "2221"), all16.filter { it.spiritRealm == com.example.domain.FigureSpiritRealm.DJINN && it.rows.sum() == 7 }.map { it.binaryCode }.toSet())
    assertEquals(setOf("1111"), all16.filter { it.spiritRealm == com.example.domain.FigureSpiritRealm.HUMAINE && it.rows.sum() == 4 }.map { it.binaryCode }.toSet())
    assertEquals(setOf("1212", "1122", "1221", "2112", "2211", "2121"), all16.filter { it.spiritRealm == com.example.domain.FigureSpiritRealm.HUMAINE && it.rows.sum() == 6 }.map { it.binaryCode }.toSet())
    assertEquals(setOf("2222"), all16.filter { it.spiritRealm == com.example.domain.FigureSpiritRealm.HUMAINE && it.rows.sum() == 8 }.map { it.binaryCode }.toSet())

    all16.filter { it.spiritRealm == com.example.domain.FigureSpiritRealm.HUMAINE }.forEach { fig ->
      assertEquals("Humaine figure ${fig.binaryCode} must have even dot count", 0, fig.rows.sum() % 2)
    }
    all16.filter { it.spiritRealm == com.example.domain.FigureSpiritRealm.DJINN }.forEach { fig ->
      assertEquals("Djinn figure ${fig.binaryCode} must have odd dot count", 1, fig.rows.sum() % 2)
    }

    // 6. Mizan report tracks these counts properly
    val figures = buildAll16Figures()
    val byBinary = figures.associateBy { it.binaryCode }
    val mothers = listOf("1121", "1222", "2111", "2212").map { byBinary.getValue(it) }
    val chart = GeomancyEngine.castChartFromMothers(mothers, byBinary)
    val mizan = GeomancyEngine.computeMizan(chart)
    assertEquals(16, chart.housesFigures.size)
    assertEquals(16, mizan.maleCount + mizan.femaleCount)
    assertEquals(16, mizan.humanCount + mizan.djinnCount)
  }

  @Test
  fun shaklaSynthesisEngineProvesCascadeTheoremAndComputesAllClassicalShaklasAndPortraits() {
    val figures = buildAll16Figures()
    val byBinary = figures.associateBy { it.binaryCode }
    val allPortraits = com.example.domain.ShaklaPortraitsCatalog.allSixteen()
    assertEquals(16, allPortraits.size)
    assertTrue(allPortraits.all {
      it.personAppearance.isNotBlank() &&
        it.personCharacterAndRole.isNotBlank() &&
        it.objectFormAndMaterial.isNotBlank() &&
        it.naturePlaceDirection.isNotBlank()
    })

    val distinctPortraitsObserved = mutableSetOf<String>()
    repeat(15) {
      val mothers = GeomancyEngine.generateRandomMothers(figures)
      val chart = GeomancyEngine.castChartFromMothers(mothers, byBinary)
      val fourEssences = GeomancyEngine.computeFourEssences(chart, byBinary)
      val syn = com.example.domain.ShaklaSynthesisEngine.compute(chart, byBinary, fourEssences)

      // Algebraic theorem: M1⊕..⊕M15 = Moussa (2222) and full 16-house cascade == row parity == M16
      assertEquals("2222", syn.sum15Check.binaryCode)
      assertEquals(chart.sentence.binaryCode, syn.cascadeFinal16.binaryCode)
      assertEquals(chart.sentence.binaryCode, syn.rowParity16Figure.binaryCode)
      assertEquals(4, syn.rowDotTotals16.size)
      assertEquals(4, syn.openDotCounts15.size)
      assertEquals(4, syn.openDotCounts16.size)

      // Afrad ⊕ Azwaj == M16
      assertEquals(
        chart.sentence.binaryCode,
        GeomancyEngine.copulate(syn.afrad, syn.azwaj, byBinary).binaryCode,
      )

      // Sub-chart mothers are valid 4-element lists
      assertEquals(4, syn.inqilabQuartet.size)
      assertEquals(4, syn.bulughSecondaryMothers.size)

      distinctPortraitsObserved += syn.dominantOpenElementPortrait.binaryCode
      distinctPortraitsObserved += syn.awtad.binaryCode
      distinctPortraitsObserved += syn.aqibatAlRaml.binaryCode
      distinctPortraitsObserved += syn.silsilaMothersDiag.binaryCode
    }
    assertTrue("Classical syntheses must produce varied figures across charts", distinctPortraitsObserved.size >= 5)
  }

  @Test
  fun manbaHouseElementsAndVerificationPanelMatchBookRules() {
    val audit = com.example.domain.ManbaHouseElements.auditAll16Houses()
    assertTrue(audit.isStrictlyBalanced)
    assertTrue(audit.matchesBamanankanCycle)
    assertEquals(16, audit.totalHouses)
    assertEquals(listOf(1, 5, 9, 13), audit.fireHouses)
    assertEquals(listOf(2, 6, 10, 14), audit.airHouses)
    assertEquals(listOf(3, 7, 11, 15), audit.waterHouses)
    assertEquals(listOf(4, 8, 12, 16), audit.earthHouses)
    assertEquals(8, audit.lightDayCount)
    assertEquals(8, audit.heavyNightCount)
    assertEquals(8, audit.maleOddCount)
    assertEquals(8, audit.femaleEvenCount)

    val figures = buildAll16Figures()
    val byBinary = figures.associateBy { it.binaryCode }

    // Fire figure (Djanfa Almami 1121) in M1 (Fire) -> Nar fi Nar (IDENTICAL)
    val fireCheck = com.example.domain.ManbaHouseElements.verifyFigureInHouse(1, byBinary.getValue("1121"))
    assertEquals(com.example.domain.ElementalMatchLevel.IDENTICAL, fireCheck.matchLevel)
    assertTrue(fireCheck.arabicInteractionTag.contains("Nār"))

    // Djinn figure (5 pts odd) in M15 -> rejected by M15 parity guard; Humaine figure (6 pts even) -> accepted
    val djinnM15 = com.example.domain.ManbaHouseElements.verifyFigureInHouse(15, byBinary.getValue("1121"))
    assertTrue(!djinnM15.isM15Valid)
    val humanM15 = com.example.domain.ManbaHouseElements.verifyFigureInHouse(15, byBinary.getValue("2222"))
    assertTrue(humanM15.isM15Valid)

    // Full chart audit & Daughters -> Final Figure (F) consistency
    val mothers = listOf("1121", "1222", "2111", "2212").map { byBinary.getValue(it) }
    val chart = GeomancyEngine.castChartFromMothers(mothers, byBinary)
    val chartAudit = com.example.domain.ManbaHouseElements.verifyChartCompatibility(chart)
    assertEquals(16, chartAudit.checks.size)
    assertTrue(chartAudit.isM15Valid)
    assertEquals("1122", chart.daughters[0].binaryCode)
    assertEquals(chart.sentence.binaryCode, com.example.domain.ShaklaSynthesisEngine.compute(chart, byBinary, GeomancyEngine.computeFourEssences(chart, byBinary)).cascadeFinal16.binaryCode)
  }

  @Test
  fun westAfricanGlossaryCoversCoreTermsAndSearchFiltering() {
    val terms = com.example.domain.GeomancyGlossary.terms
    assertTrue("Glossary should include at least 20 traditional terms", terms.size >= 20)
    assertEquals("Glossary term IDs must be unique", terms.size, terms.map { it.id }.toSet().size)
    assertEquals(
      "Every glossary category must have entries",
      com.example.domain.GlossaryCategory.entries.toSet(),
      terms.map { it.category }.toSet(),
    )

    val validCodes = buildAll16Figures().map { it.binaryCode }.toSet()
    terms.forEach { term ->
      assertTrue(term.term.isNotBlank() && term.shortDefinition.isNotBlank() && term.detailedExplanation.isNotBlank())
      term.relatedFigureBinary?.let { code ->
        assertTrue("Invalid related figure binary code $code on ${term.id}", code in validCodes)
      }
    }

    assertTrue(com.example.domain.GeomancyGlossary.searchAndFilter("Tars", null).any { it.id == "tars" })
    assertTrue(com.example.domain.GeomancyGlossary.searchAndFilter("N'Toro", null).any { it.id == "ntoro" })
    assertTrue(com.example.domain.GeomancyGlossary.searchAndFilter("Mères", null).any { it.id == "meres" })
    assertTrue(com.example.domain.GeomancyGlossary.searchAndFilter("Témoins", null).any { it.id == "temoins" })
    assertTrue(com.example.domain.GeomancyGlossary.searchAndFilter("Saraka", com.example.domain.GlossaryCategory.RITES_SAGESSE).any { it.id == "saraka" })
  }

  @Test
  fun beginnerGuidedCurriculumAnd16FigureQuizEngineCoverAll16Figures() {
    val steps = com.example.domain.BeginnerGuidedCurriculum.steps
    assertEquals(5, steps.size)
    val all16Codes = com.example.domain.GeomanticFigure.standardSixteen.map { it.binaryCode }.toSet()
    steps.forEachIndexed { idx, step ->
      assertEquals(idx + 1, step.stepNumber)
      assertTrue(step.practiceTargetBinary in all16Codes)
      assertTrue(step.checkCorrectIndex in step.checkOptions.indices)
      assertTrue(step.exampleBinaries.all { it in all16Codes })
    }

    // Live row builder resolution across all 16 figures
    val catalog = buildAll16Figures()
    com.example.domain.GeomanticFigure.standardSixteen.forEach { std ->
      val (resolvedStd, resolvedCat) = com.example.domain.BeginnerGuidedCurriculum.resolveFigureFromRows(std.rows, catalog)
      assertEquals(std.binaryCode, resolvedStd.binaryCode)
      assertEquals(std.binaryCode, resolvedCat?.binaryCode)
      assertTrue(com.example.domain.FigureRecognitionQuizEngine.verifyTactileBuild(std.rows, std.binaryCode))
    }

    // Every quiz mode with count 16 covers all 16 unique figures with valid choices
    com.example.domain.FigureQuizMode.entries.forEach { mode ->
      val questions = com.example.domain.FigureRecognitionQuizEngine.generateRound(
        mode = mode,
        questionCount = 16,
        figuresCatalog = catalog,
        seed = 42L + mode.ordinal,
      )
      assertEquals(16, questions.size)
      assertEquals("Mode $mode must test all 16 unique figures", all16Codes, questions.map { it.targetBinary }.toSet())
      questions.forEach { q ->
        if (q.mode == com.example.domain.FigureQuizMode.TRACE_TACTILE) {
          assertTrue(q.options.isEmpty())
          assertTrue(com.example.domain.FigureRecognitionQuizEngine.verifyTactileBuild(q.rows, q.targetBinary))
        } else {
          assertEquals(4, q.options.size)
          assertTrue(q.correctIndex in 0..3)
          if (q.mode != com.example.domain.FigureQuizMode.ATTRIBUTES_M15) {
            assertEquals("Options for ${q.id} should be 4 distinct figures", 4, q.options.map { it.binaryCode }.toSet().size)
            assertEquals(q.targetBinary, q.options[q.correctIndex].binaryCode)
          }
        }
      }
    }
  }

  @Test
  fun sakiraEngineComputesMajeurePairsMoyenneGroupsAndCustomSelectionsFromCorpusRules() {
    val figures = buildAll16Figures()
    val byBinary = figures.associateBy { it.binaryCode }

    // Corpus pp. 582-583: exact 10 eligible + 6 ineligible houses partitioning 1..16
    assertEquals(10, com.example.domain.SakiraEngine.ELIGIBLE_HOUSES.size)
    assertEquals(6, com.example.domain.SakiraEngine.INELIGIBLE_HOUSES.size)
    assertEquals((1..16).toSet(), (com.example.domain.SakiraEngine.ELIGIBLE_HOUSES + com.example.domain.SakiraEngine.INELIGIBLE_HOUSES).toSet())
    assertEquals(setOf(1, 3, 7, 8, 9, 10, 11, 12, 14, 15), com.example.domain.SakiraEngine.ELIGIBLE_HOUSES.toSet())
    assertEquals(setOf(2, 4, 5, 6, 13, 16), com.example.domain.SakiraEngine.INELIGIBLE_HOUSES.toSet())

    val mothers = listOf("1121", "1222", "2111", "2212").map { byBinary.getValue(it) }
    val chart = GeomancyEngine.castChartFromMothers(mothers, byBinary)
    val report = com.example.domain.SakiraEngine.compute(chart, byBinary)

    // Sakira Majeure: 5 disjoint pairs covering all 10 eligible houses
    assertEquals(5, report.majorPairs.size)
    val pairedHouses = report.majorPairs.flatMap { listOf(it.firstHouse, it.secondHouse) }.toSet()
    assertEquals(com.example.domain.SakiraEngine.ELIGIBLE_HOUSES.toSet(), pairedHouses)

    // Resulting Sakira Majeure sign must match sequential copulation of all 5 pair figures
    val expectedMajSign = report.majorPairs.drop(1).fold(report.majorPairs.first().resultFigure) { acc, pair ->
      GeomancyEngine.copulate(acc, pair.resultFigure, byBinary)
    }
    assertEquals(expectedMajSign.binaryCode, report.sakiraMajeureSign.binaryCode)
    assertTrue(report.prescribedSarakaMajeure.isNotBlank())

    // Katina pointer must land inside the 10 eligible houses
    assertTrue(report.katinaPointerHouse in com.example.domain.SakiraEngine.ELIGIBLE_HOUSES)
    assertTrue(report.oddPointsAcrossTenHouses > 0)

    // Sakira Moyenne: 3 quaternary groups starting with Foroba Sakira {11, 15, 3, 7}
    assertEquals(3, report.moyenneGroups.size)
    assertEquals(listOf(11, 15, 3, 7), report.moyenneGroups[0].houses)
    assertEquals(listOf(1, 12, 8, 9), report.moyenneGroups[1].houses)
    assertEquals(listOf(8, 10, 12, 14), report.moyenneGroups[2].houses)
    report.moyenneGroups.forEach { grp ->
      val expectedGrpFig = GeomancyEngine.copulate(grp.pairA.resultFigure, grp.pairB.resultFigure, byBinary)
      assertEquals(expectedGrpFig.binaryCode, grp.groupFigure.binaryCode)
      assertTrue(grp.prescribedSaraka.isNotBlank())
    }

    // Custom selection: accepts 2 or 4 unique eligible houses, rejects ineligible or wrong counts
    val pairCustom = com.example.domain.SakiraEngine.computeCustomSelection(listOf(11, 15), chart, byBinary)
    assertEquals(report.majorPairs[0].resultFigure.binaryCode, pairCustom?.resultFigure?.binaryCode)

    val quartetCustom = com.example.domain.SakiraEngine.computeCustomSelection(listOf(11, 15, 3, 7), chart, byBinary)
    assertEquals(report.moyenneGroups[0].groupFigure.binaryCode, quartetCustom?.resultFigure?.binaryCode)

    assertEquals(null, com.example.domain.SakiraEngine.computeCustomSelection(listOf(2, 4), chart, byBinary))
    assertEquals(null, com.example.domain.SakiraEngine.computeCustomSelection(listOf(1, 3, 7), chart, byBinary))
  }

  @Test
  fun synastryEngineComputesUnionChartMatchesAndCombinedElements() {
    val figures = buildAll16Figures()
    val byBinary = figures.associateBy { it.binaryCode }
    val mothersA = listOf("1121", "1222", "2111", "2212").map { byBinary.getValue(it) }
    val mothersB = listOf("1222", "2211", "2112", "1111").map { byBinary.getValue(it) }

    val report = com.example.domain.GeomancySynastryEngine.compareThemes(
      titleA = "Consultant A",
      mothersA = mothersA,
      titleB = "Consultant B",
      mothersB = mothersB,
      figuresByBinary = byBinary,
      focus = com.example.domain.SynastryFocus.UNION_COUPLE,
    )

    assertEquals(16, report.houseComparisons.size)
    assertEquals(5, report.pillarComparisons.size)
    assertEquals(32, report.combinedElementCounts.values.sum())
    assertTrue(report.compatibilityScore in 18..98)
    // U1 must equal A_M1 XOR B_M1
    assertEquals(
      GeomancyEngine.copulate(mothersA[0], mothersB[0], byBinary).binaryCode,
      report.unionChart.mothers[0].binaryCode,
    )

    // Identical themes must yield 16 exact house matches and Moussa (2222) across all U1..U16
    val selfReport = com.example.domain.GeomancySynastryEngine.compareThemes(
      titleA = "Miroir A",
      mothersA = mothersA,
      titleB = "Miroir A",
      mothersB = mothersA,
      figuresByBinary = byBinary,
    )
    assertEquals((1..16).toList(), selfReport.exactHouseMatches)
    assertTrue(selfReport.unionChart.mothers.all { it.binaryCode == "2222" })
  }

  @Test
  fun figurePronunciationCatalogCoversAll16FiguresInBambaraWolofAndArabic() {
    val expectedCodes = com.example.domain.GeomanticFigure.standardSixteen.map { it.binaryCode }.toSet()
    val profiles = com.example.domain.FigurePronunciationCatalog.allProfiles
    assertEquals(16, profiles.size)
    assertEquals(expectedCodes, profiles.map { it.binaryCode }.toSet())

    profiles.forEach { profile ->
      com.example.domain.PronunciationLanguage.entries.forEach { lang ->
        val entry = com.example.domain.FigurePronunciationCatalog.entryFor(profile.binaryCode, lang)
        assertTrue(entry != null)
        assertTrue(entry!!.nativeTitle.isNotBlank())
        assertTrue(entry.phoneticGuide.isNotBlank())
        assertTrue(entry.syllables.isNotEmpty())
        assertTrue(entry.ttsNativeScript.isNotBlank())
        assertTrue(entry.ttsPhoneticFallback.isNotBlank())
        assertTrue(entry.culturalNote.isNotBlank())
      }
    }
  }

  @Test
  fun ritualCatalogCoversAll16FiguresCeremonialStagesFilteringAndChartRecommendations() {
    val stages = com.example.domain.GeomancyRitualCatalog.ceremonialProtocol
    assertEquals(4, stages.size)
    assertTrue(stages.all { it.title.isNotBlank() && it.keyGestures.isNotEmpty() })

    val expectedCodes = com.example.domain.GeomanticFigure.standardSixteen.map { it.binaryCode }.toSet()
    val rituals = com.example.domain.GeomancyRitualCatalog.allRituals
    assertEquals(16, rituals.size)
    assertEquals(expectedCodes, rituals.map { it.binaryCode }.toSet())
    assertEquals(
      com.example.domain.RitualIntentCategory.entries.toSet(),
      rituals.map { it.category }.toSet(),
    )

    rituals.forEach { ritual ->
      assertTrue(ritual.ritualTitle.isNotBlank())
      assertTrue(ritual.sacredDayAndHour.isNotBlank())
      assertTrue(ritual.ritualDirectionAndColor.isNotBlank())
      assertTrue(ritual.aromaticsAndElements.isNotBlank())
      assertTrue(ritual.sarakaOfferings.isNotEmpty())
      assertTrue(ritual.ritualSteps.size >= 3)
      assertTrue(ritual.invocationTitle.isNotBlank())
      assertTrue(ritual.traditionalFormula.isNotBlank())
      assertTrue(ritual.propitiatoryInvocation.isNotBlank())
      assertTrue(ritual.cautionAndWisdom.isNotBlank())
      assertEquals(ritual, com.example.domain.GeomancyRitualCatalog.forBinary(ritual.binaryCode))
    }

    val colaResults = com.example.domain.GeomancyRitualCatalog.searchAndFilter("cola", null)
    assertTrue(colaResults.any { it.binaryCode == "1121" })
    val protectionResults = com.example.domain.GeomancyRitualCatalog.searchAndFilter(
      "",
      com.example.domain.RitualIntentCategory.PROTECTION_APAISEMENT,
    )
    assertTrue(protectionResults.all { it.category == com.example.domain.RitualIntentCategory.PROTECTION_APAISEMENT })
    assertTrue(protectionResults.isNotEmpty())

    val figures = buildAll16Figures()
    val byBinary = figures.associateBy { it.binaryCode }
    val mothers = listOf("1121", "1222", "2111", "2212").map { byBinary.getValue(it) }
    val chart = GeomancyEngine.castChartFromMothers(mothers, byBinary)
    val recs = com.example.domain.GeomancyRitualCatalog.recommendedForChart(chart)
    assertTrue(recs.isNotEmpty())
    assertEquals(recs.map { it.ritual.binaryCode }.toSet().size, recs.size)
  }
}
