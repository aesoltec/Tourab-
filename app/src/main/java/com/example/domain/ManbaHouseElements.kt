package com.example.domain

enum class HousePillarCategory(
  val label: String,
  val arabicName: String,
  val temporalMeaning: String,
) {
  AWTAD(
    label = "Awtād (Piliers)",
    arabicName = "الأوتاد",
    temporalMeaning = "Présent fort & immédiat — maisons cardinals (M1, M4, M7, M10)",
  ),
  MA_YALI(
    label = "Mā Yālī (Suivantes)",
    arabicName = "ما يلي الأوتاد",
    temporalMeaning = "Futur proche & préparation — maisons succédentes (M2, M5, M8, M11)",
  ),
  SAWAQIT(
    label = "Sawāqiṭ (Cadentes)",
    arabicName = "السواقط",
    temporalMeaning = "Passé, mouvement ou recul — maisons cadentes (M3, M6, M9, M12)",
  ),
  ZAWAID(
    label = "Zawāʾid / Mīzān (Synthèse)",
    arabicName = "الزوائد والميزان",
    temporalMeaning = "Témoins, Juge & Sentence — bilan du thème (M13, M14, M15, M16)",
  ),
}

enum class ElementalMatchLevel(val label: String) {
  IDENTICAL("Identique (Même Élément — Force Doublée)"),
  FRIENDSHIP("Amitié Élémentaire (Alliance Naturelle)"),
  TRANSITION("Mélange / Transition (Adaptation Requise)"),
  ENMITY("Inimitié Élémentaire (Tension / Effort)"),
}

data class ManbaHouseSpec(
  val houseNumber: Int,
  val traditionalTitle: String,
  val manbaElement: GeomancyElement,
  val arabicElementTerm: String,
  val pureEssenceLabel: String,
  val isLightDay: Boolean,
  val houseGender: FigureGender,
  val pillar: HousePillarCategory,
  val tierLabel: String,
  val manbaCitation: String,
)

data class ManbaHouseBalanceAudit(
  val totalHouses: Int,
  val fireHouses: List<Int>,
  val airHouses: List<Int>,
  val waterHouses: List<Int>,
  val earthHouses: List<Int>,
  val lightDayCount: Int,
  val heavyNightCount: Int,
  val maleOddCount: Int,
  val femaleEvenCount: Int,
  val matchesBamanankanCycle: Boolean,
  val isStrictlyBalanced: Boolean,
  val verificationSummary: String,
)

data class ManbaHouseFigureCheck(
  val spec: ManbaHouseSpec,
  val figure: GeomancyFigure,
  val matchLevel: ElementalMatchLevel,
  val arabicInteractionTag: String,
  val genderMatch: Boolean,
  val dayNightMatch: Boolean,
  val isM15Valid: Boolean,
  val summary: String,
)

data class ManbaChartElementAudit(
  val checks: List<ManbaHouseFigureCheck>,
  val identicalCount: Int,
  val friendshipCount: Int,
  val transitionCount: Int,
  val enmityCount: Int,
  val isM15Valid: Boolean,
  val summary: String,
)

/**
 * Référentiel et moteur de vérification des 16 maisons selon Manbaʿ uṣūl ar-raml
 * (al-Durra al-bahiyya, at-Ṭūkhī — PDF p. 4 « éléments des maisons » & PDF p. 10) :
 * - Feu (Nāriyya) : M1, M5, M9, M13
 * - Air (Hawāʾiyya) : M2, M6, M10, M14
 * - Eau (Māʾiyya) : M3, M7, M11, M15
 * - Terre (Turābiyya) : M4, M8, M12, M16
 */
object ManbaHouseElements {

  val fireHouseNumbers: List<Int> = listOf(1, 5, 9, 13)
  val airHouseNumbers: List<Int> = listOf(2, 6, 10, 14)
  val waterHouseNumbers: List<Int> = listOf(3, 7, 11, 15)
  val earthHouseNumbers: List<Int> = listOf(4, 8, 12, 16)

