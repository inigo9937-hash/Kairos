package com.example.domain.i18n

import com.example.domain.model.AlertType
import com.example.domain.model.AppLang
import com.example.domain.model.BadgeId
import com.example.domain.model.DuaLevel
import com.example.domain.model.InterestTopic
import com.example.domain.model.MoodState
import com.example.domain.model.PresentationFormat
import com.example.domain.model.SkillId
import com.example.domain.model.TextSizeLevel
import java.util.Calendar

data class UiStrings(
  val appTitle: String,
  val subtitleHero: String,
  val roleStudent: String,
  val roleStudentDesc: String,
  val roleTeacher: String,
  val roleTeacherDesc: String,
  val roleFamily: String,
  val roleFamilyDesc: String,
  val quickDemoTitle: String,
  val quickDemoHint: String,
  val quickDemoStudent: String,
  val quickDemoUncalibrated: String,
  val quickDemoTeacher: String,
  val quickDemoFamily: String,
  val accessibilityTitle: String,
  val textSizeLabel: String,
  val textNormal: String,
  val textLarge: String,
  val textExtraLarge: String,
  val highContrastLabel: String,
  val dyslexiaLabel: String,
  val reduceMotionLabel: String,
  val privacyButton: String,
  val privacyTitle: String,
  val privacyBody: String,
  val back: String,
  val close: String,
  val continueLabel: String,
  val confirm: String,
  val cancel: String,
  // Student login
  val studentLoginTitle: String,
  val classCodeLabel: String,
  val studentCodeLabel: String,
  val selectStudentPrompt: String,
  val pinPrompt: String,
  val pinClear: String,
  val enterClassButton: String,
  val invalidClassCode: String,
  val invalidPin: String,
  // Student onboarding
  val onboardingTitle: String,
  val chooseAvatar: String,
  val chooseInterests: String,
  val chooseFormat: String,
  val startCalibration: String,
  val calibrationBadge: String,
  val calibrationStep: String,
  // Student study
  val effortPoints: String,
  val readAloud: String,
  val stopReading: String,
  val needHint: String,
  val hintLevelLabel: String,
  val checkAnswer: String,
  val nextChallenge: String,
  val scaffoldingBanner: String,
  val spacedReviewBanner: String,
  val moodCheckTitle: String,
  val activeBreakTitle: String,
  val activeBreakDesc: String,
  val screenFreeTitle: String,
  val breakDoneButton: String,
  val badgesTitle: String,
  val noBadgesYet: String,
  val correctTitle: String,
  val tryAgainTitle: String,
  // Teacher
  val teacherLoginTitle: String,
  val teacherEmailLabel: String,
  val teacherPassLabel: String,
  val teacherNameLabel: String,
  val signIn: String,
  val createAccount: String,
  val demoTeacherFill: String,
  val invalidTeacherCreds: String,
  val tabHeatmap: String,
  val tabAlerts: String,
  val tabGroups: String,
  val tabWorksheets: String,
  val classroomSelector: String,
  val newClassroom: String,
  val classroomNameLabel: String,
  val addStudent: String,
  val printPinCards: String,
  val exportCsv: String,
  val exportJson: String,
  val frequentErrorsTitle: String,
  val noAlertsMessage: String,
  val viewStudent: String,
  val assignSupport: String,
  val uncalibratedShort: String,
  val masteredShort: String,
  val progressShort: String,
  val supportShort: String,
  // Teacher student detail
  val studentDetailTitle: String,
  val masteryBySkill: String,
  val recentEvents: String,
  val familyLinkTitle: String,
  val generateFamilyLink: String,
  val revokeLink: String,
  val linkRevoked: String,
  val linkExpiresOn: String,
  val copyCode: String,
  val rgpdEraseTitle: String,
  val rgpdEraseButton: String,
  val rgpdEraseConfirm: String,
  val rgpdErasedToast: String,
  // DUA Worksheets
  val duaLevelLabel: String,
  val duaSkillLabel: String,
  val printPdfButton: String,
  val shareHtmlButton: String,
  // Family
  val familyAccessTitle: String,
  val familyTokenLabel: String,
  val openSummary: String,
  val invalidOrExpiredLink: String,
  val familyPracticeWeek: String,
  val familyMinutesUnit: String,
  val familyEffortLabel: String,
  val familyCurrentFocus: String,
  val familyMoodLabel: String,
  val familyBadgesLabel: String,
  val familyHomeIdeasTitle: String,
  val familyNoGradesNote: String,
)

