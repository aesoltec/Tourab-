package com.example.domain

/**
 * Moteur de calcul traditionnel de la Sakira Majeure et Moyenne
 * selon les règles des pages 582-583 du corpus ouest-africain (Kassibo 1992, p. 582-583).
 *
 * Règles clés :
 * - Seules 10 maisons du thème se prêtent à la Sakira : I, III, VII, VIII, IX, X, XI, XII, XIV et XV.
 * - Sakira Majeure : regroupement des 10 maisons deux par deux (5 couples), copulés pour dégager
 *   « le signe qui parle / qui ne ment jamais » et déterminer le saraka (offrande) exact.
 * - Sakira Moyenne : regroupement par groupes de 4 maisons selon la nature de la question :
 *     • 1er groupe (Foroba Sakira / commune) : XI, XV, III, VII
 *     • 2e groupe (Sakira secrète — épreuves & destin) : I, XII, VIII, IX
 *     • 3e groupe (Sakira secrète — pouvoir & forces cachées) : VIII, X, XII, XIV
 */
enum class SakiraFocusCategory(
  val title: String,
  val subtitle: String,
  val priorityHouses: List<Int>,
) {
  ALL_TEN(
    title = "Synthèse Complète (10 Maisons)",
    subtitle = "Regroupe les 5 couples (I, III, VII, VIII, IX, X, XI, XII, XIV, XV) pour obtenir le signe final de Sakira Majeure.",
    priorityHouses = listOf(1, 3, 7, 8, 9, 10, 11, 12, 14, 15),
  ),
  FOROBA_COMMUNE(
    title = "Foroba Sakira (Commune)",
    subtitle = "1er groupe (XI, XV, III, VII) : questions d'intérêt commun, vie quotidienne, biens et projets partagés.",
    priorityHouses = listOf(11, 15, 3, 7),
  ),
  MARIAGE_ALLIANCE(
    title = "Mariage & Alliance (VII)",
    subtitle = "Maison VII centrale associée à III, XI et XV : entente conjugale, contrats et issue de l'union.",
    priorityHouses = listOf(7, 3, 15, 11),
  ),
  SECRETE_ADVERSITE(
    title = "Sakira Secrète (Épreuves & Pouvoir)",
    subtitle = "Groupes II (I, XII, VIII, IX) et III (VIII, X, XII, XIV) : adversité, complots, crises et rapports de force.",
    priorityHouses = listOf(1, 12, 8, 9, 10, 14),
  ),
}

data class SakiraPairResult(
  val id: String,
  val label: String,
  val domainNote: String,
  val firstHouse: Int,
  val secondHouse: Int,
  val firstFigure: GeomancyFigure,
  val secondFigure: GeomancyFigure,
  val resultFigure: GeomancyFigure,
)

data class SakiraQuartetGroup(
  val id: String,
  val title: String,
  val traditionTag: String,
  val houses: List<Int>,
  val domainDescription: String,
  val pairA: SakiraPairResult,
  val pairB: SakiraPairResult,
  val groupFigure: GeomancyFigure,
  val prescribedSaraka: String,
)

data class SakiraCustomSelectionResult(
  val isPairMode: Boolean,
  val selectedHouses: List<Int>,
  val intermediateNote: String,
  val resultFigure: GeomancyFigure,
  val prescribedSaraka: String,
  val validationMessage: String,
)

data class SakiraReport(
  val eligibleHouses: List<Int>,
  val ineligibleHouses: List<Int>,
  val majorPairs: List<SakiraPairResult>,
  val forobaCommuneFigure: GeomancyFigure,
  val secretPairsCombinedFigure: GeomancyFigure,
  val sakiraMajeureSign: GeomancyFigure,
  val katinaPointerHouse: Int,
  val katinaPointerFigure: GeomancyFigure,
  val oddPointsAcrossTenHouses: Int,
  val moyenneGroups: List<SakiraQuartetGroup>,
  val prescribedSarakaMajeure: String,
  val corpusMethodSummary: String,
)

object SakiraEngine {

  /** Les 10 maisons officielles de la Sakira (p. 582-583 du corpus) */
  val ELIGIBLE_HOUSES: List<Int> = listOf(1, 3, 7, 8, 9, 10, 11, 12, 14, 15)

  /** Les 6 maisons exclues de l'extraction directe de la Sakira */
  val INELIGIBLE_HOUSES: List<Int> = listOf(2, 4, 5, 6, 13, 16)

  val ROMAN_NUMERALS: Map<Int, String> = mapOf(
    1 to "I", 2 to "II", 3 to "III", 4 to "IV",
    5 to "V", 6 to "VI", 7 to "VII", 8 to "VIII",
    9 to "IX", 10 to "X", 11 to "XI", 12 to "XII",
    13 to "XIII", 14 to "XIV", 15 to "XV", 16 to "XVI",
  )

  fun roman(house: Int): String = ROMAN_NUMERALS[house] ?: "M$house"

