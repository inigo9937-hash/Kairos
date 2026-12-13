package com.example.domain.engine

import com.example.domain.model.AdaptationReason
import com.example.domain.model.AdaptiveDecision
import com.example.domain.model.BadgeId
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
  ): AdaptiveDecision {
    if (recentFatigueSignal || mood == MoodState.TIRED) {
      val fallbackSkill = lastSkill ?: SkillId.F1_CONCEPT
      return AdaptiveDecision(
        targetSkill = fallbackSkill,
        format = PresentationFormat.EASY_READ,
        reason = AdaptationReason.FATIGUE_ACTIVE_BREAK,
        recommendBreak = true,
      )
    }

    val bySkill = masteryList.associateBy { it.skillId }

    // Automatic scaffolding to prerequisite when consecutive errors >= 2
    if (consecutiveErrors >= 2 && lastSkill?.prerequisite != null) {
      return AdaptiveDecision(
        targetSkill = lastSkill.prerequisite,
        format = PresentationFormat.VISUAL,
        reason = AdaptationReason.SCAFFOLDING_PREREQUISITE,
        recommendBreak = false,
      )
    }

    // Spaced review check for mastered skills whose nextReviewAt has elapsed
    val dueReview = masteryList
      .filter { it.pMastery >= BktEngine.MASTERY_THRESHOLD && it.nextReviewAt in 1L..nowMs }
      .minByOrNull { it.nextReviewAt }

    if (dueReview != null && lastSkill != dueReview.skillId) {
      return AdaptiveDecision(
        targetSkill = dueReview.skillId,
        format = preferredFormat,
        reason = AdaptationReason.SPACED_REVIEW,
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
      val effectiveFormat = if (mood == MoodState.FRUSTRATED) PresentationFormat.EASY_READ else preferredFormat
      return AdaptiveDecision(
        targetSkill = frontier,
        format = effectiveFormat,
        reason = AdaptationReason.NEXT_FRONTIER,
      )
    }

    // Consolidation on lowest mastery skill
    val lowest = masteryList.minByOrNull { it.pMastery }?.skillId ?: SkillId.F5_PROBLEM_DIFF
    return AdaptiveDecision(
      targetSkill = lowest,
      format = preferredFormat,
      reason = AdaptationReason.CONSOLIDATION,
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
