package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.example.data.local.PersonalNoteCategory
import com.example.data.local.PersonalNoteEntity
import com.example.data.local.SavedThemeEntity
import com.example.data.local.ThemeSyncStatus
import com.example.data.remote.SavedReadingDoc
import com.example.domain.GeomancyFigure
import com.example.ui.OfflineCacheStatus
import com.example.ui.components.GeomancyFigureGlyph
import com.example.ui.theme.FavorableColor
import com.example.ui.theme.MixteColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PersonalNotesTab(
  notes: List<PersonalNoteEntity>,
  figures: List<GeomancyFigure>,
  figuresByBinary: Map<String, GeomancyFigure>,
  localThemes: List<SavedThemeEntity>,
  cloudReadings: List<SavedReadingDoc>,
  offlineCacheStatus: OfflineCacheStatus,
  onSaveNote: (
    existingId: String?,
    title: String,
    content: String,
    category: PersonalNoteCategory,
    linkedFigureBinary: String,
    linkedReadingTitle: String,
    pinned: Boolean,
  ) -> Unit,
  onTogglePin: (String) -> Unit,
  onDeleteNote: (String) -> Unit,
  onSyncAllToCloud: () -> Unit,
  onRequestSignIn: () -> Unit,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedCategoryName by rememberSaveable { mutableStateOf<String?>(null) }
  var showEditorDialog by remember { mutableStateOf(false) }
  var editingNote by remember { mutableStateOf<PersonalNoteEntity?>(null) }
  var pendingDeleteNote by remember { mutableStateOf<PersonalNoteEntity?>(null) }

  val selectedCategory = selectedCategoryName?.let { name ->
    PersonalNoteCategory.entries.firstOrNull { it.name == name }
  }

  val filteredNotes = remember(notes, searchQuery, selectedCategory) {
    val q = searchQuery.trim()
    notes.filter { note ->
      val categoryOk = selectedCategory == null || note.resolvedCategory() == selectedCategory
      val searchOk = q.isEmpty() ||
        note.title.contains(q, ignoreCase = true) ||
        note.content.contains(q, ignoreCase = true) ||
        note.linkedReadingTitle.contains(q, ignoreCase = true) ||
        (figuresByBinary[note.linkedFigureBinary]?.traditionalName?.contains(q, ignoreCase = true) == true)
      categoryOk && searchOk
    }
  }

  val readingTitleSuggestions = remember(localThemes, cloudReadings) {
    (localThemes.map { it.title } + cloudReadings.map { it.title.ifBlank { it.question } })
      .map { it.trim() }
      .filter { it.isNotBlank() }
      .distinct()
      .take(6)
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(20.dp)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Carnet Personnel & Sync",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = if (offlineCacheStatus.isOfflineGuestSession) {
                  "Notes conservées localement dans Room. Connectez-vous pour synchroniser sur vos appareils."
                } else if (!offlineCacheStatus.isOnline) {
                  "Mode hors ligne : vos ajouts et éditions seront synchronisés automatiquement dès reconnexion."
                } else {
                  "Vos réflexions spirituelles sont synchronisées en temps réel via Firebase Firestore."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Icon(
              imageVector = Icons.Filled.EditNote,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(34.dp),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = {
                editingNote = null
                showEditorDialog = true
              },
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("add_personal_note_button"),
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Nouvelle note", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            if (offlineCacheStatus.isOfflineGuestSession) {
              OutlinedButton(
                onClick = onRequestSignIn,
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("notes_signin_button"),
              ) {
                Text("Google Sync", maxLines = 1)
              }
            } else {
              OutlinedButton(
                onClick = onSyncAllToCloud,
                enabled = offlineCacheStatus.isOnline && !offlineCacheStatus.isSyncing,
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("notes_sync_all_button"),
              ) {
                if (offlineCacheStatus.isSyncing) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                  )
                } else {
                  Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text("Sync", maxLines = 1)
              }
            }
          }
        }
      }
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (notes.isNotEmpty()) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Rechercher une note, figure ou tirage lié...") },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("personal_notes_search_input"),
          )
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = selectedCategory == null,
            onClick = { selectedCategoryName = null },
            label = { Text("Toutes (${notes.size})") },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("notes_filter_all"),
          )
          PersonalNoteCategory.entries.forEach { cat ->
            val count = notes.count { it.resolvedCategory() == cat }
            FilterChip(
              selected = selectedCategory == cat,
              onClick = {
                selectedCategoryName = if (selectedCategory == cat) null else cat.name
              },
              label = { Text("${cat.label} ($count)") },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("notes_filter_${cat.name.lowercase()}"),
            )
          }
        }
      }
    }

    if (filteredNotes.isEmpty()) {
      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("personal_notes_empty_state"),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.EditNote,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(40.dp),
            )
            Text(
              text = if (notes.isEmpty()) {
                "Aucune note personnelle enregistrée"
              } else {
                "Aucune note ne correspond à ce filtre"
              },
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = if (notes.isEmpty()) {
                "Consignez vos rêves, offrandes Saraka, observations de maisons et prières pour les retrouver sur tous vos appareils."
              } else {
                "Modifiez la recherche ou le filtre de catégorie pour revoir vos notes."
              },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (notes.isEmpty()) {
              Button(
                onClick = {
                  editingNote = null
                  showEditorDialog = true
                },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Text("Créer ma première note")
              }
            }
          }
        }
      }
    } else {
      items(filteredNotes, key = { it.localId }) { note ->
        PersonalNoteCard(
          note = note,
          linkedFigure = figuresByBinary[note.linkedFigureBinary],
          onEdit = {
            editingNote = note
            showEditorDialog = true
          },
          onTogglePin = { onTogglePin(note.localId) },
          onDelete = { pendingDeleteNote = note },
        )
      }
    }
  }

  if (showEditorDialog) {
    PersonalNoteEditorDialog(
      initialNote = editingNote,
      figures = figures,
      readingTitleSuggestions = readingTitleSuggestions,
      onDismiss = {
        showEditorDialog = false
        editingNote = null
      },
      onSave = { title, content, category, linkedBinary, linkedReading, pinned ->
        onSaveNote(
          editingNote?.localId,
          title,
          content,
          category,
          linkedBinary,
          linkedReading,
          pinned,
        )
        showEditorDialog = false
        editingNote = null
      },
    )
  }

  val deleteCandidate = pendingDeleteNote
  if (deleteCandidate != null) {
    AlertDialog(
      onDismissRequest = { pendingDeleteNote = null },
      title = { Text("Supprimer cette note ?") },
      text = {
        Text("La note « ${deleteCandidate.title} » sera retirée de cet appareil et de votre espace Firestore synchronisé.")
      },
      confirmButton = {
        Button(
          onClick = {
            onDeleteNote(deleteCandidate.localId)
            pendingDeleteNote = null
          },
          modifier = Modifier.testTag("confirm_delete_personal_note"),
        ) {
          Text("Supprimer")
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingDeleteNote = null }) {
          Text("Annuler")
        }
      },
    )
  }
}

