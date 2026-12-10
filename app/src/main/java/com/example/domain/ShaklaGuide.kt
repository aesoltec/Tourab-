package com.example.domain

enum class ShaklaVoice(val label: String, val plainHint: String) {
  PARLANTE(
    label = "Parlante (Natiqa)",
    plainHint = "S'exprime ouvertement, annonce des nouvelles ou ouvre le dialogue.",
  ),
  SILENCIEUSE(
    label = "Silencieuse (Samita)",
    plainHint = "Agit sans bruit, garde le secret ou retient sa parole.",
  ),
}

enum class ShaklaContainer(val label: String, val plainHint: String) {
  PLEINE(
    label = "Pleine & liée",
    plainHint = "Retient, rassemble et garde ce qui entre à l'intérieur.",
  ),
  VIDE(
    label = "Vide & déliée",
    plainHint = "Libère, laisse circuler ou dénoue ce qui était retenu.",
  ),
}

enum class ShaklaLevel(val label: String) {
  DEBUTANT("1. Débutant"),
  INTERMEDIAIRE("2. Intermédiaire"),
  AVANCE("3. Avancé"),
  MAITRE("4. Maître"),
}

data class ShaklaConceptSection(
  val id: String,
  val question: String,
  val shortAnswer: String,
  val details: List<String>,
)

data class ShaklaChartInfluenceRule(
  val id: String,
  val title: String,
  val rule: String,
  val concreteExample: String,
)

data class ShaklaProfile(
  val standardFigure: GeomanticFigure,
  val dotCount: Int,
  val dotWeightTitle: String,
  val dotWeightMeaning: String,
  val temperamentTitle: String,
  val temperamentMeaning: String,
  val voice: ShaklaVoice,
  val container: ShaklaContainer,
  val rhythmPhaseLabel: String,
  val isSymmetric: Boolean,
  val mirrorBinary: String,
  val oppositeBinary: String,
  val nazarBinary: String,
  val nutqBinary: String,
  val ittisalBinary: String,
  val infisalBinary: String,
  val chartInfluenceSummary: String,
  val recommendedTaskinUse: String,
  val gender: FigureGender,
  val spiritRealm: FigureSpiritRealm,
)

data class ShaklaChapter(
  val id: String,
  val order: Int,
  val level: ShaklaLevel,
  val title: String,
  val coreRule: String,
  val explanation: String,
  val everydayExample: String,
  val exampleBinary: String,
  val keyTakeaways: List<String>,
)

object ShaklaGuide {

  const val TOTAL_SHAKLAS = 16

  private val silentBinaries: Set<String> = setOf(
    "1221", // Mansa Solomani
    "2112", // Badra Aliou
    "2222", // Moussa
    "2111", // Malejou
    "2221", // Mankoussi
    "2211", // Nounkoro
    "2121", // Mori Zoumana
  )

  private val fullLinkedBinaries: Set<String> = setOf(
    "2111", // Malejou
    "2221", // Mankoussi
    "2211", // Nounkoro
    "1211", // Tontigui
    "2121", // Mori Zoumana
    "2222", // Moussa
    "2112", // Badra Aliou
  )

