package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.GeomancyFigure
import com.example.domain.GeomanticFigure
import com.example.domain.ShaklaChapter
import com.example.domain.ShaklaGuide
import com.example.domain.ShaklaProfile
import com.example.ui.components.ElementPill
import com.example.ui.components.GenderPill
import com.example.ui.components.GeomancyFigureGlyph
import com.example.ui.components.SpiritRealmPill
import com.example.ui.components.StandardNaturePill
import com.example.ui.theme.DefavorableColor
import com.example.ui.theme.FavorableColor

private enum class ShaklaCardTab(val label: String, val tag: String) {
  METHODE("Méthode & Thème", "shakla_mode_foundations"),
  CATALOGUE("16 Shaklas", "shakla_mode_catalog"),
  COURS("Formation (9)", "shakla_mode_lessons"),
  ATELIER("Atelier", "shakla_mode_lab"),
  QUIZ("Quiz", "shakla_mode_quiz"),
}

@Composable
fun ShaklaLessonsCard(
  figures: List<GeomancyFigure>,
  byBinary: Map<String, GeomancyFigure>,
) {
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  var chapterIndex by rememberSaveable { mutableIntStateOf(0) }
  var row0 by rememberSaveable { mutableIntStateOf(1) }
  var row1 by rememberSaveable { mutableIntStateOf(2) }
  var row2 by rememberSaveable { mutableIntStateOf(2) }
  var row3 by rememberSaveable { mutableIntStateOf(2) }
  var quizIndex by rememberSaveable { mutableIntStateOf(0) }
  var selectedAnswer by remember(quizIndex) { mutableStateOf<Int?>(null) }
  var correctCount by rememberSaveable { mutableIntStateOf(0) }

  val tabs = ShaklaCardTab.entries
  val activeTab = tabs[selectedTab.coerceIn(0, tabs.lastIndex)]
  val chapters = ShaklaGuide.chapters
  val currentChapter = chapters[chapterIndex.coerceIn(0, chapters.lastIndex)]

  val loadBinaryInLab: (String) -> Unit = { binary ->
    if (binary.length == 4) {
      row0 = if (binary[0] == '1') 1 else 2
      row1 = if (binary[1] == '1') 1 else 2
      row2 = if (binary[2] == '1') 1 else 2
      row3 = if (binary[3] == '1') 1 else 2
    }
  }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
      .testTag("shakla_course_card"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.AutoAwesome,
          contentDescription = "Enseignements de la méthode Shakla",
          tint = MaterialTheme.colorScheme.secondary,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Méthode Shakla — Guide Complet & Thème",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Définition, 16 Shaklas, types, Taskin, procédé, avantages et influence sur la lecture du thème.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        itemsIndexed(tabs) { idx, tab ->
          val icon = when (tab) {
            ShaklaCardTab.METHODE -> Icons.Filled.Lightbulb
            ShaklaCardTab.CATALOGUE -> Icons.Filled.GridView
            ShaklaCardTab.COURS -> Icons.Filled.MenuBook
            ShaklaCardTab.ATELIER -> Icons.Filled.Tune
            ShaklaCardTab.QUIZ -> Icons.Filled.Quiz
          }
          FilterChip(
            selected = activeTab == tab,
            onClick = { selectedTab = idx },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag(tab.tag),
            leadingIcon = {
              Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            label = {
              Text(
                text = tab.label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
              )
            },
          )
        }
      }

      HorizontalDivider()

      when (activeTab) {
        ShaklaCardTab.METHODE -> {
          ShaklaFoundationsAndThemeContent(
            onOpenCatalog = { selectedTab = ShaklaCardTab.CATALOGUE.ordinal },
            onOpenCourse = { selectedTab = ShaklaCardTab.COURS.ordinal },
          )
        }

        ShaklaCardTab.CATALOGUE -> {
          ShaklaSixteenCatalogContent(
            figures = figures,
            byBinary = byBinary,
            onInspectInLab = { binary ->
              loadBinaryInLab(binary)
              selectedTab = ShaklaCardTab.ATELIER.ordinal
            },
          )
        }

        ShaklaCardTab.COURS -> {
          ShaklaChaptersContent(
            chapters = chapters,
            chapterIndex = chapterIndex.coerceIn(0, chapters.lastIndex),
            currentChapter = currentChapter,
            byBinary = byBinary,
            onSelectChapter = { chapterIndex = it },
            onInspectExample = { binary ->
              loadBinaryInLab(binary)
              selectedTab = ShaklaCardTab.ATELIER.ordinal
            },
          )
        }

        ShaklaCardTab.ATELIER -> {
          val rows = listOf(row0, row1, row2, row3)
          val profile = remember(rows) { ShaklaGuide.analyze(rows) }
          ShaklaLabContent(
            rows = rows,
            profile = profile,
            figures = figures,
            byBinary = byBinary,
            onToggleRow = { idx ->
              when (idx) {
                0 -> row0 = if (row0 == 1) 2 else 1
                1 -> row1 = if (row1 == 1) 2 else 1
                2 -> row2 = if (row2 == 1) 2 else 1
                3 -> row3 = if (row3 == 1) 2 else 1
              }
            },
            onLoadBinary = loadBinaryInLab,
          )
        }

        ShaklaCardTab.QUIZ -> {
          ShaklaQuizContent(
            quizIndex = quizIndex,
            selectedAnswer = selectedAnswer,
            correctCount = correctCount,
            onSelectAnswer = { optionIdx, isCorrect ->
              if (selectedAnswer == null) {
                selectedAnswer = optionIdx
                if (isCorrect) correctCount += 1
              }
            },
            onNext = {
              if (quizIndex < ShaklaGuide.quizQuestions.lastIndex) {
                quizIndex += 1
              } else {
                quizIndex = 0
                correctCount = 0
              }
            },
            onReset = {
              quizIndex = 0
              correctCount = 0
              selectedAnswer = null
            },
          )
        }
      }
    }
  }
}

