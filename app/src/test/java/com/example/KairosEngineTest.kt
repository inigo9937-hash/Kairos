package com.example

import com.example.domain.engine.AdaptiveEngine
import com.example.domain.engine.AnalyticsEngine
import com.example.domain.engine.BktEngine
import com.example.domain.engine.FractionGenerator
import com.example.domain.engine.StudentAnalyticsInput
import com.example.domain.i18n.KairosStrings
import com.example.domain.model.AdaptationReason
import com.example.domain.model.AlertType
import com.example.domain.model.AppLang
import com.example.domain.model.DuaLevel
import com.example.domain.model.InterestTopic
import com.example.domain.model.MoodState
import com.example.domain.model.PresentationFormat
import com.example.domain.model.SkillId
import com.example.domain.model.StudentMasterySnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KairosEngineTest {

  @Test
  fun bkt_updates_mastery_monotonically() {
    val start = BktEngine.DEFAULT_P_INIT
    val afterCorrect = BktEngine.updateMastery(start, isCorrect = true, usedHints = 0)
    val afterWrong = BktEngine.updateMastery(afterCorrect, isCorrect = false, usedHints = 0)
    assertTrue(afterCorrect > start)
    assertTrue(afterWrong < afterCorrect)
  }

  @Test
  fun generator_passes_guardrails_across_all_skills_formats_and_languages() {
    for (lang in AppLang.entries) {
      for (skill in SkillId.entries) {
        for (format in PresentationFormat.entries) {
          val ex = FractionGenerator.generate(
            skillId = skill,
            format = format,
            lang = lang,
            interest = InterestTopic.SPACE,
            seed = 42,
          )
          assertTrue(FractionGenerator.passesGuardrails(ex))
          assertEquals(lang, ex.lang)
        }
      }
    }
  }

  @Test
  fun adaptive_engine_triggers_scaffolding_on_consecutive_errors() {
    val mastery = SkillId.entries.map {
      StudentMasterySnapshot(it, 0.5, 2, 1, 0L, Long.MAX_VALUE)
    }
    val decision = AdaptiveEngine.decideNextStep(
      masteryList = mastery,
      preferredFormat = PresentationFormat.STORY,
      consecutiveErrors = 2,
      recentFatigueSignal = false,
      lastSkill = SkillId.F3_COMPARE,
      mood = MoodState.GOOD,
      nowMs = 1000L,
    )
    assertEquals(AdaptationReason.SCAFFOLDING_PREREQUISITE, decision.reason)
    assertEquals(SkillId.F2_EQUIVALENT, decision.targetSkill)
  }

  @Test
  fun adaptive_engine_recommends_break_on_fatigue() {
    assertTrue(AdaptiveEngine.detectFatigue(listOf(30_000L, 32_000L, 29_000L), 3, MoodState.GOOD))
    assertTrue(AdaptiveEngine.detectFatigue(listOf(5_000L), 2, MoodState.TIRED))
  }

  @Test
  fun analytics_engine_detects_alerts_and_groups() {
    val inputs = listOf(
      StudentAnalyticsInput("1", "A-06", true, MoodState.FRUSTRATED, 3, false, 0.25, SkillId.F2_EQUIVALENT, 10L),
      StudentAnalyticsInput("2", "A-07", true, MoodState.TIRED, 0, true, 0.60, SkillId.F3_COMPARE, 10L),
      StudentAnalyticsInput("3", "A-08", true, MoodState.GREAT, 0, false, 0.85, SkillId.F5_PROBLEM_DIFF, 10L),
    )
    val alerts = AnalyticsEngine.computeAlerts(inputs)
    assertTrue(alerts.any { it.type == AlertType.BLOCKED && it.studentCode == "A-06" })
    assertTrue(alerts.any { it.type == AlertType.FATIGUE && it.studentCode == "A-07" })
    assertTrue(alerts.any { it.type == AlertType.FRUSTRATION && it.studentCode == "A-06" })

    val groups = AnalyticsEngine.suggestGroups(inputs, AppLang.EU)
    assertEquals(3, groups.size)
    assertTrue(groups.any { it.level == DuaLevel.SUPPORT && "A-06" in it.studentCodes })
    assertTrue(groups.any { it.level == DuaLevel.CHALLENGE && "A-08" in it.studentCodes })
  }

  @Test
  fun basque_date_formatting_uses_manual_basque_months() {
    val formatted = KairosStrings.shortDate(1767225600000L, AppLang.EU) // 2026-01-01 UTC
    assertTrue(formatted.contains("urt"))
  }
}
