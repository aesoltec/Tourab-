package com.example.domain

enum class GeomancyElement(val label: String) {
  FEU("Feu"),
  AIR("Air"),
  EAU("Eau"),
  TERRE("Terre");

  companion object {
    fun fromLabel(raw: String): GeomancyElement =
      entries.firstOrNull { it.label.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) }
        ?: TERRE
  }
}

enum class FigureNature(val label: String) {
  FAVORABLE("Favorable"),
  DEFAVORABLE("Défavorable"),
  MIXTE("Mixte"),
  NEUTRE("Neutre");

  companion object {
    fun fromLabel(raw: String): FigureNature =
      entries.firstOrNull { it.label.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) }
        ?: NEUTRE
  }
}

enum class FigureGender(val label: String) {
  MALE("Mâle"),
  FEMALE("Femelle");

  companion object {
    fun fromLabel(raw: String): FigureGender =
      entries.firstOrNull {
        it.label.equals(raw, ignoreCase = true) ||
          it.name.equals(raw, ignoreCase = true) ||
          raw.equals("Male", ignoreCase = true)
      } ?: MALE
  }
}

enum class FigureSpiritRealm(val label: String, val plainHint: String) {
  HUMAINE("Humaine", "Somme paire (4, 6 ou 8 pts) — peut siéger en M15 (le Juge)."),
  DJINN("Djinn", "Somme impaire (5 ou 7 pts) — monde invisible, ne siège jamais en M15.");

  companion object {
    fun fromLabel(raw: String): FigureSpiritRealm =
      entries.firstOrNull { it.label.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) }
        ?: HUMAINE
  }
}

enum class CastingMethod(val label: String) {
  SAND_TAP("Tracé sur sable"),
  QUICK_CAST("Tirage rapide"),
  MANUAL("Saisie des 4 Mères");

  companion object {
    fun fromName(raw: String): CastingMethod =
      entries.firstOrNull { it.name == raw } ?: QUICK_CAST
  }
}

data class GeomancyHouse(
  val number: Int,
  val traditionalName: String,
  val domain: String,
  val element: GeomancyElement,
  val description: String,
)

data class GeomancyFigure(
  val id: Int,
  val restingHouse: Int,
  val traditionalName: String,
  val bamanankanAliases: String,
  val classicalName: String,
  val binaryCode: String,
  val rows: List<Int>,
  val element: GeomancyElement,
  val polarity: String,
  val nature: FigureNature,
  val direction: String,
  val planet: String,
  val symbolColor: String,
  val keywords: List<String>,
  val deepMeaning: String,
  val traditionalSacrifice: String,
  val houseRoles: Map<Int, String> = emptyMap(),
  val gender: FigureGender = GeomanticFigure.defaultGenderFor(binaryCode),
  val spiritRealm: FigureSpiritRealm = GeomanticFigure.defaultSpiritRealmFor(rows),
)

data class PassationLink(
  val figure: GeomancyFigure,
  val houses: List<Int>,
  val explanation: String,
)

data class GeomancyChart(
  val housesFigures: Map<Int, GeomancyFigure>,
  val mothers: List<GeomancyFigure>,
  val daughters: List<GeomancyFigure>,
  val nieces: List<GeomancyFigure>,
  val rightWitness: GeomancyFigure,
  val leftWitness: GeomancyFigure,
  val judge: GeomancyFigure,
  val sentence: GeomancyFigure,
  val passations: List<PassationLink>,
)

data class MizanReport(
  val totalMothersPoints: Int,
  val judgePoints: Int,
  val isParityValid: Boolean,
  val incomingCount: Int,
  val outgoingCount: Int,
  val fixedOrMobileCount: Int,
  val rhythmSummary: String,
  val fixedCount: Int = 0,
  val mobileCount: Int = 0,
  val maleCount: Int = 0,
  val femaleCount: Int = 0,
  val humanCount: Int = 0,
  val djinnCount: Int = 0,
  val quartet1Points: Int = 24,
  val quartet2Points: Int = 24,
  val quartet3Points: Int = 24,
  val quartet4Points: Int = 24,
)

data class WayOfPointTrace(
  val sourceMotherHouse: Int,
  val sourceMotherName: String,
  val tracedPath: List<String>,
  val explanation: String,
)

data class SidqAlRamlReport(
  val witnessFigure: GeomancyFigure,
  val isTruthful: Boolean,
  val appearsInHouses: List<Int>,
  val summary: String,
)

data class NazarNutqReport(
  val nazar: GeomancyFigure,
  val nutq: GeomancyFigure,
  val ittisal: GeomancyFigure,
  val infisal: GeomancyFigure,
)

data class FourEssencesReport(
  val narAlNar: GeomancyFigure,
  val hawaAlHawa: GeomancyFigure,
  val maAlMa: GeomancyFigure,
  val turabAlTurab: GeomancyFigure,
  val summary: String,
)

data class GeomancyInterpretation(
  val question: String,
  val questionHouse: Int,
  val taskinUsed: TaskinType,
  val harmonyScore: Int,
  val verdictTitle: String,
  val verdictTone: FigureNature,
  val consultantAnalysis: String,
  val questionHouseAnalysis: String,
  val unionM1MqNote: String,
  val aspectAndAffinityNote: String,
  val headFootDiagnosis: String,
  val wayOfPoint: WayOfPointTrace,
  val mizanReport: MizanReport,
  val sidqReport: SidqAlRamlReport,
  val nazarNutqReport: NazarNutqReport,
  val fourEssencesReport: FourEssencesReport,
  val shaklaSynthesis: ShaklaSynthesisReport,
  val batinSummary: String,
  val batinHouses: Map<Int, GeomancyFigure>,
  val muddaEstimation: String,
  val taskinDisplacementNote: String,
  val witnessesAndJudgeSynthesis: String,
  val passationsInsights: List<String>,
  val elementalBalanceNote: String,
  val traditionalAdvice: String,
  val recommendedSacrifice: String,
  val compactSummary: String,
)

enum class AcademicRank(
  val index: Int,
  val title: String,
  val subtitle: String,
  val badgeLabel: String,
  val requiredXp: Int,
) {
  MATERNELLE(0, "Maternelle", "L'Éveil du Sable", "Apprenti du Trait", 0),
  PRIMAIRE(1, "Primaire", "Les 16 Figures Sacrées", "Lecteur des Signes", 150),
  COLLEGE(2, "Collège", "Maisons & Tasakîn", "Gardien des Maisons", 350),
  LYCEE(3, "Lycée", "Algèbre Sacrée & Mizan", "Calculateur du Thème", 600),
  LICENCE(4, "Licence", "Passations, Regards & Voie du Point", "Analyste du Sable", 900),
  MASTER(5, "Master", "Amitié, Dignités & Saraka", "Conseiller Spirituel", 1250),
  DOCTORAT(6, "Doctorat", "Maître Suprême (Soma / Karamoko)", "Docteur en Géomancie", 1650);

  companion object {
    fun fromIndex(index: Int): AcademicRank =
      entries.firstOrNull { it.index == index } ?: MATERNELLE
  }
}

data class QuizQuestion(
  val id: String,
  val prompt: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String,
  val figureBinaryHint: String? = null,
)

data class AcademyModule(
  val id: String,
  val rank: AcademicRank,
  val orderInRank: Int,
  val title: String,
  val durationLabel: String,
  val keyConcept: String,
  val bodyParagraphs: List<String>,
  val interactiveTip: String,
  val exampleFigureBinary: String? = null,
  val xpReward: Int = 50,
)
