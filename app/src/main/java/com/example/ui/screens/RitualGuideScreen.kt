package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.CeremonialStage
import com.example.domain.ChartRitualRecommendation
import com.example.domain.FigureRitualProfile
import com.example.domain.GeomancyChart
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyRitualCatalog
import com.example.domain.GeomanticFigure
import com.example.domain.RitualIntentCategory
import com.example.ui.audio.GeomancyTtsController
import com.example.ui.audio.TtsPlaybackState
import com.example.ui.components.ElementPill
import com.example.ui.components.GeomancyFigureGlyph
import com.example.ui.components.SpiritRealmPill
import com.example.ui.components.StandardNaturePill

@Composable
fun RitualGuideScreen(
  figures: List<GeomancyFigure>,
  rituals: List<FigureRitualProfile> = GeomancyRitualCatalog.allRituals,
  ceremonialStages: List<CeremonialStage> = GeomancyRitualCatalog.ceremonialProtocol,
  isOffline: Boolean = false,
  activeChart: GeomancyChart? = null,
  ttsController: GeomancyTtsController,
  ttsState: TtsPlaybackState,
  focusedFigureBinary: String? = null,
  onFocusedFigureConsumed: () -> Unit = {},
  onOpenFigureDetail: ((GeomancyFigure) -> Unit)? = null,
  onNotifyMessage: (String) -> Unit = {},
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedCategory by rememberSaveable { mutableStateOf<RitualIntentCategory?>(null) }
  var expandedBinary by rememberSaveable { mutableStateOf<String?>("1121") }
  var protocolExpanded by rememberSaveable { mutableStateOf(false) }

  val context = LocalContext.current
  val listState = rememberLazyListState()
  val figuresByBinary = remember(figures) { figures.associateBy { it.binaryCode } }

  val filteredRituals = remember(rituals, searchQuery, selectedCategory) {
    GeomancyRitualCatalog.searchAndFilter(searchQuery, selectedCategory, rituals)
  }

  val chartRecommendations = remember(activeChart, rituals) {
    activeChart?.let { GeomancyRitualCatalog.recommendedForChart(it, rituals) }.orEmpty()
  }

  LaunchedEffect(focusedFigureBinary, rituals, filteredRituals) {
    if (!focusedFigureBinary.isNullOrBlank()) {
      searchQuery = ""
      selectedCategory = null
      expandedBinary = focusedFigureBinary
      val idx = rituals.indexOfFirst { it.binaryCode == focusedFigureBinary }
      if (idx >= 0) {
        val headerOffset = if (chartRecommendations.isNotEmpty()) 5 else 4
        listState.animateScrollToItem((idx + headerOffset).coerceAtLeast(0))
      }
      onFocusedFigureConsumed()
    }
  }

  LazyColumn(
    state = listState,
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 14.dp)
      .testTag("ritual_guide_screen"),
    contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Surface(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(
              Brush.linearGradient(
                listOf(
                  MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                  MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                ),
              ),
            )
            .padding(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Filled.Spa,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "RITES & INVOCATIONS PROPITIATOIRES",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.Bold,
                )
              }
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
              ) {
                Text(
                  text = if (isOffline) "Hors ligne • ${rituals.size} rituels (Room)" else "${rituals.size} Rituels • Cache Room",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }
            Text(
              text = "Guide des Rituels Traditionnels",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
              text = "Retrouvez pour chaque figure son jour planétaire, les aromates (Wusulan), les offrandes propitiatoires (Saraka), le protocole d'apaisement et les invocations de bénédiction (disponibles sans connexion).",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f),
            )
          }
        }
      }
    }

    item {
      CeremonialProtocolCard(
        stages = ceremonialStages,
        expanded = protocolExpanded,
        onToggle = { protocolExpanded = !protocolExpanded },
      )
    }

    if (chartRecommendations.isNotEmpty()) {
      item {
        ActiveChartRitualCard(
          recommendations = chartRecommendations,
          onSelectRecommendation = { rec ->
            searchQuery = ""
            selectedCategory = null
            expandedBinary = rec.ritual.binaryCode
          },
        )
      }
    }

    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(
              onClick = { searchQuery = "" },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Filled.Clear, contentDescription = "Effacer la recherche")
            }
          }
        },
        placeholder = { Text("Chercher cola, lait, Youssouf, protection, jeudi...") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("rituals_search_input"),
      )
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          FilterChip(
            selected = selectedCategory == null,
            onClick = { selectedCategory = null },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("rituals_cat_all"),
            label = { Text("Tous (${rituals.size})") },
          )
        }
        items(RitualIntentCategory.entries, key = { it.name }) { cat ->
          val count = rituals.count { it.category == cat }
          FilterChip(
            selected = selectedCategory == cat,
            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("rituals_cat_${cat.name.lowercase()}"),
            label = { Text("${cat.label} ($count)") },
          )
        }
      }
    }

    if (filteredRituals.isEmpty()) {
      item {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "Aucun rituel trouvé pour « $searchQuery ».",
              style = MaterialTheme.typography.titleSmall,
            )
            OutlinedButton(
              onClick = {
                searchQuery = ""
                selectedCategory = null
              },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text("Afficher les 16 rituels")
            }
          }
        }
      }
    } else {
      items(filteredRituals, key = { it.binaryCode }) { ritual ->
        val catalogFig = figuresByBinary[ritual.binaryCode]
        val isExpanded = expandedBinary == ritual.binaryCode
        val isSpeakingHere = ttsState.isSpeaking &&
          ttsState.activeBinaryCode == ritual.binaryCode &&
          ttsState.activeLanguage == null

        FigureRitualCard(
          ritual = ritual,
          catalogFigure = catalogFig,
          expanded = isExpanded,
          isSpeaking = isSpeakingHere,
          ttsReady = ttsState.isReady,
          onToggleExpand = {
            expandedBinary = if (isExpanded) null else ritual.binaryCode
          },
          onSpeakInvocation = {
            if (isSpeakingHere) {
              ttsController.stop()
            } else {
              ttsController.speakInvocationText(
                binaryCode = ritual.binaryCode,
                spokenText = "${ritual.invocationTitle}. ${ritual.propitiatoryInvocation}",
              )
            }
          },
          onCopyInvocation = {
            val payload = "${ritual.canonicalName} — ${ritual.invocationTitle}\n" +
              "${ritual.traditionalFormula}\n\n${ritual.propitiatoryInvocation}\n\n" +
              "Saraka : ${ritual.sarakaOfferings.joinToString(" ; ")}"
            copyTextToClipboard(context, "${ritual.canonicalName} — Invocation", payload)
            onNotifyMessage("Invocation de ${ritual.canonicalName} copiée.")
          },
          onOpenFigureDetail = catalogFig?.let { fig ->
            onOpenFigureDetail?.let { cb -> { cb(fig) } }
          },
        )
      }
    }
  }
}

