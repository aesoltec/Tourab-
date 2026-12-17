package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PersonalNoteCategory
import com.example.data.local.PersonalNoteEntity
import com.example.data.local.SavedThemeEntity
import com.example.data.remote.SavedReadingDoc
import com.example.data.remote.UserProgressDoc
import com.example.domain.AcademicRank
import com.example.domain.GeomancyChart
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyHouse
import com.example.ui.OfflineCacheStatus
import com.example.ui.UiState
import com.example.ui.components.CloudReadingConsultDialog
import com.example.ui.components.SavedReadingCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object JournalTabIndex {
  const val LOCAL = 0
  const val CLOUD = 1
  const val NOTES = 2
  const val STATS = 3
  const val SYNASTRY = 4
}

@Composable
fun JournalScreen(
  progressState: UiState<UserProgressDoc>,
  readingsState: UiState<List<SavedReadingDoc>>,
  localThemes: List<SavedThemeEntity>,
  personalNotes: List<PersonalNoteEntity> = emptyList(),
  figures: List<GeomancyFigure>,
  houses: List<GeomancyHouse>,
  figuresByBinary: Map<String, GeomancyFigure>,
  offlineCacheStatus: OfflineCacheStatus = OfflineCacheStatus(),
  activeChart: GeomancyChart? = null,
  activeThemeName: String = "",
  requestedSubTab: Int = 0,
  onSubTabConsumed: () -> Unit = {},
  onOpenReading: (SavedReadingDoc) -> Unit,
  onUpdateReadingNotes: (readingId: String, title: String, question: String, notes: String) -> Unit,
  onExportCloudReadingPdf: (SavedReadingDoc) -> Unit,
  onShareCloudReadingPdf: (SavedReadingDoc) -> Unit,
  onDeleteReading: (String) -> Unit,
  onOpenLocalTheme: (SavedThemeEntity) -> Unit,
  onRenameLocalTheme: (Long, String) -> Unit,
  onUpdateLocalThemeNotes: (Long, String) -> Unit,
  onSyncLocalTheme: (Long) -> Unit = {},
  onSyncAllToCloud: () -> Unit = {},
  onDeleteLocalTheme: (Long) -> Unit,
  onExportLocalThemePdf: (SavedThemeEntity) -> Unit,
  onShareLocalThemePdf: (SavedThemeEntity) -> Unit,
  onSavePersonalNote: (
    existingId: String?,
    title: String,
    content: String,
    category: PersonalNoteCategory,
    linkedFigureBinary: String,
    linkedReadingTitle: String,
    pinned: Boolean,
  ) -> Unit = { _, _, _, _, _, _, _ -> },
  onTogglePersonalNotePin: (String) -> Unit = {},
  onDeletePersonalNote: (String) -> Unit = {},
  onOpenCastingStudio: () -> Unit,
  onRequestSignIn: () -> Unit = {},
  onSignOut: () -> Unit,
) {
  val progress = (progressState as? UiState.Success)?.data
  val rank = AcademicRank.fromIndex((progress?.currentRankIndex ?: 0L).toInt())

  var selectedSubTab by rememberSaveable { mutableIntStateOf(requestedSubTab.coerceIn(0, 4)) }
  LaunchedEffect(requestedSubTab) {
    if (requestedSubTab != 0) {
      selectedSubTab = requestedSubTab.coerceIn(0, 4)
      onSubTabConsumed()
    }
  }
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
    ScrollableTabRow(
      selectedTabIndex = selectedSubTab,
      edgePadding = 12.dp,
    ) {
      Tab(
        selected = selectedSubTab == JournalTabIndex.LOCAL,
        onClick = { selectedSubTab = JournalTabIndex.LOCAL },
        modifier = Modifier.testTag("journal_tab_local"),
        text = { Text("Locaux (${localThemes.size})", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
      )
      Tab(
        selected = selectedSubTab == JournalTabIndex.CLOUD,
        onClick = { selectedSubTab = JournalTabIndex.CLOUD },
        modifier = Modifier.testTag("journal_tab_cloud"),
        text = { Text("Cloud", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
      )
      Tab(
        selected = selectedSubTab == JournalTabIndex.NOTES,
        onClick = { selectedSubTab = JournalTabIndex.NOTES },
        modifier = Modifier.testTag("journal_tab_notes"),
        text = { Text("Notes (${personalNotes.size})", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
      )
      Tab(
        selected = selectedSubTab == JournalTabIndex.STATS,
        onClick = { selectedSubTab = JournalTabIndex.STATS },
        modifier = Modifier.testTag("journal_tab_stats"),
        text = { Text("Stats", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
      )
      Tab(
        selected = selectedSubTab == JournalTabIndex.SYNASTRY,
        onClick = { selectedSubTab = JournalTabIndex.SYNASTRY },
        modifier = Modifier.testTag("journal_tab_synastry"),
        text = { Text("Synastrie", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
      )
    }

    when (selectedSubTab) {
      JournalTabIndex.NOTES -> PersonalNotesTab(
        notes = personalNotes,
        figures = figures,
        figuresByBinary = figuresByBinary,
        localThemes = localThemes,
        cloudReadings = (readingsState as? UiState.Success)?.data.orEmpty(),
        offlineCacheStatus = offlineCacheStatus,
        onSaveNote = onSavePersonalNote,
        onTogglePin = onTogglePersonalNotePin,
        onDeleteNote = onDeletePersonalNote,
        onSyncAllToCloud = onSyncAllToCloud,
        onRequestSignIn = onRequestSignIn,
      )
      JournalTabIndex.STATS -> StatisticsScreen(
        localThemes = localThemes,
        cloudReadings = (readingsState as? UiState.Success)?.data.orEmpty(),
        figuresByBinary = figuresByBinary,
        onOpenCastingStudio = onOpenCastingStudio,
      )
      JournalTabIndex.SYNASTRY -> SynastryScreen(
        figures = figures,
        houses = houses,
        activeChart = activeChart,
        activeThemeName = activeThemeName,
        localThemes = localThemes,
        cloudReadings = (readingsState as? UiState.Success)?.data.orEmpty(),
      )
      else -> LazyColumn(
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
                  tint = MaterialTheme.colorScheme.primary,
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
                onClick = if (offlineCacheStatus.isOfflineGuestSession) onRequestSignIn else onSignOut,
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("sign_out_button"),
              ) {
                Icon(
                  imageVector = if (offlineCacheStatus.isOfflineGuestSession) {
                    Icons.AutoMirrored.Filled.Login
                  } else {
                    Icons.AutoMirrored.Filled.Logout
                  },
                  contentDescription = if (offlineCacheStatus.isOfflineGuestSession) {
                    "Se connecter avec Google"
                  } else {
                    "Se déconnecter"
                  },
                )
              }
            }
          }
        }

        item {
          OfflineCacheStatusCard(
            status = offlineCacheStatus,
            onRequestSignIn = onRequestSignIn,
            onSyncAllToCloud = onSyncAllToCloud,
          )
        }

        if (selectedSubTab == JournalTabIndex.LOCAL) {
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
              onSyncToCloud = { onSyncLocalTheme(entity.id) },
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

          if (offlineCacheStatus.isOfflineGuestSession) {
            item {
              Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                  containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("journal_offline_guest_card"),
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = "Session hors ligne active",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text = "Vos tirages locaux Room, les 16 figures et le guide des rituels fonctionnent sans connexion. Connectez-vous avec Google pour consulter ou synchroniser vos tirages Cloud.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Button(
                    onClick = onRequestSignIn,
                    modifier = Modifier
                      .fillMaxWidth()
                      .minimumInteractiveComponentSize()
                      .testTag("journal_request_signin_button"),
                  ) {
                    Text("Se connecter avec Google")
                  }
                }
              }
            }
          } else {
            if (offlineCacheStatus.isServingCloudFromCache) {
              item {
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("journal_cloud_cached_banner"),
                ) {
                  Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Filled.CloudOff,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    Text(
                      text = "Connexion absente : vos tirages Cloud synchronisés sont affichés depuis le cache local Room.",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                  }
                }
              }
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
                      Button(
                        onClick = onOpenCastingStudio,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                      ) {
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
private fun OfflineCacheStatusCard(
  status: OfflineCacheStatus,
  onRequestSignIn: () -> Unit,
  onSyncAllToCloud: () -> Unit,
) {
  val isOfflineMode = !status.isOnline || status.isOfflineGuestSession
  val lastSyncFormatted = remember(status.lastCloudSyncMillis) {
    status.lastCloudSyncMillis?.let {
      SimpleDateFormat("HH:mm", Locale.FRENCH).format(Date(it))
    }
  }
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
    modifier = Modifier
      .fillMaxWidth()
      .border(
        1.dp,
        if (isOfflineMode) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
        RoundedCornerShape(16.dp),
      )
      .testTag("journal_offline_cache_status_card"),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = if (isOfflineMode) Icons.Filled.CloudOff else Icons.Filled.CloudDone,
            contentDescription = null,
            tint = if (isOfflineMode) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = when {
              status.isOfflineGuestSession -> "Cache Room • Mode Hors Ligne"
              !status.isOnline -> "Hors ligne • Cache Room Actif"
              status.isSyncing -> "Synchronisation Firestore..."
              else -> "En ligne • Synchronisé Firestore"
            },
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Icon(
          imageVector = Icons.Filled.Storage,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(16.dp),
        )
      }
      Text(
        text = "${status.cachedFiguresCount} figures • ${status.cachedRitualsCount} rituels • ${status.localThemesCount} locaux (${status.syncedThemesCount} synchro) • ${status.personalNotesCount} notes • ${status.cachedCloudThemesCount} Cloud",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (status.pendingSyncCount > 0 || lastSyncFormatted != null) {
        val syncSummary = buildString {
          if (status.pendingSyncCount > 0) {
            append("${status.pendingSyncCount} élément(s) en attente de synchro")
          }
          if (lastSyncFormatted != null) {
            if (isNotEmpty()) append(" • ")
            append("Dernière synchro : $lastSyncFormatted")
          }
        }
        Text(
          text = syncSummary,
          style = MaterialTheme.typography.labelSmall,
          color = if (status.pendingSyncCount > 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
        )
      }
      if (status.isOfflineGuestSession) {
        OutlinedButton(
          onClick = onRequestSignIn,
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("cache_card_signin_button"),
        ) {
          Spacer(modifier = Modifier.size(2.dp))
          Text("Connecter un compte Google")
        }
      } else {
        OutlinedButton(
          onClick = onSyncAllToCloud,
          enabled = status.isOnline && !status.isSyncing,
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("sync_all_cloud_button"),
        ) {
          if (status.isSyncing) {
            CircularProgressIndicator(
              modifier = Modifier.size(16.dp),
              strokeWidth = 2.dp,
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text("Synchronisation en cours...")
          } else {
            Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text("Synchroniser tout (Firestore)")
          }
        }
      }
    }
  }
}
