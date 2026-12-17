package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.SavedThemeEntity
import com.example.data.local.ThemeSyncStatus
import com.example.domain.GeomancyFigure
import com.example.domain.GeomanticFigure
import com.example.domain.StructuredReadingNotes
import com.example.domain.TaskinType
import com.example.ui.components.GeomancyFigureGlyph
import com.example.ui.components.SpiritualNotesEditorFields
import com.example.ui.components.TakhtBoard8422
import com.example.ui.theme.DefavorableColor
import com.example.ui.theme.FavorableColor
import com.example.ui.theme.MixteColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LocalSavedThemeCard(
  entity: SavedThemeEntity,
  figuresByBinary: Map<String, GeomancyFigure>,
  onConsult: () -> Unit,
  onRename: () -> Unit,
  onSyncToCloud: () -> Unit = {},
  onExportPdf: () -> Unit,
  onSharePdf: () -> Unit,
  onDelete: () -> Unit,
) {
  val scoreColor = when {
    entity.harmonyScore >= 72 -> FavorableColor
    entity.harmonyScore >= 52 -> MixteColor
    else -> DefavorableColor
  }
  val formattedDate = remember(entity.createdAtMillis) {
    SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.FRENCH).format(Date(entity.createdAtMillis))
  }
  val taskinLabel = remember(entity.taskinName) {
    TaskinType.entries.firstOrNull { it.name == entity.taskinName }
      ?.title?.substringAfter(". ")?.substringBefore(" (")
      ?: "Bamanankan"
  }
  val motherCodes = remember(entity.mothersBinaryJoined) { entity.mothersBinaryList() }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onConsult)
      .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
      .testTag("local_theme_card_${entity.id}"),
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
          text = "$formattedDate • M${entity.questionHouse} • $taskinLabel",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.weight(1f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val syncStatus = entity.resolvedSyncStatus()
          val (syncIcon, syncColor, syncLabel) = when (syncStatus) {
            ThemeSyncStatus.SYNCED -> Triple(Icons.Filled.CloudDone, FavorableColor, "Synchronisé")
            ThemeSyncStatus.PENDING_SYNC -> Triple(Icons.Filled.CloudQueue, MixteColor, "En attente")
            ThemeSyncStatus.LOCAL_ONLY -> Triple(Icons.Filled.Storage, MaterialTheme.colorScheme.secondary, "Local")
          }
          Surface(
            color = syncColor.copy(alpha = 0.14f),
            shape = RoundedCornerShape(10.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = syncIcon,
                contentDescription = syncLabel,
                tint = syncColor,
                modifier = Modifier.size(12.dp),
              )
              Text(
                text = syncLabel,
                style = MaterialTheme.typography.labelSmall,
                color = syncColor,
              )
            }
          }
          Surface(
            color = scoreColor.copy(alpha = 0.14f),
            shape = RoundedCornerShape(10.dp),
          ) {
            Text(
              text = "${entity.harmonyScore}%",
              style = MaterialTheme.typography.labelLarge,
              color = scoreColor,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }

      Text(
        text = entity.title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      if (entity.question.isNotBlank() && !entity.question.equals(entity.title, ignoreCase = true)) {
        Text(
          text = "Question : ${entity.question}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (motherCodes.size == 4) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          motherCodes.forEachIndexed { idx, code ->
            val fig = figuresByBinary[code]
            val rows = fig?.rows ?: GeomanticFigure.fromBinaryCode(code).rows
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("M${idx + 1}", style = MaterialTheme.typography.labelSmall)
                GeomancyFigureGlyph(rows = rows, width = 14.dp, height = 22.dp)
              }
            }
          }
        }
      }

      Text(
        text = "Juge : ${entity.judgeName} • Sentence : ${entity.sentenceName}",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = entity.verdictTitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (entity.interpretationNotes.isNotBlank()) {
        val parsedNotes = remember(entity.interpretationNotes) {
          StructuredReadingNotes.parse(entity.interpretationNotes)
        }
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Carnet : ${parsedNotes.previewLine().ifBlank { entity.interpretationNotes }}",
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
        OutlinedButton(
          onClick = onConsult,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("consult_local_theme_${entity.id}"),
        ) {
          Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.size(6.dp))
          Text("Consulter")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
          if (entity.resolvedSyncStatus() != ThemeSyncStatus.SYNCED) {
            IconButton(
              onClick = onSyncToCloud,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("sync_local_theme_${entity.id}"),
            ) {
              Icon(
                imageVector = Icons.Filled.CloudUpload,
                contentDescription = "Synchroniser ce thème avec Firestore",
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
          IconButton(
            onClick = onRename,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("rename_local_theme_${entity.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.Edit,
              contentDescription = "Renommer ce thème",
            )
          }
          IconButton(
            onClick = onSharePdf,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("share_pdf_local_theme_${entity.id}"),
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
              .testTag("export_pdf_local_theme_${entity.id}"),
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
              .testTag("delete_local_theme_${entity.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.DeleteOutline,
              contentDescription = "Supprimer le thème local",
            )
          }
        }
      }
    }
  }
}

