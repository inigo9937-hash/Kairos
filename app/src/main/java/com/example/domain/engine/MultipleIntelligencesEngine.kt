package com.example.domain.engine

import com.example.domain.i18n.ExerciseContentStrings
import com.example.domain.model.AppLang
import com.example.domain.model.BridgeStrategy
import com.example.domain.model.ComplementaryGroup
import com.example.domain.model.ComplementaryMember
import com.example.domain.model.IntelligenceProfile
import com.example.domain.model.IntelligenceType
import com.example.domain.model.InterestTopic
import com.example.domain.model.PresentationFormat
import com.example.domain.model.SkillId
import kotlin.math.ceil
import kotlin.math.max

data class StudentMiInput(
  val studentId: String,
  val studentCode: String,
  val avatar: String,
  val isCalibrated: Boolean,
  val profile: IntelligenceProfile,
  val avgMastery: Double,
)

object MultipleIntelligencesEngine {

  /**
   * Computes an initial 8-intelligence profile (scores 25..98) from the onboarding
   * discovery answers (1 = growing, 2 = moderate, 3 = strong), refined by topic affinities.
   */
  fun computeInitialProfile(
    responses: Map<IntelligenceType, Int>,
    interests: List<InterestTopic>,
    preferredFormat: PresentationFormat,
  ): IntelligenceProfile {
    val scores = mutableMapOf<IntelligenceType, Int>()
    IntelligenceType.entries.forEach { type ->
      val rating = (responses[type] ?: 2).coerceIn(1, 3)
      var base = when (rating) {
        3 -> 86
        2 -> 64
        else -> 40
      }
      if (type.suggestedFormat == preferredFormat) base += 4
      scores[type] = base
    }

    interests.forEach { topic ->
      when (topic) {
        InterestTopic.SPORTS -> addScore(scores, IntelligenceType.BODILY_KINESTHETIC, 6)
        InterestTopic.COOKING -> addScore(scores, IntelligenceType.VISUAL_SPATIAL, 5)
        InterestTopic.MUSIC -> addScore(scores, IntelligenceType.MUSICAL, 7)
        InterestTopic.SPACE -> addScore(scores, IntelligenceType.LOGICAL_MATHEMATICAL, 6)
        InterestTopic.ANIMALS -> addScore(scores, IntelligenceType.NATURALIST, 7)
        InterestTopic.GAMING -> {
          addScore(scores, IntelligenceType.LOGICAL_MATHEMATICAL, 4)
          addScore(scores, IntelligenceType.INTERPERSONAL, 4)
        }
      }
    }

    return IntelligenceProfile(
      scores.mapValues { (_, v) -> v.coerceIn(25, 98) },
    )
  }

  private fun addScore(map: MutableMap<IntelligenceType, Int>, type: IntelligenceType, delta: Int) {
    map[type] = (map[type] ?: 50) + delta
  }

  /**
   * Updates intelligence scores gently based on practice modalities so students
   * visibly strengthen emerging intelligences from their anchor strengths.
   */
  fun evolveProfile(
    current: IntelligenceProfile,
    formatUsed: PresentationFormat,
    isCorrect: Boolean,
    usedHints: Int,
    completedBreak: Boolean,
    bridgeTarget: IntelligenceType? = null,
  ): IntelligenceProfile {
    val updated = current.scores.toMutableMap()
    if (completedBreak) {
      addScore(updated, IntelligenceType.BODILY_KINESTHETIC, 3)
      addScore(updated, IntelligenceType.INTRAPERSONAL, 2)
    } else {
      val gain = if (isCorrect) 2 else 1
      when (formatUsed) {
        PresentationFormat.VISUAL -> {
          addScore(updated, IntelligenceType.VISUAL_SPATIAL, gain)
          if (isCorrect) addScore(updated, IntelligenceType.LOGICAL_MATHEMATICAL, 1)
        }
        PresentationFormat.STORY -> {
          addScore(updated, IntelligenceType.LINGUISTIC, gain)
          addScore(updated, IntelligenceType.INTERPERSONAL, 1)
        }
        PresentationFormat.EASY_READ -> {
          addScore(updated, IntelligenceType.INTRAPERSONAL, gain)
          if (isCorrect) addScore(updated, IntelligenceType.LOGICAL_MATHEMATICAL, 1)
        }
      }
      if (usedHints > 0) {
        addScore(updated, IntelligenceType.INTRAPERSONAL, 1)
      }
      if (bridgeTarget != null && isCorrect) {
        addScore(updated, bridgeTarget, 2)
      }
    }
    return IntelligenceProfile(updated.mapValues { (_, v) -> v.coerceIn(20, 99) })
  }

