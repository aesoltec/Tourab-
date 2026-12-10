package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.GeomancyFigure
import com.example.ui.theme.FavorableColor
import kotlinx.coroutines.delay

/**
 * Pyramide traditionnelle 8 / 4 / 2 / 2 avec révélation animée progressive :
 * - Étape 1 : Mères (M1–M4)
 * - Étape 2 : Filles (M5–M8)
 * - Étape 3 : Nièces / Neveux (M9–M12)
 * - Étape 4 : Témoins (M13–M14), Juge (M15) & Sentence (M16)
 */
@Composable
fun TakhtBoard8422(
  figuresByPosition: Map<Int, GeomancyFigure>,
  rightToLeft: Boolean = true,
  targetPosition: Int? = null,
  positionPrefix: String = "M",
  tagPrefix: String = "takht_pos",
  tierLabels: List<String> = listOf(
    "8 • Mères & Filles (1–8)",
    "4 • Nièces (9–12)",
    "2 • Témoins (13–14)",
    "2 • Juge (15) & Sentence (16)",
  ),
  animateReveal: Boolean = false,
  revealTrigger: Any? = null,
  onSelectPosition: (Int, GeomancyFigure) -> Unit,
) {
  if (figuresByPosition.size < 16) return

  var replayNonce by remember { mutableIntStateOf(0) }
  var revealStage by remember(animateReveal) { mutableIntStateOf(if (animateReveal) 1 else 4) }

  LaunchedEffect(animateReveal, revealTrigger, replayNonce) {
    if (!animateReveal) {
      revealStage = 4
      return@LaunchedEffect
    }
    revealStage = 1
    delay(280L)
    revealStage = 2
    delay(320L)
    revealStage = 3
    delay(320L)
    revealStage = 4
  }

  val row8FirstHalf = if (rightToLeft) listOf(8, 7, 6, 5) else listOf(1, 2, 3, 4)
  val row8SecondHalf = if (rightToLeft) listOf(4, 3, 2, 1) else listOf(5, 6, 7, 8)
  val row4 = if (rightToLeft) listOf(12, 11, 10, 9) else listOf(9, 10, 11, 12)
  val row2a = if (rightToLeft) listOf(14, 13) else listOf(13, 14)
  val row2b = if (rightToLeft) listOf(16, 15) else listOf(15, 16)

  val progressFraction by animateFloatAsState(
    targetValue = revealStage / 4f,
    animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
    label = "takht_reveal_progress",
  )

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    if (animateReveal) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          val phaseLabel = when (revealStage) {
            1 -> "1/4 • Révélation des Mères (M1–M4)…"
            2 -> "2/4 • Extraction des Filles (M5–M8)…"
            3 -> "3/4 • Naissance des Nièces / Neveux (M9–M12)…"
            else -> "Thème complet révélé (M1 → M16) ✓"
          }
          Text(
            text = phaseLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (revealStage >= 4) FavorableColor else MaterialTheme.colorScheme.primary,
          )
          LinearProgressIndicator(
            progress = { progressFraction },
            color = if (revealStage >= 4) FavorableColor else MaterialTheme.colorScheme.primary,
            modifier = Modifier
              .fillMaxWidth()
              .height(4.dp)
              .clip(RoundedCornerShape(999.dp)),
          )
        }
        TextButton(
          onClick = { replayNonce++ },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("replay_takht_reveal_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Replay,
            contentDescription = "Rejouer la révélation",
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("Rejouer", style = MaterialTheme.typography.labelSmall)
        }
      }
    }

    // Rangée 1 : 8 figures (Mères 1..4 & Filles 5..8)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(
        text = tierLabels.getOrElse(0) { "8 • Base (1–8)" },
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        row8FirstHalf.forEach { pos ->
          val fig = figuresByPosition.getValue(pos)
          val isMother = pos in 1..4
          val isVisible = if (isMother) revealStage >= 1 else revealStage >= 2
          val justRevealed = (isMother && revealStage == 1) || (!isMother && revealStage == 2)
          AnimatedTierSlot(
            visible = isVisible,
            slideFromEnd = rightToLeft && !isMother,
            modifier = Modifier.weight(1f),
          ) {
            TakhtCell(
              label = "$positionPrefix$pos",
              figure = fig,
              isTarget = pos == targetPosition,
              isApex = false,
              isHighlightedStage = animateReveal && justRevealed,
              compact = true,
              animateDots = animateReveal,
              tag = "${tagPrefix}_$pos",
              modifier = Modifier.fillMaxWidth(),
              onClick = { onSelectPosition(pos, fig) },
            )
          }
        }
        Box(
          modifier = Modifier
            .width(2.dp)
            .height(48.dp)
            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
        )
        row8SecondHalf.forEach { pos ->
          val fig = figuresByPosition.getValue(pos)
          val isMother = pos in 1..4
          val isVisible = if (isMother) revealStage >= 1 else revealStage >= 2
          val justRevealed = (isMother && revealStage == 1) || (!isMother && revealStage == 2)
          AnimatedTierSlot(
            visible = isVisible,
            slideFromEnd = rightToLeft && !isMother,
            modifier = Modifier.weight(1f),
          ) {
            TakhtCell(
              label = "$positionPrefix$pos",
              figure = fig,
              isTarget = pos == targetPosition,
              isApex = false,
              isHighlightedStage = animateReveal && justRevealed,
              compact = true,
              animateDots = animateReveal,
              tag = "${tagPrefix}_$pos",
              modifier = Modifier.fillMaxWidth(),
              onClick = { onSelectPosition(pos, fig) },
            )
          }
        }
      }
    }

    // Rangée 2 : 4 Nièces / Neveux (M9–M12)
    AnimatedVisibility(
      visible = revealStage >= 3,
      enter = fadeIn(tween(340)) + expandVertically(tween(340)) + scaleIn(
        initialScale = 0.90f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
      ),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = tierLabels.getOrElse(1) { "4 • Nièces (9–12)" },
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          row4.forEach { pos ->
            val fig = figuresByPosition.getValue(pos)
            Box(
              modifier = Modifier.weight(1f),
              contentAlignment = Alignment.Center,
            ) {
              TakhtCell(
                label = "$positionPrefix$pos",
                figure = fig,
                isTarget = pos == targetPosition,
                isApex = false,
                isHighlightedStage = animateReveal && revealStage == 3,
                compact = false,
                animateDots = animateReveal,
                tag = "${tagPrefix}_$pos",
                modifier = Modifier.fillMaxWidth(0.86f),
                onClick = { onSelectPosition(pos, fig) },
              )
            }
          }
        }
      }
    }

    // Rangées 3 & 4 : Témoins (M13–M14), Juge (M15) & Sentence (M16)
    AnimatedVisibility(
      visible = revealStage >= 4,
      enter = fadeIn(tween(360)) + expandVertically(tween(360)) + slideInVertically(tween(360)) { it / 4 },
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = tierLabels.getOrElse(2) { "2 • Témoins (13–14)" },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            row2a.forEach { pos ->
              val fig = figuresByPosition.getValue(pos)
              Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
              ) {
                TakhtCell(
                  label = "$positionPrefix$pos",
                  figure = fig,
                  isTarget = pos == targetPosition,
                  isApex = false,
                  isHighlightedStage = false,
                  compact = false,
                  animateDots = animateReveal,
                  tag = "${tagPrefix}_$pos",
                  modifier = Modifier.fillMaxWidth(0.68f),
                  onClick = { onSelectPosition(pos, fig) },
                )
              }
            }
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = tierLabels.getOrElse(3) { "2 • Juge (15) & Sentence (16)" },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
          ) {
            row2b.forEach { pos ->
              val fig = figuresByPosition.getValue(pos)
              TakhtCell(
                label = "$positionPrefix$pos",
                figure = fig,
                isTarget = pos == targetPosition,
                isApex = true,
                isHighlightedStage = false,
                compact = false,
                animateDots = animateReveal,
                tag = "${tagPrefix}_$pos",
                modifier = Modifier.width(104.dp),
                onClick = { onSelectPosition(pos, fig) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AnimatedTierSlot(
  visible: Boolean,
  slideFromEnd: Boolean,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Box(modifier = modifier) {
    AnimatedVisibility(
      visible = visible,
      enter = fadeIn(tween(300)) +
        scaleIn(
          initialScale = 0.80f,
          animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        ) +
        slideInHorizontally(tween(300)) { width -> if (slideFromEnd) width / 3 else -width / 3 },
    ) {
      content()
    }
  }
}

@Composable
private fun TakhtCell(
  label: String,
  figure: GeomancyFigure,
  isTarget: Boolean,
  isApex: Boolean,
  isHighlightedStage: Boolean,
  compact: Boolean,
  animateDots: Boolean,
  tag: String,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val targetScale = if (isHighlightedStage) 1.035f else 1f
  val animatedScale by animateFloatAsState(
    targetValue = targetScale,
    animationSpec = spring(dampingRatio = 0.65f),
    label = "takht_cell_scale",
  )
  val borderColor by animateColorAsState(
    targetValue = when {
      isHighlightedStage -> MaterialTheme.colorScheme.primary
      isTarget -> MaterialTheme.colorScheme.primary
      isApex -> MaterialTheme.colorScheme.secondary
      else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    },
    animationSpec = tween(260),
    label = "takht_cell_border",
  )
  val bgColor by animateColorAsState(
    targetValue = when {
      isHighlightedStage -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
      isTarget -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f)
      isApex -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
      else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    },
    animationSpec = tween(260),
    label = "takht_cell_bg",
  )

  Surface(
    modifier = modifier
      .graphicsLayer {
        scaleX = animatedScale
        scaleY = animatedScale
      }
      .minimumInteractiveComponentSize()
      .heightIn(min = if (compact) 68.dp else 72.dp)
      .clip(RoundedCornerShape(if (compact) 9.dp else 12.dp))
      .clickable(onClick = onClick)
      .border(
        width = if (isTarget || isApex || isHighlightedStage) 1.5.dp else 1.dp,
        color = borderColor,
        shape = RoundedCornerShape(if (compact) 9.dp else 12.dp),
      )
      .testTag(tag),
    color = bgColor,
  ) {
    AnimatedContent(
      targetState = figure,
      transitionSpec = {
        (fadeIn(tween(260)) + scaleIn(initialScale = 0.88f, animationSpec = tween(260))) togetherWith
          (fadeOut(tween(180)) + scaleOut(targetScale = 0.92f, animationSpec = tween(180)))
      },
      label = "takht_cell_figure",
    ) { shownFigure ->
      Column(
        modifier = Modifier.padding(
          vertical = if (compact) 5.dp else 7.dp,
          horizontal = if (compact) 2.dp else 5.dp,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Text(
          text = if (isTarget) "$label★" else label,
          fontSize = if (compact) 9.sp else 11.sp,
          lineHeight = if (compact) 11.sp else 13.sp,
          fontWeight = FontWeight.SemiBold,
          color = if (isTarget) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
        GeomancyFigureGlyph(
          rows = shownFigure.rows,
          width = if (compact) 18.dp else 24.dp,
          height = if (compact) 28.dp else 36.dp,
          animateDots = animateDots,
        )
        Text(
          text = shownFigure.traditionalName,
          fontSize = if (compact) 8.5.sp else 10.5.sp,
          lineHeight = if (compact) 10.sp else 13.sp,
          letterSpacing = if (compact) (-0.3).sp else 0.sp,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