  val foundationSections: List<ShaklaConceptSection> = listOf(
    ShaklaConceptSection(
      id = "what_is_shakla",
      question = "1. Qu'est-ce qu'une Shakla ?",
      shortAnswer = "C'est le dessin de la figure à 4 étages (Feu, Air, Eau, Terre), à ne pas confondre avec la Maison (Bayt).",
      details = listOf(
        "Une Shakla (au pluriel : Ashkal) est la forme géométrique complète composée de 4 rangées superposées de haut en bas selon l'ordre naturel (Nahamt) : 1. Feu (Tête / intention), 2. Air (Poitrine / parole), 3. Eau (Ventre / liens et émotions), 4. Terre (Pieds / résultat concret).",
        "Chaque étage porte soit 1 point (trait ouvert, actif et direct), soit 2 points (trait fermé, posé et retenu).",
        "Différence essentielle : la Shakla est l'habitant ; le Bayt (Maison 1 à 16) est la case du tableau où cet habitant vient s'asseoir lors du tirage.",
      ),
    ),
    ShaklaConceptSection(
      id = "how_many_shaklas",
      question = "2. Combien existe-t-il de Shaklas ?",
      shortAnswer = "Exactement 16 Shaklas au total (2 × 2 × 2 × 2), jamais une de plus ni une de moins.",
      details = listOf(
        "Comme chacun des 4 étages n'accepte que 2 choix (1 point ou 2 points), toutes les combinaisons possibles forment un ensemble fermé de 16 figures.",
        "Leurs poids en points vont de 4 à 8 points : 1 figure à 4 pts (Tariki 1111), 4 figures à 5 pts, 6 figures à 6 pts, 4 figures à 7 pts, et 1 figure à 8 pts (Moussa 2222).",
        "Seules 4 figures restent identiques si on les retourne de haut en bas (les 4 symétriques ou Thawabit : 1111, 1221, 2112, 2222).",
      ),
    ),
    ShaklaConceptSection(
      id = "types_of_shakla",
      question = "3. Combien de types et de familles de Shaklas existe-t-il ?",
      shortAnswer = "Les 16 figures et les 16 maisons obéissent à un équilibre sacré parfait et strict :",
      details = listOf(
        "• 4 Éléments équilibrés (4 × 4 = 16) : 4 figures Feu (Youssouf, Ngansa, Kalalaw, Loussine), 4 Air (Adama, Badra Aliou, Tontigui, Mori Zoumana), 4 Eau (Albayada, Tariki, Lomara, Moussa) et 4 Terre (Malejou, Mankoussi, Mansa Solomani, Nounkoro).",
        "• 4 Natures de mouvement (4 × 4 = 16) : 4 Mobiles (1xx1 : Youssouf, Tariki, Mansa Solomani, Tontigui), 4 Fixes (2xx2 : Albayada, Lomara, Badra Aliou, Moussa), 4 Entrantes (2xx1 : Malejou, Mankoussi, Nounkoro, Mori Zoumana) et 4 Sortantes (1xx2 : Adama, Ngansa, Kalalaw, Loussine).",
        "• 4 Maisons élémentaires (4 × 4 = 16) : 4 Maisons Feu (M1, M5, M9, M13), 4 Maisons Air (M2, M6, M10, M14), 4 Maisons Eau (M3, M7, M11, M15) et 4 Maisons Terre (M4, M8, M12, M16).",
        "• 2 Genres équilibrés (8 + 8 = 16) : 8 figures Mâles à Tête ouverte (1 point au 1er rang : Djanfa Almami 1121, Adama 1222, Taliki 1111, Inzan 1212, Kalalaw 1122, Solomana 1221, Lawsana 1112, Tontigui Garya 1211) et 8 figures Femelles à Tête fermée (2 points au 1er rang : Malidjou 2111, Bayaro/Idrissa 2212, Lomara 2122, Mangouchi 2221, Badra Ali 2112, Nouhoun 2211, Zoumana 2121, Moussa 2222).",
        "• 2 Ordres spirituels (8 + 8 = 16) : 8 figures Humaines à somme PAIRE (seules capables de siéger en Maison 15 le Juge : 4 pts Taliki 1111 ; 6 pts Inzan 1212, Kalalaw 1122, Solomana 1221, Badra Ali 2112, Nouhoun 2211, Zoumana 2121 ; 8 pts Moussa 2222) et 8 figures Djinns à somme IMPAIRE (monde invisible, ne siègent jamais en Maison 15 : 5 pts Djanfa Almami 1121, Malidjou 2111, Tontigui 1211, Lawsana 1112 ; 7 pts Adama 1222, Bayaro 2212, Lomara 2122, Mangouchi 2221).",
        "• 2 Voix : 9 Parlantes et 7 Silencieuses ; 2 Contenants : 7 Pleines et 9 Vides ; 4 tempéraments de tête (11xx, 12xx, 21xx, 22xx).",
      ),
    ),
    ShaklaConceptSection(
      id = "purpose_of_shakla",
      question = "4. Dans quel but utilise-t-on les Shaklas ?",
      shortAnswer = "Pour comprendre la nature concrète de la réponse dans chaque maison du thème, sans contresens.",
      details = listOf(
        "Dire simplement « bon » ou « mauvais » ne suffit pas : les propriétés de la Shakla précisent si la situation entre ou sort, si elle va vite ou lentement, si elle reste secrète ou éclate au grand jour.",
        "Elles servent aussi à diagnostiquer les affaires pratiques : retrouver un objet caché (Khabiya : Pleine/Silencieuse vs Vide/Parlante), estimer une durée (Mudda), évaluer la sincérité d'une parole, ou choisir l'aumône adaptée (Saraka).",
      ),
    ),
    ShaklaConceptSection(
      id = "which_taskin",
      question = "5. Dans quel Taskin utilise-t-on les Shaklas ?",
      shortAnswer = "Les 16 Shaklas sont la matière première des 12 Tasakîn : on choisit le Taskin selon la question posée.",
      details = listOf(
        "Comme l'enseigne Al-Fulak al-Mashhun (p. 225), aucun Taskin unique n'est exclusif : tous organisent les mêmes 16 Shaklas sur 16 places de référence.",
        "• Bamanankan / Bazdah (2-7-4-8) : grille de base en Afrique de l'Ouest pour l'ensemble de la vie et des 16 maisons natales.",
        "• Al-Zanati / Al-Falak al-Dair : idéal pour comparer le Demandeur et l'Objet (Talib/Matlub), lire une pensée secrète (Damir) et estimer les durées.",
        "• Abdah Calculé (1-2-4-8) & Al-Abda (4–8 pts) : utilisés pour les objets cachés (Khabiya), les quantités et la densité énergétique.",
        "• Bazdah 360° (Quatuors élémentaires) : classe strictement en 4 Feu (M1–4), 4 Air (M5–8), 4 Eau (M9–12), 4 Terre (M13–16).",
        "• Al-Burooj (12 Signes), Al-Adhdad (Paires opposées) & Ayqa'gh (1-10-100-1000) : mariage/affinités, blocages à retourner et lettres/nombres.",
      ),
    ),
    ShaklaConceptSection(
      id = "shakla_procedure",
      question = "6. Quel est le procédé pratique pour lire une Shakla dans un thème ?",
      shortAnswer = "Suivez cette méthode en 5 étapes simples à chaque consultation :",
      details = listOf(
        "Étape 1 — Identifier la Shakla en Maison 1 (le Demandeur) et dans la Maison de la question Mq (ex. M2 argent, M7 union, M10 travail).",
        "Étape 2 — Lire sa fiche complète : son nom, ses 4 rangées (Tête → Pieds), sa nature (Entrante, Sortante, Fixe, Mobile), sa voix (Parlante/Silencieuse), son contenant (Pleine/Vide) et son poids (4 à 8 pts).",
        "Étape 3 — Croiser la Shakla avec sa Maison : vérifier si son mouvement aide ou nuit au domaine (ex. Sortante chasse la maladie en M6 mais vide la bourse en M2) et situer si elle est en pilier Awtad (Présent), Ma Yali (Futur) ou Sawaqit (Passé).",
        "Étape 4 — Mesurer les liens : entente entre l'élément de M1 et celui de Mq, distance depuis la maison natale de la figure dans le Taskin choisi, et répétitions (passations) jusqu'aux Témoins (M13, M14) et au Juge (M15).",
        "Étape 5 — En cas d'hésitation ou si la figure attendue manque, observer les 4 transformations d'étage (Nazar, Nutq, Ittisal, Infisal) et la couche cachée (Batin) pour révéler le dessous de l'affaire.",
      ),
    ),
    ShaklaConceptSection(
      id = "shakla_advantages",
      question = "7. Quels sont les avantages de la méthode Shakla ?",
      shortAnswer = "Un seul tirage devient beaucoup plus précis, nuancé et complet, sans multiplier les tirages.",
      details = listOf(
        "• Évite de refaire plusieurs tableaux pour une même demande : grâce au Regard (Nazar), à la Parole (Nutq), au Lien (Ittisal), à la Clôture (Infisal) et au miroir, une Shakla livre ses sous-couches.",
        "• Supprime les lectures mécaniques : on comprend pourquoi une figure réputée « difficile » devient utile en M6/M12, et pourquoi une figure « douce » mais fuyante peut faire perdre un gain en M2.",
        "• Réunit sens symbolique, vitesse d'exécution, niveau de discrétion et conseil concret dans une seule lecture cohérente.",
      ),
    ),
    ShaklaConceptSection(
      id = "shakla_synthesis_methods",
      question = "8. Quelles sont les Shaklas de synthèse originales pour décrire une personne ou une chose ?",
      shortAnswer = "Combiner toutes les 16 maisons donne toujours M16 (car M1⊕…⊕M15 = Moussa 2222) ; les manuscrits emploient donc des extractions sélectives.",
      details = listOf(
        "• Théorème de la cascade M1–M16 : si l'on combine par paires élémentaires Feu mxAB1 = (M1⊕M5)⊕(M9⊕M13), Air mxAB2 = (M2⊕M6)⊕(M10⊕M14), Eau mxAB3 = (M3⊕M7)⊕(M11⊕M15), Terre mxAB4 = (M4⊕M8)⊕(M12⊕M16), puis mxc1⊕mxc2 (ou la parité de chaque rangée sur les 16 maisons), on retrouve mathématiquement toujours M16 — car M1⊕…⊕M15 = 2222 (Moussa). En revanche, les 4 sommes élémentaires partielles mxAB1..4 restent distinctes et très instructives !",
        "• Portrait par Éléments Ouverts (Ṣifat al-Maṭlūb — Al-Fulak p. 246) : on compte combien de rangées restent ouvertes (1 pt) dans M1..M15 pour chaque élément ; tout rang ≥ 8/15 s'ouvre à 1 pt, révélant la Shakla qui décrit la personne ou l'objet.",
        "• 4 Essences Pures (Manbaʿ / Al-Fulak pp. 77–79, 304) : Nār (Feu de 1,5,9,13), Hawāʾ (Air de 2,6,10,14), Māʾ (Eau de 3,7,11,15), Turāb (Terre de 4,8,12,16) + leur synthèse (Nār⊕Hawāʾ)⊕(Māʾ⊕Turāb).",
        "• Autres Shaklas canoniques : Silsila diagonale (M1[1], M2[2], M3[3], M4[4]), Awtād (M1⊕M4⊕M7⊕M10), Mā Yālī (M2⊕M5⊕M8⊕M11), Sawāqiṭ (M3⊕M6⊕M9⊕M12), Afrād (maisons impaires) vs Azwāj (maisons paires), ʿĀqibat al-Raml ((M1⊕M12)⊕(M8⊕M9)), ʿĀqibat al-Sāʾil ((M1⊕M7)⊕(M5⊕M10)), Basīṭ/Murakkab et Dāʾirat al-Raml (4 triangles directionnels : Est Feu, Nord Eau, Sud Terre, Ouest Air).",
      ),
    ),
  )

