package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.i18n.KairosStrings
import com.example.domain.i18n.MultipleIntelligencesStrings
import com.example.domain.i18n.TeacherSuiteStrings
import com.example.domain.model.AppLang
import com.example.domain.model.BadgeId
import com.example.domain.model.DuaSupportFlag
import com.example.domain.model.IntelligenceProfile
import com.example.domain.model.IntelligenceType
import com.example.domain.model.MoodState
import com.example.domain.model.PresentationFormat
import com.example.ui.components.FractionVisualCard
import com.example.ui.components.MultipleIntelligencesProfileCard
import com.example.ui.components.rememberKairosTts
import com.example.ui.theme.MasteryHigh
import com.example.ui.theme.MasteryHighBg
import com.example.ui.theme.MasteryMid
import com.example.ui.theme.MasteryMidBg
import com.example.ui.viewmodel.StudentMissionState
import com.example.ui.viewmodel.StudyUiState
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentStudyScreen(
  lang: AppLang,
  state: StudyUiState,
  reduceMotion: Boolean,
  onSelectFormat: (PresentationFormat) -> Unit,
  onSelectOption: (String) -> Unit,
  onRevealHint: () -> Unit,
  onSubmitAnswer: () -> Unit,
  onNextChallenge: () -> Unit,
  onSetMood: (MoodState) -> Unit,
  onTriggerBreak: () -> Unit,
  onFinishBreak: () -> Unit,
  missionState: StudentMissionState? = null,
  onSubmitCourseDiagnostic: (Map<String, Int>) -> Unit = {},
  onCompleteProjectPhaseBonus: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val s = KairosStrings.ui(lang)
  val mi = MultipleIntelligencesStrings.ui(lang)
  val ts = TeacherSuiteStrings.ui(lang)
  val tts = rememberKairosTts()
  var showBadgesDialog by remember { mutableStateOf(false) }
  var showMiProfileDialog by remember { mutableStateOf(false) }
  var showProjectMissionDialog by remember { mutableStateOf(false) }
  var showCourseDiagnosticDialog by remember { mutableStateOf(false) }

  val student = state.student
  val exercise = state.currentExercise

  if (state.showActiveBreak) {
    ActiveBreakScreen(
      lang = lang,
      challengeText = state.screenFreeChallenge,
      onDone = onFinishBreak,
      modifier = modifier,
    )
    return
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 680.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 18.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top student status bar
      if (student != null) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 2.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(text = student.avatar, fontSize = 26.sp)
              Column {
                Text(
                  text = if (state.isCalibrationMode) {
                    "${student.studentCode} · ${s.calibrationBadge}"
                  } else {
                    student.studentCode
                  },
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = s.effortPoints.format(student.effortPoints),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.Bold,
                )
              }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = { showMiProfileDialog = true },
                modifier = Modifier
                  .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                  .testTag("study_mi_profile_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Psychology,
                  contentDescription = mi.miProfileButton,
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
              IconButton(
                onClick = { showBadgesDialog = true },
                modifier = Modifier
                  .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                  .testTag("study_badges_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.EmojiEvents,
                  contentDescription = s.badgesTitle,
                  tint = MaterialTheme.colorScheme.secondary,
                )
              }
              IconButton(
                onClick = onTriggerBreak,
                modifier = Modifier
                  .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                  .testTag("study_break_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.SelfImprovement,
                  contentDescription = s.activeBreakTitle,
                  tint = MaterialTheme.colorScheme.tertiary,
                )
              }
            }
          }
        }
      }

      if (!state.isCalibrationMode && student != null) {
        val activeDuaFlags = DuaSupportFlag.parseCsv(student.duaFlagsCsv)
        if (missionState != null || activeDuaFlags.isNotEmpty()) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            if (missionState != null) {
              AssistChip(
                onClick = { showProjectMissionDialog = true },
                label = { Text("🧩 ${ts.studentProjectChip}") },
                modifier = Modifier
                  .defaultMinSize(minHeight = 48.dp)
                  .testTag("student_project_button"),
              )
              AssistChip(
                onClick = { showCourseDiagnosticDialog = true },
                label = { Text("📝 ${ts.courseDiagnosticButton}") },
                modifier = Modifier
                  .defaultMinSize(minHeight = 48.dp)
                  .testTag("course_diagnostic_button"),
              )
            }
            activeDuaFlags.forEach { flag ->
              AssistChip(
                onClick = {},
                label = { Text("${flag.emoji} ${TeacherSuiteStrings.duaFlagLabel(flag, lang)}") },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
              )
            }
          }
        }
      }

      if (state.isCalibrationMode) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = s.calibrationStep.format(state.calibrationStep + 1),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
          LinearProgressIndicator(
            progress = { (state.calibrationStep + 1) / 5f },
            modifier = Modifier
              .fillMaxWidth()
              .height(8.dp)
              .clip(RoundedCornerShape(6.dp)),
          )
        }
      }

      if (exercise != null) {
        // Intelligence Bridge Banner: build from strongest intelligence to grow another
        val bridge = exercise.bridgeStrategy
        if (!state.isCalibrationMode && bridge != null) {
          val anchorLabel = "${bridge.anchor.emoji} ${MultipleIntelligencesStrings.intelligenceName(bridge.anchor, lang)}"
          val targetLabel = "${bridge.target.emoji} ${MultipleIntelligencesStrings.intelligenceName(bridge.target, lang)}"
          Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { showMiProfileDialog = true }
              .testTag("study_mi_bridge_banner"),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = "✨ ${mi.miBridgeBannerTitle}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = mi.miBridgeLabel.format(anchorLabel, targetLabel),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
        }

        // Contextual adaptive banners
        if (exercise.isScaffolding) {
          Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = s.scaffoldingBanner,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(12.dp),
            )
          }
        } else if (exercise.isSpacedReview) {
          Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.tertiaryContainer,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = s.spacedReviewBanner,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
              modifier = Modifier.padding(12.dp),
            )
          }
        }

        // Format selector + TTS button
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f),
          ) {
            PresentationFormat.entries.forEach { fmt ->
              FilterChip(
                selected = exercise.format == fmt,
                onClick = { onSelectFormat(fmt) },
                label = { Text(KairosStrings.formatName(fmt, lang)) },
                modifier = Modifier
                  .defaultMinSize(minHeight = 44.dp)
                  .testTag("format_chip_${fmt.code}"),
              )
            }
          }

          AssistChip(
            onClick = {
              if (tts.isSpeaking) {
                tts.stop()
              } else {
                val hintExtra = if (state.revealedHints > 0) {
                  " " + exercise.hints.take(state.revealedHints).joinToString(" ")
                } else ""
                tts.speak(exercise.prompt + hintExtra, lang)
              }
            },
            leadingIcon = {
              Icon(
                imageVector = if (tts.isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = null,
              )
            },
            label = { Text(if (tts.isSpeaking) s.stopReading else s.readAloud) },
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("tts_button"),
          )
        }

        // Skill badge + Prompt card
        Card(
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = KairosStrings.skillName(exercise.skillId, lang),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = exercise.prompt,
              style = MaterialTheme.typography.headlineSmall,
            )

            if (exercise.format == PresentationFormat.EASY_READ) {
              Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.padding(12.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  exercise.easyReadBullets.forEach { bullet ->
                    Text(
                      text = "• $bullet",
                      style = MaterialTheme.typography.bodyMedium,
                    )
                  }
                }
              }
            }

            FractionVisualCard(visual = exercise.visual)
          }
        }

        // 4 Answer Options
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          exercise.options.forEach { opt ->
            val isSelected = state.selectedOptionId == opt.id
            val isRightOpt = opt.id == exercise.correctOptionId

            val bgColor = when {
              state.isSubmitted && isRightOpt -> MasteryHighBg
              state.isSubmitted && isSelected && !isRightOpt -> MasteryMidBg
              isSelected -> MaterialTheme.colorScheme.primaryContainer
              else -> MaterialTheme.colorScheme.surface
            }
            val borderColor = when {
              state.isSubmitted && isRightOpt -> MasteryHigh
              state.isSubmitted && isSelected && !isRightOpt -> MasteryMid
              isSelected -> MaterialTheme.colorScheme.primary
              else -> MaterialTheme.colorScheme.outline
            }

            Surface(
              shape = MaterialTheme.shapes.medium,
              color = bgColor,
              modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .clip(MaterialTheme.shapes.medium)
                .border(
                  width = if (isSelected || (state.isSubmitted && isRightOpt)) 2.dp else 1.dp,
                  color = borderColor,
                  shape = MaterialTheme.shapes.medium,
                )
                .clickable(enabled = !state.isSubmitted) { onSelectOption(opt.id) }
                .testTag("answer_option_${opt.id}"),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = opt.label,
                  style = MaterialTheme.typography.titleLarge,
                )
                if (state.isSubmitted && isRightOpt) {
                  Text(text = "✓", color = MasteryHigh, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }

        // Gradual Hints (3 levels)
        if (!state.isCalibrationMode && !state.isSubmitted) {
          OutlinedButton(
            onClick = onRevealHint,
            enabled = state.revealedHints < 3,
            modifier = Modifier
              .fillMaxWidth()
              .defaultMinSize(minHeight = 48.dp)
              .testTag("reveal_hint_button"),
          ) {
            Icon(Icons.Rounded.Lightbulb, contentDescription = null)
            Text("  ${s.needHint.format(state.revealedHints)}")
          }
        }

        val showHints = state.revealedHints > 0
        if (reduceMotion) {
          if (showHints) HintsPanel(lang, exercise.hints.take(state.revealedHints))
        } else {
          AnimatedVisibility(visible = showHints) {
            HintsPanel(lang, exercise.hints.take(state.revealedHints))
          }
        }

        // Feedback Card
        if (state.isSubmitted) {
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = if (state.isCorrect) MasteryHighBg else MasteryMidBg,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = if (state.isCorrect) s.correctTitle else s.tryAgainTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (state.isCorrect) MasteryHigh else MasteryMid,
              )
              Text(
                text = state.feedbackText,
                style = MaterialTheme.typography.bodyLarge,
              )
              if (state.newlyUnlockedBadges.isNotEmpty()) {
                val badgeText = state.newlyUnlockedBadges.joinToString("  ") {
                  "${it.emoji} ${KairosStrings.badgeName(it, lang)}"
                }
                Text(
                  text = badgeText,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }

        // Primary CTA
        Button(
          onClick = { if (state.isSubmitted) onNextChallenge() else onSubmitAnswer() },
          enabled = state.selectedOptionId != null || state.isSubmitted,
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 54.dp)
            .testTag("study_primary_cta"),
        ) {
          Text(
            text = if (state.isSubmitted) s.nextChallenge else s.checkAnswer,
            style = MaterialTheme.typography.titleMedium,
          )
        }
      }

      // Emotional Thermometer
      if (!state.isCalibrationMode && student != null) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = s.moodCheckTitle,
              style = MaterialTheme.typography.titleMedium,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              MoodState.entries.forEach { m ->
                val selected = student.mood == m.code
                FilterChip(
                  selected = selected,
                  onClick = { onSetMood(m) },
                  label = { Text("${m.emoji} ${KairosStrings.moodName(m, lang)}") },
                  modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("mood_chip_${m.code}"),
                )
              }
            }
          }
        }
      }

      Spacer(Modifier.height(16.dp))
    }
  }

  if (showBadgesDialog && student != null) {
    val earned = student.badgesCsv.split(",").mapNotNull { BadgeId.fromCode(it.trim()) }
    AlertDialog(
      onDismissRequest = { showBadgesDialog = false },
      title = { Text(s.badgesTitle) },
      text = {
        if (earned.isEmpty()) {
          Text(s.noBadgesYet)
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            earned.forEach { badge ->
              Text(
                text = "${badge.emoji}  ${KairosStrings.badgeName(badge, lang)}",
                style = MaterialTheme.typography.titleMedium,
              )
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showBadgesDialog = false }) { Text(s.close) }
      },
    )
  }

  if (showMiProfileDialog && student != null) {
    val profile = IntelligenceProfile.fromCsv(student.miScoresCsv)
    val anchorOverride = IntelligenceType.fromCode(student.teacherAnchorIntelligence)
    val targetOverride = IntelligenceType.fromCode(student.teacherTargetIntelligence)
    AlertDialog(
      onDismissRequest = { showMiProfileDialog = false },
      title = { Text("${student.avatar} ${mi.miSectionTitle}") },
      text = {
        Column(
          modifier = Modifier.verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = mi.miProfileSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (student.teacherAdaptationNote.isNotBlank()) {
            Surface(
              shape = MaterialTheme.shapes.small,
              color = MaterialTheme.colorScheme.secondaryContainer,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "👩‍🏫 ${student.teacherAdaptationNote}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(10.dp),
              )
            }
          }
          MultipleIntelligencesProfileCard(
            profile = profile,
            lang = lang,
            compact = false,
            highlightAnchor = anchorOverride,
            highlightTarget = targetOverride,
          )
        }
      },
      confirmButton = {
        TextButton(onClick = { showMiProfileDialog = false }) { Text(s.close) }
      },
    )
  }

  if (showProjectMissionDialog && student != null && missionState != null) {
    StudentProjectMissionDialog(
      lang = lang,
      missionState = missionState,
      student = student,
      onCompletePhaseBonus = onCompleteProjectPhaseBonus,
      onDismiss = { showProjectMissionDialog = false },
    )
  }

  if (showCourseDiagnosticDialog && student != null && missionState != null) {
    StudentCourseDiagnosticDialog(
      lang = lang,
      missionState = missionState,
      student = student,
      onSubmitDiagnostic = onSubmitCourseDiagnostic,
      onDismiss = { showCourseDiagnosticDialog = false },
    )
  }
}

