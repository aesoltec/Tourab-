package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.StructuredReadingNotes

enum class SaveDestination(
  val label: String,
  val hint: String,
) {
  LOCAL("Local (Appareil)", "Archive Room hors ligne + export PDF"),
  CLOUD("Firestore (Cloud)", "Synchronisé sur votre compte Google"),
  BOTH("Local + Firestore", "Enregistre à la fois hors ligne et sur le Cloud"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SaveThemeWithNotesDialog(
  defaultTitle: String,
  defaultNotes: String = "",
  suggestedInterpretationSnippet: String = "",
  initialDestination: SaveDestination = SaveDestination.BOTH,
  onDismiss: () -> Unit,
  onConfirm: (title: String, notes: String, destination: SaveDestination) -> Unit,
) {
  var title by rememberSaveable(defaultTitle) { mutableStateOf(defaultTitle.take(100)) }
  var structuredNotes by remember(defaultNotes) {
    mutableStateOf(StructuredReadingNotes.parse(defaultNotes))
  }
  var destination by rememberSaveable { mutableStateOf(initialDestination) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Enregistrer le Thème & Carnet") },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .testTag("save_theme_with_notes_dialog"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Conservez les 16 maisons calculées avec le contexte du tirage et vos réflexions spirituelles pour les relire plus tard.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        OutlinedTextField(
          value = title,
          onValueChange = { if (it.length <= 100) title = it },
          label = { Text("Nom ou titre du thème") },
          placeholder = { Text("Ex : Projet boutique Décembre") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("save_theme_title_input"),
        )

        SpiritualNotesEditorFields(
          notes = structuredNotes,
          onNotesChange = { structuredNotes = it },
          showGeneralNotes = true,
          tagPrefix = "save_theme",
        )

        if (suggestedInterpretationSnippet.isNotBlank()) {
          OutlinedButton(
            onClick = {
              val nextGeneral = if (structuredNotes.generalNotes.isBlank()) {
                suggestedInterpretationSnippet.take(1500)
              } else {
                (structuredNotes.generalNotes.trimEnd() + "\n\n" + suggestedInterpretationSnippet).take(1500)
              }
              structuredNotes = structuredNotes.copy(generalNotes = nextGeneral)
            },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("prefill_notes_button"),
          ) {
            Icon(Icons.Filled.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
            Text("Pré-remplir avec le résumé", modifier = Modifier.padding(start = 6.dp))
          }
        }

        Text(
          text = "Lieu de sauvegarde :",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          SaveDestination.entries.forEach { dest ->
            val icon = when (dest) {
              SaveDestination.LOCAL -> Icons.Filled.Save
              SaveDestination.CLOUD -> Icons.Filled.CloudUpload
              SaveDestination.BOTH -> Icons.Filled.Sync
            }
            FilterChip(
              selected = destination == dest,
              onClick = { destination = dest },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("save_dest_${dest.name.lowercase()}"),
              leadingIcon = {
                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
              },
              label = { Text(dest.label) },
            )
          }
        }

        Text(
          text = destination.hint,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary,
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(title, structuredNotes.toFormattedString(), destination) },
        enabled = title.isNotBlank(),
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("confirm_save_theme_with_notes"),
      ) {
        Text("Enregistrer")
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Text("Annuler")
      }
    },
  )
}
