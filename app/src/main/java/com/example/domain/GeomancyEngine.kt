package com.example.domain

import kotlin.random.Random

object GeomancyEngine {

  /**
   * Converts raw sand-tapping stroke counts (1..N) into geomantic parity:
   * odd count -> 1 dot (impair), even count -> 2 dots (pair).
   */
  fun rowsFromTapCounts(counts: List<Int>): List<Int> {
    require(counts.size == 4) { "Une figure requiert exactement 4 lignes élémentaires." }
    return counts.map { count -> if (count % 2 != 0) 1 else 2 }
  }

  fun binaryFromRows(rows: List<Int>): String {
    require(rows.size == 4)
    return rows.joinToString("") { if (it == 1) "1" else "2" }
  }

  private val themeCalculator = ThemeCalculator()

  /**
   * Addition traditionnelle deux à deux :
   * 1 + 1 donne 2 (pair), 2 + 2 donne 2 (pair), 1 + 2 donne 1 (impair).
   */
  fun copulateRows(a: List<Int>, b: List<Int>): List<Int> =
    themeCalculator.combineRows(a, b)

  fun copulate(
    first: GeomancyFigure,
    second: GeomancyFigure,
    figuresByBinary: Map<String, GeomancyFigure>,
  ): GeomancyFigure {
    val rows = copulateRows(first.rows, second.rows)
    val code = binaryFromRows(rows)
    return figuresByBinary[code]
      ?: error("Figure géomantique introuvable : $code")
  }

  fun generateRandomMothers(figures: List<GeomancyFigure>): List<GeomancyFigure> {
    if (figures.isEmpty()) return emptyList()
    val byBinary = figures.associateBy { it.binaryCode }
    return List(4) {
      val rows = List(4) { if (Random.nextBoolean()) 1 else 2 }
      val code = binaryFromRows(rows)
      byBinary.getValue(code)
    }
  }

  fun castChartFromMothers(
    mothers: List<GeomancyFigure>,
    figuresByBinary: Map<String, GeomancyFigure>,
  ): GeomancyChart {
    require(mothers.size == 4) { "4 figures Mères (M1 à M4) sont nécessaires." }
    val completeTheme = themeCalculator.calculateTheme(
      mothers.map { GeomanticFigure.fromCatalogFigure(it) }
    )

    val allHouses = completeTheme.houses.mapValues { (_, stdFig) ->
      figuresByBinary.getValue(stdFig.binaryCode)
    }
    val daughters = (5..8).map { allHouses.getValue(it) }
    val nieces = (9..12).map { allHouses.getValue(it) }
    val m13 = allHouses.getValue(13)
    val m14 = allHouses.getValue(14)
    val m15 = allHouses.getValue(15)
    val m16 = allHouses.getValue(16)

    val grouped = allHouses.entries.groupBy({ it.value.id }, { it.key })
    val passations = grouped.values
      .filter { it.size >= 2 }
      .map { houseNums ->
        val sortedHouses = houseNums.sorted()
        val fig = allHouses.getValue(sortedHouses.first())
        PassationLink(
          figure = fig,
          houses = sortedHouses,
          explanation = buildPassationExplanation(fig, sortedHouses),
        )
      }
      .sortedByDescending { it.houses.size }

    return GeomancyChart(
      housesFigures = allHouses,
      mothers = mothers,
      daughters = daughters,
      nieces = nieces,
      rightWitness = m13,
      leftWitness = m14,
      judge = m15,
      sentence = m16,
      passations = passations,
    )
  }

  private fun buildPassationExplanation(figure: GeomancyFigure, houses: List<Int>): String {
    val housesLabel = houses.joinToString(", ") { "M$it" }
    val intensity = if (houses.size >= 3) "Triple passation majeure" else "Passation directe"
    return "$intensity de ${figure.traditionalName} ($housesLabel) : ce qui s'éveille en M${houses.first()} se transmet directement en M${houses.last()}."
  }

