package com.example.domain.i18n

import com.example.domain.model.AppLang
import com.example.domain.model.DuaSupportFlag

data class TeacherSuiteUiStrings(
  // Classroom MI Radiography
  val classRadiographyTitle: String,
  val classRadiographySubtitle: String,
  val calibratedCountLabel: String,
  // Student detail: PIN, DUA screening, MI observation, diagnostic
  val pinSectionTitle: String,
  val currentPinLabel: String,
  val resetPinButton: String,
  val pinRotatedBanner: String,
  val duaScreeningTitle: String,
  val duaScreeningDesc: String,
  val miTeacherAdjustTitle: String,
  val saveScreeningButton: String,
  val screeningSavedBanner: String,
  val diagnosticResultTitle: String,
  val diagnosticNotTaken: String,
  // Project activation & evaluation notebook
  val activateProjectButton: String,
  val activeProjectBadge: String,
  val evaluateRubricButton: String,
  val rubricDialogTitle: String,
  val selectStudentForEval: String,
  val evidenceNoteLabel: String,
  val saveEvaluationButton: String,
  val evaluationSavedBanner: String,
  val exportEvalActa: String,
  val rubricLevels: List<String>, // 1..4
  val evaluatedCountLabel: String,
  // Student Mission & Course Diagnostic
  val studentProjectChip: String,
  val studentMissionTitle: String,
  val myTeamTitle: String,
  val myRoleTitle: String,
  val phaseChecklistTitle: String,
  val completePhaseBonus: String,
  val courseDiagnosticButton: String,
  val courseDiagnosticTitle: String,
  val diagnosticSubmitButton: String,
  val diagnosticScoreBanner: String,
)