  private val canonicalHouseTitles: Map<Int, String> = mapOf(
    1 to "Maison 1 — Âme, vie & demandeur",
    2 to "Maison 2 — Biens, gains & moyens",
    3 to "Maison 3 — Frères, proches & déplacements courts",
    4 to "Maison 4 — Foyer, père, terre & fin des choses",
    5 to "Maison 5 — Enfants, joie & créations (1re Fille)",
    6 to "Maison 6 — Santé, serviteurs & épreuves (2e Fille)",
    7 to "Maison 7 — Union, associé & vis-à-vis (3e Fille)",
    8 to "Maison 8 — Peurs, transformations & héritages (4e Fille)",
    9 to "Maison 9 — Grands voyages, foi & savoir (1re Nièce)",
    10 to "Maison 10 — Pouvoir, honneur & métier (2e Nièce)",
    11 to "Maison 11 — Espoirs, amis & soutiens (3e Nièce)",
    12 to "Maison 12 — Obstacles, ennemis & secrets (4e Nièce)",
    13 to "Maison 13 — Témoin Droit (Passé & demandeur)",
    14 to "Maison 14 — Témoin Gauche (Futur & objet)",
    15 to "Maison 15 — Le Juge (Mīzān — somme paire seule)",
    16 to "Maison 16 — La Sentence / Clôture (ʿĀqibat al-ʿĀqiba)",
  )

  fun elementForHouse(houseNumber: Int): GeomancyElement {
    val h = houseNumber.coerceIn(1, 16)
    return when ((h - 1) % 4) {
      0 -> GeomancyElement.FEU
      1 -> GeomancyElement.AIR
      2 -> GeomancyElement.EAU
      else -> GeomancyElement.TERRE
    }
  }

  fun housesForElement(element: GeomancyElement): List<Int> = when (element) {
    GeomancyElement.FEU -> fireHouseNumbers
    GeomancyElement.AIR -> airHouseNumbers
    GeomancyElement.EAU -> waterHouseNumbers
    GeomancyElement.TERRE -> earthHouseNumbers
  }

  fun pillarForHouse(houseNumber: Int): HousePillarCategory = when (houseNumber.coerceIn(1, 16)) {
    1, 4, 7, 10 -> HousePillarCategory.AWTAD
    2, 5, 8, 11 -> HousePillarCategory.MA_YALI
    3, 6, 9, 12 -> HousePillarCategory.SAWAQIT
    else -> HousePillarCategory.ZAWAID
  }

  fun specForHouse(
    houseNumber: Int,
    catalogHouses: Map<Int, GeomancyHouse> = emptyMap(),
  ): ManbaHouseSpec {
    val h = houseNumber.coerceIn(1, 16)
    val element = elementForHouse(h)
    val arabicElem = when (element) {
      GeomancyElement.FEU -> "Nāriyya (نارية)"
      GeomancyElement.AIR -> "Hawāʾiyya (هوائية)"
      GeomancyElement.EAU -> "Māʾiyya (مائية)"
      GeomancyElement.TERRE -> "Turābiyya (ترابية)"
    }
    val essence = when (element) {
      GeomancyElement.FEU -> "Nār an-Nār (Feu du Feu — rang 1)"
      GeomancyElement.AIR -> "Hawāʾ al-Hawāʾ (Air de l'Air — rang 2)"
      GeomancyElement.EAU -> "Māʾ al-Māʾ (Eau de l'Eau — rang 3)"
      GeomancyElement.TERRE -> "Turāb at-Turāb (Terre de la Terre — rang 4)"
    }
    val tier = when (h) {
      in 1..4 -> "Mères (Ummahāt)"
      in 5..8 -> "Filles (Banāt)"
      in 9..12 -> "Nièces (Ḥafīdāt)"
      13, 14 -> "Témoins (Shāhidān)"
      15 -> "Juge (Mīzān)"
      else -> "Sentence (Rābiṭ)"
    }
    val title = catalogHouses[h]?.let { "M$h — ${it.traditionalName}" }
      ?: canonicalHouseTitles[h]
      ?: "Maison $h"

    return ManbaHouseSpec(
      houseNumber = h,
      traditionalTitle = title,
      manbaElement = element,
      arabicElementTerm = arabicElem,
      pureEssenceLabel = essence,
      isLightDay = element == GeomancyElement.FEU || element == GeomancyElement.AIR,
      houseGender = if (h % 2 != 0) FigureGender.MALE else FigureGender.FEMALE,
      pillar = pillarForHouse(h),
      tierLabel = tier,
      manbaCitation = "Manbaʿ uṣūl ar-raml (al-Durra al-bahiyya, PDF p. 4 & p. 10)",
    )
  }

