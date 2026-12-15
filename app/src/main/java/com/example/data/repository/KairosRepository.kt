package com.example.data.repository

import com.example.data.local.ClassroomEntity
import com.example.data.local.DemoSeeder
import com.example.data.local.FamilyLinkEntity
import com.example.data.local.KairosDao
import com.example.data.local.LearningEventEntity
import com.example.data.local.MasteryEntity
import com.example.data.local.PasswordHasher
import com.example.data.local.ProjectEvaluationEntity
import com.example.data.local.StudentEntity
import com.example.data.local.TeacherEntity
import com.example.data.local.TransversalProjectEntity
import com.example.domain.engine.AdaptiveEngine
import com.example.domain.engine.BktEngine
import com.example.domain.engine.MultipleIntelligencesEngine
import com.example.domain.i18n.ExerciseContentStrings
import com.example.domain.model.AppLang
import com.example.domain.model.BadgeId
import com.example.domain.model.CourseDiagnosticSummary
import com.example.domain.model.CurriculumSubject
import com.example.domain.model.DuaSupportFlag
import com.example.domain.model.ErrorPattern
import com.example.domain.model.FamilySummary
import com.example.domain.model.GradeCourse
import com.example.domain.model.IntelligenceProfile
import com.example.domain.model.IntelligenceType
import com.example.domain.model.InterestTopic
import com.example.domain.model.KeyCompetence
import com.example.domain.model.MoodState
import com.example.domain.model.Pictogram
import com.example.domain.model.PresentationFormat
import com.example.domain.model.ProjectEvaluationRecord
import com.example.domain.model.SkillId
import com.example.domain.model.StudentMasterySnapshot
import com.example.domain.model.TransversalAxis
import com.example.domain.model.TransversalProject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import kotlin.random.Random

class KairosRepository(private val dao: KairosDao) {

  suspend fun ensureSeeded() {
    DemoSeeder.seedIfEmpty(dao)
    // Backfill MI profiles for migrated v1 demo classrooms if needed
    val demoStudents = dao.getStudentsInClassroom(DemoSeeder.DEMO_CLASS_ID)
    demoStudents.forEach { st ->
      if (st.isCalibrated && st.miScoresCsv.isBlank()) {
        val num = st.studentCode.removePrefix("A-").toIntOrNull() ?: 2
        val seeded = DemoSeeder.seededProfileForStudent(num)
        dao.updateStudent(st.copy(miScoresCsv = seeded.toCsv()))
      }
    }
    if (dao.findClassroomById(DemoSeeder.DEMO_CLASS_ID) != null &&
      dao.countClassroomProjects(DemoSeeder.DEMO_CLASS_ID) == 0
    ) {
      saveTransversalProject(DemoSeeder.defaultDemoProject())
    }
    if (dao.findClassroomById(DemoSeeder.DEMO_CLASS_ID) != null &&
      dao.countClassroomProjectEvaluations(DemoSeeder.DEMO_CLASS_ID) == 0
    ) {
      DemoSeeder.sampleEvaluations().forEach { dao.upsertProjectEvaluation(it) }
    }
  }

  fun observeClassrooms(): Flow<List<ClassroomEntity>> = dao.observeClassrooms()

  fun observeClassroomProjects(classroomId: String): Flow<List<TransversalProject>> =
    dao.observeClassroomProjects(classroomId).map { list -> list.map { it.toDomain() } }

  fun observeClassroomProjectEvaluations(classroomId: String): Flow<List<ProjectEvaluationRecord>> =
    dao.observeClassroomProjectEvaluations(classroomId).map { list -> list.map { it.toDomain() } }

  fun observeStudents(classroomId: String): Flow<List<StudentEntity>> =
    dao.observeStudentsInClassroom(classroomId)

  fun observeStudent(studentId: String): Flow<StudentEntity?> = dao.observeStudent(studentId)

