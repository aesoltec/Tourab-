package com.example.domain

enum class RitualIntentCategory(val label: String) {
  PROTECTION_APAISEMENT("Protection & Apaisement"),
  ABONDANCE_BARAKA("Abondance & Baraka"),
  CLARTE_VOYAGE("Clarté & Voie"),
  ALLIANCE_POUVOIR("Alliance & Maîtrise"),
}

data class CeremonialStage(
  val order: Int,
  val title: String,
  val traditionalLabel: String,
  val summary: String,
  val keyGestures: List<String>,
)

data class FigureRitualProfile(
  val binaryCode: String,
  val figureId: Int,
  val canonicalName: String,
  val category: RitualIntentCategory,
  val ritualTitle: String,
  val sacredDayAndHour: String,
  val ritualDirectionAndColor: String,
  val aromaticsAndElements: String,
  val sarakaOfferings: List<String>,
  val ritualSteps: List<String>,
  val invocationTitle: String,
  val traditionalFormula: String,
  val propitiatoryInvocation: String,
  val cautionAndWisdom: String,
)

data class ChartRitualRecommendation(
  val houseRoleLabel: String,
  val figure: GeomancyFigure,
  val ritual: FigureRitualProfile,
)

/**
 * Référentiel des rituels traditionnels (Niyyah, Wusulan, Saraka) et des invocations
 * propitiatoires associés aux 16 figures de la géomancie ouest-africaine et classique.
 */
object GeomancyRitualCatalog {

  val ceremonialProtocol: List<CeremonialStage> = listOf(
    CeremonialStage(
      order = 1,
      title = "Purification & Intention (Niyyah)",
      traditionalLabel = "Ablutions • Silence • Orientation",
      summary = "On n'interroge jamais le sable dans la colère, la hâte ou l'agitation. Le praticien purifie ses mains et son esprit avant de formuler une intention claire.",
      keyGestures = listOf(
        "Se laver les mains et le visage à l'eau pure ; préparer un espace propre et calme.",
        "S'asseoir face à l'Est ou au Nord selon l'usage de sa lignée et formuler silencieusement la Niyyah.",
        "Tamiser le sable fin (N'Toro) et l'aplanir doucement de la paume droite.",
      ),
    ),
    CeremonialStage(
      order = 2,
      title = "Salutation du N'Toro & Ouverture",
      traditionalLabel = "Fātiḥa • Salutation aux Maîtres",
      summary = "Avant de frapper les seize séries de traits des 4 Mères, on rend hommage au Créateur, aux prophètes maîtres du sable et aux anciens de la chaîne de transmission.",
      keyGestures = listOf(
        "Toucher doucement le bord du plateau (Tars) avec respect en prononçant les formules d'ouverture.",
        "Demander que le signe soit limpide, sincère (Ṣidq ar-Raml) et utile au consultant.",
        "Tracer les 4 rangées de traits sans compter consciemment pour laisser parler l'intuition.",
      ),
    ),
    CeremonialStage(
      order = 3,
      title = "Lecture du Juge (M15) & Diagnostic",
      traditionalLabel = "Kiritigèla • Équilibre des Piliers",
      summary = "Le Soma examine d'abord le Consultant (M1), la maison de la question, le Juge (M15) et la Sentence (M16) afin d'identifier la figure directrice du remède.",
      keyGestures = listOf(
        "Vérifier la parité de M15 (toujours Humaine : 4, 6 ou 8 points) et la présence de passations.",
        "Distinguer si le thème appelle une action de gratitude (Baraka) ou un apaisement (Saraka).",
        "Choisir le jour planétaire et la direction associés à la figure clé avant d'accomplir le don.",
      ),
    ),
    CeremonialStage(
      order = 4,
      title = "Saraka Propitiatoire & Clôture",
      traditionalLabel = "Ṣadaqa • Partage & Effacement du Sable",
      summary = "Dans la sagesse mandingue, aucune prédiction n'est figée : le don généreux (Saraka) accompagné d'une invocation sincère transforme l'épreuve et attire la paix.",
      keyGestures = listOf(
        "Remettre l'offrande (colas, lait, céréales, eau, tissu) sans ostentation ni orgueil.",
        "Réciter l'invocation propitiatoire correspondante avec un cœur apaisé et reconnaissant.",
        "Effacer le sable du Tars en signe de lâcher-prise une fois la consultation achevée.",
      ),
    ),
  )

