package com.example.domain

enum class TaskinType(
  val number: Int,
  val title: String,
  val traditionOrigin: String,
  val summary: String,
  val context: String,
  val method: String,
  val procedures: List<String>,
  val purpose: String,
  val orderedBinaryCodes: List<String>,
) {
  WEST_AFRICAN_BAMANANKAN(
    number = 1,
    title = "1. Taskin Bamanankan & Bazdah (2-7-4-8)",
    traditionOrigin = "Tradition d'Afrique de l'Ouest • Même ordre que Bazdah Al-Zanati (Al-Fulak al-Mashhun, p. 46)",
    summary = "L'ordre habituel de Youssouf (M1) à Moussa (M16) : il suit exactement la formule ancienne Feu=2, Air=7, Eau=4, Terre=8 (en retirant 16).",
    context = "Transmis en Afrique de l'Ouest chez les Bambaras, Malinkés, Peuls et Soninkés, cet ordre de 16 maisons correspond exactement à la règle arabe « ب ز د ح » (Feu=2, Air=7, Eau=4, Terre=8) décrite dans le livre Al-Fulak al-Mashhun.",
    method = "Chaque figure reçoit sa place de M1 à M16 : soit directement par son nom traditionnel (de Youssouf à Moussa), soit en additionnant les poids des lignes qui portent 1 seul point (Feu=2, Air=7, Eau=4, Terre=8) puis en retirant 16 si le total dépasse 16.",
    procedures = listOf(
      "1. Tracer les 4 Mères (M1–M4) de droite à gauche sur le sable et dériver les 16 maisons.",
      "2. Identifier la maison natale (« Maison de repos ») de chaque figure selon la liste M1..M16 ci-dessous.",
      "3. Vérifier si une figure tombe « chez elle » (ex : Adama en M2, Mansa Solomani en M10) : son action est alors pure et amplifiée.",
      "4. Adapter le Saraka (offrande) à la couleur, à la direction et à l'histoire prophétique de la figure dominante."
    ),
    purpose = "Lecture complète de la vie quotidienne, psychologique, sociale et spirituelle en Afrique de l'Ouest, incluant les passations et les offrandes de rééquilibrage (Saraka).",
    orderedBinaryCodes = listOf(
      "1121", // M1  Youssouf
      "1222", // M2  Adama
      "2111", // M3  Malejou
      "2212", // M4  Albayada
      "1111", // M5  Tariki
      "1212", // M6  Ngansa
      "2122", // M7  Lomara
      "2221", // M8  Mankoussi
      "1122", // M9  Kalalaw
      "1221", // M10 Mansa Solomani
      "2112", // M11 Badra Aliou
      "2211", // M12 Nounkoro
      "1112", // M13 Loussine
      "1211", // M14 Tontigui
      "2121", // M15 Mori Zoumana
      "2222", // M16 Moussa
    ),
  ),

  AL_ZANATI_FALAK(
    number = 2,
    title = "2. Taskin Al-Zanati (Al-Falak al-Dair)",
    traditionOrigin = "Cheikh Muhammad ibn Uthman Al-Zanati • Kitab al-Fasl",
    summary = "Le « Cercle Céleste et Mer Débordante » réformé par Al-Zanati pour arbitrer les conflits entre le Demandeur (Talib) et l'Objet (Matlub).",
    context = "Codifié par le grand maître nord-africain Al-Zanati, ce système corrige les anciens ordres en plaçant les pôles de dualité face à face afin de révéler la pensée secrète du consultant (al-Damir).",
    method = "Appariement par complémentarité binaire et rééquilibrage des 6 figures pivotales, en commençant par l'axe mobile Tariki (1111) et son miroir communautaire Moussa (2222).",
    procedures = listOf(
      "1. Comparer la figure de M1 et celle de Mq (ou M7) sur l'échelle Al-Zanati de 1 à 16.",
      "2. Calculer l'écart de rang entre le Demandeur (Talib) et la Quête (Matlub) pour juger qui domine la situation.",
      "3. Vérifier si le Témoin Droit (M13) précède le Témoin Gauche (M14) dans l'ordre du Falak pour dater l'issue (rapide ou retardée).",
      "4. Déduire la « Parole cachée » (al-Damir) en croisant la demeure de repos Al-Zanati de M15."
    ),
    purpose = "Trancher avec précision qui l'emporte dans un litige, un contrat, une négociation, un duel politique ou une recherche d'intention cachée.",
    orderedBinaryCodes = listOf(
      "1111", // 1. Tariki
      "2222", // 2. Moussa
      "1222", // 3. Adama
      "2111", // 4. Malejou
      "1122", // 5. Kalalaw
      "2212", // 6. Albayada
      "2122", // 7. Lomara
      "1112", // 8. Loussine
      "1121", // 9. Youssouf
      "1211", // 10. Tontigui
      "2221", // 11. Mankoussi
      "1212", // 12. Ngansa
      "2112", // 13. Badra Aliou
      "2121", // 14. Mori Zoumana
      "1221", // 15. Mansa Solomani
      "2211", // 16. Nounkoro
    ),
  ),

  ABDAH_HISABI_JAWZ(
    number = 3,
    title = "3. Taskin Abdah Calculé (1-2-4-8 • Al-Barbari)",
    traditionOrigin = "Cheikh Khalaf Al-Barbari • Al-Fulak al-Mashhun (pp. 53–56)",
    summary = "Ordre obtenu en doublant les valeurs à chaque étage : Feu=1, Air=2, Eau=4, Terre=8 (puis en retirant 16 si besoin).",
    context = "Transmis dans Al-Fulak al-Mashhun, ce tableau donne à chaque ligne portant un point unique (1) une valeur qui double de haut en bas : 1, 2, 4 et 8.",
    method = "On additionne 1 (Feu), 2 (Air), 4 (Eau) et 8 (Terre) pour chaque ligne à 1 point. Si le total vaut 0, on place la figure en 16e position (Moussa).",
    procedures = listOf(
      "1. Pour chaque ligne qui n'a qu'1 point, comptez sa valeur : Feu=1, Air=2, Eau=4, Terre=8.",
      "2. Additionnez ces valeurs pour trouver la place de la figure, de 1 (Adama) à 16 (Moussa).",
      "3. Utilisez ce rang pour chercher une chose cachée ou un objet perdu.",
      "4. Si la question porte sur une somme d'argent ou un délai, croisez avec l'élément dominant."
    ),
    purpose = "Trouver une chose cachée (Khabiya), faire des calculs précis et comprendre les causes secrètes.",
    orderedBinaryCodes = listOf(
      "1222", // 1  (1)
      "2122", // 2  (2)
      "1122", // 3  (1+2)
      "2212", // 4  (4)
      "1212", // 5  (1+4)
      "2112", // 6  (2+4)
      "1112", // 7  (1+2+4)
      "2221", // 8  (8)
      "1221", // 9  (1+8)
      "2121", // 10 (2+8)
      "1121", // 11 (1+2+8)
      "2211", // 12 (4+8)
      "1211", // 13 (1+4+8)
      "2111", // 14 (2+4+8)
      "1111", // 15 (1+2+4+8)
      "2222", // 16 (0 -> 16)
    ),
  ),

  ABDAH_BARBARI(
    number = 4,
    title = "4. Taskin Abdah (Lignée Hermétique d'Al-Barbari)",
    traditionOrigin = "Cheikh Khalaf Al-Barbari • Cahiers d'Idris & Daniel",
    summary = "L'ancien Taskin de transmission orale d''Ilm al-Raml, célèbre pour le dévoilement des intentions et secrets.",
    context = "Conservé parallèlement au calcul binaire pur dans les anciens manuscrits nord-africains et omanais, cet ordre prépare les renvois entre Badra Aliou (Al-Ijtima') et Youssouf (Al-Judlah).",
    method = "Structuration autour des figures clés d'ouverture et de fermeture (Adama, Albayada, Badra Aliou, Youssouf) avant les réformes d'Al-Zanati.",
    procedures = listOf(
      "1. Relever la figure occupant M1 et repérer son rang dans la table hermétique (1 à 16).",
      "2. Chercher l'apparition de Badra Aliou (2112) ou de Youssouf (1121) pour situer le souci secret.",
      "3. Appliquer le décompte circulaire depuis M1 en comptant les degrés jusqu'au Juge M15.",
      "4. Conclure sur l'origine spirituelle, matérielle ou relationnelle de l'épreuve."
    ),
    purpose = "Découvrir ce qui est dissimulé (objets perdus, secrets de famille, sincérité d'un proche).",
    orderedBinaryCodes = listOf(
      "1222", // 1. Adama
      "2212", // 2. Albayada
      "2112", // 3. Badra Aliou
      "1121", // 4. Youssouf
      "2111", // 5. Malejou
      "1211", // 6. Tontigui
      "2211", // 7. Nounkoro
      "1122", // 8. Kalalaw
      "2121", // 9. Mori Zoumana
      "1221", // 10. Mansa Solomani
      "1112", // 11. Loussine
      "2122", // 12. Lomara
      "1212", // 13. Ngansa
      "2221", // 14. Mankoussi
      "1111", // 15. Tariki
      "2222", // 16. Moussa
    ),
  ),

  BAZDAH_DAIRAH(
    number = 5,
    title = "5. Taskin Bazdah Élémentaire (360° • 4 Quatuors)",
    traditionOrigin = "Traité des 4 Éléments & Lettres B-Z-D-H (Total 21)",
    summary = "Organise les 16 figures en 4 quatuors élémentaires (Feu, Air, Eau, Terre) sur les 360° du cercle zodiacal.",
    context = "Dérivé de la clef Bazdah (Ba=2, Zay=7, Dal=4, Ha=8, somme 21), ce regroupement par affinité divise le cercle en 4 quadrants de 90°, chacun gouverné par 4 figures du même élément.",
    method = "Regroupement pur par élément : M1–M4 appartiennent au FEU, M5–M8 à l'AIR, M9–M12 à l'EAU et M13–M16 à la TERRE.",
    procedures = listOf(
      "1. Classer les 16 figures du tirage selon leur appartenance aux 4 quadrants (Feu, Air, Eau, Terre).",
      "2. Évaluer l'Amitié Élémentaire (Feu+Air, Eau+Terre) ou l'Inimitié (Feu+Eau, Air+Terre) entre M1, Mq et M15.",
      "3. Vérifier quel quadrant manque ou domine pour juger du rythme d'exécution.",
      "4. Adapter le Saraka en apportant l'élément déficitaire."
    ),
    purpose = "Mesurer la chimie élémentaire, la vitesse de manifestation (rapide en Feu/Air, lente en Eau/Terre) et les tempéraments.",
    orderedBinaryCodes = listOf(
      // Quadrant 1 : Feu (90°)
      "1121", "1212", "1122", "1112",
      // Quadrant 2 : Air (90°)
      "1222", "2112", "2121", "1211",
      // Quadrant 3 : Eau (90°)
      "2212", "1111", "2122", "2222",
      // Quadrant 4 : Terre (90°)
      "2111", "2221", "1221", "2211",
    ),
  ),

  AYQAGH_MARATIB(
    number = 6,
    title = "6. Taskin Ayqa'gh (1-10-100-1000)",
    traditionOrigin = "Al-Fulak al-Mashhun (pp. 52–53)",
    summary = "Classement par grands nombres : Feu=1 (Unités), Air=10 (Dizaines), Eau=100 (Centaines), Terre=1000 (Milliers).",
    context = "Enseigné dans Al-Fulak al-Mashhun, ce tableau relie les quatre lignes aux unités, dizaines, centaines et milliers.",
    method = "On additionne 1 (Feu), 10 (Air), 100 (Eau) et 1000 (Terre) pour chaque ligne à 1 point, puis on retire 16 autant de fois que possible pour obtenir un rang de 1 à 16.",
    procedures = listOf(
      "1. Attribuer 1 au Feu, 10 à l'Air, 100 à l'Eau et 1000 à la Terre lorsque la ligne porte 1 seul point.",
      "2. Retirer 16 du total jusqu'à obtenir un nombre de 1 à 16 (si le reste est 0, le rang est 16 : Moussa).",
      "3. Se servir de ce rang pour estimer des quantités (dizaines, centaines, milliers) ou l'ampleur d'une affaire.",
      "4. Comparer avec la figure du Juge (M15) pour préciser l'estimation."
    ),
    purpose = "Estimer des quantités importantes (sommes, personnes, portées) et lire l'ampleur concrète d'une situation.",
    orderedBinaryCodes = listOf(
      "1222", // 1    -> 1   Adama
      "2121", // 1008 -> 2   Mori Zoumana (10+1000=1010 ≡ 2 mod 16)
      "1121", // 1011 -> 3   Youssouf
      "2212", // 100  -> 4   Albayada
      "1212", // 101  -> 5   Ngansa
      "2111", // 1110 -> 6   Malejou
      "1111", // 1111 -> 7   Tariki
      "2221", // 1000 -> 8   Mankoussi
      "1221", // 1001 -> 9   Mansa Solomani
      "2122", // 10   -> 10  Lomara
      "1122", // 11   -> 11  Kalalaw
      "2211", // 1100 -> 12  Nounkoro
      "1211", // 1101 -> 13  Tontigui
      "2112", // 110  -> 14  Badra Aliou
      "1112", // 111  -> 15  Loussine
      "2222", // 0    -> 16  Moussa
    ),
  ),

  AYNAQAGH_MARATIB(
    number = 7,
    title = "7. Taskin Al-Maratib (Ordre des Dignités Royales)",
    traditionOrigin = "Tradition des Degrés & Hiérarchies Royales",
    summary = "Hiérarchise les 16 figures selon leur noblesse de rang, de la grande fortune souveraine (Nounkoro) à l'épreuve (Mankoussi).",
    context = "Appelé « Taskin des Degrés » (Al-Maratib), cet ordre classe les figures par niveau d'honneur, de pouvoir politique et de bénédiction spirituelle.",
    method = "Classement hiérarchique décroissant de la souveraineté (Nounkoro, Mansa Solomani, Adama, Albayada) jusqu'aux épreuves (Ngansa, Mankoussi).",
    procedures = listOf(
      "1. Comparer le rang Al-Maratib du Demandeur (M1) et celui de l'Objet demandé (Mq).",
      "2. Si Mq occupe un rang supérieur à M1 (ex : rang 1–4 contre 11–16), la quête domine le demandeur et exige des appuis.",
      "3. Si le Juge M15 appartient aux 6 premiers rangs, le thème confère autorité et élévation sociale.",
      "4. Observer l'évolution entre Témoin Droit (M13) et Témoin Gauche (M14)."
    ),
    purpose = "Questions de pouvoir, élections, promotions, nominations publiques, justice et rapports hiérarchiques.",
    orderedBinaryCodes = listOf(
      "2211", // 1. Nounkoro (Grande Fortune)
      "1221", // 2. Mansa Solomani (Royauté)
      "1222", // 3. Adama (Joie & Baraka)
      "2212", // 4. Albayada (Pureté)
      "2121", // 5. Mori Zoumana (Gain)
      "1121", // 6. Youssouf (Initiative)
      "1122", // 7. Kalalaw (Sagesse haute)
      "2112", // 8. Badra Aliou (Alliance)
      "2111", // 9. Malejou (Croissance)
      "2222", // 10. Moussa (Peuple)
      "1111", // 11. Tariki (Chemin)
      "1211", // 12. Tontigui (Discours)
      "1112", // 13. Loussine (Départ)
      "2122", // 14. Lomara (Feu/Conflit)
      "1212", // 15. Ngansa (Perte)
      "2221", // 16. Mankoussi (Épreuve profonde)
    ),
  ),

  AL_MIZAJ_TEMPERAMENTS(
    number = 8,
    title = "8. Taskin Al-Mizaj (Tempéraments & Humeurs)",
    traditionOrigin = "Médecine Traditionnelle & Al-Fulak al-Mashhun (p. 46)",
    summary = "Alterne les polarités Entrantes, Sortantes, Fixes et Mobiles par cycles de 4 pour analyser la vitalité et la santé.",
    context = "Hérité de la médecine gréco-arabe et ouest-africaine, Al-Mizaj relie les 16 figures aux 4 humeurs (Chaud-Sec, Chaud-Humide, Froid-Humide, Froid-Sec) et à la formule « قوة كل شكل تمازج ثانيه ».",
    method = "Regroupement en 4 cycles de dynamisme : Figures Entrantes (accumulation), Sortantes (évacuation), Fixes (stabilité) et Mobiles/Intenses (transition).",
    procedures = listOf(
      "1. Vérifier la position Al-Mizaj de M1 (vitalité du consultant) et de M6 (maladie ou labeur).",
      "2. Identifier si la figure en M6 est Entrante (mal qui s'installe), Sortante (guérison rapide) ou Fixe (état chronique).",
      "3. Appliquer le Mizan sur les polarités : compter les Entrantes vs Sortantes de l'écu complet.",
      "4. Prescrire un rééquilibrage alimentaire ou comportemental opposé à l'humeur excessive."
    ),
    purpose = "Diagnostic de santé, vitalité, gestion des blocages émotionnels et rythme de guérison.",
    orderedBinaryCodes = listOf(
      "2211", "2111", "1122", "2121", // Cycle Entrant
      "1222", "2212", "1212", "1112", // Cycle Sortant
      "1221", "2112", "2222", "1121", // Cycle Fixe
      "1111", "2122", "2221", "1211", // Cycle Mobile & Intense
    ),
  ),

  AL_ABDA_ABJAD(
    number = 9,
    title = "9. Taskin Al-Adad / Al-Abda (Densité 4–8 pts & Khatim)",
    traditionOrigin = "Méthode Arithmétique & Carré Magique 4×4 (Khatim)",
    summary = "Classe les 16 figures par densité croissante de points, de 4 points (Tariki 1111) jusqu'à 8 points (Moussa 2222).",
    context = "Utilisé pour la construction des carrés magiques (Khatim 4×4) et le contrôle rapide de la densité énergétique d'une maison.",
    method = "Tri croissant selon la somme des points (4, 5, 6, 7, 8 points).",
    procedures = listOf(
      "1. Additionner les points de la figure occupant la maison étudiée (de 4 à 8 points).",
      "2. Lire sa densité : 4–5 points = rapide et léger ; 6 points = équilibré ; 7–8 points = massif et lent.",
      "3. Vérifier le Mizan (la somme des points de M15 vaut obligatoirement 4, 6 ou 8).",
      "4. Compter les répétitions paires pour bâtir le carré d'harmonisation."
    ),
    purpose = "Mesure de densité d'une situation et vérification immédiate du Mizan arithmétique.",
    orderedBinaryCodes = listOf(
      "1111", // 4 pts
      "1112", "1121", "1211", "2111", // 5 pts
      "1122", "1212", "1221", "2112", "2121", "2211", // 6 pts
      "1222", "2122", "2212", "2221", // 7 pts
      "2222", // 8 pts
    ),
  ),

  AL_MUDDA_MUTHALLATHAT(
    number = 10,
    title = "10. Taskin Al-Mudda & Al-Dairah (Triangulaires 1..136)",
    traditionOrigin = "Al-Zanati & Ibn Habib • Al-Fulak al-Mashhun (pp. 49–50, 249–268)",
    summary = "Calcule la durée exacte (Mudda : heures, jours, semaines, mois, ans) par la suite triangulaire n(n+1)/2 : 1, 3, 6, 10... jusqu'à 136.",
    context = "Dans Al-Fulak al-Mashhun, les maîtres révisent l'ordre Bazdah pour établir le Taskin Al-Dairah dédié au calcul du temps (Al-Mudda) et des quantités (Al-'Adad), où chaque rang n porte le poids triangulaire n(n+1)/2.",
    method = "Réarrangement polarisé du cercle Bazdah associé aux nombres triangulaires : le rang n de la figure donne n(n+1)/2 unités (modulé par Mobile=heures/jours, Entrante=jours/semaines, Sortante=semaines, Fixe=mois/ans).",
    procedures = listOf(
      "1. Relever le rang n (1..16) de la figure de la quête Mq ou du Juge M15 dans la table Al-Mudda.",
      "2. Calculer son nombre triangulaire T(n) = n × (n + 1) / 2 (ex : rang 4 → 10 ; rang 10 → 55 ; rang 16 → 136).",
      "3. Déterminer l'unité de temps selon la nature de la figure : Mobile (rapide/heures-jours), Entrante (jours-semaines), Sortante (courte durée), Fixe (mois-années).",
      "4. Vérifier si Mq siège dans les Awtad (M1,4,7,10 = Présent), Ma Yali (M2,5,8,11 = Futur) ou Sawaqit (M3,6,9,12 = Passé)."
    ),
    purpose = "Datation précise des événements (« Quand cela arrivera-t-il ? ») et calcul de quantités exactes selon Ibn Habib et Al-Zanati.",
    orderedBinaryCodes = listOf(
      "1121", // 1  -> T(1)=1
      "1222", // 2  -> T(2)=3
      "2211", // 3  -> T(3)=6
      "2212", // 4  -> T(4)=10
      "1111", // 5  -> T(5)=15
      "1212", // 6  -> T(6)=21
      "2122", // 7  -> T(7)=28
      "2221", // 8  -> T(8)=36
      "1122", // 9  -> T(9)=45
      "1221", // 10 -> T(10)=55
      "2112", // 11 -> T(11)=66
      "2111", // 12 -> T(12)=78
      "1112", // 13 -> T(13)=91
      "1211", // 14 -> T(14)=105
      "2121", // 15 -> T(15)=120
      "2222", // 16 -> T(16)=136
    ),
  ),

  AL_BUROOJ_ZODIAC(
    number = 11,
    title = "11. Taskin Al-Burooj (12 Signes Zodiacaux & Aspects)",
    traditionOrigin = "Correspondance des 12 Burûj + 4 Angles Cosmiques",
    summary = "Associe M1–M12 aux 12 signes du Zodiaque (Bélier à Poissons) et M13–M16 aux 4 piliers cardinaux pour lire les Regards.",
    context = "Pont entre la géomancie et l'astrologie arabo-africaine, Al-Burooj place les 12 premières figures sur les 12 signes célestes et réserve les positions 13 à 16 aux Nœuds et Astres synthétiques.",
    method = "Projette la roue des 12 maisons sur les aspects géométriques : Conjonction (0°), Sextile (60°, écart 2), Carré (90°, écart 3), Trigone (120°, écart 4) et Opposition (180°, écart 6).",
    procedures = listOf(
      "1. Situer M1 (Bélier/Ascendant) et la Maison ciblée Mq sur la roue des 12 Burooj.",
      "2. Mesurer l'aspect géométrique (Regard) entre M1 et Mq : Trigone/Sextile facilitent, Carré exige l'effort, Opposition impose face-à-face.",
      "3. Vérifier si la figure de Mq occupe son domicile zodiacal (ex : Lomara/Balance, Mansa Solomani/Capricorne).",
      "4. Lire M13–M16 comme la résultante cosmique supérieure."
    ),
    purpose = "Analyse fine des relations humaines, mariages, associations, compatibilités astrales et cycles du destin.",
    orderedBinaryCodes = listOf(
      "1121", "1211", "2112", "2212",
      "2211", "1212", "2122", "2221",
      "1222", "1221", "2121", "1111",
      "2111", "1112", "1122", "2222",
    ),
  ),

  AL_ADHDAD_HASSAN(
    number = 12,
    title = "12. Taskin Al-Adhdad & Al-Hassan (Paires Opposées)",
    traditionOrigin = "Écoles des Maîtres Vérificateurs & Al-Fulak al-Mashhun (p. 51)",
    summary = "Dispose les 16 figures par couples exactement inversés (1↔2 sur chaque ligne) pour révéler les bascules et remèdes.",
    context = "Employé par les Soma et vérificateurs d'Al-Hassan (et documenté en p. 51 d'Al-Fulak al-Mashhun), ce 12e Taskin place chaque figure face à son inverse binaire complet.",
    method = "Mise en miroir par paires complémentaires (1121↔2212, 1222↔2111, 1111↔2222, etc.) : toute maison occupée appelle la présence cachée de son opposée.",
    procedures = listOf(
      "1. Prendre la figure occupant la Maison ciblée Mq et identifier son inverse exacte (échanger 1↔2 sur les 4 lignes).",
      "2. Chercher dans quelles maisons du thème siège cette figure opposée : là réside le nœud ou la solution paradoxale.",
      "3. En M6 (maladie) ou M12 (ennemis), l'inverse montre ce qui doit être restauré pour guérir ou se libérer.",
      "4. Prescrire un Saraka incarnant la polarité complémentaire."
    ),
    purpose = "Résolution de blocages persistants, compréhension des paradoxes (M6/M12) et retournements du destin.",
    orderedBinaryCodes = listOf(
      "1121", "2212", // Youssouf <-> Albayada
      "1222", "2111", // Adama <-> Malejou
      "1111", "2222", // Tariki <-> Moussa
      "1212", "2121", // Ngansa <-> Mori Zoumana
      "2122", "1211", // Lomara <-> Tontigui
      "2221", "1112", // Mankoussi <-> Loussine
      "1122", "2211", // Kalalaw <-> Nounkoro
      "1221", "2112", // Mansa Solomani <-> Badra Aliou
    ),
  );

  fun restingHouseOf(binaryCode: String): Int {
    val idx = orderedBinaryCodes.indexOf(binaryCode)
    return if (idx >= 0) idx + 1 else 1
  }

  fun binaryAtPosition(position: Int): String {
    val safeIndex = (position - 1).coerceIn(0, orderedBinaryCodes.lastIndex)
    return orderedBinaryCodes[safeIndex]
  }

  companion object {
    const val TOTAL_TRADITIONAL_TASKINS = 12
    const val TASKIN_OVERVIEW_SUMMARY =
      "La science du sable réunit 12 Tasakîn canoniques reliant l'Afrique de l'Ouest (Bamanankan) aux traités d''Ilm al-Raml et d'Al-Fulak al-Mashhun : Bamanankan/Bazdah (2-7-4-8), Al-Zanati, Abdah Calculé (1-2-4-8), Abdah Hermétique, Quatuors 360°, Ayqa'gh (1-10-100-1000), Al-Maratib, Al-Mizaj, Al-Abda (4–8 pts), Al-Mudda Triangulaire (1..136), Al-Burooj et Al-Adhdad."
  }
}