  /**
   * Computes the Mizan (balance & parity verification) of the 16-house chart.
   */
  fun computeMizan(chart: GeomancyChart): MizanReport {
    val mothersPoints = chart.mothers.sumOf { it.rows.sum() }
    val judgePoints = chart.judge.rows.sum()
    val parityValid = judgePoints % 2 == 0
    val figuresList = chart.housesFigures.values
    val incoming = figuresList.count { it.polarity.equals("Entrante", ignoreCase = true) }
    val outgoing = figuresList.count { it.polarity.equals("Sortante", ignoreCase = true) }
    val fixed = figuresList.count { it.polarity.equals("Fixe", ignoreCase = true) }
    val mobile = figuresList.count { it.polarity.equals("Mobile", ignoreCase = true) }
    val fixedOrMobile = fixed + mobile
    val males = figuresList.count { it.gender == FigureGender.MALE }
    val females = figuresList.count { it.gender == FigureGender.FEMALE }
    val humans = figuresList.count { it.spiritRealm == FigureSpiritRealm.HUMAINE }
    val djinns = figuresList.count { it.spiritRealm == FigureSpiritRealm.DJINN }

    val q1 = (1..4).sumOf { chart.housesFigures[it]?.rows?.sum() ?: 0 }
    val q2 = (5..8).sumOf { chart.housesFigures[it]?.rows?.sum() ?: 0 }
    val q3 = (9..12).sumOf { chart.housesFigures[it]?.rows?.sum() ?: 0 }
    val q4 = (13..16).sumOf { chart.housesFigures[it]?.rows?.sum() ?: 0 }

    val rhythm = when {
      incoming > outgoing + 2 -> "Flux Entrant dominant ($incoming entrantes vs $outgoing sortantes, $fixed fixes, $mobile mobiles) : les événements s'installent, s'enracinent et durent."
      outgoing > incoming + 2 -> "Flux Sortant dominant ($outgoing sortantes vs $incoming entrantes, $fixed fixes, $mobile mobiles) : situation vive, rapide, mais exigeant de retenir ses acquis."
      else -> "Équilibre dynamique ($incoming entrantes, $outgoing sortantes, $fixed fixes, $mobile mobiles) : alternance saine d'action et de stabilité."
    }
    return MizanReport(
      totalMothersPoints = mothersPoints,
      judgePoints = judgePoints,
      isParityValid = parityValid,
      incomingCount = incoming,
      outgoingCount = outgoing,
      fixedOrMobileCount = fixedOrMobile,
      rhythmSummary = rhythm,
      fixedCount = fixed,
      mobileCount = mobile,
      maleCount = males,
      femaleCount = females,
      humanCount = humans,
      djinnCount = djinns,
      quartet1Points = q1,
      quartet2Points = q2,
      quartet3Points = q3,
      quartet4Points = q4,
    )
  }

  /**
   * Computes the Way of the Point (Tariq al-Nuqta / Voie du Point):
   * traces the odd-point (1) Feuer/Head impulse from M15 Judge back through witnesses, nieces, and mothers/daughters.
   */
  fun computeWayOfPoint(chart: GeomancyChart): WayOfPointTrace {
    val path = mutableListOf<String>()
    val judge = chart.judge
    val m13 = chart.rightWitness
    val m14 = chart.leftWitness
    path += "Juge M15 (${judge.traditionalName})"

    val goRight = m13.rows[0] == 1 || (m14.rows[0] != 1 && m13.rows.sum() % 2 != 0)
    val witnessHouse = if (goRight) 13 else 14
    val witnessFig = chart.housesFigures.getValue(witnessHouse)
    path += "Témoin M$witnessHouse (${witnessFig.traditionalName})"

    val niecePair = if (witnessHouse == 13) listOf(9, 10) else listOf(11, 12)
    val nieceHouse = niecePair.firstOrNull { chart.housesFigures.getValue(it).rows[0] == 1 } ?: niecePair.first()
    val nieceFig = chart.housesFigures.getValue(nieceHouse)
    path += "Nièce M$nieceHouse (${nieceFig.traditionalName})"

    val parentPair = when (nieceHouse) {
      9 -> listOf(1, 2)
      10 -> listOf(3, 4)
      11 -> listOf(5, 6)
      else -> listOf(7, 8)
    }
    val parentHouse = parentPair.firstOrNull { chart.housesFigures.getValue(it).rows[0] == 1 } ?: parentPair.first()
    val parentFig = chart.housesFigures.getValue(parentHouse)
    path += "Origine M$parentHouse (${parentFig.traditionalName})"

    val explanation =
      "En remontant les points impairs depuis le Juge (${judge.traditionalName}), on passe par le Témoin M$witnessHouse puis la Nièce M$nieceHouse pour arriver à la maison de départ M$parentHouse (${parentFig.traditionalName}). C'est ce domaine (M$parentHouse) qui met la situation en mouvement."

    return WayOfPointTrace(
      sourceMotherHouse = parentHouse,
      sourceMotherName = parentFig.traditionalName,
      tracedPath = path,
      explanation = explanation,
    )
  }

