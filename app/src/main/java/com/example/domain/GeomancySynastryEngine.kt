package com.example.domain

/**
 * Domaines d'analyse de compatibilité et de synastrie entre deux thèmes géomantiques.
 */
enum class SynastryFocus(
  val label: String,
  val primaryHouse: Int,
  val description: String,
) {
  UNION_COUPLE(
    label = "Couple & Union (M7)",
    primaryHouse = 7,
    description = "Analyse l'entente conjugale, les contrats et le miroir M1 ↔ M7.",
  ),
  PARTNERSHIP_WORK(
    label = "Affaires & Projets (M10)",
    primaryHouse = 10,
    description = "Évalue l'alliance professionnelle, l'autorité partagée et l'ambition commune.",
  ),
  FRIENDSHIP_SUPPORT(
    label = "Amitié & Fraternité (M11)",
    primaryHouse = 11,
    description = "Mesure la loyauté, les soutiens mutuels et les projets espérés ensemble.",
  ),
  FAMILY_HOME(
    label = "Foyer & Racines (M4)",
    primaryHouse = 4,
    description = "Examine la paix du foyer, les lignées et l'enracinement familial.",
  ),
  FINANCES_SHARED(
    label = "Biens & Prospérité (M2)",
    primaryHouse = 2,
    description = "Observe la synergie matérielle, la baraka financière et la gestion des ressources.",
  ),
}

data class ThemeCandidate(
  val id: String,
  val label: String,
  val subtitle: String,
  val sourceTag: String,
  val motherBinaryCodes: List<String>,
)

data class HouseComparisonEntry(
  val houseNumber: Int,
  val houseName: String,
  val figureA: GeomancyFigure,
  val figureB: GeomancyFigure,
  val unionFigure: GeomancyFigure,
  val isExactMatch: Boolean,
  val elementalRelationTitle: String,
  val elementalRelationDetail: String,
  val pairHarmonyPoints: Int,
)

data class KeyPillarComparison(
  val title: String,
  val labelA: String,
  val figureA: GeomancyFigure,
  val labelB: String,
  val figureB: GeomancyFigure,
  val synthesisFigure: GeomancyFigure,
  val relationTitle: String,
  val commentary: String,
  val isPositive: Boolean,
)

data class SynastryReport(
  val titleA: String,
  val titleB: String,
  val focus: SynastryFocus,
  val chartA: GeomancyChart,
  val chartB: GeomancyChart,
  val unionChart: GeomancyChart,
  val compatibilityScore: Int,
  val verdictTone: FigureNature,
  val verdictTitle: String,
  val verdictSummary: String,
  val exactHouseMatches: List<Int>,
  val crossMirrors: List<String>,
  val pillarComparisons: List<KeyPillarComparison>,
  val houseComparisons: List<HouseComparisonEntry>,
  val combinedElementCounts: Map<GeomancyElement, Int>,
  val elementCountsA: Map<GeomancyElement, Int>,
  val elementCountsB: Map<GeomancyElement, Int>,
  val strengths: List<String>,
  val cautions: List<String>,
  val adviceAndSaraka: String,
)

/**
 * Moteur de comparaison et de synastrie géomantique entre deux thèmes de 16 maisons :
 * - Reconstruit les thèmes complets A et B (M1..M16)
 * - Calcule le Thème d'Union par copulation croisée des Mères (U_Mi = A_Mi ⊕ B_Mi)
 * - Compare les 16 maisons, les piliers clés (M1, Mq, M7, M15, M16), les regards et l'équilibre des 4 éléments.
 */
object GeomancySynastryEngine {