data class ManuscriptCorrespondence(
  val arabicName: String,
  val abjadLettersAndManzil: String,
  val bodyAnatomy: String,
  val dotCount: Int,
  val bazdahRank: Int,
  val abdahRank: Int,
  val ayqaghRank: Int,
)

object TaskinAnalyzer {

  fun computeWeightedMod16(rows: List<Int>, wFire: Int, wAir: Int, wWater: Int, wEarth: Int): Int {
    require(rows.size == 4)
    val weights = listOf(wFire, wAir, wWater, wEarth)
    val sum = rows.indices.sumOf { i -> if (rows[i] == 1) weights[i] else 0 }
    val mod = sum % 16
    return if (mod == 0) 16 else mod
  }

  fun computeBazdahRank(rows: List<Int>): Int = computeWeightedMod16(rows, 2, 7, 4, 8)
  fun computeAbdahRank(rows: List<Int>): Int = computeWeightedMod16(rows, 1, 2, 4, 8)
  fun computeAyqaghRank(rows: List<Int>): Int = computeWeightedMod16(rows, 1, 10, 100, 1000)

  fun triangularMudda(rank: Int): Int {
    val n = rank.coerceIn(1, 16)
    return n * (n + 1) / 2
  }

  fun manuscriptCorrespondence(binaryCode: String): ManuscriptCorrespondence {
    val rows = binaryCode.map { if (it == '1') 1 else 2 }
    val dots = rows.sum()
    val bazdah = computeBazdahRank(rows)
    val abdah = computeAbdahRank(rows)
    val ayqagh = computeAyqaghRank(rows)
    return when (binaryCode) {
      "1121" -> ManuscriptCorrespondence("Al-Judlah (الجودلة)", "Ya / Ghayn • Manzil Al-Fargh", "Côté droit & Initiative", dots, bazdah, abdah, ayqagh)
      "1222" -> ManuscriptCorrespondence("Al-Ahyan (الأحيان)", "Alif / Fa • Manzil Al-Sharatayn", "La Tête (Al-Ra's)", dots, bazdah, abdah, ayqagh)
      "2111" -> ManuscriptCorrespondence("Al-Ataba al-Dakhilah / Rayat al-Farah", "Jim / Qaf • Manzil Al-Butayn", "Épaule droite", dots, bazdah, abdah, ayqagh)
      "2212" -> ManuscriptCorrespondence("Al-Bayad (البياض)", "Dal / Ra • Manzil Al-Thurayya", "Cerveau & Visage clair", dots, bazdah, abdah, ayqagh)
      "1111" -> ManuscriptCorrespondence("Al-Tariq (الطريق)", "'Ayn / Waw • Manzil Al-Dabaran", "Colonne & Mouvement", dots, bazdah, abdah, ayqagh)
      "1212" -> ManuscriptCorrespondence("Al-Qabd al-Kharij (القبض الخارج)", "Ta / Dhal • Manzil Al-Haq'ah", "Main droite ouverte", dots, bazdah, abdah, ayqagh)
      "2122" -> ManuscriptCorrespondence("Al-Humrah (الحمرة)", "Ba / Sad • Manzil Al-Han'ah", "Sang & Foie", dots, bazdah, abdah, ayqagh)
      "2221" -> ManuscriptCorrespondence("Al-Ankis (الأنكيس)", "Zay / Dad • Manzil Al-Dhira'", "Bas du dos & Racines", dots, bazdah, abdah, ayqagh)
      "1122" -> ManuscriptCorrespondence("Nusra Kharijah (نصرة خارجة)", "Ha / Shin • Manzil Al-Nathrah", "Bras & Rayonnement", dots, bazdah, abdah, ayqagh)
      "1221" -> ManuscriptCorrespondence("Al-Uqla (العقلة)", "Nun / Kha • Manzil Al-Tarf", "Cœur & Ceinture", dots, bazdah, abdah, ayqagh)
      "2112" -> ManuscriptCorrespondence("Al-Ijtima' (الإجتماع)", "Sin / Lam • Manzil Al-Jabhah", "La Poitrine (Al-Sadr)", dots, bazdah, abdah, ayqagh)
      "2211" -> ManuscriptCorrespondence("Nusra Dakhilah (نصرة داخلة)", "Kaf / Tha • Manzil Al-Zubrah", "Ventre & Forces internes", dots, bazdah, abdah, ayqagh)
      "1112" -> ManuscriptCorrespondence("Al-Ataba al-Kharijah", "Ha / Ta • Manzil Al-Sarfah", "Pas de sortie & Pied droit", dots, bazdah, abdah, ayqagh)
      "1211" -> ManuscriptCorrespondence("Naqi al-Khadd (نقي الخد)", "Mim / Za • Manzil Al-'Awwa", "Le Cou (Al-Raqabah)", dots, bazdah, abdah, ayqagh)
      "2121" -> ManuscriptCorrespondence("Al-Qabd al-Dakhil (القبض الداخل)", "Yah / Ha • Manzil Al-Simak", "Main gauche qui retient", dots, bazdah, abdah, ayqagh)
      else -> ManuscriptCorrespondence("Al-Jama'a (الجماعة)", "Mim / Kaf • Manzil Al-Ghafr", "Ensemble du Corps & Foule", dots, bazdah, abdah, ayqagh)
    }
  }

