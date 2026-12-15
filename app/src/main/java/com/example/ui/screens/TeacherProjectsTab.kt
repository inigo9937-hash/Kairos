package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.i18n.CurriculumStrings
import com.example.domain.i18n.KairosStrings
import com.example.domain.i18n.MultipleIntelligencesStrings
import com.example.domain.i18n.TeacherSuiteStrings
import com.example.domain.model.AppLang
import com.example.domain.model.CurriculumSubject
import com.example.domain.model.GradeCourse
import com.example.domain.model.TransversalAxis
import com.example.domain.model.TransversalProject
import com.example.ui.components.ExportHelper
import com.example.ui.theme.MasteryHigh
import com.example.ui.theme.MasteryHighBg
import com.example.ui.viewmodel.TeacherClassroomState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeacherProjectsTab(
  lang: AppLang,
  state: TeacherClassroomState,
  selectedCourse: GradeCourse,
  selectedAxis: TransversalAxis,
  selectedSubjects: List<CurriculumSubject>,
  draftProject: TransversalProject,
  onSelectCourse: (GradeCourse) -> Unit,
  onApplyCourseToClassroom: (GradeCourse) -> Unit,
  onSelectAxis: (TransversalAxis) -> Unit,
  onToggleSubject: (CurriculumSubject) -> Unit,
  onRegenerateBlueprint: () -> Unit,
  onSaveProject: (TransversalProject) -> Unit,
  onActivateProject: (String) -> Unit,
  onSaveProjectEvaluation: (projectId: String, studentId: String, levels: Map<Int, Int>, note: String) -> Unit,
  onLoadProject: (TransversalProject) -> Unit,
  onDeleteProject: (String) -> Unit,
) {
  val cs = CurriculumStrings.ui(lang)
  val ts = TeacherSuiteStrings.ui(lang)
  val context = LocalContext.current
  val classCode = state.activeClassroom?.code ?: "DEMO5B"
  val classroomCourse = state.activeClassroom?.let { GradeCourse.fromCode(it.gradeCourse) } ?: GradeCourse.EP_5
  var evaluatingProject by remember { mutableStateOf<TransversalProject?>(null) }

  var titleText by remember(draftProject.id, draftProject.course, draftProject.axis, draftProject.subjects, lang) {
    mutableStateOf(draftProject.title)
  }
  var drivingQuestionText by remember(draftProject.id, draftProject.course, draftProject.axis, draftProject.subjects, lang) {
    mutableStateOf(draftProject.drivingQuestion)
  }
  var finalProductText by remember(draftProject.id, draftProject.course, draftProject.axis, draftProject.subjects, lang) {
    mutableStateOf(draftProject.finalProduct)
  }
  var sessionsCount by remember(draftProject.id, draftProject.course, draftProject.axis, draftProject.subjects) {
    mutableIntStateOf(draftProject.sessionsCount)
  }
  var showSavedFeedback by remember { mutableStateOf(false) }

  LaunchedEffect(draftProject.id, draftProject.course, draftProject.axis, draftProject.subjects) {
    showSavedFeedback = false
  }

  val editedDraft = remember(draftProject, titleText, drivingQuestionText, finalProductText, sessionsCount) {
    draftProject.copy(
      title = titleText.ifBlank { draftProject.title },
      drivingQuestion = drivingQuestionText.ifBlank { draftProject.drivingQuestion },
      finalProduct = finalProductText.ifBlank { draftProject.finalProduct },
      sessionsCount = sessionsCount.coerceIn(2, 24),
    )
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Header + Decreto 77/2023 context
    item {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Rounded.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(
              text = cs.studioTitle,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Text(
            text = cs.studioSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface,
          ) {
            Text(
              text = "${cs.classroomCourseLabel}: ${CurriculumStrings.courseShortName(classroomCourse, lang)} · ${CurriculumStrings.cycleName(classroomCourse.cycle, lang)}",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }
      }
    }

    // Step 1: Grade/Course picker (1º EP - 4º ESO)
    item {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = cs.courseSelectorLabel,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            if (selectedCourse != classroomCourse) {
              TextButton(
                onClick = { onApplyCourseToClassroom(selectedCourse) },
                modifier = Modifier.testTag("apply_course_to_class_button"),
              ) {
                Text(cs.applyCourseToClass)
              }
            }
          }
          Text(
            text = "${CurriculumStrings.stageName(selectedCourse.stage, lang)} · ${CurriculumStrings.cycleName(selectedCourse.cycle, lang)}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            GradeCourse.entries.forEach { course ->
              FilterChip(
                selected = selectedCourse == course,
                onClick = { onSelectCourse(course) },
                label = { Text(CurriculumStrings.courseShortName(course, lang)) },
                modifier = Modifier
                  .defaultMinSize(minHeight = 44.dp)
                  .testTag("project_course_${course.code.lowercase()}"),
              )
            }
          }

          HorizontalDivider()

          // Step 2: Transversal Axis
          Text(
            text = cs.axisSelectorLabel,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            TransversalAxis.entries.forEach { axis ->
              FilterChip(
                selected = selectedAxis == axis,
                onClick = { onSelectAxis(axis) },
                label = { Text("${axis.emoji} ${CurriculumStrings.axisName(axis, lang)}") },
                modifier = Modifier
                  .defaultMinSize(minHeight = 44.dp)
                  .testTag("project_axis_${axis.code}"),
              )
            }
          }

          HorizontalDivider()

          // Step 3: Course-filtered subjects
          Text(
            text = cs.subjectsSelectorLabel,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = cs.minSubjectsHint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            selectedCourse.subjects.forEach { subj ->
              FilterChip(
                selected = subj in selectedSubjects,
                onClick = { onToggleSubject(subj) },
                label = { Text("${subj.emoji} ${CurriculumStrings.subjectName(subj, lang)}") },
                modifier = Modifier
                  .defaultMinSize(minHeight = 44.dp)
                  .testTag("project_subject_${subj.code}"),
              )
            }
          }
        }
      }
    }

    // Customizable Anexo V Blueprint Card
    item {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = cs.customizeSectionTitle,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.weight(1f),
            )
            AssistChip(
              onClick = onRegenerateBlueprint,
              leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
              label = { Text(cs.regenerateBlueprint) },
              modifier = Modifier.defaultMinSize(minHeight = 44.dp),
            )
          }

          OutlinedTextField(
            value = titleText,
            onValueChange = { titleText = it },
            label = { Text(cs.projectTitleLabel) },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("project_title_input"),
          )
          OutlinedTextField(
            value = drivingQuestionText,
            onValueChange = { drivingQuestionText = it },
            label = { Text(cs.drivingQuestionLabel) },
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = finalProductText,
            onValueChange = { finalProductText = it },
            label = { Text(cs.finalProductLabel) },
            modifier = Modifier.fillMaxWidth(),
          )

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(text = cs.sessionsLabel, style = MaterialTheme.typography.labelLarge)
            listOf(6, 8, 10, 12).forEach { count ->
              FilterChip(
                selected = sessionsCount == count,
                onClick = { sessionsCount = count },
                label = { Text("$count") },
                modifier = Modifier.defaultMinSize(minHeight = 44.dp),
              )
            }
          }

          // Key Competences pills
          Text(
            text = cs.keyCompetencesLabel,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            editedDraft.keyCompetences.forEach { kc ->
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
              ) {
                Text(
                  text = CurriculumStrings.competenceLabel(kc, lang),
                  style = MaterialTheme.typography.labelMedium,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }
          }

          // Course-adapted Stage Objectives, Specific Competencies, Criteria, Saberes Basicos
          CurriculumBulletSection(cs.stageObjectivesLabel, editedDraft.stageObjectives)
          CurriculumBulletSection(cs.specificCompetenciesLabel, editedDraft.specificCompetencies)
          CurriculumBulletSection(cs.evaluationCriteriaLabel, editedDraft.evaluationCriteria)
          CurriculumBulletSection(cs.saberesBasicosLabel, editedDraft.saberesBasicos)

          // Anexo V 3-Phase Teaching Sequence
          Text(
            text = cs.sequenceTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          PhaseBox(cs.phaseInitialLabel, editedDraft.phaseInitial)
          PhaseBox(cs.phaseDevelopmentLabel, editedDraft.phaseDevelopment)
          PhaseBox(cs.phaseFinalLabel, editedDraft.phaseFinal)

          PhaseBox(cs.duaMeasuresLabel, editedDraft.duaMeasures)
          PhaseBox(cs.evaluationInstrumentsLabel, editedDraft.evaluationInstruments)

          // Multiple Intelligences Team Roles
          Text(
            text = cs.miRolesTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            editedDraft.miTeamRoles.forEach { (type, roleDesc) ->
              val iName = MultipleIntelligencesStrings.intelligenceName(type, lang)
              Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "${type.emoji} $iName: $roleDesc",
                  style = MaterialTheme.typography.bodySmall,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                )
              }
            }
          }

          if (showSavedFeedback) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MasteryHighBg,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = cs.projectSavedBanner,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MasteryHigh,
                modifier = Modifier.padding(10.dp),
              )
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = {
                onSaveProject(editedDraft)
                showSavedFeedback = true
              },
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
                .testTag("save_transversal_project_button"),
            ) {
              Icon(Icons.Rounded.BookmarkAdd, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text(cs.saveProjectButton)
            }
            OutlinedButton(
              onClick = {
                val html = ExportHelper.transversalProjectToHtml(classCode, editedDraft, lang)
                ExportHelper.printHtmlDocument(context, "KAIROS_PROY_${editedDraft.course.code}", html)
              },
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("print_transversal_project_button"),
            ) {
              Icon(Icons.Rounded.Print, contentDescription = null)
              Spacer(Modifier.width(4.dp))
              Text("PDF")
            }
            OutlinedButton(
              onClick = {
                val html = ExportHelper.transversalProjectToHtml(classCode, editedDraft, lang)
                ExportHelper.shareTextFile(
                  context,
                  "kairos_proyecto_${editedDraft.course.code}.html",
                  "text/html",
                  html,
                  cs.shareProjectHtml,
                )
              },
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("share_transversal_project_button"),
            ) {
              Icon(Icons.Rounded.Share, contentDescription = null)
            }
          }
        }
      }
    }

    // Saved classroom projects
    item {
      Text(
        text = cs.savedProjectsTitle,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
    }

    if (state.savedProjects.isEmpty()) {
      item {
        Text(
          text = cs.noSavedProjects,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    } else {
      items(state.savedProjects, key = { it.id }) { proj ->
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${proj.axis.emoji} ${proj.title}",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = "${CurriculumStrings.courseShortName(proj.course, lang)} · ${CurriculumStrings.axisName(proj.axis, lang)} · ${proj.sessionsCount} ses. · ${KairosStrings.shortDate(proj.createdAt, lang)}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              IconButton(
                onClick = { onDeleteProject(proj.id) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
              ) {
                Icon(Icons.Rounded.Delete, contentDescription = cs.deleteProject)
              }
            }
            val evalCount = state.projectEvaluations.count { it.projectId == proj.id }
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              if (proj.isActiveForClass) {
                Surface(shape = RoundedCornerShape(10.dp), color = MasteryHighBg) {
                  Text(
                    text = "✓ ${ts.activeProjectBadge}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MasteryHigh,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  )
                }
              }
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
              ) {
                Text(
                  text = ts.evaluatedCountLabel.format(evalCount),
                  style = MaterialTheme.typography.labelMedium,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
              }
            }
            Text(
              text = proj.drivingQuestion,
              style = MaterialTheme.typography.bodyMedium,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              if (!proj.isActiveForClass) {
                Button(
                  onClick = { onActivateProject(proj.id) },
                  modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .testTag("activate_project_${proj.id}"),
                ) {
                  Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                  Spacer(Modifier.width(6.dp))
                  Text(ts.activateProjectButton)
                }
              }
              Button(
                onClick = { evaluatingProject = proj },
                modifier = Modifier
                  .defaultMinSize(minHeight = 44.dp)
                  .testTag("evaluate_project_${proj.id}"),
              ) {
                Icon(Icons.Rounded.FactCheck, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(ts.evaluateRubricButton)
              }
              OutlinedButton(
                onClick = { onLoadProject(proj) },
                modifier = Modifier.defaultMinSize(minHeight = 44.dp),
              ) {
                Icon(Icons.Rounded.Edit, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(cs.loadIntoStudio)
              }
              OutlinedButton(
                onClick = {
                  val html = ExportHelper.transversalProjectToHtml(classCode, proj, lang)
                  ExportHelper.printHtmlDocument(context, "KAIROS_PROY_${proj.course.code}", html)
                },
                modifier = Modifier.defaultMinSize(minHeight = 44.dp),
              ) {
                Icon(Icons.Rounded.Print, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(cs.printProjectPdf)
              }
            }
          }
        }
      }
    }

    item { Spacer(Modifier.height(20.dp)) }
  }

  val activeEvalProj = evaluatingProject
  if (activeEvalProj != null) {
    TeacherProjectRubricDialog(
      lang = lang,
      classCode = classCode,
      project = activeEvalProj,
      students = state.students,
      evaluations = state.projectEvaluations,
      onSaveEvaluation = { studentId, levels, note ->
        onSaveProjectEvaluation(activeEvalProj.id, studentId, levels, note)
      },
      onDismiss = { evaluatingProject = null },
    )
  }
}

@Composable
private fun CurriculumBulletSection(title: String, items: List<String>) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
    )
    items.forEach { line ->
      Text(
        text = "• $line",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun PhaseBox(label: String, content: String) {
  Surface(
    shape = MaterialTheme.shapes.small,
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = content,
        style = MaterialTheme.typography.bodySmall,
      )
    }
  }
}