  /**
   * Computes Sidq al-Raml (Truthfulness verification taught in Al-Fulak al-Mashhun pp. 89-90):
   * Copulates (M3 ⊕ M5) with (M11 ⊕ M15); if that resulting figure appears in M1..M16, the chart speaks clearly.
   */
  fun computeSidqAlRaml(
    chart: GeomancyChart,
    figuresByBinary: Map<String, GeomancyFigure>,
  ): SidqAlRamlReport {
    val m3 = chart.housesFigures.getValue(3)
    val m5 = chart.housesFigures.getValue(5)
    val m11 = chart.housesFigures.getValue(11)
    val m15 = chart.judge
    val left = copulate(m3, m5, figuresByBinary)
    val right = copulate(m11, m15, figuresByBinary)
    val witness = copulate(left, right, figuresByBinary)
    val matchingHouses = chart.housesFigures.entries
      .filter { it.value.binaryCode == witness.binaryCode }
      .map { it.key }
      .sorted()
    val allFixedOrOutgoingMothers = chart.mothers.all {
      it.polarity.equals("Fixe", ignoreCase = true) || it.polarity.equals("Sortante", ignoreCase = true)
    }
    val isTruthful = matchingHouses.isNotEmpty()
    val summary = buildString {
      append("Figure de vérification = ${witness.traditionalName} (${witness.binaryCode}). ")
      if (isTruthful) {
        append("Elle apparaît déjà en ${matchingHouses.joinToString(", ") { "M$it" }} : le tirage est clair et fiable (Sadiq). ")
      } else {
        append("Elle n'apparaît pas dans les 16 maisons : prenez le temps de préciser votre question ou consultez la Face Cachée. ")
      }
      if (allFixedOrOutgoingMothers) {
        append("Selon Al-Fulak al-Mashhun, comme les 4 Mères sont toutes Fixes ou Sortantes, gardez l'esprit calme et sans hésitation.")
      }
    }
    return SidqAlRamlReport(
      witnessFigure = witness,
      isTruthful = isTruthful,
      appearsInHouses = matchingHouses,
      summary = summary,
    )
  }

  /**
   * Computes Nazar (Fire flip), Nutq (Air flip), Ittisal (Water flip), Infisal (Earth flip)
   * taught in Al-Fulak al-Mashhun pp. 40-41 & 225-245.
   */
  fun computeNazarNutq(
    figure: GeomancyFigure,
    figuresByBinary: Map<String, GeomancyFigure>,
  ): NazarNutqReport {
    fun flipRow(rowIndex: Int): GeomancyFigure {
      val newRows = figure.rows.mapIndexed { idx, v -> if (idx == rowIndex) (if (v == 1) 2 else 1) else v }
      return figuresByBinary.getValue(binaryFromRows(newRows))
    }
    return NazarNutqReport(
      nazar = flipRow(0),
      nutq = flipRow(1),
      ittisal = flipRow(2),
      infisal = flipRow(3),
    )
  }

