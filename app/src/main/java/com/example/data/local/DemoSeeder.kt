package com.example.data.local

import com.example.domain.engine.BktEngine
import com.example.domain.engine.TransversalProjectEngine
import com.example.domain.model.AppLang
import com.example.domain.model.BadgeId
import com.example.domain.model.CourseDiagnosticSummary
import com.example.domain.model.CurriculumSubject
import com.example.domain.model.DuaSupportFlag
import com.example.domain.model.ErrorPattern
import com.example.domain.model.GradeCourse
import com.example.domain.model.IntelligenceProfile
import com.example.domain.model.IntelligenceType
import com.example.domain.model.InterestTopic
import com.example.domain.model.KeyCompetence
import com.example.domain.model.MoodState
import com.example.domain.model.Pictogram
import com.example.domain.model.PresentationFormat
import com.example.domain.model.SkillId
import com.example.domain.model.TransversalAxis
import com.example.domain.model.TransversalProject
import java.security.MessageDigest
import java.util.UUID

object PasswordHasher {
  private const val SALT = "kairos-edu-v1-salt"
  fun hash(raw: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest("$SALT:$raw".toByteArray())
    return bytes.joinToString("") { "%02x".format(it) }
  }
}

object DemoSeeder {
  const val DEMO_CLASS_ID = "class_demo5b"
  const val DEMO_CLASS_CODE = "DEMO5B"
  const val DEMO_TEACHER_ID = "teacher_demo"
  const val DEMO_TEACHER_EMAIL = "demo@kairos.edu"
  const val DEMO_TEACHER_PASS = "kairos1234"
  const val DEMO_FAMILY_TOKEN = "FAM-A07"