  fun allSixteenSpecs(catalogHouses: Map<Int, GeomancyHouse> = emptyMap()): List<ManbaHouseSpec> =
    (1..16).map { specForHouse(it, catalogHouses) }

  fun auditAll16Houses(): ManbaHouseBalanceAudit {
    val specs = allSixteenSpecs()
    val fire = specs.filter { it.manbaElement == GeomancyElement.FEU }.map { it.houseNumber }
    val air = specs.filter { it.manbaElement == GeomancyElement.AIR }.map { it.houseNumber }
    val water = specs.filter { it.manbaElement == GeomancyElement.EAU }.map { it.houseNumber }
    val earth = specs.filter { it.manbaElement == GeomancyElement.TERRE }.map { it.houseNumber }
    val lightCount = specs.count { it.isLightDay }
    val heavyCount = specs.count { !it.isLightDay }
    val maleCount = specs.count { it.houseGender == FigureGender.MALE }
    val femaleCount = specs.count { it.houseGender == FigureGender.FEMALE }

    val matchesCycle = (1..16).all { pos ->
      elementForHouse(pos) == TaskinAnalyzer.positionElementForTaskin(TaskinType.WEST_AFRICAN_BAMANANKAN, pos)
    }

    val strictlyBalanced = fire == fireHouseNumbers &&
      air == airHouseNumbers &&
      water == waterHouseNumbers &&
      earth == earthHouseNumbers &&
      lightCount == 8 &&
      heavyCount == 8 &&
      maleCount == 8 &&
      femaleCount == 8 &&
      matchesCycle

    val summary =
      "Vérification Manbaʿ uṣūl ar-raml (PDF p. 4 & p. 10) : " +
        "Feu ${fire.joinToString("·")} (4) • Air ${air.joinToString("·")} (4) • " +
        "Eau ${water.joinToString("·")} (4) • Terre ${earth.joinToString("·")} (4). " +
        "8 Jour/Léger (Feu+Air) & 8 Nuit/Lourd (Eau+Terre) • " +
        "8 Afrād/Mâles (impaires) & 8 Azwāj/Femelles (paires)."

    return ManbaHouseBalanceAudit(
      totalHouses = specs.size,
      fireHouses = fire,
      airHouses = air,
      waterHouses = water,
      earthHouses = earth,
      lightDayCount = lightCount,
      heavyNightCount = heavyCount,
      maleOddCount = maleCount,
      femaleEvenCount = femaleCount,
      matchesBamanankanCycle = matchesCycle,
      isStrictlyBalanced = strictlyBalanced,
      verificationSummary = summary,
    )
  }

