package com.example.domain

/**
 * Nature standard de mouvement d'une figure géomantique selon la tradition :
 * Fixe, Mobile, Entrant ou Sortant.
 */
enum class GeomanticNature(val label: String, val simpleExplanation: String) {
  FIXE(
    label = "Fixe",
    simpleExplanation = "La situation reste stable, posée et durable.",
  ),
  MOBILE(
    label = "Mobile",
    simpleExplanation = "La situation bouge vite, évolue et ne reste pas en place.",
  ),
  ENTRANT(
    label = "Entrant",
    simpleExplanation = "Ce qui est annoncé arrive vers vous et s'installe dans la maison.",
  ),
  SORTANT(
    label = "Sortant",
    simpleExplanation = "Ce qui est annoncé sort vers l'extérieur, se diffuse ou s'éloigne.",
  );

  companion object {
    fun fromLabel(raw: String): GeomanticNature = when {
      raw.startsWith("Fixe", ignoreCase = true) -> FIXE
      raw.startsWith("Mobile", ignoreCase = true) -> MOBILE
      raw.startsWith("Entrant", ignoreCase = true) -> ENTRANT
      raw.startsWith("Sortant", ignoreCase = true) -> SORTANT
      else -> FIXE
    }
  }
}

/**
 * Définition standard des 16 figures géomantiques de base avec leurs
 * éléments (Feu, Air, Eau, Terre) et leur nature (Fixe, Mobile, Entrant, Sortant),
 * strictement d'après les manuscrits et la tradition d'Afrique de l'Ouest.
 */