  val chartInfluenceRules: List<ShaklaChartInfluenceRule> = listOf(
    ShaklaChartInfluenceRule(
      id = "house_cross",
      title = "1. Le croisement Shakla × Maison (le sens peut s'inverser)",
      rule = "Une Shakla ne se juge jamais seule : son mouvement (Entrant, Sortant, Fixe, Mobile) réagit directement avec le sens de la maison qui la reçoit.",
      concreteExample = "Ngansa ou Loussine (Sortantes) en M2 font sortir l'argent, mais en M6 ou M12 elles font sortir la maladie ou les obstacles ! Inversement, une figure Entrante retient l'argent en M2 mais peut retenir un mal en M6.",
    ),
    ShaklaChartInfluenceRule(
      id = "awtad_tempo",
      title = "2. Temps et force : Piliers (Awtad), Suivantes et Cadentes",
      rule = "La place de la maison règle la puissance et le moment où la Shakla se manifeste.",
      concreteExample = "En M1, M4, M7, M10 (Awtad) : effet immédiat et très fort au présent. En M2, M5, M8, M11 (Ma Yali) : la chose se prépare pour bientôt. En M3, M6, M9, M12 (Sawaqit) : l'effet recule, appartient au passé ou demande plus d'effort.",
    ),
    ShaklaChartInfluenceRule(
      id = "taskin_displacement",
      title = "3. Force doublée chez soi & pas dans le Taskin",
      rule = "On compte combien de maisons séparent la maison où apparaît la Shakla de sa maison natale dans le Taskin actif.",
      concreteExample = "Quand Adama tombe en M2 (sa maison en Bamanankan), elle parle avec une force doublée. À 5 ou 9 pas, elle soutient ; à 6, 8 ou 12 pas, elle signale un retard ; à 7 pas, elle met face-à-face.",
    ),
    ShaklaChartInfluenceRule(
      id = "passation_flow",
      title = "4. Passation (répétition d'une même Shakla)",
      rule = "Lorsqu'une même Shakla se répète entre deux maisons (ex. M1 → M7 → M13), elle crée un fil conducteur direct entre deux personnes ou deux étapes.",
      concreteExample = "La même Shakla en M2 (finances) et en M10 (travail) montre que la chance matérielle vient directement de l'activité professionnelle.",
    ),
    ShaklaChartInfluenceRule(
      id = "elemental_harmony",
      title = "5. Entente des Éléments entre M1 et la Maison visée",
      rule = "On compare l'élément de la Shakla du Demandeur (M1) avec celui de la Shakla de l'Objet (Mq).",
      concreteExample = "Feu + Air ou Eau + Terre créent une alliance naturelle qui facilite le succès. Feu + Eau ou Air + Terre créent une tension qui exige patience, dialogue et compromis.",
    ),
    ShaklaChartInfluenceRule(
      id = "judge_and_hidden",
      title = "6. Témoins, Juge (M15) et 4 Actions cachées",
      rule = "Les Témoins (M13 passé/causes, M14 futur/tendance), le Juge M15 (toujours pair : 4, 6 ou 8 pts) et les 4 Transformations éclairent le verdict final.",
      concreteExample = "Si le Juge pèse 8 points (Moussa), le résultat implique un accord collectif ou large ; si la figure cherchée manque dans le thème, on observe ses 4 transformations (Nazar, Nutq, Ittisal, Infisal) et le Batin caché.",
    ),
    ShaklaChartInfluenceRule(
      id = "person_object_sifat",
      title = "7. Décrire une personne ou une chose (Ṣifāt al-Insān & Naʿt al-Ashyāʾ)",
      rule = "Chaque Shakla décrit une morphologie, un caractère, un métier, ainsi qu'une forme d'objet, couleur, matière et direction.",
      concreteExample = "Le Portrait par Éléments Ouverts (Al-Fulak p. 246), Awtād (M1⊕M4⊕M7⊕M10) ou M7 donnent la figure descriptive : par ex. Albayada (2212) indique un teint clair, calme, ou un objet blanc/argenté au Nord ; Djanfa Almami (1121) indique une stature élancée, énergique, ou un objet long/tranchant à l'Est.",
    ),
  )