object KairosStrings {
  fun ui(lang: AppLang): UiStrings = when (lang) {
    AppLang.ES -> UiStrings(
      appTitle = "KAIROS EDU",
      subtitleHero = "Tutor adaptativo basado en Inteligencias Múltiples · Fracciones 5.º Primaria",
      roleStudent = "Soy Alumno/a",
      roleStudentDesc = "Entra con tu código de clase y tu PIN de 3 pictogramas",
      roleTeacher = "Soy Docente",
      roleTeacherDesc = "Mapa de calor en vivo, alertas, fichas DUA y enlaces familiares",
      roleFamily = "Familia",
      roleFamilyDesc = "Resumen semanal de esfuerzo, bienestar e ideas para casa",
      quickDemoTitle = "Acceso rápido de demostración (DEMO5B)",
      quickDemoHint = "Prueba cada perfil al instante o crea tu propia aula",
      quickDemoStudent = "Alumno A-07 (Estudio)",
      quickDemoUncalibrated = "Alumno A-01 (Calibración)",
      quickDemoTeacher = "Docente demo",
      quickDemoFamily = "Vista Familia A-07",
      accessibilityTitle = "Accesibilidad e idioma",
      textSizeLabel = "Tamaño del texto",
      textNormal = "Normal",
      textLarge = "Grande",
      textExtraLarge = "Muy grande",
      highContrastLabel = "Alto contraste",
      dyslexiaLabel = "Modo dislexia (Lexend + espaciado)",
      reduceMotionLabel = "Sin animaciones",
      privacyButton = "Privacidad y RGPD",
      privacyTitle = "Privacidad, menores y RGPD",
      privacyBody = "KAIROS EDU utiliza códigos anónimos (A-01, A-02…) y PIN de pictogramas para proteger la identidad del alumnado menor. Los datos se almacenan localmente en el dispositivo sin publicidad ni rastreadores, y el profesorado puede exportar o borrar íntegramente el historial de cualquier estudiante en cumplimiento del RGPD (art. 17).",
      back = "Volver",
      close = "Cerrar",
      continueLabel = "Continuar",
      confirm = "Confirmar",
      cancel = "Cancelar",
      studentLoginTitle = "Entrada del alumno/a",
      classCodeLabel = "Código de clase (ej. DEMO5B)",
      studentCodeLabel = "Tu código (ej. A-07)",
      selectStudentPrompt = "Elige tu código de clase",
      pinPrompt = "Toca tus 3 pictogramas secretos",
      pinClear = "Borrar PIN",
      enterClassButton = "Entrar a practicar",
      invalidClassCode = "No encontramos esa clase. Prueba DEMO5B.",
      invalidPin = "Ese PIN no coincide. Pide ayuda a tu profe.",
      onboardingTitle = "Preparamos tu tutor",
      chooseAvatar = "1. Elige tu avatar",
      chooseInterests = "2. Elige 2 temas que te gusten",
      chooseFormat = "3. ¿Cómo prefieres aprender?",
      startCalibration = "Empezar 5 micro-retos",
      calibrationBadge = "Calibración inicial",
      calibrationStep = "Reto %d de 5",
      effortPoints = "%d pts de esfuerzo",
      readAloud = "Escuchar",
      stopReading = "Pausar voz",
      needHint = "Pista (%d/3)",
      hintLevelLabel = "Pista nivel %d",
      checkAnswer = "Comprobar",
      nextChallenge = "Siguiente reto",
      scaffoldingBanner = "Paso atrás de apoyo: reforzamos la base antes de seguir",
      spacedReviewBanner = "Repaso espaciado: recordamos lo aprendido",
      moodCheckTitle = "¿Cómo te sientes ahora?",
      activeBreakTitle = "Pausa activa de energía",
      activeBreakDesc = "Has hecho un gran esfuerzo. Vamos a descansar los ojos y mover el cuerpo 30 segundos.",
      screenFreeTitle = "Reto sin pantalla",
      breakDoneButton = "¡Listo, seguimos!",
      badgesTitle = "Tus insignias de esfuerzo",
      noBadgesYet = "Sigue practicando para desbloquear tu primera insignia.",
      correctTitle = "¡Muy bien pensado!",
      tryAgainTitle = "Casi lo tienes, miremos juntos",
      teacherLoginTitle = "Panel Docente",
      teacherEmailLabel = "Correo docente",
      teacherPassLabel = "Contraseña",
      teacherNameLabel = "Nombre completo",
      signIn = "Iniciar sesión",
      createAccount = "Crear cuenta docente",
      demoTeacherFill = "Entrar con cuenta demo (demo@kairos.edu)",
      invalidTeacherCreds = "Correo o contraseña incorrectos.",
      tabHeatmap = "Mapa de calor",
      tabAlerts = "Alertas",
      tabGroups = "Grupos",
      tabWorksheets = "Fichas DUA",
      classroomSelector = "Aula activa",
      newClassroom = "Nueva aula",
      classroomNameLabel = "Nombre del aula (ej. 5.º A)",
      addStudent = "Añadir alumno",
      printPinCards = "Tarjetas PIN",
      exportCsv = "Exportar CSV",
      exportJson = "Eventos JSON",
      frequentErrorsTitle = "Errores frecuentes del aula",
      noAlertsMessage = "Todo el alumnado está en ritmo adecuado ahora mismo.",
      viewStudent = "Ver ficha",
      assignSupport = "Ficha Apoyo",
      uncalibratedShort = "Sin calibrar",
      masteredShort = "Dominado",
      progressShort = "En proceso",
      supportShort = "Apoyo",
      studentDetailTitle = "Ficha del estudiante",
      masteryBySkill = "Dominio estimado (BKT)",
      recentEvents = "Registro reciente de actividad",
      familyLinkTitle = "Enlace semanal para familias",
      generateFamilyLink = "Generar código familiar (90 días)",
      revokeLink = "Revocar enlace",
      linkRevoked = "Enlace revocado",
      linkExpiresOn = "Válido hasta %s",
      copyCode = "Compartir código",
      rgpdEraseTitle = "Derecho de supresión (RGPD art. 17)",
      rgpdEraseButton = "Borrar datos del alumno",
      rgpdEraseConfirm = "Se eliminarán su historial adaptativo, puntos, eventos y enlaces familiares manteniendo solo el código anónimo del aula. ¿Continuar?",
      rgpdErasedToast = "Datos del alumno eliminados conforme al RGPD.",
      duaLevelLabel = "Nivel DUA",
      duaSkillLabel = "Contenido",
      printPdfButton = "Imprimir / PDF",
      shareHtmlButton = "Compartir HTML",
      familyAccessTitle = "Resumen semanal para familias",
      familyTokenLabel = "Código familiar (ej. FAM-A07)",
      openSummary = "Ver resumen semanal",
      invalidOrExpiredLink = "Código familiar no válido, caducado o revocado.",
      familyPracticeWeek = "Tiempo de práctica esta semana",
      familyMinutesUnit = "min",
      familyEffortLabel = "Puntos de esfuerzo",
      familyCurrentFocus = "Foco actual de aprendizaje",
      familyMoodLabel = "Bienestar emocional",
      familyBadgesLabel = "Logros e insignias",
      familyHomeIdeasTitle = "Ideas sin pantallas para casa",
      familyNoGradesNote = "Sin notas ni comparaciones: este resumen celebra el proceso, el bienestar y el esfuerzo.",
    )

    AppLang.EU -> UiStrings(
      appTitle = "KAIROS EDU",
      subtitleHero = "Adimen Anitzetan oinarritutako zatikien tutorea · LH 5",
      roleStudent = "Ikaslea naiz",
      roleStudentDesc = "Sartu gelako kodearekin eta 3 piktogramako PINarekin",
      roleTeacher = "Irakaslea naiz",
      roleTeacherDesc = "Bero-mapa zuzenean, alertak, IUD fitxak eta familia-estekak",
      roleFamily = "Familia",
      roleFamilyDesc = "Asteko laburpena: ahalegina, ongizatea eta etxerako ideiak",
      quickDemoTitle = "Demo sarbide azkarra (DEMO5B)",
      quickDemoHint = "Probatu profil bakoitza berehala edo sortu zure gela",
      quickDemoStudent = "A-07 ikaslea (Ikasketa)",
      quickDemoUncalibrated = "A-01 ikaslea (Kalibrazioa)",
      quickDemoTeacher = "Demo irakaslea",
      quickDemoFamily = "A-07 Familia ikuspegia",
      accessibilityTitle = "Irisgarritasuna eta hizkuntza",
      textSizeLabel = "Testuaren tamaina",
      textNormal = "Arrunta",
      textLarge = "Handia",
      textExtraLarge = "Oso handia",
      highContrastLabel = "Kontraste handia",
      dyslexiaLabel = "Dislexia modua (Lexend + tartea)",
      reduceMotionLabel = "Animaziorik gabe",
      privacyButton = "Pribatutasuna eta DBEO",
      privacyTitle = "Pribatutasuna, adingabeak eta DBEO",
      privacyBody = "KAIROS EDUk kode anonimoak (A-01, A-02…) eta piktograma-PINak erabiltzen ditu ikasleen nortasuna babesteko. Datuak gailuan bertan gordetzen dira publizitaterik eta jarraitzailerik gabe, eta irakasleek edozein ikasleren historia esportatu edo ezabatu dezakete DBEOren 17. artikuluaren arabera.",
      back = "Itzuli",
      close = "Itxi",
      continueLabel = "Jarraitu",
      confirm = "Baieztatu",
      cancel = "Utzi",
      studentLoginTitle = "Ikaslearen sarrera",
      classCodeLabel = "Gelako kodea (adib. DEMO5B)",
      studentCodeLabel = "Zure kodea (adib. A-07)",
      selectStudentPrompt = "Aukeratu gelako kodea",
      pinPrompt = "Ukitu zure 3 piktograma sekretuak",
      pinClear = "Garbitu PINa",
      enterClassButton = "Sartu praktikatzera",
      invalidClassCode = "Ez dugu gela hori aurkitu. Probatu DEMO5B.",
      invalidPin = "PIN hori ez dator bat. Eskatu laguntza irakasleari.",
      onboardingTitle = "Zure tutorea prestatzen",
      chooseAvatar = "1. Aukeratu zure abatarra",
      chooseInterests = "2. Aukeratu gustuko 2 gai",
      chooseFormat = "3. Nola ikasi nahiago duzu?",
      startCalibration = "Hasi 5 mikro-erronka",
      calibrationBadge = "Hasierako kalibrazioa",
      calibrationStep = "5etik %d. erronka",
      effortPoints = "%d ahalegin puntu",
      readAloud = "Entzun",
      stopReading = "Isildu",
      needHint = "Pista (%d/3)",
      hintLevelLabel = "%d. mailako pista",
      checkAnswer = "Egiaztatu",
      nextChallenge = "Hurrengo erronka",
      scaffoldingBanner = "Laguntza-pausoa: oinarria sendotuko dugu jarraitu aurretik",
      spacedReviewBanner = "Tartekatutako errepasoa: ikasitakoa gogoratzen",
      moodCheckTitle = "Nola sentitzen zara orain?",
      activeBreakTitle = "Atsedenaldi aktiboa",
      activeBreakDesc = "Ahalegin handia egin duzu. Atseden har dezagun 30 segundoz.",
      screenFreeTitle = "Pantailarik gabeko erronka",
      breakDoneButton = "Prest, jarrai dezagun!",
      badgesTitle = "Zure ahalegin-dominak",
      noBadgesYet = "Jarraitu praktikatzen zure lehen domina lortzeko.",
      correctTitle = "Oso ondo pentsatua!",
      tryAgainTitle = "Ia lortu duzu, begira dezagun elkarrekin",
      teacherLoginTitle = "Irakaslearen Panela",
      teacherEmailLabel = "Irakaslearen posta",
      teacherPassLabel = "Pasahitza",
      teacherNameLabel = "Izen-abizenak",
      signIn = "Hasi saioa",
      createAccount = "Sortu irakasle-kontua",
      demoTeacherFill = "Sartu demo kontuarekin (demo@kairos.edu)",
      invalidTeacherCreds = "Posta edo pasahitza okerra da.",
      tabHeatmap = "Bero-mapa",
      tabAlerts = "Alertak",
      tabGroups = "Taldeak",
      tabWorksheets = "IUD Fitxak",
      classroomSelector = "Gela aktiboa",
      newClassroom = "Gela berria",
      classroomNameLabel = "Gelaren izena (adib. LH 5A)",
      addStudent = "Gehitu ikaslea",
      printPinCards = "PIN txartelak",
      exportCsv = "Esportatu CSV",
      exportJson = "Gertaerak JSON",
      frequentErrorsTitle = "Gelako ohiko akatsak",
      noAlertsMessage = "Ikasle guztiak erritmo onean daude une honetan.",
      viewStudent = "Ikusi fitxa",
      assignSupport = "Laguntza fitxa",
      uncalibratedShort = "Kalibratu gabe",
      masteredShort = "Menperatuta",
      progressShort = "Prozesuan",
      supportShort = "Laguntza",
      studentDetailTitle = "Ikaslearen fitxa",
      masteryBySkill = "Zenbatetsitako maila (BKT)",
      recentEvents = "Azken jarduera-erregistroa",
      familyLinkTitle = "Familientzako asteko esteka",
      generateFamilyLink = "Sortu familia-kodea (90 egun)",
      revokeLink = "Ezeztatu esteka",
      linkRevoked = "Esteka ezeztatuta",
      linkExpiresOn = "Baliozkoa %s arte",
      copyCode = "Partekatu kodea",
      rgpdEraseTitle = "Ezabatzeko eskubidea (DBEO 17. art.)",
      rgpdEraseButton = "Ezabatu ikaslearen datuak",
      rgpdEraseConfirm = "Ikaslearen historia egokitzailea, puntuak, gertaerak eta familia-estekak ezabatuko dira, gelako kode anonimoa soilik mantenduz. Jarraitu?",
      rgpdErasedToast = "Ikaslearen datuak DBEOren arabera ezabatu dira.",
      duaLevelLabel = "IUD maila",
      duaSkillLabel = "Edukia",
      printPdfButton = "Inprimatu / PDF",
      shareHtmlButton = "Partekatu HTML",
      familyAccessTitle = "Familientzako asteko laburpena",
      familyTokenLabel = "Familia-kodea (adib. FAM-A07)",
      openSummary = "Ikusi asteko laburpena",
      invalidOrExpiredLink = "Familia-kode baliogabea, iraungia edo ezeztatua.",
      familyPracticeWeek = "Asteko praktika-denbora",
      familyMinutesUnit = "min",
      familyEffortLabel = "Ahalegin puntuak",
      familyCurrentFocus = "Uneko ikaskuntza-fokua",
      familyMoodLabel = "Ongizate emozionala",
      familyBadgesLabel = "Lorpenak eta dominak",
      familyHomeIdeasTitle = "Etxerako pantailarik gabeko ideiak",
      familyNoGradesNote = "Notarik eta konparaziorik gabe: laburpen honek prozesua, ongizatea eta ahalegina ospatzen ditu.",
    )

    AppLang.EN -> UiStrings(
      appTitle = "KAIROS EDU",
      subtitleHero = "Adaptive tutor powered by Multiple Intelligences · Grade 5 Fractions",
      roleStudent = "I am a Student",
      roleStudentDesc = "Enter with your class code and 3-pictogram PIN",
      roleTeacher = "I am a Teacher",
      roleTeacherDesc = "Live mastery heatmap, alerts, UDL worksheets & family links",
      roleFamily = "Family",
      roleFamilyDesc = "Weekly summary of effort, wellbeing & screen-free ideas",
      quickDemoTitle = "Quick Demo Access (DEMO5B)",
      quickDemoHint = "Try each role right away or create your own classroom",
      quickDemoStudent = "Student A-07 (Study)",
      quickDemoUncalibrated = "Student A-01 (Calibration)",
      quickDemoTeacher = "Demo Teacher",
      quickDemoFamily = "Family View A-07",
      accessibilityTitle = "Accessibility & Language",
      textSizeLabel = "Text size",
      textNormal = "Normal",
      textLarge = "Large",
      textExtraLarge = "Extra Large",
      highContrastLabel = "High contrast",
      dyslexiaLabel = "Dyslexia-friendly mode (Lexend + spacing)",
      reduceMotionLabel = "Reduce animations",
      privacyButton = "Privacy & GDPR",
      privacyTitle = "Privacy, Minors & GDPR",
      privacyBody = "KAIROS EDU uses anonymous codes (A-01, A-02…) and pictogram PINs to protect student identity. All learning records are stored locally on-device with zero ads or trackers, and teachers can export or erase any student's history under GDPR Art. 17.",
      back = "Back",
      close = "Close",
      continueLabel = "Continue",
      confirm = "Confirm",
      cancel = "Cancel",
      studentLoginTitle = "Student Sign In",
      classCodeLabel = "Class code (e.g. DEMO5B)",
      studentCodeLabel = "Your code (e.g. A-07)",
      selectStudentPrompt = "Pick your student code",
      pinPrompt = "Tap your 3 secret pictograms",
      pinClear = "Clear PIN",
      enterClassButton = "Start practicing",
      invalidClassCode = "Class code not found. Try DEMO5B.",
      invalidPin = "That PIN didn't match. Ask your teacher for help.",
      onboardingTitle = "Setting up your tutor",
      chooseAvatar = "1. Pick your avatar",
      chooseInterests = "2. Pick 2 favorite topics",
      chooseFormat = "3. How do you like to learn?",
      startCalibration = "Start 5 micro-challenges",
      calibrationBadge = "Initial calibration",
      calibrationStep = "Challenge %d of 5",
      effortPoints = "%d effort pts",
      readAloud = "Listen",
      stopReading = "Pause voice",
      needHint = "Hint (%d/3)",
      hintLevelLabel = "Hint level %d",
      checkAnswer = "Check",
      nextChallenge = "Next challenge",
      scaffoldingBanner = "Support step: strengthening the foundation first",
      spacedReviewBanner = "Spaced review: refreshing what you learned",
      moodCheckTitle = "How are you feeling right now?",
      activeBreakTitle = "Active Energy Break",
      activeBreakDesc = "Great effort! Let's rest your eyes and stretch for 30 seconds.",
      screenFreeTitle = "Screen-free challenge",
      breakDoneButton = "Ready to continue!",
      badgesTitle = "Your Effort Badges",
      noBadgesYet = "Keep practicing to unlock your first badge.",
      correctTitle = "Great thinking!",
      tryAgainTitle = "Almost there — let's check together",
      teacherLoginTitle = "Teacher Dashboard",
      teacherEmailLabel = "Teacher email",
      teacherPassLabel = "Password",
      teacherNameLabel = "Full name",
      signIn = "Sign in",
      createAccount = "Create teacher account",
      demoTeacherFill = "Sign in with demo (demo@kairos.edu)",
      invalidTeacherCreds = "Invalid email or password.",
      tabHeatmap = "Heatmap",
      tabAlerts = "Alerts",
      tabGroups = "Groups",
      tabWorksheets = "UDL Sheets",
      classroomSelector = "Active classroom",
      newClassroom = "New class",
      classroomNameLabel = "Class name (e.g. Grade 5A)",
      addStudent = "Add student",
      printPinCards = "PIN cards",
      exportCsv = "Export CSV",
      exportJson = "Events JSON",
      frequentErrorsTitle = "Frequent classroom misconceptions",
      noAlertsMessage = "All students are progressing steadily right now.",
      viewStudent = "View profile",
      assignSupport = "Support sheet",
      uncalibratedShort = "Uncalibrated",
      masteredShort = "Mastered",
      progressShort = "In progress",
      supportShort = "Support",
      studentDetailTitle = "Student Profile",
      masteryBySkill = "Estimated Mastery (BKT)",
      recentEvents = "Recent activity log",
      familyLinkTitle = "Weekly Family Link",
      generateFamilyLink = "Generate family code (90 days)",
      revokeLink = "Revoke link",
      linkRevoked = "Link revoked",
      linkExpiresOn = "Valid until %s",
      copyCode = "Share code",
      rgpdEraseTitle = "Right to Erasure (GDPR Art. 17)",
      rgpdEraseButton = "Erase student data",
      rgpdEraseConfirm = "This removes adaptive history, effort points, events, and family links while keeping only the anonymous class seat. Continue?",
      rgpdErasedToast = "Student data erased in compliance with GDPR.",
      duaLevelLabel = "UDL Level",
      duaSkillLabel = "Topic",
      printPdfButton = "Print / PDF",
      shareHtmlButton = "Share HTML",
      familyAccessTitle = "Weekly Family Summary",
      familyTokenLabel = "Family code (e.g. FAM-A07)",
      openSummary = "View weekly summary",
      invalidOrExpiredLink = "Invalid, expired, or revoked family code.",
      familyPracticeWeek = "Practice time this week",
      familyMinutesUnit = "min",
      familyEffortLabel = "Effort points",
      familyCurrentFocus = "Current learning focus",
      familyMoodLabel = "Emotional wellbeing",
      familyBadgesLabel = "Achievements & badges",
      familyHomeIdeasTitle = "Screen-free ideas for home",
      familyNoGradesNote = "No grades or rankings: this summary celebrates process, wellbeing, and effort.",
    )
  }