  suspend fun seedIfEmpty(dao: KairosDao) {
    if (dao.classroomCount() > 0) return

    val now = System.currentTimeMillis()
    val teacher = TeacherEntity(
      id = DEMO_TEACHER_ID,
      email = DEMO_TEACHER_EMAIL,
      name = "Profe Demo KAIROS",
      passwordHash = PasswordHasher.hash(DEMO_TEACHER_PASS),
    )
    dao.insertTeacher(teacher)

    val classroom = ClassroomEntity(
      id = DEMO_CLASS_ID,
      teacherId = DEMO_TEACHER_ID,
      code = DEMO_CLASS_CODE,
      name = "5.º B · Fracciones",
      createdAt = now - 14L * 86_400_000L,
      gradeCourse = GradeCourse.EP_5.code,
    )
    dao.insertClassroom(classroom)

    val avatars = listOf("🦊", "🐼", "🦁", "🦉", "🐸", "🐨", "🐯", "🐧")
    val formats = PresentationFormat.entries
    val interests = InterestTopic.entries
    val defaultPin = Pictogram.defaultPinCodes.joinToString(",")

    val students = mutableListOf<StudentEntity>()
    val masteryList = mutableListOf<MasteryEntity>()
    val events = mutableListOf<LearningEventEntity>()

    for (num in 1..24) {
      val code = "A-%02d".format(num)
      val id = "stu_demo_%02d".format(num)
      val isUncalibrated = num == 1
      val isBlocked = num == 6 || num == 18
      val isFatigued = num == 7

      val mood = when {
        num == 18 -> MoodState.FRUSTRATED
        isFatigued -> MoodState.TIRED
        num % 4 == 0 -> MoodState.GREAT
        else -> MoodState.GOOD
      }

      val badges = when {
        isUncalibrated -> emptyList()
        isFatigued -> listOf(BadgeId.FIRST_STEP, BadgeId.PERSISTENT, BadgeId.HINT_EXPLORER)
        num % 3 == 0 -> listOf(BadgeId.FIRST_STEP, BadgeId.FRACTION_BUILDER)
        else -> listOf(BadgeId.FIRST_STEP)
      }

      val i1 = interests[(num - 1) % interests.size]
      val i2 = interests[(num + 1) % interests.size]

      val miProfile = if (isUncalibrated) {
        IntelligenceProfile.defaultBaseline()
      } else {
        seededProfileForStudent(num)
      }

      students += StudentEntity(
        id = id,
        classroomId = DEMO_CLASS_ID,
        studentCode = code,
        pinCodesCsv = defaultPin,
        avatar = avatars[(num - 1) % avatars.size],
        interestsCsv = "${i1.code},${i2.code}",
        preferredFormat = formats[num % formats.size].code,
        isCalibrated = !isUncalibrated,
        effortPoints = when {
          isUncalibrated -> 0
          isFatigued -> 148
          isBlocked -> 76
          else -> 80 + (num * 7) % 95
        },
        badgesCsv = badges.joinToString(",") { it.code },
        mood = mood.code,
        consecutiveErrors = if (isBlocked) 3 else if (num % 5 == 0) 1 else 0,
        fatigueFlag = isFatigued,
        practiceMinutesWeek = if (isUncalibrated) 0 else 18 + (num * 4) % 42,
        updatedAt = now - (num * 180_000L),
        miScoresCsv = if (isUncalibrated) "" else miProfile.toCsv(),
        teacherAnchorIntelligence = if (isFatigued) IntelligenceType.VISUAL_SPATIAL.code else "",
        teacherTargetIntelligence = if (isFatigued) IntelligenceType.LOGICAL_MATHEMATICAL.code else "",
        teacherAdaptationNote = if (isFatigued) {
          "Apoyarse en esquemas visuales y música rítmica para reforzar equivalencias."
        } else {
          ""
        },
        duaFlagsCsv = when {
          isBlocked -> DuaSupportFlag.toCsv(setOf(DuaSupportFlag.EASY_READ, DuaSupportFlag.VISUAL_SCAFFOLD))
          isFatigued -> DuaSupportFlag.toCsv(setOf(DuaSupportFlag.FREQUENT_BREAKS, DuaSupportFlag.AUDIO_TTS))
          else -> ""
        },
        courseDiagnosticSummary = if (num == 7) {
          CourseDiagnosticSummary(
            course = GradeCourse.EP_5,
            totalQuestions = 4,
            correctCount = 3,
            masteryByCompetence = mapOf(
              KeyCompetence.STEM to 75,
              KeyCompetence.CCL to 100,
              KeyCompetence.CD to 50,
              KeyCompetence.CC to 100,
            ),
          ).encode()
        } else "",
      )

      if (!isUncalibrated) {
        SkillId.entries.forEachIndexed { sIdx, skill ->
          val baseMastery = when {
            isBlocked && sIdx >= 1 -> 0.28 - sIdx * 0.03
            isFatigued -> when (sIdx) {
              0 -> 0.88
              1 -> 0.79
              2 -> 0.58
              else -> 0.36
            }
            num % 4 == 0 -> (0.86 - sIdx * 0.08).coerceAtLeast(0.45)
            num % 3 == 0 -> (0.72 - sIdx * 0.11).coerceAtLeast(0.28)
            else -> (0.80 - sIdx * 0.12).coerceAtLeast(0.25)
          }.coerceIn(0.15, 0.96)

          masteryList += MasteryEntity(
            id = "${id}_${skill.code}",
            studentId = id,
            skillCode = skill.code,
            pMastery = baseMastery,
            attempts = 4 + (num + sIdx) % 6,
            correctCount = if (isBlocked) 1 else 3 + (num % 3),
            streak = if (baseMastery >= 0.75) 3 else 1,
            lastPracticedAt = now - (sIdx + 1) * 3_600_000L,
            nextReviewAt = BktEngine.nextSpacedReviewMillis(now - 7_200_000L, baseMastery, 2),
          )
        }

        // Seed realistic events and error patterns
        val samplePattern = when {
          isBlocked -> ErrorPattern.ADDED_DENOMINATORS
          num % 5 == 0 -> ErrorPattern.LARGER_DENOM_BIGGER
          num % 7 == 0 -> ErrorPattern.EQUIVALENCE_MISMATCH
          else -> ErrorPattern.NONE
        }
        events += LearningEventEntity(
          id = UUID.randomUUID().toString(),
          studentId = id,
          classroomId = DEMO_CLASS_ID,
          eventType = if (isFatigued) "fatigue_signal" else "attempt",
          skillCode = if (isBlocked) SkillId.F2_EQUIVALENT.code else SkillId.F3_COMPARE.code,
          formatCode = formats[num % formats.size].code,
          isCorrect = samplePattern == ErrorPattern.NONE,
          errorPatternCode = samplePattern.code,
          latencyMs = if (isFatigued) 31_500L else 9_200L + (num * 400L),
          hintsUsed = if (isBlocked) 2 else 0,
          timestamp = now - (num * 240_000L),
        )
      }
    }

    dao.insertStudents(students)
    dao.upsertMastery(masteryList)
    dao.insertEvents(events)

    // Pre-seeded family link for A-07 (90 days validity)
    dao.upsertFamilyLink(
      FamilyLinkEntity(
        token = DEMO_FAMILY_TOKEN,
        studentId = "stu_demo_07",
        classroomId = DEMO_CLASS_ID,
        createdAt = now - 2L * 86_400_000L,
        expiresAt = now + 88L * 86_400_000L,
        isRevoked = false,
      ),
    )

    val demoProj = defaultDemoProject()
    dao.upsertProject(demoProj.toEntity())
    sampleEvaluations(now).forEach { dao.upsertProjectEvaluation(it) }
  }