  fun analyze(rows: List<Int>): ShaklaProfile {
    require(rows.size == 4) { "Une Shakla comporte exactement 4 rangées." }
    val normalized = rows.map { if (it % 2 != 0) 1 else 2 }
    val figure = GeomanticFigure.fromRows(normalized)
    val binary = figure.binaryCode
    val dotCount = normalized.sum()

    val (weightTitle, weightMeaning) = when (dotCount) {
      4 -> "4 points — Passage rapide" to "Tout circule et se transforme vite ; rien ne reste bloqué."
      5 -> "5 points — Mouvement et élan" to "Figure dynamique qui lance l'action ou un changement."
      6 -> "6 points — Équilibre et ressources" to "Figure médiane liée aux échanges, aux biens et aux moyens."
      7 -> "7 points — Personne et caractère" to "Figure dense qui reflète l'état intérieur ou moral."
      else -> "8 points — Plénitude et aboutissement" to "Somme maximale : grand rassemblement ou résultat complet."
    }

    val headPrefix = binary.take(2)
    val (tempTitle, tempMeaning) = when (headPrefix) {
      "11" -> "Ouverte et active" to "Tête et poitrine sont dégagées (1-1) : l'élan est direct, visible et rapide."
      "12" -> "Éclairée et posée" to "Tête vive mais poitrine calme (1-2) : clarté d'esprit, mesure et sérénité."
      "21" -> "Intérieure et agitée" to "Tête contenue mais souffle vif (2-1) : émotion forte ou tension avant d'agir."
      else -> "Fermée et calme" to "Tête et poitrine posées (2-2) : réserve, prudence, silence ou stabilité profonde."
    }

    val voice = if (binary in silentBinaries) ShaklaVoice.SILENCIEUSE else ShaklaVoice.PARLANTE
    val container = if (binary in fullLinkedBinaries) ShaklaContainer.PLEINE else ShaklaContainer.VIDE

    val phase = when (figure.element) {
      GeomancyElement.FEU, GeomancyElement.AIR -> "Jour & léger (impulsion rapide et extérieure)"
      GeomancyElement.EAU, GeomancyElement.TERRE -> "Nuit & dense (ancrage profond et durable)"
    }

    val isSymmetric = normalized == normalized.reversed()
    val mirrorBinary = normalized.reversed().joinToString("")
    val oppositeBinary = normalized.joinToString("") { if (it == 1) "2" else "1" }

    return ShaklaProfile(
      standardFigure = figure,
      dotCount = dotCount,
      dotWeightTitle = weightTitle,
      dotWeightMeaning = weightMeaning,
      temperamentTitle = tempTitle,
      temperamentMeaning = tempMeaning,
      voice = voice,
      container = container,
      rhythmPhaseLabel = phase,
      isSymmetric = isSymmetric,
      mirrorBinary = mirrorBinary,
      oppositeBinary = oppositeBinary,
      nazarBinary = flipRow(normalized, 0),
      nutqBinary = flipRow(normalized, 1),
      ittisalBinary = flipRow(normalized, 2),
      infisalBinary = flipRow(normalized, 3),
      chartInfluenceSummary = chartInfluenceFor(binary),
      recommendedTaskinUse = recommendedTaskinFor(binary),
      gender = figure.gender,
      spiritRealm = figure.spiritRealm,
    )
  }

  fun analyzeBinary(binaryCode: String): ShaklaProfile =
    analyze(binaryCode.map { if (it == '1') 1 else 2 })

  fun allSixteenProfiles(): List<ShaklaProfile> =
    GeomanticFigure.standardSixteen.map { analyze(it.rows) }

  private fun chartInfluenceFor(binaryCode: String): String = when (binaryCode) {
    "1121" -> "En M1 ou M10 : courage et initiative rapide ; en M2 : argent qui entre puis se dépense vite ; en M7 : partenaire vif mais exigeant maîtrise de soi."
    "1222" -> "En M2 (maison natale) ou M10 : grande chance, joie et ouverture ; en M6 : guérison rapide ; en M7 : union heureuse et accord franc."
    "2111" -> "Entrante forte : attire un début solide en M1, M2 ou M10 ; dans un objet perdu, indique qu'il est resté en place à l'abri."
    "2212" -> "Apaise toute maison tendue : clarté d'esprit en M1, paix du foyer en M4 (sa demeure), vérité et dialogue apaisé en M7 ou M15."
    "1111" -> "Met le thème en mouvement : accélère voyages (M3, M9), échanges en M2 et changements en M10 ; en M15 (Juge), rien ne reste figé."
    "1212" -> "Sortante : fait perdre en M2 (prudence sur les dépenses), mais en M6 (sa demeure) ou M12 elle chasse la maladie et les blocages !"
    "2122" -> "Forte tension passionnelle : alerte conflit en M7 (sa demeure) ou M3 ; demande de garder son sang-froid et d'agir avec tact."
    "2221" -> "Ralentit et alourdit la maison occupée : retards en M10 ou M2, fatigue en M6 ; en M8 ou M12, invite à la patience et au recul."
    "1122" -> "Apporte une aide extérieure rapide et honnête : utile en M9 (voyages/études), M11 (appuis) et M10 pour un soutien ponctuel."
    "1221" -> "Fixe et silencieuse : retient solidement biens (M2) et secrets ; excellente pour le pouvoir en M10 (sa demeure), freine un départ en M9."
    "2112" -> "Figure de liaison et d'accord : favorise mariages, contrats (M7), retrouvailles (M3, M11 sa demeure) et réconciliation entre M1 et Mq."
    "2211" -> "Grande fortune entrante : protège puissamment même les maisons d'épreuve (M12 sa demeure, M6, M8) et consolide l'issue en M15."
    "1112" -> "Sortante de clôture : ferme une étape ; à éviter pour garder en M2, mais très utile en M6 ou M12 pour expulser un souci ou une dette."
    "1211" -> "Entrante, douce et pécuniaire : favorise l'arrivée d'argent (M2), les ventes, les accords agréables (M7) et la grâce relationnelle."
    "2121" -> "Acquisition légitime : excellente en M2 (gains), M10 (promotion) et M15 (sa demeure en Bamanankan) pour confirmer la récolte."
    else -> "Miroir collectif (8 pts) : en M15 (Juge) ou M16 (Sentence), Moussa reflète l'entente de l'ensemble du thème et rassemble les avis."
  }