data class GeomanticFigure(
  val id: Int,
  val traditionalName: String,
  val classicalName: String,
  val rows: List<Int>,
  val element: GeomancyElement,
  val nature: GeomanticNature,
  val restingHouse: Int,
  val gender: FigureGender,
  val spiritRealm: FigureSpiritRealm,
) {
  init {
    require(rows.size == 4 && rows.all { it == 1 || it == 2 }) {
      "Une figure géomantique doit avoir exactement 4 rangées de 1 ou 2 points."
    }
  }

  val binaryCode: String
    get() = rows.joinToString("") { it.toString() }

  val isSymmetric: Boolean
    get() = rows == rows.reversed()

  companion object {
    /**
     * Les 16 figures géomantiques selon la tradition ouest-africaine :
     * - 4 Feu, 4 Air, 4 Eau, 4 Terre
     * - 4 Mobiles (1xx1), 4 Fixes (2xx2), 4 Entrantes (2xx1), 4 Sortantes (1xx2)
     * - 8 Mâles (Tête ouverte à 1 pt : 1xxx) & 8 Femelles (Tête fermée à 2 pts : 2xxx)
     * - 8 Humaines (somme paire 4, 6, 8 pts : seules juges en M15) & 8 Djinns (somme impaire 5 ou 7 pts : invisibles en M15)
     */
    val standardSixteen: List<GeomanticFigure> = listOf(
      GeomanticFigure(1, "Youssouf", "Djanfa Almami (Puer)", listOf(1, 1, 2, 1), GeomancyElement.FEU, GeomanticNature.MOBILE, 1, FigureGender.MALE, FigureSpiritRealm.DJINN),
      GeomanticFigure(2, "Adama", "Laetitia (Al-Ahyan)", listOf(1, 2, 2, 2), GeomancyElement.AIR, GeomanticNature.SORTANT, 2, FigureGender.MALE, FigureSpiritRealm.DJINN),
      GeomanticFigure(3, "Malejou", "Malidjou (Caput Draconis)", listOf(2, 1, 1, 1), GeomancyElement.TERRE, GeomanticNature.ENTRANT, 3, FigureGender.FEMALE, FigureSpiritRealm.DJINN),
      GeomanticFigure(4, "Albayada", "Bayaro / Idrissa (Albus)", listOf(2, 2, 1, 2), GeomancyElement.EAU, GeomanticNature.FIXE, 4, FigureGender.FEMALE, FigureSpiritRealm.DJINN),
      GeomanticFigure(5, "Tariki", "Taliki (Via)", listOf(1, 1, 1, 1), GeomancyElement.EAU, GeomanticNature.MOBILE, 5, FigureGender.MALE, FigureSpiritRealm.HUMAINE),
      GeomanticFigure(6, "Ngansa", "Inzan (Amissio)", listOf(1, 2, 1, 2), GeomancyElement.FEU, GeomanticNature.SORTANT, 6, FigureGender.MALE, FigureSpiritRealm.HUMAINE),
      GeomanticFigure(7, "Lomara", "Rubeus (Al-Humrah)", listOf(2, 1, 2, 2), GeomancyElement.EAU, GeomanticNature.FIXE, 7, FigureGender.FEMALE, FigureSpiritRealm.DJINN),
      GeomanticFigure(8, "Mankoussi", "Mangouchi (Tristitia)", listOf(2, 2, 2, 1), GeomancyElement.TERRE, GeomanticNature.ENTRANT, 8, FigureGender.FEMALE, FigureSpiritRealm.DJINN),
      GeomanticFigure(9, "Kalalaw", "Fortuna Minor (Nusrah Kharijah)", listOf(1, 1, 2, 2), GeomancyElement.FEU, GeomanticNature.SORTANT, 9, FigureGender.MALE, FigureSpiritRealm.HUMAINE),
      GeomanticFigure(10, "Mansa Solomani", "Solomana (Carcer)", listOf(1, 2, 2, 1), GeomancyElement.TERRE, GeomanticNature.MOBILE, 10, FigureGender.MALE, FigureSpiritRealm.HUMAINE),
      GeomanticFigure(11, "Badra Aliou", "Badra Ali (Conjunctio)", listOf(2, 1, 1, 2), GeomancyElement.AIR, GeomanticNature.FIXE, 11, FigureGender.FEMALE, FigureSpiritRealm.HUMAINE),
      GeomanticFigure(12, "Nounkoro", "Nouhoun (Fortuna Major)", listOf(2, 2, 1, 1), GeomancyElement.TERRE, GeomanticNature.ENTRANT, 12, FigureGender.FEMALE, FigureSpiritRealm.HUMAINE),
      GeomanticFigure(13, "Loussine", "Lawsana (Cauda Draconis)", listOf(1, 1, 1, 2), GeomancyElement.FEU, GeomanticNature.SORTANT, 13, FigureGender.MALE, FigureSpiritRealm.DJINN),
      GeomanticFigure(14, "Tontigui", "Tontigui Garya (Puella)", listOf(1, 2, 1, 1), GeomancyElement.AIR, GeomanticNature.MOBILE, 14, FigureGender.MALE, FigureSpiritRealm.DJINN),
      GeomanticFigure(15, "Mori Zoumana", "Zoumana (Acquisitio)", listOf(2, 1, 2, 1), GeomancyElement.AIR, GeomanticNature.ENTRANT, 15, FigureGender.FEMALE, FigureSpiritRealm.HUMAINE),
      GeomanticFigure(16, "Moussa", "Jamati Moussa (Populus)", listOf(2, 2, 2, 2), GeomancyElement.EAU, GeomanticNature.FIXE, 16, FigureGender.FEMALE, FigureSpiritRealm.HUMAINE),
    )

    private val byBinary: Map<String, GeomanticFigure> = standardSixteen.associateBy { it.binaryCode }

    fun defaultGenderFor(binaryCode: String): FigureGender =
      if (binaryCode.isNotEmpty() && binaryCode[0] == '1') FigureGender.MALE else FigureGender.FEMALE

    fun defaultSpiritRealmFor(rows: List<Int>): FigureSpiritRealm =
      if (rows.sum() % 2 == 0) FigureSpiritRealm.HUMAINE else FigureSpiritRealm.DJINN

    fun fromBinaryCode(code: String): GeomanticFigure =
      byBinary[code] ?: error("Figure géomantique inconnue : $code")

    fun fromRows(rows: List<Int>): GeomanticFigure {
      require(rows.size == 4) { "Une figure requiert exactement 4 rangées." }
      val code = rows.joinToString("") { if (it % 2 != 0) "1" else "2" }
      return fromBinaryCode(code)
    }

    fun fromCatalogFigure(figure: GeomancyFigure): GeomanticFigure =
      byBinary[figure.binaryCode] ?: GeomanticFigure(
        id = figure.id,
        traditionalName = figure.traditionalName,
        classicalName = figure.classicalName,
        rows = figure.rows,
        element = figure.element,
        nature = GeomanticNature.fromLabel(figure.polarity),
        restingHouse = figure.restingHouse,
        gender = figure.gender,
        spiritRealm = figure.spiritRealm,
      )
  }
}
