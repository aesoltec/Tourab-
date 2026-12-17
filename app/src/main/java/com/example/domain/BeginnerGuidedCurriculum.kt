package com.example.domain

enum class FigureQuizMode(val label: String, val subtitle: String) {
  MIXED("Mixte (16)", "Alterne les 5 types d'épreuves"),
  GLYPH_TO_NAME("Glyphe → Nom", "Reconnaître la figure par ses points"),
  NAME_TO_GLYPH("Nom → Glyphe", "Retrouver le bon tracé parmi 4"),
  TRACE_TACTILE("Tracé Tactile", "Former la figure sur les 4 étages"),
  ATTRIBUTES_M15("Attributs & M15", "Mâle/Femelle, Élément et Juge M15"),
  MEANING_AND_SYMBOLS("Significations", "Sens traditionnel, planète et symbolisme"),
}

data class BeginnerGuidedStep(
  val stepNumber: Int,
  val title: String,
  val subtitle: String,
  val keyRule: String,
  val bulletPoints: List<String>,
  val exampleBinaries: List<String>,
  val practiceTargetBinary: String,
  val practiceInstruction: String,
  val checkPrompt: String,
  val checkOptions: List<String>,
  val checkCorrectIndex: Int,
  val checkExplanation: String,
)

data class FigureQuizOption(
  val label: String,
  val subLabel: String,
  val binaryCode: String,
  val rows: List<Int>,
)

data class FigureQuizQuestion(
  val id: String,
  val targetBinary: String,
  val figureName: String,
  val aliasesLabel: String,
  val rows: List<Int>,
  val mode: FigureQuizMode,
  val prompt: String,
  val hintText: String,
  val options: List<FigureQuizOption>,
  val correctIndex: Int,
  val explanation: String,
)

object BeginnerGuidedCurriculum {

  val rowNames: List<String> = listOf(
    "1er étage • Feu (Tête)",
    "2e étage • Air (Poitrine)",
    "3e étage • Eau (Ventre)",
    "4e étage • Terre (Pieds)",
  )

