package com.example.domain

enum class SandRowPhase {
  TRACING,
  PAIR_REDUCTION,
  VALIDATED,
}

data class SandMotherPrompt(
  val motherIndex: Int,
  val houseTitle: String,
  val elementFocus: String,
  val traditionalGuidance: String,
)

data class SandLineReduction(
  val strokeCount: Int,
  val pairCount: Int,
  val remainderDots: Int,
  val groupedRepresentation: String,
)

object SandExerciseEngine {

  val elementLineTitles: List<String> = listOf(
    "1. Feu (Tête)",
    "2. Air (Poitrine)",
    "3. Eau (Ventre)",
    "4. Terre (Pieds)",
  )

  val elementLineGuidance: List<String> = listOf(
    "Tracez librement une rafale de traits sur le sable pour la Tête (Feu), sans compter pendant le geste.",
    "Tracez la ligne de la Poitrine (Air) de droite à gauche en gardant l'intention claire.",
    "Tracez la ligne du Ventre (Eau) par touches régulières sur le sable.",
    "Tracez la ligne des Pieds (Terre) pour ancrer la figure dans le sol.",
  )

  val motherPrompts: List<SandMotherPrompt> = listOf(
    SandMotherPrompt(
      motherIndex = 0,
      houseTitle = "Mère 1 (M1) — Le Consultant & L'Âme",
      elementFocus = "Intention initiale face à l'Est",
      traditionalGuidance = "Formulez silencieusement votre question, puis tracez 4 lignes de traits rapides de droite à gauche pour faire naître la Première Mère.",
    ),
    SandMotherPrompt(
      motherIndex = 1,
      houseTitle = "Mère 2 (M2) — Les Biens & Ressources",
      elementFocus = "Subsistance et moyens d'action",
      traditionalGuidance = "Tracez les 4 lignes élémentaires de la Deuxième Mère sans chercher à contrôler la parité des traits.",
    ),
    SandMotherPrompt(
      motherIndex = 2,
      houseTitle = "Mère 3 (M3) — L'Entourage & Le Chemin",
      elementFocus = "Fratrie, déplacements et échanges",
      traditionalGuidance = "Poursuivez le traçage sur le sable pour les 4 rangées de la Troisième Mère, puis éliminez les paires deux à deux.",
    ),
    SandMotherPrompt(
      motherIndex = 3,
      houseTitle = "Mère 4 (M4) — Le Foyer & L'Assise",
      elementFocus = "Racines, patrimoine et issue profonde",
      traditionalGuidance = "Achevez les 4 dernières lignes pour sceller la Quatrième Mère et révéler les Filles dérivées.",
    ),
  )

  fun reduceStrokes(strokeCount: Int): SandLineReduction {
    val safeCount = strokeCount.coerceAtLeast(1)
    val remainder = if (safeCount % 2 != 0) 1 else 2
    val pairs = (safeCount - remainder) / 2
    val grouped = buildString {
      repeat(pairs) { append("[||] ") }
      append(if (remainder == 1) "• (1)" else "•• (2)")
    }.trim()
    return SandLineReduction(
      strokeCount = safeCount,
      pairCount = pairs,
      remainderDots = remainder,
      groupedRepresentation = grouped,
    )
  }

  fun resolveFigure(
    rows: List<Int>,
    figuresByBinary: Map<String, GeomancyFigure>,
  ): Pair<GeomanticFigure, GeomancyFigure?> {
    val normalized = if (rows.size == 4) {
      rows.map { if (it % 2 != 0) 1 else 2 }
    } else {
      listOf(1, 1, 1, 1)
    }
    val std = GeomanticFigure.fromRows(normalized)
    return std to figuresByBinary[std.binaryCode]
  }
}