  fun skillName(skillId: SkillId, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (skillId) {
      SkillId.F1_CONCEPT -> "Partes de un todo"
      SkillId.F2_EQUIVALENT -> "Fracciones equivalentes"
      SkillId.F3_COMPARE -> "Comparar fracciones"
      SkillId.F4_ADD_SUB_SAME -> "Sumar y restar (mismo den.)"
      SkillId.F5_PROBLEM_DIFF -> "Problemas y distinto den."
    }
    AppLang.EU -> when (skillId) {
      SkillId.F1_CONCEPT -> "Osoaren zatiak"
      SkillId.F2_EQUIVALENT -> "Zatiki baliokideak"
      SkillId.F3_COMPARE -> "Zatikiak alderatu"
      SkillId.F4_ADD_SUB_SAME -> "Batu eta kendu (izend. berdina)"
      SkillId.F5_PROBLEM_DIFF -> "Problemak eta izend. ezberdina"
    }
    AppLang.EN -> when (skillId) {
      SkillId.F1_CONCEPT -> "Parts of a whole"
      SkillId.F2_EQUIVALENT -> "Equivalent fractions"
      SkillId.F3_COMPARE -> "Compare fractions"
      SkillId.F4_ADD_SUB_SAME -> "Add & subtract (like den.)"
      SkillId.F5_PROBLEM_DIFF -> "Word problems & unlike den."
    }
  }

