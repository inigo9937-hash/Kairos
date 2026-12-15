package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.DemoSeeder
import com.example.data.local.KairosDatabase
import com.example.data.local.PreferencesManager
import com.example.data.repository.KairosRepository
import com.example.domain.i18n.KairosStrings
import com.example.ui.components.AccessibilitySheet
import com.example.ui.components.KairosTopBar
import com.example.ui.screens.FamilyScreen
import com.example.ui.screens.HomeRoleScreen
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.StudentLoginScreen
import com.example.ui.screens.StudentOnboardingScreen
import com.example.ui.screens.StudentStudyScreen
import com.example.ui.screens.TeacherAuthScreen
import com.example.ui.screens.TeacherDashboardScreen
import com.example.ui.screens.TeacherStudentDetailScreen
import com.example.ui.theme.KairosEduTheme
import com.example.ui.viewmodel.KairosViewModel

object KairosRoutes {
  const val HOME = "home"
  const val STUDENT_LOGIN = "student_login"
  const val STUDENT_ONBOARDING = "student_onboarding"
  const val STUDENT_STUDY = "student_study"
  const val TEACHER_AUTH = "teacher_auth"
  const val TEACHER_DASHBOARD = "teacher_dashboard"
  const val TEACHER_STUDENT_DETAIL = "teacher_student_detail"
  const val FAMILY = "family"
  const val PRIVACY = "privacy"
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = KairosDatabase.getInstance(applicationContext)
    val repository = KairosRepository(database.kairosDao())
    val prefs = PreferencesManager(applicationContext)

    setContent {
      val viewModel: KairosViewModel = viewModel(
        factory = KairosViewModel.Factory(repository, prefs),
      )
      KairosApp(viewModel = viewModel)
    }
  }
}

