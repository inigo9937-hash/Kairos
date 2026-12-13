package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ClassroomEntity
import com.example.data.local.DemoSeeder
import com.example.data.local.FamilyLinkEntity
import com.example.data.local.LearningEventEntity
import com.example.data.local.MasteryEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.StudentEntity
import com.example.data.local.TeacherEntity
import com.example.data.repository.KairosRepository
import com.example.domain.engine.AdaptiveEngine
import com.example.domain.engine.AnalyticsEngine
import com.example.domain.engine.BktEngine
import com.example.domain.engine.FractionGenerator
import com.example.domain.engine.StudentAnalyticsInput
import com.example.domain.i18n.ExerciseContentStrings
import com.example.domain.model.AccessibilitySettings
import com.example.domain.model.AdaptationReason
import com.example.domain.model.AppLang
import com.example.domain.model.BadgeId
import com.example.domain.model.DuaLevel
import com.example.domain.model.DuaWorksheet
import com.example.domain.model.ErrorPattern
import com.example.domain.model.ErrorPatternCount
import com.example.domain.model.FamilySummary
import com.example.domain.model.FractionExercise
import com.example.domain.model.InterestTopic
import com.example.domain.model.MoodState
import com.example.domain.model.PresentationFormat
import com.example.domain.model.SkillId
import com.example.domain.model.StudentAlert
import com.example.domain.model.SuggestedGroup
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StudyUiState(
  val student: StudentEntity? = null,
  val currentExercise: FractionExercise? = null,
  val selectedOptionId: String? = null,
  val isSubmitted: Boolean = false,
  val isCorrect: Boolean = false,
  val feedbackText: String = "",
  val revealedHints: Int = 0,
  val sessionCount: Int = 0,
  val recentLatenciesMs: List<Long> = emptyList(),
  val exerciseStartedAtMs: Long = System.currentTimeMillis(),
  val showActiveBreak: Boolean = false,
  val screenFreeChallenge: String = "",
  val newlyUnlockedBadges: List<BadgeId> = emptyList(),
  val isCalibrationMode: Boolean = false,
  val calibrationStep: Int = 0,
  val calibrationResults: Map<SkillId, Pair<Boolean, Long>> = emptyMap(),
)