  fun observeClassroomMastery(classroomId: String): Flow<List<MasteryEntity>> =
    dao.observeClassroomMastery(classroomId)

  fun observeStudentMastery(studentId: String): Flow<List<MasteryEntity>> =
    dao.observeStudentMastery(studentId)

  fun observeClassroomEvents(classroomId: String): Flow<List<LearningEventEntity>> =
    dao.observeClassroomEvents(classroomId)

  fun observeStudentEvents(studentId: String): Flow<List<LearningEventEntity>> =
    dao.observeStudentEvents(studentId)

  fun observeLatestFamilyLink(studentId: String): Flow<FamilyLinkEntity?> =
    dao.observeLatestFamilyLink(studentId)

  suspend fun findClassroomByCode(code: String): ClassroomEntity? =
    dao.findClassroomByCode(code.trim())

  suspend fun getStudentsInClassroom(classroomId: String): List<StudentEntity> =
    dao.getStudentsInClassroom(classroomId)

  suspend fun verifyStudentLogin(
    classCode: String,
    studentCode: String,
    pinCodes: List<String>,
  ): StudentEntity? {
    val classroom = dao.findClassroomByCode(classCode.trim()) ?: return null
    val student = dao.findStudentByCode(classroom.id, studentCode.trim()) ?: return null
    return if (student.pinCodesCsv == pinCodes.joinToString(",")) student else null
  }

  suspend fun getStudentById(studentId: String): StudentEntity? = dao.getStudentById(studentId)

  suspend fun getStudentMasterySnapshots(studentId: String): List<StudentMasterySnapshot> {
    return dao.getStudentMastery(studentId).map {
      StudentMasterySnapshot(
        skillId = SkillId.fromCode(it.skillCode),
        pMastery = it.pMastery,
        attempts = it.attempts,
        correctCount = it.correctCount,
        lastPracticedAt = it.lastPracticedAt,
        nextReviewAt = it.nextReviewAt,
      )
    }
  }

  suspend fun saveOnboardingPreferences(
    studentId: String,
    avatar: String,
    interests: List<InterestTopic>,
    preferredFormat: PresentationFormat,
    miResponses: Map<IntelligenceType, Int> = emptyMap(),
  ): StudentEntity? {
    val student = dao.getStudentById(studentId) ?: return null
    val profile = MultipleIntelligencesEngine.computeInitialProfile(
      responses = miResponses,
      interests = interests,
      preferredFormat = preferredFormat,
    )
    val updated = student.copy(
      avatar = avatar,
      interestsCsv = interests.joinToString(",") { it.code },
      preferredFormat = preferredFormat.code,
      miScoresCsv = profile.toCsv(),
      updatedAt = System.currentTimeMillis(),
    )
    dao.updateStudent(updated)
    return updated
  }

  suspend fun updateTeacherIntelligenceAdaptation(
    studentId: String,
    anchorIntelligence: IntelligenceType?,
    targetIntelligence: IntelligenceType?,
    adaptationNote: String,
  ): StudentEntity? {
    val student = dao.getStudentById(studentId) ?: return null
    val updated = student.copy(
      teacherAnchorIntelligence = anchorIntelligence?.code.orEmpty(),
      teacherTargetIntelligence = targetIntelligence?.code.orEmpty(),
      teacherAdaptationNote = adaptationNote.trim(),
      updatedAt = System.currentTimeMillis(),
    )
    dao.updateStudent(updated)
    return updated
  }

  suspend fun updateStudentDuaAndObservedMi(
    studentId: String,
    duaFlags: Set<DuaSupportFlag>,
    observedMiScores: Map<IntelligenceType, Int>,
  ): StudentEntity? {
    val student = dao.getStudentById(studentId) ?: return null
    val newProfile = IntelligenceProfile(
      IntelligenceType.entries.associateWith { (observedMiScores[it] ?: 50).coerceIn(10, 100) },
    )
    val updated = student.copy(
      duaFlagsCsv = DuaSupportFlag.toCsv(duaFlags),
      miScoresCsv = newProfile.toCsv(),
      updatedAt = System.currentTimeMillis(),
    )
    dao.updateStudent(updated)
    return updated
  }