@Composable
fun KairosApp(viewModel: KairosViewModel) {
  val lang by viewModel.lang.collectAsStateWithLifecycle()
  val accessibility by viewModel.accessibility.collectAsStateWithLifecycle()
  val studyState by viewModel.studyState.collectAsStateWithLifecycle()
  val loginError by viewModel.loginError.collectAsStateWithLifecycle()
  val studentsPreview by viewModel.classroomStudentsPreview.collectAsStateWithLifecycle()
  val teacherState by viewModel.teacherClassroomState.collectAsStateWithLifecycle()
  val duaWorksheet by viewModel.activeDuaWorksheet.collectAsStateWithLifecycle()
  val duaLevel by viewModel.duaLevel.collectAsStateWithLifecycle()
  val duaSkill by viewModel.duaSkill.collectAsStateWithLifecycle()
  val duaIntelligence by viewModel.duaIntelligence.collectAsStateWithLifecycle()
  val teamSize by viewModel.teamSize.collectAsStateWithLifecycle()
  val teamFocusSkill by viewModel.teamFocusSkill.collectAsStateWithLifecycle()
  val projectCourse by viewModel.projectCourse.collectAsStateWithLifecycle()
  val projectAxis by viewModel.projectAxis.collectAsStateWithLifecycle()
  val projectSubjects by viewModel.projectSubjects.collectAsStateWithLifecycle()
  val projectDraft by viewModel.activeProjectDraft.collectAsStateWithLifecycle()
  val studentDetail by viewModel.selectedStudentDetail.collectAsStateWithLifecycle()
  val studentMastery by viewModel.selectedStudentMastery.collectAsStateWithLifecycle()
  val studentEvents by viewModel.selectedStudentEvents.collectAsStateWithLifecycle()
  val studentFamilyLink by viewModel.selectedStudentFamilyLink.collectAsStateWithLifecycle()
  val familySummary by viewModel.familySummary.collectAsStateWithLifecycle()
  val familyError by viewModel.familyError.collectAsStateWithLifecycle()
  val missionState by viewModel.studentMissionState.collectAsStateWithLifecycle()

  val navController = rememberNavController()
  val navBackStack by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStack?.destination?.route ?: KairosRoutes.HOME
  var showA11ySheet by remember { mutableStateOf(false) }

  val strings = KairosStrings.ui(lang)
  val topBarTitle = when (currentRoute) {
    KairosRoutes.STUDENT_LOGIN -> strings.studentLoginTitle
    KairosRoutes.STUDENT_ONBOARDING -> strings.onboardingTitle
    KairosRoutes.STUDENT_STUDY -> strings.roleStudent
    KairosRoutes.TEACHER_AUTH -> strings.teacherLoginTitle
    KairosRoutes.TEACHER_DASHBOARD -> teacherState.activeClassroom?.name ?: strings.teacherLoginTitle
    KairosRoutes.TEACHER_STUDENT_DETAIL -> studentDetail?.studentCode ?: strings.studentDetailTitle
    KairosRoutes.FAMILY -> strings.familyAccessTitle
    KairosRoutes.PRIVACY -> strings.privacyTitle
    else -> strings.appTitle
  }

  KairosEduTheme(
    highContrast = accessibility.highContrast,
    textScale = accessibility.textSize.scale,
    dyslexiaMode = accessibility.dyslexiaMode,
  ) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      topBar = {
        KairosTopBar(
          title = topBarTitle,
          lang = lang,
          showBack = currentRoute != KairosRoutes.HOME,
          onBack = { navController.popBackStack() },
          onSelectLang = viewModel::setLanguage,
          onOpenAccessibility = { showA11ySheet = true },
        )
      },
    ) { innerPadding ->
      NavHost(
        navController = navController,
        startDestination = KairosRoutes.HOME,
        modifier = Modifier.padding(innerPadding),
      ) {
        composable(KairosRoutes.HOME) {
          HomeRoleScreen(
            lang = lang,
            onSelectStudent = {
              viewModel.clearLoginError()
              navController.navigate(KairosRoutes.STUDENT_LOGIN)
            },
            onSelectTeacher = {
              viewModel.clearLoginError()
              navController.navigate(KairosRoutes.TEACHER_AUTH)
            },
            onSelectFamily = {
              viewModel.clearFamilyError()
              navController.navigate(KairosRoutes.FAMILY)
            },
            onQuickDemoStudentStudy = {
              viewModel.quickDemoStudent("A-07") { needsOnboarding ->
                navController.navigate(
                  if (needsOnboarding) KairosRoutes.STUDENT_ONBOARDING else KairosRoutes.STUDENT_STUDY,
                )
              }
            },
            onQuickDemoStudentCalibration = {
              viewModel.quickDemoStudent("A-01") { needsOnboarding ->
                navController.navigate(
                  if (needsOnboarding) KairosRoutes.STUDENT_ONBOARDING else KairosRoutes.STUDENT_STUDY,
                )
              }
            },
            onQuickDemoTeacher = {
              viewModel.quickDemoTeacher {
                navController.navigate(KairosRoutes.TEACHER_DASHBOARD)
              }
            },
            onQuickDemoFamily = {
              viewModel.loadFamilySummary(DemoSeeder.DEMO_FAMILY_TOKEN)
              navController.navigate(KairosRoutes.FAMILY)
            },
            onOpenPrivacy = { navController.navigate(KairosRoutes.PRIVACY) },
          )
        }

        composable(KairosRoutes.STUDENT_LOGIN) {
          StudentLoginScreen(
            lang = lang,
            studentsInClass = studentsPreview,
            loginError = loginError,
            onClassCodeChanged = viewModel::loadStudentsForClassCode,
            onClearError = viewModel::clearLoginError,
            onSubmitLogin = { classCode, studentCode, pinCodes ->
              viewModel.loginStudent(classCode, studentCode, pinCodes) { needsOnboarding ->
                navController.navigate(
                  if (needsOnboarding) KairosRoutes.STUDENT_ONBOARDING else KairosRoutes.STUDENT_STUDY,
                ) {
                  popUpTo(KairosRoutes.STUDENT_LOGIN) { inclusive = true }
                }
              }
            },
          )
        }

        composable(KairosRoutes.STUDENT_ONBOARDING) {
          StudentOnboardingScreen(
            lang = lang,
            initialAvatar = studyState.student?.avatar ?: "🦊",
            onStartCalibration = { avatar, interests, format, miResponses ->
              viewModel.startCalibrationFlow(avatar, interests, format, miResponses)
              navController.navigate(KairosRoutes.STUDENT_STUDY) {
                popUpTo(KairosRoutes.STUDENT_ONBOARDING) { inclusive = true }
              }
            },
          )
        }

        composable(KairosRoutes.STUDENT_STUDY) {
          StudentStudyScreen(
            lang = lang,
            state = studyState,
            reduceMotion = accessibility.reduceMotion,
            onSelectFormat = viewModel::switchExerciseFormat,
            onSelectOption = viewModel::selectOption,
            onRevealHint = viewModel::revealNextHint,
            onSubmitAnswer = viewModel::submitAnswer,
            onNextChallenge = viewModel::advanceAfterFeedback,
            onSetMood = viewModel::setStudentMood,
            onTriggerBreak = viewModel::triggerManualBreak,
            onFinishBreak = viewModel::finishActiveBreak,
            missionState = missionState,
            onSubmitCourseDiagnostic = viewModel::submitCourseDiagnostic,
            onCompleteProjectPhaseBonus = viewModel::completeStudentProjectPhaseBonus,
          )
        }

        composable(KairosRoutes.TEACHER_AUTH) {
          TeacherAuthScreen(
            lang = lang,
            loginError = loginError,
            onClearError = viewModel::clearLoginError,
            onSignIn = { email, pass ->
              viewModel.signInTeacher(email, pass) {
                navController.navigate(KairosRoutes.TEACHER_DASHBOARD) {
                  popUpTo(KairosRoutes.TEACHER_AUTH) { inclusive = true }
                }
              }
            },
            onRegister = { name, email, pass ->
              viewModel.registerTeacher(name, email, pass) {
                navController.navigate(KairosRoutes.TEACHER_DASHBOARD) {
                  popUpTo(KairosRoutes.TEACHER_AUTH) { inclusive = true }
                }
              }
            },
            onDemoSignIn = {
              viewModel.quickDemoTeacher {
                navController.navigate(KairosRoutes.TEACHER_DASHBOARD) {
                  popUpTo(KairosRoutes.TEACHER_AUTH) { inclusive = true }
                }
              }
            },
          )
        }

        composable(KairosRoutes.TEACHER_DASHBOARD) {
          TeacherDashboardScreen(
            lang = lang,
            state = teacherState,
            worksheet = duaWorksheet,
            duaLevel = duaLevel,
            duaSkill = duaSkill,
            duaIntelligence = duaIntelligence,
            teamSize = teamSize,
            teamFocusSkill = teamFocusSkill,
            projectCourse = projectCourse,
            projectAxis = projectAxis,
            projectSubjects = projectSubjects,
            projectDraft = projectDraft,
            onSelectClassroom = viewModel::selectClassroom,
            onCreateClassroom = viewModel::createClassroom,
            onUpdateClassroomCourse = viewModel::updateActiveClassroomCourse,
            onAddStudent = viewModel::addStudentToActiveClassroom,
            onOpenStudentDetail = { studentId ->
              viewModel.openStudentDetail(studentId)
              navController.navigate(KairosRoutes.TEACHER_STUDENT_DETAIL)
            },
            onSelectDuaLevel = viewModel::setDuaLevel,
            onSelectDuaSkill = viewModel::setDuaSkill,
            onSelectDuaIntelligence = viewModel::setDuaIntelligence,
            onSelectTeamSize = viewModel::setTeamSize,
            onSelectTeamFocusSkill = viewModel::setTeamFocusSkill,
            onSelectProjectCourse = viewModel::selectProjectCourse,
            onSelectProjectAxis = viewModel::selectProjectAxis,
            onToggleProjectSubject = viewModel::toggleProjectSubject,
            onRegenerateProjectDraft = viewModel::regenerateProjectDraft,
            onSaveProject = viewModel::saveTransversalProject,
            onActivateProject = viewModel::activateProjectForClassroom,
            onSaveProjectEvaluation = viewModel::saveProjectEvaluation,
            onLoadProject = viewModel::loadProjectIntoStudio,
            onDeleteProject = viewModel::deleteTransversalProject,
            onExportCsv = viewModel::exportClassroomCsv,
            onExportJson = viewModel::exportClassroomJson,
          )
        }

        composable(KairosRoutes.TEACHER_STUDENT_DETAIL) {
          TeacherStudentDetailScreen(
            lang = lang,
            student = studentDetail,
            mastery = studentMastery,
            events = studentEvents,
            familyLink = studentFamilyLink,
            onGenerateFamilyLink = viewModel::generateFamilyLink,
            onRevokeFamilyLink = viewModel::revokeFamilyLink,
            onEraseRgpd = viewModel::eraseStudentRgpd,
            onSaveIntelligenceAdaptation = viewModel::saveTeacherIntelligenceAdaptation,
            onSaveDuaAndObservedMi = viewModel::updateStudentDuaAndObservedMi,
            onRotatePin = viewModel::rotateStudentPin,
          )
        }

        composable(KairosRoutes.FAMILY) {
          FamilyScreen(
            lang = lang,
            summary = familySummary,
            hasError = familyError,
            onClearError = viewModel::clearFamilyError,
            onLoadToken = viewModel::loadFamilySummary,
          )
        }

        composable(KairosRoutes.PRIVACY) {
          PrivacyScreen(lang = lang)
        }
      }
    }

    if (showA11ySheet) {
      AccessibilitySheet(
        lang = lang,
        settings = accessibility,
        onUpdateSettings = viewModel::updateAccessibility,
        onSelectLang = viewModel::setLanguage,
        onOpenPrivacy = { navController.navigate(KairosRoutes.PRIVACY) },
        onDismiss = { showA11ySheet = false },
      )
    }
  }
}