  val allRituals: List<FigureRitualProfile> = listOf(
    FigureRitualProfile(
      binaryCode = "1121",
      figureId = 1,
      canonicalName = "Youssouf",
      category = RitualIntentCategory.PROTECTION_APAISEMENT,
      ritualTitle = "Rite d'Apaisement du Feu & Bouclier contre la Ruse",
      sacredDayAndHour = "Mardi • Aube (Heure de Mars)",
      ritualDirectionAndColor = "Est • Rouge vif & Blanc d'équilibre",
      aromaticsAndElements = "Encens de gomme rouge ou écorce d'acacia, eau fraîche pour tempérer l'ardeur.",
      sarakaOfferings = listOf(
        "Partager des noix de cola rouges et blanches avec des aînés.",
        "Offrir un repas chaud simple ou du pain afin d'apaiser les querelles d'ego.",
      ),
      ritualSteps = listOf(
        "Poser deux moitiés de cola (une rouge, une blanche) sur un tissu propre orienté vers l'Est.",
        "Formuler l'intention de transformer la colère et la ruse en lucidité et droiture.",
        "Remettre l'offrande avec humilité avant toute démarche risquée ou prise de décision rapide.",
      ),
      invocationTitle = "Invocation de Maîtrise & Délivrance de Djanfa",
      traditionalFormula = "« Ala ka djanfa ni kèlè mabɔ, ka hakili ni hɛrɛ di an ma. »",
      propitiatoryInvocation = "Seigneur de Justice et de Lumière, Toi qui as préservé Youssouf de la jalousie et des pièges cachés, refroidis en moi le feu de la précipitation. Éloigne la ruse, la médisance et les discordes inutiles, et change mon audace en courage sage et victorieux.",
      cautionAndWisdom = "Figure Djinn et Mobile : ne jamais agir sous le coup de la colère le jour de la consultation ; privilégier la discrétion.",
    ),
    FigureRitualProfile(
      binaryCode = "1222",
      figureId = 2,
      canonicalName = "Adama",
      category = RitualIntentCategory.ABONDANCE_BARAKA,
      ritualTitle = "Rite d'Ouverture de la Baraka & Gratitude Matinale",
      sacredDayAndHour = "Jeudi • Première heure du matin (Heure de Jupiter)",
      ritualDirectionAndColor = "Est • Jaune doré & Blanc lumineux",
      aromaticsAndElements = "Encens de benjoin doré, fleur de muscade ou parfum doux floral (Wusulan).",
      sarakaOfferings = listOf(
        "Offrir du lait frais sucré, du pain ou des dattes dès le matin.",
        "Partager un fruit mûr avec des enfants ou des voisins en signe de joie.",
      ),
      ritualSteps = listOf(
        "Se lever tôt face à l'Est et remercier pour les bienfaits déjà reçus avant de formuler un nouveau vœu.",
        "Verser un peu de lait frais dans un bol propre destiné à être offert.",
        "Prononcer l'invocation le visage serein, puis entreprendre sa démarche avec bienveillance.",
      ),
      invocationTitle = "Invocation de Joie & d'Abondance Bénie (Al-Aḥyān)",
      traditionalFormula = "« Al-ḥamdu lillāh — Baraka ka bon, hɛrɛ ka sigi so kɔnɔ. »",
      propitiatoryInvocation = "Source de toute grâce et de toute générosité, ouvre devant moi les portes de la joie licite et de la prospérité durable. Comme la lumière du matin dissipe la brume, remplis mon foyer de paix, mes mains de droiture et mes projets d'une Baraka rayonnante.",
      cautionAndWisdom = "Bien que très favorable, Adama est Djinn et Sortante : entretenir le flux de chance par le partage sincère et éviter l'orgueil.",
    ),
    FigureRitualProfile(
      binaryCode = "2111",
      figureId = 3,
      canonicalName = "Malejou",
      category = RitualIntentCategory.CLARTE_VOYAGE,
      ritualTitle = "Rite du Seuil d'Élévation & Bénédiction des Ancêtres",
      sacredDayAndHour = "Jeudi • Matin calme (Heure de Jupiter / Nœud Nord)",
      ritualDirectionAndColor = "Nord • Blanc nacré",
      aromaticsAndElements = "Encens blanc pur (liban / oliban), grains de mil ou riz blanc posés sur la terre propre.",
      sarakaOfferings = listOf(
        "Offrir des graines blanches (riz ou mil) accompagnées d'une cola blanche à un ancien respecté.",
        "Formuler un vœu d'ouverture de chemin pour un commencement durable.",
      ),
      ritualSteps = listOf(
        "Préparer une mesure de riz ou de mil blanc dans une calebasse ou un bol propre.",
        "Tourner son regard vers le Nord en honorant la sagesse des aînés et des maîtres passés.",
        "Remettre le grain avec respect pour sceller le début d'une entreprise, d'une étude ou d'une union.",
      ),
      invocationTitle = "Invocation d'Entrée Lumineuse (Al-‘Ataba al-Dākhilah)",
      traditionalFormula = "« Yā Fattāḥ — Da jɛlen bɛ sira labila ka taa ɲɛ. »",
      propitiatoryInvocation = "Maître des seuils et des commencements droits, fais entrer dans ma vie la clarté, l'honneur et la croissance patiente. Accorde-moi la bénédiction de mes devanciers, affermis mes pas sur la voie droite et conduis mes efforts vers un fruit noble et durable.",
      cautionAndWisdom = "Figure Entrante et Djinn : ne pas brusquer les étapes ; Malejou récompense la patience et la droiture éthique.",
    ),
    FigureRitualProfile(
      binaryCode = "2212",
      figureId = 4,
      canonicalName = "Albayada",
      category = RitualIntentCategory.CLARTE_VOYAGE,
      ritualTitle = "Rite de Pureté du Cœur, Paix & Sagesse d'Idriss",
      sacredDayAndHour = "Mercredi • Aube ou moment d'étude (Heure de Mercure)",
      ritualDirectionAndColor = "Nord • Blanc éclatant",
      aromaticsAndElements = "Eau de source limpide, encens de camphre doux ou résine blanche.",
      sarakaOfferings = listOf(
        "Offrir un tissu blanc propre, du lait pur ou de l'eau claire.",
        "Poser un geste concret de pardon ou de réconciliation pacifique.",
      ),
      ritualSteps = listOf(
        "Boire une gorgée d'eau pure après s'être recueilli dans le silence complet.",
        "Écrire ou formuler son intention avec des mots simples, véridiques et sans détour.",
        "Offrir le lait ou le tissu blanc en demandant la clarté de l'esprit et la paix du foyer.",
      ),
      invocationTitle = "Invocation de Clarté & Vérité d'Al-Bayāḍ",
      traditionalFormula = "« Yā Nūr, Yā Salām — Hakili jɛlen ni hɛrɛ ka kɛ kelen ye. »",
      propitiatoryInvocation = "Lumière sans ombre et Source de paix véritable, blanchis mon cœur de tout trouble et éclaire mon discernement comme Tu as instruit le prophète Idriss. Apaise les tensions dans ma demeure, écarte toute parole fausse et accorde-moi la sérénité du savoir juste.",
      cautionAndWisdom = "Figure d'Eau Fixe : son efficacité exige une intention pure, sans dissimulation ni intérêt caché.",
    ),
    FigureRitualProfile(
      binaryCode = "1111",
      figureId = 5,
      canonicalName = "Tariki",
      category = RitualIntentCategory.CLARTE_VOYAGE,
      ritualTitle = "Rite de Protection de la Route & des Voyages (At-Ṭarīq)",
      sacredDayAndHour = "Lundi • Nuit claire ou départ matinal (Heure de la Lune)",
      ritualDirectionAndColor = "Ouest • Gris perle / Argent",
      aromaticsAndElements = "Eau fraîche de voyage, branche verte ou encens léger d'herbes douces.",
      sarakaOfferings = listOf(
        "Offrir de l'eau fraîche aux voyageurs ou aux passants avant de prendre la route.",
        "Partager des dattes ou des biscuits de voyage en demandant un trajet sûr.",
      ),
      ritualSteps = listOf(
        "Avant un départ ou une décision importante, préparer de l'eau claire ou quelques dattes.",
        "Marquer une pause respiratoire calme pour choisir une direction unique et ne pas se disperser.",
        "Prononcer l'invocation sur le seuil de la porte avant de poser le pied droit dehors.",
      ),
      invocationTitle = "Invocation du Voyageur Serein (Sira Hɛrɛ)",
      traditionalFormula = "« Ala ka sira labila, ka taa ni segin kɛ hɛrɛ la. »",
      propitiatoryInvocation = "Guide des routes et Gardien des voyageurs, ouvre devant mes pas un chemin dégagé, fluide et protégé. Préserve-moi de l'hésitation, des contretemps et des périls de l'itinérance ; que chaque départ me rapproche de la sagesse et que chaque retour soit empreint de paix.",
      cautionAndWisdom = "Figure Humaine et Mobile : ne pas s'éparpiller dans trop de directions à la fois ; vérifier les détails pratiques avant le départ.",
    ),
    FigureRitualProfile(
      binaryCode = "1212",
      figureId = 6,
      canonicalName = "Ngansa",
      category = RitualIntentCategory.PROTECTION_APAISEMENT,
      ritualTitle = "Rite du Don Volontaire pour Conjurer la Perte",
      sacredDayAndHour = "Vendredi • Fin d'après-midi (Heure de Vénus)",
      ritualDirectionAndColor = "Sud • Ocre / Cuivre",
      aromaticsAndElements = "Céréales rouges ou brunes, encens de myrrhe douce pour purifier l'attachement.",
      sarakaOfferings = listOf(
        "Faire une aumône spontanée (petites pièces, mil ou fruits) avant toute dépense importante.",
        "Donner ce qui n'est plus utile pour alléger la charge de la maison.",
      ),
      ritualSteps = listOf(
        "Mettre de côté une modeste offrande librement consentie dès l'apparition de Ngansa.",
        "Confier symboliquement à ce don ce dont on souhaite se libérer (maladie, dette, inquiétude).",
        "Remettre le Saraka avec gratitude afin de devancer la perte subie par un don conscient.",
      ),
      invocationTitle = "Invocation de Libération & Dépouillement Sage",
      traditionalFormula = "« Bɔnɛ ka mabɔ, bana ni jɔrɔ ka taa ni tɛmɛ ye. »",
      propitiatoryInvocation = "Toi qui fais succéder l'allègement à l'épreuve, reçois cette offrande volontaire et détourne de mes biens toute perte stérile. Si une épreuve ou une maladie pèse sur ma maison, fais qu'elle s'écoule hors de nous comme l'eau s'éloigne, et rends nos mains libres pour l'essentiel.",
      cautionAndWisdom = "En M6 ou M12, Ngansa est salvatrice (elle chasse la maladie ou les ennemis) ; en M2, différer les prêts et achats risqués.",
    ),
    FigureRitualProfile(
      binaryCode = "2122",
      figureId = 7,
      canonicalName = "Lomara",
      category = RitualIntentCategory.PROTECTION_APAISEMENT,
      ritualTitle = "Rite de Pacification du Sang & Maîtrise des Conflits",
      sacredDayAndHour = "Mardi • Coucher du soleil (Heure de Mars)",
      ritualDirectionAndColor = "Sud • Rouge sang tempéré par l'eau",
      aromaticsAndElements = "Eau fraîche avec quelques feuilles apaisantes, encens de santal ou gomme douce.",
      sarakaOfferings = listOf(
        "Offrir des noix de cola rouges ou partager de la viande en aumône.",
        "Observer un jeûne volontaire de la parole colérique pendant une journée.",
      ),
      ritualSteps = listOf(
        "S'asseoir calmement, respirer lentement et rafraîchir ses mains et sa nuque à l'eau fraîche.",
        "Renoncer intérieurement à toute vengeance ou réplique impulsive face à une provocation.",
        "Remettre le Saraka en demandant que l'énergie ardente devienne discernement et courage juste.",
      ),
      invocationTitle = "Invocation d'Apaisement d'Al-Ḥumrah",
      traditionalFormula = "« Dusu suman ka sigi, kèlè ni dimi ka ban hɛrɛ la. »",
      propitiatoryInvocation = "Maître souverain qui calme les tempêtes et adoucit les cœurs enflammés, éteins le feu de la discorde, de la colère et des rivalités violentes. Protège mon corps des blessures, ma langue des paroles irréparables, et change cette tension en fermeté sereine et honorable.",
      cautionAndWisdom = "Figure Djinn et Défavorable : éviter absolument les disputes, la vitesse et les signatures conflictuelles le jour du tirage.",
    ),
    FigureRitualProfile(
      binaryCode = "2221",
      figureId = 8,
      canonicalName = "Mankoussi",
      category = RitualIntentCategory.PROTECTION_APAISEMENT,
      ritualTitle = "Rite de Patience d'Ayoub & Allègement des Fardeaux",
      sacredDayAndHour = "Samedi • Matin calme ou tombée du jour (Heure de Saturne)",
      ritualDirectionAndColor = "Ouest • Noir / Indigo profond",
      aromaticsAndElements = "Encens de gomme sombre ou bois sec, grain de mil noir ou haricots sombres.",
      sarakaOfferings = listOf(
        "Aumône silencieuse aux personnes éprouvées ou démunies (mil, haricots noirs ou repas).",
        "Geste de réconfort discret envers un ancien ou un malade.",
      ),
      ritualSteps = listOf(
        "Accueillir la gravité de la situation sans désespoir, à l'image de la constance du prophète Ayoub.",
        "Préparer une aumône discrète sans chercher de louange ni de reconnaissance extérieure.",
        "Réciter l'invocation lentement en confiant les retards et les chagrins au temps sacré.",
      ),
      invocationTitle = "Invocation de Résilience & Délivrance d'Ayoub",
      traditionalFormula = "« Sabari ni munyu bɛ tɔɔrɔ kɛlɛ ka hɛrɛ lase. »",
      propitiatoryInvocation = "Consolateur des cœurs patients et Soutien d'Ayoub dans l'épreuve, allège le fardeau qui pèse sur mes épaules et dissipe la tristesse secrète. Transforme ce temps d'attente en enracinement profond, guéris les fatigues anciennes et fais lever l'aube après cette nuit d'endurance.",
      cautionAndWisdom = "Figure Djinn, Entrante et grave : ne pas forcer les portes fermées ; cultiver la patience et le pardon allège immédiatement son poids.",
    ),
    FigureRitualProfile(
      binaryCode = "1122",
      figureId = 9,
      canonicalName = "Kalalaw",
      category = RitualIntentCategory.ALLIANCE_POUVOIR,
      ritualTitle = "Rite du Secours Providentiel (Allahou Talla)",
      sacredDayAndHour = "Dimanche • Lever du soleil (Heure du Soleil)",
      ritualDirectionAndColor = "Est • Safran / Or clair",
      aromaticsAndElements = "Encens solaire d'oliban doré, miel ou fruits sucrés.",
      sarakaOfferings = listOf(
        "Partager du sucre, du miel, du pain ou des fruits doux avec son entourage.",
        "Remercier explicitement une personne qui vous a rendu service.",
      ),
      ritualSteps = listOf(
        "Se tourner vers le soleil levant et reconnaître que tout secours véritable vient d'en haut.",
        "Partager une douceur avec un proche ou un collègue pour activer la bienveillance mutuelle.",
        "Agir rapidement et honnêtement sur l'opportunité ouverte sans attendre qu'elle ne passe.",
      ),
      invocationTitle = "Invocation de Secours & Grâce Rapide (Nuṣrah Khārijah)",
      traditionalFormula = "« Allahu Ta‘ālā — Dɛmɛ jɛlen ka na teliya la ni hɛrɛ ye. »",
      propitiatoryInvocation = "Très-Haut, Secours prompt de ceux qui agissent avec droiture, envoie sur ma route des appuis sincères et une assistance opportune. Que la lumière éclaire mes démarches rapides, que l'aide attendue arrive au moment juste et que chacun y trouve sa part de bien.",
      cautionAndWisdom = "Figure Sortante et rapide : la chance offerte par Kalalaw doit être saisie vite et gérée avec sobriété.",
    ),
    FigureRitualProfile(
      binaryCode = "1221",
      figureId = 10,
      canonicalName = "Mansa Solomani",
      category = RitualIntentCategory.ALLIANCE_POUVOIR,
      ritualTitle = "Rite du Sceau Royal, Discrétion & Maîtrise de Solomani",
      sacredDayAndHour = "Samedi • Heure calme de réflexion (Heure de Saturne)",
      ritualDirectionAndColor = "Nord • Ocre foncé / Bronze",
      aromaticsAndElements = "Résine de cèdre ou bois noble, pierre propre symbole de stabilité.",
      sarakaOfferings = listOf(
        "Offrir une aumône discrète près d'un lieu d'étude ou de recueillement.",
        "Observer le silence volontaire sur ses projets jusqu'à leur complète maturation.",
      ),
      ritualSteps = listOf(
        "Protéger ses plans contre les indiscrétions et consolider les bases existantes avant d'étendre.",
        "Faire un don discret sans témoin pour honorer le caractère fermé et royal de la figure.",
        "Invoquer la sagesse juste du Roi Salomon pour gouverner ses émotions et ses affaires.",
      ),
      invocationTitle = "Invocation de Sagesse Souveraine & Protection (Al-‘Uqlah)",
      traditionalFormula = "« Hakili koloma ni sigi bɛ fanga tanga djanfa ma. »",
      propitiatoryInvocation = "Maître des trônes et Gardien des secrets bienfaisants, Toi qui as donné discernement et mesure à Mansa Solomani, affermis mon autorité dans la justice. Protège mes biens, scelle ma demeure contre l'intrusion et libère-moi de toute entrave intérieure.",
      cautionAndWisdom = "Figure Humaine et Mixte : excellente pour conserver et régner, mais exige de patienter si l'on attend une libération ou un départ.",
    ),
    FigureRitualProfile(
      binaryCode = "2112",
      figureId = 11,
      canonicalName = "Badra Aliou",
      category = RitualIntentCategory.ALLIANCE_POUVOIR,
      ritualTitle = "Rite d'Alliance, Pacte Loyal & Médiation",
      sacredDayAndHour = "Mercredi • Milieu de journée (Heure de Mercure)",
      ritualDirectionAndColor = "Ouest • Bleu ciel / Indigo doux",
      aromaticsAndElements = "Encens doux de gomme blanche et fleurs, deux coupes d'eau ou de thé partagées.",
      sarakaOfferings = listOf(
        "Réunir deux personnes ou proches autour d'un repas fraternel.",
        "Partager des noix de cola en signe d'entente, de contrat loyal ou de pardon.",
      ),
      ritualSteps = listOf(
        "Clarifier par écrit ou par parole franche les termes d'un engagement ou d'une réconciliation.",
        "Partager une boisson ou une cola avec loyauté, en veillant à l'intérêt commun des deux parties.",
        "Prononcer l'invocation avant de signer un accord, de célébrer une union ou d'entamer une médiation.",
      ),
      invocationTitle = "Invocation d'Union & Concorde (Al-Ijtimā‘)",
      traditionalFormula = "« Bɛn ni kanuya ka siri hakili jɛlen kɔnɔ. »",
      propitiatoryInvocation = "Toi qui rassembles les cœurs sincères et scelles les alliances bénies, bénis cette rencontre, ce contrat et cette médiation. Écarte le malentendu, fortifie la loyauté mutuelle et fais de notre union un pont solide vers la paix et l'accomplissement partagé.",
      cautionAndWisdom = "Figure Humaine et Fixe : ne conclure une alliance que si la parole donnée peut être honorée dans la durée.",
    ),
    FigureRitualProfile(
      binaryCode = "2211",
      figureId = 12,
      canonicalName = "Nounkoro",
      category = RitualIntentCategory.ABONDANCE_BARAKA,
      ritualTitle = "Rite de Grande Fortune & Souveraineté d'Ancrage (Nouhoun)",
      sacredDayAndHour = "Dimanche • Zénith ou matin lumineux (Heure du Soleil)",
      ritualDirectionAndColor = "Nord • Or profond",
      aromaticsAndElements = "Encens royal (oliban pur et safran), vase propre rempli de grains dorés.",
      sarakaOfferings = listOf(
        "Aumône généreuse d'un repas complet ou de céréales aux personnes nécessiteuses.",
        "Geste de gratitude envers ses parents ou ses maîtres.",
      ),
      ritualSteps = listOf(
        "Allier l'action de grâce à une générosité concrète envers plus fragile que soi.",
        "Poser des actes solides pour l'avenir de la famille, de la terre ou du métier.",
        "Réciter l'invocation avec noblesse, constance et sens des responsabilités.",
      ),
      invocationTitle = "Invocation de Victoire Durable (Nuṣrah Dākhilah)",
      traditionalFormula = "« Ala ka sabati ni sɔrɔba di, ka so ni denbaya tanga. »",
      propitiatoryInvocation = "Grand Protecteur qui as guidé l'arche de Nouhoun à travers les eaux jusqu'à la terre ferme, accorde-moi une victoire durable et un ancrage inébranlable. Bénis mes fondations, protège mon entourage de toute chute et rends ma réussite bénéfique à ma communauté.",
      cautionAndWisdom = "Figure Humaine, Entrante et très faste : la grandeur reçue avec Nounkoro appelle humilité et sens du devoir envers autrui.",
    ),
    FigureRitualProfile(
      binaryCode = "1112",
      figureId = 13,
      canonicalName = "Loussine",
      category = RitualIntentCategory.PROTECTION_APAISEMENT,
      ritualTitle = "Rite de Clôture de Cycle & Renouvellement (Al-‘Ataba al-Khārijah)",
      sacredDayAndHour = "Samedi soir ou Mardi • Fin de journée",
      ritualDirectionAndColor = "Sud • Noir cendré / Pourpre",
      aromaticsAndElements = "Fumigation purifiante de bois sec ou encens d'armoise, eau pour nettoyer le seuil.",
      sarakaOfferings = listOf(
        "Offrir du charbon de bois ou du mil sombre en signe de rejet des énergies stagnantes.",
        "Balayer ou nettoyer le seuil de la maison avant de repartir à neuf.",
      ),
      ritualSteps = listOf(
        "Identifier clairement ce qui est arrivé à son terme (habitude, contrat usé, inquiétude) et l'accepter.",
        "Nettoyer symboliquement son espace de travail ou le seuil de la porte en fin de journée.",
        "Remettre le Saraka en demandant une sortie honorable et la fin des illusions.",
      ),
      invocationTitle = "Invocation de Sortie Saine & Protection du Seuil",
      traditionalFormula = "« Kɔrɔlen ni juguya ka bɔ kɛnɛ ma, kura jɛlen ka na. »",
      propitiatoryInvocation = "Maître des commencements et des fins justes, referme derrière moi les portes qui ne mènent plus au bien et préserve-moi des fausses promesses. Fais sortir de ma vie les entraves anciennes, les dettes pesantes et les illusions, afin que je marche libre vers un cycle nouveau.",
      cautionAndWisdom = "Figure Djinn et Sortante : éviter d'inaugurer une entreprise majeure sous Loussine, mais excellente pour rompre avec un mal.",
    ),
    FigureRitualProfile(
      binaryCode = "1211",
      figureId = 14,
      canonicalName = "Tontigui",
      category = RitualIntentCategory.ABONDANCE_BARAKA,
      ritualTitle = "Rite d'Attraction, Douceur & Prospérité de Tontigui",
      sacredDayAndHour = "Vendredi • Matin doux (Heure de Vénus)",
      ritualDirectionAndColor = "Ouest • Vert tendre / Rose",
      aromaticsAndElements = "Parfum doux floral ou wusulan, eau parfumée à la fleur ou miel clair.",
      sarakaOfferings = listOf(
        "Offrir des fruits sucrés, du lait caillé doux ou des noix de cola blanches.",
        "Avoir une attention bienveillante envers sa mère, son épouse ou une sœur.",
      ),
      ritualSteps = listOf(
        "Soigner son apparence, sa parole et l'harmonie de son lieu de vie avec délicatesse.",
        "Partager des fruits sucrés ou du lait caillé avec joie et sans calcul.",
        "Réciter l'invocation pour attirer la prospérité fluide, la sympathie et la fidélité du cœur.",
      ),
      invocationTitle = "Invocation d'Harmonie & Prospérité Douce (Naqī al-Khadd)",
      traditionalFormula = "« Nɛɛma ni wari jɛlen ka na ni kanuya ni hɛrɛ ye. »",
      propitiatoryInvocation = "Source de beauté, de douceur et de concorde, mets la grâce dans mes échanges et la sincérité dans mes affections. Attire vers ma maison les ressources justes et l'aisance matérielle, tout en gardant mon cœur fidèle, modéré et préservé de toute vanité.",
      cautionAndWisdom = "Figure Djinn et Mobile : la séduction et les gains financiers faciles demandent de la constance pour ne pas se dissiper.",
    ),
    FigureRitualProfile(
      binaryCode = "2121",
      figureId = 15,
      canonicalName = "Mori Zoumana",
      category = RitualIntentCategory.ABONDANCE_BARAKA,
      ritualTitle = "Rite d'Acquisition Juste & Bénédiction du Savoir",
      sacredDayAndHour = "Jeudi • Heure d'étude ou d'entreprise (Heure de Jupiter)",
      ritualDirectionAndColor = "Est • Vert émeraude",
      aromaticsAndElements = "Encens d'oliban et de menthe ou bois vert, encre ou livre ouvert symbolisant la science.",
      sarakaOfferings = listOf(
        "Offrir du mil, du riz ou un don en argent à un enseignant, un érudit ou une école.",
        "Transmettre un conseil utile ou aider un apprenant.",
      ),
      ritualSteps = listOf(
        "Honorer la connaissance et la probité comme fondements véritables de toute richesse.",
        "Soutenir un maître, un étudiant ou un lieu d'enseignement par un geste concret.",
        "Prononcer l'invocation avant un examen, une négociation commerciale ou un investissement.",
      ),
      invocationTitle = "Invocation de Récolte & Sagesse (Al-Qabḍ al-Dākhil)",
      traditionalFormula = "« Lɔnniya ni nafolo jɛlen ka fara ɲɔgɔn kan hɛrɛ la. »",
      propitiatoryInvocation = "Donateur de sagesse et d'acquisitions bénies, Toi qui couronnes l'effort patient par une récolte abondante, accorde-moi le savoir utile et le gain licite. Bénis mes études, fructifie mon travail honnête et fais de mes mains des instruments de générosité.",
      cautionAndWisdom = "Figure Humaine et Entrante : très faste en M15 (le Juge) ; veiller à rester juste et généreux à mesure que les biens s'accroissent.",
    ),
    FigureRitualProfile(
      binaryCode = "2222",
      figureId = 16,
      canonicalName = "Moussa",
      category = RitualIntentCategory.ALLIANCE_POUVOIR,
      ritualTitle = "Rite de Concorde Collective & Bénédiction du Peuple",
      sacredDayAndHour = "Lundi • Rassemblement familial ou soir serein (Heure de la Lune)",
      ritualDirectionAndColor = "Nord • Blanc argenté",
      aromaticsAndElements = "Grande calebasse d'eau pure, encens doux partagé dans la pièce commune.",
      sarakaOfferings = listOf(
        "Partager un plat collectif ou des noix de cola au sein de la famille ou du voisinage.",
        "Prendre des nouvelles d'un groupe ou réconcilier des membres de la communauté.",
      ),
      ritualSteps = listOf(
        "Préparer une offrande destinée à être partagée à plusieurs plutôt qu'à une seule personne.",
        "Écouter les avis sages du collectif tout en restant ancré dans ses valeurs intérieures.",
        "Prononcer l'invocation pour bénir l'assemblée, la réputation et la cohésion familiale.",
      ),
      invocationTitle = "Invocation de Paix Communautaire (Al-Jamā‘ah)",
      traditionalFormula = "« Jama bɛɛ ka bɛn hɛrɛ la, so ni dugu ka sigi lafiya la. »",
      propitiatoryInvocation = "Gardien de l'assemblée et Paix des cités, harmonise mes relations avec la communauté et préserve ma réputation des rumeurs vaines. Répands la concorde dans ma famille, l'entraide parmi mes voisins et la lumière sur nos œuvres collectives.",
      cautionAndWisdom = "Figure Humaine et Fixe, miroir du thème : son effet reflète les figures voisines ; éviter de suivre aveuglément les bruits de couloir.",
    ),
  )

