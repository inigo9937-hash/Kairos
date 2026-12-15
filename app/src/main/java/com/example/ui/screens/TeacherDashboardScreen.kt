package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MasteryEntity
import com.example.data.local.StudentEntity
import com.example.domain.engine.BktEngine
import com.example.domain.i18n.CurriculumStrings
import com.example.domain.i18n.ExerciseContentStrings
import com.example.domain.i18n.KairosStrings
import com.example.domain.i18n.MultipleIntelligencesStrings
import com.example.domain.i18n.TeacherSuiteStrings
import com.example.domain.model.AlertSeverity
import com.example.domain.model.AppLang
import com.example.domain.model.CurriculumSubject
import com.example.domain.model.DuaLevel
import com.example.domain.model.DuaSupportFlag
import com.example.domain.model.DuaWorksheet
import com.example.domain.model.GradeCourse
import com.example.domain.model.IntelligenceProfile
import com.example.domain.model.IntelligenceType
import com.example.domain.model.SkillId
import com.example.domain.model.TransversalAxis
import com.example.domain.model.TransversalProject
import com.example.ui.components.ExportHelper
import com.example.ui.components.FractionVisualCard
import com.example.ui.components.MultipleIntelligencesProfileCard
import com.example.ui.theme.MasteryHigh
import com.example.ui.theme.MasteryHighBg
import com.example.ui.theme.MasteryLow
import com.example.ui.theme.MasteryLowBg
import com.example.ui.theme.MasteryMid
import com.example.ui.theme.MasteryMidBg
import com.example.ui.theme.MasteryUncalibrated
import com.example.ui.theme.MasteryUncalibratedBg
import com.example.ui.viewmodel.TeacherClassroomState
import kotlinx.coroutines.launch