@Composable
private fun PersonalNoteCard(
  note: PersonalNoteEntity,
  linkedFigure: GeomancyFigure?,
  onEdit: () -> Unit,
  onTogglePin: () -> Unit,
  onDelete: () -> Unit,
) {
  val syncStatus = note.resolvedSyncStatus()
  val category = note.resolvedCategory()
  val dateLabel = remember(note.updatedAtMillis) {
    SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.FRENCH).format(Date(note.updatedAtMillis))
  }
  val (syncIcon, syncColor, syncLabel) = when (syncStatus) {
    ThemeSyncStatus.SYNCED -> Triple(Icons.Filled.CloudDone, FavorableColor, "Synchronisée")
    ThemeSyncStatus.PENDING_SYNC -> Triple(Icons.Filled.CloudQueue, MixteColor, "En attente")
    ThemeSyncStatus.LOCAL_ONLY -> Triple(Icons.Filled.Storage, MaterialTheme.colorScheme.secondary, "Local")
  }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onEdit)
      .border(
        width = if (note.pinned) 1.4.dp else 1.dp,
        color = if (note.pinned) {
          MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        } else {
          MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        },
        shape = RoundedCornerShape(18.dp),
      )
      .testTag("personal_note_card_${note.localId}"),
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
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = category.label,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
          Text(
            text = dateLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Surface(
          color = syncColor.copy(alpha = 0.14f),
          shape = RoundedCornerShape(8.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = syncIcon,
              contentDescription = syncLabel,
              tint = syncColor,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = syncLabel,
              style = MaterialTheme.typography.labelSmall,
              color = syncColor,
            )
          }
        }
      }

      Text(
        text = note.title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )

      if (note.content.isNotBlank()) {
        Text(
          text = note.content,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 5,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (linkedFigure != null || note.linkedReadingTitle.isNotBlank()) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (linkedFigure != null) {
              GeomancyFigureGlyph(rows = linkedFigure.rows, width = 12.dp, height = 20.dp)
            }
            val metaText = buildString {
              if (linkedFigure != null) {
                append(linkedFigure.traditionalName)
                if (note.linkedReadingTitle.isNotBlank()) append(" • ")
              }
              if (note.linkedReadingTitle.isNotBlank()) {
                append("Tirage : ${note.linkedReadingTitle}")
              }
            }
            Text(
              text = metaText,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onTogglePin,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("pin_personal_note_${note.localId}"),
        ) {
          Icon(
            imageVector = if (note.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
            contentDescription = if (note.pinned) "Désépingler la note" else "Épingler la note",
            tint = if (note.pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = onEdit,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("edit_personal_note_${note.localId}"),
        ) {
          Icon(
            imageVector = Icons.Filled.Edit,
            contentDescription = "Modifier la note",
          )
        }
        IconButton(
          onClick = onDelete,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("delete_personal_note_${note.localId}"),
        ) {
          Icon(
            imageVector = Icons.Filled.DeleteOutline,
            contentDescription = "Supprimer la note",
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersonalNoteEditorDialog(
  initialNote: PersonalNoteEntity?,
  figures: List<GeomancyFigure>,
  readingTitleSuggestions: List<String>,
  onDismiss: () -> Unit,
  onSave: (
    title: String,
    content: String,
    category: PersonalNoteCategory,
    linkedFigureBinary: String,
    linkedReadingTitle: String,
    pinned: Boolean,
  ) -> Unit,
) {
  var title by rememberSaveable(initialNote?.localId) {
    mutableStateOf(initialNote?.title ?: "")
  }
  var content by rememberSaveable(initialNote?.localId) {
    mutableStateOf(initialNote?.content ?: "")
  }
  var categoryName by rememberSaveable(initialNote?.localId) {
    mutableStateOf(initialNote?.category ?: PersonalNoteCategory.SPIRITUEL.name)
  }
  var linkedFigureBinary by rememberSaveable(initialNote?.localId) {
    mutableStateOf(initialNote?.linkedFigureBinary ?: "")
  }
  var linkedReadingTitle by rememberSaveable(initialNote?.localId) {
    mutableStateOf(initialNote?.linkedReadingTitle ?: "")
  }
  var pinned by rememberSaveable(initialNote?.localId) {
    mutableStateOf(initialNote?.pinned ?: false)
  }
  val selectedCategory = PersonalNoteCategory.fromName(categoryName)

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (initialNote == null) "Nouvelle note personnelle" else "Modifier la note",
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = title,
          onValueChange = { if (it.length <= 120) title = it },
          label = { Text("Titre de la note") },
          placeholder = { Text("Ex. Interprétation rêve du vendredi, Saraka...") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("personal_note_title_input"),
        )

        OutlinedTextField(
          value = content,
          onValueChange = { if (it.length <= 5000) content = it },
          label = { Text("Réflexions spirituelles & contexte") },
          placeholder = { Text("Consignez vos observations, ressentis, signes ou suites constatées...") },
          minLines = 3,
          maxLines = 6,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("personal_note_content_input"),
        )

        Text(
          text = "Catégorie",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          PersonalNoteCategory.entries.forEach { cat ->
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { categoryName = cat.name },
              label = { Text(cat.label) },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("note_editor_category_${cat.name.lowercase()}"),
            )
          }
        }

        HorizontalDivider()

        Text(
          text = "Associer une figure (optionnel)",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          FilterChip(
            selected = linkedFigureBinary.isEmpty(),
            onClick = { linkedFigureBinary = "" },
            label = { Text("Aucune") },
            modifier = Modifier.minimumInteractiveComponentSize(),
          )
          figures.forEach { fig ->
            FilterChip(
              selected = linkedFigureBinary == fig.binaryCode,
              onClick = {
                linkedFigureBinary = if (linkedFigureBinary == fig.binaryCode) "" else fig.binaryCode
              },
              leadingIcon = {
                GeomancyFigureGlyph(rows = fig.rows, width = 10.dp, height = 16.dp)
              },
              label = { Text(fig.traditionalName, maxLines = 1) },
              modifier = Modifier.minimumInteractiveComponentSize(),
            )
          }
        }

        OutlinedTextField(
          value = linkedReadingTitle,
          onValueChange = { if (it.length <= 100) linkedReadingTitle = it },
          label = { Text("Tirage associé (optionnel)") },
          placeholder = { Text("Nom d'un tirage sauvegardé") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("personal_note_linked_reading_input"),
        )
        if (readingTitleSuggestions.isNotEmpty()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            readingTitleSuggestions.forEach { suggestion ->
              FilterChip(
                selected = linkedReadingTitle == suggestion,
                onClick = {
                  linkedReadingTitle = if (linkedReadingTitle == suggestion) "" else suggestion
                },
                label = { Text(suggestion, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              )
            }
          }
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { pinned = !pinned },
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Épingler en haut du carnet",
            style = MaterialTheme.typography.bodyMedium,
          )
          Switch(
            checked = pinned,
            onCheckedChange = { pinned = it },
            modifier = Modifier.testTag("personal_note_pinned_switch"),
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            title,
            content,
            selectedCategory,
            linkedFigureBinary,
            linkedReadingTitle,
            pinned,
          )
        },
        enabled = title.isNotBlank() || content.isNotBlank(),
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("save_personal_note_button"),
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