  suspend fun rotateStudentPin(studentId: String): StudentEntity? {
    val student = dao.getStudentById(studentId) ?: return null
    val allPics = Pictogram.entries.shuffled()
    val newPin = allPics.take(3).joinToString(",") { it.code }
    val updated = student.copy(
      pinCodesCsv = newPin,
      updatedAt = System.currentTimeMillis(),
    )
    dao.updateStudent(updated)
    return updated
  }

  suspend fun saveCourseDiagnosticSummary(
    studentId: String,
    summary: CourseDiagnosticSummary,
  ): StudentEntity? {
    val student = dao.getStudentById(studentId) ?: return null
    val updated = student.copy(
      courseDiagnosticSummary = summary.encode(),
      effortPoints = student.effortPoints + 15,
      updatedAt = System.currentTimeMillis(),
    )
    dao.updateStudent(updated)
    return updated
  }

  suspend fun awardProjectPhaseBonus(studentId: String): StudentEntity? {
    val student = dao.getStudentById(studentId) ?: return null
    val existing = parseBadges(student.badgesCsv)
    val nextBadges = if (BadgeId.TEAM_PLAYER !in existing) existing + BadgeId.TEAM_PLAYER else existing
    val updated = student.copy(
      effortPoints = student.effortPoints + 10,
      badgesCsv = nextBadges.joinToString(",") { it.code },
      updatedAt = System.currentTimeMillis(),
    )
    dao.updateStudent(updated)
    return updated
  }

  suspend fun recordCalibrationResult(
    studentId: String,
    skillResults: Map<SkillId, Pair<Boolean, Long>>,
  ): StudentEntity? {
    val student = dao.getStudentById(studentId) ?: return null
    val now = System.currentTimeMillis()
    val masteryItems = SkillId.entries.map { skill ->
      val result = skillResults[skill]
      val correct = result?.first ?: false
      val latency = result?.second ?: 10_000L
      val p = when {
        correct && latency < 12_000L -> 0.72
        correct -> 0.56
        else -> 0.25
      }
      MasteryEntity(
        id = "${studentId}_${skill.code}",
        studentId = studentId,
        skillCode = skill.code,
        pMastery = p,
        attempts = 1,
        correctCount = if (correct) 1 else 0,
        streak = if (correct) 1 else 0,
        lastPracticedAt = now,
        nextReviewAt = BktEngine.nextSpacedReviewMillis(now, p, if (correct) 1 else 0),
      )
    }
    dao.upsertMastery(masteryItems)
    val earnedPoints = skillResults.values.sumOf { (ok, _) ->
      AdaptiveEngine.computeEffortPoints(ok, usedHints = 0, wasAfterError = false, isCalibration = true)
    }
    val existingBadges = parseBadges(student.badgesCsv)
    val newBadges = AdaptiveEngine.evaluateNewBadges(
      existing = existingBadges,
      totalAttempts = skillResults.size,
      usedHintsTotal = 0,
      recoveredFromError = false,
      completedBreak = false,
      masteredCount = masteryItems.count { it.pMastery >= BktEngine.MASTERY_THRESHOLD },
    )
    val updated = student.copy(
      isCalibrated = true,
      effortPoints = student.effortPoints + earnedPoints,
      badgesCsv = (existingBadges + newBadges).joinToString(",") { it.code },
      practiceMinutesWeek = student.practiceMinutesWeek + 4,
      updatedAt = now,
    )
    dao.updateStudent(updated)
    dao.insertEvent(
      LearningEventEntity(
        id = UUID.randomUUID().toString(),
        studentId = studentId,
        classroomId = student.classroomId,
        eventType = "calibration_completed",
        skillCode = SkillId.F1_CONCEPT.code,
        formatCode = student.preferredFormat,
        isCorrect = skillResults.values.count { it.first } >= 3,
        errorPatternCode = ErrorPattern.NONE.code,
        latencyMs = skillResults.values.map { it.second }.average().toLong(),
        hintsUsed = 0,
        timestamp = now,
      ),
    )
    return updated
  }