  fun formatName(format: PresentationFormat, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (format) {
      PresentationFormat.VISUAL -> "Visual"
      PresentationFormat.STORY -> "Historia"
      PresentationFormat.EASY_READ -> "Lectura fácil"
    }
    AppLang.EU -> when (format) {
      PresentationFormat.VISUAL -> "Bisuala"
      PresentationFormat.STORY -> "Istorioa"
      PresentationFormat.EASY_READ -> "Irakurketa erraza"
    }
    AppLang.EN -> when (format) {
      PresentationFormat.VISUAL -> "Visual"
      PresentationFormat.STORY -> "Story"
      PresentationFormat.EASY_READ -> "Easy Read"
    }
  }

  fun moodName(mood: MoodState, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (mood) {
      MoodState.GREAT -> "Genial"
      MoodState.GOOD -> "Bien"
      MoodState.TIRED -> "Cansado/a"
      MoodState.FRUSTRATED -> "Frustrado/a"
    }
    AppLang.EU -> when (mood) {
      MoodState.GREAT -> "Primeran"
      MoodState.GOOD -> "Ondo"
      MoodState.TIRED -> "Nekatuta"
      MoodState.FRUSTRATED -> "Frustratuta"
    }
    AppLang.EN -> when (mood) {
      MoodState.GREAT -> "Great"
      MoodState.GOOD -> "Good"
      MoodState.TIRED -> "Tired"
      MoodState.FRUSTRATED -> "Frustrated"
    }
  }

