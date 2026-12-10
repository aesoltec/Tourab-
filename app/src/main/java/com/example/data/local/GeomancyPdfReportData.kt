package com.example.data.local

import com.example.domain.FigureNature
import com.example.domain.GeomancyChart
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyHouse
import com.example.domain.GeomancyInterpretation
import com.example.domain.GeomanticFigure
import com.example.domain.ManbaHouseElements
import com.example.domain.SakiraEngine
import com.example.domain.ShaklaPortraitsCatalog

internal data class PdfHouseRow(
  val houseNumber: Int,
  val headerLeft: String,
  val headerRight: String,
  val roleText: String,
  val isTarget: Boolean,
)

internal object GeomancyPdfReportData {

  fun buildPageOneSummaryLines(
    chart: GeomancyChart,
    interpretation: GeomancyInterpretation,
  ): List<String> {
    val m1 = chart.housesFigures.getValue(1)
    val mq = chart.housesFigures.getValue(interpretation.questionHouse)
    val mizan = interpretation.mizanReport
    return listOf(
      "• M1 (Demandeur) : ${m1.traditionalName} (${m1.element.label}, ${m1.polarity})  |  M${interpretation.questionHouse} (Sujet) : ${mq.traditionalName} (${mq.element.label})",
      "• Témoins M13 / M14 : ${chart.rightWitness.traditionalName} & ${chart.leftWitness.traditionalName}  |  Juge M15 : ${chart.judge.traditionalName} (${mizan.judgePoints} pts pairs)  |  M16 : ${chart.sentence.traditionalName}",
      "• Mizan : Mères=${mizan.totalMothersPoints} pts • Quarts M1-4=${mizan.quartet1Points} / M5-8=${mizan.quartet2Points} / M9-12=${mizan.quartet3Points} / M13-16=${mizan.quartet4Points} (repos=24) • ${mizan.maleCount} Mâles / ${mizan.femaleCount} Femelles",
      "• Synthèse : ${interpretation.compactSummary}",
    )
  }

  fun buildHouseDetailRows(
    chart: GeomancyChart,
    houses: List<GeomancyHouse>,
    questionHouse: Int,
  ): List<PdfHouseRow> {
    val housesByNum = houses.associateBy { it.number }
    return (1..16).map { houseNum ->
      val fig = chart.housesFigures.getValue(houseNum)
      val houseMeta = housesByNum[houseNum]
      val houseElem = ManbaHouseElements.elementForHouse(houseNum)
      val isTarget = houseNum == questionHouse
      val houseLabel = houseMeta?.traditionalName ?: "Maison $houseNum"
      val tag = if (isTarget) " ★ CIBLE" else ""
      val roleText = if (houseNum in 1..12) {
        fig.houseRoles[houseNum] ?: fig.deepMeaning
      } else {
        houseMeta?.domain?.let { "$it — ${fig.deepMeaning}" } ?: fig.deepMeaning
      }
      PdfHouseRow(
        houseNumber = houseNum,
        headerLeft = "M$houseNum ($houseLabel • Élément Maison : ${houseElem.label})$tag",
        headerRight = "${fig.traditionalName} (${fig.binaryCode}) • ${fig.element.label} • ${fig.nature.label}",
        roleText = roleText,
        isTarget = isTarget,
      )
    }
  }