  fun defaultDemoProject(): TransversalProject = TransversalProjectEngine.generateBlueprint(
    classroomId = DEMO_CLASS_ID,
    course = GradeCourse.EP_5,
    axis = TransversalAxis.SUSTAINABILITY,
    requestedSubjects = listOf(
      CurriculumSubject.KNOWLEDGE_ENV,
      CurriculumSubject.MATH,
      CurriculumSubject.EUSKARA,
    ),
    lang = AppLang.ES,
    nowMs = System.currentTimeMillis() - 3L * 86_400_000L,
  ).copy(id = "proj_demo_ep5_eco", isActiveForClass = true)

  fun sampleEvaluations(nowMs: Long = System.currentTimeMillis()): List<ProjectEvaluationEntity> = listOf(
    ProjectEvaluationEntity(
      id = "proj_demo_ep5_eco_stu_demo_07",
      projectId = "proj_demo_ep5_eco",
      classroomId = DEMO_CLASS_ID,
      studentId = "stu_demo_07",
      criteriaLevelsCsv = "0:3,1:4,2:3",
      evidenceNote = "Aportó infografía visual sobre consumo de agua en el centro.",
      updatedAt = nowMs - 86_400_000L,
    ),
    ProjectEvaluationEntity(
      id = "proj_demo_ep5_eco_stu_demo_06",
      projectId = "proj_demo_ep5_eco",
      classroomId = DEMO_CLASS_ID,
      studentId = "stu_demo_06",
      criteriaLevelsCsv = "0:2,1:2,2:3",
      evidenceNote = "Necesita apoyo visual pautado en tablas; muy implicado en maqueta.",
      updatedAt = nowMs - 86_400_000L,
    ),
  )

  private fun TransversalProject.toEntity(): TransversalProjectEntity = TransversalProjectEntity(
    id = id,
    classroomId = classroomId,
    title = title,
    courseCode = course.code,
    axisCode = axis.code,
    subjectsCsv = subjects.joinToString(",") { it.code },
    competencesCsv = keyCompetences.joinToString(",") { it.code },
    stageObjectivesText = stageObjectives.joinToString("\n"),
    specificCompetenciesText = specificCompetencies.joinToString("\n"),
    evaluationCriteriaText = evaluationCriteria.joinToString("\n"),
    saberesBasicosText = saberesBasicos.joinToString("\n"),
    drivingQuestion = drivingQuestion,
    finalProduct = finalProduct,
    sessionsCount = sessionsCount,
    phaseInitial = phaseInitial,
    phaseDevelopment = phaseDevelopment,
    phaseFinal = phaseFinal,
    duaMeasures = duaMeasures,
    miRolesText = miTeamRoles.entries.joinToString("\n") { "${it.key.code}::${it.value}" },
    evaluationInstruments = evaluationInstruments,
    createdAt = createdAt,
    isActiveForClass = isActiveForClass,
  )

  fun seededProfileForStudent(studentNumber: Int): IntelligenceProfile {
    val all = IntelligenceType.entries
    val primary = all[(studentNumber - 1) % all.size]
    val secondary = all[(studentNumber + 2) % all.size]
    val growth = all[(studentNumber + 5) % all.size]
    val map = all.associateWith { type ->
      when (type) {
        primary -> 86 + (studentNumber % 9)
        secondary -> 76 + (studentNumber % 7)
        growth -> 40 + (studentNumber % 8)
        else -> 54 + ((studentNumber * 7 + type.ordinal * 11) % 20)
      }
    }
    return IntelligenceProfile(map)
  }
}