@Composable
fun LocalThemesSearchAndEmptyCard(
  searchQuery: String,
  totalCount: Int,
  filteredCount: Int,
  onSearchChange: (String) -> Unit,
  onOpenCastingStudio: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    if (totalCount > 0) {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchChange,
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        placeholder = { Text("Rechercher par nom de thème, question ou juge...") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("local_themes_search_input"),
      )
    }

    if (totalCount == 0 || filteredCount == 0) {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("local_themes_empty_state"),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(22.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Bookmark,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(38.dp),
          )
          Text(
            text = if (totalCount == 0) "Aucun thème enregistré en local"
            else "Aucun thème trouvé pour « $searchQuery »",
            style = MaterialTheme.typography.titleMedium,
          )
          Text(
            text = if (totalCount == 0) {
              "Générez un thème dans l'Atelier du Sable puis appuyez sur « Sauvegarder & Nommer (Local) » pour le conserver hors ligne et l'exporter en PDF."
            } else {
              "Effacez votre recherche pour revoir tous vos thèmes enregistrés."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (totalCount == 0) {
            Button(
              onClick = onOpenCastingStudio,
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text("Faire un Tirage")
            }
          }
        }
      }
    }
  }
}

@Composable
fun ConsultLocalThemeDialog(
  entity: SavedThemeEntity,
  figuresByBinary: Map<String, GeomancyFigure>,
  onDismiss: () -> Unit,
  onSaveNotes: (String) -> Unit,
  onOpenInStudio: () -> Unit,
  onExportPdf: () -> Unit,
  onSharePdf: () -> Unit,
) {
  val codes = remember(entity.allHousesBinaryJoined) { entity.allHousesBinaryList() }
  val boardMap = remember(codes, figuresByBinary) {
    if (codes.size == 16 && figuresByBinary.size == 16) {
      codes.mapIndexedNotNull { idx, code ->
        figuresByBinary[code]?.let { (idx + 1) to it }
      }.toMap()
    } else {
      emptyMap()
    }
  }
  val dateStr = remember(entity.createdAtMillis) {
    SimpleDateFormat("dd/MM/yyyy 'à' HH:mm", Locale.FRENCH).format(Date(entity.createdAtMillis))
  }
  var structuredNotes by remember(entity.id, entity.interpretationNotes) {
    mutableStateOf(StructuredReadingNotes.parse(entity.interpretationNotes))
  }
  val formattedNotes = remember(structuredNotes) { structuredNotes.toFormattedString() }
  var inspectedHouse by remember { mutableStateOf<Int?>(null) }
  val notesChanged = formattedNotes.trim() != entity.interpretationNotes.trim()

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Column {
        Text(text = entity.title, style = MaterialTheme.typography.headlineSmall)
        Text(
          text = "Enregistré le $dateStr • Maison M${entity.questionHouse} • ${entity.harmonyScore}% • ${entity.resolvedSyncStatus().label}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary,
        )
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Question : ${entity.question}",
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = entity.verdictTitle,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        if (boardMap.size == 16) {
          HorizontalDivider()
          TakhtBoard8422(
            figuresByPosition = boardMap,
            rightToLeft = true,
            targetPosition = entity.questionHouse,
            positionPrefix = "M",
            tagPrefix = "local_consult_house",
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
          Text(
            text = entity.compactSummary,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(10.dp),
          )
        }

        HorizontalDivider()

        SpiritualNotesEditorFields(
          notes = structuredNotes,
          onNotesChange = { structuredNotes = it },
          showGeneralNotes = true,
          tagPrefix = "consult_local",
        )
        OutlinedButton(
          onClick = { onSaveNotes(formattedNotes) },
          enabled = notesChanged,
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("save_local_notes_button"),
        ) {
          Text("Enregistrer carnet & réflexions locales")
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onOpenInStudio,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("dialog_open_local_theme_studio"),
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
            .testTag("dialog_share_local_theme_pdf"),
        ) {
          Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.size(4.dp))
          Text("Partager")
        }
        IconButton(
          onClick = onExportPdf,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("dialog_export_local_theme_pdf"),
        ) {
          Icon(Icons.Filled.PictureAsPdf, contentDescription = "Enregistrer PDF", tint = MaterialTheme.colorScheme.primary)
        }
        TextButton(onClick = onDismiss) {
          Text("Fermer")
        }
      }
    },
  )
}

@Composable
fun RenameLocalThemeDialog(
  initialTitle: String,
  onDismiss: () -> Unit,
  onConfirm: (String) -> Unit,
) {
  var titleText by rememberSaveable(initialTitle) { mutableStateOf(initialTitle) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Renommer le thème") },
    text = {
      OutlinedTextField(
        value = titleText,
        onValueChange = { if (it.length <= 80) titleText = it },
        label = { Text("Nom du thème") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("rename_local_theme_input"),
      )
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(titleText) },
        enabled = titleText.isNotBlank(),
        modifier = Modifier.testTag("confirm_rename_local_theme"),
      ) {
        Text("Enregistrer")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Annuler")
      }
    },
  )
}