  /**
   * Selects a bridge strategy: anchor on a student's most developed intelligence
   * (or the teacher's chosen adaptation intelligence) to support a growth intelligence
   * relevant to the current math skill.
   */
  fun recommendBridge(
    profile: IntelligenceProfile,
    targetSkill: SkillId,
    teacherAnchorOverride: IntelligenceType? = null,
    teacherTargetOverride: IntelligenceType? = null,
  ): BridgeStrategy {
    val anchor = teacherAnchorOverride ?: profile.dominant
    val skillAlignedTarget = when (targetSkill) {
      SkillId.F1_CONCEPT -> IntelligenceType.VISUAL_SPATIAL
      SkillId.F2_EQUIVALENT -> IntelligenceType.LOGICAL_MATHEMATICAL
      SkillId.F3_COMPARE -> IntelligenceType.LOGICAL_MATHEMATICAL
      SkillId.F4_ADD_SUB_SAME -> IntelligenceType.INTRAPERSONAL
      SkillId.F5_PROBLEM_DIFF -> IntelligenceType.LINGUISTIC
    }
    val growthTarget = teacherTargetOverride
      ?: if (skillAlignedTarget != anchor) skillAlignedTarget
      else profile.growthTargets(2).firstOrNull { it != anchor } ?: IntelligenceType.LOGICAL_MATHEMATICAL

    return BridgeStrategy(
      anchor = anchor,
      target = growthTarget,
      bridgeFormat = anchor.suggestedFormat,
    )
  }

  /**
   * Forms heterogeneous teams of [teamSize] students (3 or 4) that deliberately combine
   * distinct dominant intelligences and varied mastery levels so peers scaffold and
   * give feedback to one another from complementary strengths.
   */
  fun suggestComplementaryGroups(
    students: List<StudentMiInput>,
    teamSize: Int = 4,
    focusSkill: SkillId = SkillId.F2_EQUIVALENT,
    lang: AppLang = AppLang.ES,
  ): List<ComplementaryGroup> {
    val calibrated = students.filter { it.isCalibrated }
    if (calibrated.isEmpty()) return emptyList()

    val safeTeamSize = teamSize.coerceIn(2, 5)
    val groupCount = max(1, ceil(calibrated.size.toDouble() / safeTeamSize).toInt())

    // Sort by mastery descending so each team receives balanced readiness
    val remaining = calibrated.sortedByDescending { it.avgMastery }.toMutableList()
    val buckets = List(groupCount) { mutableListOf<StudentMiInput>() }

    var round = 0
    while (remaining.isNotEmpty()) {
      val order = if (round % 2 == 0) (0 until groupCount) else (groupCount - 1 downTo 0)
      for (gIdx in order) {
        if (remaining.isEmpty()) break
        val bucket = buckets[gIdx]
        val existingDominants = bucket.map { it.profile.dominant }.toSet()

        // Prefer a student whose dominant intelligence is NOT yet in this group
        val bestCandidate = remaining.firstOrNull { it.profile.dominant !in existingDominants }
          ?: remaining.first()

        bucket += bestCandidate
        remaining.remove(bestCandidate)
      }
      round++
    }

    return buckets.mapIndexedNotNull { idx, bucket ->
      if (bucket.isEmpty()) return@mapIndexedNotNull null
      val members = bucket.map { s ->
        val top2 = s.profile.topStrengths(2)
        ComplementaryMember(
          studentId = s.studentId,
          studentCode = s.studentCode,
          avatar = s.avatar,
          dominantIntelligence = top2.first(),
          secondaryIntelligence = top2.getOrElse(1) { top2.first() },
          avgMastery = s.avgMastery,
        )
      }
      val covered = members.map { it.dominantIntelligence }.distinct()
      ComplementaryGroup(
        groupNumber = idx + 1,
        members = members,
        coveredIntelligences = covered,
        focusSkill = focusSkill,
        feedbackPrompt = ExerciseContentStrings.complementaryGroupPrompt(
          covered = covered,
          skill = focusSkill,
          lang = lang,
        ),
      )
    }
  }

  fun aggregateClassProfile(students: List<StudentMiInput>): IntelligenceProfile {
    val calibrated = students.filter { it.isCalibrated }
    if (calibrated.isEmpty()) return IntelligenceProfile.defaultBaseline()
    val avgMap = IntelligenceType.entries.associateWith { type ->
      calibrated.map { it.profile.scoreOf(type) }.average().toInt().coerceIn(10, 100)
    }
    return IntelligenceProfile(avgMap)
  }
}