  fun interestName(topic: InterestTopic, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (topic) {
      InterestTopic.SPORTS -> "Fútbol y deporte"
      InterestTopic.COOKING -> "Cocina y pizza"
      InterestTopic.MUSIC -> "Música y ritmo"
      InterestTopic.SPACE -> "Espacio y cohetes"
      InterestTopic.ANIMALS -> "Animales"
      InterestTopic.GAMING -> "Videojuegos"
    }
    AppLang.EU -> when (topic) {
      InterestTopic.SPORTS -> "Futbola eta kirola"
      InterestTopic.COOKING -> "Sukaldaritza eta pizza"
      InterestTopic.MUSIC -> "Musika eta erritmoa"
      InterestTopic.SPACE -> "Espazioa eta suziriak"
      InterestTopic.ANIMALS -> "Animaliak"
      InterestTopic.GAMING -> "Bideojokoak"
    }
    AppLang.EN -> when (topic) {
      InterestTopic.SPORTS -> "Sports & Soccer"
      InterestTopic.COOKING -> "Cooking & Pizza"
      InterestTopic.MUSIC -> "Music & Rhythm"
      InterestTopic.SPACE -> "Space & Rockets"
      InterestTopic.ANIMALS -> "Animals"
      InterestTopic.GAMING -> "Video Games"
    }
  }