  val steps: List<BeginnerGuidedStep> = listOf(
    BeginnerGuidedStep(
      stepNumber = 1,
      title = "Lire les 4 Étages",
      subtitle = "Du Feu (Tête) jusqu'à la Terre (Pieds)",
      keyRule = "Toute figure géomantique se lit de haut en bas sur 4 rangées : Feu, Air, Eau, Terre. Chaque rangée porte soit 1 point (•), soit 2 points (• •).",
      bulletPoints = listOf(
        "1 point (•) = trait ouvert / impair (dit Afrād), symbole d'élan et de passage.",
        "2 points (• •) = trait fermé / pair (dit Azwāj), symbole de retenue, de poids et d'assise.",
        "4 étages de 1 ou 2 points produisent exactement 2 × 2 × 2 × 2 = 16 figures sacrées.",
      ),
      exampleBinaries = listOf("1111", "2222", "1121"),
      practiceTargetBinary = "1111",
      practiceInstruction = "Touchez les 4 étages ci-dessous pour former Tariki / La Voie (1-1-1-1 : un point à chaque étage).",
      checkPrompt = "Quel étage représente la Tête (sommet) d'une figure géomantique ?",
      checkOptions = listOf(
        "Le 1er étage en haut (Feu)",
        "Le 4e étage en bas (Terre)",
        "Le 2e étage (Air)",
        "Les points s'additionnent sans ordre",
      ),
      checkCorrectIndex = 0,
      checkExplanation = "La lecture commence toujours par le 1er étage (Feu = la Tête), suivi de l'Air, l'Eau et la Terre aux Pieds.",
    ),
    BeginnerGuidedStep(
      stepNumber = 2,
      title = "Les 4 Archétypes de Base",
      subtitle = "Repérer le point isolé ou la pointe",
      keyRule = "Pour mémoriser rapidement les figures à 5 et 7 points, repérez où se trouve la rangée différente des trois autres.",
      bulletPoints = listOf(
        "Youssouf / Djanfa Almami (1-1-2-1, 5 pts) : ouvert partout sauf au 3e étage (Eau = 2 pts).",
        "Adama (1-2-2-2, 7 pts) : un seul point en haut (Tête ouverte) au-dessus de 3 rangées fermées.",
        "Malejou / Malidjou (2-1-1-1, 5 pts) : son inverse exact — Tête fermée (2 pts) sur 3 étages à 1 pt.",
        "Albayada / Bayaro (2-2-1-2, 7 pts) : trois étages à 2 pts avec l'Eau ouverte à 1 pt.",
      ),
      exampleBinaries = listOf("1121", "1222", "2111", "2212"),
      practiceTargetBinary = "1222",
      practiceInstruction = "Formez Adama (1-2-2-2) : 1 point au 1er étage (Feu) et 2 points aux 3 autres étages.",
      checkPrompt = "Quelle figure possède 1 point à la Tête suivi de trois rangées de 2 points (1-2-2-2) ?",
      checkOptions = listOf(
        "Adama (Laetitia)",
        "Malejou (Malidjou)",
        "Moussa (Jamati)",
        "Albayada (Bayaro)",
      ),
      checkCorrectIndex = 0,
      checkExplanation = "Adama (1-2-2-2, 7 points) ouvre uniquement la Tête (Feu = 1) tandis que Poitrine, Ventre et Pieds portent 2 points.",
    ),
    BeginnerGuidedStep(
      stepNumber = 3,
      title = "Mâle / Femelle & Juge M15",
      subtitle = "8 Humaines (paires) contre 8 Djinns (impaires)",
      keyRule = "Deux règles d'or de la tradition ouest-africaine classent instantanément les 16 figures en moitiés égales (8 et 8).",
      bulletPoints = listOf(
        "Mâles (8 figures, code 1xxx) : la Tête (1er étage) a 1 point — Ex. Youssouf, Adama, Tariki, Solomani.",
        "Femelles (8 figures, code 2xxx) : la Tête a 2 points — Ex. Malejou, Badra Aliou, Zoumana, Moussa.",
        "Humaines (8 figures, somme PAIRE : 4, 6 ou 8 pts) : SEULES figures pouvant siéger en Maison 15 (le Juge).",
        "Djinns (8 figures, somme IMPAIRE : 5 ou 7 pts) : monde invisible, elles n'apparaissent jamais en M15.",
      ),
      exampleBinaries = listOf("1111", "2112", "2211", "2222"),
      practiceTargetBinary = "2112",
      practiceInstruction = "Formez Badra Aliou / Conjunctio (2-1-1-2) : Femelle (tête à 2) et Humaine (somme = 6 pts).",
      checkPrompt = "Parmi ces figures, laquelle est Humaine (somme paire) et peut donc siéger en Maison 15 ?",
      checkOptions = listOf(
        "Badra Aliou (2-1-1-2 = 6 pts)",
        "Adama (1-2-2-2 = 7 pts)",
        "Youssouf (1-1-2-1 = 5 pts)",
        "Loussine (1-1-1-2 = 5 pts)",
      ),
      checkCorrectIndex = 0,
      checkExplanation = "2 + 1 + 1 + 2 = 6 points (pair) : Badra Aliou est une figure Humaine apte à devenir Juge en M15.",
    ),
    BeginnerGuidedStep(
      stepNumber = 4,
      title = "Les 4 Mouvements & Symétriques",
      subtitle = "Observer uniquement Tête (Feu) et Pieds (Terre)",
      keyRule = "Regardez uniquement le 1er et le 4e étage pour connaître le mouvement d'une figure : Mobile, Fixe, Entrant ou Sortant.",
      bulletPoints = listOf(
        "Mobiles (1-x-x-1) : ouvertes en haut et en bas — Tariki (1111), Youssouf (1121), Solomani (1221), Tontigui (1211).",
        "Fixes (2-x-x-2) : fermées en haut et en bas — Moussa (2222), Badra Aliou (2112), Albayada (2212), Lomara (2122).",
        "Entrantes (2-x-x-1) : fermées en haut, pointe vers le bas — Malejou (2111), Nounkoro (2211), Mankoussi (2221), Zoumana (2121).",
        "Sortantes (1-x-x-2) : ouvertes en haut, base large — Adama (1222), Ngansa (1212), Kalalaw (1122), Loussine (1112).",
      ),
      exampleBinaries = listOf("1221", "2112", "2211", "1122"),
      practiceTargetBinary = "2211",
      practiceInstruction = "Formez Nounkoro / Nouhoun (2-2-1-1) : figure Entrante de Terre à 6 points.",
      checkPrompt = "Comment reconnaît-on visuellement une figure FIXE d'un seul coup d'œil ?",
      checkOptions = listOf(
        "Elle a 2 points en haut (Tête) ET 2 points en bas (Pieds) : 2-x-x-2",
        "Elle a 1 point en haut ET 1 point en bas : 1-x-x-1",
        "Elle contient toujours 8 points au total",
        "Elle se lit de droite à gauche",
      ),
      checkCorrectIndex = 0,
      checkExplanation = "Les 4 figures Fixes (2222, 2112, 2212, 2122) ont toutes 2 points en Tête et 2 points aux Pieds.",
    ),
    BeginnerGuidedStep(
      stepNumber = 5,
      title = "Carte Complète des 16 Figures",
      subtitle = "Maîtriser les 4 groupes de points (4, 5, 6, 7 et 8 pts)",
      keyRule = "Une fois que vous comptez les points et regardez Tête/Pieds, aucune des 16 figures ne peut plus vous tromper.",
      bulletPoints = listOf(
        "4 pts (1 figure) : Tariki (1111) • 8 pts (1 figure) : Moussa (2222).",
        "5 pts (4 figures Djinns) : Youssouf (1121), Malejou (2111), Tontigui (1211), Loussine (1112).",
        "6 pts (6 figures Humaines) : Ngansa (1212), Kalalaw (1122), Solomani (1221), Badra Aliou (2112), Nounkoro (2211), Zoumana (2121).",
        "7 pts (4 figures Djinns) : Adama (1222), Albayada (2212), Lomara (2122), Mankoussi (2221).",
      ),
      exampleBinaries = listOf("1212", "2121", "1211", "2122"),
      practiceTargetBinary = "2121",
      practiceInstruction = "Formez Mori Zoumana (2-1-2-1) : alternance 2-1-2-1, Humaine Entrante d'Air à 6 points.",
      checkPrompt = "Combien de figures possèdent exactement 6 points (et sont donc Humaines) ?",
      checkOptions = listOf(
        "6 figures (Ngansa, Kalalaw, Solomani, Badra Aliou, Nounkoro, Zoumana)",
        "4 figures seulement",
        "8 figures impaires",
        "2 figures symétriques",
      ),
      checkCorrectIndex = 0,
      checkExplanation = "Triangle arithmétique (1-4-6-4-1) : 1 à 4 pts, 4 à 5 pts, 6 à 6 pts, 4 à 7 pts et 1 à 8 pts. Les Humaines sont 1 + 6 + 1 = 8.",
    ),
  )