  fun awtadCategory(house: Int): Pair<String, String> = when (house) {
    1, 4, 7, 10 -> "Awtad (Pilier du Présent)" to "Maison angulaire fixe : l'action se vit au présent et possède une force immédiate."
    2, 5, 8, 11 -> "Ma Yali al-Awtad (Suivante / Futur)" to "Maison succédente : ce qui arrive prochainement et suit la dynamique des piliers."
    3, 6, 9, 12 -> "Sawaqit (Cadente / Passé ou Effacement)" to "Maison cadente : ce qui recule, s'éloigne ou appartient aux préparations antérieures."
    else -> "Zawa'id / Mawazin (Maisons de Synthèse)" to "Témoin ou Juge gouvernant la résultante des 4 piliers."
  }

  fun aspectBetween(houseA: Int, houseB: Int): Pair<String, String> {
    if (houseA == houseB) {
      return "Conjonction Directe (Unité)" to "La quête se situe directement en vous-même (M1 = M$houseB) : votre propre attitude crée immédiatement le résultat."
    }
    val diff = ((houseB - houseA + 12) % 12).let { if (it > 6) 12 - it else it }
    return when (diff) {
      6 -> "Face-à-face (Maison opposée)" to "Les deux maisons se font face : la situation demande une discussion directe, une négociation ou un accord entre vous (M$houseA) et votre sujet (M$houseB)."
      4 -> "Entente naturelle (Trigone)" to "Les choses circulent facilement et s'entraident entre M$houseA et M$houseB."
      3 -> "Effort nécessaire (Carré)" to "Le but est accessible, mais demande de la patience, du travail et de surmonter un obstacle entre M$houseA et M$houseB."
      2 -> "Bonne ouverture (Sextile)" to "Des occasions favorables et des personnes prêtes à aider relient M$houseA et M$houseB."
      1, 5 -> "Lien indirect" to "Les deux maisons ne se voient pas directement : observez si la même figure se répète entre elles pour comprendre le lien."
      else -> "Lien d'écho" to "Interaction indirecte à lire grâce aux Témoins."
    }
  }

