package com.example.domain

/**
 * Classical physical, moral, and material descriptions (Sifat al-Insan & Na't al-Ashya')
 * for each of the 16 Shaklas, drawn from:
 * - Al-Fulak al-Mashhun (pp. 51-52, 60, 68-83, 317-354)
 * - Manba' Usul al-Raml (pp. 10, 42-48)
 * - Bulugh al-Amal (pp. 68-71)
 */
data class ShaklaPortraitProfile(
  val binaryCode: String,
  val arabicClassicalName: String,
  val personAppearance: String,
  val personCharacterAndRole: String,
  val objectFormAndMaterial: String,
  val naturePlaceDirection: String,
)

object ShaklaPortraitsCatalog {

  private val entries: Map<String, ShaklaPortraitProfile> = listOf(
    ShaklaPortraitProfile(
      binaryCode = "1121",
      arabicClassicalName = "Al-Jawdala / Al-Farah (Puer)",
      personAppearance = "Taille élancée et svelte, teint rougeâtre ou cuivré, visage fin au regard vif, barbe claire ou clairsemée, marque ou cicatrice possible sur la tête ou l'épaule.",
      personCharacterAndRole = "Tempérament ardent, franc, courageux, parfois impulsif et fier. Métiers : soldat, forgeron, conducteur, artisan du fer ou métier d'action.",
      objectFormAndMaterial = "Objet long, pointu, tranchant ou allongé ; couleur rouge/orangée ; goût piquant ou amer ; métal fer/acier ou bois travaillé au feu.",
      naturePlaceDirection = "Direction Est (Triangle du Feu — img-5). Lieu chaud, atelier, cuisine, forge, champ ouvert ; signe du Bélier ; sanglier/bélier.",
    ),
    ShaklaPortraitProfile(
      binaryCode = "1222",
      arabicClassicalName = "Al-Lahyan / Al-Dahik (Laetitia)",
      personAppearance = "Stature moyenne à grande, belle prestance, front large et lumineux, teint clair ou doré, sourire franc, yeux expressifs, marque discrète sur le front ou le flanc droit.",
      personCharacterAndRole = "Caractère joyeux, généreux, optimiste, éloquent et aimé en société. Métiers : juge, commerçant honorable, enseignant, musicien, diplomate.",
      objectFormAndMaterial = "Objet ouvert en haut, arrondi ou évasé (coupe, cloche, bijou) ; couleur jaune safran ou vert clair ; goût doux et parfumé ; or ou laiton.",
      naturePlaceDirection = "Direction Ouest (Triangle de l'Air — img-5). Lieu élevé, salle de réception, lieu de fête ou de savoir ; signe du Sagittaire/Verseau.",
    ),
    ShaklaPortraitProfile(
      binaryCode = "2111",
      arabicClassicalName = "Al-Ataba al-Dakhila / Al-Raya (Caput Draconis)",
      personAppearance = "Corps bien charpenté, teint mat ou brun équilibré, visage grave et attentif, cheveux épais, grain de beauté sur le torse ou le bras droit.",
      personCharacterAndRole = "Esprit réfléchi, discret, fidèle, attaché aux traditions et à la maîtrise. Métiers : bâtisseur, agriculteur, gardien, administrateur, érudit.",
      objectFormAndMaterial = "Objet épais, plein, fermé vers le bas ou posé à l'entrée (coffre, brique, poterie pleine) ; couleur verte ou brune ; goût acide ; pierre ou terre cuite.",
      naturePlaceDirection = "Direction Sud/Qibla (Triangle de Terre — img-5). Seuil de maison, grenier, cave ou jardin cultivé ; Tête du Dragon (nœud ascendant).",
    ),
    ShaklaPortraitProfile(
      binaryCode = "2212",
      arabicClassicalName = "Al-Bayad (Albus)",
      personAppearance = "Taille moyenne, silhouette calme et soignée, teint clair ou pâle, yeux doux, cheveux fins, démarche posée, grain de beauté sur le cou ou la joue.",
      personCharacterAndRole = "Tempérament pacifique, honnête, pudique, réfléchi et conciliant. Métiers : scribe, médecin, conseiller, tisserand, clerc ou enseignant.",
      objectFormAndMaterial = "Objet propre, lisse, blanc ou argenté (tissu, papier, perle, vase d'eau claire) ; couleur blanche ; goût doux et frais ; argent ou cristal.",
      naturePlaceDirection = "Direction Nord/Bahriya (Triangle de l'Eau — img-5). Lieu pur, source, mosquée/sanctuaire, chambre calme ; signe des Gémeaux/Cancer.",
    ),
    ShaklaPortraitProfile(
      binaryCode = "1111",
      arabicClassicalName = "Al-Tariq (Via)",
      personAppearance = "Taille grande et mince, visage allongé, teint changeant ou hâlé, regard mobile, membres longs, démarche rapide, marque sur la jambe ou le pied.",
      personCharacterAndRole = "Esprit curieux, mobile, adaptable, toujours en déplacement ou en quête de nouveauté. Métiers : voyageur, chauffeur, messager, navigateur, commerçant ambulant.",
      objectFormAndMaterial = "Objet long, fin, droit et ouvert (route, corde, bâton, fil, tuyau) ; couleur mélangée ou grise ; goût neutre ou aqueux ; mercure ou verre.",
      naturePlaceDirection = "Direction Nord/Bahriya (Eau mobile). Route, carrefour, rivière, embarcadère, piste ; signe du Cancer ; animaux migrateurs.",
    ),
    ShaklaPortraitProfile(
      binaryCode = "1212",
      arabicClassicalName = "Al-Qabd al-Kharij (Amissio)",
      personAppearance = "Corpulence moyenne à mince, teint cuivré ou rouge pâle, visage fin, traits mobiles, grain de beauté sur le bras gauche ou près du poignet.",
      personCharacterAndRole = "Nature généreuse mais dispersée, rapide à dépenser ou à parler, parfois anxieuse. Métiers : courtier, artiste, vendeur, artisan léger, intermédiaire.",
      objectFormAndMaterial = "Objet percé, fendu, délié ou vidé (tamis, panier ouvert, bourse ouverte) ; couleur rouge clair ou rose ; goût acide ; cuivre.",
      naturePlaceDirection = "Direction Est (Triangle du Feu — img-5). Marché, lieu de sortie, porte ouverte, lieu venté ; signe du Taureau/Balance.",
    ),
    ShaklaPortraitProfile(
      binaryCode = "2122",
      arabicClassicalName = "Al-Humra (Rubeus)",
      personAppearance = "Stature robuste, teint rouge ou sombre marqué, regard intense et perçant, sourcils fournis, cheveux sombres ou roux, cicatrice ou marque visible sur le visage ou la main.",
      personCharacterAndRole = "Caractère passionné, énergique, entier, prompt à la colère mais protecteur. Métiers : chirurgien, boucher, militaire, forgeron, pompier, teinturier.",
      objectFormAndMaterial = "Objet rouge, brûlé, tranchant ou teinté ; couleur rouge vif ou pourpre ; goût très fort, amer ou piquant ; fer rougi ou rubis.",
      naturePlaceDirection = "Direction Nord/Bahriya (Eau passionnelle) & Mars. Lieu chaud et agité, atelier de métal, cuisine, zone de conflit ; signe du Scorpion.",
    ),
    ShaklaPortraitProfile(
      binaryCode = "2221",
      arabicClassicalName = "Al-Ankis / Al-Mankus (Tristitia)",
      personAppearance = "Taille plutôt petite ou voûtée, teint sombre ou terreux, regard baissé et profond, visage sérieux, front ridé, marque sombre sur le dos ou le pied.",
      personCharacterAndRole = "Tempérament mélancolique, prudent, endurant, secret et méditatif. Métiers : mineur, fossoyeur, agriculteur, maçon, ermite, chercheur patient.",
      objectFormAndMaterial = "Objet lourd, sombre, enfoui, incliné vers le bas (racine, pierre lourde, puits, coffre fermé) ; couleur noire ou gris foncé ; goût amer/terreux ; plomb.",
      naturePlaceDirection = "Direction Sud/Qibla (Triangle de Terre — img-5). Sous-sol, puits, caverne, terre labourée, lieu isolé ; signe du Verseau/Capricorne.",
    ),
    ShaklaPortraitProfile(
      binaryCode = "1122",
      arabicClassicalName = "Al-Nusra al-Kharija (Fortuna Minor)",
      personAppearance = "Taille moyenne à haute, allure droite et fière, teint clair ou doré, visage ouvert, yeux vifs, grain de beauté sur la poitrine ou l'épaule droite.",
      personCharacterAndRole = "Esprit ambitieux, chevaleresque, aimé des puissants mais mobile dans ses choix. Métiers : officier, porte-parole, commerçant prospère, représentant.",
      objectFormAndMaterial = "Objet précieux mais léger ou mobile (monnaie, étendard, lampe, couronne légère) ; couleur jaune d'or ou rouge solaire ; goût sucré/chaud ; or.",
      naturePlaceDirection = "Direction Est (Triangle du Feu — img-5). Palais, place publique ensoleillée, sommet dégagé ; signe du Lion.",
    ),
    ShaklaPortraitProfile(
      binaryCode = "1221",
      arabicClassicalName = "Al-Thiqaf / Al-Uqla (Carcer)",
      personAppearance = "Corpulence trapue ou solide, teint mat ou foncé, visage réservé, regard fixe et pénétrant, dents serrées, marque sur le ventre ou le genou.",
      personCharacterAndRole = "Caractère réservé, tenace, discret, stratège, gardant jalousement ses secrets. Métiers : gardien, magistrat, trésorier, archiviste, horloger.",
      objectFormAndMaterial = "Objet fermé, encerclé, noué ou carré (cadenas, boîte close, enclos, anneau fermé) ; couleur noire ou bleu sombre ; goût astringent ; plomb/onyx.",
      naturePlaceDirection = "Direction Sud/Qibla (Triangle de Terre — img-5). Enceinte fermée, coffre-fort, bureau clos, citadelle ; signe du Capricorne.",
    ),
    ShaklaPortraitProfile(
      binaryCode = "2112",
      arabicClassicalName = "Al-Ijtima' (Conjunctio)",
      personAppearance = "Taille bien proportionnée, teint moyen lumineux, traits harmonieux et sympathiques, regard intelligent, marque sur la main ou l'avant-bras.",
      personCharacterAndRole = "Tempérament sociable, diplomate, lettré, fidèle aux pactes et médiateur-né. Métiers : notaire, enseignant, négociateur, écrivain, médiateur.",
      objectFormAndMaterial = "Objet double, assemblé ou relié (livre, contrat, chaîne, paire d'objets symétriques) ; couleur variée ou verte/argentée ; goût fin ; vif-argent/émeraude.",
      naturePlaceDirection = "Direction Ouest (Triangle de l'Air — img-5). École, tribunal, salle de réunion, bibliothèque ; signe de la Vierge.",
    ),
    ShaklaPortraitProfile(
      binaryCode = "2211",
      arabicClassicalName = "Al-Nusra al-Dakhila (Fortuna Major)",
      personAppearance = "Stature imposante et noble, épaules larges, teint clair doré ou bronzé, regard serein et assuré, voix grave, marque royale sur la poitrine ou le côté droit.",
      personCharacterAndRole = "Caractère magnanime, digne, protecteur, constant et béni dans ses entreprises. Métiers : dirigeant, grand commerçant, juge vénéré, chef de famille.",
      objectFormAndMaterial = "Objet massif, précieux, complet et solidement posé (lingot, trône, bâtiment neuf, réserve pleine) ; couleur or ou blanc doré ; goût doux et riche ; or pur.",
      naturePlaceDirection = "Direction Sud/Qibla (Terre noble) & Soleil entrant. Grande demeure, salle d'honneur, terre fertile ; signe du Lion/Taureau.",
    ),
    ShaklaPortraitProfile(
      binaryCode = "1112",
      arabicClassicalName = "Al-Ataba al-Kharija (Cauda Draconis)",
      personAppearance = "Taille grande ou sèche, teint rougeâtre ou olivâtre, traits anguleux, regard fuyant ou pressé, marque sur la nuque ou le talon.",
      personCharacterAndRole = "Esprit tranchant, impatient de clore une étape, rusé ou en rupture. Métiers : percepteur, démolisseur, convoyeur de sortie, critique.",
      objectFormAndMaterial = "Objet cassé, ouvert par le bas, vidé ou sortant (porte de sortie, récipient percé, queue) ; couleur rouge sombre ou cendrée ; goût âcre ; fer oxydé.",
      naturePlaceDirection = "Direction Est (Triangle du Feu — img-5). Seuil de sortie, route qui s'éloigne, décharge ou friche ; Queue du Dragon (nœud descendant).",
    ),
    ShaklaPortraitProfile(
      binaryCode = "1211",
      arabicClassicalName = "Al-Naqi al-Khadd (Puella)",
      personAppearance = "Silhouette gracieuse et fine, visage doux et harmonieux, teint clair rosé, yeux brillants, cheveux souples, grain de beauté charmant sur la joue ou le cou.",
      personCharacterAndRole = "Tempérament doux, raffiné, conciliant, aimant la paix et la beauté. Métiers : artiste, couturier, parfumeur, négociant en tissus ou bijoux, diplomate.",
      objectFormAndMaterial = "Objet élégant, décoré, lisse ou féminin (bijou, tissu fin, flacon de parfum, instrument doux) ; couleur verte ou rose/blanc ; goût sucré ; cuivre/jade.",
      naturePlaceDirection = "Direction Ouest (Triangle de l'Air — img-5). Jardin fleuri, salon agréable, boutique d'art ; signe de la Balance.",
    ),
    ShaklaPortraitProfile(
      binaryCode = "2121",
      arabicClassicalName = "Al-Qabd al-Dakhil (Acquisitio)",
      personAppearance = "Taille moyenne et solide, visage plein et attentif, teint clair ou basané sain, regard posé et calculateur, marque sur la paume ou le flanc.",
      personCharacterAndRole = "Caractère persévérant, prévoyant, méthodique et habile à faire fructifier. Métiers : banquier, grand marchand, propriétaire, gestionnaire, agriculteur prospère.",
      objectFormAndMaterial = "Objet plein qui recueille et augmente (coffret garni, sac rempli, balance, document de propriété) ; couleur bleu roi ou vert riche ; goût doux ; étain.",
      naturePlaceDirection = "Direction Ouest (Triangle de l'Air — img-5). Entrepôt plein, marché florissant, banque, maison accueillante ; signe du Bélier/Sagittaire.",
    ),
    ShaklaPortraitProfile(
      binaryCode = "2222",
      arabicClassicalName = "Al-Jama'a (Populus)",
      personAppearance = "Corpulence large ou ronde, visage plein et ouvert, teint pâle ou neutre, démarche calme et posée, absence de marque marquante ou marques symétriques.",
      personCharacterAndRole = "Nature sociable, conciliante, influencée par le groupe et les circonstances. Métiers : organisateur communautaire, porte-parole, commerçant de foule, marin.",
      objectFormAndMaterial = "Objet multiple, plat, large ou collectif (assemblée, lot d'objets, table large, bassin d'eau calme) ; couleur blanche ou grise ; goût neutre ; argent/eau.",
      naturePlaceDirection = "Direction Nord/Bahriya (Triangle de l'Eau — img-5). Place du village, port, foule, assemblée ; signe du Cancer/Poissons.",
    ),
  ).associateBy { it.binaryCode }

  fun forBinary(binaryCode: String): ShaklaPortraitProfile =
    entries[binaryCode] ?: entries.getValue("2222")

  fun allSixteen(): List<ShaklaPortraitProfile> =
    GeomanticFigure.standardSixteen.map { forBinary(it.binaryCode) }
}