  fun compareThemes(
    titleA: String,
    mothersA: List<GeomancyFigure>,
    titleB: String,
    mothersB: List<GeomancyFigure>,
    figuresByBinary: Map<String, GeomancyFigure>,
    housesByNumber: Map<Int, GeomancyHouse> = emptyMap(),
    focus: SynastryFocus = SynastryFocus.UNION_COUPLE,
  ): SynastryReport {
    require(mothersA.size == 4 && mothersB.size == 4) {
      "Chaque thème doit comporter exactement 4 figures Mères (M1 à M4)."
    }

    val chartA = GeomancyEngine.castChartFromMothers(mothersA, figuresByBinary)
    val chartB = GeomancyEngine.castChartFromMothers(mothersB, figuresByBinary)

    // Thème de l'Union : copulation rangée par rangée des 4 Mères homologues
    val unionMothers = (0..3).map { idx ->
      GeomancyEngine.copulate(mothersA[idx], mothersB[idx], figuresByBinary)
    }
    val unionChart = GeomancyEngine.castChartFromMothers(unionMothers, figuresByBinary)

    val houseEntries = (1..16).map { h ->
      val fa = chartA.housesFigures.getValue(h)
      val fb = chartB.housesFigures.getValue(h)
      val fu = unionChart.housesFigures.getValue(h)
      val (relTitle, relDetail) = TaskinAnalyzer.elementalRelationship(fa.element, fb.element)
      val exact = fa.binaryCode == fb.binaryCode
      val pairScore = computePairScore(fa, fb, fu, exact, relTitle)
      HouseComparisonEntry(
        houseNumber = h,
        houseName = housesByNumber[h]?.traditionalName ?: "Maison $h",
        figureA = fa,
        figureB = fb,
        unionFigure = fu,
        isExactMatch = exact,
        elementalRelationTitle = relTitle,
        elementalRelationDetail = relDetail,
        pairHarmonyPoints = pairScore,
      )
    }

    val exactMatches = houseEntries.filter { it.isExactMatch }.map { it.houseNumber }

    val aM1 = chartA.housesFigures.getValue(1)
    val bM1 = chartB.housesFigures.getValue(1)
    val aMfocus = chartA.housesFigures.getValue(focus.primaryHouse)
    val bMfocus = chartB.housesFigures.getValue(focus.primaryHouse)
    val aM7 = chartA.housesFigures.getValue(7)
    val bM7 = chartB.housesFigures.getValue(7)
    val aM15 = chartA.judge
    val bM15 = chartB.judge
    val aM16 = chartA.sentence
    val bM16 = chartB.sentence

    // Miroirs croisés : figure de l'un présente dans les maisons majeures de l'autre
    val crossMirrors = buildList {
      if (aM1.binaryCode == bM7.binaryCode) {
        add("Miroir fort : le Consultant de A (${aM1.traditionalName}) siège directement en Maison 7 (l'Autre / Union) de B.")
      }
      if (bM1.binaryCode == aM7.binaryCode) {
        add("Miroir fort : le Consultant de B (${bM1.traditionalName}) siège directement en Maison 7 (l'Autre / Union) de A.")
      }
      if (aM1.binaryCode == bM1.binaryCode) {
        add("Identité des Âmes : les deux Consultants (M1) portent la même figure ${aM1.traditionalName}.")
      }
      if (aM15.binaryCode == bM15.binaryCode) {
        add("Convergence des Juges : les deux thèmes rendent exactement le même Juge M15 (${aM15.traditionalName}).")
      }
      if (aM16.binaryCode == bM16.binaryCode) {
        add("Sceau commun : la Sentence M16 est identique dans les deux thèmes (${aM16.traditionalName}).")
      }
      val housesOfBM1InA = (1..16).filter { chartA.housesFigures.getValue(it).binaryCode == bM1.binaryCode }
      if (housesOfBM1InA.isNotEmpty()) {
        add("${bM1.traditionalName} (M1 de B) résonne dans A en ${housesOfBM1InA.joinToString(", ") { "M$it" }}.")
      }
      val housesOfAM1InB = (1..16).filter { chartB.housesFigures.getValue(it).binaryCode == aM1.binaryCode }
      if (housesOfAM1InB.isNotEmpty()) {
        add("${aM1.traditionalName} (M1 de A) résonne dans B en ${housesOfAM1InB.joinToString(", ") { "M$it" }}.")
      }
    }.distinct()

    val pillars = listOf(
      buildPillar(
        title = "Âmes & Tempéraments (M1 ↔ M1)",
        labelA = "$titleA • M1",
        figA = aM1,
        labelB = "$titleB • M1",
        figB = bM1,
        figuresByBinary = figuresByBinary,
      ),
      buildPillar(
        title = "Miroir du Lien (${focus.label})",
        labelA = "$titleA • M${focus.primaryHouse}",
        figA = aMfocus,
        labelB = "$titleB • M${focus.primaryHouse}",
        figB = bMfocus,
        figuresByBinary = figuresByBinary,
      ),
      buildPillar(
        title = "Attrait Croisé (M1 de A ↔ M7 de B)",
        labelA = "$titleA • M1",
        figA = aM1,
        labelB = "$titleB • M7",
        figB = bM7,
        figuresByBinary = figuresByBinary,
      ),
      buildPillar(
        title = "Convergence des Juges (M15 ↔ M15)",
        labelA = "$titleA • M15",
        figA = aM15,
        labelB = "$titleB • M15",
        figB = bM15,
        figuresByBinary = figuresByBinary,
      ),
      buildPillar(
        title = "Parole Finale (M16 ↔ M16)",
        labelA = "$titleA • M16",
        figA = aM16,
        labelB = "$titleB • M16",
        figB = bM16,
        figuresByBinary = figuresByBinary,
      ),
    )

    val countsA = GeomancyElement.entries.associateWith { elem ->
      chartA.housesFigures.values.count { it.element == elem }
    }
    val countsB = GeomancyElement.entries.associateWith { elem ->
      chartB.housesFigures.values.count { it.element == elem }
    }
    val combinedCounts = GeomancyElement.entries.associateWith { elem ->
      (countsA[elem] ?: 0) + (countsB[elem] ?: 0)
    }

    // Score global (0..98)
    var score = 50
    val (m1RelTitle, _) = TaskinAnalyzer.elementalRelationship(aM1.element, bM1.element)
    score += relationDelta(m1RelTitle, 10)

    val (focusRelTitle, _) = TaskinAnalyzer.elementalRelationship(aMfocus.element, bMfocus.element)
    score += relationDelta(focusRelTitle, 10)

    val (judgeRelTitle, _) = TaskinAnalyzer.elementalRelationship(aM15.element, bM15.element)
    score += relationDelta(judgeRelTitle, 8)

    score += natureScore(unionChart.judge.nature, 14)
    score += natureScore(unionChart.sentence.nature, 8)
    score += (exactMatches.size * 2).coerceAtMost(10)
    if (aM1.binaryCode == bM7.binaryCode || bM1.binaryCode == aM7.binaryCode) score += 6
    if (aM1.gender != bM1.gender) score += 3 // complémentarité Yin/Yang (Mâle/Femelle)
    if (unionChart.judge.spiritRealm == FigureSpiritRealm.HUMAINE) score += 3
    // Bonus équilibre des 4 éléments combinés (aucun élément absent)
    if (GeomancyElement.entries.all { (combinedCounts[it] ?: 0) >= 4 }) score += 4

    val clampedScore = score.coerceIn(18, 98)
    val verdictTone = when {
      clampedScore >= 72 -> FigureNature.FAVORABLE
      clampedScore >= 52 -> FigureNature.MIXTE
      else -> FigureNature.DEFAVORABLE
    }
    val verdictTitle = when (verdictTone) {
      FigureNature.FAVORABLE -> "Synastrie Harmonieuse & Alliance Bénie"
      FigureNature.MIXTE -> "Complémentarité Nuancée : Dialogue Requis"
      FigureNature.DEFAVORABLE -> "Friction Élémentaire : Patience & Apaisement"
      FigureNature.NEUTRE -> "Lien Neutre & Ouvert"
    }

    val unionJudge = unionChart.judge
    val unionSentence = unionChart.sentence
    val verdictSummary =
      "L'union des 4 Mères place ${unionJudge.traditionalName} (${unionJudge.element.label}, ${unionJudge.nature.label}) " +
        "en Juge de Synastrie (U15) et ${unionSentence.traditionalName} en Parole Finale (U16). " +
        "Compatibilité globale : $clampedScore% (${exactMatches.size} maison(s) identique(s) sur 16)."

    val strengths = buildList {
      if (unionJudge.nature == FigureNature.FAVORABLE) {
        add("Le Juge d'Union U15 (${unionJudge.traditionalName}) bénit cette relation : ${unionJudge.keywords.take(3).joinToString(", ").lowercase()}.")
      }
      pillars.filter { it.isPositive }.forEach { p ->
        add("${p.title} : ${p.relationTitle} (${p.synthesisFigure.traditionalName}).")
      }
      if (exactMatches.isNotEmpty()) {
        add("Résonance exacte en ${exactMatches.joinToString(", ") { "M$it" }} : visions partagées dans ces maisons.")
      }
      if (aM1.gender != bM1.gender) {
        add("Polarité complémentaire des Consultants : ${aM1.gender.label} (${aM1.traditionalName}) & ${bM1.gender.label} (${bM1.traditionalName}).")
      }
      if (isEmpty()) {
        add("L'association s'appuie sur le libre arbitre : ${unionSentence.traditionalName} invite à cultiver la clarté.")
      }
    }

    val cautions = buildList {
      pillars.filter { !it.isPositive }.forEach { p ->
        add("${p.title} : ${p.relationTitle} — ${p.commentary}")
      }
      val deficientElem = combinedCounts.minByOrNull { it.value }
      if (deficientElem != null && deficientElem.value <= 4) {
        add("Élément ${deficientElem.key.label} discret dans les deux thèmes (${deficientElem.value}/32 maisons) : veillez à nourrir cette qualité.")
      }
      val aM12 = chartA.housesFigures.getValue(12)
      val bM12 = chartB.housesFigures.getValue(12)
      if (aM12.binaryCode == bM12.binaryCode) {
        add("Écueil commun en M12 (${aM12.traditionalName}) : ne laissez pas les non-dits ou l'entourage semer le doute.")
      }
      if (isEmpty()) {
        add("Aucune tension majeure détectée ; veillez simplement à garder un rythme régulier entre parole et action.")
      }
    }

    val adviceSource = if (unionJudge.nature == FigureNature.DEFAVORABLE) unionJudge else unionSentence
    val adviceAndSaraka =
      "Conseil d'alliance (${unionJudge.traditionalName} → ${unionSentence.traditionalName}) : ${unionSentence.deepMeaning}\n" +
        "• Saraka d'harmonie (${adviceSource.symbolColor} • ${adviceSource.direction}) : ${adviceSource.traditionalSacrifice}"

    return SynastryReport(
      titleA = titleA,
      titleB = titleB,
      focus = focus,
      chartA = chartA,
      chartB = chartB,
      unionChart = unionChart,
      compatibilityScore = clampedScore,
      verdictTone = verdictTone,
      verdictTitle = verdictTitle,
      verdictSummary = verdictSummary,
      exactHouseMatches = exactMatches,
      crossMirrors = crossMirrors,
      pillarComparisons = pillars,
      houseComparisons = houseEntries,
      combinedElementCounts = combinedCounts,
      elementCountsA = countsA,
      elementCountsB = countsB,
      strengths = strengths,
      cautions = cautions,
      adviceAndSaraka = adviceAndSaraka,
    )
  }

