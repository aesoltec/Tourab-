package com.example.domain

data class ManbawoPageSection(
  val pageNumber: Int,
  val title: String,
  val subtitle: String,
  val contentParagraphs: List<String>,
  val traditionalSchemaDescription: String,
  val taskinaReference: String? = null,
  val exampleBinaryCode: String? = null,
)

data class ManbawoChapter(
  val chapterId: String,
  val chapterNumber: Int,
  val title: String,
  val summary: String,
  val startPage: Int,
  val endPage: Int,
  val pages: List<ManbawoPageSection>,
)

object ManbawoCourseCurriculum {
  val chapters: List<ManbawoChapter> = listOf(
    ManbawoChapter(
      chapterId = "manba_ch1",
      chapterNumber = 1,
      title = "Introduction et Fondements de la Géomancie (Latiri)",
      summary = "Origine du sable sacré (N'Toro), le tracé des traits sans compter et les fondements binaires des Afrād et Azwāj.",
      startPage = 1,
      endPage = 6,
      pages = listOf(
        ManbawoPageSection(
          pageNumber = 1,
          title = "Page 1 : Prologue et Invocations Préliminaires",
          subtitle = "Louange au Créateur et transmission du secret d'Idrissa (Enoch)",
          contentParagraphs = listOf(
            "Le traité « Manbaʿ uṣūl ar-raml » (Source des principes de la géomancie, attribué aux grands maîtres du Sahel et du Maghreb, éd. at-Ṭūkhī / Al-Durra al-bahiyya) s'ouvre par l'invocation de la Sagesse divine et le rappel que la science du sable fut enseignée au prophète Idrissa (Enoch).",
            "Le praticien (Soma ou Rammāl) doit purifier son intention, s'isoler des distractions et formuler une question juste avant de porter la main sur le sol."
          ),
          traditionalSchemaDescription = "Schéma liminaire : Le cercle originel du Tars et l'orientation vers l'Est (Qibla ou levant).",
          taskinaReference = "Introduction générale",
          exampleBinaryCode = "1111"
        ),
        ManbawoPageSection(
          pageNumber = 2,
          title = "Page 2 : La Nature du Sable (N'Toro / Kènè)",
          subtitle = "La matière vivante et le geste primordial",
          contentParagraphs = listOf(
            "Le sable tamisé (N'Toro) représente la surface de la terre qui enregistre les empreintes du destin. Le géomancien trace rapidement de droite à gauche 16 lignes de traits sans les compter.",
            "L'impulsion de la main est guidée par l'ange gardien de la science géomantique."
          ),
          traditionalSchemaDescription = "Illustration du tracé des 16 lignes horizontales dans le sable.",
          taskinaReference = "Tracé initial N'Toro",
          exampleBinaryCode = "1121"
        ),
        ManbawoPageSection(
          pageNumber = 3,
          title = "Page 3 : La Loi des Deux Points (Fard et Zawj)",
          subtitle = "Impair (1) et Pair (2)",
          contentParagraphs = listOf(
            "Chaque ligne est comptée par paires (2 points). S'il reste un point isolé, on note 1 (Fard / Impair / Actif). S'il ne reste rien, on note 2 (Zawj / Pair / Réceptif).",
            "Cette alternance binaire pure est la clé universelle de tous les phénomènes."
          ),
          traditionalSchemaDescription = "Tableau de réduction des traits en 1 (point unique) et 2 (double point).",
          taskinaReference = "Algèbre binaire de base",
          exampleBinaryCode = "1212"
        ),
        ManbawoPageSection(
          pageNumber = 4,
          title = "Page 4 : Structure des 4 Étages (Tête, Poitrine, Ventre, Pieds)",
          subtitle = "Anatomie d'une figure (Shakl)",
          contentParagraphs = listOf(
            "Toute figure est composée de 4 étages verticaux : 1) Tête (Feu / Tête de la figure), 2) Poitrine (Air), 3) Ventre (Eau), 4) Pieds (Terre / Base).",
            "De haut en bas, l'énergie descend du projet spirituel vers la concrétisation matérielle."
          ),
          traditionalSchemaDescription = "Schéma anatomique d'un Shakl montrant les 4 registres élémentaires.",
          taskinaReference = "Hiérarchie élémentaire",
          exampleBinaryCode = "2212"
        ),
        ManbawoPageSection(
          pageNumber = 5,
          title = "Page 5 : Le Quatuor des Éléments Pures",
          subtitle = "Feu, Air, Eau et Terre dans le Shakl",
          contentParagraphs = listOf(
            "Le premier étage gouverne la tête et l'impulsion (Feu - Nār), le deuxième la respiration et la parole (Air - Hawāʾ), le troisième les fluides et la sensibilité (Eau - Māʾ), et le quatrième l'assise et la terre (Turāb).",
            "La combinaison de ces 4 étages produit exactement 16 figures uniques (2⁴ = 16)."
          ),
          traditionalSchemaDescription = "Diagramme des 4 souffles élémentaires.",
          taskinaReference = "Quatre Essences",
          exampleBinaryCode = "1221"
        ),
        ManbawoPageSection(
          pageNumber = 6,
          title = "Page 6 : Les 8 Figures Humaines et les 8 Figures Djinns",
          subtitle = "Partition fondamentale de la somme des points",
          contentParagraphs = listOf(
            "Les figures dont la somme totale des points est paire (4, 6 ou 8) sont dites Humaines (visibles, terrestres). Celles dont la somme est impaire (5 ou 7) sont dites Djinns (subtiles, invisibles).",
            "Seules les figures Humaines peuvent siéger en Maison 15 (Le Juge)."
          ),
          traditionalSchemaDescription = "Tableau comparatif des 8 Humaines vs 8 Djinns.",
          taskinaReference = "Classification Mīzān",
          exampleBinaryCode = "2222"
        )
      )
    ),
    ManbawoChapter(
      chapterId = "manba_ch2",
      chapterNumber = 2,
      title = "Les 16 Figures Mères et la Dérivation des Filles",
      summary = "Obtention des 4 Mères (M1–M4) et dérivation horizontale des 4 Filles (M5–M8) selon les 4 étages.",
      startPage = 7,
      endPage = 16,
      pages = listOf(
        ManbawoPageSection(
          pageNumber = 7,
          title = "Page 7 : Les Quatre Figures Mères (Ummahāt)",
          subtitle = "Maison 1 à Maison 4",
          contentParagraphs = listOf(
            "Les 4 premières séries de traits tracées dans le sable forment M1 (le Consultant), M2 (les Biens), M3 (les Déplacements) et M4 (le Foyer).",
            "Elles constituent la souche de tout le thème géomantique."
          ),
          traditionalSchemaDescription = "Disposition initiale des 4 Mères sur le frontispice du Tars.",
          taskinaReference = "Mères Originelles",
          exampleBinaryCode = "1121"
        ),
        ManbawoPageSection(
          pageNumber = 8,
          title = "Page 8 : Noms Traditionnels des Mères en Pays Mandé",
          subtitle = "Djanfa Almami, Adama, Tontigui, etc.",
          contentParagraphs = listOf(
            "Chaque Mère porte un nom doté d'une profonde charge initiatique en pays bamanankan et malinké (ex : Tariki pour la route, Adama pour la joie, Moussa pour le peuple).",
            "Leur observation immédiate donne la tendance générale de la consultation."
          ),
          traditionalSchemaDescription = "Tableau des appellations arabes et mandingues des 4 Mères.",
          taskinaReference = "Nomenclature mandingue",
          exampleBinaryCode = "1222"
        ),
        ManbawoPageSection(
          pageNumber = 9,
          title = "Page 9 : La Dérivation Horizontale des 4 Filles (Banāt)",
          subtitle = "M5, M6, M7 et M8",
          contentParagraphs = listOf(
            "Pour obtenir les 4 Filles, on lit les lignes des 4 Mères en travers : M5 rassemble les 4 têtes (1er étage) de M1 à M4 ; M6 rassemble les 4 poitrines (2e étage) ; M7 les 4 ventres (3e étage) et M8 les 4 pieds (4e étage).",
            "Cette opération crée un pont organique direct entre les fondements et leur expansion."
          ),
          traditionalSchemaDescription = "Schéma de lecture horizontale des étages pour former les Filles.",
          taskinaReference = "Dérivation Banāt",
          exampleBinaryCode = "1122"
        ),
        ManbawoPageSection(
          pageNumber = 10,
          title = "Page 10 : L'Échiquier du Tars (8 Premières Maisons)",
          subtitle = "Synthèse du premier rang et du second rang",
          contentParagraphs = listOf(
            "Le Tars place les 4 Mères à droite (M1 à M4) et les 4 Filles juste à leur suite (M5 à M8). De droite à gauche, la lecture suit le sens sémitique et ouest-africain traditionnel.",
            "Cet ensemble forme le premier socle de l'écu géomantique."
          ),
          traditionalSchemaDescription = "Plan topographique des Maisons 1 à 8 sur le Takht.",
          taskinaReference = "Takht 8 Maisons",
          exampleBinaryCode = "2111"
        ),
        ManbawoPageSection(
          pageNumber = 11,
          title = "Page 11 : Étude des Figures Mères : Tariki et Malidjou",
          subtitle = "La route et l'eau vive",
          contentParagraphs = listOf(
            "Tariki (1111) symbolise le chemin ouvert, le voyage rapide et l'entreprise directe. Malidjou (2111) incarne la source d'eau, la pluie bienfaisante et la fraîcheur.",
            "Leur apparition en M1 ou M2 présage des mouvements décisifs."
          ),
          traditionalSchemaDescription = "Glyphes et attributs de Tariki et Malidjou.",
          taskinaReference = "Figures Mobiles et Entrantes",
          exampleBinaryCode = "1111"
        ),
        ManbawoPageSection(
          pageNumber = 12,
          title = "Page 12 : Étude des Figures Mères : Djanfa Almami et Adama",
          subtitle = "La trahison apparente et l'humanité accueillante",
          contentParagraphs = listOf(
            "Djanfa Almami (1121) met en garde contre les obstacles soudains ou la rupture d'alliance. Adama (1222) apporte la conciliation, l'amour et la prospérité.",
            "Leur confrontation dans le Tars révèle la nature des relations humaines."
          ),
          traditionalSchemaDescription = "Glyphes et attributs comparés de Djanfa et Adama.",
          taskinaReference = "Figures Mâles et Femelles",
          exampleBinaryCode = "1222"
        ),
        ManbawoPageSection(
          pageNumber = 13,
          title = "Page 13 : Étude des Figures Mères : Tontigui et Kalalaw",
          subtitle = "Le détenteur de la clé et la parole unifiée",
          contentParagraphs = listOf(
            "Tontigui (1211) ouvre les portes fermées et détient le secret. Kalalaw (1122) stabilise les accords et scelle la paix entre les familles.",
            "Leur présence en maisons angulaires garantit des solutions durables."
          ),
          traditionalSchemaDescription = "Glyphes de Tontigui et Kalalaw.",
          taskinaReference = "Figures de Liaison",
          exampleBinaryCode = "1211"
        ),
        ManbawoPageSection(
          pageNumber = 14,
          title = "Page 14 : Étude des Figures Mères : Solomana et Badra Ali",
          subtitle = "La royauté de Salomon et la pureté de l'eau profonde",
          contentParagraphs = listOf(
            "Mansa Solomani (1212) accorde sagesse, commandement et respect des anciens. Badra Ali (2112) apporte la protection spirituelle et l'abondance.",
            "Leur apparition élève la qualité générale du thème."
          ),
          traditionalSchemaDescription = "Glyphes et sceaux de Solomana et Badra Ali.",
          taskinaReference = "Figures Royales",
          exampleBinaryCode = "1212"
        ),
        ManbawoPageSection(
          pageNumber = 15,
          title = "Page 15 : Étude des Figures Mères : Nouhoun et Mori Zoumana",
          subtitle = "L'arche de Noé et la force de l'ancêtre",
          contentParagraphs = listOf(
            "Nouhoun (2221) assure le salut dans la tempête et la préservation des biens. Mori Zoumana (2121) fortifie la droiture et l'honneur du lignage.",
            "Ces figures fixes ou sortantes stabilisent le destin."
          ),
          traditionalSchemaDescription = "Glyphes de Nouhoun et Mori Zoumana.",
          taskinaReference = "Figures d'Ancrage",
          exampleBinaryCode = "2221"
        ),
        ManbawoPageSection(
          pageNumber = 16,
          title = "Page 16 : Récapitulatif des 16 Formes de Mouvement",
          subtitle = "Mobiles, Fixes, Entrantes et Sortantes",
          contentParagraphs = listOf(
            "Le traité résume la classification des 16 figures selon leur dynamique : 4 Mobiles (changement), 4 Fixes (durée), 4 Entrantes (gain/arrivée) et 4 Sortantes (perte/départ).",
            "Cette grille permet d'interpréter instantanément l'effet d'une figure dans une maison donnée."
          ),
          traditionalSchemaDescription = "Matrice 4x4 des dynamiques géomantiques.",
          taskinaReference = "Dynamique 4x4",
          exampleBinaryCode = "2212"
        )
      )
    ),
    ManbawoChapter(
      chapterId = "manba_ch3",
      chapterNumber = 3,
      title = "Les 12 Maisons de la Vie et les 4 Piliers (Awtād)",
      summary = "Attributions traditionnelles des 12 Maisons géomantiques et rôle cardinal des 4 Awtād, Mā Yālī et Sawāqiṭ.",
      startPage = 17,
      endPage = 28,
      pages = listOf(
        ManbawoPageSection(
          pageNumber = 17,
          title = "Page 17 : Introduction aux 12 Buyūt (Les Maisons)",
          subtitle = "Le partage de l'espace vital",
          contentParagraphs = listOf(
            "L'espace de consultation est divisé en 12 demeures (Bayt, pl. Buyūt / So en bamanankan). Chacune couvre un domaine précis de l'existence terrestre.",
            "La Maison 1 représente le consultant lui-même."
          ),
          traditionalSchemaDescription = "Roue des 12 maisons géomantiques.",
          taskinaReference = "Buyūt Asasiyya",
          exampleBinaryCode = "1121"
        ),
        ManbawoPageSection(
          pageNumber = 18,
          title = "Page 18 : Maisons 1 à 3 (Soi, Biens et Déplacements)",
          subtitle = "M1 (Nafs), M2 (Mal) et M3 (Safar qasir)",
          contentParagraphs = listOf(
            "M1 reflète la santé, l'esprit et l'état d'esprit actuel de celui qui consulte. M2 indique l'argent, les récoltes, les acquisitions et la subsistance. M3 régit les petits voyages, les voisins et les nouvelles quotidiennes.",
            "Leur examen simultané pose le décor immédiat."
          ),
          traditionalSchemaDescription = "Schéma des 3 premières maisons et de leurs interactions.",
          taskinaReference = "Triade Initiale",
          exampleBinaryCode = "1222"
        ),
        ManbawoPageSection(
          pageNumber = 19,
          title = "Page 19 : Maisons 4 à 6 (Foyer, Enfants et Santé)",
          subtitle = "M4 (Bayt), M5 (Awlad) et M6 (Marad / Khidma)",
          contentParagraphs = listOf(
            "M4 gouverne la terre, le père, la maison familiale et la fin des choses. M5 concerne les enfants, les joies, les nouvelles inattendues et les projets créatifs. M6 traite de la santé, des petites épreuves, du bétail et des serviteurs.",
            "Une figure sortante en M6 est souvent un signe de guérison."
          ),
          traditionalSchemaDescription = "Disposition des maisons 4, 5 et 6.",
          taskinaReference = "Triade Domestique",
          exampleBinaryCode = "2111"
        ),
        ManbawoPageSection(
          pageNumber = 20,
          title = "Page 20 : Maisons 7 à 9 (Union, Crises et Spiritualité)",
          subtitle = "M7 (Nikah / Khusuma), M8 (Mawt / Mirath) et M9 (Safar baïda)",
          contentParagraphs = listOf(
            "M7 représente le conjoint, les associés et les adversaires déclarés en justice. M8 régit les crises, la peur, les biens d'autrui et les héritages. M9 concerne les grands voyages lointains, la science religieuse et la quête spirituelle.",
            "M9 est l'une des maisons les plus lumineuses lorsqu'elle est bien aspectée."
          ),
          traditionalSchemaDescription = "Disposition des maisons 7, 8 et 9.",
          taskinaReference = "Triade des Relations",
          exampleBinaryCode = "1212"
        ),
        ManbawoPageSection(
          pageNumber = 21,
          title = "Page 21 : Maisons 10 à 12 (Pouvoir, Espoirs et Épreuves cachées)",
          subtitle = "M10 (Sultan / 'Amal), M11 (Amal / Ashab) et M12 (A'da / Makayid)",
          contentParagraphs = listOf(
            "M10 incarne l'autorité, la carrière, le chef et l'honneur public. M11 rassemble les amis, les soutiens et les espérances. M12 abrite les ennemis cachés, les prisons intérieures, les chagrins et les épreuves secrètes.",
            "La maîtrise de M12 permet de désamorcer les trahisons."
          ),
          traditionalSchemaDescription = "Disposition des maisons 10, 11 et 12.",
          taskinaReference = "Triade d'Autorité",
          exampleBinaryCode = "2212"
        ),
        ManbawoPageSection(
          pageNumber = 22,
          title = "Page 22 : Les 4 Awtād (Piquets de Tente / Cardinaux)",
          subtitle = "Maisons 1, 4, 7 et 10",
          contentParagraphs = listOf(
            "Les Awtād (M1, M4, M7, M10) constituent les quatre piliers angulaires du thème. Ils représentent la force agissante dans le présent et les fondations indestructibles de la consultation.",
            "Une figure fixe en Watad donne une stabilité absolue."
          ),
          traditionalSchemaDescription = "Croix cardinale des 4 Awtād.",
          taskinaReference = "Awtād Majeurs",
          exampleBinaryCode = "1111"
        ),
        ManbawoPageSection(
          pageNumber = 23,
          title = "Page 23 : Les Mā Yālī (Maisons Suivantes)",
          subtitle = "Maisons 2, 5, 8 et 11",
          contentParagraphs = listOf(
            "Les Mā Yālī soutiennent les Awtād en apportant les ressources, les développements et les délais de gestation à moyen terme (exprimés en mois).",
            "Elles relient l'action présente aux fruits à venir."
          ),
          traditionalSchemaDescription = "Schéma de liaison entre Awtād et Mā Yālī.",
          taskinaReference = "Mā Yālī",
          exampleBinaryCode = "1221"
        ),
        ManbawoPageSection(
          pageNumber = 24,
          title = "Page 24 : Les Sawāqiṭ (Maisons Cadentes et Déclinantes)",
          subtitle = "Maisons 3, 6, 9 et 12",
          contentParagraphs = listOf(
            "Les Sawāqiṭ marquent les transitions, les mouvements lointains, les épreuves de purification ou les longs délais (années).",
            "Elles demandent de la persévérance et un recours au Saraka."
          ),
          traditionalSchemaDescription = "Schéma des maisons cadentes Sawāqiṭ.",
          taskinaReference = "Sawāqiṭ",
          exampleBinaryCode = "2221"
        ),
        ManbawoPageSection(
          pageNumber = 25,
          title = "Page 25 : Cycle Élémentaire des 16 Maisons selon Manbaʿ",
          subtitle = "La ronde des 4 Éléments par quatuor",
          contentParagraphs = listOf(
            "Le traité Manbaʿ uṣūl ar-raml enseigne un cycle élémentaire strict pour les 16 maisons : Feu (1, 5, 9, 13), Air (2, 6, 10, 14), Eau (3, 7, 11, 15) et Terre (4, 8, 12, 16).",
            "L'accord entre l'élément de la maison et l'élément de la figure résidente détermine la fluidité du pronostic."
          ),
          traditionalSchemaDescription = "Tableau cyclique des éléments des 16 maisons.",
          taskinaReference = "Cycle Élémentaire Manbaʿ",
          exampleBinaryCode = "1211"
        ),
        ManbawoPageSection(
          pageNumber = 26,
          title = "Page 26 : L'Amitié et l'Inimitié entre Maisons",
          subtitle = "Harmonies et dissonances structurelles",
          contentParagraphs = listOf(
            "Les maîtres comparent l'élément de la maison hôte avec l'élément de la figure qu'elle héberge. Si les éléments s'accordent (Feu + Air, Eau + Terre), le message est favorisé.",
            "S'ils s'opposent (Feu + Eau, Air + Terre), des frictions ou retards surviennent."
          ),
          traditionalSchemaDescription = "Matrice des affinités élémentaires inter-maisons.",
          taskinaReference = "Muwafaqa Elementaire",
          exampleBinaryCode = "2112"
        ),
        ManbawoPageSection(
          pageNumber = 27,
          title = "Page 27 : Application Pratique : Question de Commerce (M2 & M10)",
          subtitle = "Exemple d'analyse croisée des maisons",
          contentParagraphs = listOf(
            "Pour une question de commerce, le Soma analyse M2 (gains), M10 (statut professionnel) et M7 (partenaires).",
            "Si M2 montre une figure entrante et M10 une figure fixe, le négoce est florissant et durable."
          ),
          traditionalSchemaDescription = "Exemple de thème de commerce annoté.",
          taskinaReference = "Cas pratique M2-M10",
          exampleBinaryCode = "1222"
        ),
        ManbawoPageSection(
          pageNumber = 28,
          title = "Page 28 : Application Pratique : Question de Santé et Voyage (M6 & M9)",
          subtitle = "Détection des obstacles et des issues",
          contentParagraphs = listOf(
            "Pour la santé, M6 couplée au Juge M15 révèle l'origine de la faiblesse physique et l'issue de la guérison.",
            "Pour le voyage (M9), une figure mobile garantit un déplacement sans encombre."
          ),
          traditionalSchemaDescription = "Exemple de thème de santé annoté.",
          taskinaReference = "Cas pratique M6-M9",
          exampleBinaryCode = "1111"
        )
      )
    ),
    ManbawoChapter(
      chapterId = "manba_ch4",
      chapterNumber = 4,
      title = "Le Calcul des Nièces, des Témoins, du Juge et de la Sentence",
      summary = "Génération arithmétique de M9 à M16 par addition étage par étage et la règle absolue du Mizan.",
      startPage = 29,
      endPage = 40,
      pages = listOf(
        ManbawoPageSection(
          pageNumber = 29,
          title = "Page 29 : La Règle d'Addition Géomantique (Jam')",
          subtitle = "1+1=2, 2+2=2, 1+2=1",
          contentParagraphs = listOf(
            "L'opération fondamentale (Jam' / Copulation) additionne les points de deux figures étage par étage : deux points identiques (1+1 ou 2+2) donnent 2 (pair). Un point de chaque (1+2) donne 1 (impair).",
            "Cette règle algébrique binaire gouverne tout le reste du Tars."
          ),
          traditionalSchemaDescription = "Tableau de vérité de l'addition géomantique.",
          taskinaReference = "Règle de Jam'",
          exampleBinaryCode = "2121"
        ),
        ManbawoPageSection(
          pageNumber = 30,
          title = "Page 30 : Les Quatre Nièces (Ḥafīdāt) : M9 à M12",
          subtitle = "M9 = M1+M2, M10 = M3+M4, M11 = M5+M6, M12 = M7+M8",
          contentParagraphs = listOf(
            "Les Nièces sont les figures de seconde génération nées de l'addition des Mères (M9 = M1+M2, M10 = M3+M4) et des Filles (M11 = M5+M6, M12 = M7+M8).",
            "Elles synthétisent les dynamiques de transition."
          ),
          traditionalSchemaDescription = "Schéma arithmétique des 4 Nièces.",
          taskinaReference = "Ḥafīdāt M9-M12",
          exampleBinaryCode = "1211"
        ),
        ManbawoPageSection(
          pageNumber = 31,
          title = "Page 31 : Les Deux Témoins (Shāhidān) : M13 et M14",
          subtitle = "Témoin Droit (M13 = M9+M10) et Témoin Gauche (M14 = M11+M12)",
          contentParagraphs = listOf(
            "Les Témoins résument le combat du thème : M13 (Témoin Droit) exprime la position et le passé récent du consultant ; M14 (Témoin Gauche) exprime l'interlocuteur, l'adversaire ou l'issue imminente.",
            "Leur accord est le premier indicateur de succès."
          ),
          traditionalSchemaDescription = "Schéma de convergence vers M13 et M14.",
          taskinaReference = "Shāhidān M13-M14",
          exampleBinaryCode = "2212"
        ),
        ManbawoPageSection(
          pageNumber = 32,
          title = "Page 32 : Le Juge (Al-Mīzān / M15)",
          subtitle = "M15 = M13+M14 (La Figure de Verdict)",
          contentParagraphs = listOf(
            "Le Juge en M15 tranche sans appel la question posée. Il naît de l'addition du Témoin Droit et du Témoin Gauche.",
            "Il résume à lui seul la sentence définitive du sable."
          ),
          traditionalSchemaDescription = "Convergence des Témoins vers le Juge M15.",
          taskinaReference = "Al-Ḥākim M15",
          exampleBinaryCode = "2222"
        ),
        ManbawoPageSection(
          pageNumber = 33,
          title = "Page 33 : La Règle Incontournable du Juge : Somme Paire",
          subtitle = "Interdiction absolue des figures Djinns en M15",
          contentParagraphs = listOf(
            "Par démonstration mathématique stricte, la somme de deux figures issues de l'addition de témoins donne toujours un total de points PAIR (4, 6 ou 8 points).",
            "Par conséquent, les 8 figures Djinns (5 ou 7 points) ne peuvent jamais siéger en M15. Si une telle figure apparaît ici lors d'un calcul manuel, cela signale une erreur de copulation."
          ),
          traditionalSchemaDescription = "Démonstration algébrique de la parité du Juge.",
          taskinaReference = "Mīzān Mathématique M15",
          exampleBinaryCode = "2222"
        ),
        ManbawoPageSection(
          pageNumber = 34,
          title = "Page 34 : La Sentence / Parole Finale (M16 : Ala ka Kuma)",
          subtitle = "M16 = M15+M1",
          contentParagraphs = listOf(
            "La Maison 16 relie la décision du Juge (M15) au Consultant (M1). Elle scelle le sens profond de la consultation et indique comment le consultant doit vivre l'événement.",
            "C'est la conclusion spirituelle du Tars."
          ),
          traditionalSchemaDescription = "Bouclage de M15 et M1 vers M16.",
          taskinaReference = "Āqibat al-Āqiba M16",
          exampleBinaryCode = "2111"
        ),
        ManbawoPageSection(
          pageNumber = 35,
          title = "Page 35 : Le Mizan Arithmétique Global (24 points par quatuor)",
          subtitle = "Contrôle de l'équilibre des 96 points",
          contentParagraphs = listOf(
            "Dans tout thème au repos (Taskin), chacun des 4 blocs de 4 maisons (M1–4, M5–8, M9–12, M13–16) totalise exactement 24 points, soit 96 points pour l'ensemble de l'écu.",
            "Ce Mizan général garantit l'intégrité de la science géomantique."
          ),
          traditionalSchemaDescription = "Tableau de contrôle des 24 points par quatuor.",
          taskinaReference = "Mīzān Général 96 pts",
          exampleBinaryCode = "1121"
        ),
        ManbawoPageSection(
          pageNumber = 36,
          title = "Page 36 : Étude du Juge favorable : Moussa et Badra Ali",
          subtitle = "Verdict de paix et d'abondance",
          contentParagraphs = listOf(
            "Lorsque Moussa (2222) ou Badra Ali (2112) siège en M15, la consultation aboutit à un accord unanime, une réconciliation ou une victoire pacifique sans heurt.",
            "Les tensions s'apaisent immédiatement."
          ),
          traditionalSchemaDescription = "Exemple de Juge pacifique.",
          taskinaReference = "Juge Bienfaisant",
          exampleBinaryCode = "2222"
        ),
        ManbawoPageSection(
          pageNumber = 37,
          title = "Page 37 : Étude du Juge sévère : Inzan et Kalalaw",
          subtitle = "Verdict de rigueur et de redressement",
          contentParagraphs = listOf(
            "Si Inzan (1212) ou Kalalaw (1122) occupe M15, le Juge exige la rigueur, le respect des engagements écrits ou un effort disciplinaire de la part du demandeur.",
            "Rien ne s'obtient sans rigueur."
          ),
          traditionalSchemaDescription = "Exemple de Juge rigoureux.",
          taskinaReference = "Juge Sévère",
          exampleBinaryCode = "1212"
        ),
        ManbawoPageSection(
          pageNumber = 38,
          title = "Page 38 : Cas particuliers des Témoins discordants",
          subtitle = "Quand le Témoin Droit et le Témoin Gauche s'opposent",
          contentParagraphs = listOf(
            "Si M13 est mobile et M14 est fixe, le passé récent était agité mais l'avenir proche se stabilise. Le Juge tranche en combinant ces deux dynamiques contraires.",
            "Le Soma analyse l'élément dominant du Juge pour départager les forces."
          ),
          traditionalSchemaDescription = "Schéma de divergence des Témoins.",
          taskinaReference = "Divergence Shāhidān",
          exampleBinaryCode = "1122"
        ),
        ManbawoPageSection(
          pageNumber = 39,
          title = "Page 39 : La Figure Finale F (Cascade M1 à M16)",
          subtitle = "La synthèse ultime du thème",
        contentParagraphs = listOf(
            "En continuant la cascade d'additions de M1 à M16, on obtient la Figure Finale (F), qui résume l'esprit global du tirage au-delà même du Juge.",
            "C'est la signature cachée du destin."
          ),
          traditionalSchemaDescription = "Cascade complète menant à la Figure Finale.",
          taskinaReference = "Figure Finale F",
          exampleBinaryCode = "1221"
        ),
        ManbawoPageSection(
          pageNumber = 40,
          title = "Page 40 : Synthèse du Quatrième Chapitre",
          subtitle = "Maîtrise de l'arbre géomantique",
          contentParagraphs = listOf(
            "Ce chapitre a posé les fondements inébranlables de l'arithmétique du sable. Aucun praticien ne peut prétendre au titre de Soma s'il ignore la règle du Mizan et la parité du Juge.",
            "Passons maintenant aux 12 Tasakîn et aux positions de repos."
          ),
          traditionalSchemaDescription = "Arbre complet de M1 jusqu'à M16.",
          taskinaReference = "Récapitulatif Arithmétique",
          exampleBinaryCode = "1111"
        )
      )
    ),
    ManbawoChapter(
      chapterId = "manba_ch5",
      chapterNumber = 5,
      title = "Les 12 Tasakîn et le Thème au Repos",
      summary = "Classification des 12 ordres canoniques de repos (Bazdah, Bamanankan, Al-Zanati, Abdah) et dignités natales.",
      startPage = 41,
      endPage = 50,
      pages = listOf(
        ManbawoPageSection(
          pageNumber = 41,
          title = "Page 41 : Définition du Taskīn (Ordre au Repos)",
          subtitle = "L'état d'équilibre originel des 16 figures",
          contentParagraphs = listOf(
            "Le Taskīn (pl. Tasakīn) est la disposition canonique de référence où chaque figure est assignée à sa maison d'origine ou de repos.",
            "Il sert de miroir pour mesurer le degré de déplacement ou d'agitation des figures dans un thème actif."
          ),
          traditionalSchemaDescription = "Tableau comparatif des Tasakîn.",
          taskinaReference = "Taskīn Originel",
          exampleBinaryCode = "1121"
        ),
        ManbawoPageSection(
          pageNumber = 42,
          title = "Page 42 : Le Taskīn Bamanankan / Bazdah",
          subtitle = "Le cercle des 4 quatuors élémentaires (2-7-4-8)",
          contentParagraphs = listOf(
            "Ce Taskin, très répandu en Afrique de l'Ouest et dans les manuscrits de Tombouctou, répartit les figures selon leur affinité élémentaire avec les maisons.",
            "Il garantit l'exacte adéquation entre la tradition orale mandingue et les écrits maghrébins."
          ),
          traditionalSchemaDescription = "Roue du Taskin Bamanankan / Bazdah.",
          taskinaReference = "Taskīn Bamanankan",
          exampleBinaryCode = "1222"
        ),
        ManbawoPageSection(
          pageNumber = 43,
          title = "Page 43 : Le Taskīn Al-Zanati",
          subtitle = "L'ordre classique des grands maîtres du Maghreb",
          contentParagraphs = listOf(
            "Attribué au sage Al-Zanati, cet ordre lie chaque figure aux signes zodiacaux et aux demeures planétaires correspondantes.",
            "Il est particulièrement prisé pour les questions astrologiques et temporelles."
          ),
          traditionalSchemaDescription = "Disposition zodiacale du Taskin Al-Zanati.",
          taskinaReference = "Taskīn Al-Zanati",
          exampleBinaryCode = "2111"
        ),
        ManbawoPageSection(
          pageNumber = 44,
          title = "Page 44 : Le Taskīn Abdah (Poids 1-2-4-8)",
          subtitle = "Classement par ordre de densité croissante",
          contentParagraphs = listOf(
            "L'ordre Abdah classe les figures selon la progression de leurs poids binaires et de leurs densités en points.",
            "Il est utilisé pour la recherche d'objets cachés et les calculs de proportion."
          ),
          traditionalSchemaDescription = "Tableau de l'ordre Abdah.",
          taskinaReference = "Taskīn Abdah",
          exampleBinaryCode = "1212"
        ),
        ManbawoPageSection(
          pageNumber = 45,
          title = "Page 45 : La Notion de « Maison de Repos » (Dignité Natale)",
          subtitle = "Quand une figure siège chez elle",
          contentParagraphs = listOf(
            "Lorsqu'une figure tirée dans un thème actif occupe exactement la même maison que dans le Taskin de référence, elle est dite « dans sa maison de repos ».",
            "Sa puissance d'expression est alors maximale et sans obstacle."
          ),
          traditionalSchemaDescription = "Illustration d'une figure en dignité natale.",
          taskinaReference = "Dignités Natales",
          exampleBinaryCode = "2212"
        ),
        ManbawoPageSection(
          pageNumber = 46,
          title = "Page 46 : Le Calcul du Bātīn (Thème Caché)",
          subtitle = "Copuler le thème visible avec le Taskin de repos",
          contentParagraphs = listOf(
            "Pour percer la face cachée (Bātīn) d'un thème, on additionne (copule) chaque figure visible de l'écu Mi avec sa figure homologue au repos dans le Taskin choisi.",
            "Cela révèle les motivations secrètes et les causes invisibles de la situation."
          ),
          traditionalSchemaDescription = "Schéma de calcul du Bātīn al-Takht.",
          taskinaReference = "Bātīn al-Takht",
          exampleBinaryCode = "2222"
        ),
        ManbawoPageSection(
          pageNumber = 47,
          title = "Page 47 : Application du Bātīn en Maison 7 (Partenariat secret)",
          subtitle = "Démasquer les intentions d'un associé",
          contentParagraphs = listOf(
            "Si la Maison 7 (partenaire) semble calme en surface mais révèle une figure de rupture ou de rivalité dans son Bātīn, le Soma prévient le consultant de garder ses distances.",
            "Le visible ment rarement, mais le caché protège."
          ),
          traditionalSchemaDescription = "Exemple de Bātīn appliqué à M7.",
          taskinaReference = "Bātīn M7",
          exampleBinaryCode = "2121"
        ),
        ManbawoPageSection(
          pageNumber = 48,
          title = "Page 48 : L'Art des 12 Tasakîn Croisés",
          subtitle = "La maîtrise doctorale des ordres de repos",
          contentParagraphs = listOf(
            "Les maîtres accomplis comparent parfois les résultats de plusieurs Tasakîn pour affiner le diagnostic.",
            "Chaque Taskin éclaire une facette particulière du même destin."
          ),
          traditionalSchemaDescription = "Tableau synoptique des 12 Tasakîn.",
          taskinaReference = "Multi-Taskīn",
          exampleBinaryCode = "1211"
        ),
        ManbawoPageSection(
          pageNumber = 49,
          title = "Page 49 : Les Dignités de Puissance (Al-Marātib)",
          subtitle = "Maîtrise, Exaltation et Chute des figures",
          contentParagraphs = listOf(
            "De même qu'en astrologie, certaines figures règnent en maîtresse absolue dans une maison, tandis que d'autres s'y affaiblissent.",
            "Le traité liste ces dignités pour affiner les pronostics de réussite."
          ),
          traditionalSchemaDescription = "Tableau des dignités et chutes des figures.",
          taskinaReference = "Al-Marātib",
          exampleBinaryCode = "1111"
        ),
        ManbawoPageSection(
          pageNumber = 50,
          title = "Page 50 : Synthèse du Cinquième Chapitre",
          subtitle = "L'ordre immuable du repos",
          contentParagraphs = listOf(
            "Le Taskin est l'armature géométrique qui relie le temps qui passe à l'ordre éternel de l'univers.",
            "Nous abordons à présent le sixième et dernier chapitre consacré à l'analyse avancée, aux passations, aux regards et aux rituels de guérison."
          ),
          traditionalSchemaDescription = "Mandala géométrique des ordres de repos.",
          taskinaReference = "Synthèse Tasakīn",
          exampleBinaryCode = "1222"
        )
      )
    ),
    ManbawoChapter(
      chapterId = "manba_ch6",
      chapterNumber = 6,
      title = "Analyse Avancée : Passations, Bātīn, Ṣidq, Mudda et Saraka",
      summary = "Les passations (Naql), les quatre regards, l'estimation des délais (Mudda), la sincérité du tirage (Ṣidq) et l'art du Saraka.",
      startPage = 51,
      endPage = 66,
      pages = listOf(
        ManbawoPageSection(
          pageNumber = 51,
          title = "Page 51 : Les Passations (Naql / Tèmè-ni)",
          subtitle = "La migration d'une figure d'une maison à l'autre",
          contentParagraphs = listOf(
            "Lorsqu'une même figure apparaît dans deux maisons distinctes (ex : M2 et M10), elle crée une passation (Naql) : l'énergie et les richesses de M2 se transportent directement vers la carrière M10.",
            "C'est l'un des outils d'interprétation les plus puissants en Afrique de l'Ouest."
          ),
          traditionalSchemaDescription = "Schéma des ponts de passation Naql.",
          taskinaReference = "Naql / Passation",
          exampleBinaryCode = "1121"
        ),
        ManbawoPageSection(
          pageNumber = 52,
          title = "Page 52 : Les Quatre Regards (Naẓar, Nuṭq, Ittiṣāl, Infiṣāl)",
          subtitle = "Inversion d'un étage pour lire Regard, Parole, Union et Issue",
          contentParagraphs = listOf(
            "En basculant un seul étage d'une figure (Feu, Air, Eau ou Terre), on observe 4 dimensions subtiles : Naẓar (ce qui est regardé), Nuṭq (ce qui est exprimé), Ittiṣāl (ce qui unit) et Infiṣāl (ce qui sépare).",
            "Cette méthode permet de sonder les intentions cachées."
          ),
          traditionalSchemaDescription = "Diagramme des 4 regards par bascule d'étage.",
          taskinaReference = "Quatre Regards",
          exampleBinaryCode = "2111"
        ),
        ManbawoPageSection(
          pageNumber = 53,
          title = "Page 53 : La Sincérité du Tirage (Ṣidq ar-Raml)",
          subtitle = "Vérifier si le thème répond fidèlement à l'intention",
          contentParagraphs = listOf(
            "Le Soma examine la concordance entre la maison de la question, M1 et les témoins pour s'assurer que le consultant est de bonne foi et que le sable parle clair (Ṣadiq).",
            "Si le thème montre une confusion extrême, le maître reporte la consultation."
          ),
          traditionalSchemaDescription = "Critères de vérification de la sincérité Ṣidq.",
          taskinaReference = "Ṣidq ar-Raml",
          exampleBinaryCode = "1212"
        ),
        ManbawoPageSection(
          pageNumber = 54,
          title = "Page 54 : L'Estimation de la Durée (Al-Mudda)",
          subtitle = "Awtād = Jours, Mā Yālī = Mois, Sawāqiṭ = Années",
          contentParagraphs = listOf(
            "Pour dater un événement, on observe la nature de la maison occupée par la figure clé : si elle réside dans un Watad, le délai se compte en jours ; dans un Mā Yālī, en mois ; dans un Sawāqiṭ, en années.",
            "L'élément de la figure affine encore la précision (Feu = rapide, Terre = lent)."
          ),
          traditionalSchemaDescription = "Échelle chronologique géomantique Al-Mudda.",
          taskinaReference = "Al-Mudda / Délais",
          exampleBinaryCode = "2212"
        ),
        ManbawoPageSection(
          pageNumber = 55,
          title = "Page 55 : La Recherche d'un Objet Perdu (Al-Khabīya)",
          subtitle = "Localisation par l'élément et l'orientation",
          contentParagraphs = listOf(
            "L'élément de la figure dominante et sa position dans les maisons indiquent si l'objet égaré se trouve en hauteur, enfoui dans la terre, près de l'eau ou dans un lieu sec.",
            "Le traité fournit des règles infaillibles de localisation."
          ),
          traditionalSchemaDescription = "Boussole géomantique pour la recherche d'objets.",
          taskinaReference = "Al-Khabīya",
          exampleBinaryCode = "1222"
        ),
        ManbawoPageSection(
          pageNumber = 56,
          title = "Page 56 : L'Art du Saraka (Offrandes d'Apaisement et de Charité)",
          subtitle = "Transformer le destin par l'aumône et le cœur pur",
          contentParagraphs = listOf(
            "La géomancie ouest-africaine n'est jamais fataliste : lorsqu'un danger ou une épreuve est détecté en M6, M12 ou par un Juge sévère, le Soma prescrit un Saraka (aumône ou offrande adaptée à l'élément).",
            "Donner du lait blanc, du mil, des noix de cola ou nourrir les nécessiteux dissipe les rigueurs du sort."
          ),
          traditionalSchemaDescription = "Tableau des correspondances de Saraka par élément.",
          taskinaReference = "Saraka / Aumône",
          exampleBinaryCode = "2222"
        ),
        ManbawoPageSection(
          pageNumber = 57,
          title = "Page 57 : Les Invocations Propitiatoires et les Sceaux",
          subtitle = "Associer la science des lettres (Ilm al-Huruf) au sable",
          contentParagraphs = listOf(
            "Les grands maîtres associent parfois le tracé géomantique à la récitation de sourates ou de noms divins spécifiques pour bénir la consultation et protéger le lieu de l'exercice.",
            "La prière et le sable unissent la main et l'esprit."
          ),
          traditionalSchemaDescription = "Sceaux magiques et géomantiques associés.",
          taskinaReference = "Ilm al-Huruf & Raml",
          exampleBinaryCode = "1111"
        ),
        ManbawoPageSection(
          pageNumber = 58,
          title = "Page 58 : L'Éthique et le Serment du Praticien (Soma / Karamoko)",
          subtitle = "Discrétion, bienveillance et secret professionnel",
          contentParagraphs = listOf(
            "Le livre s'achève par les recommandations morales : le praticien ne doit jamais utiliser son art pour nuire, divulguer les secrets d'un foyer ou inspirer la terreur.",
            "Il est le serviteur de la paix et de la justice dans la communauté."
          ),
          traditionalSchemaDescription = "Emblème de l'éthique du Soma.",
          taskinaReference = "Serment du Soma",
          exampleBinaryCode = "1221"
        ),
        ManbawoPageSection(
          pageNumber = 59,
          title = "Page 59 : Annexe I : Tables Complètes des 16 Figures",
          subtitle = "Récapitulatif des codes, éléments et natures",
          contentParagraphs = listOf(
            "Tableau synoptique reprenant l'intégralité des 16 figures géomantiques avec leurs noms arabes, mandingues, leurs codes binaires et leurs équivalences planétaires.",
            "Une référence indispensable pour l'étudiant."
          ),
          traditionalSchemaDescription = "Tableau synoptique complet des 16 figures.",
          taskinaReference = "Annexe I - Catalogue",
          exampleBinaryCode = "1122"
        ),
        ManbawoPageSection(
          pageNumber = 60,
          title = "Page 60 : Annexe II : Les 12 Maisons et leurs Mots-Clés",
          subtitle = "Aide-mémoire rapide du Tars",
          contentParagraphs = listOf(
            "Résumé condensé des rôles de M1 à M16 pour une consultation rapide sur le terrain.",
            "Chaque maison trouve ici son résumé en une phrase."
          ),
          traditionalSchemaDescription = "Aide-mémoire synoptique des 16 maisons.",
          taskinaReference = "Annexe II - Maisons",
          exampleBinaryCode = "2111"
        ),
        ManbawoPageSection(
          pageNumber = 61,
          title = "Page 61 : Annexe III : Formules de Vérification du Mizan",
          subtitle = "Algorithmes de contrôle d'erreur",
          contentParagraphs = listOf(
            "Rappels des formules mathématiques pour vérifier la parité du Juge et la somme des 96 points de l'écu.",
            "Assure l'infaillibilité du calcul."
          ),
          traditionalSchemaDescription = "Algorithmes de contrôle de parité.",
          taskinaReference = "Annexe III - Mizan",
          exampleBinaryCode = "2121"
        ),
        ManbawoPageSection(
          pageNumber = 62,
          title = "Page 62 : Annexe IV : Lexique Technique Arabe et Mandingue",
          subtitle = "Glossaire bilingue des termes du traité",
          contentParagraphs = listOf(
            "Traduction croisée des termes techniques : Tars, Takht, Shakl, Bayt, Watad, Naql, Bātīn, Mudda, Saraka, etc.",
            "Permet de relier les sources manuscrites sahéliennes et maghrébines."
          ),
          traditionalSchemaDescription = "Lexique bilingue de référence.",
          taskinaReference = "Annexe IV - Lexique",
          exampleBinaryCode = "1211"
        ),
        ManbawoPageSection(
          pageNumber = 63,
          title = "Page 63 : Notes Historiques sur les Manuscrits de Tombouctou",
          subtitle = "La tradition écrite de la géomancie ouest-africaine",
          contentParagraphs = listOf(
            "Rappel sur la conservation des manuscrits anciens en Afrique de l'Ouest, témoignant de la vitalité séculaire de cette science mathématique et spirituelle.",
            "La transmission de maître à élève demeure vivante."
          ),
          traditionalSchemaDescription = "Aperçu historique des manuscrits sahéliens.",
          taskinaReference = "Annexe V - Histoire",
          exampleBinaryCode = "2212"
        ),
        ManbawoPageSection(
          pageNumber = 64,
          title = "Page 64 : Index thématique des Sujets Traités",
          subtitle = "Guide de recherche par mots-clés dans le Manbaʿ",
          contentParagraphs = listOf(
            "Index alphabétique des chapitres, des figures et des techniques abordées dans l'ouvrage de référence.",
            "Facilite l'étude approfondie."
          ),
          traditionalSchemaDescription = "Index méthodique.",
          taskinaReference = "Index Manbaʿ",
          exampleBinaryCode = "2222"
        ),
        ManbawoPageSection(
          pageNumber = 65,
          title = "Page 65 : Postface de l'Éditeur et Transcripteur",
          subtitle = "Note sur la fidélité de la traduction et des schémas",
          contentParagraphs = listOf(
            "Remerciements aux maîtres et gardiens de la tradition qui ont permis de consigner fidèlement ces enseignements en français et en arabe.",
            "Que ce savoir éclaire les pas de chaque chercheur de vérité."
          ),
          traditionalSchemaDescription = "Sceau final de l'éditeur.",
          taskinaReference = "Postface",
          exampleBinaryCode = "1111"
        ),
        ManbawoPageSection(
          pageNumber = 66,
          title = "Page 66 : Colophon et Bénédiction Finale",
          subtitle = "Fin du traité Manbaʿ uṣūl ar-raml",
          contentParagraphs = listOf(
            "Ainsi s'achève la transcription intégrale des 66 pages du traité Manbaʿ uṣūl ar-raml (Manbawo), présenté dans son intégralité avec ses chapitres, ses schémas, ses thèmes et ses règles de calcul.",
            "Prochaine étape : intégration des autres manuscrits et traités de géomancie."
          ),
          traditionalSchemaDescription = "Colophon final du manuscrit.",
          taskinaReference = "Colophon",
          exampleBinaryCode = "1222"
        )
      )
    )
  )
}
