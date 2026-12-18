package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.GeomancyFigure
import com.example.domain.GeomancyGlossary
import com.example.domain.GlossaryCategory
import com.example.ui.audio.GeomancyTtsController
import com.example.ui.audio.TtsPlaybackState
import com.example.ui.components.GlossaryFlashcardView
import com.example.ui.components.GlossaryTermCard

@Composable
fun GlossaryScreen(
  figuresByBinary: Map<String, GeomancyFigure>,
  ttsController: GeomancyTtsController? = null,
  ttsState: TtsPlaybackState? = null,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedCategory by rememberSaveable { mutableStateOf<GlossaryCategory?>(null) }
  var expandedTermId by rememberSaveable { mutableStateOf<String?>("tars") }
  var flashcardMode by rememberSaveable { mutableStateOf(false) }
  var flashcardIndex by rememberSaveable { mutableIntStateOf(0) }
  var flashcardRevealed by rememberSaveable { mutableStateOf(false) }
  var masteredIds by rememberSaveable { mutableStateOf(emptySet<String>()) }

  val filteredTerms = remember(searchQuery, selectedCategory) {
    GeomancyGlossary.searchAndFilter(searchQuery, selectedCategory)
  }

  val activeFlashcard = filteredTerms.getOrNull(
    if (filteredTerms.isEmpty()) 0 else flashcardIndex % filteredTerms.size,
  )

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp)
      .testTag("glossary_screen"),
    contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Surface(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp)),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(
              Brush.linearGradient(
                listOf(
                  MaterialTheme.colorScheme.primaryContainer,
                  MaterialTheme.colorScheme.secondaryContainer,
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
                  imageVector = Icons.AutoMirrored.Filled.MenuBook,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "VOCABULAIRE TRADITIONNEL",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.secondary,
                  fontWeight = FontWeight.Bold,
                )
              }
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
              ) {
                Text(
                  text = "${masteredIds.size}/${GeomancyGlossary.terms.size} maîtrisés",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }
            Text(
              text = "Glossaire Ouest-Africain (Latiri)",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
              text = "Explorez les termes essentiels du Tars, du N'Toro, des Figures Mères, des Témoins, du Juge et des manuscrits classiques.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.86f),
            )
          }
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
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
          placeholder = { Text("Tars, N'Toro, Mères, Témoins...") },
          singleLine = true,
          modifier = Modifier
            .weight(1f)
            .testTag("glossary_search_input"),
        )

        FilterChip(
          selected = flashcardMode,
          onClick = {
            flashcardMode = !flashcardMode
            flashcardRevealed = false
          },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("glossary_flashcard_toggle"),
          leadingIcon = {
            Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(16.dp))
          },
          label = { Text(if (flashcardMode) "Liste" else "Réviser") },
        )
      }
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          FilterChip(
            selected = selectedCategory == null,
            onClick = { selectedCategory = null },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("glossary_cat_all"),
            label = { Text("Tous (${GeomancyGlossary.terms.size})") },
          )
        }
        items(GlossaryCategory.entries, key = { it.name }) { cat ->
          val count = GeomancyGlossary.terms.count { it.category == cat }
          FilterChip(
            selected = selectedCategory == cat,
            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("glossary_cat_${cat.name.lowercase()}"),
            label = { Text("${cat.label} ($count)") },
          )
        }
      }
    }

    if (flashcardMode && activeFlashcard != null) {
      item {
        GlossaryFlashcardView(
          term = activeFlashcard,
          index = (flashcardIndex % filteredTerms.size) + 1,
          total = filteredTerms.size,
          revealed = flashcardRevealed,
          isMastered = activeFlashcard.id in masteredIds,
          relatedFigure = activeFlashcard.relatedFigureBinary?.let { figuresByBinary[it] },
          ttsController = ttsController,
          ttsState = ttsState,
          onReveal = { flashcardRevealed = !flashcardRevealed },
          onToggleMastered = {
            masteredIds = if (activeFlashcard.id in masteredIds) {
              masteredIds - activeFlashcard.id
            } else {
              masteredIds + activeFlashcard.id
            }
          },
          onNext = {
            flashcardIndex = (flashcardIndex + 1) % filteredTerms.size
            flashcardRevealed = false
          },
        )
      }
    } else if (filteredTerms.isEmpty()) {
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
              text = "Aucun terme trouvé pour « $searchQuery ».",
              style = MaterialTheme.typography.titleSmall,
            )
            OutlinedButton(
              onClick = {
                searchQuery = ""
                selectedCategory = null
              },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text("Afficher tout le glossaire")
            }
          }
        }
      }
    } else {
      items(filteredTerms, key = { it.id }) { term ->
        val expanded = expandedTermId == term.id
        GlossaryTermCard(
          term = term,
          expanded = expanded,
          isMastered = term.id in masteredIds,
          relatedFigure = term.relatedFigureBinary?.let { figuresByBinary[it] },
          ttsController = ttsController,
          ttsState = ttsState,
          onToggleExpand = {
            expandedTermId = if (expanded) null else term.id
          },
          onToggleMastered = {
            masteredIds = if (term.id in masteredIds) masteredIds - term.id else masteredIds + term.id
          },
        )
      }
    }
  }
}