  fun resolveFigureFromRows(
    rows: List<Int>,
    catalog: List<GeomancyFigure> = emptyList(),
  ): Pair<GeomanticFigure, GeomancyFigure?> {
    val normalized = if (rows.size == 4) rows.map { if (it % 2 != 0) 1 else 2 } else listOf(1, 1, 1, 1)
    val std = GeomanticFigure.fromRows(normalized)
    val catalogFig = catalog.firstOrNull { it.binaryCode == std.binaryCode }
    return std to catalogFig
  }
}

object FigureRecognitionQuizEngine {

  fun generateRound(
    mode: FigureQuizMode,
    questionCount: Int = 16,
    figuresCatalog: List<GeomancyFigure> = emptyList(),
    seed: Long = System.currentTimeMillis(),
  ): List<FigureQuizQuestion> {
    val catalogByBinary = figuresCatalog.associateBy { it.binaryCode }
    val rng = kotlin.random.Random(seed)
    val all16 = GeomanticFigure.standardSixteen.shuffled(rng)
    val count = questionCount.coerceIn(1, 16)
    val selectedTargets = all16.take(count)

    val concreteModes = listOf(
      FigureQuizMode.GLYPH_TO_NAME,
      FigureQuizMode.NAME_TO_GLYPH,
      FigureQuizMode.TRACE_TACTILE,
      FigureQuizMode.ATTRIBUTES_M15,
      FigureQuizMode.MEANING_AND_SYMBOLS,
    )

    return selectedTargets.mapIndexed { idx, target ->
      val resolvedMode = if (mode == FigureQuizMode.MIXED) {
        concreteModes[idx % concreteModes.size]
      } else {
        mode
      }
      buildQuestion(
        id = "rec_q_${idx + 1}_${target.binaryCode}_${resolvedMode.name}",
        target = target,
        catalogFigure = catalogByBinary[target.binaryCode],
        mode = resolvedMode,
        allFigures = GeomanticFigure.standardSixteen,
        catalogByBinary = catalogByBinary,
        rng = rng,
      )
    }
  }