private enum class TeacherTab {
  HEATMAP,
  ALERTS,
  GROUPS,
  WORKSHEETS,
  PROJECTS,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeacherDashboardScreen(
  lang: AppLang,
  state: TeacherClassroomState,
  worksheet: DuaWorksheet,
  duaLevel: DuaLevel,
  duaSkill: SkillId,
  duaIntelligence: IntelligenceType?,
  teamSize: Int,
  teamFocusSkill: SkillId,
  projectCourse: GradeCourse,
  projectAxis: TransversalAxis,
  projectSubjects: List<CurriculumSubject>,
  projectDraft: TransversalProject,
  onSelectClassroom: (String) -> Unit,
  onCreateClassroom: (String, GradeCourse) -> Unit,
  onUpdateClassroomCourse: (GradeCourse) -> Unit,
  onAddStudent: () -> Unit,
  onOpenStudentDetail: (String) -> Unit,
  onSelectDuaLevel: (DuaLevel) -> Unit,
  onSelectDuaSkill: (SkillId) -> Unit,
  onSelectDuaIntelligence: (IntelligenceType?) -> Unit,
  onSelectTeamSize: (Int) -> Unit,
  onSelectTeamFocusSkill: (SkillId) -> Unit,
  onSelectProjectCourse: (GradeCourse) -> Unit,
  onSelectProjectAxis: (TransversalAxis) -> Unit,
  onToggleProjectSubject: (CurriculumSubject) -> Unit,
  onRegenerateProjectDraft: () -> Unit,
  onSaveProject: (TransversalProject) -> Unit,
  onActivateProject: (String) -> Unit,
  onSaveProjectEvaluation: (projectId: String, studentId: String, levels: Map<Int, Int>, note: String) -> Unit,
  onLoadProject: (TransversalProject) -> Unit,
  onDeleteProject: (String) -> Unit,
  onExportCsv: suspend () -> String,
  onExportJson: suspend () -> String,
  modifier: Modifier = Modifier,
) {
  val s = KairosStrings.ui(lang)
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var currentTab by remember { mutableStateOf(TeacherTab.HEATMAP) }
  var showNewClassDialog by remember { mutableStateOf(false) }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val useRail = maxWidth >= 700.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useRail) {
        NavigationRail(modifier = Modifier.fillMaxHeight()) {
          TeacherTab.entries.forEach { tab ->
            NavigationRailItem(
              selected = currentTab == tab,
              onClick = { currentTab = tab },
              icon = { Icon(tabIcon(tab), contentDescription = null) },
              label = { Text(tabLabel(tab, lang), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            )
          }
        }
      }

      Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
        // Classroom toolbar
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              state.classrooms.forEach { cls ->
                val clsCourse = GradeCourse.fromCode(cls.gradeCourse)
                FilterChip(
                  selected = cls.id == state.activeClassroom?.id,
                  onClick = { onSelectClassroom(cls.id) },
                  label = { Text("${cls.code} · ${cls.name} (${CurriculumStrings.courseShortName(clsCourse, lang)})") },
                  modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                )
              }
              AssistChip(
                onClick = { showNewClassDialog = true },
                leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                label = { Text(s.newClassroom) },
                modifier = Modifier
                  .defaultMinSize(minHeight = 44.dp)
                  .testTag("new_classroom_button"),
              )
            }

            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              AssistChip(
                onClick = onAddStudent,
                leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                label = { Text(s.addStudent) },
                modifier = Modifier
                  .defaultMinSize(minHeight = 44.dp)
                  .testTag("add_student_button"),
              )
              AssistChip(
                onClick = {
                  val code = state.activeClassroom?.code ?: "DEMO5B"
                  val html = ExportHelper.pinCardsToHtml(code, state.students, lang)
                  ExportHelper.printHtmlDocument(context, "KAIROS_PIN_$code", html)
                },
                leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
                label = { Text(s.printPinCards) },
                modifier = Modifier
                  .defaultMinSize(minHeight = 44.dp)
                  .testTag("print_pin_cards_button"),
              )
              AssistChip(
                onClick = {
                  scope.launch {
                    val csv = onExportCsv()
                    val code = state.activeClassroom?.code ?: "DEMO5B"
                    ExportHelper.shareTextFile(context, "kairos_$code.csv", "text/csv", csv, s.exportCsv)
                  }
                },
                leadingIcon = { Icon(Icons.Rounded.Download, contentDescription = null) },
                label = { Text(s.exportCsv) },
                modifier = Modifier
                  .defaultMinSize(minHeight = 44.dp)
                  .testTag("export_csv_button"),
              )
              AssistChip(
                onClick = {
                  scope.launch {
                    val json = onExportJson()
                    val code = state.activeClassroom?.code ?: "DEMO5B"
                    ExportHelper.shareTextFile(context, "kairos_events_$code.json", "application/json", json, s.exportJson)
                  }
                },
                leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null) },
                label = { Text(s.exportJson) },
                modifier = Modifier
                  .defaultMinSize(minHeight = 44.dp)
                  .testTag("export_json_button"),
              )
            }
          }
        }

        // Main tab body
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
          when (currentTab) {
            TeacherTab.HEATMAP -> HeatmapTab(
              lang = lang,
              state = state,
              onOpenStudentDetail = onOpenStudentDetail,
            )
            TeacherTab.ALERTS -> AlertsTab(
              lang = lang,
              state = state,
              onOpenStudentDetail = onOpenStudentDetail,
              onAssignSupportSheet = {
                onSelectDuaLevel(DuaLevel.SUPPORT)
                currentTab = TeacherTab.WORKSHEETS
              },
            )
            TeacherTab.GROUPS -> GroupsTab(
              lang = lang,
              state = state,
              teamSize = teamSize,
              teamFocusSkill = teamFocusSkill,
              onSelectTeamSize = onSelectTeamSize,
              onSelectTeamFocusSkill = onSelectTeamFocusSkill,
              onOpenStudentDetail = onOpenStudentDetail,
            )
            TeacherTab.WORKSHEETS -> WorksheetsTab(
              lang = lang,
              worksheet = worksheet,
              duaLevel = duaLevel,
              duaSkill = duaSkill,
              duaIntelligence = duaIntelligence,
              onSelectLevel = onSelectDuaLevel,
              onSelectSkill = onSelectDuaSkill,
              onSelectIntelligence = onSelectDuaIntelligence,
            )
            TeacherTab.PROJECTS -> TeacherProjectsTab(
              lang = lang,
              state = state,
              selectedCourse = projectCourse,
              selectedAxis = projectAxis,
              selectedSubjects = projectSubjects,
              draftProject = projectDraft,
              onSelectCourse = onSelectProjectCourse,
              onApplyCourseToClassroom = onUpdateClassroomCourse,
              onSelectAxis = onSelectProjectAxis,
              onToggleSubject = onToggleProjectSubject,
              onRegenerateBlueprint = onRegenerateProjectDraft,
              onSaveProject = onSaveProject,
              onActivateProject = onActivateProject,
              onSaveProjectEvaluation = onSaveProjectEvaluation,
              onLoadProject = onLoadProject,
              onDeleteProject = onDeleteProject,
            )
          }
        }

        if (!useRail) {
          NavigationBar(modifier = Modifier.navigationBarsPadding()) {
            TeacherTab.entries.forEach { tab ->
              NavigationBarItem(
                selected = currentTab == tab,
                onClick = { currentTab = tab },
                icon = { Icon(tabIcon(tab), contentDescription = null) },
                label = {
                  Text(
                    text = tabLabel(tab, lang),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                modifier = Modifier.testTag("teacher_tab_${tab.name.lowercase()}"),
              )
            }
          }
        }
      }
    }
  }

  if (showNewClassDialog) {
    var newName by remember { mutableStateOf("") }
    var selectedNewCourse by remember { mutableStateOf(projectCourse) }
    val cs = CurriculumStrings.ui(lang)
    AlertDialog(
      onDismissRequest = { showNewClassDialog = false },
      title = { Text(s.newClassroom) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = newName,
            onValueChange = { newName = it },
            label = { Text(s.classroomNameLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          Text(
            text = cs.classroomCourseLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            GradeCourse.entries.forEach { course ->
              FilterChip(
                selected = selectedNewCourse == course,
                onClick = { selectedNewCourse = course },
                label = { Text(CurriculumStrings.courseShortName(course, lang)) },
                modifier = Modifier.defaultMinSize(minHeight = 40.dp),
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (newName.isNotBlank()) {
              onCreateClassroom(newName, selectedNewCourse)
              showNewClassDialog = false
            }
          },
        ) { Text(s.confirm) }
      },
      dismissButton = {
        TextButton(onClick = { showNewClassDialog = false }) { Text(s.cancel) }
      },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeatmapTab(
  lang: AppLang,
  state: TeacherClassroomState,
  onOpenStudentDetail: (String) -> Unit,
) {
  val s = KairosStrings.ui(lang)
  val ts = TeacherSuiteStrings.ui(lang)
  val calibratedCount = state.students.count { it.isCalibrated }
  var showClassRadar by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      // Classroom Intelligence Radiography Card
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
        modifier = Modifier
          .fillMaxWidth()
          .clickable { showClassRadar = !showClassRadar }
          .testTag("class_radiography_card"),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = ts.classRadiographyTitle,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surface,
            ) {
              Text(
                text = ts.calibratedCountLabel.format(calibratedCount, state.students.size),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }
          val top2 = state.classAverageMiProfile.topStrengths(2)
          val growth = state.classAverageMiProfile.growthTargets(1).firstOrNull()
          Text(
            text = buildString {
              append(top2.joinToString(" · ") { "${it.emoji} ${MultipleIntelligencesStrings.intelligenceName(it, lang)} (${state.classAverageMiProfile.scoreOf(it)})" })
              if (growth != null) {
                append("  |  🌱 ${MultipleIntelligencesStrings.intelligenceName(growth, lang)} (${state.classAverageMiProfile.scoreOf(growth)})")
              }
            },
            style = MaterialTheme.typography.bodySmall,
          )
          if (showClassRadar) {
            MultipleIntelligencesProfileCard(
              profile = state.classAverageMiProfile,
              lang = lang,
              compact = true,
            )
          }
        }
      }
      Spacer(Modifier.height(10.dp))
      // Legend + header row
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        LegendChip(s.masteredShort, MasteryHighBg, MasteryHigh)
        LegendChip(s.progressShort, MasteryMidBg, MasteryMid)
        LegendChip(s.supportShort, MasteryLowBg, MasteryLow)
        LegendChip(s.uncalibratedShort, MasteryUncalibratedBg, MasteryUncalibrated)
      }
      Spacer(Modifier.height(8.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = s.classroomSelector,
          style = MaterialTheme.typography.labelMedium,
          modifier = Modifier.weight(1.2f),
        )
        SkillId.entries.forEach { sk ->
          Text(
            text = sk.code,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(0.75f),
          )
        }
      }
    }

    items(state.students, key = { it.id }) { student ->
      HeatmapStudentRow(
        student = student,
        mastery = state.masteryByStudent[student.id].orEmpty(),
        onClick = { onOpenStudentDetail(student.id) },
      )
    }

    if (state.frequentErrors.isNotEmpty()) {
      item {
        Spacer(Modifier.height(8.dp))
        Card(
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = s.frequentErrorsTitle,
              style = MaterialTheme.typography.titleMedium,
            )
            state.frequentErrors.take(4).forEach { err ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = ExerciseContentStrings.errorShortName(err.pattern, lang),
                  style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                  text = "×${err.count}",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.secondary,
                )
              }
            }
          }
        }
        Spacer(Modifier.height(16.dp))
      }
    }
  }
}