@Composable
private fun HintsPanel(lang: AppLang, hints: List<String>) {
  val s = KairosStrings.ui(lang)
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      hints.forEachIndexed { idx, text ->
        Column {
          Text(
            text = s.hintLevelLabel.format(idx + 1),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(text = text, style = MaterialTheme.typography.bodyMedium)
        }
      }
    }
  }
}

@Composable
private fun ActiveBreakScreen(
  lang: AppLang,
  challengeText: String,
  onDone: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val s = KairosStrings.ui(lang)
  BackHandler(onBack = onDone)
  var secondsLeft by remember { mutableIntStateOf(30) }
  LaunchedEffect(Unit) {
    while (secondsLeft > 0) {
      delay(1000L)
      secondsLeft--
    }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 560.dp)
        .verticalScroll(rememberScrollState())
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_active_break),
        contentDescription = s.activeBreakTitle,
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .fillMaxWidth()
          .height(210.dp)
          .clip(MaterialTheme.shapes.large),
      )

      Text(
        text = s.activeBreakTitle,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.tertiary,
      )
      Text(
        text = s.activeBreakDesc,
        style = MaterialTheme.typography.bodyLarge,
      )

      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = s.screenFreeTitle,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
          )
          Text(
            text = challengeText,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
          )
        }
      }

      Text(
        text = "${secondsLeft}s",
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.primary,
      )

      Button(
        onClick = onDone,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 54.dp)
          .testTag("active_break_done_button"),
      ) {
        Text(s.breakDoneButton, style = MaterialTheme.typography.titleMedium)
      }
    }
  }
}
