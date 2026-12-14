package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import com.example.data.local.FamilyLinkEntity
import com.example.data.local.LearningEventEntity
import com.example.data.local.MasteryEntity
import com.example.data.local.StudentEntity
import com.example.domain.engine.BktEngine
import com.example.domain.i18n.KairosStrings
import com.example.domain.i18n.MultipleIntelligencesStrings
import com.example.domain.model.AppLang
import com.example.domain.model.IntelligenceProfile
import com.example.domain.model.IntelligenceType
import com.example.domain.model.MoodState
import com.example.domain.model.SkillId
import com.example.ui.components.ExportHelper
import com.example.ui.components.MultipleIntelligencesProfileCard
import com.example.ui.theme.MasteryHigh
import com.example.ui.theme.MasteryLow
import com.example.ui.theme.MasteryMid

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeacherStudentDetailScreen(
  lang: AppLang,
  student: StudentEntity?,
  mastery: List<MasteryEntity>,
  events: List<LearningEventEntity>,
  familyLink: FamilyLinkEntity?,
  onGenerateFamilyLink: (String) -> Unit,
  onRevokeFamilyLink: (FamilyLinkEntity) -> Unit,
  onEraseRgpd: (String) -> Unit,
  onSaveIntelligenceAdaptation: (
    studentId: String,
    anchor: IntelligenceType?,
    target: IntelligenceType?,
    note: String,
  ) -> Unit,
  modifier: Modifier = Modifier,
) {
  val s = KairosStrings.ui(lang)
  val mi = MultipleIntelligencesStrings.ui(lang)
  val context = LocalContext.current
  var showEraseDialog by remember { mutableStateOf(false) }

  if (student == null) return
  val masteryMap = mastery.associateBy { SkillId.fromCode(it.skillCode) }
  val mood = MoodState.fromCode(student.mood)
  val miProfile = IntelligenceProfile.fromCsv(student.miScoresCsv)
  var selectedAnchor by remember(student.id, student.teacherAnchorIntelligence) {
    mutableStateOf(IntelligenceType.fromCode(student.teacherAnchorIntelligence))
  }
  var selectedTarget by remember(student.id, student.teacherTargetIntelligence) {
    mutableStateOf(IntelligenceType.fromCode(student.teacherTargetIntelligence))
  }
  var adaptationNote by remember(student.id, student.teacherAdaptationNote) {
    mutableStateOf(student.teacherAdaptationNote)
  }
  var adaptationSaved by remember(student.id) { mutableStateOf(false) }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 680.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(text = student.avatar, fontSize = 36.sp)
            Column {
              Text(
                text = "${s.studentDetailTitle} · ${student.studentCode}",
                style = MaterialTheme.typography.titleLarge,
              )
              Text(
                text = "${s.effortPoints.format(student.effortPoints)} · ${mood.emoji} ${KairosStrings.moodName(mood, lang)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // Mastery breakdown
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
          Text(text = s.masteryBySkill, style = MaterialTheme.typography.titleMedium)
          SkillId.entries.forEach { sk ->
            val p = (masteryMap[sk]?.pMastery ?: BktEngine.DEFAULT_P_INIT).toFloat()
            val barColor = when {
              p >= BktEngine.MASTERY_THRESHOLD -> MasteryHigh
              p >= BktEngine.SUPPORT_THRESHOLD -> MasteryMid
              else -> MasteryLow
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "${sk.code} · ${KairosStrings.skillName(sk, lang)}",
                  style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                  text = "${(p * 100).toInt()}%",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Bold,
                  color = barColor,
                )
              }
              LinearProgressIndicator(
                progress = { p },
                color = barColor,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(8.dp)
                  .clip(RoundedCornerShape(6.dp)),
              )
            }
          }
        }
      }

      // Visual Multiple Intelligences Profile
      MultipleIntelligencesProfileCard(
        profile = miProfile,
        lang = lang,
        compact = false,
        highlightAnchor = selectedAnchor,
        highlightTarget = selectedTarget,
      )

      // Teacher Activity Adaptation via Multiple Intelligences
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
          Text(
            text = mi.miTeacherAdaptTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = mi.miTeacherAdaptDesc,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Text(text = mi.miTeacherAnchorLabel, style = MaterialTheme.typography.labelLarge)
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            FilterChip(
              selected = selectedAnchor == null,
              onClick = { selectedAnchor = null; adaptationSaved = false },
              label = { Text(mi.miTeacherAutoOption) },
              modifier = Modifier.defaultMinSize(minHeight = 44.dp),
            )
            IntelligenceType.entries.forEach { type ->
              FilterChip(
                selected = selectedAnchor == type,
                onClick = { selectedAnchor = type; adaptationSaved = false },
                label = { Text("${type.emoji} ${MultipleIntelligencesStrings.intelligenceName(type, lang)}") },
                modifier = Modifier
                  .defaultMinSize(minHeight = 44.dp)
                  .testTag("teacher_anchor_${type.code}"),
              )
            }
          }

          Text(text = mi.miTeacherTargetLabel, style = MaterialTheme.typography.labelLarge)
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            FilterChip(
              selected = selectedTarget == null,
              onClick = { selectedTarget = null; adaptationSaved = false },
              label = { Text(mi.miTeacherAutoOption) },
              modifier = Modifier.defaultMinSize(minHeight = 44.dp),
            )
            IntelligenceType.entries.forEach { type ->
              FilterChip(
                selected = selectedTarget == type,
                onClick = { selectedTarget = type; adaptationSaved = false },
                label = { Text("${type.emoji} ${MultipleIntelligencesStrings.intelligenceName(type, lang)}") },
                modifier = Modifier
                  .defaultMinSize(minHeight = 44.dp)
                  .testTag("teacher_target_${type.code}"),
              )
            }
          }

          OutlinedTextField(
            value = adaptationNote,
            onValueChange = { adaptationNote = it; adaptationSaved = false },
            label = { Text(mi.miTeacherNoteLabel) },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("teacher_adaptation_note_input"),
          )

          Button(
            onClick = {
              onSaveIntelligenceAdaptation(student.id, selectedAnchor, selectedTarget, adaptationNote)
              adaptationSaved = true
            },
            modifier = Modifier
              .fillMaxWidth()
              .defaultMinSize(minHeight = 48.dp)
              .testTag("teacher_save_adaptation_button"),
          ) {
            Text(if (adaptationSaved) "✓ ${mi.miTeacherAdaptSaved}" else mi.miTeacherSaveAdapt)
          }
        }
      }

      // Family Link Card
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
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Rounded.FamilyRestroom, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
            Text(text = s.familyLinkTitle, style = MaterialTheme.typography.titleMedium)
          }
          if (familyLink != null && !familyLink.isRevoked) {
            Text(
              text = familyLink.token,
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = s.linkExpiresOn.format(KairosStrings.shortDate(familyLink.expiresAt, lang)),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              OutlinedButton(
                onClick = {
                  ExportHelper.sharePlainText(
                    context,
                    "KAIROS EDU · ${student.studentCode}: ${familyLink.token}",
                    s.copyCode,
                  )
                },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
              ) {
                Icon(Icons.Rounded.Share, contentDescription = null)
                Text("  ${s.copyCode}")
              }
              OutlinedButton(
                onClick = { onRevokeFamilyLink(familyLink) },
                modifier = Modifier
                  .defaultMinSize(minHeight = 48.dp)
                  .testTag("revoke_family_link_button"),
              ) {
                Text(s.revokeLink, color = MaterialTheme.colorScheme.error)
              }
            }
          } else {
            if (familyLink?.isRevoked == true) {
              Text(
                text = s.linkRevoked,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
              )
            }
            Button(
              onClick = { onGenerateFamilyLink(student.id) },
              modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("generate_family_link_button"),
            ) {
              Text(s.generateFamilyLink)
            }
          }
        }
      }

      // Recent Events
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
          Text(text = s.recentEvents, style = MaterialTheme.typography.titleMedium)
          events.take(8).forEach { ev ->
            Surface(
              shape = MaterialTheme.shapes.small,
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "${ev.skillCode} · ${ev.eventType}",
                  style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                  text = if (ev.isCorrect) "✓" else "↺ ${ev.errorPatternCode}",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }

      // RGPD Art. 17 Erasure
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = s.rgpdEraseTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.error,
          )
          Button(
            onClick = { showEraseDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
              .fillMaxWidth()
              .defaultMinSize(minHeight = 48.dp)
              .testTag("rgpd_erase_button"),
          ) {
            Icon(Icons.Rounded.DeleteForever, contentDescription = null)
            Text("  ${s.rgpdEraseButton}")
          }
        }
      }

      Spacer(Modifier.height(16.dp))
    }
  }

  if (showEraseDialog) {
    AlertDialog(
      onDismissRequest = { showEraseDialog = false },
      title = { Text(s.rgpdEraseTitle) },
      text = { Text(s.rgpdEraseConfirm) },
      confirmButton = {
        Button(
          onClick = {
            onEraseRgpd(student.id)
            showEraseDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
        ) { Text(s.confirm) }
      },
      dismissButton = {
        TextButton(onClick = { showEraseDialog = false }) { Text(s.cancel) }
      },
    )
  }
}