  private fun recommendedTaskinFor(binaryCode: String): String = when (binaryCode) {
    "1121", "1222", "2111", "2212" -> "Piliers initiaux (M1–M4) en Bamanankan / Bazdah et Quatuor Feu en Bazdah 360°."
    "1111", "1212", "2122", "2221" -> "Cycle de mouvement, d'épreuve et de changement (M5–M8) ; clé en Al-Adhdad (paires opposées)."
    "1122", "1221", "2112", "2211" -> "Voyages, autorité, amis et protection (M9–M12) ; références majeures en Al-Zanati et Al-Burooj."
    else -> "Clôture, gains, Juge et Sentence (M13–M16) ; poids élevé en Al-Abda (6–8 pts) et calculs de durée Al-Mudda."
  }

  private fun flipRow(rows: List<Int>, rowIndex: Int): String =
    rows.mapIndexed { idx, value ->
      if (idx == rowIndex) {
        if (value == 1) 2 else 1
      } else {
        value
      }
    }.joinToString("")

  val chapters: List<ShaklaChapter> = listOf(
    ShaklaChapter(
      id = "shakla_1",
      order = 1,
      level = ShaklaLevel.DEBUTANT,
      title = "Qu'est-ce qu'une Shakla ? (Les 4 étages Nahamt)",
      coreRule = "La Shakla est le dessin à 4 étages de la figure ; le Bayt est la maison (1 à 16) où elle habite.",
      explanation = "En géomancie, il ne faut jamais confondre la figure elle-même (appelée Shakla) et sa place dans le tableau (appelée Maison ou Bayt). Chaque Shakla empile 4 étages du plus léger en haut au plus solide en bas : Feu (Tête, ligne 1), Air (Poitrine, ligne 2), Eau (Ventre, ligne 3) et Terre (Pieds, ligne 4). Chaque étage porte 1 point (ouvert/actif) ou 2 points (fermé/posé).",
      everydayExample = "Dans Tariki (1-1-1-1), chaque étage est ouvert (1 point) : le chemin est libre de la tête jusqu'aux pieds.",
      exampleBinary = "1111",
      keyTakeaways = listOf(
        "1 point = trait ouvert, direct et actif ; 2 points = trait double, fermé et posé.",
        "Ordre naturel des étages (Nahamt) : 1. Feu (Tête) → 2. Air (Poitrine) → 3. Eau (Ventre) → 4. Terre (Pieds).",
        "Ne jamais confondre la figure (Shakla) avec la case (Bayt) qui l'accueille.",
      ),
    ),
    ShaklaChapter(
      id = "shakla_2",
      order = 2,
      level = ShaklaLevel.DEBUTANT,
      title = "Combien en existe-t-il & lire la Tête et les Pieds",
      coreRule = "Il existe exactement 16 Shaklas (2×2×2×2) ; la Tête (11, 12, 21, 22) donne le tempérament, la ligne 1 contre la ligne 4 montre l'élan.",
      explanation = "Avec 4 étages à 2 états chacun, on obtient 16 figures au total — jamais plus, jamais moins. Pour reconnaître une Shakla au premier coup d'œil, regardez d'abord les deux premiers étages (Feu et Air) : 11xx (ouverte et active), 12xx (éclairée et posée), 21xx (intérieure et agitée), 22xx (fermée et calme). Comparez ensuite la Tête et les Pieds pour savoir si la chose arrive (Entrante) ou part (Sortante).",
      everydayExample = "Adama (1-2-2-2) a une tête ouverte (1) sur une base calme (2) : visage clair et joie qui rayonne vers l'extérieur (Sortante).",
      exampleBinary = "1222",
      keyTakeaways = listOf(
        "16 Shaklas forment tout l'alphabet complet de la géomancie.",
        "11xx : ouverte/active • 12xx : éclairée/posée • 21xx : intérieure/agitée • 22xx : fermée/calme.",
        "Une pointe (1) vers le bas attire et retient (Entrante) ; une pointe en haut diffuse et libère (Sortante).",
      ),
    ),
    ShaklaChapter(
      id = "shakla_3",
      order = 3,
      level = ShaklaLevel.DEBUTANT,
      title = "Les 5 Équilibres Parfaits : Éléments, Natures, Maisons, Genres & Ordres",
      coreRule = "Exactement 4 Feu, 4 Air, 4 Eau, 4 Terre ; 4 Fixes, 4 Mobiles, 4 Entrantes, 4 Sortantes ; 4 Maisons par élément ; 8 Mâles (1xxx) & 8 Femelles (2xxx) ; 8 Humaines (paires : seules en M15) & 8 Djinns (impaires).",
      explanation = "Dans la science géomantique traditionnelle, chaque dimension est strictement équilibrée : 4 figures par élément (Feu, Air, Eau, Terre), 4 mouvements (1xx1 Mobile, 2xx2 Fixe, 2xx1 Entrante, 1xx2 Sortante), 4 maisons par élément (M1,5,9,13 Feu ; M2,6,10,14 Air ; M3,7,11,15 Eau ; M4,8,12,16 Terre). Pour le genre, la Tête (1er rang) détermine tout : 1 point donne les 8 figures Mâles (Djanfa Almami, Adama, Taliki, Inzan, Kalalaw, Solomana, Lawsana, Tontigui Garya) ; 2 points donnent les 8 figures Femelles (Malidjou, Bayaro/Idrissa, Lomara, Mangouchi, Badra Ali, Nouhoun, Zoumana, Moussa). Enfin, la somme des points sépare les 8 figures Humaines paires (4 pts Taliki, 6 pts Inzan/Kalalaw/Solomana/Badra Ali/Nouhoun/Zoumana, 8 pts Moussa — seules capables de siéger en M15 le Juge) et les 8 figures Djinns impaires (5 pts Djanfa Almami/Malidjou/Tontigui/Lawsana ; 7 pts Adama/Bayaro/Lomara/Mangouchi — monde invisible, ne siègent jamais en M15).",
      everydayExample = "Djanfa Almami (1-1-2-1) est Mâle (tête à 1 point), Mobile (1xx1), Feu et d'ordre Djinn (5 points impairs : ne peut jamais siéger en M15).",
      exampleBinary = "1121",
      keyTakeaways = listOf(
        "4 figures par élément : 4 Feu, 4 Air, 4 Eau, 4 Terre.",
        "4 figures par mouvement : 4 Mobiles (1xx1), 4 Fixes (2xx2), 4 Entrantes (2xx1), 4 Sortantes (1xx2).",
        "4 maisons par élément : 4 Feu (M1,5,9,13), 4 Air (M2,6,10,14), 4 Eau (M3,7,11,15), 4 Terre (M4,8,12,16).",
        "8 figures Mâles (tête 1 pt : 1xxx) & 8 figures Femelles (tête 2 pts : 2xxx).",
        "8 Humaines paires (seules en M15 : 4, 6 ou 8 pts) & 8 Djinns impaires (5 ou 7 pts, jamais en M15).",
      ),
    ),
    ShaklaChapter(
      id = "shakla_4",
      order = 4,
      level = ShaklaLevel.INTERMEDIAIRE,
      title = "Voix (Parlante / Silencieuse), Contenant & Poids (4–8 pts)",
      coreRule = "9 Parlantes vs 7 Silencieuses ; 7 Pleines vs 9 Vides ; poids total de 4 à 8 points.",
      explanation = "Les maîtres observent comment la figure s'exprime : les 7 Silencieuses (les 4 Entrantes pures plus Mansa Solomani, Badra Aliou, Moussa) gardent le secret, tandis que les 9 Parlantes annoncent ou discutent. Côté contenant, 7 Pleines retiennent et lient, et 9 Vides libèrent. Enfin, additionner tous les points (de 4 à 8) mesure la densité : 4 passage, 5 élan, 6 moyens, 7 personne, 8 plénitude.",
      everydayExample = "Pour un objet égaré, Malejou (2-1-1-1, Pleine et Silencieuse, 5 pts) indique souvent qu'il n'est pas sorti de son lieu d'origine.",
      exampleBinary = "2111",
      keyTakeaways = listOf(
        "Silencieuses (7) = discret, caché ; Parlantes (9) = visible, dit tout haut.",
        "Pleines (7) = retient ; Vides (9) = dénoue et laisse partir.",
        "Poids : 4 (1 fig.), 5 (4 fig.), 6 (6 fig.), 7 (4 fig.), 8 (1 fig. : Moussa).",
      ),
    ),
    ShaklaChapter(
      id = "shakla_5",
      order = 5,
      level = ShaklaLevel.INTERMEDIAIRE,
      title = "Dans quel but et dans quel Taskin utilise-t-on les Shaklas ?",
      coreRule = "On utilise les Shaklas dans les 12 Tasakîn : on choisit la grille selon la question (vie, duel, durée, objet caché).",
      explanation = "Le but d'étudier les Shaklas est de donner une lecture concrète et nuancée de n'importe quel sujet. Ces mêmes 16 Shaklas sont rangées dans 12 grands classements appelés Tasakîn : Bamanankan/Bazdah pour la lecture générale, Al-Zanati pour les face-à-face et pensées cachées, Abdah (1-2-4-8) pour les objets cachés et quantités, Al-Mudda pour les délais, Bazdah 360° pour les 4 éléments purs, Al-Burooj pour les liens et Al-Adhdad pour retourner un blocage.",
      everydayExample = "Pour dater un événement (« Quand ? »), on repère la Shakla de la question dans le Taskin Al-Mudda et on lit son nombre triangulaire.",
      exampleBinary = "2121",
      keyTakeaways = listOf(
        "Al-Fulak al-Mashhun rappelle qu'aucun Taskin unique n'enferme les 16 Shaklas : chacun éclaire un angle précis.",
        "Bamanankan / Bazdah (2-7-4-8) sert de repère central pour la maison natale de chaque Shakla.",
        "Bazdah 360° regroupe exactement 4 Feu, 4 Air, 4 Eau et 4 Terre par quatuors.",
      ),
    ),
    ShaklaChapter(
      id = "shakla_6",
      order = 6,
      level = ShaklaLevel.AVANCE,
      title = "Procédé & Avantages : Comment la Shakla modifie le sens d'une Maison",
      coreRule = "Une même Shakla change d'effet selon la Maison occupée : en M2 elle touche l'argent, en M6 elle agit sur la santé.",
      explanation = "Le grand avantage de la méthode Shakla est d'éviter les jugements rigides. Procédé : (1) observer M1 et la maison de la question Mq, (2) croiser mouvement (Entrant/Sortant/Fixe) et sens de la maison, (3) vérifier si la maison est un pilier Awtad (Présent fort : M1,4,7,10), Suivante Ma Yali (Futur : M2,5,8,11) ou Cadente Sawaqit (Passé/recul : M3,6,9,12).",
      everydayExample = "Ngansa (1-2-1-2, Sortante) avertit d'une dépense en M2, mais en M6 (sa maison) elle devient favorable car elle chasse la maladie.",
      exampleBinary = "1212",
      keyTakeaways = listOf(
        "Sortante en M2 fait fuir les ressources, mais en M6 ou M12 elle expulse la maladie ou l'ennui.",
        "Entrante en M2 garde l'argent, mais en M6 peut installer un malaise durable.",
        "Awtad = Présent immédiat ; Ma Yali = Futur proche ; Sawaqit = Passé ou atténuation.",
      ),
    ),
    ShaklaChapter(
      id = "shakla_7",
      order = 7,
      level = ShaklaLevel.AVANCE,
      title = "Les 4 Transformations (Nazar, Nutq, Ittisal, Infisal) & l'Opposée",
      coreRule = "Basculer un seul étage révèle le Regard, la Parole, le Lien et la Clôture ; inverser les 4 donne le contraire exact.",
      explanation = "Pour ne pas avoir à refaire un nouveau thème à chaque détail, les traités enseignent 4 gestes sur une Shakla en inversant un seul étage (1↔2) : le 1er étage donne Nazar (le Regard/intention), le 2e donne Nutq (la Parole), le 3e donne Ittisal (le Lien/union), le 4e donne Infisal (la Clôture/séparation). Retourner haut↔bas donne le miroir ; inverser tous les 4 rangs donne l'opposée (Al-Adhdad).",
      everydayExample = "À partir de Tariki (1111) : Nazar = Malejou (2111), Nutq = Tontigui (1211), Ittisal = Youssouf (1121), Infisal = Loussine (1112).",
      exampleBinary = "1121",
      keyTakeaways = listOf(
        "Avantage majeur : une seule Shakla livre ce qui est pensé, dit, relié et conclu.",
        "Nazar (1er rang) = Regard ; Nutq (2e) = Parole ; Ittisal (3e) = Lien ; Infisal (4e) = Clôture.",
        "Inverse complet (1↔2 sur les 4 rangs) révèle le remède ou la bascule dans Al-Adhdad.",
      ),
    ),
    ShaklaChapter(
      id = "shakla_8",
      order = 8,
      level = ShaklaLevel.MAITRE,
      title = "Influence globale sur le thème : Passations, Alliance, Juge & Batin",
      coreRule = "La lecture finale croise l'entente M1↔Mq, la distance dans le Taskin, les répétitions, le Juge M15 et le Batin.",
      explanation = "Au niveau Maître, la Shakla gouverne toute l'architecture du thème. On regarde : (1) l'alliance élémentaire entre M1 et Mq (Feu+Air et Eau+Terre s'aident ; Feu+Eau et Air+Terre freinent), (2) si la Shakla occupe sa demeure natale (force doublée) ou quel aspect la relie, (3) les passations (répétitions d'une même Shakla entre maisons), (4) les Témoins M13–M14, le Juge M15 (poids toujours pair : 4, 6 ou 8 pts) et la couche cachée Batin.",
      everydayExample = "Si Badra Aliou (2-1-1-2) se répète entre M1, M7 et M13, l'alliance entre le demandeur et son partenaire est le fil central du verdict.",
      exampleBinary = "2112",
      keyTakeaways = listOf(
        "Feu + Air = alliance rapide ; Eau + Terre = alliance solide et durable.",
        "Le Juge (M15) porte toujours une Shakla à somme paire (4, 6 ou 8 points) : c'est la preuve du Mizan.",
        "Si la figure cherchée manque dans le thème visible, elle s'observe via ses transformations ou le Batin.",
      ),
    ),
    ShaklaChapter(
      id = "shakla_9",
      order = 9,
      level = ShaklaLevel.MAITRE,
      title = "Shaklas de Synthèse & Description (Personne / Chose)",
      coreRule = "M1⊕…⊕M15 donne toujours Moussa (2222), donc combiner toutes les 16 maisons redonne M16 ; les maîtres utilisent les 4 quarts mxAB1..4, les 4 Essences, Awtād, Afrād/Azwāj et le Portrait d'Al-Fulak (p. 246).",
      explanation = "Si l'on additionne en cascade les 4 groupes élémentaires — Feu (M1,5,9,13 → mxAB1), Air (M2,6,10,14 → mxAB2), Eau (M3,7,11,15 → mxAB3) et Terre (M4,8,12,16 → mxAB4) — les résultats intermédiaires mxAB1..4, mxc1 et mxc2 sont uniques à chaque thème. En revanche, leur réunion finale F = mxc1⊕mxc2 (comme la somme des rangées des 16 maisons) retombe toujours sur M16 car M1⊕…⊕M15 = 2222. Pour obtenir une véritable Shakla de description (personne ou objet), les traités emploient : le Portrait par Éléments Ouverts (compter les rangs à 1 pt ≥ 8/15), les 4 Essences Pures (Nār, Hawāʾ, Māʾ, Turāb), Awtād (M1⊕M4⊕M7⊕M10), Silsila diagonale, Afrād vs Azwāj, et ʿĀqibat al-Raml.",
      everydayExample = "Si la rangée Feu s'ouvre 10 fois/15, Air 6/15, Eau 9/15 et Terre 5/15, on obtient 1-2-1-2 (Ngansa) pour décrire la personne ou l'objet.",
      exampleBinary = "1212",
      keyTakeaways = listOf(
        "M1⊕…⊕M15 = Moussa (2222) pour tout thème valide ; donc F(M1..M16) ≡ M16.",
        "Les 4 quarts élémentaires mxAB1..4, les 4 Essences, Awtād, Silsila et Afrād/Azwāj produisent de vraies synthèses distinctes.",
        "Chaque Shakla finale décrit précisément l'apparence physique, le caractère, la forme de l'objet, sa matière et sa direction.",
      ),
    ),
  )