  suspend fun recordExerciseAttempt(
    studentId: String,
    skillId: SkillId,
    format: PresentationFormat,
    isCorrect: Boolean,
    errorPattern: ErrorPattern,
    hintsUsed: Int,
    latencyMs: Long,
    sessionCount: Int,
    recentLatencies: List<Long>,
  ): Pair<StudentEntity, List<BadgeId>>? {
    val student = dao.getStudentById(studentId) ?: return null
    val now = System.currentTimeMillis()
    val currentMastery = dao.getStudentMastery(studentId).associateBy { it.skillCode }
    val prev = currentMastery[skillId.code]
    val priorP = prev?.pMastery ?: BktEngine.DEFAULT_P_INIT
    val nextP = BktEngine.updateMastery(priorP, isCorrect, hintsUsed)
    val nextStreak = if (isCorrect) (prev?.streak ?: 0) + 1 else 0

    val updatedMastery = MasteryEntity(
      id = "${studentId}_${skillId.code}",
      studentId = studentId,
      skillCode = skillId.code,
      pMastery = nextP,
      attempts = (prev?.attempts ?: 0) + 1,
      correctCount = (prev?.correctCount ?: 0) + if (isCorrect) 1 else 0,
      streak = nextStreak,
      lastPracticedAt = now,
      nextReviewAt = BktEngine.nextSpacedReviewMillis(now, nextP, nextStreak),
    )
    dao.upsertMastery(listOf(updatedMastery))

    val wasAfterError = student.consecutiveErrors > 0
    val nextErrors = if (isCorrect) 0 else student.consecutiveErrors + 1
    val points = AdaptiveEngine.computeEffortPoints(
      isCorrect = isCorrect,
      usedHints = hintsUsed,
      wasAfterError = wasAfterError,
      isCalibration = false,
    )
    val mood = MoodState.fromCode(student.mood)
    val fatigued = AdaptiveEngine.detectFatigue(recentLatencies + latencyMs, sessionCount, mood)

    val allMastery = (currentMastery + (skillId.code to updatedMastery)).values.toList()
    val totalAttempts = allMastery.sumOf { it.attempts }
    val masteredCount = allMastery.count { it.pMastery >= BktEngine.MASTERY_THRESHOLD }
    val existingBadges = parseBadges(student.badgesCsv)
    val newlyUnlocked = AdaptiveEngine.evaluateNewBadges(
      existing = existingBadges,
      totalAttempts = totalAttempts,
      usedHintsTotal = hintsUsed,
      recoveredFromError = isCorrect && wasAfterError,
      completedBreak = false,
      masteredCount = masteredCount,
    )

    val currentProfile = IntelligenceProfile.fromCsv(student.miScoresCsv)
    val bridgeTarget = IntelligenceType.fromCode(student.teacherTargetIntelligence)
    val nextProfile = MultipleIntelligencesEngine.evolveProfile(
      current = currentProfile,
      formatUsed = format,
      isCorrect = isCorrect,
      usedHints = hintsUsed,
      completedBreak = false,
      bridgeTarget = bridgeTarget,
    )

    val updatedStudent = student.copy(
      effortPoints = student.effortPoints + points,
      badgesCsv = (existingBadges + newlyUnlocked).joinToString(",") { it.code },
      consecutiveErrors = nextErrors,
      fatigueFlag = fatigued,
      practiceMinutesWeek = student.practiceMinutesWeek + 1,
      miScoresCsv = nextProfile.toCsv(),
      updatedAt = now,
    )
    dao.updateStudent(updatedStudent)

    dao.insertEvent(
      LearningEventEntity(
        id = UUID.randomUUID().toString(),
        studentId = studentId,
        classroomId = student.classroomId,
        eventType = "attempt",
        skillCode = skillId.code,
        formatCode = format.code,
        isCorrect = isCorrect,
        errorPatternCode = if (isCorrect) ErrorPattern.NONE.code else errorPattern.code,
        latencyMs = latencyMs,
        hintsUsed = hintsUsed,
        timestamp = now,
      ),
    )
    return updatedStudent to newlyUnlocked
  }