  fun compute(
    chart: GeomancyChart,
    figuresByBinary: Map<String, GeomancyFigure>,
  ): SakiraReport {
    fun figAt(house: Int): GeomancyFigure = chart.housesFigures.getValue(house)
    fun add(a: GeomancyFigure, b: GeomancyFigure): GeomancyFigure =
      GeomancyEngine.copulate(a, b, figuresByBinary)

    // 1. Sakira Majeure : les 10 maisons regroupées deux par deux (5 couples disjoints)
    val pairSpecs = listOf(
      Triple("P1", "Appuis & Juge (XI ⊕ XV)", 11 to 15),
      Triple("P2", "Entourage & Union (III ⊕ VII)", 3 to 7),
      Triple("P3", "Consultant & Secrets (I ⊕ XII)", 1 to 12),
      Triple("P4", "Épreuve & Quête (VIII ⊕ IX)", 8 to 9),
      Triple("P5", "Autorité & Témoin Gauche (X ⊕ XIV)", 10 to 14),
    )
    val pairNotes = mapOf(
      "P1" to "Base du 1er groupe (Foroba) : espérances, soutiens et verdict du Juge.",
      "P2" to "Second axe du 1er groupe (Foroba) : proches, déplacements et conjoint/contrat.",
      "P3" to "Axe du 2e groupe (Sakira secrète) : le demandeur face aux obstacles cachés.",
      "P4" to "Second axe du 2e groupe : transformation critique et horizon spirituel.",
      "P5" to "Axe du 3e groupe : pouvoir, honneurs et issu du témoin de l'action.",
    )

    val majorPairs = pairSpecs.map { (id, label, housesPair) ->
      val (h1, h2) = housesPair
      val f1 = figAt(h1)
      val f2 = figAt(h2)
      SakiraPairResult(
        id = id,
        label = label,
        domainNote = pairNotes.getValue(id),
        firstHouse = h1,
        secondHouse = h2,
        firstFigure = f1,
        secondFigure = f2,
        resultFigure = add(f1, f2),
      )
    }

    val p1 = majorPairs[0]
    val p2 = majorPairs[1]
    val p3 = majorPairs[2]
    val p4 = majorPairs[3]
    val p5 = majorPairs[4]

    val forobaFigure = add(p1.resultFigure, p2.resultFigure)
    val secretPairsCombined = add(add(p3.resultFigure, p4.resultFigure), p5.resultFigure)
    val sakiraMajeureSign = add(forobaFigure, secretPairsCombined)

    // 2. Sakira Moyenne : les 3 groupes traditionnels de 4 maisons
    val p3Grp3A = SakiraPairResult(
      id = "G3_A",
      label = "VIII ⊕ X",
      domainNote = "Crise face à l'autorité établie.",
      firstHouse = 8,
      secondHouse = 10,
      firstFigure = figAt(8),
      secondFigure = figAt(10),
      resultFigure = add(figAt(8), figAt(10)),
    )
    val p3Grp3B = SakiraPairResult(
      id = "G3_B",
      label = "XII ⊕ XIV",
      domainNote = "Épreuves cachées et témoin gauche.",
      firstHouse = 12,
      secondHouse = 14,
      firstFigure = figAt(12),
      secondFigure = figAt(14),
      resultFigure = add(figAt(12), figAt(14)),
    )
    val group3Figure = add(p3Grp3A.resultFigure, p3Grp3B.resultFigure)
    val group2Figure = add(p3.resultFigure, p4.resultFigure)

    val moyenneGroups = listOf(
      SakiraQuartetGroup(
        id = "foroba_sakira",
        title = "1er Groupe — Foroba Sakira (Commune)",
        traditionTag = "Maisons XI · XV · III · VII",
        houses = listOf(11, 15, 3, 7),
        domainDescription = "Réservée aux thèmes d'intérêt commun : mariage, projets quotidiens, voyages et ententes collectives.",
        pairA = p1,
        pairB = p2,
        groupFigure = forobaFigure,
        prescribedSaraka = buildSarakaGuidance("Foroba Sakira", forobaFigure),
      ),
      SakiraQuartetGroup(
        id = "secret_group_2",
        title = "2e Groupe — Sakira Secrète (Épreuves & Destin)",
        traditionTag = "Maisons I · XII · VIII · IX",
        houses = listOf(1, 12, 8, 9),
        domainDescription = "Explore les situations délicates : ennemis cachés, crises intérieures, transformations et protections.",
        pairA = p3,
        pairB = p4,
        groupFigure = group2Figure,
        prescribedSaraka = buildSarakaGuidance("Sakira Secrète (2e groupe)", group2Figure),
      ),
      SakiraQuartetGroup(
        id = "secret_group_3",
        title = "3e Groupe — Sakira Secrète (Pouvoir & Adversité)",
        traditionTag = "Maisons VIII · X · XII · XIV",
        houses = listOf(8, 10, 12, 14),
        domainDescription = "Analyse les rapports de force, les complots, le pouvoir et les défis majeurs de commandement.",
        pairA = p3Grp3A,
        pairB = p3Grp3B,
        groupFigure = group3Figure,
        prescribedSaraka = buildSarakaGuidance("Sakira Secrète (3e groupe)", group3Figure),
      ),
    )

    // 3. Pointeur Katina : somme des points des rangs impairs (Feu + Eau) sur les 10 maisons
    val oddRowPointsTen = ELIGIBLE_HOUSES.sumOf { h ->
      val fig = figAt(h)
      fig.rows[0] + fig.rows[2]
    }
    val pointerIdx = ((oddRowPointsTen - 1).mod(ELIGIBLE_HOUSES.size))
    val katinaPointerHouse = ELIGIBLE_HOUSES[pointerIdx]
    val katinaPointerFigure = figAt(katinaPointerHouse)

    val corpusSummary =
      "Corpus p. 582–583 (Kassibo / traditions mandingues) : 10 maisons éligibles " +
        "(${ELIGIBLE_HOUSES.joinToString(", ") { roman(it) }}) regroupées deux par deux pour la Sakira Majeure " +
        "→ ${sakiraMajeureSign.traditionalName} (${sakiraMajeureSign.binaryCode}), et par groupes de quatre " +
        "pour la Sakira Moyenne (dont la Foroba Sakira : ${forobaFigure.traditionalName})."

    return SakiraReport(
      eligibleHouses = ELIGIBLE_HOUSES,
      ineligibleHouses = INELIGIBLE_HOUSES,
      majorPairs = majorPairs,
      forobaCommuneFigure = forobaFigure,
      secretPairsCombinedFigure = secretPairsCombined,
      sakiraMajeureSign = sakiraMajeureSign,
      katinaPointerHouse = katinaPointerHouse,
      katinaPointerFigure = katinaPointerFigure,
      oddPointsAcrossTenHouses = oddRowPointsTen,
      moyenneGroups = moyenneGroups,
      prescribedSarakaMajeure = buildSarakaGuidance("Sakira Majeure", sakiraMajeureSign),
      corpusMethodSummary = corpusSummary,
    )
  }