  fun badgeName(badge: BadgeId, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (badge) {
      BadgeId.FIRST_STEP -> "Primer paso"
      BadgeId.PERSISTENT -> "Constancia"
      BadgeId.HINT_EXPLORER -> "Explorador/a de pistas"
      BadgeId.TEAM_PLAYER -> "Espíritu de equipo"
      BadgeId.FRACTION_BUILDER -> "Constructor/a visual"
      BadgeId.WELLBEING_CHAMP -> "Pausa consciente"
    }
    AppLang.EU -> when (badge) {
      BadgeId.FIRST_STEP -> "Lehen urratsa"
      BadgeId.PERSISTENT -> "Iraunkortasuna"
      BadgeId.HINT_EXPLORER -> "Pisten esploratzailea"
      BadgeId.TEAM_PLAYER -> "Talde-izpiritua"
      BadgeId.FRACTION_BUILDER -> "Eraikitzaile bisuala"
      BadgeId.WELLBEING_CHAMP -> "Atseden kontzientea"
    }
    AppLang.EN -> when (badge) {
      BadgeId.FIRST_STEP -> "First Step"
      BadgeId.PERSISTENT -> "Steady Effort"
      BadgeId.HINT_EXPLORER -> "Hint Explorer"
      BadgeId.TEAM_PLAYER -> "Team Spirit"
      BadgeId.FRACTION_BUILDER -> "Visual Builder"
      BadgeId.WELLBEING_CHAMP -> "Mindful Break"
    }
  }