  suspend fun updateMood(studentId: String, mood: MoodState): StudentEntity? {
    val student = dao.getStudentById(studentId) ?: return null
    val now = System.currentTimeMillis()
    val updated = student.copy(
      mood = mood.code,
      fatigueFlag = mood == MoodState.TIRED,
      updatedAt = now,
    )
    dao.updateStudent(updated)
    dao.insertEvent(
      LearningEventEntity(
        id = UUID.randomUUID().toString(),
        studentId = studentId,
        classroomId = student.classroomId,
        eventType = "mood_${mood.code}",
        skillCode = SkillId.F1_CONCEPT.code,
        formatCode = student.preferredFormat,
        isCorrect = true,
        errorPatternCode = ErrorPattern.NONE.code,
        latencyMs = 0L,
        hintsUsed = 0,
        timestamp = now,
      ),
    )
    return updated
  }

  suspend fun completeActiveBreak(studentId: String): StudentEntity? {
    val student = dao.getStudentById(studentId) ?: return null
    val now = System.currentTimeMillis()
    val existing = parseBadges(student.badgesCsv)
    val unlocked = if (BadgeId.WELLBEING_CHAMP !in existing) existing + BadgeId.WELLBEING_CHAMP else existing
    val currentProfile = IntelligenceProfile.fromCsv(student.miScoresCsv)
    val nextProfile = MultipleIntelligencesEngine.evolveProfile(
      current = currentProfile,
      formatUsed = PresentationFormat.fromCode(student.preferredFormat),
      isCorrect = true,
      usedHints = 0,
      completedBreak = true,
    )
    val updated = student.copy(
      fatigueFlag = false,
      mood = if (student.mood == MoodState.TIRED.code) MoodState.GOOD.code else student.mood,
      effortPoints = student.effortPoints + 12,
      badgesCsv = unlocked.joinToString(",") { it.code },
      miScoresCsv = nextProfile.toCsv(),
      updatedAt = now,
    )
    dao.updateStudent(updated)
    dao.insertEvent(
      LearningEventEntity(
        id = UUID.randomUUID().toString(),
        studentId = studentId,
        classroomId = student.classroomId,
        eventType = "active_break_done",
        skillCode = SkillId.F1_CONCEPT.code,
        formatCode = student.preferredFormat,
        isCorrect = true,
        errorPatternCode = ErrorPattern.NONE.code,
        latencyMs = 30_000L,
        hintsUsed = 0,
        timestamp = now,
      ),
    )
    return updated
  }

  suspend fun signInTeacher(email: String, password: String): TeacherEntity? {
    val t = dao.findTeacherByEmail(email.trim().lowercase()) ?: return null
    return if (t.passwordHash == PasswordHasher.hash(password)) t else null
  }

  suspend fun registerTeacher(name: String, email: String, password: String): TeacherEntity? {
    val cleanEmail = email.trim().lowercase()
    if (cleanEmail.isBlank() || password.length < 4 || name.isBlank()) return null
    if (dao.findTeacherByEmail(cleanEmail) != null) return null
    val teacher = TeacherEntity(
      id = UUID.randomUUID().toString(),
      email = cleanEmail,
      name = name.trim(),
      passwordHash = PasswordHasher.hash(password),
    )
    dao.insertTeacher(teacher)
    return teacher
  }