  fun verifyFigureInHouse(
    houseNumber: Int,
    figure: GeomancyFigure,
    catalogHouses: Map<Int, GeomancyHouse> = emptyMap(),
  ): ManbaHouseFigureCheck {
    val spec = specForHouse(houseNumber, catalogHouses)
    val hElem = spec.manbaElement
    val fElem = figure.element
    val isM15Valid = spec.houseNumber != 15 || figure.spiritRealm == FigureSpiritRealm.HUMAINE

    val (matchLevel, tag) = when {
      hElem == fElem -> ElementalMatchLevel.IDENTICAL to when (hElem) {
        GeomancyElement.FEU -> "Nār fī Nār (Feu en Feu)"
        GeomancyElement.AIR -> "Hawāʾ fī Hawāʾ (Air en Air)"
        GeomancyElement.EAU -> "Māʾ fī Māʾ (Eau en Eau)"
        GeomancyElement.TERRE -> "Turāb fī Turāb (Terre en Terre)"
      }
      (hElem == GeomancyElement.FEU && fElem == GeomancyElement.AIR) ||
        (hElem == GeomancyElement.AIR && fElem == GeomancyElement.FEU) ->
        ElementalMatchLevel.FRIENDSHIP to "Ṣadāqa : Feu ↔ Air"
      (hElem == GeomancyElement.EAU && fElem == GeomancyElement.TERRE) ||
        (hElem == GeomancyElement.TERRE && fElem == GeomancyElement.EAU) ->
        ElementalMatchLevel.FRIENDSHIP to "Ṣadāqa : Eau ↔ Terre"
      (hElem == GeomancyElement.FEU && fElem == GeomancyElement.EAU) ||
        (hElem == GeomancyElement.EAU && fElem == GeomancyElement.FEU) ->
        ElementalMatchLevel.ENMITY to "ʿAdāwa : Feu ↔ Eau"
      (hElem == GeomancyElement.AIR && fElem == GeomancyElement.TERRE) ||
        (hElem == GeomancyElement.TERRE && fElem == GeomancyElement.AIR) ->
        ElementalMatchLevel.ENMITY to "ʿAdāwa : Air ↔ Terre"
      else -> ElementalMatchLevel.TRANSITION to "Mumāzaja : ${hElem.label} × ${fElem.label}"
    }

    val genderMatch = spec.houseGender == figure.gender
    val figIsLight = fElem == GeomancyElement.FEU || fElem == GeomancyElement.AIR
    val dayNightMatch = spec.isLightDay == figIsLight

    val summary = buildString {
      append("M${spec.houseNumber} est une maison ${hElem.label} (${spec.arabicElementTerm}), ")
      append("occupée par ${figure.traditionalName} (${fElem.label}, ${figure.rows.sum()} pts). ")
      when (matchLevel) {
        ElementalMatchLevel.IDENTICAL ->
          append("Accord parfait ($tag) : la figure résonne pleinement avec l'élément natif de la maison.")
        ElementalMatchLevel.FRIENDSHIP ->
          append("Amitié élémentaire ($tag) : entente fluide et soutien naturel.")
        ElementalMatchLevel.TRANSITION ->
          append("Mélange intermédiaire ($tag) : la manifestation exige nuance et adaptation.")
        ElementalMatchLevel.ENMITY ->
          append("Opposition élémentaire ($tag) : tension entre le lieu et l'habitant, exigeant prudence.")
      }
      if (spec.houseNumber == 15) {
        if (isM15Valid) {
          append(" Règle M15 respectée : figure Humaine à somme paire.")
        } else {
          append(" Alerte M15 : une figure Djinn (somme impaire) ne peut jamais siéger en Maison 15.")
        }
      }
    }

    return ManbaHouseFigureCheck(
      spec = spec,
      figure = figure,
      matchLevel = matchLevel,
      arabicInteractionTag = tag,
      genderMatch = genderMatch,
      dayNightMatch = dayNightMatch,
      isM15Valid = isM15Valid,
      summary = summary,
    )
  }

  fun verifyChartCompatibility(
    chart: GeomancyChart,
    catalogHouses: Map<Int, GeomancyHouse> = emptyMap(),
  ): ManbaChartElementAudit {
    val checks = (1..16).map { h ->
      verifyFigureInHouse(h, chart.housesFigures.getValue(h), catalogHouses)
    }
    val identical = checks.count { it.matchLevel == ElementalMatchLevel.IDENTICAL }
    val friendship = checks.count { it.matchLevel == ElementalMatchLevel.FRIENDSHIP }
    val transition = checks.count { it.matchLevel == ElementalMatchLevel.TRANSITION }
    val enmity = checks.count { it.matchLevel == ElementalMatchLevel.ENMITY }
    val m15Valid = checks.first { it.spec.houseNumber == 15 }.isM15Valid

    val summary =
      "Audit Manbaʿ du thème : $identical accord(s) pur(s) • $friendship amitié(s) • " +
        "$transition mélange(s) • $enmity tension(s) • Juge M15 " +
        if (m15Valid) "conforme (figure Humaine paire)." else "non conforme !"

    return ManbaChartElementAudit(
      checks = checks,
      identicalCount = identical,
      friendshipCount = friendship,
      transitionCount = transition,
      enmityCount = enmity,
      isM15Valid = m15Valid,
      summary = summary,
    )
  }
}