  fun duaLevelName(level: DuaLevel, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (level) {
      DuaLevel.SUPPORT -> "Apoyo guiado"
      DuaLevel.BASE -> "Base del aula"
      DuaLevel.CHALLENGE -> "Reto de profundización"
    }
    AppLang.EU -> when (level) {
      DuaLevel.SUPPORT -> "Laguntza gidatua"
      DuaLevel.BASE -> "Gelako oinarria"
      DuaLevel.CHALLENGE -> "Sakontze-erronka"
    }
    AppLang.EN -> when (level) {
      DuaLevel.SUPPORT -> "Guided Support"
      DuaLevel.BASE -> "Core Base"
      DuaLevel.CHALLENGE -> "Extension Challenge"
    }
  }

  fun alertLabel(type: AlertType, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (type) {
      AlertType.BLOCKED -> "Posible bloqueo"
      AlertType.FATIGUE -> "Señal de fatiga"
      AlertType.FRUSTRATION -> "Frustración reportada"
    }
    AppLang.EU -> when (type) {
      AlertType.BLOCKED -> "Blokeo posiblea"
      AlertType.FATIGUE -> "Neke-seinalea"
      AlertType.FRUSTRATION -> "Frustrazioa adierazita"
    }
    AppLang.EN -> when (type) {
      AlertType.BLOCKED -> "Possible block"
      AlertType.FATIGUE -> "Fatigue signal"
      AlertType.FRUSTRATION -> "Reported frustration"
    }
  }

  // Custom date formatting including manual Basque months as noted in README
  fun shortDate(timestampMs: Long, lang: AppLang): String {
    val cal = Calendar.getInstance().apply { timeInMillis = timestampMs }
    val day = cal.get(Calendar.DAY_OF_MONTH)
    val monthIdx = cal.get(Calendar.MONTH)
    val year = cal.get(Calendar.YEAR)
    val monthsEs = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")
    val monthsEu = listOf("urt", "ots", "mar", "api", "mai", "eka", "uzt", "abu", "ira", "urr", "aza", "abe")
    val monthsEn = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    return when (lang) {
      AppLang.ES -> "$day ${monthsEs[monthIdx]} $year"
      AppLang.EU -> "$year(e)ko ${monthsEu[monthIdx]} $day"
      AppLang.EN -> "${monthsEn[monthIdx]} $day, $year"
    }
  }

  fun intelligenceName(type: com.example.domain.model.IntelligenceType, lang: AppLang): String =
    MultipleIntelligencesStrings.intelligenceName(type, lang)
}
