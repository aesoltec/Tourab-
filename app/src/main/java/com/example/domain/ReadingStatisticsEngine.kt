package com.example.domain

import com.example.data.local.SavedThemeEntity
import com.example.data.remote.SavedReadingDoc

enum class RecordSource(val label: String) {
  LOCAL("Local"),
  CLOUD("Cloud"),
}

enum class StatsSourceFilter(val label: String) {
  ALL("Tous"),
  LOCAL("Locaux Room"),
  CLOUD("Cloud Firestore"),
}

enum class StatsHouseScope(val label: String, val subtitle: String) {
  ALL_16("16 Maisons", "Toutes positions M1–M16"),
  JUDGE_M15("Juge M15", "Maison 15 uniquement"),
  MOTHERS_M1_M4("Mères M1–M4", "Les 4 Mères fondatrices"),
  SENTENCE_M16("Sentence M16", "Parole finale M16"),
  CONSULTANT_M1("Consultant M1", "Maison 1 du demandeur"),
}

data class RecordedThemeSnapshot(
  val id: String,
  val source: RecordSource,
  val title: String,
  val harmonyScore: Int,
  val createdAtMillis: Long,
  val all16BinaryCodes: List<String>,
)

data class FigureFrequencyStat(
  val binaryCode: String,
  val figure: GeomanticFigure,
  val catalogFigure: GeomancyFigure?,
  val count: Int,
  val percentage: Float,
  val judgeCount: Int,
  val motherCount: Int,
)

data class CategoryFrequencyStat<T>(
  val category: T,
  val count: Int,
  val percentage: Float,
)

data class ReadingStatisticsSummary(
  val totalReadings: Int,
  val localCount: Int,
  val cloudCount: Int,
  val totalFigureOccurrences: Int,
  val averageHarmony: Int,
  val highestHarmony: Int,
  val lowestHarmony: Int,
  val chronologicalScores: List<Pair<String, Int>>,
  val figureFrequencies: List<FigureFrequencyStat>,
  val mostFrequentFigure: FigureFrequencyStat?,
  val mostFrequentJudge: FigureFrequencyStat?,
  val elementDistribution: List<CategoryFrequencyStat<GeomancyElement>>,
  val spiritRealmDistribution: List<CategoryFrequencyStat<FigureSpiritRealm>>,
  val genderDistribution: List<CategoryFrequencyStat<FigureGender>>,
  val natureDistribution: List<CategoryFrequencyStat<FigureNature>>,
)

object ReadingStatisticsEngine {

  private val themeCalculator = ThemeCalculator()

  fun snapshotsFrom(
    localThemes: List<SavedThemeEntity>,
    cloudReadings: List<SavedReadingDoc>,
  ): List<RecordedThemeSnapshot> {
    val localSnapshots = localThemes.mapNotNull { entity ->
      val codes16 = resolve16Codes(
        allHouses = entity.allHousesBinaryList(),
        mothers = entity.mothersBinaryList(),
      )
      if (codes16.size != 16) null
      else RecordedThemeSnapshot(
        id = "local_${entity.id}",
        source = RecordSource.LOCAL,
        title = entity.title,
        harmonyScore = entity.harmonyScore.coerceIn(0, 100),
        createdAtMillis = entity.createdAtMillis,
        all16BinaryCodes = codes16,
      )
    }

    val cloudSnapshots = cloudReadings.mapNotNull { doc ->
      val codes16 = resolve16Codes(
        allHouses = doc.allHousesBinary,
        mothers = doc.mothersBinary,
      )
      if (codes16.size != 16) null
      else RecordedThemeSnapshot(
        id = "cloud_${doc.id}",
        source = RecordSource.CLOUD,
        title = doc.title.ifBlank { doc.question },
        harmonyScore = doc.harmonyScore.toInt().coerceIn(0, 100),
        createdAtMillis = doc.createdAt?.toDate()?.time ?: 0L,
        all16BinaryCodes = codes16,
      )
    }

    return localSnapshots + cloudSnapshots
  }