  private fun buildPillar(
    title: String,
    labelA: String,
    figA: GeomancyFigure,
    labelB: String,
    figB: GeomancyFigure,
    figuresByBinary: Map<String, GeomancyFigure>,
  ): KeyPillarComparison {
    val synthesis = GeomancyEngine.copulate(figA, figB, figuresByBinary)
    val (relTitle, relDesc) = TaskinAnalyzer.elementalRelationship(figA.element, figB.element)
    val isGood = relTitle.startsWith("Amitié") || figA.binaryCode == figB.binaryCode ||
      synthesis.nature == FigureNature.FAVORABLE
    val commentary = if (figA.binaryCode == figB.binaryCode) {
      "Figures identiques (${figA.traditionalName}) : accord spontané et immédiat."
    } else {
      "$relDesc La synthèse donne ${synthesis.traditionalName} (${synthesis.nature.label})."
    }
    return KeyPillarComparison(
      title = title,
      labelA = labelA,
      figureA = figA,
      labelB = labelB,
      figureB = figB,
      synthesisFigure = synthesis,
      relationTitle = relTitle,
      commentary = commentary,
      isPositive = isGood,
    )
  }

  private fun computePairScore(
    a: GeomancyFigure,
    b: GeomancyFigure,
    u: GeomancyFigure,
    exact: Boolean,
    relTitle: String,
  ): Int {
    var pts = 55
    if (exact) pts += 18
    pts += relationDelta(relTitle, 14)
    pts += natureScore(u.nature, 12)
    return pts.coerceIn(15, 100)
  }

  private fun relationDelta(relTitle: String, weight: Int): Int = when {
    relTitle.startsWith("Amitié Parfaite") -> weight
    relTitle.startsWith("Amitié") -> (weight * 3) / 4
    relTitle.startsWith("Inimitié") -> -weight
    else -> 2
  }

  private fun natureScore(nature: FigureNature, weight: Int): Int = when (nature) {
    FigureNature.FAVORABLE -> weight
    FigureNature.DEFAVORABLE -> -weight
    FigureNature.MIXTE -> 1
    FigureNature.NEUTRE -> 3
  }
}
