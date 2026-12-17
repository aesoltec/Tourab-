package com.example.domain

import android.content.Context
import org.json.JSONObject
import java.util.Calendar

data class DailyFigureInsight(
  val standardFigure: GeomanticFigure,
  val quickMeaning: String,
  val keywordsLabel: String,
  val dailyAdvice: String,
  val dateSeedKey: String,
  val isCustomSelection: Boolean,
)

/**
 * Sélectionne et décrit la Figure Géomantique du Jour de manière déterministe
 * à partir de la date calendaire (avec possibilité pour l'utilisateur de faire
 * défiler manuellement vers une autre figure de réflexion dans la journée).
 */
object DailyFigureOracle {

  private const val PREFS_NAME = "geomancy_daily_widget_prefs"
  private const val KEY_OVERRIDE_DAY = "override_day_key"
  private const val KEY_OVERRIDE_INDEX = "override_figure_index"

  private data class BuiltInQuickMeaning(
    val quickMeaning: String,
    val keywords: String,
    val advice: String,
  )

  private val builtInByBinary: Map<String, BuiltInQuickMeaning> = mapOf(
    "1121" to BuiltInQuickMeaning(
      quickMeaning = "Élan, audace et franchise : l'initiative est forte, canalisez l'impulsivité.",
      keywords = "Élan • Audace • Discernement",
      advice = "Agissez avec courage tout en maîtrisant la colère et la précipitation.",
    ),
    "1222" to BuiltInQuickMeaning(
      quickMeaning = "Joie, ouverture et Baraka : les nuages se dissipent et la chance sourit.",
      keywords = "Joie • Prospérité • Baraka",
      advice = "Partagez votre bonne humeur et avancez avec gratitude.",
    ),
    "2111" to BuiltInQuickMeaning(
      quickMeaning = "Seuil lumineux et élévation : un commencement sain s'enracine durablement.",
      keywords = "Élévation • Sagesse • Croissance",
      advice = "Construisez patiemment avec droiture et respect des aînés.",
    ),
    "2212" to BuiltInQuickMeaning(
      quickMeaning = "Clarté d'esprit, paix et sincérité : la voie s'apaise et s'éclaire.",
      keywords = "Paix • Pureté • Clarté",
      advice = "Privilégiez le dialogue calme, la loyauté et la réflexion posée.",
    ),
    "1111" to BuiltInQuickMeaning(
      quickMeaning = "Mouvement, voyage et route ouverte : les choses évoluent rapidement aujourd'hui.",
      keywords = "Chemin • Mouvement • Nouveauté",
      advice = "Restez adaptable : une nouvelle démarche ou un déplacement se débloque.",
    ),
    "1212" to BuiltInQuickMeaning(
      quickMeaning = "Détachement et relâchement : laissez partir ce qui disperse votre énergie.",
      keywords = "Libération • Offrande • Économie",
      advice = "Évitez les dépenses impulsives et allégez vos engagements superflus.",
    ),
    "2122" to BuiltInQuickMeaning(
      quickMeaning = "Ardeur, passion et vigilance : une énergie intense demande sang-froid.",
      keywords = "Force • Vigilance • Sang-froid",
      advice = "Transformez la tension en détermination constructive sans heurt.",
    ),
    "2221" to BuiltInQuickMeaning(
      quickMeaning = "Patience, profondeur et ancrage : la persévérance silencieuse porte ses fruits.",
      keywords = "Patience • Profondeur • Endurance",
      advice = "Prenez du recul et fortifiez vos bases avant toute décision majeure.",
    ),
    "1122" to BuiltInQuickMeaning(
      quickMeaning = "Victoire rapide et rayonnement : un appui extérieur favorise vos projets.",
      keywords = "Succès • Appui • Rayonnement",
      advice = "Saisissez l'élan du moment avec humilité et clarté.",
    ),
    "1221" to BuiltInQuickMeaning(
      quickMeaning = "Retenue, protection et concentration : gardez vos projets à l'abri des regards.",
      keywords = "Discrétion • Maîtrise • Ancrage",
      advice = "Protégez vos acquis et mûrissez vos plans dans le calme.",
    ),
    "2112" to BuiltInQuickMeaning(
      quickMeaning = "Union, rencontre et pacte : la médiation et l'entraide ouvrent la solution.",
      keywords = "Alliance • Entente • Médiation",
      advice = "Rapprochez les points de vue et honorez la parole donnée.",
    ),
    "2211" to BuiltInQuickMeaning(
      quickMeaning = "Grande fortune et stabilité : une bénédiction durable soutient votre démarche.",
      keywords = "Accomplissement • Dignité • Stabilité",
      advice = "Avancez avec confiance, noblesse et générosité envers votre entourage.",
    ),
    "1112" to BuiltInQuickMeaning(
      quickMeaning = "Fin de cycle et passage : tournez la page sur ce qui freine votre avancée.",
      keywords = "Sortie • Dénouement • Renouveau",
      advice = "Clôturez les affaires anciennes pour accueillir un souffle neuf.",
    ),
    "1211" to BuiltInQuickMeaning(
      quickMeaning = "Douceur, harmonie et charme : les échanges affectifs et créatifs sont bénis.",
      keywords = "Douceur • Harmonie • Grâce",
      advice = "Cultivez la bienveillance, la beauté et l'écoute attentive.",
    ),
    "2121" to BuiltInQuickMeaning(
      quickMeaning = "Gain mérité et acquisition : les efforts portent une récompense tangible.",
      keywords = "Gain • Savoir • Récolte",
      advice = "Consolidez vos ressources et investissez dans la connaissance.",
    ),
    "2222" to BuiltInQuickMeaning(
      quickMeaning = "Collectivité, foule et reflet : l'issue dépend du groupe et de votre attitude.",
      keywords = "Assemblée • Partage • Miroir",
      advice = "Fédérez autour de vous et écoutez le pouls de votre communauté.",
    ),
  )