  private val byBinary: Map<String, FigureRitualProfile> =
    allRituals.associateBy { it.binaryCode }

  fun forBinary(binaryCode: String): FigureRitualProfile? = byBinary[binaryCode]

  fun searchAndFilter(
    query: String,
    category: RitualIntentCategory?,
    source: List<FigureRitualProfile> = allRituals,
  ): List<FigureRitualProfile> {
    val cleanQuery = query.trim()
    return source.filter { entry ->
      val matchesCat = category == null || entry.category == category
      val matchesQuery = cleanQuery.isEmpty() ||
        entry.canonicalName.contains(cleanQuery, ignoreCase = true) ||
        entry.ritualTitle.contains(cleanQuery, ignoreCase = true) ||
        entry.sacredDayAndHour.contains(cleanQuery, ignoreCase = true) ||
        entry.aromaticsAndElements.contains(cleanQuery, ignoreCase = true) ||
        entry.sarakaOfferings.any { it.contains(cleanQuery, ignoreCase = true) } ||
        entry.propitiatoryInvocation.contains(cleanQuery, ignoreCase = true) ||
        entry.traditionalFormula.contains(cleanQuery, ignoreCase = true)
      matchesCat && matchesQuery
    }
  }

  fun recommendedForChart(
    chart: GeomancyChart,
    source: List<FigureRitualProfile> = allRituals,
  ): List<ChartRitualRecommendation> {
    val sourceByBinary = if (source === allRituals) byBinary else source.associateBy { it.binaryCode }
    val candidates = listOfNotNull(
      chart.housesFigures[1]?.let { "M1 • Consultant" to it },
      chart.housesFigures[15]?.let { "M15 • Le Juge" to it },
      chart.housesFigures[16]?.let { "M16 • Sentence" to it },
    )
    val grouped = linkedMapOf<String, Pair<MutableList<String>, GeomancyFigure>>()
    for ((role, fig) in candidates) {
      val existing = grouped[fig.binaryCode]
      if (existing == null) {
        grouped[fig.binaryCode] = mutableListOf(role) to fig
      } else {
        existing.first += role
      }
    }
    return grouped.mapNotNull { (binary, pair) ->
      val ritual = sourceByBinary[binary] ?: return@mapNotNull null
      ChartRitualRecommendation(
        houseRoleLabel = pair.first.joinToString(" & "),
        figure = pair.second,
        ritual = ritual,
      )
    }
  }
}
