package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.FigurePronunciationCatalog
import com.example.domain.PronunciationLanguage
import com.example.ui.audio.GeomancyTtsController
import com.example.ui.audio.TtsPlaybackState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FigureAudioMiniBar(
  binaryCode: String,
  ttsController: GeomancyTtsController,
  ttsState: TtsPlaybackState,
  modifier: Modifier = Modifier,
) {
  val profile = FigurePronunciationCatalog.forBinary(binaryCode) ?: return
  val isFigureSpeaking = ttsState.isSpeaking && ttsState.activeBinaryCode == binaryCode

  Surface(
    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.36f),
    shape = RoundedCornerShape(14.dp),
    modifier = modifier
      .fillMaxWidth()
      .border(
        width = 1.dp,
        color = if (isFigureSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        shape = RoundedCornerShape(14.dp),
      )
      .testTag("figure_audio_minibar_$binaryCode"),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = if (isFigureSpeaking) Icons.Filled.GraphicEq else Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = "Prononciation audio",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "Écouter en Bambara, Wolof & Arabe",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        if (isFigureSpeaking) {
          IconButton(
            onClick = { ttsController.stop() },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("figure_audio_stop_$binaryCode"),
          ) {
            Icon(
              imageVector = Icons.Filled.Stop,
              contentDescription = "Arrêter la lecture",
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        PronunciationLanguage.entries.forEach { lang ->
          val entry = profile.entryFor(lang)
          val activeThis = isFigureSpeaking && ttsState.activeLanguage == lang
          FilterChip(
            selected = activeThis,
            enabled = ttsState.isReady,
            onClick = {
              if (activeThis) ttsController.stop() else ttsController.speakFigure(binaryCode, lang)
            },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("audio_chip_${binaryCode}_${lang.localeCode}"),
            leadingIcon = {
              Icon(
                imageVector = if (activeThis) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            label = {
              Text(
                text = "${lang.label} : ${entry.nativeTitle.substringBefore(" •").substringAfter("— ").trim()}",
                maxLines = 1,
              )
            },
          )
        }
        FilterChip(
          selected = false,
          enabled = ttsState.isReady,
          onClick = { ttsController.speakAllLanguagesForFigure(binaryCode) },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("audio_chip_all_$binaryCode"),
          leadingIcon = {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.VolumeUp,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          label = { Text("3 langues") },
        )
      }

      if (isFigureSpeaking && ttsState.activeLanguage != null) {
        val activeEntry = profile.entryFor(ttsState.activeLanguage)
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AudioPulseBars()
          Text(
            text = "${ttsState.activeLanguage.label} ${activeEntry.phoneticGuide}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}

@Composable
fun AudioPulseBars(modifier: Modifier = Modifier) {
  val transition = rememberInfiniteTransition(label = "audio_pulse")
  val bar1 by transition.animateFloat(
    initialValue = 0.35f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(340), RepeatMode.Reverse),
    label = "bar1",
  )
  val bar2 by transition.animateFloat(
    initialValue = 1f,
    targetValue = 0.3f,
    animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
    label = "bar2",
  )
  val bar3 by transition.animateFloat(
    initialValue = 0.45f,
    targetValue = 0.95f,
    animationSpec = infiniteRepeatable(tween(290), RepeatMode.Reverse),
    label = "bar3",
  )

  Row(
    modifier = modifier.height(16.dp),
    horizontalArrangement = Arrangement.spacedBy(2.dp),
    verticalAlignment = Alignment.Bottom,
  ) {
    listOf(bar1, bar2, bar3).forEach { fraction ->
      Box(
        modifier = Modifier
          .width(3.dp)
          .height((16f * fraction).dp)
          .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(999.dp)),
      )
    }
  }
}
