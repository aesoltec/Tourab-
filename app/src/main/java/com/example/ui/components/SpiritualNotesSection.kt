package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.SelfImprovement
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.StructuredReadingNotes

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpiritualNotesEditorFields(
  notes: StructuredReadingNotes,
  onNotesChange: (StructuredReadingNotes) -> Unit,
  showGeneralNotes: Boolean = true,
  tagPrefix: String = "spiritual_notes",
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(
      text = "Circonstances & Repères du Tirage",
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.primary,
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      StructuredReadingNotes.defaultContextTags.forEach { tag ->
        val selected = tag in notes.contextTags
        FilterChip(
          selected = selected,
          onClick = {
            val nextTags = if (selected) notes.contextTags - tag else notes.contextTags + tag
            onNotesChange(notes.copy(contextTags = nextTags))
          },
          label = { Text(tag, style = MaterialTheme.typography.labelSmall) },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("${tagPrefix}_tag_${tag.lowercase().replace(" ", "_")}"),
        )
      }
    }

    OutlinedTextField(
      value = notes.castingContext,
      onValueChange = { if (it.length <= 1200) onNotesChange(notes.copy(castingContext = it)) },
      label = { Text("Contexte du tirage (moment, lieu, état d'esprit)") },
      placeholder = { Text("Ex : Tirage effectué à l'aube après méditation, avant une décision professionnelle…") },
      minLines = 2,
      maxLines = 4,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("${tagPrefix}_context_input"),
    )

    OutlinedTextField(
      value = notes.spiritualReflection,
      onValueChange = { if (it.length <= 1500) onNotesChange(notes.copy(spiritualReflection = it)) },
      label = { Text("Réflexions spirituelles & intuitions") },
      placeholder = { Text("Ex : Résonance entre M1 et M15, offrande (Saraka) ou message ressenti…") },
      minLines = 2,
      maxLines = 5,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("${tagPrefix}_reflection_input"),
    )

    if (showGeneralNotes) {
      OutlinedTextField(
        value = notes.generalNotes,
        onValueChange = { if (it.length <= 1500) onNotesChange(notes.copy(generalNotes = it)) },
        label = { Text("Observations & suites constatées") },
        placeholder = { Text("Notez les événements survenus après la consultation…") },
        minLines = 2,
        maxLines = 5,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("${tagPrefix}_general_input"),
      )
    }
  }
}

@Composable
fun PersonalSpiritualNotesCard(
  notes: StructuredReadingNotes,
  onNotesChange: (StructuredReadingNotes) -> Unit,
  suggestedSummarySnippet: String,
  onClearNotes: () -> Unit,
) {
  var expanded by rememberSaveable { mutableStateOf(true) }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
      .testTag("studio_spiritual_notes_card"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .clickable { expanded = !expanded }
          .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.SelfImprovement,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
          )
          Column {
            Text(
              text = "Carnet Personnel & Réflexions Spirituelles",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = if (notes.isEmpty()) {
                "Enregistrez le contexte du tirage et vos intuitions (inclus dans la sauvegarde & le PDF)"
              } else {
                "Carnet renseigné • inclus automatiquement à la sauvegarde et au PDF"
              },
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary,
            )
          }
        }
        Icon(
          imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
          contentDescription = if (expanded) "Réduire le carnet" else "Ouvrir le carnet",
        )
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          HorizontalDivider()
          SpiritualNotesEditorFields(
            notes = notes,
            onNotesChange = onNotesChange,
            showGeneralNotes = true,
            tagPrefix = "studio_notes",
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            if (suggestedSummarySnippet.isNotBlank()) {
              OutlinedButton(
                onClick = {
                  val nextGeneral = if (notes.generalNotes.isBlank()) {
                    suggestedSummarySnippet.take(1500)
                  } else {
                    (notes.generalNotes.trimEnd() + "\n" + suggestedSummarySnippet).take(1500)
                  }
                  onNotesChange(notes.copy(generalNotes = nextGeneral))
                },
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Filled.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                Text(" Ajouter synthèse", fontWeight = FontWeight.Medium)
              }
            }
            if (!notes.isEmpty()) {
              OutlinedButton(
                onClick = onClearNotes,
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Text("Effacer")
              }
            }
          }
          if (!notes.isEmpty()) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "Aperçu enregistré : ${notes.previewLine()}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(10.dp),
              )
            }
          }
        }
      }
    }
  }
}