  fun verifyTactileBuild(builtRows: List<Int>, targetBinary: String): Boolean {
    if (builtRows.size != 4) return false
    val code = builtRows.joinToString("") { if (it % 2 != 0) "1" else "2" }
    return code == targetBinary
  }

  private fun buildQuestion(
    id: String,
    target: GeomanticFigure,
    catalogFigure: GeomancyFigure?,
    mode: FigureQuizMode,
    allFigures: List<GeomanticFigure>,
    catalogByBinary: Map<String, GeomancyFigure>,
    rng: kotlin.random.Random,
  ): FigureQuizQuestion {
    val aliasText = catalogFigure?.bamanankanAliases?.takeIf { it.isNotBlank() }
      ?: target.classicalName
    val displayTitle = "${target.traditionalName} • ${target.classicalName}"
    val dotSum = target.rows.sum()
    val m15Status = if (target.spiritRealm == FigureSpiritRealm.HUMAINE) {
      "Humaine ($dotSum pts pairs, apte comme Juge M15)"
    } else {
      "Djinn ($dotSum pts impairs, absente de M15)"
    }
    val rowExplain = "${target.traditionalName} (${target.classicalName}) = ${target.rows.joinToString("-")} ($dotSum pts). " +
      "Élément ${target.element.label}, Mouvement ${target.nature.label}, ${target.gender.label}, $m15Status."

    val distractors = pickSmartDistractors(target, allFigures, rng)
    val fourCandidates = (listOf(target) + distractors).shuffled(rng)
    val correctChoiceIdx = fourCandidates.indexOfFirst { it.binaryCode == target.binaryCode }

    return when (mode) {
      FigureQuizMode.GLYPH_TO_NAME -> FigureQuizQuestion(
        id = id,
        targetBinary = target.binaryCode,
        figureName = displayTitle,
        aliasesLabel = aliasText,
        rows = target.rows,
        mode = mode,
        prompt = "Observez les 4 étages de points ci-dessus. Quelle est cette figure ?",
        hintText = "Indice : somme = $dotSum pts, Tête = ${target.rows[0]} pt(s), Mouvement ${target.nature.label}.",
        options = fourCandidates.map { fig ->
          val catAlias = catalogByBinary[fig.binaryCode]?.bamanankanAliases ?: fig.classicalName
          FigureQuizOption(
            label = fig.traditionalName,
            subLabel = catAlias,
            binaryCode = fig.binaryCode,
            rows = fig.rows,
          )
        },
        correctIndex = correctChoiceIdx,
        explanation = rowExplain,
      )

      FigureQuizMode.NAME_TO_GLYPH -> FigureQuizQuestion(
        id = id,
        targetBinary = target.binaryCode,
        figureName = displayTitle,
        aliasesLabel = aliasText,
        rows = target.rows,
        mode = mode,
        prompt = "Touchez le tracé exact de la figure « ${target.traditionalName} » ($aliasText).",
        hintText = "Indice : ${target.gender.label} (tête à ${target.rows[0]} pt), Mouvement ${target.nature.label}, $dotSum points.",
        options = fourCandidates.map { fig ->
          FigureQuizOption(
            label = fig.traditionalName,
            subLabel = fig.classicalName,
            binaryCode = fig.binaryCode,
            rows = fig.rows,
          )
        },
        correctIndex = correctChoiceIdx,
        explanation = rowExplain,
      )

      FigureQuizMode.TRACE_TACTILE -> FigureQuizQuestion(
        id = id,
        targetBinary = target.binaryCode,
        figureName = displayTitle,
        aliasesLabel = aliasText,
        rows = target.rows,
        mode = mode,
        prompt = "Reconstruisez « ${target.traditionalName} » (${target.classicalName}) en réglant chacun des 4 étages (1 ou 2 points).",
        hintText = "Indice : $dotSum points au total • ${target.gender.label} • Mouvement ${target.nature.label} • Élément ${target.element.label}.",
        options = emptyList(),
        correctIndex = 0,
        explanation = rowExplain,
      )

      FigureQuizMode.ATTRIBUTES_M15, FigureQuizMode.MIXED -> {
        val attrOptions = buildAttributeOptions(target, rng)
        val correctAttrIndex = attrOptions.indexOfFirst { it.binaryCode == "CORRECT" }
        FigureQuizQuestion(
          id = id,
          targetBinary = target.binaryCode,
          figureName = displayTitle,
          aliasesLabel = aliasText,
          rows = target.rows,
          mode = FigureQuizMode.ATTRIBUTES_M15,
          prompt = "Pour ce glyphe de ${target.traditionalName}, quel diagnostic complet est exact ?",
          hintText = "Comptez le 1er étage (1=Mâle, 2=Femelle), le 4e étage (mouvement) et la somme ($dotSum pts).",
          options = attrOptions,
          correctIndex = correctAttrIndex,
          explanation = rowExplain,
        )
      }

      FigureQuizMode.MEANING_AND_SYMBOLS -> {
        val meaningOptions = fourCandidates.map { fig ->
          val catFig = catalogByBinary[fig.binaryCode]
          val fallback = builtInMeanings[fig.binaryCode]
          val planet = catFig?.planet?.takeIf { it.isNotBlank() } ?: fallback?.first ?: "Soleil"
          val keywordsText = catFig?.keywords?.takeIf { it.size >= 2 }?.take(3)?.joinToString(" • ")
            ?: fallback?.second
            ?: fig.classicalName
          val essence = catFig?.deepMeaning?.takeIf { it.length > 20 }?.take(96)?.trimEnd('.', ' ')?.plus("…")
            ?: fallback?.third
            ?: fig.nature.simpleExplanation
          FigureQuizOption(
            label = "$keywordsText • $planet",
            subLabel = essence,
            binaryCode = fig.binaryCode,
            rows = fig.rows,
          )
        }
        val targetCat = catalogByBinary[target.binaryCode]
        val targetFallback = builtInMeanings[target.binaryCode]
        val planetName = targetCat?.planet ?: targetFallback?.first ?: ""
        FigureQuizQuestion(
          id = id,
          targetBinary = target.binaryCode,
          figureName = displayTitle,
          aliasesLabel = aliasText,
          rows = target.rows,
          mode = FigureQuizMode.MEANING_AND_SYMBOLS,
          prompt = "Observez le glyphe ci-dessus : quelle signification traditionnelle et correspondance planétaire lui appartiennent ?",
          hintText = "Indice : Cette figure (${target.element.label}, ${target.nature.label}) est gouvernée par $planetName et repose en M${target.restingHouse}.",
          options = meaningOptions,
          correctIndex = correctChoiceIdx,
          explanation = "$rowExplain Planète : $planetName. ${targetCat?.deepMeaning ?: targetFallback?.third ?: ""}",
        )
      }
    }
  }

