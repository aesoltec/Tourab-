package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.components.CloudReadingConsultDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.SavedThemeEntity
import com.example.data.remote.SavedReadingDoc
import com.example.data.remote.UserProgressDoc
import com.example.domain.AcademicRank
import com.example.domain.GeomancyFigure
import com.example.ui.UiState
import com.example.ui.theme.DefavorableColor
import com.example.ui.theme.FavorableColor
import com.example.ui.theme.MixteColor
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun JournalScreen(
  progressState: UiState<UserProgressDoc>,
  readingsState: UiState<List<SavedReadingDoc>>,
  localThemes: List<SavedThemeEntity>,
  figuresByBinary: Map<String, GeomancyFigure>,
  onOpenReading: (SavedReadingDoc) -> Unit,
  onUpdateReadingNotes: (readingId: String, title: String, question: String, notes: String) -> Unit,
  onExportCloudReadingPdf: (SavedReadingDoc) -> Unit,
  onShareCloudReadingPdf: (SavedReadingDoc) -> Unit,
  onDeleteReading: (String) -> Unit,
  onOpenLocalTheme: (SavedThemeEntity) -> Unit,
  onRenameLocalTheme: (Long, String) -> Unit,
  onUpdateLocalThemeNotes: (Long, String) -> Unit,
  onDeleteLocalTheme: (Long) -> Unit,
  onExportLocalThemePdf: (SavedThemeEntity) -> Unit,
  onShareLocalThemePdf: (SavedThemeEntity) -> Unit,
  onOpenCastingStudio: () -> Unit,
  onSignOut: () -> Unit,
) {
  val progress = (progressState as? UiState.Success)?.data
  val rank = AcademicRank.fromIndex((progress?.currentRankIndex ?: 0L).toInt())

  var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
  var localSearchQuery by rememberSaveable { mutableStateOf("") }
  var consultedEntity by remember { mutableStateOf<SavedThemeEntity?>(null) }
  var consultedReading by remember { mutableStateOf<SavedReadingDoc?>(null) }
  var renamingEntity by remember { mutableStateOf<SavedThemeEntity?>(null) }

  val filteredLocalThemes = remember(localThemes, localSearchQuery) {
    val q = localSearchQuery.trim()
    if (q.isEmpty()) localThemes
    else localThemes.filter {
      it.title.contains(q, ignoreCase = true) ||
        it.question.contains(q, ignoreCase = true) ||
        it.judgeName.contains(q, ignoreCase = true) ||
        it.verdictTitle.contains(q, ignoreCase = true) ||
        it.interpretationNotes.contains(q, ignoreCase = true)
    }
  }

  Column(modifier = Modifier.fillMaxSize()) {
    TabRow(selectedTabIndex = selectedSubTab) {
      Tab(
        selected = selectedSubTab == 0,
        onClick = { selectedSubTab = 0 },
        modifier = Modifier.testTag("journal_tab_local"),
        text = { Text("Thèmes Locaux (${localThemes.size})") },
      )
      Tab(
        selected = selectedSubTab == 1,
        onClick = { selectedSubTab = 1 },
        modifier = Modifier.testTag("journal_tab_cloud"),
        text = { Text("Journal Cloud") },
      )
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
      contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              modifier = Modifier.weight(1f),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Filled.WorkspacePremium,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(36.dp),
              )
              Column {
                Text(
                  text = progress?.displayName?.ifBlank { "Apprenti" } ?: "Apprenti",
                  style = MaterialTheme.typography.titleLarge,
                )
                Text(
                  text = "${rank.title} • ${rank.badgeLabel}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = "${progress?.xp ?: 0} XP • ${progress?.passedQuizRanks?.size ?: 0}/7 examens validés",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            IconButton(
              onClick = onSignOut,
              modifier = Modifier.testTag("sign_out_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = "Se déconnecter",
              )
            }
          }
        }
      }

      if (selectedSubTab == 0) {
        item {
          Text(
            text = "Archives Locales (Base Room)",
            style = MaterialTheme.typography.titleLarge,
          )
        }

        item {
          LocalThemesSearchAndEmptyCard(
            searchQuery = localSearchQuery,
            totalCount = localThemes.size,
            filteredCount = filteredLocalThemes.size,
            onSearchChange = { localSearchQuery = it },
            onOpenCastingStudio = onOpenCastingStudio,
          )
        }

        items(filteredLocalThemes, key = { it.id }) { entity ->
          LocalSavedThemeCard(
            entity = entity,
            figuresByBinary = figuresByBinary,
            onConsult = { consultedEntity = entity },
            onRename = { renamingEntity = entity },
            onExportPdf = { onExportLocalThemePdf(entity) },
            onSharePdf = { onShareLocalThemePdf(entity) },
            onDelete = { onDeleteLocalTheme(entity.id) },
          )
        }
      } else {
        item {
          Text(
            text = "Journal de vos Tirages Cloud",
            style = MaterialTheme.typography.titleLarge,
          )
        }

        when (readingsState) {
          is UiState.Loading -> {
            item {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(32.dp),
                contentAlignment = Alignment.Center,
              ) {
                CircularProgressIndicator()
              }
            }
          }

          is UiState.Error -> {
            item {
              Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = readingsState.message,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.padding(16.dp),
                )
              }
            }
          }

          is UiState.Success -> {
            if (readingsState.data.isEmpty()) {
              item {
                Card(
                  shape = RoundedCornerShape(18.dp),
                  colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                  ),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Bookmark,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.secondary,
                      modifier = Modifier.size(40.dp),
                    )
                    Text(
                      text = "Aucun tirage sauvegardé",
                      style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                      text = "Réalisez votre premier thème dans l'Atelier du Sable puis enregistrez-le pour suivre son évolution.",
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(onClick = onOpenCastingStudio) {
                      Text("Faire un Tirage")
                    }
                  }
                }
              }
            } else {
              items(readingsState.data, key = { it.id }) { reading ->
                SavedReadingCard(
                  reading = reading,
                  onConsult = { consultedReading = reading },
                  onOpen = { onOpenReading(reading) },
                  onSharePdf = { onShareCloudReadingPdf(reading) },
                  onExportPdf = { onExportCloudReadingPdf(reading) },
                  onDelete = { onDeleteReading(reading.id) },
                )
              }
            }
          }
        }
      }
    }
  }

  val activeConsult = consultedEntity?.let { current ->
    localThemes.firstOrNull { it.id == current.id } ?: current
  }
  if (activeConsult != null) {
    ConsultLocalThemeDialog(
      entity = activeConsult,
      figuresByBinary = figuresByBinary,
      onDismiss = { consultedEntity = null },
      onSaveNotes = { updatedNotes ->
        onUpdateLocalThemeNotes(activeConsult.id, updatedNotes)
      },
      onOpenInStudio = {
        consultedEntity = null
        onOpenLocalTheme(activeConsult)
      },
      onExportPdf = { onExportLocalThemePdf(activeConsult) },
      onSharePdf = { onShareLocalThemePdf(activeConsult) },
    )
  }

  val activeCloudConsult = consultedReading?.let { current ->
    (readingsState as? UiState.Success)?.data?.firstOrNull { it.id == current.id } ?: current
  }
  if (activeCloudConsult != null) {
    CloudReadingConsultDialog(
      reading = activeCloudConsult,
      figuresByBinary = figuresByBinary,
      onDismiss = { consultedReading = null },
      onSaveNotes = { newTitle, newNotes ->
        onUpdateReadingNotes(
          activeCloudConsult.id,
          newTitle,
          activeCloudConsult.question,
          newNotes,
        )
      },
      onOpenInStudio = {
        consultedReading = null
        onOpenReading(activeCloudConsult)
      },
      onExportPdf = { onExportCloudReadingPdf(activeCloudConsult) },
      onSharePdf = { onShareCloudReadingPdf(activeCloudConsult) },
    )
  }

  val activeRename = renamingEntity
  if (activeRename != null) {
    RenameLocalThemeDialog(
      initialTitle = activeRename.title,
      onDismiss = { renamingEntity = null },
      onConfirm = { newTitle ->
        onRenameLocalTheme(activeRename.id, newTitle)
        renamingEntity = null
      },
    )
  }
}

@Composable
private fun SavedReadingCard(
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
  val formattedDate = reading.createdAt?.toDate()?.let { date ->
    SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.FRENCH).format(date)
  } ?: "À l'instant"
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
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Notes : ${reading.interpretationNotes}",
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
