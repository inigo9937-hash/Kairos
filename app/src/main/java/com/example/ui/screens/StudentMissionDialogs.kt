package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.StudentEntity
import com.example.domain.i18n.CurriculumStrings
import com.example.domain.i18n.KairosStrings
import com.example.domain.i18n.MultipleIntelligencesStrings
import com.example.domain.i18n.TeacherSuiteStrings
import com.example.domain.model.AppLang
import com.example.domain.model.CourseDiagnosticSummary
import com.example.domain.model.IntelligenceProfile
import com.example.ui.theme.MasteryHigh
import com.example.ui.theme.MasteryHighBg
import com.example.ui.viewmodel.StudentMissionState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentProjectMissionDialog(
  lang: AppLang,
  missionState: StudentMissionState,
  student: StudentEntity,
  onCompletePhaseBonus: () -> Unit,
  onDismiss: () -> Unit,
) {
  val ts = TeacherSuiteStrings.ui(lang)
  val cs = CurriculumStrings.ui(lang)
  val ks = KairosStrings.ui(lang)
  val project = missionState.activeProject
  val completedPhases = remember(student.id, project?.id) { mutableStateMapOf<Int, Boolean>() }
  val profile = IntelligenceProfile.fromCsv(student.miScoresCsv)
  val domMi = profile.dominant

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = project?.title ?: ts.studentMissionTitle,
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (project == null) {
          Text(
            text = cs.noSavedProjects,
            style = MaterialTheme.typography.bodyMedium,
          )
        } else {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            AssistChip(
              onClick = {},
              label = { Text(CurriculumStrings.courseShortName(project.course, lang)) },
            )
            AssistChip(
              onClick = {},
              label = {
                Text("${project.axis.emoji} ${CurriculumStrings.axisName(project.axis, lang)}")
              },
            )
          }

          Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = cs.drivingQuestionLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = project.drivingQuestion,
                style = MaterialTheme.typography.bodyMedium,
              )
              Text(
                text = "${cs.finalProductLabel}: ${project.finalProduct}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }

          if (missionState.personalRole.isNotBlank()) {
            Surface(
              shape = MaterialTheme.shapes.small,
              color = MaterialTheme.colorScheme.secondaryContainer,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = "${domMi.emoji} ${ts.myRoleTitle} (${MultipleIntelligencesStrings.intelligenceName(domMi, lang)})",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                  text = missionState.personalRole,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
            }
          }

          val team = missionState.assignedTeam
          if (team != null) {
            Card(
              shape = MaterialTheme.shapes.medium,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = "${ts.myTeamTitle} · #${team.groupNumber}",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = team.feedbackPrompt,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  team.members.forEach { member ->
                    AssistChip(
                      onClick = {},
                      label = {
                        Text("${member.avatar} ${member.studentCode} · ${member.dominantIntelligence.emoji}")
                      },
                    )
                  }
                }
              }
            }
          }

          Text(
            text = "${ts.phaseChecklistTitle} (${ts.completePhaseBonus})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )

          val phases = listOf(
            cs.phaseInitialLabel to project.phaseInitial,
            cs.phaseDevelopmentLabel to project.phaseDevelopment,
            cs.phaseFinalLabel to project.phaseFinal,
          )
          phases.forEachIndexed { idx, (label, detail) ->
            val checked = completedPhases[idx] == true
            Surface(
              shape = MaterialTheme.shapes.small,
              color = if (checked) MasteryHighBg else MaterialTheme.colorScheme.surface,
              modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clickable(enabled = !checked) {
                  completedPhases[idx] = true
                  onCompletePhaseBonus()
                }
                .testTag("project_phase_check_$idx"),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Checkbox(
                  checked = checked,
                  onCheckedChange = { isNowChecked ->
                    if (isNowChecked && !checked) {
                      completedPhases[idx] = true
                      onCompletePhaseBonus()
                    }
                  },
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (checked) MasteryHigh else MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                  )
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier
          .defaultMinSize(minHeight = 48.dp)
          .testTag("close_project_mission_button"),
      ) {
        Text(ks.close)
      }
    },
  )
}

@Composable
fun StudentCourseDiagnosticDialog(
  lang: AppLang,
  missionState: StudentMissionState,
  student: StudentEntity,
  onSubmitDiagnostic: (Map<String, Int>) -> Unit,
  onDismiss: () -> Unit,
) {
  val ts = TeacherSuiteStrings.ui(lang)
  val ks = KairosStrings.ui(lang)
  val items = missionState.diagnosticItems
  val selections = remember(student.id, missionState.classroomCourse) {
    mutableStateMapOf<String, Int>()
  }
  var submittedNow by remember(student.id, missionState.classroomCourse) {
    mutableStateOf(false)
  }
  val savedSummary = CourseDiagnosticSummary.decode(student.courseDiagnosticSummary)

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "${ts.courseDiagnosticTitle} (${CurriculumStrings.courseShortName(missionState.classroomCourse, lang)})",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (savedSummary != null) {
          Surface(
            shape = MaterialTheme.shapes.small,
            color = MasteryHighBg,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("diagnostic_saved_score_banner"),
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = ts.diagnosticScoreBanner.format(savedSummary.correctCount, savedSummary.totalQuestions),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MasteryHigh,
              )
              Text(
                text = savedSummary.masteryByCompetence.entries.joinToString(" · ") {
                  "${it.key.code}: ${it.value}%"
                },
                style = MaterialTheme.typography.labelMedium,
              )
            }
          }
        }

        items.forEachIndexed { idx, item ->
          Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "${idx + 1}. ${CurriculumStrings.competenceLabel(item.competence, lang)}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = item.prompt,
                style = MaterialTheme.typography.bodyMedium,
              )
              item.options.forEachIndexed { optIdx, optLabel ->
                val isSelected = selections[item.id] == optIdx
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable { selections[item.id] = optIdx }
                    .padding(vertical = 2.dp)
                    .testTag("diag_q${idx}_opt$optIdx"),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  RadioButton(
                    selected = isSelected,
                    onClick = { selections[item.id] = optIdx },
                  )
                  Text(
                    text = optLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }
          }
        }

        Button(
          onClick = {
            onSubmitDiagnostic(selections.toMap())
            submittedNow = true
          },
          enabled = selections.size == items.size && items.isNotEmpty(),
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .testTag("submit_course_diagnostic_button"),
        ) {
          Text(ts.diagnosticSubmitButton)
        }

        if (submittedNow && savedSummary != null) {
          Text(
            text = "✓ ${ts.diagnosticScoreBanner.format(savedSummary.correctCount, savedSummary.totalQuestions)}",
            style = MaterialTheme.typography.labelLarge,
            color = MasteryHigh,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier
          .defaultMinSize(minHeight = 48.dp)
          .testTag("close_course_diagnostic_button"),
      ) {
        Text(ks.close)
      }
    },
  )
}
