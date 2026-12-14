package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DemoSeeder
import com.example.domain.i18n.KairosStrings
import com.example.domain.i18n.MultipleIntelligencesStrings
import com.example.domain.model.AppLang
import com.example.domain.model.FamilySummary
import com.example.ui.components.MultipleIntelligencesProfileCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FamilyScreen(
  lang: AppLang,
  summary: FamilySummary?,
  hasError: Boolean,
  onClearError: () -> Unit,
  onLoadToken: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val s = KairosStrings.ui(lang)
  val mi = MultipleIntelligencesStrings.ui(lang)
  var token by remember { mutableStateOf(DemoSeeder.DEMO_FAMILY_TOKEN) }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 660.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Text(
        text = s.familyAccessTitle,
        style = MaterialTheme.typography.headlineMedium,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = token,
          onValueChange = { token = it.uppercase(); onClearError() },
          label = { Text(s.familyTokenLabel) },
          singleLine = true,
          modifier = Modifier
            .weight(1f)
            .testTag("family_token_input"),
        )
        Button(
          onClick = { onLoadToken(token) },
          modifier = Modifier
            .defaultMinSize(minHeight = 54.dp)
            .testTag("family_open_button"),
        ) {
          Text(s.openSummary)
        }
      }

      if (hasError) {
        Text(
          text = s.invalidOrExpiredLink,
          color = MaterialTheme.colorScheme.error,
          fontWeight = FontWeight.SemiBold,
        )
      }

      if (summary != null) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.tertiaryContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = s.familyNoGradesNote,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.padding(14.dp),
          )
        }

        Card(
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text(text = summary.avatar, fontSize = 36.sp)
              Column {
                Text(
                  text = "${summary.studentCode} · ${summary.classroomName}",
                  style = MaterialTheme.typography.titleLarge,
                )
                Text(
                  text = s.linkExpiresOn.format(KairosStrings.shortDate(summary.expiresAt, lang)),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              MetricBox(
                icon = Icons.Rounded.Schedule,
                label = s.familyPracticeWeek,
                value = "${summary.practiceMinutesWeek} ${s.familyMinutesUnit}",
                modifier = Modifier.weight(1f),
              )
              MetricBox(
                icon = Icons.Rounded.Star,
                label = s.familyEffortLabel,
                value = "${summary.effortPoints}",
                modifier = Modifier.weight(1f),
              )
            }

            MetricBox(
              icon = Icons.Rounded.Favorite,
              label = s.familyMoodLabel,
              value = "${summary.mood.emoji} ${KairosStrings.moodName(summary.mood, lang)}",
              modifier = Modifier.fillMaxWidth(),
            )

            Text(
              text = s.familyCurrentFocus,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = KairosStrings.skillName(summary.focusSkill, lang),
              style = MaterialTheme.typography.titleMedium,
            )

            Text(
              text = s.familyBadgesLabel,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            if (summary.badges.isEmpty()) {
              Text(s.noBadgesYet, style = MaterialTheme.typography.bodyMedium)
            } else {
              FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                summary.badges.forEach { badge ->
                  AssistChip(
                    onClick = {},
                    label = { Text("${badge.emoji} ${KairosStrings.badgeName(badge, lang)}") },
                  )
                }
              }
            }
          }
        }

        Card(
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = mi.miFamilyStrengthsTitle,
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = mi.miFamilyStrengthsSubtitle,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (summary.teacherAdaptationNote.isNotBlank()) {
              Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Text(
                    text = mi.miFamilyTeacherNoteLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                  )
                  Text(
                    text = summary.teacherAdaptationNote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                  )
                }
              }
            }
          }
        }

        MultipleIntelligencesProfileCard(
          profile = summary.intelligenceProfile,
          lang = lang,
          compact = true,
        )

        Card(
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = s.familyHomeIdeasTitle,
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.secondary,
            )
            summary.homeIdeas.forEach { idea ->
              Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "• $idea",
                  style = MaterialTheme.typography.bodyLarge,
                  modifier = Modifier.padding(12.dp),
                )
              }
            }
          }
        }
      }

      Spacer(Modifier.height(16.dp))
    }
  }
}

@Composable
private fun MetricBox(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
      Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
  }
}
