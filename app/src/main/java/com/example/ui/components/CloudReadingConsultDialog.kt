package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import com.example.data.remote.SavedReadingDoc
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyEngine
import com.example.domain.TaskinType
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun CloudReadingConsultDialog(
  reading: SavedReadingDoc,
  figuresByBinary: Map<String, GeomancyFigure>,
  onDismiss: () -> Unit,
  onSaveNotes: (title: String, notes: String) -> Unit,
  onOpenInStudio: () -> Unit,
  onExportPdf: () -> Unit,
  onSharePdf: () -> Unit,
) {
  var titleText by rememberSaveable(reading.id, reading.title, reading.question) {
    mutableStateOf(reading.title.ifBlank { reading.question }.take(100))
  }
  var notesText by rememberSaveable(reading.id, reading.interpretationNotes) {
    mutableStateOf(reading.interpretationNotes.take(4000))
  }
  var inspectedHouse by remember { mutableStateOf<Int?>(null) }

  val boardMap = remember(reading.allHousesBinary, reading.mothersBinary, figuresByBinary) {
    if (figuresByBinary.size < 16) {
      emptyMap()
    } else if (reading.allHousesBinary.size == 16) {
      reading.allHousesBinary.mapIndexedNotNull { idx, code ->
        figuresByBinary[code]?.let { (idx + 1) to it }
      }.toMap()
    } else if (reading.mothersBinary.size == 4) {
      val mothers = reading.mothersBinary.mapNotNull { figuresByBinary[it] }
      if (mothers.size == 4) {
        GeomancyEngine.castChartFromMothers(mothers, figuresByBinary).housesFigures
      } else {
        emptyMap()
      }
    } else {
      emptyMap()
    }
  }

  val formattedDate = remember(reading.createdAt) {
    reading.createdAt?.toDate()?.let { date ->
      SimpleDateFormat("dd/MM/yyyy 'à' HH:mm", Locale.FRENCH).format(date)
    } ?: "Synchronisé Cloud"
  }

  val taskinLabel = remember(reading.taskinName) {
    TaskinType.entries.firstOrNull { it.name == reading.taskinName }
      ?.title?.substringAfter(". ")?.substringBefore(" (")
      ?: "Bamanankan"
  }

  val hasChanges = titleText.trim() != reading.title.ifBlank { reading.question }.trim() ||
    notesText.trim() != reading.interpretationNotes.trim()

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Column {
        Text(
          text = reading.title.ifBlank { reading.question },
          style = MaterialTheme.typography.headlineSmall,
        )
        Text(
          text = "$formattedDate • M${reading.questionHouse} • $taskinLabel • ${reading.harmonyScore}%",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary,
        )
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .testTag("consult_cloud_reading_dialog"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Question : ${reading.question}",
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = "Juge : ${reading.judgeName} • Sentence : ${reading.sentenceName}",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )

        if (boardMap.size == 16) {
          HorizontalDivider()
          TakhtBoard8422(
            figuresByPosition = boardMap,
            rightToLeft = true,
            targetPosition = reading.questionHouse.toInt(),
            positionPrefix = "M",
            tagPrefix = "cloud_consult_house",
            onSelectPosition = { houseNum, _ -> inspectedHouse = houseNum },
          )
          val focusNum = inspectedHouse
          val focusFig = focusNum?.let { boardMap[it] }
          if (focusNum != null && focusFig != null) {
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "M$focusNum : ${focusFig.traditionalName} (${focusFig.binaryCode}) — ${focusFig.houseRoles[focusNum] ?: focusFig.deepMeaning}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(10.dp),
              )
            }
          }
        }

        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "Synthèse du thème",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = reading.summaryVerdict,
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }

        HorizontalDivider()

        OutlinedTextField(
          value = titleText,
          onValueChange = { if (it.length <= 100) titleText = it },
          label = { Text("Titre dans Firestore") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("consult_cloud_title_input"),
        )

        OutlinedTextField(
          value = notesText,
          onValueChange = { if (it.length <= 4000) notesText = it },
          label = { Text("Notes d'interprétation personnelles") },
          placeholder = { Text("Ajoutez vos observations, suites constatées ou conseils de Saraka…") },
          minLines = 3,
          maxLines = 7,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("consult_cloud_notes_input"),
        )

        OutlinedButton(
          onClick = { onSaveNotes(titleText, notesText) },
          enabled = hasChanges && titleText.isNotBlank(),
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("save_cloud_notes_button"),
        ) {
          Text("Enregistrer les notes dans Firestore")
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onOpenInStudio,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("dialog_open_cloud_reading_studio"),
      ) {
        Text("Ouvrir dans l'Atelier")
      }
    },
    dismissButton = {
      Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedButton(
          onClick = onSharePdf,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("dialog_share_cloud_reading_pdf"),
        ) {
          Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.size(4.dp))
          Text("Partager")
        }
        IconButton(
          onClick = onExportPdf,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("dialog_export_cloud_reading_pdf"),
        ) {
          Icon(Icons.Filled.PictureAsPdf, contentDescription = "Enregistrer PDF", tint = MaterialTheme.colorScheme.primary)
        }
        TextButton(
          onClick = onDismiss,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Text("Fermer")
        }
      }
    },
  )
}