@Composable
private fun CeremonialProtocolCard(
  stages: List<CeremonialStage>,
  expanded: Boolean,
  onToggle: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onToggle)
      .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
      .testTag("ritual_protocol_card"),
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
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "Protocole Cérémoniel du N'Toro (${stages.size} Étapes)",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "Purification (Niyyah) • Salutation • Diagnostic M15 • Saraka & Clôture",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Icon(
          imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
          contentDescription = if (expanded) "Masquer le protocole cérémoniel" else "Afficher le protocole cérémoniel",
          tint = MaterialTheme.colorScheme.primary,
        )
      }

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier.padding(top = 4.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
          stages.forEach { stage ->
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = "${stage.order}. ${stage.title}",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = stage.traditionalLabel,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.secondary,
                )
                Text(
                  text = stage.summary,
                  style = MaterialTheme.typography.bodySmall,
                )
                stage.keyGestures.forEach { gesture ->
                  Text(
                    text = "• $gesture",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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

@Composable
private fun ActiveChartRitualCard(
  recommendations: List<ChartRitualRecommendation>,
  onSelectRecommendation: (ChartRitualRecommendation) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.36f),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
      .testTag("ritual_active_chart_card"),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.AutoAwesome,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = "Rituels conseillés pour votre tirage en cours",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
      }
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(recommendations, key = { it.ritual.binaryCode }) { rec ->
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .clickable { onSelectRecommendation(rec) }
              .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              GeomancyFigureGlyph(rows = rec.figure.rows, width = 22.dp, height = 32.dp)
              Column {
                Text(
                  text = rec.houseRoleLabel,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.secondary,
                )
                Text(
                  text = rec.figure.traditionalName,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FigureRitualCard(
  ritual: FigureRitualProfile,
  catalogFigure: GeomancyFigure?,
  expanded: Boolean,
  isSpeaking: Boolean,
  ttsReady: Boolean,
  onToggleExpand: () -> Unit,
  onSpeakInvocation: () -> Unit,
  onCopyInvocation: () -> Unit,
  onOpenFigureDetail: (() -> Unit)?,
) {
  val stdFig = remember(ritual.binaryCode) { GeomanticFigure.fromBinaryCode(ritual.binaryCode) }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onToggleExpand)
      .border(
        width = if (expanded) 1.5.dp else 1.dp,
        color = if (expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
        shape = RoundedCornerShape(18.dp),
      )
      .testTag("ritual_card_${ritual.binaryCode}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(width = 48.dp, height = 62.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
          contentAlignment = Alignment.Center,
        ) {
          GeomancyFigureGlyph(rows = stdFig.rows, width = 28.dp, height = 44.dp)
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Text(
            text = "${ritual.figureId}. ${ritual.canonicalName} • ${ritual.category.label}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = ritual.ritualTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = ritual.sacredDayAndHour,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            ElementPill(catalogFigure?.element ?: stdFig.element)
            StandardNaturePill(stdFig.nature)
            SpiritRealmPill(stdFig.spiritRealm)
          }
        }

        Icon(
          imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
          contentDescription = if (expanded) "Réduire le rituel" else "Déplier le rituel",
          tint = MaterialTheme.colorScheme.primary,
        )
      }

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier.padding(top = 2.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(11.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              RitualMetaRow(
                icon = Icons.Filled.Schedule,
                label = "Moment propice",
                value = ritual.sacredDayAndHour,
              )
              RitualMetaRow(
                icon = Icons.Filled.LocalFireDepartment,
                label = "Orientation & Couleur",
                value = ritual.ritualDirectionAndColor,
              )
              RitualMetaRow(
                icon = Icons.Filled.Spa,
                label = "Aromates (Wusulan)",
                value = ritual.aromaticsAndElements,
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Filled.VolunteerActivism,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "Offrandes Propitiatoires (Saraka)",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.secondary,
                  fontWeight = FontWeight.Bold,
                )
              }
              ritual.sarakaOfferings.forEach { item ->
                Text(
                  text = "• $item",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "Déroulement traditionnel",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            ritual.ritualSteps.forEachIndexed { idx, step ->
              Text(
                text = "${idx + 1}. $step",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.48f), RoundedCornerShape(14.dp)),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = ritual.invocationTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = ritual.traditionalFormula,
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Medium,
              )
              Text(
                text = "« ${ritual.propitiatoryInvocation} »",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = onSpeakInvocation,
                  enabled = ttsReady,
                  modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("ritual_speak_${ritual.binaryCode}"),
                ) {
                  Icon(
                    imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                  )
                  Spacer(modifier = Modifier.size(6.dp))
                  Text(if (isSpeaking) "Arrêter" else "Écouter")
                }
                OutlinedButton(
                  onClick = onCopyInvocation,
                  modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("ritual_copy_${ritual.binaryCode}"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                  )
                  Spacer(modifier = Modifier.size(6.dp))
                  Text("Copier")
                }
              }
            }
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "Sagesse & Précaution : ${ritual.cautionAndWisdom}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          if (onOpenFigureDetail != null) {
            OutlinedButton(
              onClick = onOpenFigureDetail,
              modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("ritual_open_detail_${ritual.binaryCode}"),
            ) {
              Text("Voir la fiche complète de ${ritual.canonicalName}")
            }
          }
        }
      }
    }
  }
}

@Composable
private fun RitualMetaRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  value: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.secondary,
      modifier = Modifier
        .padding(top = 2.dp)
        .size(15.dp),
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

private fun copyTextToClipboard(
  context: Context,
  label: String,
  text: String,
) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
  clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}