data class TeacherClassroomState(
  val classrooms: List<ClassroomEntity> = emptyList(),
  val activeClassroom: ClassroomEntity? = null,
  val students: List<StudentEntity> = emptyList(),
  val masteryByStudent: Map<String, Map<SkillId, MasteryEntity>> = emptyMap(),
  val alerts: List<StudentAlert> = emptyList(),
  val groups: List<SuggestedGroup> = emptyList(),
  val frequentErrors: List<ErrorPatternCount> = emptyList(),
  val events: List<LearningEventEntity> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class KairosViewModel(
  private val repository: KairosRepository,
  private val prefs: PreferencesManager,
) : ViewModel() {

  val lang: StateFlow<AppLang> = prefs.languageFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLang.ES)

  val accessibility: StateFlow<AccessibilitySettings> = prefs.accessibilityFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AccessibilitySettings())

  private val _studyState = MutableStateFlow(StudyUiState())
  val studyState: StateFlow<StudyUiState> = _studyState.asStateFlow()

  private val _loginError = MutableStateFlow<String?>(null)
  val loginError: StateFlow<String?> = _loginError.asStateFlow()

  private val _classroomStudentsPreview = MutableStateFlow<List<StudentEntity>>(emptyList())
  val classroomStudentsPreview: StateFlow<List<StudentEntity>> = _classroomStudentsPreview.asStateFlow()

  private val _activeTeacher = MutableStateFlow<TeacherEntity?>(null)
  val activeTeacher: StateFlow<TeacherEntity?> = _activeTeacher.asStateFlow()

  private val _selectedClassroomId = MutableStateFlow<String?>(DemoSeeder.DEMO_CLASS_ID)
  private val _selectedStudentIdForDetail = MutableStateFlow<String?>(null)

  private val _familySummary = MutableStateFlow<FamilySummary?>(null)
  val familySummary: StateFlow<FamilySummary?> = _familySummary.asStateFlow()

  private val _familyError = MutableStateFlow(false)
  val familyError: StateFlow<Boolean> = _familyError.asStateFlow()

  private val _duaLevel = MutableStateFlow(DuaLevel.BASE)
  val duaLevel: StateFlow<DuaLevel> = _duaLevel.asStateFlow()

  private val _duaSkill = MutableStateFlow(SkillId.F2_EQUIVALENT)
  val duaSkill: StateFlow<SkillId> = _duaSkill.asStateFlow()

  val classrooms: StateFlow<List<ClassroomEntity>> = repository.observeClassrooms()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val teacherClassroomState: StateFlow<TeacherClassroomState> = combine(
    classrooms,
    _selectedClassroomId,
    lang,
  ) { list, selectedId, activeLang ->
    val active = list.firstOrNull { it.id == selectedId } ?: list.firstOrNull()
    Triple(list, active, activeLang)
  }.flatMapLatest { (list, active, activeLang) ->
    if (active == null) {
      flowOf(TeacherClassroomState(classrooms = list))
    } else {
      combine(
        repository.observeStudents(active.id),
        repository.observeClassroomMastery(active.id),
        repository.observeClassroomEvents(active.id),
      ) { students, masteryRows, events ->
        val masteryMap = masteryRows.groupBy { it.studentId }
          .mapValues { (_, rows) -> rows.associateBy { SkillId.fromCode(it.skillCode) } }

        val analyticsInputs = students.map { st ->
          val mMap = masteryMap[st.id].orEmpty()
          val avg = if (mMap.isEmpty()) BktEngine.DEFAULT_P_INIT
          else SkillId.entries.map { mMap[it]?.pMastery ?: BktEngine.DEFAULT_P_INIT }.average()
          val lowest = SkillId.entries.minByOrNull { mMap[it]?.pMastery ?: BktEngine.DEFAULT_P_INIT }
            ?: SkillId.F1_CONCEPT
          StudentAnalyticsInput(
            studentId = st.id,
            studentCode = st.studentCode,
            isCalibrated = st.isCalibrated,
            mood = MoodState.fromCode(st.mood),
            consecutiveErrors = st.consecutiveErrors,
            fatigueFlag = st.fatigueFlag,
            avgMastery = avg,
            lowestSkill = lowest,
            updatedAt = st.updatedAt,
          )
        }

        val patterns = events.map { ErrorPattern.fromCode(it.errorPatternCode) }
        TeacherClassroomState(
          classrooms = list,
          activeClassroom = active,
          students = students,
          masteryByStudent = masteryMap,
          alerts = AnalyticsEngine.computeAlerts(analyticsInputs),
          groups = AnalyticsEngine.suggestGroups(analyticsInputs, activeLang),
          frequentErrors = AnalyticsEngine.aggregateErrorPatterns(patterns),
          events = events,
        )
      }
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TeacherClassroomState())

  val selectedStudentDetail: StateFlow<StudentEntity?> = _selectedStudentIdForDetail
    .flatMapLatest { id -> if (id == null) flowOf(null) else repository.observeStudent(id) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

  val selectedStudentMastery: StateFlow<List<MasteryEntity>> = _selectedStudentIdForDetail
    .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeStudentMastery(id) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val selectedStudentEvents: StateFlow<List<LearningEventEntity>> = _selectedStudentIdForDetail
    .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeStudentEvents(id) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val selectedStudentFamilyLink: StateFlow<FamilyLinkEntity?> = _selectedStudentIdForDetail
    .flatMapLatest { id -> if (id == null) flowOf(null) else repository.observeLatestFamilyLink(id) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

  val activeDuaWorksheet: StateFlow<DuaWorksheet> = combine(
    teacherClassroomState,
    _duaLevel,
    _duaSkill,
    lang,
  ) { state, level, skill, activeLang ->
    FractionGenerator.generateDuaWorksheet(
      classroomCode = state.activeClassroom?.code ?: DemoSeeder.DEMO_CLASS_CODE,
      level = level,
      skillId = skill,
      lang = activeLang,
    )
  }.stateIn(
    viewModelScope,
    SharingStarted.WhileSubscribed(5000),
    FractionGenerator.generateDuaWorksheet(
      DemoSeeder.DEMO_CLASS_CODE,
      DuaLevel.BASE,
      SkillId.F2_EQUIVALENT,
      AppLang.ES,
    ),
  )

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
      loadStudentsForClassCode(DemoSeeder.DEMO_CLASS_CODE)
    }
  }

  fun setLanguage(newLang: AppLang) {
    viewModelScope.launch {
      prefs.setLanguage(newLang)
      // Regenerate untouched current exercise in the new language as specified in README
      val st = _studyState.value
      val currentEx = st.currentExercise
      val student = st.student
      if (currentEx != null && student != null && !st.isSubmitted && st.selectedOptionId == null) {
        val regenerated = FractionGenerator.generate(
          skillId = currentEx.skillId,
          format = currentEx.format,
          lang = newLang,
          interest = currentEx.interest,
          isScaffolding = currentEx.isScaffolding,
          isSpacedReview = currentEx.isSpacedReview,
        )
        _studyState.update { it.copy(currentExercise = regenerated) }
      }
    }
  }

  fun updateAccessibility(settings: AccessibilitySettings) {
    viewModelScope.launch { prefs.updateAccessibility(settings) }
  }

  fun clearLoginError() {
    _loginError.value = null
  }

  fun loadStudentsForClassCode(code: String) {
    viewModelScope.launch {
      val classroom = repository.findClassroomByCode(code)
      _classroomStudentsPreview.value = if (classroom != null) {
        repository.getStudentsInClassroom(classroom.id)
      } else {
        emptyList()
      }
    }
  }

  fun loginStudent(
    classCode: String,
    studentCode: String,
    pinCodes: List<String>,
    onAuthenticated: (needsOnboarding: Boolean) -> Unit,
  ) {
    viewModelScope.launch {
      val classroom = repository.findClassroomByCode(classCode)
      if (classroom == null) {
        _loginError.value = "class_not_found"
        return@launch
      }
      val student = repository.verifyStudentLogin(classCode, studentCode, pinCodes)
      if (student == null) {
        _loginError.value = "invalid_pin"
        return@launch
      }
      _loginError.value = null
      _studyState.value = StudyUiState(student = student)
      if (student.isCalibrated) {
        loadNextAdaptiveExercise(student)
        onAuthenticated(false)
      } else {
        onAuthenticated(true)
      }
    }
  }

  fun quickDemoStudent(studentCode: String, onReady: (needsOnboarding: Boolean) -> Unit) {
    viewModelScope.launch {
      val classroom = repository.findClassroomByCode(DemoSeeder.DEMO_CLASS_CODE) ?: return@launch
      val students = repository.getStudentsInClassroom(classroom.id)
      val student = students.firstOrNull { it.studentCode == studentCode } ?: return@launch
      _studyState.value = StudyUiState(student = student)
      if (student.isCalibrated) {
        loadNextAdaptiveExercise(student)
        onReady(false)
      } else {
        onReady(true)
      }
    }
  }

  fun startCalibrationFlow(
    avatar: String,
    interests: List<InterestTopic>,
    preferredFormat: PresentationFormat,
  ) {
    viewModelScope.launch {
      val studentId = _studyState.value.student?.id ?: return@launch
      val updated = repository.saveOnboardingPreferences(studentId, avatar, interests, preferredFormat)
        ?: return@launch
      val skill = SkillId.entries.first()
      val ex = FractionGenerator.generate(
        skillId = skill,
        format = preferredFormat,
        lang = lang.value,
        interest = interests.firstOrNull() ?: InterestTopic.COOKING,
      )
      _studyState.value = StudyUiState(
        student = updated,
        currentExercise = ex,
        isCalibrationMode = true,
        calibrationStep = 0,
        calibrationResults = emptyMap(),
        exerciseStartedAtMs = System.currentTimeMillis(),
      )
    }
  }

  fun selectOption(optionId: String) {
    if (_studyState.value.isSubmitted) return
    _studyState.update { it.copy(selectedOptionId = optionId) }
  }

  fun revealNextHint() {
    _studyState.update { st ->
      val next = (st.revealedHints + 1).coerceAtMost(3)
      st.copy(revealedHints = next)
    }
  }

  fun switchExerciseFormat(format: PresentationFormat) {
    val st = _studyState.value
    val ex = st.currentExercise ?: return
    val regenerated = FractionGenerator.generate(
      skillId = ex.skillId,
      format = format,
      lang = lang.value,
      interest = ex.interest,
      isScaffolding = ex.isScaffolding,
      isSpacedReview = ex.isSpacedReview,
    )
    _studyState.update {
      it.copy(
        currentExercise = regenerated,
        selectedOptionId = null,
        isSubmitted = false,
        revealedHints = 0,
      )
    }
  }

  fun submitAnswer() {
    val st = _studyState.value
    val student = st.student ?: return
    val ex = st.currentExercise ?: return
    val selectedId = st.selectedOptionId ?: return
    if (st.isSubmitted) return

    val selectedOption = ex.options.firstOrNull { it.id == selectedId } ?: return
    val isCorrect = selectedOption.id == ex.correctOptionId
    val latency = (System.currentTimeMillis() - st.exerciseStartedAtMs).coerceAtLeast(800L)
    val feedback = ExerciseContentStrings.errorFeedback(
      if (isCorrect) ErrorPattern.NONE else selectedOption.errorPattern,
      lang.value,
    )

    if (st.isCalibrationMode) {
      val updatedMap = st.calibrationResults + (ex.skillId to (isCorrect to latency))
      _studyState.update {
        it.copy(
          isSubmitted = true,
          isCorrect = isCorrect,
          feedbackText = feedback,
          calibrationResults = updatedMap,
        )
      }
      return
    }

    viewModelScope.launch {
      val nextSessionCount = st.sessionCount + 1
      val result = repository.recordExerciseAttempt(
        studentId = student.id,
        skillId = ex.skillId,
        format = ex.format,
        isCorrect = isCorrect,
        errorPattern = selectedOption.errorPattern,
        hintsUsed = st.revealedHints,
        latencyMs = latency,
        sessionCount = nextSessionCount,
        recentLatencies = st.recentLatenciesMs,
      )
      if (result != null) {
        val (updatedStudent, badges) = result
        _studyState.update {
          it.copy(
            student = updatedStudent,
            isSubmitted = true,
            isCorrect = isCorrect,
            feedbackText = feedback,
            sessionCount = nextSessionCount,
            recentLatenciesMs = (it.recentLatenciesMs + latency).takeLast(5),
            newlyUnlockedBadges = badges,
          )
        }
      }
    }
  }

  fun advanceAfterFeedback() {
    val st = _studyState.value
    val student = st.student ?: return
    viewModelScope.launch {
      if (st.isCalibrationMode) {
        val nextIndex = st.calibrationStep + 1
        if (nextIndex < SkillId.entries.size) {
          val skill = SkillId.entries[nextIndex]
          val interest = parseFirstInterest(student.interestsCsv)
          val ex = FractionGenerator.generate(
            skillId = skill,
            format = PresentationFormat.fromCode(student.preferredFormat),
            lang = lang.value,
            interest = interest,
          )
          _studyState.update {
            it.copy(
              currentExercise = ex,
              selectedOptionId = null,
              isSubmitted = false,
              revealedHints = 0,
              calibrationStep = nextIndex,
              exerciseStartedAtMs = System.currentTimeMillis(),
            )
          }
        } else {
          val calibrated = repository.recordCalibrationResult(student.id, st.calibrationResults)
            ?: student
          loadNextAdaptiveExercise(calibrated)
        }
      } else {
        loadNextAdaptiveExercise(student)
      }
    }
  }

  private suspend fun loadNextAdaptiveExercise(student: StudentEntity) {
    val mastery = repository.getStudentMasterySnapshots(student.id)
    val currentSkill = _studyState.value.currentExercise?.skillId
    val decision = AdaptiveEngine.decideNextStep(
      masteryList = mastery,
      preferredFormat = PresentationFormat.fromCode(student.preferredFormat),
      consecutiveErrors = student.consecutiveErrors,
      recentFatigueSignal = student.fatigueFlag,
      lastSkill = currentSkill,
      mood = MoodState.fromCode(student.mood),
      nowMs = System.currentTimeMillis(),
    )
    val interest = parseFirstInterest(student.interestsCsv)
    val ex = FractionGenerator.generate(
      skillId = decision.targetSkill,
      format = decision.format,
      lang = lang.value,
      interest = interest,
      isScaffolding = decision.reason == AdaptationReason.SCAFFOLDING_PREREQUISITE,
      isSpacedReview = decision.reason == AdaptationReason.SPACED_REVIEW,
    )
    _studyState.update {
      it.copy(
        student = student,
        currentExercise = ex,
        selectedOptionId = null,
        isSubmitted = false,
        feedbackText = "",
        revealedHints = 0,
        isCalibrationMode = false,
        exerciseStartedAtMs = System.currentTimeMillis(),
        showActiveBreak = decision.recommendBreak,
        screenFreeChallenge = if (decision.recommendBreak) {
          ExerciseContentStrings.screenFreeChallenge(lang.value, it.sessionCount)
        } else "",
        newlyUnlockedBadges = emptyList(),
      )
    }
  }

  fun setStudentMood(mood: MoodState) {
    val student = _studyState.value.student ?: return
    viewModelScope.launch {
      val updated = repository.updateMood(student.id, mood) ?: return@launch
      _studyState.update {
        it.copy(
          student = updated,
          showActiveBreak = mood == MoodState.TIRED,
          screenFreeChallenge = if (mood == MoodState.TIRED) {
            ExerciseContentStrings.screenFreeChallenge(lang.value, it.sessionCount)
          } else it.screenFreeChallenge,
        )
      }
    }
  }

  fun triggerManualBreak() {
    _studyState.update {
      it.copy(
        showActiveBreak = true,
        screenFreeChallenge = ExerciseContentStrings.screenFreeChallenge(lang.value, it.sessionCount + 1),
      )
    }
  }

  fun finishActiveBreak() {
    val student = _studyState.value.student ?: return
    viewModelScope.launch {
      val updated = repository.completeActiveBreak(student.id) ?: student
      _studyState.update { it.copy(student = updated, showActiveBreak = false) }
      loadNextAdaptiveExercise(updated)
    }
  }

  // Teacher actions
  fun signInTeacher(email: String, password: String, onSuccess: () -> Unit) {
    viewModelScope.launch {
      val t = repository.signInTeacher(email, password)
      if (t == null) {
        _loginError.value = "teacher_invalid"
      } else {
        _loginError.value = null
        _activeTeacher.value = t
        onSuccess()
      }
    }
  }

  fun registerTeacher(name: String, email: String, password: String, onSuccess: () -> Unit) {
    viewModelScope.launch {
      val t = repository.registerTeacher(name, email, password)
      if (t == null) {
        _loginError.value = "teacher_invalid"
      } else {
        _loginError.value = null
        _activeTeacher.value = t
        onSuccess()
      }
    }
  }

  fun quickDemoTeacher(onSuccess: () -> Unit) {
    signInTeacher(DemoSeeder.DEMO_TEACHER_EMAIL, DemoSeeder.DEMO_TEACHER_PASS, onSuccess)
  }

  fun selectClassroom(classroomId: String) {
    _selectedClassroomId.value = classroomId
  }

  fun createClassroom(name: String) {
    val teacherId = _activeTeacher.value?.id ?: DemoSeeder.DEMO_TEACHER_ID
    if (name.isBlank()) return
    viewModelScope.launch {
      val created = repository.createClassroom(teacherId, name)
      _selectedClassroomId.value = created.id
    }
  }

  fun addStudentToActiveClassroom() {
    val classroomId = teacherClassroomState.value.activeClassroom?.id ?: return
    viewModelScope.launch {
      repository.addStudentToClassroom(classroomId)
    }
  }

  fun openStudentDetail(studentId: String) {
    _selectedStudentIdForDetail.value = studentId
  }

  fun generateFamilyLink(studentId: String) {
    val classroomId = teacherClassroomState.value.activeClassroom?.id ?: return
    viewModelScope.launch {
      repository.generateFamilyLink(studentId, classroomId)
    }
  }

  fun revokeFamilyLink(link: FamilyLinkEntity) {
    viewModelScope.launch {
      repository.revokeFamilyLink(link)
    }
  }

  fun eraseStudentRgpd(studentId: String) {
    viewModelScope.launch {
      repository.eraseStudentDataRgpd(studentId)
    }
  }

  fun setDuaLevel(level: DuaLevel) {
    _duaLevel.value = level
  }

  fun setDuaSkill(skill: SkillId) {
    _duaSkill.value = skill
  }

  suspend fun exportClassroomCsv(): String {
    val classroomId = teacherClassroomState.value.activeClassroom?.id ?: DemoSeeder.DEMO_CLASS_ID
    return repository.buildClassroomCsv(classroomId)
  }

  suspend fun exportClassroomJson(): String {
    val classroomId = teacherClassroomState.value.activeClassroom?.id ?: DemoSeeder.DEMO_CLASS_ID
    return repository.buildClassroomEventsJson(classroomId)
  }

  // Family actions
  fun loadFamilySummary(token: String) {
    viewModelScope.launch {
      val summary = repository.getFamilySummary(token, lang.value)
      _familySummary.value = summary
      _familyError.value = (summary == null)
    }
  }

  fun clearFamilyError() {
    _familyError.value = false
  }

  private fun parseFirstInterest(csv: String): InterestTopic {
    val first = csv.split(",").firstOrNull()?.trim().orEmpty()
    return if (first.isBlank()) InterestTopic.COOKING else InterestTopic.fromCode(first)
  }

  class Factory(
    private val repository: KairosRepository,
    private val prefs: PreferencesManager,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return KairosViewModel(repository, prefs) as T
    }
  }
}
