package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun MysticTopHeaderBar(
  isDarkMysticTheme: Boolean,
  isOnline: Boolean = true,
  isOfflineGuest: Boolean = false,
  onOpenCorrespondences: () -> Unit,
  onOpenStatistics: () -> Unit,
  onOpenSynastry: () -> Unit,
  onToggleTheme: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
  ) {
    Column {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Géomancie Sacrée",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          val baseThemeLabel = if (isDarkMysticTheme) "Sombre Mystique • Or Sacré" else "Parchemin Clair"
          val subtitleText = if (!isOnline || isOfflineGuest) {
            val shortTheme = if (isDarkMysticTheme) "Sombre Mystique" else "Parchemin Clair"
            "$shortTheme • Hors ligne (Cache Room)"
          } else {
            baseThemeLabel
          }
          Text(
            text = subtitleText,
            style = MaterialTheme.typography.labelSmall,
            color = if (!isOnline || isOfflineGuest) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onOpenCorrespondences,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("top_bar_correspondences"),
          ) {
            Icon(
              imageVector = Icons.Filled.Public,
              contentDescription = "Correspondances planétaires et spirituelles",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          IconButton(
            onClick = onOpenSynastry,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("top_bar_synastry"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.CompareArrows,
              contentDescription = "Comparaison et synastrie géomantique",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          IconButton(
            onClick = onOpenStatistics,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("top_bar_statistics"),
          ) {
            Icon(
              imageVector = Icons.Filled.Analytics,
              contentDescription = "Statistiques et fréquences des tirages",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          IconButton(
            onClick = onToggleTheme,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("top_bar_theme_toggle"),
          ) {
            Icon(
              imageVector = if (isDarkMysticTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
              contentDescription = if (isDarkMysticTheme) "Passer au thème clair" else "Passer au thème sombre mystique doré",
              tint = MaterialTheme.colorScheme.secondary,
            )
          }
        }
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    }
  }
}
