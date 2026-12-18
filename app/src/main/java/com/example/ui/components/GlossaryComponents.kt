package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.GeomancyFigure
import com.example.domain.GlossaryTerm
import com.example.ui.audio.GeomancyTtsController
import com.example.ui.audio.TtsPlaybackState
import com.example.ui.theme.FavorableColor

@Composable
fun GlossaryTermCard(
  term: GlossaryTerm,
  expanded: Boolean,
  isMastered: Boolean,
  relatedFigure: GeomancyFigure?,
  ttsController: GeomancyTtsController? = null,
  ttsState: TtsPlaybackState? = null,
  onToggleExpand: () -> Unit,
  onToggleMastered: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(
        width = if (expanded) 1.5.dp else 1.dp,
        color = if (expanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        shape = RoundedCornerShape(18.dp),
      )
      .testTag("glossary_term_${term.id}"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clickable(onClick = onToggleExpand)
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = term.category.label.uppercase(),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary,
              fontWeight = FontWeight.Bold,
            )
            if (isMastered) {
              Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Terme maîtrisé",
                tint = FavorableColor,
                modifier = Modifier.size(15.dp),
              )
            }
          }
          Text(
            text = term.term,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = term.traditionalRoot,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Icon(
          imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
          contentDescription = if (expanded) "Réduire le terme" else "Développer le terme",
        )
      }

      Text(
        text = term.shortDefinition,
        style = MaterialTheme.typography.bodyMedium,
      )

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier.padding(top = 4.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          HorizontalDivider()
          Text(
            text = term.detailedExplanation,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          if (relatedFigure != null) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                GeomancyFigureGlyph(
                  rows = relatedFigure.rows,
                  width = 30.dp,
                  height = 44.dp,
                  showElementGuides = true,
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Figure emblématique : ${relatedFigure.traditionalName}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = "${relatedFigure.classicalName} (${relatedFigure.binaryCode}) • ${relatedFigure.element.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }

          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "Exemple concret : ${term.practicalExample}",
              style = MaterialTheme.typography.bodySmall,
              modifier = Modifier.padding(10.dp),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Source : ${term.corpusSource}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.weight(1f),
            )
            if (ttsController != null) {
              val isSpeakingThis = ttsState?.isSpeaking == true && ttsState?.activeBinaryCode == term.id
              OutlinedButton(
                onClick = {
                  ttsController.speakInvocationText(term.id, "${term.term}. ${term.traditionalRoot}. ${term.shortDefinition}")
                },
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("glossary_audio_${term.id}"),
              ) {
                Icon(
                  imageVector = Icons.Filled.VolumeUp,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text(if (isSpeakingThis) "Lecture…" else "Écouter")
              }
              Spacer(modifier = Modifier.size(8.dp))
            }
            OutlinedButton(
              onClick = onToggleMastered,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("glossary_master_${term.id}"),
            ) {
              Text(if (isMastered) "Maîtrisé ✓" else "Marquer acquis")
            }
          }
        }
      }
    }
  }
}

@Composable
fun GlossaryFlashcardView(
  term: GlossaryTerm,
  index: Int,
  total: Int,
  revealed: Boolean,
  isMastered: Boolean,
  relatedFigure: GeomancyFigure?,
  ttsController: GeomancyTtsController? = null,
  ttsState: TtsPlaybackState? = null,
  onReveal: () -> Unit,
  onToggleMastered: () -> Unit,
  onNext: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
      .testTag("glossary_flashcard_card"),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "CARTE $index / $total • ${term.category.label.uppercase()}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary,
          fontWeight = FontWeight.Bold,
        )
        if (isMastered) {
          Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = "Maîtrisé",
            tint = FavorableColor,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      Text(
        text = term.term,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = term.traditionalRoot,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (relatedFigure != null) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          GeomancyFigureGlyph(rows = relatedFigure.rows, width = 28.dp, height = 42.dp)
          Text(
            text = "${relatedFigure.traditionalName} (${relatedFigure.binaryCode})",
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }

      if (revealed) {
        HorizontalDivider()
        Text(
          text = term.shortDefinition,
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.Medium,
        )
        Text(
          text = term.detailedExplanation,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Exemple : ${term.practicalExample}",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(10.dp),
          )
        }
      } else {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Formulez mentalement la définition et le rôle de ce terme avant de révéler la réponse.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(14.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onReveal,
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("glossary_flashcard_reveal_btn"),
        ) {
          Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.size(6.dp))
          Text(if (revealed) "Masquer" else "Révéler")
        }
        if (ttsController != null) {
          val isSpeakingThis = ttsState?.isSpeaking == true && ttsState?.activeBinaryCode == term.id
          OutlinedButton(
            onClick = {
              ttsController.speakInvocationText(term.id, "${term.term}. ${term.traditionalRoot}. ${term.shortDefinition}")
            },
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .testTag("glossary_flashcard_audio_btn"),
          ) {
            Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Text(if (isSpeakingThis) "Lecture…" else "Écouter")
          }
        }
        Button(
          onClick = onToggleMastered,
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("glossary_flashcard_master_btn"),
        ) {
          Text(if (isMastered) "Acquis ✓" else "Je maîtrise")
        }
      }

      OutlinedButton(
        onClick = onNext,
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .testTag("glossary_flashcard_next_btn"),
      ) {
        Text("Terme suivant →")
      }
    }
  }
}