@Composable
private fun ShaklaChaptersContent(
  chapters: List<ShaklaChapter>,
  chapterIndex: Int,
  currentChapter: ShaklaChapter,
  byBinary: Map<String, GeomancyFigure>,
  onSelectChapter: (Int) -> Unit,
  onInspectExample: (String) -> Unit,
) {
  val fraction = ((chapterIndex + 1).toFloat() / chapters.size.toFloat()).coerceIn(0f, 1f)
  val exampleCatalog = byBinary[currentChapter.exampleBinary]
  val exampleStd = remember(currentChapter.exampleBinary) {
    GeomanticFigure.fromBinaryCode(currentChapter.exampleBinary)
  }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = currentChapter.level.label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.secondary,
        fontWeight = FontWeight.SemiBold,
      )
      Text(
        text = "Chapitre ${chapterIndex + 1} / ${chapters.size}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    LinearProgressIndicator(
      progress = { fraction },
      modifier = Modifier
        .fillMaxWidth()
        .height(6.dp)
        .clip(RoundedCornerShape(999.dp)),
    )

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      itemsIndexed(chapters) { idx, chapter ->
        FilterChip(
          selected = idx == chapterIndex,
          onClick = { onSelectChapter(idx) },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("shakla_chapter_chip_${chapter.order}"),
          label = { Text("${chapter.order}. ${chapter.level.label.substringAfter(". ")}") },
        )
      }
    }

    Text(
      text = currentChapter.title,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
    )

    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "Idée clé",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = currentChapter.coreRule,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Medium,
        )
      }
    }

    Text(
      text = currentChapter.explanation,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .clickable { onInspectExample(currentChapter.exampleBinary) },
    ) {
      Row(
        modifier = Modifier.padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        GeomancyFigureGlyph(
          rows = exampleStd.rows,
          width = 34.dp,
          height = 50.dp,
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = "Exemple : ${exampleCatalog?.traditionalName ?: exampleStd.traditionalName} (${exampleStd.binaryCode})",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = currentChapter.everydayExample,
            style = MaterialTheme.typography.bodySmall,
          )
          Text(
            text = "Appuyer pour ouvrir cette Shakla dans l'atelier →",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = "À retenir",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
      )
      currentChapter.keyTakeaways.forEach { bullet ->
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = FavorableColor,
            modifier = Modifier
              .padding(top = 2.dp)
              .size(15.dp),
          )
          Text(
            text = bullet,
            style = MaterialTheme.typography.bodySmall,
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OutlinedButton(
        onClick = { if (chapterIndex > 0) onSelectChapter(chapterIndex - 1) },
        enabled = chapterIndex > 0,
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .testTag("shakla_prev_chapter"),
      ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Chapitre précédent", modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.size(6.dp))
        Text("Précédent")
      }
      Button(
        onClick = { if (chapterIndex < chapters.lastIndex) onSelectChapter(chapterIndex + 1) },
        enabled = chapterIndex < chapters.lastIndex,
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .testTag("shakla_next_chapter"),
      ) {
        Text("Suivant")
        Spacer(modifier = Modifier.size(6.dp))
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Chapitre suivant", modifier = Modifier.size(16.dp))
      }
    }
  }
}

