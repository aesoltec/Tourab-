package com.example.domain

object AcademyCurriculum {

  val modules: List<AcademyModule> = listOf(
    // =========================================================================
    // 0. MATERNELLE — L'Éveil du Sable (3 leçons)
    // =========================================================================
    AcademyModule(
      id = "mat_1",
      rank = AcademicRank.MATERNELLE,
      orderInRank = 1,
      title = "Le Trait Impair (1) et le Trait Pair (2)",
      durationLabel = "5 min",
      keyConcept = "Tout l'alphabet du sable (Turabu) repose sur deux polarités : 1 point (impair / actif) et 2 points (pair / réceptif).",
      bodyParagraphs = listOf(
        "En Afrique de l'Ouest — chez les Bambaras, Malinkés, Soninkés, Peuls et Haoussas — le maître géomancien trace de droite à gauche quatre séries de traits rapides sur un plateau de sable fin, sans jamais les compter à l'avance.",
        "Une fois les quatre rangées tracées, il regroupe les traits deux par deux. S'il reste un trait isolé en fin de ligne, il inscrit UN POINT (1, impair, principe actif). Si tous les traits forment des paires exactes, il inscrit DEUX POINTS (2, pair, principe d'accueil).",
        "Ce geste ancestral met en silence le mental calculateur pour laisser parler l'intuition profonde et l'ordre du monde."
      ),
      interactiveTip = "Règle d'or : 1 point = mouvement, unité, élan masculin/actif ; 2 points = accueil, stabilité, dualité, matière.",
      exampleFigureBinary = "1121",
      xpReward = 50,
    ),
    AcademyModule(
      id = "mat_2",
      rank = AcademicRank.MATERNELLE,
      orderInRank = 2,
      title = "Anatomie d'une Figure : Tête, Poitrine, Ventre & Pieds",
      durationLabel = "6 min",
      keyConcept = "Les 4 étages lus de haut en bas incarnent Feu (Tête), Air (Poitrine), Eau (Ventre) et Terre (Pieds).",
      bodyParagraphs = listOf(
        "Chaque figure géomantique est un être vivant à quatre étages. La 1re ligne (sommet) est la TÊTE (Feu : volonté, pensée, début d'action) ; la 2e est la POITRINE (Air : souffle, parole, échanges) ; la 3e est le VENTRE (Eau : émotions, secret, circulation) ; la 4e est les PIEDS (Terre : ancrage, corps, aboutissement).",
        "Avec 4 étages pouvant prendre chacun 1 ou 2 points, l'univers géomantique compte exactement 2 × 2 × 2 × 2 = 16 figures : ni 15, ni 17."
      ),
      interactiveTip = "Comparez toujours la Tête (ligne 1) et les Pieds (ligne 4) : 1 en Tête déclenche vite ; 2 aux Pieds stabilise la conclusion.",
      exampleFigureBinary = "1111",
      xpReward = 50,
    ),
    AcademyModule(
      id = "mat_3",
      rank = AcademicRank.MATERNELLE,
      orderInRank = 3,
      title = "Préparation Rituelle & Éthique du Demandeur",
      durationLabel = "5 min",
      keyConcept = "Une question claire, un cœur apaisé et le respect du sable conditionnent la justesse du tirage.",
      bodyParagraphs = listOf(
        "Les anciens Karamoko enseignent qu'on ne frappe pas le sable par jeu ou par moquerie. Avant de tracer, l'esprit formule une seule intention précise, située dans le temps et dans un domaine de vie concret.",
        "On ne recommence jamais un même tirage immédiatement parce que la réponse déplaît : le sable dit la vérité de l'instant et propose ensuite le remède (Saraka) plutôt que la fuite."
      ),
      interactiveTip = "Dans l'Atelier du Sable, prenez trois respirations calmes avant de frapper vos 16 lignes élémentaires.",
      exampleFigureBinary = "2211",
      xpReward = 50,
    ),

    // =========================================================================
    // 1. PRIMAIRE — Les 16 Figures Sacrées (3 leçons)
    // =========================================================================
    AcademyModule(
      id = "pri_1",
      rank = AcademicRank.PRIMAIRE,
      orderInRank = 1,
      title = "Appellations d'Afrique de l'Ouest & Récits Fondateurs",
      durationLabel = "7 min",
      keyConcept = "En tradition bamanankan et mandingue, chaque figure porte le nom d'un prophète, d'un ancêtre ou d'une force morale.",
      bodyParagraphs = listOf(
        "Loin des étiquettes latines abstraites, l'Afrique de l'Ouest nomme ses figures d'après des figures spirituelles vivantes : Youssouf (Sédjou), Adama, Malejou, Albayada (Idrissa), Tariki (Ibrahim), Ngansa (Issa), Lomara (Oumar), Mankoussi (Ayoub).",
        "Suivent Kalalaw (Allahou Talla), Mansa Solomani (Salomon), Badra Aliou, Nounkoro (Noé), Loussine (Moussa/Hassane), Tontigui (Garib), Mori Zoumana et Jamati Moussa (Moussa). Connaître la vie de chacun éclaire aussitôt le message du sable."
      ),
      interactiveTip = "Mankoussi (Ayoub/Job) enseigne l'endurance dans l'épreuve ; Nounkoro (Noé) promet l'arche salvatrice dans la tempête.",
      exampleFigureBinary = "1222",
      xpReward = 70,
    ),
    AcademyModule(
      id = "pri_2",
      rank = AcademicRank.PRIMAIRE,
      orderInRank = 2,
      title = "Polarité & Forme : Les 4 Familles de Mouvement (4×4=16)",
      durationLabel = "6 min",
      keyConcept = "La comparaison entre la Tête (ligne 1) et les Pieds (ligne 4) partage parfaitement les 16 figures en 4 Mobiles, 4 Fixes, 4 Entrantes et 4 Sortantes.",
      bodyParagraphs = listOf(
        "En comparant la 1re rangée (Tête / Feu) et la 4e rangée (Pieds / Terre), la géomancie établit 4 groupes rigoureusement équilibrés de 4 figures :",
        "• 4 Mobiles (1xx1 : Youssouf, Tariki, Mansa Solomani, Tontigui) : tête et pieds ouverts, la situation bouge vite et voyage.",
        "• 4 Fixes (2xx2 : Albayada, Lomara, Badra Aliou, Moussa) : tête et pieds posés et stables, la situation s'enracine durablement.",
        "• 4 Entrantes (2xx1 : Malejou, Mankoussi, Nounkoro, Mori Zoumana) : tête réceptive et pied d'ancrage, ce qui arrive s'installe.",
        "• 4 Sortantes (1xx2 : Adama, Ngansa, Kalalaw, Loussine) : tête active et base ouverte, l'énergie se diffuse vers l'extérieur."
      ),
      interactiveTip = "Pour une question financière (M2), une figure Entrante retient l'argent ; pour une maladie (M6), une Sortante évacue le mal !",
      exampleFigureBinary = "2111",
      xpReward = 70,
    ),
    AcademyModule(
      id = "pri_3",
      rank = AcademicRank.PRIMAIRE,
      orderInRank = 3,
      title = "Nature, Couleurs, Directions & Tempéraments",
      durationLabel = "7 min",
      keyConcept = "Chaque figure résonne avec un Élément, un point cardinal, une couleur symbolique et un tempérament.",
      bodyParagraphs = listOf(
        "Un maître géomancien mémorise les correspondances sensorielles des 16 figures : Albayada (Eau, Blanc, Est, sérénité), Lomara (Eau, Rouge, Nord, passion/conflit), Mansa Solomani (Terre, Noir/Or, Centre, secret royal).",
        "Ces attributs orientent non seulement la lecture psychologique du thème, mais dictent aussi la couleur, le jour et la nature exacte de l'offrande (Saraka) lorsqu'il faut apaiser une maison."
      ),
      interactiveTip = "Dans l'onglet « 16 Figures », ouvrez plusieurs fiches et observez comment couleur, direction et Élément se répondent.",
      exampleFigureBinary = "2212",
      xpReward = 80,
    ),

    // =========================================================================
    // 2. COLLÈGE — Maisons & Tasakîn (3 leçons)
    // =========================================================================
    AcademyModule(
      id = "col_1",
      rank = AcademicRank.COLLEGE,
      orderInRank = 1,
      title = "Les 12 Maisons de la Vie (M1 à M12)",
      durationLabel = "7 min",
      keyConcept = "Chaque maison incarne un théâtre précis de l'existence : du Soi (M1) aux Épreuves cachées (M12).",
      bodyParagraphs = listOf(
        "Le plateau géomantique classe le réel en 12 maisons actives : M1 (le Demandeur, sa santé et son état d'esprit), M2 (les Biens, l'argent et la nourriture), M3 (frères, voisins, démarches quotidiennes), M4 (Foyer, père, patrimoine, terre).",
        "Puis M5 (enfants, amour, création), M6 (maladies, travail subalterne, serviteurs), M7 (mariage, associés, adversaires déclarés), M8 (transformations, héritages, crises), M9 (grands voyages, religion, savoir), M10 (pouvoir, gloire, chef, carrière), M11 (amis, appuis, espoirs) et M12 (ennemis cachés, blocages, sacrifices)."
      ),
      interactiveTip = "Ne jugez jamais une figure isolément : une figure réputée dure en M2 devient protectrice en M6 ou M12 !",
      exampleFigureBinary = "1212",
      xpReward = 90,
    ),
    AcademyModule(
      id = "col_2",
      rank = AcademicRank.COLLEGE,
      orderInRank = 2,
      title = "Maisons M13 à M16 & Les Maisons de Repos",
      durationLabel = "7 min",
      keyConcept = "M13–M16 jugent l'histoire ; la Maison de repos révèle si une figure règne chez elle.",
      bodyParagraphs = listOf(
        "Au-delà des 12 maisons de vie siègent les 4 maisons de synthèse : M13 (Témoin Droit : causes passées et demandeur), M14 (Témoin Gauche : futur proche et objet de la quête), M15 (le Juge : verdict objectif) et M16 (la Sentence / Ala ka Kuma : Parole finale).",
        "De plus, chaque figure possède une maison natale appelée « Maison de repos ». Quand une figure tombe dans sa maison de repos lors d'un tirage (ex : Youssouf en M1, Adama en M2, Mansa Solomani en M10), sa puissance et sa véracité sont décuplées."
      ),
      interactiveTip = "Notre moteur signale automatiquement chaque figure qui siège dans sa demeure natale selon le Taskin actif !",
      exampleFigureBinary = "1221",
      xpReward = 90,
    ),
    AcademyModule(
      id = "col_3",
      rank = AcademicRank.COLLEGE,
      orderInRank = 3,
      title = "Les 12 Tasakîn : Nombre, Contexte, Méthode & But",
      durationLabel = "10 min",
      keyConcept = "La tradition unifie 12 Tasakîn canoniques reliant l'Afrique de l'Ouest (Bamanankan) aux traités d''Ilm al-Raml et d'Al-Fulak al-Mashhun.",
      bodyParagraphs = listOf(
        "On dénombre 12 grands systèmes documentés : 1) Bamanankan & Bazdah (Feu=2, Air=7, Eau=4, Terre=8 mod 16 : identité mathématique exacte entre le Mali et Al-Zanati !) ; 2) Al-Zanati (Al-Falak al-Dair) ; 3) Abdah Calculé (1-2-4-8, Jawz al-Zawj d'Al-Barbari) ; 4) Abdah Hermétique ; 5) Quatuors Élémentaires 360° ; 6) Ayqa'gh (1-10-100-1000 mod 16).",
        "7) Al-Maratib (Dignités Royales) ; 8) Al-Mizaj (Humeurs) ; 9) Al-Abda (Densité 4–8 points) ; 10) Al-Mudda & Al-Dairah (Triangulaires 1..136 d'Ibn Habib) ; 11) Al-Burooj (12 Signes) ; 12) Al-Adhdad (Paires inversées)."
      ),
      interactiveTip = "Ouvrez l'onglet « 16 Figures » → « Tasakîn » pour étudier le contexte, la méthode, la procédure et le tracé 1..16 des 12 Tasakîn !",
      exampleFigureBinary = "1122",
      xpReward = 110,
    ),

    // =========================================================================
    // 3. LYCÉE — Algèbre Sacrée & Mizan (3 leçons)
    // =========================================================================
    AcademyModule(
      id = "lyc_1",
      rank = AcademicRank.LYCEE,
      orderInRank = 1,
      title = "Former les 4 Filles (M5 à M8) à partir des 4 Mères",
      durationLabel = "7 min",
      keyConcept = "Les 4 Filles se lisent simplement en prenant les étages des 4 Mères de gauche à droite ou de droite à gauche.",
      bodyParagraphs = listOf(
        "On ne tire au hasard que 4 figures Mères (M1, M2, M3, M4). Les 4 Filles en sortent directement par une lecture en travers :",
        "La 1re Fille (M5) rassemble les 4 lignes du haut (Têtes / Feu) de M1, M2, M3 et M4. La 2e Fille (M6) rassemble leurs 4 lignes Air (Poitrines), M7 leurs 4 lignes Eau (Ventres) et M8 leurs 4 lignes Terre (Pieds)."
      ),
      interactiveTip = "Si vous changez la tête d'une seule Mère, la Fille M5 change aussitôt et entraîne M11, M14, M15 et M16 avec elle !",
      exampleFigureBinary = "2122",
      xpReward = 110,
    ),
    AcademyModule(
      id = "lyc_2",
      rank = AcademicRank.LYCEE,
      orderInRank = 2,
      title = "Addition des Figures : Nièces, Témoins, Juge & M16",
      durationLabel = "8 min",
      keyConcept = "Règle simple d'addition : 1+1 donne 2 (pair), 2+2 donne 2 (pair), 1+2 donne 1 (impair).",
      bodyParagraphs = listOf(
        "Pour unir deux figures, on additionne leurs points étage par étage : deux nombres identiques donnent 2 points (pair), et un 1 avec un 2 donnent 1 point (impair).",
        "Les 8 dernières maisons se calculent ainsi étape par étape : M9 = M1+M2, M10 = M3+M4, M11 = M5+M6, M12 = M7+M8. Ensuite les Témoins : M13 = M9+M10 et M14 = M11+M12. Puis le Juge M15 = M13+M14, et enfin le Mot final M16 = M15+M1."
      ),
      interactiveTip = "Moussa (2-2-2-2) ne modifie jamais la figure avec laquelle on l'additionne : elle reste exactement la même !",
      exampleFigureBinary = "2121",
      xpReward = 110,
    ),
    AcademyModule(
      id = "lyc_3",
      rank = AcademicRank.LYCEE,
      orderInRank = 3,
      title = "Le Mizan & Sidq al-Raml : Vérifier la Justesse du Thème",
      durationLabel = "8 min",
      keyConcept = "Le Mizan contrôle la parité du Juge (toujours pair) ; Sidq al-Raml vérifie si le sable répond avec sincérité.",
      bodyParagraphs = listOf(
        "Avant toute lecture, le Maître applique le « Mizan » : la somme des points de M15 vaut obligatoirement 4, 6 ou 8 (toujours pair). De plus, l'équilibre existe même dans le thème au repos (disposition initiale de repos) : les quatre quarts de la roue géomantique s'équilibrent mathématiquement à 24 points chacun (M1–M4 = 24 pts, M5–M8 = 24 pts, M9–M12 = 24 pts, M13–M16 = 24 pts), pour un total absolu de 96 points.",
        "Si cette figure témoin figure déjà dans les 16 maisons de l'écu, le thème parle clair (Sadiq). Si toutes les Mères sont Fixes ou Sortantes, le maître recommande d'apaiser le doute intérieur (Idtirab al-Niyyah)."
      ),
      interactiveTip = "Notre Atelier calcule automatiquement le Mizan et le Sidq al-Raml à chaque tirage !",
      exampleFigureBinary = "1112",
      xpReward = 120,
    ),

    // =========================================================================
    // 4. LICENCE — Passations, Regards & Voie du Point (3 leçons)
    // =========================================================================
    AcademyModule(
      id = "lic_1",
      rank = AcademicRank.LICENCE,
      orderInRank = 1,
      title = "Passations, Pont Secret & Nazar / Nutq / Ittisal / Infisal",
      durationLabel = "8 min",
      keyConcept = "Les figures qui se répètent relient des domaines de la vie ; changer un seul étage dévoile Regard, Parole, Union et Issue.",
      bodyParagraphs = listOf(
        "Lorsqu'une même figure apparaît dans deux ou trois maisons (Passation), elle crée un pont direct entre ces domaines de vie. De même, additionner M1 et la maison de votre question (Mq) montre ce qui lie votre état d'esprit à votre objectif.",
        "Dans Al-Fulak al-Mashhun (pp. 40–41, 225–245), on observe aussi ce qui change si l'on inverse un seul étage (1↔2) : la Tête (Feu) montre le Regard (Nazar), la Poitrine (Air) la Parole (Nutq), le Ventre (Eau) l'Entente (Ittisal) et les Pieds (Terre) l'Issue finale (Infisal)."
      ),
      interactiveTip = "Consultez la section 10 du résultat pour voir facilement le Regard, la Parole, l'Union et l'Issue autour de votre question.",
      exampleFigureBinary = "2112",
      xpReward = 130,
    ),
    AcademyModule(
      id = "lic_2",
      rank = AcademicRank.LICENCE,
      orderInRank = 2,
      title = "Comment les 12 Maisons se regardent entre elles",
      durationLabel = "8 min",
      keyConcept = "Selon l'écart entre M1 et votre maison ciblée, la situation est fluide, face à face ou demande un effort.",
      bodyParagraphs = listOf(
        "Pour savoir si votre posture (M1) s'accorde avec la maison de votre question (Mq), on compte simplement le nombre de maisons qui les séparent :",
        "• Écart de 4 maisons (M1–M5, M1–M9) : Entente naturelle (Trigone), l'affaire avance sans grand obstacle.\n• Écart de 2 maisons (M1–M3, M1–M11) : Bonne ouverture grâce aux proches ou aux amis.\n• Écart de 3 maisons (M1–M4, M1–M10) : Effort nécessaire (Carré), il faut persévérer.\n• Écart de 6 maisons (M1–M7) : Face-à-face direct (Opposition), dialogue ou négociation indispensable."
      ),
      interactiveTip = "Les maisons situées à 1 ou 5 pas de M1 (M2, M6, M8, M12) agissent de façon plus discrète, sans contact direct avec M1.",
      exampleFigureBinary = "1211",
      xpReward = 130,
    ),
    AcademyModule(
      id = "lic_3",
      rank = AcademicRank.LICENCE,
      orderInRank = 3,
      title = "D'où vient la réponse (Voie du Point) & Les 4 Forces pures",
      durationLabel = "9 min",
      keyConcept = "Remonter les points impairs depuis le Juge et rassembler Feu pur, Air pur, Eau pure et Terre pure.",
      bodyParagraphs = listOf(
        "La « Voie du Point » remonte le fil des points impairs (1) depuis le Juge (M15) en passant par les Témoins et Nièces jusqu'à la maison de départ (M1 à M8) qui déclenche vraiment la situation.",
        "De plus, Al-Fulak al-Mashhun (pp. 77–79) extrait les 4 Essences pures en réunissant les lignes Feu de M1, M5, M9, M13 ; l'Air de M2, M6, M10, M14 ; l'Eau de M3, M7, M11, M15 et la Terre de M4, M8, M12, M16 pour révéler l'ambiance profonde du tirage."
      ),
      interactiveTip = "Observez à la fois la maison d'origine (section 6) et les 4 forces pures (section 11) lors de vos tirages.",
      exampleFigureBinary = "1121",
      xpReward = 140,
    ),

    // =========================================================================
    // 5. MASTER — Amitié, Dignités & Saraka (3 leçons)
    // =========================================================================
    AcademyModule(
      id = "mas_1",
      rank = AcademicRank.MASTER,
      orderInRank = 1,
      title = "Amitié & Inimitié des 4 Éléments",
      durationLabel = "7 min",
      keyConcept = "Feu+Air et Eau+Terre s'entraident ; Feu+Eau et Air+Terre se freinent.",
      bodyParagraphs = listOf(
        "Un Maître vérifie toujours comment les éléments se répondent : le Feu et l'Air s'entraident (le souffle attise la flamme), l'Eau et la Terre se fécondent (la pluie fait pousser le champ).",
        "À l'inverse, Feu contre Eau crée des tensions, et Air contre Terre crée des blocages pratiques. Ce rapport entre M1, votre question et le Juge montre si la route est calme ou demande de la patience."
      ),
      interactiveTip = "Utilisez l'« Atelier d'Addition » dans l'Académie pour tester comment deux figures s'entendent ensemble !",
      exampleFigureBinary = "2212",
      xpReward = 150,
    ),
    AcademyModule(
      id = "mas_2",
      rank = AcademicRank.MASTER,
      orderInRank = 2,
      title = "Batin al-Takht, Awtad & Renversement en M6/M12",
      durationLabel = "9 min",
      keyConcept = "Le Thème Caché (Batin) s'obtient en copulant chaque maison avec son résident natal ; M6/M12 inversent les pertes.",
      bodyParagraphs = listOf(
        "Règle cardinale des Karamoko : en M6 (maladie) et en M12 (ennemis), les figures de perte ou de sortie (Ngansa, Loussine) deviennent favorables car elles évacuent le mal. Les maîtres vérifient aussi la cadence : Awtad (M1,4,7,10 = Présent), Ma Yali (M2,5,8,11 = Futur) et Sawaqit (M3,6,9,12 = Passé).",
        "Enfin, la technique du Batin al-Takht (Al-Fulak al-Mashhun, pp. 141–143) copule chaque maison Mi avec la figure résidente du Taskin actif pour dévoiler les forces occultes absentes du thème apparent."
      ),
      interactiveTip = "Dans l'Atelier du Sable, activez le bouton « Thème Caché (Batin) » sur l'écu des 16 maisons pour contempler ce second visage du thème !",
      exampleFigureBinary = "1212",
      xpReward = 150,
    ),
    AcademyModule(
      id = "mas_3",
      rank = AcademicRank.MASTER,
      orderInRank = 3,
      title = "L'Art Sacré du Saraka (Offrandes & Rééquilibrage)",
      durationLabel = "8 min",
      keyConcept = "Le Saraka transforme le diagnostic du sable en geste éthique de paix et de charité.",
      bodyParagraphs = listOf(
        "En Afrique de l'Ouest, la divination n'est jamais fataliste. Là où une tension apparaît (M6, M12, M15 ou Juge défavorable), le maître prescrit un Saraka accordé à l'élément, la couleur et la direction de la figure concernée.",
        "Lait frais ou tissu blanc pour Albayada, noix de cola rouges ou partage chaleureux pour Lomara, repas communautaire pour Moussa, soutien discret aux voyageurs pour Tariki : le Saraka dénoue l'orgueil et réconcilie le demandeur avec la communauté."
      ),
      interactiveTip = "Un Saraka accompli sans cœur pur reste lettre morte ; le don sincère et discret opère la vraie transformation.",
      exampleFigureBinary = "2221",
      xpReward = 160,
    ),

    // =========================================================================
    // 6. DOCTORAT — Maître Suprême (Soma / Karamoko) (3 leçons)
    // =========================================================================
    AcademyModule(
      id = "doc_1",
      rank = AcademicRank.DOCTORAT,
      orderInRank = 1,
      title = "Lecture Multi-Tasakîn : Croiser les 12 Systèmes",
      durationLabel = "10 min",
      keyConcept = "Le Soma superpose les 12 Tasakîn et la datation triangulaire d'Ibn Habib sur un même écu.",
      bodyParagraphs = listOf(
        "À l'échelon doctoral, on choisit le Taskin exact : Bamanankan/Bazdah (2-7-4-8) pour la vie générale et le Saraka ; Al-Zanati pour un litige ; Abdah (1-2-4-8) pour l'objet caché ; Ayqa'gh (1-10-100-1000) pour les grandes quantités ; Al-Maratib pour l'autorité ; Al-Mizaj pour la santé ; Al-Mudda (triangulaires 1..136) pour dater au jour près ; Al-Burooj pour les aspects et Al-Adhdad pour renverser un blocage.",
        "En reliant ainsi la tradition mandingue ouest-africaine aux enseignements complets d'Al-Fulak al-Mashhun (Cheikh al-Bahri, Al-Zanati, Khalaf al-Barbari), le Maître Suprême lit à la fois le visible (Zahir) et l'invisible (Batin)."
      ),
      interactiveTip = "Dans l'Atelier du Sable, basculez entre les 12 Tasakîn et observez Batin, Mudda, Sidq et Voie du Point se recalculer en direct !",
      exampleFigureBinary = "1221",
      xpReward = 180,
    ),
    AcademyModule(
      id = "doc_2",
      rank = AcademicRank.DOCTORAT,
      orderInRank = 2,
      title = "Synthèse Suprême : Du Demandeur à Ala ka Kuma (M16)",
      durationLabel = "10 min",
      keyConcept = "Relier M1, Mq, M1⊕Mq, Voie du Point, Témoins M13–M14, Juge M15 et Sentence M16 en un récit unique.",
      bodyParagraphs = listOf(
        "Le Maître Suprême déroule la lecture en quatre vagues : 1) L'état d'âme du consultant (M1) et sa résonance avec sa question (Mq, Aspect, Amitié Élémentaire, M1⊕Mq) ; 2) Les racines dynamiques (Passations et Voie du Point) ; 3) L'arc temporel (Témoin Droit M13 → Témoin Gauche M14 → Verdict du Juge M15 vérifié par le Mizan).",
        "4) Enfin, la 16e Maison (Ala ka Kuma = M15 ⊕ M1) révèle la sagesse spirituelle finale : comment l'être humain s'accorde avec la décision du destin."
      ),
      interactiveTip = "Avant de lire l'analyse automatique d'un tirage, entraînez-vous à résumer vous-même ce que disent les 16 maisons.",
      exampleFigureBinary = "2211",
      xpReward = 200,
    ),
    AcademyModule(
      id = "doc_3",
      rank = AcademicRank.DOCTORAT,
      orderInRank = 3,
      title = "Serment du Soma : Transmission, Discrétion & Justice",
      durationLabel = "8 min",
      keyConcept = "La maîtrise des 16 figures oblige à la bienveillance, au secret professionnel et à l'humilité.",
      bodyParagraphs = listOf(
        "Celui qui accède au rang de Soma ou Karamoko devient gardien de la parole d'autrui. Il ne profite jamais de la peur d'un consultant, n'annonce jamais la mort de façon brute et n'encourage jamais la haine ni la division familiale.",
        "Son devoir ultime est de rendre au demandeur sa responsabilité, son courage et la paix avec ses semblables. C'est à cette condition que le savoir ancestral demeure vivant d'âge en âge."
      ),
      interactiveTip = "Vous détenez désormais toutes les clés de la tradition : passez l'Examen Doctoral pour recevoir votre titre !",
      exampleFigureBinary = "2222",
      xpReward = 220,
    ),
  )

