package com.example.ui.components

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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.remote.SavedReadingDoc
import com.example.domain.StructuredReadingNotes
import com.example.ui.theme.DefavorableColor
import com.example.ui.theme.FavorableColor
import com.example.ui.theme.MixteColor
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun SavedReadingCard(
  reading: SavedReadingDoc,
  onConsult: () -> Unit,
  onOpen: () -> Unit,
  onSharePdf: () -> Unit,
  onExportPdf: () -> Unit,
  onDelete: () -> Unit,
) {
  val scoreColor = when {
    reading.harmonyScore >= 72L -> FavorableColor
    reading.harmonyScore >= 52L -> MixteColor
    else -> DefavorableColor
  }
  val formattedDate = remember(reading.createdAt) {
    reading.createdAt?.toDate()?.let { date ->
      SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.FRENCH).format(date)
    } ?: "À l'instant"
  }
  val displayTitle = reading.title.ifBlank { reading.question }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onConsult)
      .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
      .testTag("saved_reading_${reading.id}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "$formattedDate • Maison M${reading.questionHouse}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary,
        )
        Surface(
          color = scoreColor.copy(alpha = 0.14f),
          shape = RoundedCornerShape(10.dp),
        ) {
          Text(
            text = "${reading.harmonyScore}%",
            style = MaterialTheme.typography.labelLarge,
            color = scoreColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      Text(text = displayTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      if (reading.question.isNotBlank() && !reading.question.equals(displayTitle, ignoreCase = true)) {
        Text(
          text = "Question : ${reading.question}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Text(
        text = "Juge : ${reading.judgeName} • Sentence : ${reading.sentenceName}",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = reading.summaryVerdict,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
      )
      if (reading.interpretationNotes.isNotBlank()) {
        val parsed = remember(reading.interpretationNotes) {
          StructuredReadingNotes.parse(reading.interpretationNotes)
        }
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Carnet : ${parsed.previewLine().ifBlank { reading.interpretationNotes }}",
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = onConsult,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("consult_reading_${reading.id}"),
          ) {
            Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text("Consulter")
          }
          OutlinedButton(
            onClick = onOpen,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Text("Atelier")
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
          IconButton(
            onClick = onSharePdf,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("share_pdf_reading_${reading.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.Share,
              contentDescription = "Partager le rapport PDF",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          IconButton(
            onClick = onExportPdf,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("export_pdf_reading_${reading.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.PictureAsPdf,
              contentDescription = "Enregistrer en PDF",
              tint = MaterialTheme.colorScheme.secondary,
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("delete_reading_${reading.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.DeleteOutline,
              contentDescription = "Supprimer le tirage",
            )
          }
        }
      }
    }
  }
}