  fun compute(
    snapshots: List<RecordedThemeSnapshot>,
    sourceFilter: StatsSourceFilter = StatsSourceFilter.ALL,
    houseScope: StatsHouseScope = StatsHouseScope.ALL_16,
    figuresByBinary: Map<String, GeomancyFigure> = emptyMap(),
  ): ReadingStatisticsSummary {
    val localCount = snapshots.count { it.source == RecordSource.LOCAL }
    val cloudCount = snapshots.count { it.source == RecordSource.CLOUD }

    val scopedSnapshots = when (sourceFilter) {
      StatsSourceFilter.ALL -> snapshots
      StatsSourceFilter.LOCAL -> snapshots.filter { it.source == RecordSource.LOCAL }
      StatsSourceFilter.CLOUD -> snapshots.filter { it.source == RecordSource.CLOUD }
    }

    if (scopedSnapshots.isEmpty()) {
      return emptySummary(localCount = localCount, cloudCount = cloudCount, figuresByBinary = figuresByBinary)
    }

    val countsByBinary = mutableMapOf<String, Int>()
    val judgeCountsByBinary = mutableMapOf<String, Int>()
    val motherCountsByBinary = mutableMapOf<String, Int>()
    val elementCounts = GeomancyElement.entries.associateWith { 0 }.toMutableMap()
    val realmCounts = FigureSpiritRealm.entries.associateWith { 0 }.toMutableMap()
    val genderCounts = FigureGender.entries.associateWith { 0 }.toMutableMap()
    val natureCounts = FigureNature.entries.associateWith { 0 }.toMutableMap()

    var totalOccurrences = 0

    scopedSnapshots.forEach { snap ->
      if (snap.all16BinaryCodes.size == 16) {
        val judgeCode = snap.all16BinaryCodes[14]
        judgeCountsByBinary[judgeCode] = (judgeCountsByBinary[judgeCode] ?: 0) + 1
        for (mIdx in 0..3) {
          val mCode = snap.all16BinaryCodes[mIdx]
          motherCountsByBinary[mCode] = (motherCountsByBinary[mCode] ?: 0) + 1
        }

        val indicesToCount = when (houseScope) {
          StatsHouseScope.ALL_16 -> (0..15).toList()
          StatsHouseScope.JUDGE_M15 -> listOf(14)
          StatsHouseScope.MOTHERS_M1_M4 -> (0..3).toList()
          StatsHouseScope.SENTENCE_M16 -> listOf(15)
          StatsHouseScope.CONSULTANT_M1 -> listOf(0)
        }

        indicesToCount.forEach { idx ->
          val code = snap.all16BinaryCodes[idx]
          val std = runCatching { GeomanticFigure.fromBinaryCode(code) }.getOrNull() ?: return@forEach
          val cat = figuresByBinary[code]
          countsByBinary[code] = (countsByBinary[code] ?: 0) + 1
          val elem = cat?.element ?: std.element
          elementCounts[elem] = (elementCounts[elem] ?: 0) + 1
          val realm = cat?.spiritRealm ?: std.spiritRealm
          realmCounts[realm] = (realmCounts[realm] ?: 0) + 1
          val gender = cat?.gender ?: std.gender
          genderCounts[gender] = (genderCounts[gender] ?: 0) + 1
          val nat = cat?.nature ?: FigureNature.NEUTRE
          natureCounts[nat] = (natureCounts[nat] ?: 0) + 1
          totalOccurrences++
        }
      }
    }

    val denom = totalOccurrences.coerceAtLeast(1).toFloat()
    val frequencies = GeomanticFigure.standardSixteen.map { std ->
      val count = countsByBinary[std.binaryCode] ?: 0
      FigureFrequencyStat(
        binaryCode = std.binaryCode,
        figure = std,
        catalogFigure = figuresByBinary[std.binaryCode],
        count = count,
        percentage = if (totalOccurrences > 0) (count * 100f / denom) else 0f,
        judgeCount = judgeCountsByBinary[std.binaryCode] ?: 0,
        motherCount = motherCountsByBinary[std.binaryCode] ?: 0,
      )
    }.sortedWith(
      compareByDescending<FigureFrequencyStat> { it.count }
        .thenByDescending { it.judgeCount }
        .thenBy { it.figure.restingHouse }
    )

    val scores = scopedSnapshots.map { it.harmonyScore }
    val chronological = scopedSnapshots
      .sortedBy { it.createdAtMillis }
      .takeLast(12)
      .mapIndexed { idx, s -> (s.title.take(10).ifBlank { "#${idx + 1}" }) to s.harmonyScore }

    return ReadingStatisticsSummary(
      totalReadings = scopedSnapshots.size,
      localCount = localCount,
      cloudCount = cloudCount,
      totalFigureOccurrences = totalOccurrences,
      averageHarmony = scores.average().toInt(),
      highestHarmony = scores.maxOrNull() ?: 0,
      lowestHarmony = scores.minOrNull() ?: 0,
      chronologicalScores = chronological,
      figureFrequencies = frequencies,
      mostFrequentFigure = frequencies.firstOrNull { it.count > 0 },
      mostFrequentJudge = frequencies.filter { it.judgeCount > 0 }.maxByOrNull { it.judgeCount },
      elementDistribution = GeomancyElement.entries.map { elem ->
        val c = elementCounts[elem] ?: 0
        CategoryFrequencyStat(elem, c, if (totalOccurrences > 0) c * 100f / denom else 0f)
      },
      spiritRealmDistribution = FigureSpiritRealm.entries.map { realm ->
        val c = realmCounts[realm] ?: 0
        CategoryFrequencyStat(realm, c, if (totalOccurrences > 0) c * 100f / denom else 0f)
      },
      genderDistribution = FigureGender.entries.map { g ->
        val c = genderCounts[g] ?: 0
        CategoryFrequencyStat(g, c, if (totalOccurrences > 0) c * 100f / denom else 0f)
      },
      natureDistribution = FigureNature.entries.map { n ->
        val c = natureCounts[n] ?: 0
        CategoryFrequencyStat(n, c, if (totalOccurrences > 0) c * 100f / denom else 0f)
      },
    )
  }