object TeacherSuiteStrings {
  fun ui(lang: AppLang): TeacherSuiteUiStrings = when (lang) {
    AppLang.ES -> TeacherSuiteUiStrings(
      classRadiographyTitle = "Radiografía de Inteligencias del Aula",
      classRadiographySubtitle = "Perfil promedio del grupo calibrado para equilibrar actividades DUA y agrupamientos.",
      calibratedCountLabel = "%d/%d calibrados",
      pinSectionTitle = "PIN de pictogramas del alumno",
      currentPinLabel = "PIN actual",
      resetPinButton = "Rotar PIN",
      pinRotatedBanner = "Nuevo PIN guardado",
      duaScreeningTitle = "Cribado DUA y observación docente",
      duaScreeningDesc = "Marca las medidas de acceso que necesita el estudiante y ajusta sus fortalezas observadas en clase.",
      miTeacherAdjustTitle = "Ajuste observacional de Inteligencias",
      saveScreeningButton = "Guardar cribado y ajustes",
      screeningSavedBanner = "Cribado DUA e inteligencias guardados",
      diagnosticResultTitle = "Diagnóstico competencial del curso",
      diagnosticNotTaken = "Pendiente de realizar por el estudiante.",
      activateProjectButton = "Activar para el aula",
      activeProjectBadge = "Activo en clase",
      evaluateRubricButton = "Evaluar criterios",
      rubricDialogTitle = "Cuaderno de evaluación por criterios",
      selectStudentForEval = "Alumno/a a evaluar",
      evidenceNoteLabel = "Evidencia observada / comentario",
      saveEvaluationButton = "Guardar evaluación",
      evaluationSavedBanner = "Evaluación guardada",
      exportEvalActa = "Acta PDF",
      rubricLevels = listOf("1 · Inicio", "2 · Proceso", "3 · Logrado", "4 · Experto"),
      evaluatedCountLabel = "%d evaluados",
      studentProjectChip = "Mi Proyecto",
      studentMissionTitle = "Proyecto Transversal del Aula",
      myTeamTitle = "Tu equipo cooperativo",
      myRoleTitle = "Tu rol según tu inteligencia fuerte",
      phaseChecklistTitle = "Fases de tu misión",
      completePhaseBonus = "+10 pts por fase",
      courseDiagnosticButton = "Diagnóstico del curso",
      courseDiagnosticTitle = "Evaluación inicial del curso",
      diagnosticSubmitButton = "Enviar diagnóstico",
      diagnosticScoreBanner = "Resultado: %d/%d competencias base",
    )

    AppLang.EU -> TeacherSuiteUiStrings(
      classRadiographyTitle = "Gelako Adimenen Erradiografia",
      classRadiographySubtitle = "Kalibratutako taldearen batez besteko profila, IUD jarduerak orekatzeko.",
      calibratedCountLabel = "%d/%d kalibratuta",
      pinSectionTitle = "Ikaslearen piktograma-PINa",
      currentPinLabel = "Uneko PINa",
      resetPinButton = "Aldatu PINa",
      pinRotatedBanner = "PIN berria gordeta",
      duaScreeningTitle = "IUD baheketa eta irakaslearen behaketa",
      duaScreeningDesc = "Markatu ikasleak behar dituen irisgarritasun-neurriak eta egokitu gelan behatutako indarguneak.",
      miTeacherAdjustTitle = "Adimenen behaketa-doikuntza",
      saveScreeningButton = "Gorde baheketa eta doikuntzak",
      screeningSavedBanner = "IUD baheketa eta adimenak gordeta",
      diagnosticResultTitle = "Mailako konpetentzia-diagnostikoa",
      diagnosticNotTaken = "Ikasleak egiteke du oraindik.",
      activateProjectButton = "Aktibatu gelan",
      activeProjectBadge = "Gelan aktibo",
      evaluateRubricButton = "Ebaluatu irizpideak",
      rubricDialogTitle = "Irizpideen araberako ebaluazio-koadernoa",
      selectStudentForEval = "Ebaluatzeko ikaslea",
      evidenceNoteLabel = "Behatutako ebidentzia / oharra",
      saveEvaluationButton = "Gorde ebaluazioa",
      evaluationSavedBanner = "Ebaluazioa gordeta",
      exportEvalActa = "Akta PDF",
      rubricLevels = listOf("1 · Hasiera", "2 · Prozesuan", "3 · Lortuta", "4 · Aditua"),
      evaluatedCountLabel = "%d ebaluatuta",
      studentProjectChip = "Nire Proiektua",
      studentMissionTitle = "Gelako Zeharkako Proiektua",
      myTeamTitle = "Zure talde kooperatiboa",
      myRoleTitle = "Zure rol nagusia adimenaren arabera",
      phaseChecklistTitle = "Misioaren faseak",
      completePhaseBonus = "+10 pt faseko",
      courseDiagnosticButton = "Mailako diagnostikoa",
      courseDiagnosticTitle = "Mailako hasierako ebaluazioa",
      diagnosticSubmitButton = "Bidali diagnostikoa",
      diagnosticScoreBanner = "Emaitza: %d/%d oinarrizko konpetentzia",
    )

    AppLang.EN -> TeacherSuiteUiStrings(
      classRadiographyTitle = "Classroom Intelligence Snapshot",
      classRadiographySubtitle = "Average MI profile across calibrated students to balance UDL planning and team roles.",
      calibratedCountLabel = "%d/%d calibrated",
      pinSectionTitle = "Student Pictogram PIN",
      currentPinLabel = "Current PIN",
      resetPinButton = "Rotate PIN",
      pinRotatedBanner = "New PIN saved",
      duaScreeningTitle = "UDL Screening & Teacher Observation",
      duaScreeningDesc = "Tag access accommodations needed and fine-tune observed Multiple Intelligences.",
      miTeacherAdjustTitle = "Observed Intelligence Adjustments",
      saveScreeningButton = "Save screening & adjustments",
      screeningSavedBanner = "UDL screening and intelligences saved",
      diagnosticResultTitle = "Grade Competence Diagnostic",
      diagnosticNotTaken = "Not yet completed by student.",
      activateProjectButton = "Activate for class",
      activeProjectBadge = "Active in class",
      evaluateRubricButton = "Evaluate criteria",
      rubricDialogTitle = "Criteria Rubric Notebook",
      selectStudentForEval = "Student to assess",
      evidenceNoteLabel = "Observed evidence / note",
      saveEvaluationButton = "Save evaluation",
      evaluationSavedBanner = "Evaluation saved",
      exportEvalActa = "Report PDF",
      rubricLevels = listOf("1 · Emerging", "2 · Developing", "3 · Proficient", "4 · Exemplary"),
      evaluatedCountLabel = "%d assessed",
      studentProjectChip = "My Project",
      studentMissionTitle = "Classroom Cross-Curricular Project",
      myTeamTitle = "Your Cooperative Team",
      myRoleTitle = "Your Role by Top Intelligence",
      phaseChecklistTitle = "Mission Phases",
      completePhaseBonus = "+10 pts per phase",
      courseDiagnosticButton = "Grade diagnostic",
      courseDiagnosticTitle = "Grade Initial Diagnostic",
      diagnosticSubmitButton = "Submit diagnostic",
      diagnosticScoreBanner = "Score: %d/%d core competences",
    )
  }

  fun duaFlagLabel(flag: DuaSupportFlag, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (flag) {
      DuaSupportFlag.EASY_READ -> "Lectura fácil"
      DuaSupportFlag.VISUAL_SCAFFOLD -> "Apoyo visual"
      DuaSupportFlag.FREQUENT_BREAKS -> "Pausas frecuentes"
      DuaSupportFlag.AUDIO_TTS -> "Lectura en voz alta"
      DuaSupportFlag.ENRICHMENT -> "Ampliación / reto"
    }
    AppLang.EU -> when (flag) {
      DuaSupportFlag.EASY_READ -> "Irakurketa erraza"
      DuaSupportFlag.VISUAL_SCAFFOLD -> "Laguntza bisuala"
      DuaSupportFlag.FREQUENT_BREAKS -> "Atsedenaldi sarriak"
      DuaSupportFlag.AUDIO_TTS -> "Ozenki entzutea"
      DuaSupportFlag.ENRICHMENT -> "Zabaltze-erronka"
    }
    AppLang.EN -> when (flag) {
      DuaSupportFlag.EASY_READ -> "Easy Read"
      DuaSupportFlag.VISUAL_SCAFFOLD -> "Visual scaffold"
      DuaSupportFlag.FREQUENT_BREAKS -> "Frequent breaks"
      DuaSupportFlag.AUDIO_TTS -> "Audio TTS"
      DuaSupportFlag.ENRICHMENT -> "Extension challenge"
    }
  }
}