  fun elementalRelationship(a: GeomancyElement, b: GeomancyElement): Pair<String, String> {
    if (a == b) {
      return "Amitié Parfaite (Même Élément : ${a.label})" to "Les deux figures partagent exactement le même élément et vont dans le même sens."
    }
    val pair = setOf(a, b)
    return when (pair) {
      setOf(GeomancyElement.FEU, GeomancyElement.AIR) ->
        "Amitié Active (Feu et Air)" to "Le souffle de l'Air anime le Feu : les idées passent vite à l'action."
      setOf(GeomancyElement.EAU, GeomancyElement.TERRE) ->
        "Amitié Féconde (Eau et Terre)" to "L'Eau nourrit la Terre : les efforts mûrissent calmement et donnent des résultats solides."
      setOf(GeomancyElement.FEU, GeomancyElement.EAU) ->
        "Inimitié (Feu et Eau)" to "Le Feu et l'Eau s'opposent : risque de tension, de fatigue ou d'incompréhension."
      setOf(GeomancyElement.AIR, GeomancyElement.TERRE) ->
        "Inimitié (Air et Terre)" to "L'esprit veut aller vite mais le concret freine : avancez étape par étape."
      setOf(GeomancyElement.FEU, GeomancyElement.TERRE) ->
        "Entente patiente (Feu et Terre)" to "L'élan du Feu doit accepter la patience de la Terre pour bâtir du durable."
      else ->
        "Entente sensible (Air et Eau)" to "Mélange entre réflexion et émotion : clarifiez bien vos paroles pour éviter tout malentendu."
    }
  }

