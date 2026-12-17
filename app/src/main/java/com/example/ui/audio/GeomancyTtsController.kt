package com.example.ui.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.FigurePronunciationCatalog
import com.example.domain.PronunciationLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class TtsPlaybackState(
  val isReady: Boolean = false,
  val isUnavailable: Boolean = false,
  val isSpeaking: Boolean = false,
  val activeBinaryCode: String? = null,
  val activeLanguage: PronunciationLanguage? = null,
  val speechRate: Float = 0.88f,
  val arabicVoiceInstalled: Boolean = false,
  val frenchVoiceInstalled: Boolean = false,
  val statusMessage: String = "Initialisation du module vocal…",
)

/**
 * Contrôleur audio natif Android (TextToSpeech) pour la prononciation des 16 figures
 * en Bambara, Wolof et Arabe, avec repli phonétique automatique si la voix arabe locale
 * ou les packs bambara/wolof ne sont pas installés sur l'appareil.
 */
class GeomancyTtsController(context: Context) {
  private val appContext = context.applicationContext
  private var tts: TextToSpeech? = null
  private val utteranceMeta = mutableMapOf<String, Pair<String, PronunciationLanguage?>>()
  private var utteranceCounter = 0L

  private val _state = MutableStateFlow(TtsPlaybackState())
  val state: StateFlow<TtsPlaybackState> = _state.asStateFlow()

