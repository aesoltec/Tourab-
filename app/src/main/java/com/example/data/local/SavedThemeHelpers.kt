package com.example.data.local

import com.example.data.remote.SavedReadingDoc
import com.example.domain.GeomancyChart
import com.example.domain.GeomancyEngine
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyHouse
import com.example.domain.GeomancyInterpretation
import com.example.domain.TaskinType

internal fun buildThemePairFromSavedEntity(
  entity: SavedThemeEntity,
  allFigures: List<GeomancyFigure>,
  allHouses: List<GeomancyHouse>,
): Pair<GeomancyChart, GeomancyInterpretation>? = buildThemePairFromMotherCodes(
  motherCodes = entity.mothersBinaryList(),
  question = entity.question,
  questionHouse = entity.questionHouse,
  taskinName = entity.taskinName,
  allFigures = allFigures,
  allHouses = allHouses,
)

internal fun buildThemePairFromCloudReading(
  reading: SavedReadingDoc,
  allFigures: List<GeomancyFigure>,
  allHouses: List<GeomancyHouse>,
): Pair<GeomancyChart, GeomancyInterpretation>? = buildThemePairFromMotherCodes(
  motherCodes = reading.mothersBinary,
  question = reading.question,
  questionHouse = reading.questionHouse.toInt(),
  taskinName = reading.taskinName,
  allFigures = allFigures,
  allHouses = allHouses,
)

internal fun buildThemePairFromMotherCodes(
  motherCodes: List<String>,
  question: String,
  questionHouse: Int,
  taskinName: String,
  allFigures: List<GeomancyFigure>,
  allHouses: List<GeomancyHouse>,
): Pair<GeomancyChart, GeomancyInterpretation>? {
  if (allFigures.size < 16 || motherCodes.size != 4) return null
  val byBinary = allFigures.associateBy { it.binaryCode }
  val mothers = motherCodes.mapNotNull { byBinary[it] }
  if (mothers.size != 4) return null
  val housesMap = allHouses.associateBy { it.number }
  val taskin = TaskinType.entries.firstOrNull { it.name == taskinName }
    ?: TaskinType.WEST_AFRICAN_BAMANANKAN
  val chart = GeomancyEngine.castChartFromMothers(mothers, byBinary)
  val interp = GeomancyEngine.interpretChart(
    chart = chart,
    housesCatalog = housesMap,
    figuresByBinary = byBinary,
    question = question,
    questionHouse = questionHouse.coerceIn(1, 16),
    taskin = taskin,
  )
  return chart to interp
}