  private val builtInMeanings: Map<String, Triple<String, String, String>> = mapOf(
    "1121" to Triple("Mars", "Élan • Trahison/Ruse • Parole vive", "Youssouf : action rapide, parole tranchante et vigilance face aux promesses."),
    "1222" to Triple("Jupiter", "Joie • Clémence • Ouverture bénie", "Adama : paix du cœur, abondance spirituelle et issue heureuse."),
    "2111" to Triple("Nœud Nord", "Croissance • Entrée • Élévation", "Malejou : commencement propice, arrivée d'un bien et progression graduelle."),
    "2212" to Triple("Mercure", "Pureté • Clarté • Sagesse calme", "Albayada : lumière blanche, vérité morale, rectitude et protection divine."),
    "1111" to Triple("Lune", "Chemin • Voyage • Mouvement continu", "Tariki : route ouverte, déplacement, changement rapide ou étape de vie."),
    "1212" to Triple("Vénus", "Perte • Dépense • Lâcher-prise", "Ngansa : sortie de biens ou d'attachements, appel à éviter le gaspillage."),
    "2122" to Triple("Mars", "Ardeur • Colère • Épreuve rouge", "Lomara : feu intense, conflit ou bouleversement nécessitant maîtrise et Saraka."),
    "2221" to Triple("Saturne", "Peine • Gravité • Introspection", "Mankoussi : chagrin passager, retard ou secret enfoui appelant la patience."),
    "1122" to Triple("Soleil", "Victoire extérieure • Honneur • Appui", "Kalalaw : réussite par le mouvement, les appuis extérieurs ou le voyage."),
    "1221" to Triple("Saturne", "Royauté • Enceinte • Pouvoir assis", "Mansa Solomani : autorité, maîtrise de soi, limite ou responsabilité ferme."),
    "2112" to Triple("Mercure", "Union • Alliance • Contrat", "Badra Aliou : rencontre féconde, réconciliation, signature et association."),
    "2211" to Triple("Soleil", "Grande Fortune • Souveraineté • Réussite", "Nounkoro : succès solide à l'intérieur du foyer, prospérité et honneur."),
    "1112" to Triple("Nœud Sud", "Sortie • Clôture • Rupture nette", "Loussine : fin d'une situation, séparation ou nécessité de clore un cycle."),
    "1211" to Triple("Vénus", "Grâce • Parole • Jeunesse féminine", "Tontigui : douceur, charme, dialogue diplomatique et harmonie affective."),
    "2121" to Triple("Jupiter", "Gain • Acquisition • Richesse entrante", "Mori Zoumana : profit matériel, savoir acquis et croissance des ressources."),
    "2222" to Triple("Lune", "Foule • Assemblée • Miroir collectif", "Moussa : communauté, peuple, rassemblement et multiplicité des avis."),
  )