  suspend fun createClassroom(
    teacherId: String,
    name: String,
    gradeCourse: GradeCourse = GradeCourse.EP_5,
  ): ClassroomEntity {
    val cleanCode = ("K" + (1000 + Random.nextInt(8999)))
    val classroom = ClassroomEntity(
      id = UUID.randomUUID().toString(),
      teacherId = teacherId,
      code = cleanCode,
      name = name.trim(),
      createdAt = System.currentTimeMillis(),
      gradeCourse = gradeCourse.code,
    )
    dao.insertClassroom(classroom)
    // Add 3 starter anonymous seats automatically
    val pin = Pictogram.defaultPinCodes.joinToString(",")
    val starter = (1..3).map { i ->
      StudentEntity(
        id = UUID.randomUUID().toString(),
        classroomId = classroom.id,
        studentCode = "A-%02d".format(i),
        pinCodesCsv = pin,
        avatar = listOf("🦊", "🐼", "🦉")[i - 1],
        interestsCsv = "${InterestTopic.COOKING.code},${InterestTopic.SPORTS.code}",
        preferredFormat = PresentationFormat.VISUAL.code,
        isCalibrated = false,
        effortPoints = 0,
        badgesCsv = "",
        mood = MoodState.GOOD.code,
        consecutiveErrors = 0,
        fatigueFlag = false,
        practiceMinutesWeek = 0,
        updatedAt = System.currentTimeMillis(),
      )
    }
    dao.insertStudents(starter)
    return classroom
  }

  suspend fun updateClassroomCourse(classroomId: String, gradeCourse: GradeCourse) {
    val current = dao.findClassroomById(classroomId) ?: return
    dao.updateClassroom(current.copy(gradeCourse = gradeCourse.code))
  }

  suspend fun saveTransversalProject(project: TransversalProject) {
    dao.upsertProject(project.toEntity())
    if (project.isActiveForClass) {
      dao.setActiveProjectForClassroom(project.classroomId, project.id)
    }
  }

  suspend fun activateProjectForClassroom(classroomId: String, projectId: String) {
    dao.setActiveProjectForClassroom(classroomId, projectId)
  }

  suspend fun deleteTransversalProject(projectId: String) {
    dao.deleteEvaluationsForProject(projectId)
    dao.deleteProject(projectId)
  }

  suspend fun saveProjectEvaluation(record: ProjectEvaluationRecord) {
    dao.upsertProjectEvaluation(
      ProjectEvaluationEntity(
        id = "${record.projectId}_${record.studentId}",
        projectId = record.projectId,
        classroomId = record.classroomId,
        studentId = record.studentId,
        criteriaLevelsCsv = ProjectEvaluationRecord.encodeLevels(record.criteriaLevels),
        evidenceNote = record.evidenceNote.trim(),
        updatedAt = System.currentTimeMillis(),
      ),
    )
  }

  suspend fun addStudentToClassroom(classroomId: String): StudentEntity {
    val existing = dao.getStudentsInClassroom(classroomId)
    val nextIndex = existing.size + 1
    val code = "A-%02d".format(nextIndex)
    val allPics = Pictogram.entries
    val pin = listOf(
      allPics[nextIndex % allPics.size].code,
      allPics[(nextIndex + 2) % allPics.size].code,
      allPics[(nextIndex + 4) % allPics.size].code,
    ).joinToString(",")
    val student = StudentEntity(
      id = UUID.randomUUID().toString(),
      classroomId = classroomId,
      studentCode = code,
      pinCodesCsv = pin,
      avatar = listOf("🦊", "🐼", "🦁", "🦉", "🐸", "🐨")[nextIndex % 6],
      interestsCsv = "${InterestTopic.COOKING.code},${InterestTopic.SPACE.code}",
      preferredFormat = PresentationFormat.VISUAL.code,
      isCalibrated = false,
      effortPoints = 0,
      badgesCsv = "",
      mood = MoodState.GOOD.code,
      consecutiveErrors = 0,
      fatigueFlag = false,
      practiceMinutesWeek = 0,
      updatedAt = System.currentTimeMillis(),
    )
    dao.insertStudents(listOf(student))
    return student
  }