  val quizzesByRank: Map<AcademicRank, List<QuizQuestion>> = mapOf(
    AcademicRank.MATERNELLE to listOf(
      QuizQuestion(
        id = "q_mat_1",
        prompt = "Lorsqu'une ligne tracée sur le sable laisse un nombre IMPAIR de traits, comment la note-t-on ?",
        options = listOf("Un point (1)", "Deux points (2)", "Trois points (3)"),
        correctIndex = 0,
        explanation = "Tout reste impair vaut 1 point (actif) ; tout reste pair vaut 2 points (réceptif).",
      ),
      QuizQuestion(
        id = "q_mat_2",
        prompt = "Dans quel ordre lit-on les 4 étages d'une figure, de haut en bas ?",
        options = listOf("Terre, Eau, Air, Feu", "Feu, Air, Eau, Terre", "Air, Feu, Terre, Eau"),
        correctIndex = 1,
        explanation = "La Tête est le Feu, la Poitrine l'Air, le Ventre l'Eau et les Pieds la Terre.",
      ),
      QuizQuestion(
        id = "q_mat_3",
        prompt = "Que doit-on éviter après avoir obtenu un tirage qui déplaît ?",
        options = listOf("Accomplir un Saraka apaisant", "Répéter aussitôt le même tirage par entêtement", "Méditer sur la maison racine"),
        correctIndex = 1,
        explanation = "Le sable répond à l'instant présent ; répéter immédiatement la question brouille le miroir.",
      ),
    ),
    AcademicRank.PRIMAIRE to listOf(
      QuizQuestion(
        id = "q_pri_1",
        prompt = "Quelle figure ouest-africaine correspond au code binaire 1-2-2-2 (Joie, Chance, Baraka) ?",
        options = listOf("Lomara", "Adama", "Mankoussi"),
        correctIndex = 1,
        explanation = "Adama (1222) porte une tête unique sur trois bases paires : c'est la joie et l'ouverture.",
        figureBinaryHint = "1222",
      ),
      QuizQuestion(
        id = "q_pri_2",
        prompt = "Pourquoi dit-on que Nounkoro (2211) est une figure ENTRANTE ?",
        options = listOf("Sa pointe unique regarde vers le haut", "Sa base large est en haut et sa pointe descend vers la Terre", "Elle contient 8 points"),
        correctIndex = 1,
        explanation = "Avec 2-2 en haut et 1-1 en bas, l'énergie pénètre et s'enracine durablement dans la maison.",
        figureBinaryHint = "2211",
      ),
      QuizQuestion(
        id = "q_pri_3",
        prompt = "Quelle figure a pour code 2-2-2-2 et symbolise l'assemblée et le peuple ?",
        options = listOf("Tariki", "Moussa (Jamati Moussa)", "Youssouf"),
        correctIndex = 1,
        explanation = "Moussa (2222) représente la foule et le miroir communautaire, à l'opposé de Tariki (1111).",
        figureBinaryHint = "2222",
      ),
    ),
    AcademicRank.COLLEGE to listOf(
      QuizQuestion(
        id = "q_col_1",
        prompt = "Quelle maison gouverne le mariage, les contrats et les adversaires déclarés ?",
        options = listOf("Maison 4 (So)", "Maison 7 (Furu)", "Maison 10 (Fanga)"),
        correctIndex = 1,
        explanation = "La Maison 7 (Furu) se tient directement en face de la Maison 1 (le Demandeur).",
      ),
      QuizQuestion(
        id = "q_col_2",
        prompt = "Que signifie la « Maison de repos » d'une figure dans un Taskin ?",
        options = listOf("Sa maison natale où son influence est amplifiée", "Une maison toujours négative", "La 16e maison uniquement"),
        correctIndex = 0,
        explanation = "Quand une figure siège dans sa demeure natale (ex : Mansa Solomani en M10 Bamanankan), elle règne chez elle.",
      ),
      QuizQuestion(
        id = "q_col_3",
        prompt = "Quel Taskin utilise les poids 2-7-4-8 (Cercle des 4 Éléments) et quel Taskin sert à dater par le nombre de points ?",
        options = listOf("Bazdah/Al-Dairah (éléments) et Al-Abda/Al-Adad (poids)", "Al-Mizaj et Bamanankan uniquement", "Uniquement Al-Zanati"),
        correctIndex = 0,
        explanation = "Bazdah (Al-Dairah) divise les 360° en 4 quatuors élémentaires, tandis que Al-Abda (Al-Adad) classe de 4 à 8 points pour le calcul et la datation.",
      ),
    ),
    AcademicRank.LYCEE to listOf(
      QuizQuestion(
        id = "q_lyc_1",
        prompt = "Quel est le résultat quand on additionne Tariki (1111) et Moussa (2222) ?",
        options = listOf("2222 (Moussa)", "1111 (Tariki)", "1212 (Ngansa)"),
        correctIndex = 1,
        explanation = "1+2 donne 1 (impair) sur chaque étage : additionner avec Moussa (2222) laisse toute figure inchangée !",
      ),
      QuizQuestion(
        id = "q_lyc_2",
        prompt = "Comment sont formées les 4 Filles (M5, M6, M7, M8) ?",
        options = listOf("Par tirage aléatoire", "En lisant en travers les 4 étages des Mères M1–M4", "En additionnant M13 et M14"),
        correctIndex = 1,
        explanation = "M5 rassemble les 4 Têtes (Feu) des Mères, M6 leurs 4 lignes Air, M7 l'Eau et M8 la Terre.",
      ),
      QuizQuestion(
        id = "q_lyc_3",
        prompt = "À quoi sert le Mizan (la Balance) lors de la vérification du Juge M15 ?",
        options = listOf("À s'assurer que le total de points de M15 est toujours PAIR", "À modifier les Mères", "À remplacer M16"),
        correctIndex = 0,
        explanation = "Par conservation mathématique de la parité, M15 ne peut contenir que 4, 6 ou 8 points (toujours pair).",
      ),
    ),
    AcademicRank.LICENCE to listOf(
      QuizQuestion(
        id = "q_lic_1",
        prompt = "Que révèle une « Passation » entre M2 et M10 ?",
        options = listOf("Une erreur de calcul", "Un lien direct entre les finances et la carrière/autorité", "L'absence d'énergie"),
        correctIndex = 1,
        explanation = "La même figure répétée en M2 et M10 montre que les ressources matérielles découlent de la fonction.",
      ),
      QuizQuestion(
        id = "q_lic_2",
        prompt = "Quelle relation relie M1 à M5 et M1 à M9 (écart de 4 maisons) ?",
        options = listOf("Un face-à-face tendu", "Une entente naturelle et fluide (Trigone)", "Un obstacle majeur"),
        correctIndex = 1,
        explanation = "Un écart de 4 maisons forme une entente naturelle : les affaires avancent sans grand obstacle.",
      ),
      QuizQuestion(
        id = "q_lic_3",
        prompt = "Que permet d'identifier « La Voie du Point » (Tariq al-Nuqta) ?",
        options = listOf("La maison racine (M1–M8) d'où part l'impulsion qui produit le Juge", "Uniquement la couleur du Saraka", "La durée du voyage"),
        correctIndex = 0,
        explanation = "En remontant le point impair depuis M15 via les Témoins et Nièces, la Voie du Point dévoile le déclencheur réel.",
      ),
    ),
    AcademicRank.MASTER to listOf(
      QuizQuestion(
        id = "q_mas_1",
        prompt = "Quels couples d'éléments sont en « Amitié Élémentaire » ?",
        options = listOf("Feu & Eau / Air & Terre", "Feu & Air / Eau & Terre", "Feu & Terre uniquement"),
        correctIndex = 1,
        explanation = "L'Air attise le Feu et l'Eau féconde la Terre : ce sont les deux grandes amitiés élémentaires.",
      ),
      QuizQuestion(
        id = "q_mas_2",
        prompt = "Pourquoi Ngansa (la Perte, 1212) peut-elle être favorable en Maison 6 ou Maison 12 ?",
        options = listOf("Parce qu'elle annonce la perte de la maladie ou des ennemis", "Parce qu'elle donne toujours de l'or", "Parce qu'elle est fixe"),
        correctIndex = 0,
        explanation = "Perdre ce qui nuit (maladie en M6, blocages/ennemis en M12) est une libération !",
        figureBinaryHint = "1212",
      ),
      QuizQuestion(
        id = "q_mas_3",
        prompt = "À quoi sert le Saraka en géomancie ouest-africaine ?",
        options = listOf("À remplacer le calcul des Filles", "À rééquilibrer les tensions du thème par le don, la couleur juste et l'humilité", "À changer les Mères déjà tracées"),
        correctIndex = 1,
        explanation = "Le Saraka harmonise les influences difficiles repérées en M6, M12 ou M15 par un acte généreux.",
      ),
    ),
    AcademicRank.DOCTORAT to listOf(
      QuizQuestion(
        id = "q_doc_1",
        prompt = "Quel couple est impossible en Maison 15 (le Juge) quelle que soit la question ?",
        options = listOf("Nounkoro (2211) ou Moussa (2222)", "Adama (1222) ou Youssouf (1121)", "Mansa Solomani (1221) ou Tariki (1111)"),
        correctIndex = 1,
        explanation = "Adama (7 points) et Youssouf (5 points) ont une somme impaire et ne peuvent jamais siéger en M15 !",
      ),
      QuizQuestion(
        id = "q_doc_2",
        prompt = "Pour un projet professionnel (M10), M10 porte Mori Zoumana (2121), M15 porte Nounkoro (2211) et M16 porte Adama (1222). Quelle est la synthèse ?",
        options = listOf("Blocage total et perte certaine", "Acquisition légitime confirmée par une grande victoire et une joie finale", "Voyage annulé"),
        correctIndex = 1,
        explanation = "Mori Zoumana (gain/maîtrise) en M10, soutenu par Nounkoro (Grande Fortune) en Juge et Adama (Joie) en Sentence, forme un thème magistral.",
      ),
      QuizQuestion(
        id = "q_doc_3",
        prompt = "Quel principe éthique résume le serment du Soma (Docteur en Géomancie) ?",
        options = listOf("Effrayer le consultant pour imposer des rituels", "Respecter le secret, éclairer avec bienveillance et éveiller la responsabilité", "Ne jamais utiliser d'offrandes"),
        correctIndex = 1,
        explanation = "Le Soma transmet la clarté, protège la dignité humaine et invite à l'action juste.",
      ),
    ),
  )

  fun modulesForRank(rank: AcademicRank): List<AcademyModule> =
    modules.filter { it.rank == rank }.sortedBy { it.orderInRank }
}