  /**
   * Computes the Four Pure Essences (Al-Fulak al-Mashhun pp. 77-79):
   * Nar al-Nar (Fire of {1,5,9,13}), Hawa al-Hawa (Air of {2,6,10,14}),
   * Ma' al-Ma' (Water of {3,7,11,15}), Turab al-Turab (Earth of {4,8,12,16}).
   */
  fun computeFourEssences(
    chart: GeomancyChart,
    figuresByBinary: Map<String, GeomancyFigure>,
  ): FourEssencesReport {
    fun extract(houses: List<Int>, rowIdx: Int): GeomancyFigure {
      val rows = houses.map { h -> chart.housesFigures.getValue(h).rows[rowIdx] }
      return figuresByBinary.getValue(binaryFromRows(rows))
    }
    val nar = extract(listOf(1, 5, 9, 13), 0)
    val hawa = extract(listOf(2, 6, 10, 14), 1)
    val ma = extract(listOf(3, 7, 11, 15), 2)
    val turab = extract(listOf(4, 8, 12, 16), 3)
    val summary =
      "Feu pur : ${nar.traditionalName} • Air pur : ${hawa.traditionalName} • " +
        "Eau pure : ${ma.traditionalName} • Terre pure : ${turab.traditionalName}."
    return FourEssencesReport(
      narAlNar = nar,
      hawaAlHawa = hawa,
      maAlMa = ma,
      turabAlTurab = turab,
      summary = summary,
    )
  }

  /**
   * Computes Batin al-Takht (Inner Hidden Chart, Al-Fulak al-Mashhun pp. 141-143):
   * Copulates each house Mi with the native figure of position i in the active Taskin.
   */
  fun computeBatinAlTakht(
    chart: GeomancyChart,
    taskin: TaskinType,
    figuresByBinary: Map<String, GeomancyFigure>,
  ): Pair<Map<Int, GeomancyFigure>, String> {
    val outerCodes = chart.housesFigures.values.map { it.binaryCode }.toSet()
    val batinMap = (1..16).associateWith { house ->
      val outerFig = chart.housesFigures.getValue(house)
      val residentCode = taskin.binaryAtPosition(house)
      val residentFig = figuresByBinary.getValue(residentCode)
      copulate(outerFig, residentFig, figuresByBinary)
    }
    val newlyRevealed = batinMap.entries
      .filter { it.value.binaryCode !in outerCodes }
      .take(4)
      .joinToString(", ") { "M${it.key} caché → ${it.value.traditionalName}" }
    val m15Batin = batinMap.getValue(15)
    val summary = buildString {
      append("Dans la Face Cachée, le Juge est ${m15Batin.traditionalName} (${m15Batin.nature.label}) : il montre ce qui agit en secret. ")
      if (newlyRevealed.isNotEmpty()) {
        append("Nouvelles figures révélées en profondeur : $newlyRevealed.")
      } else {
        append("La Face Cachée confirme pleinement ce qui est visible sur le thème.")
      }
    }
    return batinMap to summary
  }

  /**
   * Estimates timing & quantity (Al-Mudda & Ibn Habib triangular progression, pp. 49-50, 249-265)
   * combined with Awtad / Ma Yali / Sawaqit house pacing.
   */
  fun computeMuddaEstimation(
    targetHouse: Int,
    mq: GeomancyFigure,
    judge: GeomancyFigure,
  ): String {
    val (awtadLabel, awtadDesc) = TaskinAnalyzer.awtadCategory(targetHouse)
    val muddaRank = TaskinType.AL_MUDDA_MUTHALLATHAT.restingHouseOf(mq.binaryCode)
    val triValue = TaskinAnalyzer.triangularMudda(muddaRank)
    val unit = when {
      mq.polarity.contains("Mobile", ignoreCase = true) || mq.binaryCode == "1111" -> "heures à jours"
      mq.polarity.equals("Sortante", ignoreCase = true) -> "jours à semaines"
      mq.polarity.equals("Entrante", ignoreCase = true) -> "semaines à mois"
      else -> "mois (cadence Fixe)"
    }
    val judgeRank = TaskinType.AL_MUDDA_MUTHALLATHAT.restingHouseOf(judge.binaryCode)
    val judgeTri = TaskinAnalyzer.triangularMudda(judgeRank)
    return "$awtadLabel — $awtadDesc\n" +
      "• Poids triangulaire d'Ibn Habib pour M$targetHouse (${mq.traditionalName}, rang $muddaRank) = $triValue unités ($unit). " +
      "Le Juge M15 (${judge.traditionalName}) porte un poids de $judgeTri."
  }

