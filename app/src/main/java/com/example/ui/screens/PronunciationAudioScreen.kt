package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.FigurePronunciationCatalog
import com.example.domain.FigurePronunciationProfile
import com.example.domain.GeomancyFigure
import com.example.domain.PronunciationLanguage
import com.example.ui.audio.GeomancyTtsController
import com.example.ui.audio.TtsPlaybackState
import com.example.ui.components.AudioPulseBars
import com.example.ui.components.ElementPill
import com.example.ui.components.GeomancyFigureGlyph

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PronunciationAudioScreen(
  figures: List<GeomancyFigure>,
  ttsController: GeomancyTtsController,
  ttsState: TtsPlaybackState,
) {
  var selectedLanguage by rememberSaveable { mutableStateOf(PronunciationLanguage.BAMBARA) }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  val byBinary = remember(figures) { figures.associateBy { it.binaryCode } }

  val filteredProfiles = remember(searchQuery) {
    val q = searchQuery.trim()
    val all = FigurePronunciationCatalog.allProfiles
    if (q.isEmpty()) all
    else all.filter { profile ->
      profile.canonicalName.contains(q, ignoreCase = true) ||
        profile.binaryCode.contains(q, ignoreCase = true) ||
        profile.entries.values.any { entry ->
          entry.nativeTitle.contains(q, ignoreCase = true) ||
            entry.phoneticGuide.contains(q, ignoreCase = true) ||
            entry.culturalNote.contains(q, ignoreCase = true)
        }
    }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 14.dp)
      .testTag("pronunciation_audio_list"),
    contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              modifier = Modifier.weight(1f),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Filled.RecordVoiceOver,
                contentDescription = "Studio audio de prononciation",
                tint = MaterialTheme.colorScheme.primary,
              )
              Column {
                Text(
                  text = "Prononciation Traditionnelle (Audio)",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = ttsState.statusMessage,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            if (ttsState.isSpeaking) {
              AudioPulseBars()
            }
          }

          Text(
            text = "Écoutez la récitation des 16 figures en Bambara (Bamanankan), Wolof (Ramli sénégalais) et Arabe classique (‘Ilm al-Raml), avec découpage syllabique et phonétique.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Text(
            text = "Langue principale d'écoute :",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(PronunciationLanguage.entries, key = { it.name }) { lang ->
              FilterChip(
                selected = selectedLanguage == lang,
                onClick = { selectedLanguage = lang },
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("audio_lang_filter_${lang.localeCode}"),
                label = { Text("${lang.label} • ${lang.regionLabel}") },
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Vitesse :",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            listOf(0.72f to "Lent", 0.88f to "Posé", 1.04f to "Vif").forEach { (rate, label) ->
              FilterChip(
                selected = kotlin.math.abs(ttsState.speechRate - rate) < 0.05f,
                onClick = { ttsController.setSpeechRate(rate) },
                modifier = Modifier.minimumInteractiveComponentSize(),
                label = { Text(label) },
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = { ttsController.speakAllFiguresInLanguage(selectedLanguage) },
              enabled = ttsState.isReady,
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("audio_play_all_16"),
            ) {
              Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
              Text(
                text = " Réciter les 16 (${selectedLanguage.label})",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            if (ttsState.isSpeaking) {
              OutlinedButton(
                onClick = { ttsController.stop() },
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("audio_stop_global"),
              ) {
                Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(" Stop")
              }
            }
          }
        }
      }
    }

    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        placeholder = { Text("Chercher Youssouf, Àddama, Mansa, Al-Bayad...") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("audio_search_input"),
      )
    }

    items(filteredProfiles, key = { it.binaryCode }) { profile ->
      FigurePronunciationCard(
        profile = profile,
        catalogFigure = byBinary[profile.binaryCode],
        highlightedLanguage = selectedLanguage,
        ttsState = ttsState,
        onPlayLanguage = { lang ->
          val activeHere = ttsState.isSpeaking &&
            ttsState.activeBinaryCode == profile.binaryCode &&
            ttsState.activeLanguage == lang
          if (activeHere) ttsController.stop() else ttsController.speakFigure(profile.binaryCode, lang)
        },
        onPlayAllThree = { ttsController.speakAllLanguagesForFigure(profile.binaryCode) },
        onStop = { ttsController.stop() },
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FigurePronunciationCard(
  profile: FigurePronunciationProfile,
  catalogFigure: GeomancyFigure?,
  highlightedLanguage: PronunciationLanguage,
  ttsState: TtsPlaybackState,
  onPlayLanguage: (PronunciationLanguage) -> Unit,
  onPlayAllThree: () -> Unit,
  onStop: () -> Unit,
) {
  val isCardSpeaking = ttsState.isSpeaking && ttsState.activeBinaryCode == profile.binaryCode

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(
        width = if (isCardSpeaking) 1.5.dp else 1.dp,
        color = if (isCardSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        shape = RoundedCornerShape(18.dp),
      )
      .testTag("audio_figure_card_${profile.binaryCode}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (catalogFigure != null) {
          Box(
            modifier = Modifier
              .size(width = 48.dp, height = 58.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center,
          ) {
            GeomancyFigureGlyph(rows = catalogFigure.rows, width = 26.dp, height = 40.dp)
          }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${profile.figureId}. ${profile.canonicalName}",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            if (catalogFigure != null) {
              ElementPill(catalogFigure.element)
            }
          }
          if (catalogFigure != null) {
            Text(
              text = "${catalogFigure.classicalName} • Maison M${catalogFigure.restingHouse}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        OutlinedButton(
          onClick = { if (isCardSpeaking) onStop() else onPlayAllThree() },
          enabled = ttsState.isReady,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("audio_play_trio_${profile.binaryCode}"),
        ) {
          Icon(
            imageVector = if (isCardSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Text(if (isCardSpeaking) " Stop" else " 3 langues")
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

      PronunciationLanguage.entries.forEach { lang ->
        val entry = profile.entryFor(lang)
        val isActiveLang = isCardSpeaking && ttsState.activeLanguage == lang
        val isHighlighted = lang == highlightedLanguage

        Surface(
          color = when {
            isActiveLang -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            isHighlighted -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f)
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .border(
              width = 1.dp,
              color = if (isActiveLang) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f),
              shape = RoundedCornerShape(12.dp),
            ),
        ) {
          Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "${lang.label} — ${entry.nativeTitle}",
                  style = MaterialTheme.typography.labelLarge,
                  color = if (isActiveLang) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "Phonétique : ${entry.phoneticGuide}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.secondary,
                )
              }
              Button(
                onClick = { onPlayLanguage(lang) },
                enabled = ttsState.isReady,
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("audio_play_${profile.binaryCode}_${lang.localeCode}"),
              ) {
                Icon(
                  imageVector = when {
                    isActiveLang -> Icons.Filled.GraphicEq
                    else -> Icons.Filled.PlayArrow
                  },
                  contentDescription = if (isActiveLang) "Arrêter ${lang.label}" else "Écouter en ${lang.label}",
                  modifier = Modifier.size(18.dp),
                )
                Text(if (isActiveLang) " Stop" else " Écouter")
              }
            }

            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              entry.syllables.forEach { syllable ->
                Surface(
                  color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                  shape = RoundedCornerShape(8.dp),
                ) {
                  Text(
                    text = syllable,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }
            }

            Text(
              text = entry.culturalNote,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}