  /**
   * Élément d'une position (1..16) selon le Taskin actif, d'après les manuscrits :
   * - Bazdah Élémentaire (360°) : M1–M4 Feu, M5–M8 Air, M9–M12 Eau, M13–M16 Terre.
   * - Bamanankan & Bazdah (2-7-4-8) : suite cyclique 1-2-3-4 Feu, Air, Eau, Terre (alignée sur 11xx, 12xx, 21xx, 22xx).
   * - Al-Burooj & autres Tasakîn : cycle zodiacal des maisons (M1,5,9 Feu • M2,6,10 Terre • M3,7,11 Air • M4,8,12 Eau ; et M13 Feu, M14 Air, M15 Terre, M16 Eau).
   */
  fun positionElementForTaskin(taskin: TaskinType, position: Int): GeomancyElement {
    val safePos = position.coerceIn(1, 16)
    return when (taskin) {
      TaskinType.BAZDAH_DAIRAH -> when (safePos) {
        in 1..4 -> GeomancyElement.FEU
        in 5..8 -> GeomancyElement.AIR
        in 9..12 -> GeomancyElement.EAU
        else -> GeomancyElement.TERRE
      }
      TaskinType.WEST_AFRICAN_BAMANANKAN -> when ((safePos - 1) % 4) {
        0 -> GeomancyElement.FEU
        1 -> GeomancyElement.AIR
        2 -> GeomancyElement.EAU
        else -> GeomancyElement.TERRE
      }
      else -> when (safePos) {
        1, 5, 9, 13 -> GeomancyElement.FEU
        2, 6, 10, 14 -> GeomancyElement.AIR
        3, 7, 11, 15 -> GeomancyElement.EAU
        else -> GeomancyElement.TERRE
      }
    }
  }