  /**
   * Full Supreme-Master West African & Al-Fulak al-Mashhun interpretation integrating:
   * - Active Taskin (12 canonical systems)
   * - Consultant (M1), Target House (Mq), and Union M1 ⊕ Mq
   * - Aspect (Opposition/Trigone/Carré/Sextile) & Amitié/Inimitié Élémentaire
   * - Head (Feu) vs Foot (Terre), Nazar/Nutq/Ittisal/Infisal
   * - Way of the Point (Voie du Point), Mizan & Sidq al-Raml verification
   * - Four Pure Essences, Batin al-Takht & Triangular Mudda timing
   * - Witnesses -> Judge -> Sentence, Passations & Saraka
   */
  fun interpretChart(
    chart: GeomancyChart,
    housesCatalog: Map<Int, GeomancyHouse>,
    figuresByBinary: Map<String, GeomancyFigure>,
    question: String,
    questionHouse: Int,
    taskin: TaskinType = TaskinType.WEST_AFRICAN_BAMANANKAN,
  ): GeomancyInterpretation {
    val safeQuestion = question.trim().ifBlank { "Éclairage général sur ma situation actuelle" }
    val targetHouse = questionHouse.coerceIn(1, 12)

    val m1 = chart.housesFigures.getValue(1)
    val mq = chart.housesFigures.getValue(targetHouse)
    val m6 = chart.housesFigures.getValue(6)
    val m12 = chart.housesFigures.getValue(12)
    val m13 = chart.rightWitness
    val m14 = chart.leftWitness
    val judge = chart.judge
    val sentence = chart.sentence

    val unionM1Mq = copulate(m1, mq, figuresByBinary)
    val mizan = computeMizan(chart)
    val wayOfPoint = computeWayOfPoint(chart)
    val sidqReport = computeSidqAlRaml(chart, figuresByBinary)
    val nazarNutqReport = computeNazarNutq(mq, figuresByBinary)
    val fourEssences = computeFourEssences(chart, figuresByBinary)
    val shaklaSynthesis = ShaklaSynthesisEngine.compute(chart, figuresByBinary, fourEssences)
    val (batinMap, batinSummary) = computeBatinAlTakht(chart, taskin, figuresByBinary)
    val muddaEstimation = computeMuddaEstimation(targetHouse, mq, judge)
    val (aspectTitle, aspectDesc) = TaskinAnalyzer.aspectBetween(1, targetHouse)
    val (affinityTitle, affinityDesc) = TaskinAnalyzer.elementalRelationship(m1.element, mq.element)

    var score = 54
    fun natureDelta(nature: FigureNature, weight: Int): Int = when (nature) {
      FigureNature.FAVORABLE -> weight
      FigureNature.DEFAVORABLE -> -weight
      FigureNature.MIXTE -> 0
      FigureNature.NEUTRE -> 2
    }

    score += natureDelta(m1.nature, 8)
    val mqWeight = if ((targetHouse == 6 || targetHouse == 12) &&
      (mq.traditionalName == "Ngansa" || mq.traditionalName == "Loussine")
    ) 14 else natureDelta(mq.nature, 14)
    score += mqWeight
    score += natureDelta(m13.nature, 6)
    score += natureDelta(m14.nature, 8)
    score += natureDelta(judge.nature, 14)
    score += natureDelta(sentence.nature, 8)
    score += natureDelta(unionM1Mq.nature, 5)

    // Taskin resting-house bonus
    val m1TaskinPos = taskin.restingHouseOf(m1.binaryCode)
    val mqTaskinPos = taskin.restingHouseOf(mq.binaryCode)
    val jTaskinPos = taskin.restingHouseOf(judge.binaryCode)
    if (mqTaskinPos == targetHouse || m1TaskinPos == 1 || jTaskinPos == 15) {
      score += 6
    }

    // Elemental affinity bonus/penalty
    if (affinityTitle.startsWith("Amitié")) score += 4
    if (affinityTitle.startsWith("Inimitié")) score -= 4

    val clampedScore = score.coerceIn(12, 98)

    val verdictTone = when {
      clampedScore >= 72 -> FigureNature.FAVORABLE
      clampedScore >= 52 -> FigureNature.MIXTE
      else -> FigureNature.DEFAVORABLE
    }

    val verdictTitle = when (verdictTone) {
      FigureNature.FAVORABLE -> "Voie Ouverte & Bénédiction du Sable"
      FigureNature.MIXTE -> "Équilibre Nuancé : Patience & Discernement"
      FigureNature.DEFAVORABLE -> "Alerte Ancestrale : Prudence & Offrande (Saraka)"
      FigureNature.NEUTRE -> "Situation Ouverte au Libre Arbitre"
    }

    val m1Role = m1.houseRoles[1] ?: m1.deepMeaning
    val restingM1Note = if (m1TaskinPos == 1) " (elle siège en sa demeure selon le ${taskin.title}, signe d'autorité pleine)" else ""
    val consultantAnalysis =
      "En Maison 1 (le Demandeur), ${m1.traditionalName} (${m1.bamanankanAliases})$restingM1Note révèle votre posture : $m1Role"

    val houseInfo = housesCatalog[targetHouse]
    val houseTitle = houseInfo?.traditionalName ?: "Maison $targetHouse"
    val mqRole = mq.houseRoles[targetHouse] ?: mq.deepMeaning
    val restingMqNote = if (mqTaskinPos == targetHouse) " Demeure natale atteinte : promesse amplifiée !" else ""
    val questionHouseAnalysis =
      "Dans la maison ciblée ($houseTitle — ${houseInfo?.domain ?: ""}), ${mq.traditionalName} indique : $mqRole$restingMqNote"

    val unionM1MqNote =
      "En unissant votre maison (M1 : ${m1.traditionalName}) à votre question (M$targetHouse : ${mq.traditionalName}), on obtient ${unionM1Mq.traditionalName} (${unionM1Mq.element.label}, ${unionM1Mq.nature.label}) : ${unionM1Mq.keywords.joinToString(", ").lowercase()}."

    val aspectAndAffinityNote =
      "$aspectTitle — $aspectDesc\n• $affinityTitle : $affinityDesc"

    val headEval = if (judge.rows[0] == 1) {
      "Tête du Juge active (1 point en Feu) : l'initiative et la pensée déclenchent rapidement le mouvement."
    } else {
      "Tête du Juge posée (2 points en Feu) : approche réfléchie, besoin d'écoute et de maturation avant d'agir."
    }
    val footEval = if (judge.rows[3] == 1) {
      "Pied du Juge mobile (1 point en Terre) : le dénouement reste évolutif, demandant vigilance pour fixer les résultats."
    } else {
      "Pied du Juge stable (2 points en Terre) : ancrage concret, stabilité matérielle et conclusion durable."
    }
    val headFootDiagnosis = "$headEval $footEval"

    val taskinDisplacementNote =
      "Selon le ${taskin.title} : ${m1.traditionalName} a sa position d'origine en M$m1TaskinPos (observée en M1), ${mq.traditionalName} en M$mqTaskinPos (observée en M$targetHouse), et le Juge ${judge.traditionalName} en M$jTaskinPos (observé en M15)."

    val witnessesAndJudgeSynthesis =
      "Le Témoin Droit (${m13.traditionalName}) s'unit au Témoin Gauche (${m14.traditionalName}) pour établir le Juge M15 : ${judge.traditionalName} (${judge.nature.label}). " +
        "La Sentence M16 (${sentence.traditionalName}, née de M15 ⊕ M1) scelle la Parole finale : ${sentence.deepMeaning}"

    val passationsInsights = if (chart.passations.isEmpty()) {
      listOf("Aucune passation (répétition) entre M1 et M16 : chaque domaine reste autonome, sans fuite ni interférence cachée.")
    } else {
      chart.passations.take(4).map { it.explanation }
    }

    val elemCounts = chart.housesFigures.values.groupingBy { it.element }.eachCount()
    val dominantElem = elemCounts.maxByOrNull { it.value }?.key ?: GeomancyElement.TERRE
    val elemSummary = GeomancyElement.entries.joinToString(" • ") { elem ->
      "${elem.label}: ${elemCounts[elem] ?: 0}"
    }
    val elementalBalanceNote = when (dominantElem) {
      GeomancyElement.FEU -> "Dominante FEU ($elemSummary) : dynamique rapide, passion, besoin de canaliser l'impatience."
      GeomancyElement.AIR -> "Dominante AIR ($elemSummary) : communication, contrats, échanges et déplacements."
      GeomancyElement.EAU -> "Dominante EAU ($elemSummary) : intuition, émotions profondes, vie familiale et vigilance face aux non-dits."
      GeomancyElement.TERRE -> "Dominante TERRE ($elemSummary) : ancrage concret, patience, construction durable et stabilité."
    }

    val traditionalAdvice = when (verdictTone) {
      FigureNature.FAVORABLE ->
        "Le thème soutient votre démarche autour de « $safeQuestion ». Agissez avec droiture comme l'enseigne ${judge.traditionalName}, en vous appuyant sur la maison racine M${wayOfPoint.sourceMotherHouse} (${wayOfPoint.sourceMotherName})."
      FigureNature.MIXTE ->
        "La réussite est accessible mais demande patience et méthode face aux nuances de ${m14.traditionalName} et ${judge.traditionalName}. Soignez le domaine M${wayOfPoint.sourceMotherHouse} (${wayOfPoint.sourceMotherName})."
      FigureNature.DEFAVORABLE ->
        "Le sable conseille de différer toute décision irréversible concernant « $safeQuestion ». Veillez sur M6 (${m6.traditionalName}) et M12 (${m12.traditionalName}) et accomplissez un geste d'apaisement."
      FigureNature.NEUTRE ->
        "L'issue dépend principalement de votre initiative personnelle et de votre constance."
    }

    val sacrificeSource = when {
      m12.nature == FigureNature.DEFAVORABLE -> m12
      m6.nature == FigureNature.DEFAVORABLE -> m6
      judge.nature == FigureNature.DEFAVORABLE -> judge
      else -> sentence
    }
    val recommendedSacrifice =
      "Saraka traditionnel (${sacrificeSource.traditionalName} • Couleur : ${sacrificeSource.symbolColor} • Direction : ${sacrificeSource.direction}) : ${sacrificeSource.traditionalSacrifice}"

    val compactSummary =
      "$verdictTitle ($clampedScore%). Juge : ${judge.traditionalName} • Sentence : ${sentence.traditionalName} • Source : M${wayOfPoint.sourceMotherHouse}. $traditionalAdvice"

    return GeomancyInterpretation(
      question = safeQuestion,
      questionHouse = targetHouse,
      taskinUsed = taskin,
      harmonyScore = clampedScore,
      verdictTitle = verdictTitle,
      verdictTone = verdictTone,
      consultantAnalysis = consultantAnalysis,
      questionHouseAnalysis = questionHouseAnalysis,
      unionM1MqNote = unionM1MqNote,
      aspectAndAffinityNote = aspectAndAffinityNote,
      headFootDiagnosis = headFootDiagnosis,
      wayOfPoint = wayOfPoint,
      mizanReport = mizan,
      sidqReport = sidqReport,
      nazarNutqReport = nazarNutqReport,
      fourEssencesReport = fourEssences,
      shaklaSynthesis = shaklaSynthesis,
      batinSummary = batinSummary,
      batinHouses = batinMap,
      muddaEstimation = muddaEstimation,
      taskinDisplacementNote = taskinDisplacementNote,
      witnessesAndJudgeSynthesis = witnessesAndJudgeSynthesis,
      passationsInsights = passationsInsights,
      elementalBalanceNote = elementalBalanceNote,
      traditionalAdvice = traditionalAdvice,
      recommendedSacrifice = recommendedSacrifice,
      compactSummary = compactSummary,
    )
  }
}