  suspend fun generateFamilyLink(studentId: String, classroomId: String): FamilyLinkEntity {
    val now = System.currentTimeMillis()
    val suffix = UUID.randomUUID().toString().take(4).uppercase()
    val student = dao.getStudentById(studentId)
    val codeTag = student?.studentCode?.replace("-", "") ?: "STU"
    val link = FamilyLinkEntity(
      token = "FAM-$codeTag-$suffix",
      studentId = studentId,
      classroomId = classroomId,
      createdAt = now,
      expiresAt = now + 90L * 86_400_000L,
      isRevoked = false,
    )
    dao.upsertFamilyLink(link)
    return link
  }

  suspend fun revokeFamilyLink(link: FamilyLinkEntity) {
    dao.upsertFamilyLink(link.copy(isRevoked = true))
  }

  suspend fun getFamilySummary(token: String, lang: AppLang): FamilySummary? {
    val link = dao.findFamilyLink(token.trim()) ?: return null
    val now = System.currentTimeMillis()
    if (link.isRevoked || link.expiresAt < now) return null
    val student = dao.getStudentById(link.studentId) ?: return null
    val classroom = dao.findClassroomById(link.classroomId) ?: return null
    val mastery = dao.getStudentMastery(student.id)
    val lowestSkill = mastery.minByOrNull { it.pMastery }?.let { SkillId.fromCode(it.skillCode) }
      ?: SkillId.F1_CONCEPT
    val interests = student.interestsCsv.split(",").mapNotNull { code ->
      if (code.isBlank()) null else InterestTopic.fromCode(code)
    }

    val miProfile = IntelligenceProfile.fromCsv(student.miScoresCsv)
    val baseIdeas = ExerciseContentStrings.homeIdeas(interests, lang)
    val miIdea = ExerciseContentStrings.intelligenceHomeIdea(miProfile.dominant, lang)

    return FamilySummary(
      studentCode = student.studentCode,
      avatar = student.avatar,
      classroomName = classroom.name,
      practiceMinutesWeek = student.practiceMinutesWeek,
      effortPoints = student.effortPoints,
      badges = parseBadges(student.badgesCsv).toList(),
      focusSkill = lowestSkill,
      mood = MoodState.fromCode(student.mood),
      interests = interests,
      homeIdeas = (listOf(miIdea) + baseIdeas).distinct(),
      expiresAt = link.expiresAt,
      isRevoked = link.isRevoked,
      intelligenceProfile = miProfile,
      teacherAdaptationNote = student.teacherAdaptationNote,
    )
  }

  suspend fun eraseStudentDataRgpd(studentId: String) {
    val student = dao.getStudentById(studentId) ?: return
    dao.deleteStudentMastery(studentId)
    dao.deleteStudentEvents(studentId)
    dao.deleteStudentFamilyLinks(studentId)
    dao.deleteStudentProjectEvaluations(studentId)
    dao.updateStudent(
      student.copy(
        isCalibrated = false,
        effortPoints = 0,
        badgesCsv = "",
        mood = MoodState.GOOD.code,
        consecutiveErrors = 0,
        fatigueFlag = false,
        practiceMinutesWeek = 0,
        miScoresCsv = "",
        teacherAnchorIntelligence = "",
        teacherTargetIntelligence = "",
        teacherAdaptationNote = "",
        duaFlagsCsv = "",
        courseDiagnosticSummary = "",
        updatedAt = System.currentTimeMillis(),
      ),
    )
  }

