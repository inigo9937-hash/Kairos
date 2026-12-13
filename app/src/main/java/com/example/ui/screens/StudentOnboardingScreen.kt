package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.i18n.KairosStrings
import com.example.domain.model.AppLang
import com.example.domain.model.InterestTopic
import com.example.domain.model.PresentationFormat

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentOnboardingScreen(
  lang: AppLang,
  initialAvatar: String,
  onStartCalibration: (
    avatar: String,
    interests: List<InterestTopic>,
    format: PresentationFormat,
  ) -> Unit,
  modifier: Modifier = Modifier,
) {
  val s = KairosStrings.ui(lang)
  val avatars = listOf("🦊", "🐼", "🦁", "🦉", "🐸", "🐨", "🐯", "🐧")
  var selectedAvatar by remember { mutableStateOf(initialAvatar.ifBlank { "🦊" }) }
  val selectedInterests = remember { mutableStateListOf(InterestTopic.COOKING, InterestTopic.SPORTS) }
  var selectedFormat by remember { mutableStateOf(PresentationFormat.VISUAL) }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 640.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      Text(
        text = s.onboardingTitle,
        style = MaterialTheme.typography.headlineMedium,
      )

      Text(text = s.chooseAvatar, style = MaterialTheme.typography.titleMedium)
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        avatars.forEach { av ->
          val active = av == selectedAvatar
          Box(
            modifier = Modifier
              .size(58.dp)
              .clip(CircleShape)
              .background(
                if (active) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
              )
              .border(
                width = if (active) 2.5.dp else 1.dp,
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = CircleShape,
              )
              .clickable { selectedAvatar = av }
              .testTag("onboarding_avatar_$av"),
            contentAlignment = Alignment.Center,
          ) {
            Text(text = av, fontSize = 26.sp)
          }
        }
      }

      Text(text = s.chooseInterests, style = MaterialTheme.typography.titleMedium)
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        InterestTopic.entries.forEach { topic ->
          val active = topic in selectedInterests
          FilterChip(
            selected = active,
            onClick = {
              if (active && selectedInterests.size > 1) {
                selectedInterests.remove(topic)
              } else if (!active) {
                if (selectedInterests.size >= 2) selectedInterests.removeAt(0)
                selectedInterests.add(topic)
              }
            },
            label = { Text("${topic.emoji} ${KairosStrings.interestName(topic, lang)}") },
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("onboarding_interest_${topic.code}"),
          )
        }
      }

      Text(text = s.chooseFormat, style = MaterialTheme.typography.titleMedium)
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PresentationFormat.entries.forEach { fmt ->
          FilterChip(
            selected = selectedFormat == fmt,
            onClick = { selectedFormat = fmt },
            label = { Text(KairosStrings.formatName(fmt, lang)) },
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("onboarding_format_${fmt.code}"),
          )
        }
      }

      Spacer(Modifier.height(6.dp))
      Button(
        onClick = {
          onStartCalibration(selectedAvatar, selectedInterests.toList(), selectedFormat)
        },
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 54.dp)
          .testTag("start_calibration_button"),
      ) {
        Text(s.startCalibration, style = MaterialTheme.typography.titleMedium)
      }
    }
  }
}
