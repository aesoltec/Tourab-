package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.remote.UserProgressDoc
import com.example.domain.AcademicRank
import com.example.domain.AcademyCurriculum
import com.example.domain.AcademyModule
import com.example.domain.GeomancyEngine
import com.example.domain.GeomancyFigure
import com.example.domain.QuizQuestion
import com.example.domain.TaskinAnalyzer
import com.example.ui.UiState
import com.example.ui.components.DailyFigureWidgetCard
import com.example.ui.components.ElementPill
import com.example.ui.components.GeomancyFigureGlyph
import com.example.ui.theme.FavorableColor

@Composable
fun AcademyScreen(
  progressState: UiState<UserProgressDoc>,
  figures: List<GeomancyFigure>,
  onCompleteModule: (AcademyModule) -> Unit,
  onPassQuiz: (AcademicRank) -> Unit,
  onOpenStudio: () -> Unit,
  onOpenGlossary: () -> Unit = {},
  onOpenAudioPronunciation: () -> Unit = {},
  onOpenRituals: () -> Unit = {},
  onInspectDailyFigure: (String) -> Unit = {},
  onCastMothersInStudio: (List<GeomancyFigure>) -> Unit = {},
  onShowMessage: (String) -> Unit = {},
) {
  val progress = (progressState as? UiState.Success)?.data ?: UserProgressDoc()
  val unlockedRankIndex = progress.currentRankIndex.toInt().coerceIn(0, 6)
  var selectedRank by remember(unlockedRankIndex) {
    mutableStateOf(AcademicRank.fromIndex(unlockedRankIndex))
  }
  var activeQuizRank by remember { mutableStateOf<AcademicRank?>(null) }
  var showBeginnerGuided by rememberSaveable { mutableStateOf(false) }
  var showManbawoCourse by rememberSaveable { mutableStateOf(false) }
  var beginnerInitialTab by rememberSaveable { mutableIntStateOf(0) }
  var showCopulationLab by remember { mutableStateOf(false) }
  var showSymbolicLessons by remember { mutableStateOf(true) }
  var showShaklaCourse by remember { mutableStateOf(true) }

  val byBinary = remember(figures) { figures.associateBy { it.binaryCode } }

  if (showBeginnerGuided) {
    BeginnerGuidedScreen(
      figures = figures,
      initialModeIndex = beginnerInitialTab,
      onCastMothersInStudio = onCastMothersInStudio,
      onBack = { showBeginnerGuided = false },
    )
    return
  }

  if (showManbawoCourse) {
    ManbawoCourseScreen(
      figuresByBinary = byBinary,
      onBack = { showManbawoCourse = false },
    )
    return
  }

  val rankModules = remember(selectedRank) { AcademyCurriculum.modulesForRank(selectedRank) }
  val rankPassed = selectedRank.index.toLong() in progress.passedQuizRanks

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      AcademyHeroHeader(
        progress = progress,
        unlockedRank = AcademicRank.fromIndex(unlockedRankIndex),
        showSymbolicLessons = showSymbolicLessons,
        showShaklaCourse = showShaklaCourse,
        onOpenBeginnerGuided = {
          beginnerInitialTab = 0
          showBeginnerGuided = true
        },
        onOpenFigureQuiz = {
          beginnerInitialTab = 1
          showBeginnerGuided = true
        },
        onOpenSandExercise = {
          beginnerInitialTab = 2
          showBeginnerGuided = true
        },
        onOpenStudio = onOpenStudio,
        onOpenGlossary = onOpenGlossary,
        onOpenAudioPronunciation = onOpenAudioPronunciation,
        onOpenRituals = onOpenRituals,
        onOpenManbawoCourse = { showManbawoCourse = true },
        onToggleCopulationLab = { showCopulationLab = !showCopulationLab },
        onToggleSymbolicLessons = { showSymbolicLessons = !showSymbolicLessons },
        onToggleShaklaCourse = { showShaklaCourse = !showShaklaCourse },
      )
    }

    item {
      DailyFigureWidgetCard(
        onInspectFigureBinary = onInspectDailyFigure,
        onNotifyMessage = onShowMessage,
      )
    }

    if (showShaklaCourse && figures.isNotEmpty()) {
      item {
        ShaklaLessonsCard(
          figures = figures,
          byBinary = byBinary,
        )
      }
    }

    if (showSymbolicLessons && figures.isNotEmpty()) {
      item {
        InteractiveSymbolicFiguresCard(
          figures = figures,
          unlockedRankIndex = unlockedRankIndex,
        )
      }
    }

    if (showCopulationLab && figures.size == 16) {
      item {
        CopulationLabCard(figures = figures, byBinary = byBinary)
      }
    }

    item {
      Text(
        text = "Parcours Initiatique (De la Maternelle au Doctorat)",
        style = MaterialTheme.typography.titleLarge,
      )
    }

    item {
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(AcademicRank.entries) { rank ->
          val isUnlocked = rank.index <= unlockedRankIndex
          val isPassed = rank.index.toLong() in progress.passedQuizRanks
          val isSelected = rank == selectedRank
          Surface(
            modifier = Modifier
              .clip(RoundedCornerShape(14.dp))
              .clickable { selectedRank = rank }
              .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = when {
                  isSelected -> MaterialTheme.colorScheme.primary
                  isPassed -> FavorableColor.copy(alpha = 0.6f)
                  else -> MaterialTheme.colorScheme.outline
                },
                shape = RoundedCornerShape(14.dp),
              )
              .testTag("rank_chip_${rank.name.lowercase()}"),
            color = if (isSelected) {
              MaterialTheme.colorScheme.primaryContainer
            } else {
              MaterialTheme.colorScheme.surface
            },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = when {
                  isPassed -> Icons.Filled.CheckCircle
                  isUnlocked -> Icons.Filled.WorkspacePremium
                  else -> Icons.Filled.Lock
                },
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = when {
                  isPassed -> FavorableColor
                  isUnlocked -> MaterialTheme.colorScheme.secondary
                  else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
              )
              Column {
                Text(
                  text = "${rank.index + 1}. ${rank.title}",
                  style = MaterialTheme.typography.labelLarge,
                )
                Text(
                  text = rank.badgeLabel,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }

    item {
      RankBannerCard(
        rank = selectedRank,
        isUnlocked = selectedRank.index <= unlockedRankIndex,
        isPassed = rankPassed,
        completedCount = rankModules.count { it.id in progress.completedModuleIds },
        totalCount = rankModules.size,
        onStartQuiz = { activeQuizRank = selectedRank },
      )
    }

    items(rankModules, key = { it.id }) { module ->
      val isDone = module.id in progress.completedModuleIds
      val exampleFigure = module.exampleFigureBinary?.let { byBinary[it] }
      AcademyModuleCard(
        module = module,
        isCompleted = isDone,
        isRankUnlocked = selectedRank.index <= unlockedRankIndex,
        exampleFigure = exampleFigure,
        onComplete = { onCompleteModule(module) },
      )
    }
  }

  val quizRank = activeQuizRank
  if (quizRank != null) {
    val questions = AcademyCurriculum.quizzesByRank[quizRank].orEmpty()
    RankQuizDialog(
      rank = quizRank,
      questions = questions,
      byBinary = byBinary,
      onDismiss = { activeQuizRank = null },
      onQuizPassed = {
        onPassQuiz(quizRank)
        activeQuizRank = null
      },
    )
  }
}

@Composable
private fun AcademyHeroHeader(
  progress: UserProgressDoc,
  unlockedRank: AcademicRank,
  showSymbolicLessons: Boolean,
  showShaklaCourse: Boolean,
  onOpenBeginnerGuided: () -> Unit,
  onOpenFigureQuiz: () -> Unit,
  onOpenSandExercise: () -> Unit,
  onOpenStudio: () -> Unit,
  onOpenGlossary: () -> Unit,
  onOpenAudioPronunciation: () -> Unit,
  onOpenRituals: () -> Unit,
  onOpenManbawoCourse: () -> Unit,
  onToggleCopulationLab: () -> Unit,
  onToggleSymbolicLessons: () -> Unit,
  onToggleShaklaCourse: () -> Unit,
) {
  val totalModules = AcademyCurriculum.modules.size.coerceAtLeast(1)
  val completed = progress.completedModuleIds.size
  val fraction = (completed.toFloat() / totalModules.toFloat()).coerceIn(0f, 1f)
  val isDoctor = 6L in progress.passedQuizRanks

  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(140.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_academy_scroll),
          contentDescription = "Manuscrit de l'académie de géomancie",
          modifier = Modifier.fillMaxSize(),
          contentScale = ContentScale.Crop,
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD18110E)))
            ),
        )
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(16.dp),
        ) {
          Text(
            text = if (isDoctor) "DIPLÔME : DOCTEUR EN GÉOMANCIE (SOMA)" else "RANG ACTUEL : ${unlockedRank.title.uppercase()}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
          Text(
            text = unlockedRank.badgeLabel,
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
          )
        }
      }

      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "$completed / $totalModules leçons maîtrisées",
            style = MaterialTheme.typography.titleMedium,
          )
          Text(
            text = "${progress.xp} XP",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
        LinearProgressIndicator(
          progress = { fraction },
          modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(999.dp)),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = onOpenBeginnerGuided,
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .testTag("academy_open_beginner_guided_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.School,
              contentDescription = null,
              modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text("Mode Guidé")
          }
          Button(
            onClick = onOpenFigureQuiz,
            modifier = Modifier
              .weight(1.15f)
              .minimumInteractiveComponentSize()
              .testTag("academy_open_figure_quiz_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Quiz,
              contentDescription = null,
              modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text("Quiz 16 Figures")
          }
        }
        OutlinedButton(
          onClick = onOpenSandExercise,
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("academy_open_sand_exercise_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Gesture,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(6.dp))
          Text("Exercice Pas à Pas : Traçage des 4 Mères sur le Sable")
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = onOpenStudio,
            modifier = Modifier
              .weight(1f)
              .testTag("academy_open_studio_button"),
          ) {
            Text("Atelier de Tirage")
          }
          OutlinedButton(
            onClick = onToggleCopulationLab,
            modifier = Modifier
              .weight(1f)
              .testTag("toggle_copulation_lab_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Calculate,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text("Atelier d'Addition")
          }
        }
        OutlinedButton(
          onClick = onOpenGlossary,
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("academy_open_glossary_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.MenuBook,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(6.dp))
          Text("Glossaire Ouest-Africain (Tars, N'Toro, Mères…)")
        }
        OutlinedButton(
          onClick = onOpenAudioPronunciation,
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("academy_open_audio_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.RecordVoiceOver,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(6.dp))
          Text("Audio : Bambara, Wolof & Arabe des 16 Figures")
        }
        OutlinedButton(
          onClick = onOpenRituals,
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("academy_open_rituals_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Spa,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(6.dp))
          Text("Rituels Traditionnels & Invocations Propitiatoires")
        }
        OutlinedButton(
          onClick = onOpenManbawoCourse,
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("academy_open_manbawo_course_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.MenuBook,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(6.dp))
          Text("Cours Intégral : Manbawo (66 Pages - Manbaʿ)")
        }
        OutlinedButton(
          onClick = onToggleShaklaCourse,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("toggle_shakla_course_button"),
        ) {
          Icon(
            imageVector = if (showShaklaCourse) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(6.dp))
          Text(
            if (showShaklaCourse) "Masquer les Notions & Cours de Shakla"
            else "Afficher les Notions & Cours de Shakla"
          )
        }
        OutlinedButton(
          onClick = onToggleSymbolicLessons,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("toggle_symbolic_lessons_button"),
        ) {
          Icon(
            imageVector = if (showSymbolicLessons) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(6.dp))
          Text(
            if (showSymbolicLessons) "Masquer les Leçons des 16 Figures"
            else "Afficher les Leçons des 16 Figures (Débutant → Maître)"
          )
        }
      }
    }
  }
}

@Composable
private fun CopulationLabCard(
  figures: List<GeomancyFigure>,
  byBinary: Map<String, GeomancyFigure>,
) {
  var first by remember { mutableStateOf(figures.first()) }
  var second by remember { mutableStateOf(figures[1]) }
  var expandFirst by remember { mutableStateOf(false) }
  var expandSecond by remember { mutableStateOf(false) }
  val result = remember(first, second, byBinary) {
    GeomancyEngine.copulate(first, second, byBinary)
  }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "Atelier Pratique : Additionner deux figures",
        style = MaterialTheme.typography.titleMedium,
      )
      Text(
        text = "Additionnez deux figures étage par étage (1+1=2, 2+2=2, 1+2=1) pour voir comment naissent les Nièces, les Témoins et le Juge.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .clickable { expandFirst = true }
              .padding(8.dp),
          ) {
            GeomancyFigureGlyph(rows = first.rows, width = 36.dp, height = 52.dp)
            Text(first.traditionalName, style = MaterialTheme.typography.labelLarge)
            Text(first.binaryCode, style = MaterialTheme.typography.labelSmall)
          }
          DropdownMenu(expanded = expandFirst, onDismissRequest = { expandFirst = false }) {
            figures.forEach { fig ->
              DropdownMenuItem(
                text = { Text("${fig.traditionalName} (${fig.binaryCode})") },
                onClick = {
                  first = fig
                  expandFirst = false
                },
              )
            }
          }
        }

        Text("⊕", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)

        Box {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .clickable { expandSecond = true }
              .padding(8.dp),
          ) {
            GeomancyFigureGlyph(rows = second.rows, width = 36.dp, height = 52.dp)
            Text(second.traditionalName, style = MaterialTheme.typography.labelLarge)
            Text(second.binaryCode, style = MaterialTheme.typography.labelSmall)
          }
          DropdownMenu(expanded = expandSecond, onDismissRequest = { expandSecond = false }) {
            figures.forEach { fig ->
              DropdownMenuItem(
                text = { Text("${fig.traditionalName} (${fig.binaryCode})") },
                onClick = {
                  second = fig
                  expandSecond = false
                },
              )
            }
          }
        }

        Text("=", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          GeomancyFigureGlyph(
            rows = result.rows,
            width = 36.dp,
            height = 52.dp,
            dotColor = MaterialTheme.colorScheme.primary,
          )
          Text(result.traditionalName, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
          Text(result.binaryCode, style = MaterialTheme.typography.labelSmall)
        }
      }
      val (affinityTitle, affinityDesc) = remember(first, second) {
        TaskinAnalyzer.elementalRelationship(first.element, second.element)
      }
      var aspectHouse by remember { mutableIntStateOf(7) }
      val (aspectTitle, aspectDesc) = remember(aspectHouse) {
        TaskinAnalyzer.aspectBetween(1, aspectHouse)
      }

      HorizontalDivider()

      Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Entente des Éléments : $affinityTitle",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(text = affinityDesc, style = MaterialTheme.typography.bodySmall)
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Relation entre Maisons (M1 ↔ M$aspectHouse) : $aspectTitle",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.secondary,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items((1..12).toList()) { h ->
            Surface(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { aspectHouse = h },
              color = if (aspectHouse == h) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            ) {
              Text(
                text = "M$h",
                style = MaterialTheme.typography.labelSmall,
                color = if (aspectHouse == h) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
        }
        Text(text = aspectDesc, style = MaterialTheme.typography.bodySmall)
      }
    }
  }
}

