package com.example.domain.engine

import com.example.domain.i18n.ExerciseContentStrings
import com.example.domain.model.AlertSeverity
import com.example.domain.model.AlertType
import com.example.domain.model.AppLang
import com.example.domain.model.DuaLevel
import com.example.domain.model.ErrorPattern
import com.example.domain.model.ErrorPatternCount
import com.example.domain.model.MoodState
import com.example.domain.model.SkillId
import com.example.domain.model.StudentAlert
import com.example.domain.model.SuggestedGroup

data class StudentAnalyticsInput(
  val studentId: String,
  val studentCode: String,
  val isCalibrated: Boolean,
  val mood: MoodState,
  val consecutiveErrors: Int,
  val fatigueFlag: Boolean,
  val avgMastery: Double,
  val lowestSkill: SkillId,
  val updatedAt: Long,
)

object AnalyticsEngine {

  fun computeAlerts(students: List<StudentAnalyticsInput>): List<StudentAlert> {
    val alerts = mutableListOf<StudentAlert>()
    for (s in students) {
      if (s.consecutiveErrors >= 3) {
        alerts += StudentAlert(
          studentId = s.studentId,
          studentCode = s.studentCode,
          type = AlertType.BLOCKED,
          severity = AlertSeverity.HIGH,
          skillId = s.lowestSkill,
          timestamp = s.updatedAt,
        )
      }
      if (s.fatigueFlag || s.mood == MoodState.TIRED) {
        alerts += StudentAlert(
          studentId = s.studentId,
          studentCode = s.studentCode,
          type = AlertType.FATIGUE,
          severity = AlertSeverity.MEDIUM,
          skillId = null,
          timestamp = s.updatedAt,
        )
      }
      if (s.mood == MoodState.FRUSTRATED) {
        alerts += StudentAlert(
          studentId = s.studentId,
          studentCode = s.studentCode,
          type = AlertType.FRUSTRATION,
          severity = AlertSeverity.HIGH,
          skillId = s.lowestSkill,
          timestamp = s.updatedAt,
        )
      }
    }
    return alerts.sortedBy { it.severity.ordinal }
  }

  fun suggestGroups(students: List<StudentAnalyticsInput>, lang: AppLang): List<SuggestedGroup> {
    val calibrated = students.filter { it.isCalibrated }
    if (calibrated.isEmpty()) return emptyList()

    val support = calibrated.filter { it.avgMastery < BktEngine.SUPPORT_THRESHOLD || it.consecutiveErrors >= 2 }
    val challenge = calibrated.filter { it.avgMastery >= BktEngine.MASTERY_THRESHOLD && it.consecutiveErrors < 2 }
    val base = calibrated.filter { it !in support && it !in challenge }

    val groups = mutableListOf<SuggestedGroup>()
    if (support.isNotEmpty()) {
      val focus = support.groupBy { it.lowestSkill }.maxByOrNull { it.value.size }?.key ?: SkillId.F1_CONCEPT
      groups += SuggestedGroup(
        level = DuaLevel.SUPPORT,
        studentCodes = support.map { it.studentCode },
        focusSkill = focus,
        activityPrompt = ExerciseContentStrings.groupActivityPrompt(DuaLevel.SUPPORT, focus, lang),
      )
    }
    if (base.isNotEmpty()) {
      val focus = base.groupBy { it.lowestSkill }.maxByOrNull { it.value.size }?.key ?: SkillId.F2_EQUIVALENT
      groups += SuggestedGroup(
        level = DuaLevel.BASE,
        studentCodes = base.map { it.studentCode },
        focusSkill = focus,
        activityPrompt = ExerciseContentStrings.groupActivityPrompt(DuaLevel.BASE, focus, lang),
      )
    }
    if (challenge.isNotEmpty()) {
      groups += SuggestedGroup(
        level = DuaLevel.CHALLENGE,
        studentCodes = challenge.map { it.studentCode },
        focusSkill = SkillId.F5_PROBLEM_DIFF,
        activityPrompt = ExerciseContentStrings.groupActivityPrompt(DuaLevel.CHALLENGE, SkillId.F5_PROBLEM_DIFF, lang),
      )
    }
    return groups
  }

  fun aggregateErrorPatterns(patterns: List<ErrorPattern>): List<ErrorPatternCount> {
    return patterns
      .filter { it != ErrorPattern.NONE }
      .groupingBy { it }
      .eachCount()
      .entries
      .sortedByDescending { it.value }
      .map { ErrorPatternCount(it.key, it.value) }
  }
}