  suspend fun buildClassroomCsv(classroomId: String): String {
    val classroom = dao.findClassroomById(classroomId)
    val students = dao.getStudentsInClassroom(classroomId)
    val mastery = dao.getClassroomMastery(classroomId).groupBy { it.studentId }
    val miHeaders = IntelligenceType.entries.joinToString(",") { "mi_${it.code}" }
    val header = "classroom,student_code,calibrated,effort_points,mood,minutes_week,F1,F2,F3,F4,F5,dominant_mi,$miHeaders"
    val rows = students.map { s ->
      val mMap = mastery[s.id].orEmpty().associateBy { it.skillCode }
      val fVals = SkillId.entries.joinToString(",") { sk ->
        val p = mMap[sk.code]?.pMastery ?: 0.0
        "%.2f".format(p)
      }
      val profile = IntelligenceProfile.fromCsv(s.miScoresCsv)
      val miVals = IntelligenceType.entries.joinToString(",") { profile.scoreOf(it).toString() }
      "${classroom?.code ?: ""},${s.studentCode},${s.isCalibrated},${s.effortPoints},${s.mood},${s.practiceMinutesWeek},$fVals,${profile.dominant.code},$miVals"
    }
    return (listOf(header) + rows).joinToString("\n")
  }

  suspend fun buildClassroomEventsJson(classroomId: String): String {
    val events = dao.getAllClassroomEvents(classroomId)
    val items = events.joinToString(",\n") { e ->
      """  {"id":"${e.id}","studentId":"${e.studentId}","type":"${e.eventType}","skill":"${e.skillCode}","format":"${e.formatCode}","correct":${e.isCorrect},"errorPattern":"${e.errorPatternCode}","latencyMs":${e.latencyMs},"hintsUsed":${e.hintsUsed},"timestamp":${e.timestamp}}"""
    }
    return "[\n$items\n]"
  }

  private fun parseBadges(csv: String): Set<BadgeId> {
    if (csv.isBlank()) return emptySet()
    return csv.split(",").mapNotNull { BadgeId.fromCode(it.trim()) }.toSet()
  }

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

  private fun ProjectEvaluationEntity.toDomain(): ProjectEvaluationRecord = ProjectEvaluationRecord(
    id = id,
    projectId = projectId,
    classroomId = classroomId,
    studentId = studentId,
    criteriaLevels = ProjectEvaluationRecord.decodeLevels(criteriaLevelsCsv),
    evidenceNote = evidenceNote,
    updatedAt = updatedAt,
  )

  private fun TransversalProjectEntity.toDomain(): TransversalProject {
    val roles = linkedMapOf<IntelligenceType, String>()
    miRolesText.split("\n").forEach { line ->
      val idx = line.indexOf("::")
      if (idx > 0) {
        val type = IntelligenceType.fromCode(line.substring(0, idx))
        val role = line.substring(idx + 2)
        if (type != null) roles[type] = role
      }
    }
    return TransversalProject(
      id = id,
      classroomId = classroomId,
      title = title,
      course = GradeCourse.fromCode(courseCode),
      axis = TransversalAxis.fromCode(axisCode),
      subjects = subjectsCsv.split(",").mapNotNull { CurriculumSubject.fromCode(it) },
      keyCompetences = competencesCsv.split(",").mapNotNull { KeyCompetence.fromCode(it) },
      stageObjectives = stageObjectivesText.split("\n").filter { it.isNotBlank() },
      specificCompetencies = specificCompetenciesText.split("\n").filter { it.isNotBlank() },
      evaluationCriteria = evaluationCriteriaText.split("\n").filter { it.isNotBlank() },
      saberesBasicos = saberesBasicosText.split("\n").filter { it.isNotBlank() },
      drivingQuestion = drivingQuestion,
      finalProduct = finalProduct,
      sessionsCount = sessionsCount,
      phaseInitial = phaseInitial,
      phaseDevelopment = phaseDevelopment,
      phaseFinal = phaseFinal,
      duaMeasures = duaMeasures,
      miTeamRoles = roles,
      evaluationInstruments = evaluationInstruments,
      createdAt = createdAt,
      isActiveForClass = isActiveForClass,
    )
  }
}
