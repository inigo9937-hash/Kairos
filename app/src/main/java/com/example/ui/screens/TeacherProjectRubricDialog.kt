package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.StudentEntity
import com.example.domain.i18n.KairosStrings
import com.example.domain.i18n.TeacherSuiteStrings
import com.example.domain.model.AppLang
import com.example.domain.model.ProjectEvaluationRecord
import com.example.domain.model.TransversalProject
import com.example.ui.components.ExportHelper
import com.example.ui.theme.MasteryHigh
import com.example.ui.theme.MasteryHighBg

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeacherProjectRubricDialog(
  lang: AppLang,
  classCode: String,
  project: TransversalProject,
  students: List<StudentEntity>,
  evaluations: List<ProjectEvaluationRecord>,
  onSaveEvaluation: (studentId: String, levels: Map<Int, Int>, evidenceNote: String) -> Unit,
  onDismiss: () -> Unit,
) {
  val ts = TeacherSuiteStrings.ui(lang)
  val s = KairosStrings.ui(lang)
  val context = LocalContext.current
  val evalsByStudent = remember(evaluations, project.id) {
    evaluations.filter { it.projectId == project.id }.associateBy { it.studentId }
  }
  var selectedStudentId by remember(project.id, students) {
    mutableStateOf(students.firstOrNull { it.isCalibrated }?.id ?: students.firstOrNull()?.id.orEmpty())
  }
  val existing = evalsByStudent[selectedStudentId]
  val levels = remember(selectedStudentId, existing) {
    mutableStateMapOf<Int, Int>().apply {
      project.evaluationCriteria.indices.forEach { idx ->
        put(idx, existing?.criteriaLevels?.get(idx) ?: 3)
      }
    }
  }
  var note by remember(selectedStudentId, existing) {
    mutableStateOf(existing?.evidenceNote.orEmpty())
  }
  var showSaved by remember(selectedStudentId) { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(ts.rubricDialogTitle) },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 460.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = project.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(text = ts.selectStudentForEval, style = MaterialTheme.typography.labelLarge)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          students.take(12).forEach { st ->
            val hasEval = evalsByStudent.containsKey(st.id)
            FilterChip(
              selected = st.id == selectedStudentId,
              onClick = {
                selectedStudentId = st.id
                showSaved = false
              },
              label = { Text(if (hasEval) "${st.avatar} ${st.studentCode} ✓" else "${st.avatar} ${st.studentCode}") },
              modifier = Modifier.defaultMinSize(minHeight = 40.dp),
            )
          }
        }

        project.evaluationCriteria.forEachIndexed { idx, criterion ->
          Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "C${idx + 1}. $criterion",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                ts.rubricLevels.forEachIndexed { lvlIdx, label ->
                  val lvl = lvlIdx + 1
                  FilterChip(
                    selected = levels[idx] == lvl,
                    onClick = {
                      levels[idx] = lvl
                      showSaved = false
                    },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.defaultMinSize(minHeight = 36.dp),
                  )
                }
              }
            }
          }
        }

        OutlinedTextField(
          value = note,
          onValueChange = { note = it; showSaved = false },
          label = { Text(ts.evidenceNoteLabel) },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("rubric_evidence_input"),
        )

        if (showSaved) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MasteryHighBg,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = ts.evaluationSavedBanner,
              color = MasteryHigh,
              fontWeight = FontWeight.Bold,
              style = MaterialTheme.typography.labelLarge,
              modifier = Modifier.padding(8.dp),
            )
          }
        }
      }
    },
    confirmButton = {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedButton(
          onClick = {
            val html = ExportHelper.projectEvaluationsToHtml(classCode, project, students, evaluations, lang)
            ExportHelper.printHtmlDocument(context, "KAIROS_ACTA_${project.course.code}", html)
          },
          modifier = Modifier.defaultMinSize(minHeight = 48.dp),
        ) {
          Icon(Icons.Rounded.Print, contentDescription = null)
          Spacer(Modifier.width(4.dp))
          Text(ts.exportEvalActa)
        }
        Button(
          onClick = {
            if (selectedStudentId.isNotBlank()) {
              onSaveEvaluation(selectedStudentId, levels.toMap(), note)
              showSaved = true
            }
          },
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("save_rubric_evaluation_button"),
        ) {
          Text(ts.saveEvaluationButton)
        }
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(s.close) }
    },
  )
}