@Composable
private fun HeatmapStudentRow(
  student: StudentEntity,
  mastery: Map<SkillId, MasteryEntity>,
  onClick: () -> Unit,
) {
  Surface(
    shape = MaterialTheme.shapes.small,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    modifier = Modifier
      .fillMaxWidth()
      .clip(MaterialTheme.shapes.small)
      .clickable(onClick = onClick)
      .defaultMinSize(minHeight = 50.dp)
      .testTag("heatmap_row_${student.studentCode}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val dominantEmoji = if (student.isCalibrated && student.miScoresCsv.isNotBlank()) {
        IntelligenceProfile.fromCsv(student.miScoresCsv).dominant.emoji
      } else {
        ""
      }
      val duaEmojis = DuaSupportFlag.parseCsv(student.duaFlagsCsv).joinToString("") { it.emoji }
      Text(
        text = buildString {
          append(student.avatar).append(" ").append(student.studentCode)
          if (dominantEmoji.isNotEmpty()) append(" ").append(dominantEmoji)
          if (duaEmojis.isNotEmpty()) append(" ").append(duaEmojis)
        },
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.weight(1.2f),
      )
      SkillId.entries.forEach { sk ->
        val p = if (!student.isCalibrated) null else (mastery[sk]?.pMastery ?: BktEngine.DEFAULT_P_INIT)
        val (bg, fg) = when {
          p == null -> MasteryUncalibratedBg to MasteryUncalibrated
          p >= BktEngine.MASTERY_THRESHOLD -> MasteryHighBg to MasteryHigh
          p >= BktEngine.SUPPORT_THRESHOLD -> MasteryMidBg to MasteryMid
          else -> MasteryLowBg to MasteryLow
        }
        Box(
          modifier = Modifier
            .weight(0.75f)
            .padding(horizontal = 2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(vertical = 6.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (p == null) "—" else "${(p * 100).toInt()}%",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = fg,
          )
        }
      }
    }
  }
}