  fun buildInterpretationSections(
    chart: GeomancyChart,
    interpretation: GeomancyInterpretation,
    personalNotes: String,
  ): List<Pair<String, String>> {
    val sakira = SakiraEngine.compute(chart, fallbackFiguresMap(chart))
    return buildList {
      add("1. Demandeur (Maison 1)" to interpretation.consultantAnalysis)
      add("2. Sujet consulté (Maison ${interpretation.questionHouse})" to interpretation.questionHouseAnalysis)
      add("3. Lien Demandeur ↔ Question & Affinités" to "${interpretation.unionM1MqNote} ${interpretation.aspectAndAffinityNote}")
      add("4. Tête & Pieds du Juge (M15)" to interpretation.headFootDiagnosis)
      add(
        "5. Voie du Point & Équilibre (Mizan)" to
          "${interpretation.wayOfPoint.tracedPath.joinToString(" → ")} — ${interpretation.wayOfPoint.explanation}\n" +
          "Mizan : ${interpretation.mizanReport.rhythmSummary}",
      )
      add("6. Place des figures selon le Taskîn" to interpretation.taskinDisplacementNote)
      add(
        "7. Sincérité (Sidq) & 4 Regards sur M${interpretation.questionHouse}" to
          "${interpretation.sidqReport.summary}\n" +
          "Nazar (Feu) : ${interpretation.nazarNutqReport.nazar.traditionalName} • " +
          "Nutq (Air) : ${interpretation.nazarNutqReport.nutq.traditionalName} • " +
          "Ittisal (Eau) : ${interpretation.nazarNutqReport.ittisal.traditionalName} • " +
          "Infisal (Terre) : ${interpretation.nazarNutqReport.infisal.traditionalName}.",
      )
      add(
        "8. 4 Essences Pures & Face Cachée (Batin)" to
          "${interpretation.fourEssencesReport.summary}\n${interpretation.batinSummary}",
      )
      add(
        "9. Synthèses Shaklas, Cascade Finale (F) & Portrait (Ṣifāt)" to buildString {
          val syn = interpretation.shaklaSynthesis
          val portrait = syn.dominantOpenElementPortrait
          val profile = ShaklaPortraitsCatalog.forBinary(portrait.binaryCode)
          append("Branches M1–M16 : Feu mxAB1=${syn.feuBranch.mxAB.traditionalName}, ")
          append("Air mxAB2=${syn.airBranch.mxAB.traditionalName}, ")
          append("Eau mxAB3=${syn.eauBranch.mxAB.traditionalName}, ")
          append("Terre mxAB4=${syn.terreBranch.mxAB.traditionalName} ")
          append("→ mxc1=${syn.mxc1.traditionalName}, mxc2=${syn.mxc2.traditionalName}, Cascade F=${syn.cascadeFinal16.traditionalName}. ")
          append("Awtād=${syn.awtad.traditionalName}, ʿĀqibat=${syn.aqibatAlRaml.traditionalName}.\n")
          append("Portrait dominant (${portrait.traditionalName}) : ${profile.personAppearance} ${profile.personCharacterAndRole}")
        },
      )
      add(
        "10. Sakira Majeure & Moyenne (Corpus pp. 582–583)" to buildString {
          append("10 maisons éligibles : I, III, VII, VIII, IX, X, XI, XII, XIV, XV • Pointeur Katina → ")
          append("M${SakiraEngine.roman(sakira.katinaPointerHouse)} (${sakira.katinaPointerFigure.traditionalName}).\n")
          append("5 paires Majeures : ")
          append(sakira.majorPairs.joinToString(" | ") { "${it.id}=${it.resultFigure.traditionalName}" })
          append("\nSigne Sakira Majeure : ${sakira.sakiraMajeureSign.traditionalName} (${sakira.sakiraMajeureSign.binaryCode}) — ${sakira.prescribedSarakaMajeure}\n")
          val foroba = sakira.moyenneGroups.first()
          append("Foroba Sakira (XI·XV·III·VII) : ${foroba.groupFigure.traditionalName} — ${foroba.prescribedSaraka}")
        },
      )
      add(
        "11. Temps (Mudda), Témoins, Juge & Passations" to buildString {
          append("${interpretation.muddaEstimation}\n${interpretation.witnessesAndJudgeSynthesis}")
          if (interpretation.passationsInsights.isNotEmpty()) {
            append("\nPassations : ")
            append(interpretation.passationsInsights.joinToString(" • "))
          }
        },
      )
      add(
        "12. Élément Dominant, Conseil Pratique & Saraka" to
          "${interpretation.elementalBalanceNote}\n${interpretation.traditionalAdvice}\n${interpretation.recommendedSacrifice}",
      )
      if (personalNotes.isNotBlank()) {
        add("13. Notes d'interprétation personnelles" to personalNotes.trim())
      }
    }
  }

  private fun fallbackFiguresMap(chart: GeomancyChart): Map<String, GeomancyFigure> {
    val chartByCode = chart.housesFigures.values.associateBy { it.binaryCode }
    return GeomanticFigure.standardSixteen.associate { std ->
      std.binaryCode to (chartByCode[std.binaryCode] ?: GeomancyFigure(
        id = std.id,
        restingHouse = std.restingHouse,
        traditionalName = std.traditionalName,
        bamanankanAliases = std.traditionalName,
        classicalName = std.classicalName,
        binaryCode = std.binaryCode,
        rows = std.rows,
        element = std.element,
        polarity = std.nature.label,
        nature = FigureNature.NEUTRE,
        direction = "",
        planet = "",
        symbolColor = "",
        keywords = emptyList(),
        deepMeaning = std.traditionalName,
        traditionalSacrifice = "",
        gender = std.gender,
        spiritRealm = std.spiritRealm,
      ))
    }
  }
}
