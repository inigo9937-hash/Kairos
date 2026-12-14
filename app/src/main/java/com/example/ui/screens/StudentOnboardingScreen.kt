package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.engine.MultipleIntelligencesEngine
import com.example.domain.i18n.KairosStrings
import com.example.domain.i18n.MultipleIntelligencesStrings
import com.example.domain.model.AppLang
import com.example.domain.model.IntelligenceType
import com.example.domain.model.InterestTopic
import com.example.domain.model.PresentationFormat
import com.example.ui.components.MultipleIntelligencesProfileCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentOnboardingScreen(
  lang: AppLang,
  initialAvatar: String,
  onStartCalibration: (
    avatar: String,
    interests: List<InterestTopic>,
    format: PresentationFormat,
    miResponses: Map<IntelligenceType, Int>,
  ) -> Unit,
  modifier: Modifier = Modifier,
) {
  val s = KairosStrings.ui(lang)
  val mi = MultipleIntelligencesStrings.ui(lang)
  val avatars = listOf("🦊", "🐼", "🦁", "🦉", "🐸", "🐨", "🐯", "🐧")
  var step by remember { mutableIntStateOf(1) }
  var selectedAvatar by remember { mutableStateOf(initialAvatar.ifBlank { "🦊" }) }
  val selectedInterests = remember { mutableStateListOf(InterestTopic.COOKING, InterestTopic.SPORTS) }
  var selectedFormat by remember { mutableStateOf(PresentationFormat.VISUAL) }

  // 8-intelligence initial discovery assessment responses (1 = growing, 2 = moderate, 3 = strong)
  val miResponses = remember {
    mutableStateMapOf<IntelligenceType, Int>().apply {
      IntelligenceType.entries.forEach { put(it, 2) }
      put(IntelligenceType.VISUAL_SPATIAL, 3)
    }
  }
  val answeredSet = remember { mutableStateMapOf<IntelligenceType, Boolean>() }

  if (step == 2) {
    BackHandler { step = 1 }
  }

  val previewProfile = remember(
    miResponses.toMap(),
    selectedInterests.toList(),
    selectedFormat,
  ) {
    MultipleIntelligencesEngine.computeInitialProfile(
      responses = miResponses.toMap(),
      interests = selectedInterests.toList(),
      preferredFormat = selectedFormat,
    )
  }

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
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
      ) {
        Text(
          text = if (step == 1) mi.miStepOnboarding1 else mi.miStepOnboarding2,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
      }

      if (step == 1) {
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
          onClick = { step = 2 },
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 54.dp)
            .testTag("onboarding_next_mi_button"),
        ) {
          Text("${s.continueLabel} → ${mi.miDiscoveryTitle}", style = MaterialTheme.typography.titleMedium)
        }
      } else {
        Text(
          text = mi.miDiscoveryTitle,
          style = MaterialTheme.typography.headlineMedium,
        )
        Text(
          text = mi.miDiscoverySubtitle,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        val answeredCount = answeredSet.size.coerceAtLeast(1)
        LinearProgressIndicator(
          progress = { answeredCount / 8f },
          modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(6.dp)),
        )

        IntelligenceType.entries.forEach { type ->
          val currentVal = miResponses[type] ?: 2
          Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "${type.emoji} ${MultipleIntelligencesStrings.intelligenceName(type, lang)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = MultipleIntelligencesStrings.discoveryQuestion(type, lang),
                style = MaterialTheme.typography.bodyMedium,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                val choices = listOf(
                  3 to mi.miDiscoveryScaleHigh,
                  2 to mi.miDiscoveryScaleMid,
                  1 to mi.miDiscoveryScaleLow,
                )
                choices.forEach { (scoreVal, label) ->
                  FilterChip(
                    selected = currentVal == scoreVal,
                    onClick = {
                      miResponses[type] = scoreVal
                      answeredSet[type] = true
                    },
                    label = { Text(label) },
                    modifier = Modifier
                      .defaultMinSize(minHeight = 48.dp)
                      .testTag("mi_q_${type.code}_$scoreVal"),
                  )
                }
              }
            }
          }
        }

        // Live visual preview of the student's emerging Multiple Intelligences profile
        MultipleIntelligencesProfileCard(
          profile = previewProfile,
          lang = lang,
          compact = true,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = { step = 1 },
            modifier = Modifier
              .defaultMinSize(minHeight = 54.dp),
          ) {
            Text(s.back)
          }
          Button(
            onClick = {
              onStartCalibration(
                selectedAvatar,
                selectedInterests.toList(),
                selectedFormat,
                miResponses.toMap(),
              )
            },
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 54.dp)
              .testTag("start_calibration_button"),
          ) {
            Text(s.startCalibration, style = MaterialTheme.typography.titleMedium)
          }
        }
      }
    }
  }
}