  fun computeCustomSelection(
    selectedHouses: List<Int>,
    chart: GeomancyChart,
    figuresByBinary: Map<String, GeomancyFigure>,
  ): SakiraCustomSelectionResult? {
    val clean = selectedHouses.distinct().filter { it in ELIGIBLE_HOUSES }
    if (clean.size != 2 && clean.size != 4) return null

    fun figAt(house: Int): GeomancyFigure = chart.housesFigures.getValue(house)
    fun add(a: GeomancyFigure, b: GeomancyFigure): GeomancyFigure =
      GeomancyEngine.copulate(a, b, figuresByBinary)

    return if (clean.size == 2) {
      val (h1, h2) = clean
      val f1 = figAt(h1)
      val f2 = figAt(h2)
      val res = add(f1, f2)
      SakiraCustomSelectionResult(
        isPairMode = true,
        selectedHouses = clean,
        intermediateNote = "${roman(h1)} (${f1.traditionalName}) ⊕ ${roman(h2)} (${f2.traditionalName}) = ${res.traditionalName}",
        resultFigure = res,
        prescribedSaraka = buildSarakaGuidance("Paire ${roman(h1)}–${roman(h2)}", res),
        validationMessage = "Calcul en Sakira Majeure (paire de 2 maisons éligibles).",
      )
    } else {
      val (h1, h2, h3, h4) = clean
      val pA = add(figAt(h1), figAt(h2))
      val pB = add(figAt(h3), figAt(h4))
      val res = add(pA, pB)
      SakiraCustomSelectionResult(
        isPairMode = false,
        selectedHouses = clean,
        intermediateNote = "(${roman(h1)}⊕${roman(h2)} = ${pA.traditionalName}) ⊕ (${roman(h3)}⊕${roman(h4)} = ${pB.traditionalName}) = ${res.traditionalName}",
        resultFigure = res,
        prescribedSaraka = buildSarakaGuidance("Groupe ${clean.joinToString("·") { roman(it) }}", res),
        validationMessage = "Calcul en Sakira Moyenne (groupe de 4 maisons éligibles).",
      )
    }
  }

  private fun buildSarakaGuidance(contextLabel: String, figure: GeomancyFigure): String {
    val realmNote = if (figure.spiritRealm == FigureSpiritRealm.HUMAINE) {
      "Figure Humaine (${figure.rows.sum()} pts pairs) : action directe auprès des personnes ou de l'entourage."
    } else {
      "Figure Djinn (${figure.rows.sum()} pts impairs) : priorité aux aumônes discrètes et prières d'apaisement."
    }
    return "$contextLabel → ${figure.traditionalName} (${figure.element.label}, ${figure.nature.label}) • " +
      "Saraka recommandé : ${figure.traditionalSacrifice} $realmNote"
  }
}