  val quizQuestions: List<QuizQuestion> = listOf(
    QuizQuestion(
      id = "sq_1",
      prompt = "Quelle est la différence entre une Shakla et un Bayt ?",
      options = listOf(
        "La Shakla est la figure à 4 étages ; le Bayt est la maison (1 à 16) où elle se pose",
        "La Shakla désigne toujours le Juge (M15) uniquement",
        "Le Bayt a 4 étages et la Shakla en a 16",
        "Il n'y a aucune différence entre les deux",
      ),
      correctIndex = 0,
      explanation = "La Shakla est le dessin même des 4 rangées (Feu, Air, Eau, Terre), tandis que le Bayt désigne l'une des 16 maisons du thème.",
      figureBinaryHint = "1111",
    ),
    QuizQuestion(
      id = "sq_2",
      prompt = "Combien de Shaklas différentes existe-t-il au total en géomancie ?",
      options = listOf(
        "12 Shaklas seulement",
        "16 Shaklas exactement (2 × 2 × 2 × 2)",
        "24 Shaklas",
        "32 Shaklas",
      ),
      correctIndex = 1,
      explanation = "Avec 4 étages pouvant prendre chacun 1 ou 2 points, il existe exactement 16 Shaklas au total.",
      figureBinaryHint = "1121",
    ),
    QuizQuestion(
      id = "sq_3",
      prompt = "Que révèle une figure commençant par 12xx (ex. Adama 1222) ?",
      options = listOf(
        "Une attitude fermée et inquiète",
        "Une expression éclairée et posée",
        "Un blocage total sans parole",
        "Une figure obligatoirement à 4 points",
      ),
      correctIndex = 1,
      explanation = "La tête ouverte (1) alliée à une poitrine calme (2) forme le tempérament éclairé et posé (12xx).",
      figureBinaryHint = "1222",
    ),
    QuizQuestion(
      id = "sq_4",
      prompt = "Parmi ces figures, laquelle est Silencieuse (Samita) et Pleine ?",
      options = listOf(
        "Tariki (1111)",
        "Adama (1222)",
        "Malejou (2111)",
        "Albayada (2212)",
      ),
      correctIndex = 2,
      explanation = "Malejou (2111) fait partie des figures Entrantes : elle est à la fois Silencieuse (discrète) et Pleine (elle retient).",
      figureBinaryHint = "2111",
    ),
    QuizQuestion(
      id = "sq_5",
      prompt = "Comment une Shakla Sortante (ex. Ngansa 1212) influence-t-elle la Maison 6 (maladie) par rapport à la Maison 2 (argent) ?",
      options = listOf(
        "Elle garde l'argent en M2 et aggrave toujours la maladie en M6",
        "Elle fait sortir l'argent en M2 (prudence), mais fait sortir la maladie ou les soucis en M6",
        "Elle ne change jamais de sens selon la maison",
        "Elle ne s'interprète que dans la Maison 15",
      ),
      correctIndex = 1,
      explanation = "Une Shakla Sortante évacue ce qui occupe la maison : prudence financière en M2, mais libération favorable d'un mal en M6 ou M12 !",
      figureBinaryHint = "1212",
    ),
    QuizQuestion(
      id = "sq_6",
      prompt = "Combien de figures possèdent une forme parfaitement symétrique de haut en bas ?",
      options = listOf(
        "2 figures seulement",
        "4 figures (1111, 1221, 2112, 2222)",
        "8 figures",
        "12 figures",
      ),
      correctIndex = 1,
      explanation = "Seules 4 figures restent identiques lorsqu'on les retourne de haut en bas : Tariki (1111), Mansa Solomani (1221), Badra Aliou (2112) et Moussa (2222).",
      figureBinaryHint = "1221",
    ),
    QuizQuestion(
      id = "sq_7",
      prompt = "Quel étage faut-il basculer (1↔2) pour trouver le « Lien » (Ittisal) d'une Shakla ?",
      options = listOf(
        "Le 1er étage (Feu / Tête)",
        "Le 2e étage (Air / Poitrine)",
        "Le 3e étage (Eau / Ventre)",
        "Le 4e étage (Terre / Pieds)",
      ),
      correctIndex = 2,
      explanation = "Basculer le 1er donne Nazar (Regard), le 2e donne Nutq (Parole), le 3e donne Ittisal (Lien) et le 4e donne Infisal (Clôture).",
      figureBinaryHint = "2112",
    ),
    QuizQuestion(
      id = "sq_8",
      prompt = "Quel Taskin privilégie-t-on pour estimer une durée (« Quand ? ») ou un objet caché (« Khabiya ») ?",
      options = listOf(
        "Al-Mudda pour les durées triangulaires et Abdah Calculé (1-2-4-8) pour objets cachés & quantités",
        "Aucun Taskin n'est compatible avec les 16 Shaklas",
        "Uniquement la Maison 1 sans les dérivées",
        "Seule la figure Tariki possède un Taskin",
      ),
      correctIndex = 0,
      explanation = "Les 12 Tasakîn organisent tous les 16 Shaklas : Al-Mudda calcule les durées et Abdah Calculé / Al-Abda éclairent quantités et objets cachés.",
      figureBinaryHint = "2222",
    ),
    QuizQuestion(
      id = "sq_9",
      prompt = "Que donne toujours la somme XOR de toutes les 16 maisons (M1⊕…⊕M16), ou la cascade complète mxAB1⊕mxAB2⊕mxAB3⊕mxAB4 ?",
      options = listOf(
        "Toujours la figure Moussa (2222) pour M1..M15, donc M16 (la Sentence) pour M1..M16",
        "Toujours la figure Tariki (1111)",
        "Une figure complètement indépendante de M16",
        "Un nombre impair impossible à placer en M15",
      ),
      correctIndex = 0,
      explanation = "Par construction (M9..M15 sont les sommes de M1..M8), M1⊕…⊕M15 s'annule toujours en 2222 (Moussa), laissant F = M16 ! D'où l'intérêt des 4 quarts partiels mxAB1..4 et des extractions sélectives (Awtād, Essences, Silsila).",
      figureBinaryHint = "2222",
    ),
    QuizQuestion(
      id = "sq_10",
      prompt = "Comment Al-Fulak al-Mashhun (p. 246) extrait-il la Shakla Portrait d'une personne ou d'un objet sans annulation ?",
      options = listOf(
        "En comptant le nombre d'étages ouverts (1 point) sur chaque rangée à travers le thème (≥ 8/15 → 1 pt)",
        "En prenant uniquement la dernière lettre de la question",
        "En divisant M16 par 4",
        "En utilisant seulement les figures Djinns",
      ),
      correctIndex = 0,
      explanation = "Compter combien de maisons ouvrent à 1 point sur les lignes Feu, Air, Eau et Terre (seuil majoritaire) peut produire n'importe laquelle des 16 Shaklas pour décrire la personne ou la chose.",
      figureBinaryHint = "2212",
    ),
  )
}
