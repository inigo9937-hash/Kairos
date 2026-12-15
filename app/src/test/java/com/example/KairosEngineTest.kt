package com.example

import com.example.domain.engine.AdaptiveEngine
import com.example.domain.engine.AnalyticsEngine
import com.example.domain.engine.BktEngine
import com.example.domain.engine.CourseDiagnosticEngine
import com.example.domain.engine.CurriculumCatalog
import com.example.domain.engine.FractionGenerator
import com.example.domain.engine.MultipleIntelligencesEngine
import com.example.domain.engine.StudentAnalyticsInput
import com.example.domain.engine.StudentMiInput
import com.example.domain.engine.TransversalProjectEngine
import com.example.domain.i18n.KairosStrings
import com.example.domain.model.AdaptationReason
import com.example.domain.model.AlertType
import com.example.domain.model.AppLang
import com.example.domain.model.CourseDiagnosticSummary
import com.example.domain.model.CurriculumSubject
import com.example.domain.model.DuaLevel
import com.example.domain.model.DuaSupportFlag
import com.example.domain.model.GradeCourse
import com.example.domain.model.IntelligenceProfile
import com.example.domain.model.IntelligenceType
import com.example.domain.model.InterestTopic
import com.example.domain.model.KeyCompetence
import com.example.domain.model.MoodState
import com.example.domain.model.PresentationFormat
import com.example.domain.model.ProjectEvaluationRecord
import com.example.domain.model.SkillId
import com.example.domain.model.StudentMasterySnapshot
import com.example.domain.model.TransversalAxis
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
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

  @Test
  fun multiple_intelligences_initial_assessment_and_evolution_work() {
    val responses = mapOf(
      IntelligenceType.MUSICAL to 3,
      IntelligenceType.VISUAL_SPATIAL to 3,
      IntelligenceType.LOGICAL_MATHEMATICAL to 1,
    )
    val initial = MultipleIntelligencesEngine.computeInitialProfile(
      responses = responses,
      interests = listOf(InterestTopic.MUSIC),
      preferredFormat = PresentationFormat.VISUAL,
    )
    assertTrue(IntelligenceType.MUSICAL in initial.topStrengths(2))
    assertTrue(IntelligenceType.LOGICAL_MATHEMATICAL in initial.growthTargets(2))

    val evolved = MultipleIntelligencesEngine.evolveProfile(
      current = initial,
      formatUsed = PresentationFormat.VISUAL,
      isCorrect = true,
      usedHints = 0,
      completedBreak = false,
      bridgeTarget = IntelligenceType.LOGICAL_MATHEMATICAL,
    )
    assertTrue(
      evolved.scoreOf(IntelligenceType.LOGICAL_MATHEMATICAL) >
        initial.scoreOf(IntelligenceType.LOGICAL_MATHEMATICAL),
    )
  }

  @Test
  fun multiple_intelligences_bridge_anchors_strength_to_grow_other() {
    val profile = IntelligenceProfile(
      IntelligenceType.entries.associateWith { 50 } + mapOf(
        IntelligenceType.MUSICAL to 92,
        IntelligenceType.LOGICAL_MATHEMATICAL to 38,
      ),
    )
    val bridge = MultipleIntelligencesEngine.recommendBridge(profile, SkillId.F2_EQUIVALENT)
    assertEquals(IntelligenceType.MUSICAL, bridge.anchor)
    assertNotEquals(bridge.anchor, bridge.target)

    val overridden = MultipleIntelligencesEngine.recommendBridge(
      profile = profile,
      targetSkill = SkillId.F2_EQUIVALENT,
      teacherAnchorOverride = IntelligenceType.BODILY_KINESTHETIC,
      teacherTargetOverride = IntelligenceType.LINGUISTIC,
    )
    assertEquals(IntelligenceType.BODILY_KINESTHETIC, overridden.anchor)
    assertEquals(IntelligenceType.LINGUISTIC, overridden.target)
  }

  @Test
  fun complementary_grouping_mixes_distinct_intelligences_for_peer_feedback() {
    fun profileWith(dom: IntelligenceType): IntelligenceProfile {
      val map = IntelligenceType.entries.associateWith { if (it == dom) 92 else 48 }
      return IntelligenceProfile(map)
    }

    val students = listOf(
      StudentMiInput("1", "A-01", "🦊", true, profileWith(IntelligenceType.VISUAL_SPATIAL), 0.85),
      StudentMiInput("2", "A-02", "🐼", true, profileWith(IntelligenceType.VISUAL_SPATIAL), 0.72),
      StudentMiInput("3", "A-03", "🦁", true, profileWith(IntelligenceType.MUSICAL), 0.65),
      StudentMiInput("4", "A-04", "🦉", true, profileWith(IntelligenceType.LINGUISTIC), 0.55),
      StudentMiInput("5", "A-05", "🐸", true, profileWith(IntelligenceType.LOGICAL_MATHEMATICAL), 0.48),
      StudentMiInput("6", "A-06", "🐨", true, profileWith(IntelligenceType.BODILY_KINESTHETIC), 0.42),
    )

    val teams = MultipleIntelligencesEngine.suggestComplementaryGroups(
      students = students,
      teamSize = 3,
      focusSkill = SkillId.F2_EQUIVALENT,
      lang = AppLang.ES,
    )
    assertEquals(2, teams.size)
    // Both teams should combine 3 distinct dominant intelligences (no duplicate Visual in team 1)
    assertEquals(3, teams[0].coveredIntelligences.size)
    assertEquals(3, teams[1].coveredIntelligences.size)
  }

  @Test
  fun dua_worksheet_adapts_for_selected_intelligence() {
    val ws = FractionGenerator.generateDuaWorksheet(
      classroomCode = "DEMO5B",
      level = DuaLevel.BASE,
      skillId = SkillId.F2_EQUIVALENT,
      lang = AppLang.ES,
      targetIntelligence = IntelligenceType.MUSICAL,
    )
    assertEquals(IntelligenceType.MUSICAL, ws.targetIntelligence)
    assertTrue(ws.title.contains("Musical"))
    assertTrue(ws.items.first().scaffoldNote.contains("Musical"))
  }

  @Test
  fun curriculum_subjects_reflect_decreto_77_2023_grade_rules() {
    assertFalse(CurriculumSubject.CIVIC_ETHICS in GradeCourse.EP_5.subjects)
    assertTrue(CurriculumSubject.CIVIC_ETHICS in GradeCourse.EP_6.subjects)
    assertTrue(CurriculumSubject.NATURAL_SCIENCES in GradeCourse.ESO_1.subjects)
    assertFalse(CurriculumSubject.BIOLOGY_GEOLOGY in GradeCourse.ESO_1.subjects)
    assertTrue(CurriculumSubject.BIOLOGY_GEOLOGY in GradeCourse.ESO_3.subjects)
    assertTrue(CurriculumSubject.PHYSICS_CHEMISTRY in GradeCourse.ESO_3.subjects)
    assertTrue(CurriculumSubject.ECONOMY_ENTREPRENEUR in GradeCourse.ESO_4.subjects)
    assertTrue(CurriculumSubject.PERSONAL_CAREER in GradeCourse.ESO_4.subjects)
  }

  @Test
  fun transversal_project_adapts_objectives_criteria_and_saberes_by_course() {
    val ep1 = TransversalProjectEngine.generateBlueprint(
      classroomId = "c1",
      course = GradeCourse.EP_1,
      axis = TransversalAxis.SUSTAINABILITY,
      requestedSubjects = listOf(CurriculumSubject.MATH, CurriculumSubject.KNOWLEDGE_ENV),
      lang = AppLang.ES,
    )
    val ep5 = TransversalProjectEngine.generateBlueprint(
      classroomId = "c2",
      course = GradeCourse.EP_5,
      axis = TransversalAxis.SUSTAINABILITY,
      requestedSubjects = listOf(CurriculumSubject.MATH, CurriculumSubject.KNOWLEDGE_ENV),
      lang = AppLang.ES,
    )
    val eso4 = TransversalProjectEngine.generateBlueprint(
      classroomId = "c3",
      course = GradeCourse.ESO_4,
      axis = TransversalAxis.SUSTAINABILITY,
      requestedSubjects = listOf(
        CurriculumSubject.MATH_AB,
        CurriculumSubject.BIOLOGY_GEOLOGY,
        CurriculumSubject.ECONOMY_ENTREPRENEUR,
      ),
      lang = AppLang.ES,
    )

    assertNotEquals(ep1.saberesBasicos, ep5.saberesBasicos)
    assertNotEquals(ep5.stageObjectives, eso4.stageObjectives)
    assertTrue(ep1.saberesBasicos.first().contains("mitades"))
    assertTrue(ep5.saberesBasicos.first().contains("porcentajes"))
    assertTrue(eso4.saberesBasicos.any { it.contains("DAFO") || it.contains("economía circular") })
    assertEquals(8, ep5.miTeamRoles.size)
    assertEquals(8, eso4.miTeamRoles.size)

    // Invalid subjects for EP_1 are replaced safely with valid EP_1 defaults
    val sanitized = TransversalProjectEngine.generateBlueprint(
      classroomId = "c4",
      course = GradeCourse.EP_1,
      axis = TransversalAxis.DIGITAL_ETHICS,
      requestedSubjects = listOf(CurriculumSubject.ECONOMY_ENTREPRENEUR),
      lang = AppLang.EU,
    )
    assertTrue(sanitized.subjects.isNotEmpty())
    assertTrue(sanitized.subjects.all { it in GradeCourse.EP_1.subjects })
    assertTrue(CurriculumCatalog.stageObjectivesFor(GradeCourse.EP_1, TransversalAxis.DIGITAL_ETHICS, AppLang.EU).isNotEmpty())
  }

  @Test
  fun course_diagnostic_adapts_by_stage_and_cycle_across_languages() {
    val sampleCourses = listOf(GradeCourse.EP_1, GradeCourse.EP_5, GradeCourse.ESO_1, GradeCourse.ESO_4)
    for (lang in AppLang.entries) {
      for (course in sampleCourses) {
        val items = CourseDiagnosticEngine.generateDiagnostic(course, lang)
        assertEquals(4, items.size)
        assertEquals(
          listOf(KeyCompetence.STEM, KeyCompetence.CCL, KeyCompetence.CD, KeyCompetence.CC),
          items.map { it.competence },
        )
        items.forEach { item ->
          assertTrue(item.prompt.isNotBlank())
          assertTrue(item.options.size >= 3)
          assertTrue(item.correctIndex in item.options.indices)
        }
      }
      val ep1Prompt = CourseDiagnosticEngine.generateDiagnostic(GradeCourse.EP_1, lang).first().prompt
      val eso4Prompt = CourseDiagnosticEngine.generateDiagnostic(GradeCourse.ESO_4, lang).first().prompt
      assertNotEquals(ep1Prompt, eso4Prompt)
    }
  }

  @Test
  fun classroom_mi_aggregation_and_serialization_helpers_roundtrip() {
    val p1 = IntelligenceProfile(
      IntelligenceType.entries.associateWith { if (it == IntelligenceType.MUSICAL) 90 else 50 },
    )
    val p2 = IntelligenceProfile(
      IntelligenceType.entries.associateWith { if (it == IntelligenceType.MUSICAL) 70 else 60 },
    )
    val avg = MultipleIntelligencesEngine.aggregateClassProfile(
      listOf(
        StudentMiInput("1", "A-01", "🦊", isCalibrated = true, profile = p1, avgMastery = 0.7),
        StudentMiInput("2", "A-02", "🐼", isCalibrated = true, profile = p2, avgMastery = 0.8),
        StudentMiInput("3", "A-03", "🦁", isCalibrated = false, profile = IntelligenceProfile.defaultBaseline(), avgMastery = 0.5),
      ),
    )
    assertEquals(80, avg.scoreOf(IntelligenceType.MUSICAL))
    assertEquals(55, avg.scoreOf(IntelligenceType.LINGUISTIC))

    val flags = setOf(DuaSupportFlag.EASY_READ, DuaSupportFlag.AUDIO_TTS)
    assertEquals(flags, DuaSupportFlag.parseCsv(DuaSupportFlag.toCsv(flags)))

    val diag = CourseDiagnosticSummary(
      course = GradeCourse.ESO_2,
      totalQuestions = 4,
      correctCount = 3,
      masteryByCompetence = mapOf(
        KeyCompetence.STEM to 100,
        KeyCompetence.CCL to 100,
        KeyCompetence.CD to 35,
        KeyCompetence.CC to 100,
      ),
    )
    val decodedDiag = CourseDiagnosticSummary.decode(diag.encode())
    assertNotNull(decodedDiag)
    assertEquals(GradeCourse.ESO_2, decodedDiag!!.course)
    assertEquals(3, decodedDiag.correctCount)
    assertEquals(35, decodedDiag.masteryByCompetence[KeyCompetence.CD])

    val eval = ProjectEvaluationRecord(
      id = "p1_s1",
      projectId = "p1",
      classroomId = "c1",
      studentId = "s1",
      criteriaLevels = mapOf(0 to 4, 1 to 2),
      evidenceNote = "Buena exposición",
      updatedAt = 123L,
    )
    assertEquals(75, eval.averagePercent())
    assertEquals(mapOf(0 to 4, 1 to 2), ProjectEvaluationRecord.decodeLevels(ProjectEvaluationRecord.encodeLevels(eval.criteriaLevels)))
  }
}
