package com.example.domain.engine

import com.example.domain.model.AdaptationReason
import com.example.domain.model.AdaptiveDecision
import com.example.domain.model.BadgeId
import com.example.domain.model.IntelligenceProfile
import com.example.domain.model.IntelligenceType
import com.example.domain.model.MoodState
import com.example.domain.model.PresentationFormat
import com.example.domain.model.SkillId
import com.example.domain.model.StudentMasterySnapshot

object AdaptiveEngine {

  fun decideNextStep(
    masteryList: List<StudentMasterySnapshot>,
    preferredFormat: PresentationFormat,
    consecutiveErrors: Int,
    recentFatigueSignal: Boolean,
    lastSkill: SkillId?,
    mood: MoodState,
    nowMs: Long,
    intelligenceProfile: IntelligenceProfile = IntelligenceProfile.defaultBaseline(),
    teacherAnchorIntelligence: IntelligenceType? = null,
    teacherTargetIntelligence: IntelligenceType? = null,
  ): AdaptiveDecision {
    if (recentFatigueSignal || mood == MoodState.TIRED) {
      val fallbackSkill = lastSkill ?: SkillId.F1_CONCEPT
      val bridge = MultipleIntelligencesEngine.recommendBridge(
        profile = intelligenceProfile,
        targetSkill = fallbackSkill,
        teacherAnchorOverride = teacherAnchorIntelligence,
        teacherTargetOverride = teacherTargetIntelligence,
      )
      return AdaptiveDecision(
        targetSkill = fallbackSkill,
        format = PresentationFormat.EASY_READ,
        reason = AdaptationReason.FATIGUE_ACTIVE_BREAK,
        recommendBreak = true,
        bridgeStrategy = bridge,
      )
    }

    val bySkill = masteryList.associateBy { it.skillId }

    // Automatic scaffolding to prerequisite when consecutive errors >= 2
    if (consecutiveErrors >= 2 && lastSkill?.prerequisite != null) {
      val bridge = MultipleIntelligencesEngine.recommendBridge(
        profile = intelligenceProfile,
        targetSkill = lastSkill.prerequisite,
        teacherAnchorOverride = teacherAnchorIntelligence,
        teacherTargetOverride = teacherTargetIntelligence,
      )
      return AdaptiveDecision(
        targetSkill = lastSkill.prerequisite,
        format = PresentationFormat.VISUAL,
        reason = AdaptationReason.SCAFFOLDING_PREREQUISITE,
        recommendBreak = false,
        bridgeStrategy = bridge,
      )
    }

    // Spaced review check for mastered skills whose nextReviewAt has elapsed
    val dueReview = masteryList
      .filter { it.pMastery >= BktEngine.MASTERY_THRESHOLD && it.nextReviewAt in 1L..nowMs }
      .minByOrNull { it.nextReviewAt }

    if (dueReview != null && lastSkill != dueReview.skillId) {
      val bridge = MultipleIntelligencesEngine.recommendBridge(
        profile = intelligenceProfile,
        targetSkill = dueReview.skillId,
        teacherAnchorOverride = teacherAnchorIntelligence,
        teacherTargetOverride = teacherTargetIntelligence,
      )
      val effectiveFormat = teacherAnchorIntelligence?.suggestedFormat ?: preferredFormat
      return AdaptiveDecision(
        targetSkill = dueReview.skillId,
        format = effectiveFormat,
        reason = AdaptationReason.SPACED_REVIEW,
        bridgeStrategy = bridge,
      )
    }

    // Next curriculum frontier: first unmastered skill whose prerequisite is mastered (or >= 0.55)
    val frontier = SkillId.entries.sortedBy { it.order }.firstOrNull { skill ->
      val snap = bySkill[skill]
      val mastery = snap?.pMastery ?: BktEngine.DEFAULT_P_INIT
      val prereqOk = skill.prerequisite?.let { pre ->
        (bySkill[pre]?.pMastery ?: BktEngine.DEFAULT_P_INIT) >= 0.55
      } ?: true
      mastery < BktEngine.MASTERY_THRESHOLD && prereqOk
    }

    if (frontier != null) {
      val bridge = MultipleIntelligencesEngine.recommendBridge(
        profile = intelligenceProfile,
        targetSkill = frontier,
        teacherAnchorOverride = teacherAnchorIntelligence,
        teacherTargetOverride = teacherTargetIntelligence,
      )
      val baseFormat = teacherAnchorIntelligence?.suggestedFormat ?: preferredFormat
      val effectiveFormat = if (mood == MoodState.FRUSTRATED) PresentationFormat.EASY_READ else baseFormat
      return AdaptiveDecision(
        targetSkill = frontier,
        format = effectiveFormat,
        reason = AdaptationReason.NEXT_FRONTIER,
        bridgeStrategy = bridge,
      )
    }

    // Consolidation on lowest mastery skill
    val lowest = masteryList.minByOrNull { it.pMastery }?.skillId ?: SkillId.F5_PROBLEM_DIFF
    val bridge = MultipleIntelligencesEngine.recommendBridge(
      profile = intelligenceProfile,
      targetSkill = lowest,
      teacherAnchorOverride = teacherAnchorIntelligence,
      teacherTargetOverride = teacherTargetIntelligence,
    )
    return AdaptiveDecision(
      targetSkill = lowest,
      format = teacherAnchorIntelligence?.suggestedFormat ?: preferredFormat,
      reason = AdaptationReason.CONSOLIDATION,
      bridgeStrategy = bridge,
    )
  }