  private fun resolve16Codes(allHouses: List<String>, mothers: List<String>): List<String> {
    if (allHouses.size == 16 && allHouses.all { it.length == 4 }) return allHouses
    if (mothers.size == 4 && mothers.all { it.length == 4 }) {
      val stdMothers = mothers.mapNotNull { runCatching { GeomanticFigure.fromBinaryCode(it) }.getOrNull() }
      if (stdMothers.size == 4) {
        val computed = themeCalculator.calculateTheme(stdMothers)
        return (1..16).mapNotNull { pos -> computed.houses[pos]?.binaryCode }
      }
    }
    return emptyList()
  }

  private fun emptySummary(
    localCount: Int,
    cloudCount: Int,
    figuresByBinary: Map<String, GeomancyFigure>,
  ): ReadingStatisticsSummary = ReadingStatisticsSummary(
    totalReadings = 0,
    localCount = localCount,
    cloudCount = cloudCount,
    totalFigureOccurrences = 0,
    averageHarmony = 0,
    highestHarmony = 0,
    lowestHarmony = 0,
    chronologicalScores = emptyList(),
    figureFrequencies = GeomanticFigure.standardSixteen.map { std ->
      FigureFrequencyStat(
        binaryCode = std.binaryCode,
        figure = std,
        catalogFigure = figuresByBinary[std.binaryCode],
        count = 0,
        percentage = 0f,
        judgeCount = 0,
        motherCount = 0,
      )
    },
    mostFrequentFigure = null,
    mostFrequentJudge = null,
    elementDistribution = GeomancyElement.entries.map { CategoryFrequencyStat(it, 0, 0f) },
    spiritRealmDistribution = FigureSpiritRealm.entries.map { CategoryFrequencyStat(it, 0, 0f) },
    genderDistribution = FigureGender.entries.map { CategoryFrequencyStat(it, 0, 0f) },
    natureDistribution = FigureNature.entries.map { CategoryFrequencyStat(it, 0, 0f) },
  )
}