@Composable
private fun RankBannerCard(
  rank: AcademicRank,
  isUnlocked: Boolean,
  isPassed: Boolean,
  completedCount: Int,
  totalCount: Int,
  onStartQuiz: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Niveau ${rank.index + 1}/7 — ${rank.title}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(text = rank.subtitle, style = MaterialTheme.typography.titleLarge)
        Text(
          text = if (isPassed) "Examen validé • $completedCount/$totalCount leçons" else "$completedCount/$totalCount leçons complétées",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Button(
        onClick = onStartQuiz,
        enabled = isUnlocked,
        modifier = Modifier.testTag("start_rank_quiz_button"),
      ) {
        Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.size(6.dp))
        Text(if (isPassed) "Réviser" else "Examen")
      }
    }
  }
}

@Composable
private fun AcademyModuleCard(
  module: AcademyModule,
  isCompleted: Boolean,
  isRankUnlocked: Boolean,
  exampleFigure: GeomancyFigure?,
  onComplete: () -> Unit,
) {
  var expanded by remember(module.id) { mutableStateOf(module.orderInRank == 1 && isRankUnlocked) }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(
        1.dp,
        if (isCompleted) FavorableColor.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
        RoundedCornerShape(18.dp),
      ),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { expanded = !expanded },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "LEÇON ${module.orderInRank} • ${module.durationLabel}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary,
            )
            if (isCompleted) {
              Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Leçon terminée",
                tint = FavorableColor,
                modifier = Modifier.size(16.dp),
              )
            }
          }
          Text(text = module.title, style = MaterialTheme.typography.titleMedium)
        }
        Icon(
          imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
          contentDescription = if (expanded) "Réduire" else "Ouvrir la leçon",
        )
      }

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier.padding(top = 12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HorizontalDivider()
          Text(
            text = module.keyConcept,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )

          if (exampleFigure != null) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .padding(12.dp),
              horizontalArrangement = Arrangement.spacedBy(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              GeomancyFigureGlyph(
                rows = exampleFigure.rows,
                width = 36.dp,
                height = 54.dp,
                showElementGuides = true,
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Figure clé : ${exampleFigure.traditionalName}",
                  style = MaterialTheme.typography.labelLarge,
                )
                Text(
                  text = "${exampleFigure.bamanankanAliases} (${exampleFigure.binaryCode})",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                ElementPill(element = exampleFigure.element)
              }
            }
          }

          module.bodyParagraphs.forEach { para ->
            Text(text = para, style = MaterialTheme.typography.bodyLarge)
          }

          Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
            shape = RoundedCornerShape(12.dp),
          ) {
            Text(
              text = module.interactiveTip,
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.padding(12.dp),
            )
          }

          if (isRankUnlocked && !isCompleted) {
            Button(
              onClick = onComplete,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("complete_module_${module.id}"),
            ) {
              Text("Marquer comme maîtrisée (+${module.xpReward} XP)")
            }
          }
        }
      }
    }
  }
}