  init {
    tts = TextToSpeech(appContext) { status ->
      if (status == TextToSpeech.SUCCESS) {
        val engine = tts
        val arAvail = isLocaleAvailable(engine, Locale.forLanguageTag("ar"))
        val frAvail = isLocaleAvailable(engine, Locale.FRENCH)
        engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
          override fun onStart(utteranceId: String?) {
            val meta = utteranceMeta[utteranceId]
            val lang = meta?.second
            _state.value = _state.value.copy(
              isSpeaking = true,
              activeBinaryCode = meta?.first,
              activeLanguage = lang,
              statusMessage = if (lang != null) {
                "Lecture ${lang.label} en cours…"
              } else if (meta != null) {
                "Lecture de l'invocation en cours…"
              } else {
                "Lecture audio…"
              },
            )
          }

          override fun onDone(utteranceId: String?) {
            utteranceMeta.remove(utteranceId)
            if (utteranceMeta.isEmpty()) {
              _state.value = _state.value.copy(
                isSpeaking = false,
                activeBinaryCode = null,
                activeLanguage = null,
                statusMessage = "Prêt à écouter les 16 figures.",
              )
            }
          }

          @Deprecated("Deprecated in Java")
          override fun onError(utteranceId: String?) {
            handleUtteranceError(utteranceId)
          }

          override fun onError(utteranceId: String?, errorCode: Int) {
            handleUtteranceError(utteranceId)
          }
        })
        _state.value = _state.value.copy(
          isReady = true,
          isUnavailable = false,
          arabicVoiceInstalled = arAvail,
          frenchVoiceInstalled = frAvail,
          statusMessage = if (arAvail) {
            "Synthèse vocale prête (Arabe + Phonétique Afrique de l'Ouest)."
          } else {
            "Synthèse vocale prête (prononciation phonétique guidée active)."
          },
        )
      } else {
        _state.value = _state.value.copy(
          isReady = false,
          isUnavailable = true,
          statusMessage = "Moteur vocal système indisponible sur cet appareil.",
        )
      }
    }
  }

  private fun handleUtteranceError(utteranceId: String?) {
    utteranceMeta.remove(utteranceId)
    _state.value = _state.value.copy(
      isSpeaking = false,
      activeBinaryCode = null,
      activeLanguage = null,
      statusMessage = "Impossible de lire cet extrait audio sur l'appareil.",
    )
  }

  private fun isLocaleAvailable(engine: TextToSpeech?, locale: Locale): Boolean {
    if (engine == null) return false
    val res = runCatching { engine.isLanguageAvailable(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
    return res >= TextToSpeech.LANG_AVAILABLE
  }

  fun setSpeechRate(rate: Float) {
    val clamped = rate.coerceIn(0.65f, 1.15f)
    _state.value = _state.value.copy(speechRate = clamped)
  }

  fun speakFigure(
    binaryCode: String,
    language: PronunciationLanguage,
    queueAdd: Boolean = false,
  ) {
    val engine = tts ?: return
    if (!_state.value.isReady) return
    val entry = FigurePronunciationCatalog.entryFor(binaryCode, language) ?: return

    if (!queueAdd) {
      utteranceMeta.clear()
      engine.stop()
    }

    val targetLocale = Locale.forLanguageTag(language.localeCode)
    val useNativeLocale = isLocaleAvailable(engine, targetLocale)
    val textToSpeak: String
    when {
      useNativeLocale -> {
        engine.language = targetLocale
        textToSpeak = entry.ttsNativeScript
      }
      _state.value.frenchVoiceInstalled -> {
        engine.language = Locale.FRENCH
        textToSpeak = entry.ttsPhoneticFallback
      }
      else -> {
        textToSpeak = entry.ttsPhoneticFallback
      }
    }

    engine.setSpeechRate(_state.value.speechRate)
    engine.setPitch(if (language == PronunciationLanguage.ARABIC) 0.96f else 1.0f)

    val utteranceId = "geomancy_${++utteranceCounter}_${binaryCode}_${language.name}"
    utteranceMeta[utteranceId] = binaryCode to language

    val params = Bundle()
    val queueMode = if (queueAdd) TextToSpeech.QUEUE_ADD else TextToSpeech.QUEUE_FLUSH
    engine.speak(textToSpeak, queueMode, params, utteranceId)
  }

  fun speakAllLanguagesForFigure(binaryCode: String) {
    val engine = tts ?: return
    if (!_state.value.isReady) return
    utteranceMeta.clear()
    engine.stop()
    PronunciationLanguage.entries.forEachIndexed { idx, lang ->
      speakFigure(binaryCode = binaryCode, language = lang, queueAdd = idx > 0)
    }
  }

  fun speakAllFiguresInLanguage(language: PronunciationLanguage) {
    val engine = tts ?: return
    if (!_state.value.isReady) return
    utteranceMeta.clear()
    engine.stop()
    FigurePronunciationCatalog.allProfiles.forEachIndexed { idx, profile ->
      speakFigure(binaryCode = profile.binaryCode, language = language, queueAdd = idx > 0)
    }
  }

  fun speakInvocationText(binaryCode: String, spokenText: String) {
    val engine = tts ?: return
    if (!_state.value.isReady || spokenText.isBlank()) return
    utteranceMeta.clear()
    engine.stop()
    if (_state.value.frenchVoiceInstalled) {
      engine.language = Locale.FRENCH
    }
    engine.setSpeechRate((_state.value.speechRate * 0.94f).coerceIn(0.65f, 1.05f))
    engine.setPitch(0.97f)
    val utteranceId = "invocation_${++utteranceCounter}_$binaryCode"
    utteranceMeta[utteranceId] = binaryCode to null
    engine.speak(spokenText, TextToSpeech.QUEUE_FLUSH, Bundle(), utteranceId)
  }

  fun stop() {
    utteranceMeta.clear()
    tts?.stop()
    _state.value = _state.value.copy(
      isSpeaking = false,
      activeBinaryCode = null,
      activeLanguage = null,
      statusMessage = "Lecture arrêtée.",
    )
  }

  fun shutdown() {
    utteranceMeta.clear()
    tts?.stop()
    tts?.shutdown()
    tts = null
  }
}

@Composable
fun rememberGeomancyTtsController(): Pair<GeomancyTtsController, TtsPlaybackState> {
  val context = LocalContext.current
  val controller = remember(context) { GeomancyTtsController(context) }
  val state by controller.state.collectAsStateWithLifecycle()
  DisposableEffect(controller) {
    onDispose { controller.shutdown() }
  }
  return controller to state
}