  fun currentDateKey(calendar: Calendar = Calendar.getInstance()): String {
    val year = calendar.get(Calendar.YEAR)
    val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
    return "%04d-%03d".format(year, dayOfYear)
  }

  /**
   * Calcule l'indice (0..15) déterministe du jour à partir de la date calendaire.
   */
  fun deterministicIndexForDate(calendar: Calendar = Calendar.getInstance()): Int {
    val year = calendar.get(Calendar.YEAR)
    val day = calendar.get(Calendar.DAY_OF_YEAR)
    val month = calendar.get(Calendar.MONTH) + 1
    // Mélange multiplicatif simple pour parcourir les 16 figures de manière équilibrée
    val hash = (year * 37 + day * 11 + month * 5) and 0x7fffffff
    return hash % GeomanticFigure.standardSixteen.size
  }

  fun getDailyFigure(
    context: Context,
    calendar: Calendar = Calendar.getInstance(),
  ): DailyFigureInsight {
    val dayKey = currentDateKey(calendar)
    val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val savedDay = prefs.getString(KEY_OVERRIDE_DAY, null)
    val overrideIdx = if (savedDay == dayKey) {
      prefs.getInt(KEY_OVERRIDE_INDEX, -1).takeIf { it in 0..15 }
    } else {
      null
    }
    val chosenIdx = overrideIdx ?: deterministicIndexForDate(calendar)
    val jsonKeywords = readKeywordsFromAssets(context, GeomanticFigure.standardSixteen[chosenIdx].binaryCode)
    return buildInsightForIndex(
      index = chosenIdx,
      dateSeedKey = dayKey,
      isCustomSelection = overrideIdx != null,
      assetKeywordsOverride = jsonKeywords,
    )
  }

  fun cycleNextFigureForToday(
    context: Context,
    calendar: Calendar = Calendar.getInstance(),
  ): DailyFigureInsight {
    val current = getDailyFigure(context, calendar)
    val currentIdx = GeomanticFigure.standardSixteen.indexOfFirst {
      it.binaryCode == current.standardFigure.binaryCode
    }.coerceAtLeast(0)
    val nextIdx = (currentIdx + 1) % GeomanticFigure.standardSixteen.size
    val dayKey = currentDateKey(calendar)
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putString(KEY_OVERRIDE_DAY, dayKey)
      .putInt(KEY_OVERRIDE_INDEX, nextIdx)
      .apply()
    val jsonKeywords = readKeywordsFromAssets(context, GeomanticFigure.standardSixteen[nextIdx].binaryCode)
    return buildInsightForIndex(
      index = nextIdx,
      dateSeedKey = dayKey,
      isCustomSelection = true,
      assetKeywordsOverride = jsonKeywords,
    )
  }

  fun resetToCalendarFigure(
    context: Context,
    calendar: Calendar = Calendar.getInstance(),
  ): DailyFigureInsight {
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .remove(KEY_OVERRIDE_DAY)
      .remove(KEY_OVERRIDE_INDEX)
      .apply()
    return getDailyFigure(context, calendar)
  }

  fun buildInsightForIndex(
    index: Int,
    dateSeedKey: String,
    isCustomSelection: Boolean = false,
    assetKeywordsOverride: String? = null,
  ): DailyFigureInsight {
    val safeIdx = ((index % 16) + 16) % 16
    val stdFig = GeomanticFigure.standardSixteen[safeIdx]
    val meta = builtInByBinary.getValue(stdFig.binaryCode)
    return DailyFigureInsight(
      standardFigure = stdFig,
      quickMeaning = meta.quickMeaning,
      keywordsLabel = assetKeywordsOverride?.takeIf { it.isNotBlank() } ?: meta.keywords,
      dailyAdvice = meta.advice,
      dateSeedKey = dateSeedKey,
      isCustomSelection = isCustomSelection,
    )
  }

  private fun readKeywordsFromAssets(context: Context, binaryCode: String): String? {
    return runCatching {
      val raw = context.applicationContext.assets.open("geomancy_16_figures.json")
        .bufferedReader()
        .use { it.readText() }
      val figures = JSONObject(raw).getJSONArray("figures")
      for (i in 0 until figures.length()) {
        val obj = figures.getJSONObject(i)
        if (obj.optString("binaryCode") == binaryCode) {
          val kwArray = obj.optJSONArray("keywords") ?: return null
          val list = (0 until minOf(3, kwArray.length())).map { kwArray.getString(it) }
          if (list.isNotEmpty()) return list.joinToString(" • ")
        }
      }
      null
    }.getOrNull()
  }
}