@Composable
private fun RankQuizDialog(
  rank: AcademicRank,
  questions: List<QuizQuestion>,
  byBinary: Map<String, GeomancyFigure>,
  onDismiss: () -> Unit,
  onQuizPassed: () -> Unit,
) {
  var currentIndex by remember { mutableIntStateOf(0) }
  var selectedOption by remember { mutableIntStateOf(-1) }
  var checked by remember { mutableStateOf(false) }
  var correctCount by remember { mutableIntStateOf(0) }
  var finished by remember { mutableStateOf(false) }

  val current = questions.getOrNull(currentIndex)
  val passed = correctCount == questions.size && questions.isNotEmpty()

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "Examen — ${rank.title}",
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      if (finished || current == null) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Score : $correctCount / ${questions.size}",
            style = MaterialTheme.typography.titleLarge,
            color = if (passed) FavorableColor else MaterialTheme.colorScheme.error,
          )
          Text(
            text = if (passed) {
              "Maîtrise validée ! Vous accédez au rang suivant de la tradition géomantique."
            } else {
              "Relisez attentivement les leçons de ${rank.title} puis retentez l'examen."
            },
            style = MaterialTheme.typography.bodyLarge,
          )
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Question ${currentIndex + 1} sur ${questions.size}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
          current.figureBinaryHint?.let { code ->
            byBinary[code]?.let { fig ->
              Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
              ) {
                GeomancyFigureGlyph(rows = fig.rows, width = 40.dp, height = 58.dp)
              }
            }
          }
          Text(text = current.prompt, style = MaterialTheme.typography.titleMedium)

          current.options.forEachIndexed { idx, opt ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable(enabled = !checked) { selectedOption = idx }
                .padding(vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(
                selected = selectedOption == idx,
                onClick = { if (!checked) selectedOption = idx },
              )
              Text(text = opt, style = MaterialTheme.typography.bodyLarge)
            }
          }

          if (checked) {
            val isRight = selectedOption == current.correctIndex
            Surface(
              color = (if (isRight) FavorableColor else MaterialTheme.colorScheme.error).copy(alpha = 0.14f),
              shape = RoundedCornerShape(10.dp),
            ) {
              Text(
                text = current.explanation,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(10.dp),
              )
            }
          }
        }
      }
    },
    confirmButton = {
      if (finished || current == null) {
        Button(
          onClick = { if (passed) onQuizPassed() else onDismiss() },
          modifier = Modifier.testTag("quiz_finish_button"),
        ) {
          Text(if (passed) "Valider mon rang" else "Fermer")
        }
      } else if (!checked) {
        Button(
          onClick = {
            if (selectedOption >= 0) {
              checked = true
              if (selectedOption == current.correctIndex) correctCount++
            }
          },
          enabled = selectedOption >= 0,
        ) {
          Text("Vérifier")
        }
      } else {
        Button(
          onClick = {
            if (currentIndex + 1 < questions.size) {
              currentIndex++
              selectedOption = -1
              checked = false
            } else {
              finished = true
            }
          },
        ) {
          Text(if (currentIndex + 1 < questions.size) "Suivante" else "Voir le résultat")
        }
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Annuler") }
    },
  )
}