@Composable
private fun ShaklaLabContent(
  rows: List<Int>,
  profile: ShaklaProfile,
  figures: List<GeomancyFigure>,
  byBinary: Map<String, GeomancyFigure>,
  onToggleRow: (Int) -> Unit,
  onLoadBinary: (String) -> Unit,
) {
  val rowTitles = listOf(
    "1. Feu (Tête)",
    "2. Air (Poitrine)",
    "3. Eau (Ventre)",
    "4. Terre (Pieds)",
  )
  val matchedCatalog = byBinary[profile.standardFigure.binaryCode]

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(
      text = "Touchez un étage pour basculer entre 1 point (ouvert) et 2 points (fermé) :",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        rows.forEachIndexed { idx, value ->
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(10.dp))
              .clickable { onToggleRow(idx) }
              .testTag("shakla_row_toggle_$idx"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(text = rowTitles[idx], style = MaterialTheme.typography.labelMedium)
              Text(
                text = if (value == 1) "• (1 pt — Ouvert)" else "•• (2 pts — Fermé)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        GeomancyFigureGlyph(rows = rows, width = 52.dp, height = 76.dp)
        Text(
          text = profile.standardFigure.binaryCode,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    if (figures.isNotEmpty()) {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        itemsIndexed(figures) { _, fig ->
          FilterChip(
            selected = fig.binaryCode == profile.standardFigure.binaryCode,
            onClick = { onLoadBinary(fig.binaryCode) },
            modifier = Modifier.minimumInteractiveComponentSize(),
            label = { Text(fig.traditionalName, style = MaterialTheme.typography.labelSmall) },
          )
        }
      }
    }

    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("shakla_lab_result"),
    ) {
      Column(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = matchedCatalog?.traditionalName ?: profile.standardFigure.traditionalName,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = profile.standardFigure.classicalName,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          ElementPill(element = profile.standardFigure.element)
          StandardNaturePill(nature = profile.standardFigure.nature)
          GenderPill(gender = profile.gender)
          SpiritRealmPill(spiritRealm = profile.spiritRealm)
        }

        ShaklaFactRow(
          "Genre & Monde",
          "${profile.gender.label} • ${profile.spiritRealm.label} (${profile.spiritRealm.plainHint})",
        )

        ShaklaFactRow("Influence sur un thème", profile.chartInfluenceSummary)
        ShaklaFactRow("Place dans les Tasakîn", profile.recommendedTaskinUse)
        ShaklaFactRow("Tempérament (Haut)", "${profile.temperamentTitle} — ${profile.temperamentMeaning}")
        ShaklaFactRow("Voix & Contenant", "${profile.voice.label} • ${profile.container.label}")
        ShaklaFactRow("Poids & Rythme", "${profile.dotWeightTitle} • ${profile.rhythmPhaseLabel}")
        ShaklaFactRow(
          "Symétrie & Miroir",
          if (profile.isSymmetric) {
            "Figure symétrique (Thabit). Son contraire exact est ${GeomanticFigure.fromBinaryCode(profile.oppositeBinary).traditionalName} (${profile.oppositeBinary})."
          } else {
            "Miroir haut↔bas : ${GeomanticFigure.fromBinaryCode(profile.mirrorBinary).traditionalName} (${profile.mirrorBinary}) • Contraire : ${GeomanticFigure.fromBinaryCode(profile.oppositeBinary).traditionalName} (${profile.oppositeBinary})."
          },
        )
        val portrait = remember(profile.standardFigure.binaryCode) {
          com.example.domain.ShaklaPortraitsCatalog.forBinary(profile.standardFigure.binaryCode)
        }
        ShaklaFactRow("Portrait Personne (Ṣifāt)", "${portrait.personAppearance} ${portrait.personCharacterAndRole}")
        ShaklaFactRow("Objet & Direction (Naʿt)", "${portrait.objectFormAndMaterial} ${portrait.naturePlaceDirection}")
      }
    }

    Text(
      text = "Les 4 Transformations (appuyez pour charger) :",
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.SemiBold,
    )

    val transforms = listOf(
      "Nazar (Regard)" to profile.nazarBinary,
      "Nutq (Parole)" to profile.nutqBinary,
      "Ittisal (Lien)" to profile.ittisalBinary,
      "Infisal (Clôture)" to profile.infisalBinary,
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      transforms.forEach { (label, code) ->
        val fig = byBinary[code]
        val std = GeomanticFigure.fromBinaryCode(code)
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onLoadBinary(code) },
        ) {
          Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Text(
              text = label.substringBefore(" "),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
            )
            GeomancyFigureGlyph(rows = std.rows, width = 20.dp, height = 30.dp)
            Text(
              text = fig?.traditionalName ?: std.traditionalName,
              style = MaterialTheme.typography.labelSmall,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ShaklaFactRow(label: String, value: String) {
  Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.secondary,
      fontWeight = FontWeight.Bold,
    )
    Text(text = value, style = MaterialTheme.typography.bodySmall)
  }
}

@Composable
private fun ShaklaQuizContent(
  quizIndex: Int,
  selectedAnswer: Int?,
  correctCount: Int,
  onSelectAnswer: (Int, Boolean) -> Unit,
  onNext: () -> Unit,
  onReset: () -> Unit,
) {
  val questions = ShaklaGuide.quizQuestions
  val safeIdx = quizIndex.coerceIn(0, questions.lastIndex)
  val q = questions[safeIdx]
  val hintStd = q.figureBinaryHint?.let { GeomanticFigure.fromBinaryCode(it) }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("shakla_quiz_section"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Question ${safeIdx + 1} / ${questions.size}",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = "Score : $correctCount / ${questions.size}",
        style = MaterialTheme.typography.labelLarge,
        color = FavorableColor,
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (hintStd != null) {
        GeomancyFigureGlyph(rows = hintStd.rows, width = 32.dp, height = 46.dp)
      }
      Text(
        text = q.prompt,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.weight(1f),
      )
    }

    q.options.forEachIndexed { idx, optionText ->
      val isSelected = selectedAnswer == idx
      val isCorrectOption = idx == q.correctIndex
      val containerColor = when {
        selectedAnswer == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        isCorrectOption -> FavorableColor.copy(alpha = 0.2f)
        isSelected -> DefavorableColor.copy(alpha = 0.2f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
      }

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(10.dp))
          .clickable(enabled = selectedAnswer == null) {
            onSelectAnswer(idx, isCorrectOption)
          }
          .testTag("shakla_quiz_option_$idx"),
      ) {
        Text(
          text = optionText,
          style = MaterialTheme.typography.bodyMedium,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
        )
      }
    }

    if (selectedAnswer != null) {
      val answeredRight = selectedAnswer == q.correctIndex
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(
            if (answeredRight) FavorableColor.copy(alpha = 0.14f)
            else DefavorableColor.copy(alpha = 0.14f)
          )
          .padding(12.dp),
      ) {
        Text(
          text = (if (answeredRight) "Exact ! " else "À retenir : ") + q.explanation,
          style = MaterialTheme.typography.bodySmall,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onReset,
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize(),
        ) {
          Text("Recommencer")
        }
        Button(
          onClick = onNext,
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("shakla_quiz_next"),
        ) {
          Text(if (safeIdx == questions.lastIndex) "Revoir du début" else "Question suivante")
        }
      }
    }
  }
}