  /**
   * Élément attribué à une figure précise en fonction du Taskin sélectionné :
   * - Dans Bazdah 360° (Taskin 5), les 4 quatuors donnent 4 Feu, 4 Air (dont Tontigui 1211), 4 Eau et 4 Terre.
   * - Dans Bamanankan / cycle 1-2-3-4 (Taskin 1), la figure suit la classification traditionnelle d'Afrique de l'Ouest
   *   (avec mention de sa classe 11xx=Feu, 12xx=Air, 21xx=Eau, 22xx=Terre dans le cycle 1-2-3-4).
   * - Dans Al-Burooj (Taskin 11), la figure prend l'élément du signe / pilier qu'elle occupe.
   * - Dans les autres Tasakîn, on montre l'élément traditionnel de la figure et l'élément de sa place M1..M16.
   */
  fun figureElementInTaskin(
    taskin: TaskinType,
    binaryCode: String,
    traditionalElement: GeomancyElement,
  ): Pair<GeomancyElement, String> {
    val rank = taskin.restingHouseOf(binaryCode)
    val posElement = positionElementForTaskin(taskin, rank)
    return when (taskin) {
      TaskinType.BAZDAH_DAIRAH -> {
        val label = when (posElement) {
          GeomancyElement.FEU -> "Quart Feu (M1–M4)"
          GeomancyElement.AIR -> "Quart Air (M5–M8)"
          GeomancyElement.EAU -> "Quart Eau (M9–M12)"
          GeomancyElement.TERRE -> "Quart Terre (M13–M16)"
        }
        posElement to "$label • Rang M$rank"
      }
      TaskinType.WEST_AFRICAN_BAMANANKAN -> {
        traditionalElement to "Bamanankan M$rank • Cycle 1-2-3-4 : ${posElement.label}"
      }
      TaskinType.AL_BUROOJ_ZODIAC -> {
        val note = if (rank <= 12) "Signe n°$rank (${posElement.label})" else "Pilier M$rank (${posElement.label})"
        posElement to note
      }
      else -> {
        traditionalElement to "Figure ${traditionalElement.label} • Place M$rank (${posElement.label})"
      }
    }
  }

  fun filterFiguresByElement(
    figures: List<GeomancyFigure>,
    taskin: TaskinType,
    selectedElement: GeomancyElement?,
  ): List<GeomancyFigure> {
    if (selectedElement == null) return figures
    return figures.filter { fig ->
      figureElementInTaskin(taskin, fig.binaryCode, fig.element).first == selectedElement
    }
  }

  fun filterFigures(
    figures: List<GeomancyFigure>,
    taskin: TaskinType,
    selectedElement: GeomancyElement? = null,
    selectedNature: GeomanticNature? = null,
    selectedGender: FigureGender? = null,
    selectedSpiritRealm: FigureSpiritRealm? = null,
  ): List<GeomancyFigure> {
    return figures.filter { fig ->
      val (taskinElem, _) = figureElementInTaskin(taskin, fig.binaryCode, fig.element)
      val stdFig = GeomanticFigure.fromCatalogFigure(fig)
      (selectedElement == null || taskinElem == selectedElement) &&
        (selectedNature == null || stdFig.nature == selectedNature) &&
        (selectedGender == null || fig.gender == selectedGender) &&
        (selectedSpiritRealm == null || fig.spiritRealm == selectedSpiritRealm)
    }
  }
}