  fun detectFatigue(
    recentLatenciesMs: List<Long>,
    sessionExerciseCount: Int,
    mood: MoodState,
  ): Boolean {
    if (mood == MoodState.TIRED) return true
    if (sessionExerciseCount > 0 && sessionExerciseCount % 6 == 0) return true
    if (recentLatenciesMs.size >= 3) {
      val avg = recentLatenciesMs.takeLast(3).average()
      if (avg > 28_000.0) return true
    }
    return false
  }

  /**
   * Rewards effort, thoughtful hint usage, and persistence rather than raw speed.
   */
  fun computeEffortPoints(
    isCorrect: Boolean,
    usedHints: Int,
    wasAfterError: Boolean,
    isCalibration: Boolean,
  ): Int {
    val base = if (isCalibration) 8 else 10
    val accuracyBonus = if (isCorrect) 8 else 3 // Always reward genuine effort!
    val persistenceBonus = if (isCorrect && wasAfterError) 6 else 0
    val thoughtfulHintBonus = if (usedHints > 0 && isCorrect) 2 else 0
    return base + accuracyBonus + persistenceBonus + thoughtfulHintBonus
  }

  fun evaluateNewBadges(
    existing: Set<BadgeId>,
    totalAttempts: Int,
    usedHintsTotal: Int,
    recoveredFromError: Boolean,
    completedBreak: Boolean,
    masteredCount: Int,
  ): List<BadgeId> {
    val earned = mutableListOf<BadgeId>()
    if (totalAttempts >= 1 && BadgeId.FIRST_STEP !in existing) earned += BadgeId.FIRST_STEP
    if (totalAttempts >= 8 && BadgeId.PERSISTENT !in existing) earned += BadgeId.PERSISTENT
    if (usedHintsTotal >= 2 && BadgeId.HINT_EXPLORER !in existing) earned += BadgeId.HINT_EXPLORER
    if (recoveredFromError && BadgeId.TEAM_PLAYER !in existing) earned += BadgeId.TEAM_PLAYER
    if (masteredCount >= 2 && BadgeId.FRACTION_BUILDER !in existing) earned += BadgeId.FRACTION_BUILDER
    if (completedBreak && BadgeId.WELLBEING_CHAMP !in existing) earned += BadgeId.WELLBEING_CHAMP
    return earned
  }
}