@Composable
private fun AlertsTab(
  lang: AppLang,
  state: TeacherClassroomState,
  onOpenStudentDetail: (String) -> Unit,
  onAssignSupportSheet: () -> Unit,
) {
  val s = KairosStrings.ui(lang)
  if (state.alerts.isEmpty()) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Text(text = s.noAlertsMessage, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(24.dp))
    }
    return
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    items(state.alerts) { alert ->
      val isHigh = alert.severity == AlertSeverity.HIGH
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
          containerColor = if (isHigh) MasteryLowBg else MasteryMidBg,
        ),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${alert.studentCode} · ${KairosStrings.alertLabel(alert.type, lang)}",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = if (isHigh) MasteryLow else MasteryMid,
            )
          }
          if (alert.skillId != null) {
            Text(
              text = KairosStrings.skillName(alert.skillId, lang),
              style = MaterialTheme.typography.bodyMedium,
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
              onClick = { onOpenStudentDetail(alert.studentId) },
              modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) { Text(s.viewStudent) }
            OutlinedButton(
              onClick = onAssignSupportSheet,
              modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) { Text(s.assignSupport) }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GroupsTab(
  lang: AppLang,
  state: TeacherClassroomState,
  teamSize: Int,
  teamFocusSkill: SkillId,
  onSelectTeamSize: (Int) -> Unit,
  onSelectTeamFocusSkill: (SkillId) -> Unit,
  onOpenStudentDetail: (String) -> Unit,
) {
  val mi = MultipleIntelligencesStrings.ui(lang)
  val context = LocalContext.current
  var showComplementaryMode by remember { mutableStateOf(true) }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          FilterChip(
            selected = showComplementaryMode,
            onClick = { showComplementaryMode = true },
            label = { Text(mi.miGroupsModeComplementary) },
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("groups_mode_mi"),
          )
          FilterChip(
            selected = !showComplementaryMode,
            onClick = { showComplementaryMode = false },
            label = { Text(mi.miGroupsModeDua) },
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("groups_mode_dua"),
          )
        }

        if (showComplementaryMode) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(text = mi.miTeamSizeLabel, style = MaterialTheme.typography.labelLarge)
              listOf(3, 4).forEach { sz ->
                FilterChip(
                  selected = teamSize == sz,
                  onClick = { onSelectTeamSize(sz) },
                  label = { Text("$sz") },
                  modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                )
              }
            }
            OutlinedButton(
              onClick = {
                val code = state.activeClassroom?.code ?: "DEMO5B"
                val html = ExportHelper.complementaryGroupsToHtml(code, state.complementaryGroups, lang)
                ExportHelper.printHtmlDocument(context, "KAIROS_TEAMS_$code", html)
              },
              modifier = Modifier
                .defaultMinSize(minHeight = 44.dp)
                .testTag("print_complementary_teams_button"),
            ) {
              Icon(Icons.Rounded.Print, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text(mi.miPrintTeamsButton)
            }
          }

          Text(text = mi.miTeamFocusSkillLabel, style = MaterialTheme.typography.labelLarge)
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            SkillId.entries.forEach { sk ->
              FilterChip(
                selected = teamFocusSkill == sk,
                onClick = { onSelectTeamFocusSkill(sk) },
                label = { Text("${sk.code} · ${KairosStrings.skillName(sk, lang)}") },
                modifier = Modifier.defaultMinSize(minHeight = 44.dp),
              )
            }
          }
        }
      }
    }

    if (showComplementaryMode) {
      items(state.complementaryGroups, key = { it.groupNumber }) { team ->
        Card(
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = mi.miTeamTitle.format(team.groupNumber),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MasteryHighBg,
            ) {
              Text(
                text = mi.miComplementaryBadge.format(team.coveredIntelligences.size),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MasteryHigh,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
            Text(
              text = team.feedbackPrompt,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              team.members.forEach { m ->
                val intelName = MultipleIntelligencesStrings.intelligenceName(m.dominantIntelligence, lang)
                val roleTitle = MultipleIntelligencesStrings.cooperativeRoleTitle(m.dominantIntelligence, lang)
                Surface(
                  shape = MaterialTheme.shapes.small,
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .clickable { onOpenStudentDetail(m.studentId) }
                    .defaultMinSize(minHeight = 48.dp),
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = "${m.avatar} ${m.studentCode} · ${m.dominantIntelligence.emoji} $intelName",
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text = roleTitle,
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.primary,
                      fontWeight = FontWeight.SemiBold,
                    )
                  }
                }
              }
            }
          }
        }
      }
    } else {
      items(state.groups) { group ->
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
              text = "${KairosStrings.duaLevelName(group.level, lang)} · ${KairosStrings.skillName(group.focusSkill, lang)}",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = group.activityPrompt,
              style = MaterialTheme.typography.bodyLarge,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              group.studentCodes.forEach { code ->
                AssistChip(onClick = {}, label = { Text(code) })
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorksheetsTab(
  lang: AppLang,
  worksheet: DuaWorksheet,
  duaLevel: DuaLevel,
  duaSkill: SkillId,
  duaIntelligence: IntelligenceType?,
  onSelectLevel: (DuaLevel) -> Unit,
  onSelectSkill: (SkillId) -> Unit,
  onSelectIntelligence: (IntelligenceType?) -> Unit,
) {
  val s = KairosStrings.ui(lang)
  val mi = MultipleIntelligencesStrings.ui(lang)
  val context = LocalContext.current

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(text = s.duaLevelLabel, style = MaterialTheme.typography.titleMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      DuaLevel.entries.forEach { lvl ->
        FilterChip(
          selected = duaLevel == lvl,
          onClick = { onSelectLevel(lvl) },
          label = { Text(KairosStrings.duaLevelName(lvl, lang)) },
          modifier = Modifier.defaultMinSize(minHeight = 48.dp),
        )
      }
    }

    Text(text = s.duaSkillLabel, style = MaterialTheme.typography.titleMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      SkillId.entries.forEach { sk ->
        FilterChip(
          selected = duaSkill == sk,
          onClick = { onSelectSkill(sk) },
          label = { Text("${sk.code} · ${KairosStrings.skillName(sk, lang)}") },
          modifier = Modifier.defaultMinSize(minHeight = 48.dp),
        )
      }
    }

    Text(text = mi.miWorksheetFilterLabel, style = MaterialTheme.typography.titleMedium)
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      FilterChip(
        selected = duaIntelligence == null,
        onClick = { onSelectIntelligence(null) },
        label = { Text(mi.miTeacherAutoOption) },
        modifier = Modifier.defaultMinSize(minHeight = 44.dp),
      )
      IntelligenceType.entries.forEach { type ->
        FilterChip(
          selected = duaIntelligence == type,
          onClick = { onSelectIntelligence(type) },
          label = { Text("${type.emoji} ${MultipleIntelligencesStrings.intelligenceName(type, lang)}") },
          modifier = Modifier
            .defaultMinSize(minHeight = 44.dp)
            .testTag("worksheet_mi_${type.code}"),
        )
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      Button(
        onClick = {
          val html = ExportHelper.worksheetToHtml(worksheet)
          ExportHelper.printHtmlDocument(context, "KAIROS_DUA_${worksheet.level.code}", html)
        },
        modifier = Modifier
          .weight(1f)
          .defaultMinSize(minHeight = 48.dp)
          .testTag("dua_print_pdf_button"),
      ) {
        Icon(Icons.Rounded.Print, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text(s.printPdfButton)
      }
      OutlinedButton(
        onClick = {
          val html = ExportHelper.worksheetToHtml(worksheet)
          ExportHelper.shareTextFile(
            context,
            "kairos_dua_${worksheet.level.code}_${worksheet.skillId.code}.html",
            "text/html",
            html,
            s.shareHtmlButton,
          )
        },
        modifier = Modifier
          .weight(1f)
          .defaultMinSize(minHeight = 48.dp)
          .testTag("dua_share_html_button"),
      ) {
        Icon(Icons.Rounded.Share, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text(s.shareHtmlButton)
      }
    }

    Card(
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(text = worksheet.title, style = MaterialTheme.typography.titleLarge)
        Text(
          text = worksheet.instructions,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        worksheet.items.forEach { item ->
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "#${item.number}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(text = item.prompt, style = MaterialTheme.typography.bodyLarge)
              FractionVisualCard(visual = item.visual, hideAnswerLabel = false)
              Text(
                text = item.scaffoldNote,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LegendChip(text: String, bg: Color, fg: Color) {
  Surface(shape = RoundedCornerShape(12.dp), color = bg) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      color = fg,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

private fun tabIcon(tab: TeacherTab) = when (tab) {
  TeacherTab.HEATMAP -> Icons.Rounded.GridView
  TeacherTab.ALERTS -> Icons.Rounded.NotificationsActive
  TeacherTab.GROUPS -> Icons.Rounded.Groups
  TeacherTab.WORKSHEETS -> Icons.Rounded.Description
  TeacherTab.PROJECTS -> Icons.Rounded.Hub
}

private fun tabLabel(tab: TeacherTab, lang: AppLang): String {
  val s = KairosStrings.ui(lang)
  return when (tab) {
    TeacherTab.HEATMAP -> when (lang) {
      AppLang.ES -> "Mapa"
      AppLang.EU -> "Mapa"
      AppLang.EN -> "Heatmap"
    }
    TeacherTab.ALERTS -> s.tabAlerts
    TeacherTab.GROUPS -> s.tabGroups
    TeacherTab.WORKSHEETS -> when (lang) {
      AppLang.ES -> "Fichas"
      AppLang.EU -> "Fitxak"
      AppLang.EN -> "Sheets"
    }
    TeacherTab.PROJECTS -> CurriculumStrings.ui(lang).tabProjects
  }
}