  private fun pickSmartDistractors(
    target: GeomanticFigure,
    allFigures: List<GeomanticFigure>,
    rng: kotlin.random.Random,
  ): List<GeomanticFigure> {
    val others = allFigures.filter { it.binaryCode != target.binaryCode }
    val targetSum = target.rows.sum()
    val reversedCode = target.rows.reversed().joinToString("")
    val oppositeCode = target.rows.joinToString("") { if (it == 1) "2" else "1" }

    val closeOnes = others.sortedByDescending { candidate ->
      var score = 0
      if (candidate.binaryCode == reversedCode) score += 5
      if (candidate.binaryCode == oppositeCode) score += 4
      if (candidate.rows.sum() == targetSum) score += 3
      if (candidate.rows[0] == target.rows[0]) score += 1
      if (candidate.nature == target.nature) score += 1
      score
    }
    val pool = closeOnes.take(6).shuffled(rng)
    return (pool + others.shuffled(rng))
      .distinctBy { it.binaryCode }
      .take(3)
  }

  private fun buildAttributeOptions(
    target: GeomanticFigure,
    rng: kotlin.random.Random,
  ): List<FigureQuizOption> {
    val isHuman = target.spiritRealm == FigureSpiritRealm.HUMAINE
    val otherGender = if (target.gender == FigureGender.MALE) FigureGender.FEMALE else FigureGender.MALE
    val otherRealm = if (isHuman) FigureSpiritRealm.DJINN else FigureSpiritRealm.HUMAINE
    val otherNature = GeomanticNature.entries.first { it != target.nature }
    val otherElement = GeomancyElement.entries.first { it != target.element }

    fun formatOpt(
      gender: FigureGender,
      realm: FigureSpiritRealm,
      nature: GeomanticNature,
      element: GeomancyElement,
      tag: String,
    ): FigureQuizOption {
      val m15 = if (realm == FigureSpiritRealm.HUMAINE) "apte en M15" else "absente de M15"
      return FigureQuizOption(
        label = "${gender.label} • ${realm.label} ($m15)",
        subLabel = "Mouvement ${nature.label} • Élément ${element.label}",
        binaryCode = tag,
        rows = target.rows,
      )
    }

    val candidates = listOf(
      formatOpt(target.gender, target.spiritRealm, target.nature, target.element, "CORRECT"),
      formatOpt(otherGender, target.spiritRealm, target.nature, target.element, "WRONG_1"),
      formatOpt(target.gender, otherRealm, otherNature, target.element, "WRONG_2"),
      formatOpt(target.gender, target.spiritRealm, otherNature, otherElement, "WRONG_3"),
    )
    return candidates.shuffled(rng)
  }
}
