package com.example.domain.i18n

import com.example.domain.model.AppLang
import com.example.domain.model.CurriculumSubject
import com.example.domain.model.EducationCycle
import com.example.domain.model.EducationStage
import com.example.domain.model.GradeCourse
import com.example.domain.model.KeyCompetence
import com.example.domain.model.TransversalAxis

data class CurriculumUiStrings(
  val tabProjects: String,
  val studioTitle: String,
  val studioSubtitle: String,
  val courseSelectorLabel: String,
  val classroomCourseLabel: String,
  val axisSelectorLabel: String,
  val subjectsSelectorLabel: String,
  val minSubjectsHint: String,
  val regenerateBlueprint: String,
  val saveProjectButton: String,
  val projectSavedBanner: String,
  val printProjectPdf: String,
  val shareProjectHtml: String,
  val deleteProject: String,
  val savedProjectsTitle: String,
  val noSavedProjects: String,
  val customizeSectionTitle: String,
  val projectTitleLabel: String,
  val drivingQuestionLabel: String,
  val finalProductLabel: String,
  val sessionsLabel: String,
  val stageObjectivesLabel: String,
  val keyCompetencesLabel: String,
  val specificCompetenciesLabel: String,
  val evaluationCriteriaLabel: String,
  val saberesBasicosLabel: String,
  val sequenceTitle: String,
  val phaseInitialLabel: String,
  val phaseDevelopmentLabel: String,
  val phaseFinalLabel: String,
  val duaMeasuresLabel: String,
  val miRolesTitle: String,
  val evaluationInstrumentsLabel: String,
  val applyCourseToClass: String,
  val loadIntoStudio: String,
)

object CurriculumStrings {

  fun ui(lang: AppLang): CurriculumUiStrings = when (lang) {
    AppLang.ES -> CurriculumUiStrings(
      tabProjects = "Proyectos",
      studioTitle = "Proyectos Transversales · Decreto 77/2023",
      studioSubtitle = "Adapta objetivos de etapa, competencias clave, criterios y saberes básicos exactos de cada curso.",
      courseSelectorLabel = "1. Curso y ciclo",
      classroomCourseLabel = "Curso del aula",
      axisSelectorLabel = "2. Eje transversal (Art. 6.7 / 16.2)",
      subjectsSelectorLabel = "3. Áreas / materias del curso",
      minSubjectsHint = "Elige entre 2 y 5 áreas del curso para construir la situación de aprendizaje.",
      regenerateBlueprint = "Adaptar al curso",
      saveProjectButton = "Guardar en el aula",
      projectSavedBanner = "Proyecto guardado y adaptado al curso.",
      printProjectPdf = "Imprimir / PDF",
      shareProjectHtml = "Compartir HTML",
      deleteProject = "Eliminar",
      savedProjectsTitle = "Proyectos del aula guardados",
      noSavedProjects = "Aún no hay proyectos guardados. Diseña uno arriba y guárdalo para imprimir o trabajar en equipo.",
      customizeSectionTitle = "Personalizar situación de aprendizaje (Anexo V)",
      projectTitleLabel = "Título del proyecto",
      drivingQuestionLabel = "Pregunta motriz o reto",
      finalProductLabel = "Producto final transferible",
      sessionsLabel = "N.º de sesiones",
      stageObjectivesLabel = "Objetivos de etapa vinculados (Art. 7)",
      keyCompetencesLabel = "Competencias clave",
      specificCompetenciesLabel = "Competencias específicas del curso",
      evaluationCriteriaLabel = "Criterios de evaluación",
      saberesBasicosLabel = "Saberes básicos concretos del curso",
      sequenceTitle = "Secuencia didáctica por fases",
      phaseInitialLabel = "Fase inicial (Activación y reto)",
      phaseDevelopmentLabel = "Fase de desarrollo (Investigación y prototipo)",
      phaseFinalLabel = "Fase final (Transferencia y difusión)",
      duaMeasuresLabel = "Medidas DUA e inclusión",
      miRolesTitle = "Roles por Inteligencias Múltiples (equipos del aula)",
      evaluationInstrumentsLabel = "Instrumentos de evaluación",
      applyCourseToClass = "Usar como curso del aula",
      loadIntoStudio = "Editar en estudio",
    )

    AppLang.EU -> CurriculumUiStrings(
      tabProjects = "Proiektuak",
      studioTitle = "Zeharkako Proiektuak · 77/2023 Dekretua",
      studioSubtitle = "Egokitu etapa-helburuak, funtsezko konpetentziak, ebaluazio-irizpideak eta oinarrizko jakintzak maila bakoitzera.",
      courseSelectorLabel = "1. Maila eta zikloa",
      classroomCourseLabel = "Gelako maila",
      axisSelectorLabel = "2. Zeharkako ardatza (6.7 / 16.2 art.)",
      subjectsSelectorLabel = "3. Mailako arloak / ikasgaiak",
      minSubjectsHint = "Aukeratu mailako 2-5 arlo ikaskuntza-egoera sortzeko.",
      regenerateBlueprint = "Mailara egokitu",
      saveProjectButton = "Gorde gelan",
      projectSavedBanner = "Proiektua mailara egokitua gorde da.",
      printProjectPdf = "Inprimatu / PDF",
      shareProjectHtml = "Partekatu HTML",
      deleteProject = "Ezabatu",
      savedProjectsTitle = "Gordetako gelako proiektuak",
      noSavedProjects = "Oraindik ez dago gordetako proiekturik. Diseinatu goian bat eta gorde taldean lantzeko.",
      customizeSectionTitle = "Pertsonalizatu ikaskuntza-egoera (V. eranskina)",
      projectTitleLabel = "Proiektuaren izenburua",
      drivingQuestionLabel = "Erronka edo galdera gidaria",
      finalProductLabel = "Azken produktu transferigarria",
      sessionsLabel = "Saio kopurua",
      stageObjectivesLabel = "Lotutako etapa-helburuak (7. art.)",
      keyCompetencesLabel = "Funtsezko konpetentziak",
      specificCompetenciesLabel = "Mailako konpetentzia espezifikoak",
      evaluationCriteriaLabel = "Ebaluazio-irizpideak",
      saberesBasicosLabel = "Mailako oinarrizko jakintzak",
      sequenceTitle = "Sekuentzia didaktikoa faseka",
      phaseInitialLabel = "Hasierako fasea (Aktibazioa eta erronka)",
      phaseDevelopmentLabel = "Garapen fasea (Ikerketa eta prototipoa)",
      phaseFinalLabel = "Azken fasea (Transferentzia eta zabalkundea)",
      duaMeasuresLabel = "IUD neurriak eta inklusioa",
      miRolesTitle = "Adimen Anitzetako rolak (gelako taldeak)",
      evaluationInstrumentsLabel = "Ebaluazio-tresnak",
      applyCourseToClass = "Ezarri gelako mailatzat",
      loadIntoStudio = "Editatu estudioan",
    )

    AppLang.EN -> CurriculumUiStrings(
      tabProjects = "Projects",
      studioTitle = "Cross-Curricular Projects · Decree 77/2023",
      studioSubtitle = "Automatically align stage objectives, key competences, criteria, and essential knowledge to each grade.",
      courseSelectorLabel = "1. Grade & Cycle",
      classroomCourseLabel = "Classroom grade",
      axisSelectorLabel = "2. Transversal axis (Art. 6.7 / 16.2)",
      subjectsSelectorLabel = "3. Grade-valid subjects",
      minSubjectsHint = "Pick 2–5 subjects available in this grade to craft the learning situation.",
      regenerateBlueprint = "Adapt to grade",
      saveProjectButton = "Save to classroom",
      projectSavedBanner = "Project adapted and saved to classroom.",
      printProjectPdf = "Print / PDF",
      shareProjectHtml = "Share HTML",
      deleteProject = "Delete",
      savedProjectsTitle = "Saved classroom projects",
      noSavedProjects = "No saved projects yet. Design one above and save it for teamwork or printing.",
      customizeSectionTitle = "Customize Learning Situation (Annex V)",
      projectTitleLabel = "Project title",
      drivingQuestionLabel = "Driving question / challenge",
      finalProductLabel = "Transferable final product",
      sessionsLabel = "Sessions",
      stageObjectivesLabel = "Linked Stage Objectives (Art. 7)",
      keyCompetencesLabel = "Key Competences",
      specificCompetenciesLabel = "Grade Specific Competencies",
      evaluationCriteriaLabel = "Evaluation Criteria",
      saberesBasicosLabel = "Grade Essential Knowledge",
      sequenceTitle = "3-Phase Teaching Sequence",
      phaseInitialLabel = "Initial Phase (Activation & Challenge)",
      phaseDevelopmentLabel = "Development Phase (Inquiry & Prototype)",
      phaseFinalLabel = "Final Phase (Transfer & Showcase)",
      duaMeasuresLabel = "UDL & Inclusion Measures",
      miRolesTitle = "Multiple Intelligences Team Roles",
      evaluationInstrumentsLabel = "Assessment Instruments",
      applyCourseToClass = "Set as classroom grade",
      loadIntoStudio = "Edit in studio",
    )
  }

  fun courseShortName(course: GradeCourse, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (course) {
      GradeCourse.EP_1 -> "1.º EP"
      GradeCourse.EP_2 -> "2.º EP"
      GradeCourse.EP_3 -> "3.º EP"
      GradeCourse.EP_4 -> "4.º EP"
      GradeCourse.EP_5 -> "5.º EP"
      GradeCourse.EP_6 -> "6.º EP"
      GradeCourse.ESO_1 -> "1.º ESO"
      GradeCourse.ESO_2 -> "2.º ESO"
      GradeCourse.ESO_3 -> "3.º ESO"
      GradeCourse.ESO_4 -> "4.º ESO"
    }
    AppLang.EU -> when (course) {
      GradeCourse.EP_1 -> "LH 1"
      GradeCourse.EP_2 -> "LH 2"
      GradeCourse.EP_3 -> "LH 3"
      GradeCourse.EP_4 -> "LH 4"
      GradeCourse.EP_5 -> "LH 5"
      GradeCourse.EP_6 -> "LH 6"
      GradeCourse.ESO_1 -> "DBH 1"
      GradeCourse.ESO_2 -> "DBH 2"
      GradeCourse.ESO_3 -> "DBH 3"
      GradeCourse.ESO_4 -> "DBH 4"
    }
    AppLang.EN -> when (course) {
      GradeCourse.EP_1 -> "G1 Prim."
      GradeCourse.EP_2 -> "G2 Prim."
      GradeCourse.EP_3 -> "G3 Prim."
      GradeCourse.EP_4 -> "G4 Prim."
      GradeCourse.EP_5 -> "G5 Prim."
      GradeCourse.EP_6 -> "G6 Prim."
      GradeCourse.ESO_1 -> "G7 (ESO 1)"
      GradeCourse.ESO_2 -> "G8 (ESO 2)"
      GradeCourse.ESO_3 -> "G9 (ESO 3)"
      GradeCourse.ESO_4 -> "G10 (ESO 4)"
    }
  }

  fun cycleName(cycle: EducationCycle, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (cycle) {
      EducationCycle.EP_CYCLE_1 -> "1.º Ciclo de Educación Primaria"
      EducationCycle.EP_CYCLE_2 -> "2.º Ciclo de Educación Primaria"
      EducationCycle.EP_CYCLE_3 -> "3.º Ciclo de Educación Primaria"
      EducationCycle.ESO_CYCLE_1 -> "1.º Ciclo de ESO (1.º–2.º)"
      EducationCycle.ESO_CYCLE_2 -> "2.º Ciclo de ESO (3.º–4.º)"
    }
    AppLang.EU -> when (cycle) {
      EducationCycle.EP_CYCLE_1 -> "Lehen Hezkuntzako 1. Zikloa"
      EducationCycle.EP_CYCLE_2 -> "Lehen Hezkuntzako 2. Zikloa"
      EducationCycle.EP_CYCLE_3 -> "Lehen Hezkuntzako 3. Zikloa"
      EducationCycle.ESO_CYCLE_1 -> "DBHko 1. Zikloa (1.–2.)"
      EducationCycle.ESO_CYCLE_2 -> "DBHko 2. Zikloa (3.–4.)"
    }
    AppLang.EN -> when (cycle) {
      EducationCycle.EP_CYCLE_1 -> "Primary Cycle 1 (Grades 1–2)"
      EducationCycle.EP_CYCLE_2 -> "Primary Cycle 2 (Grades 3–4)"
      EducationCycle.EP_CYCLE_3 -> "Primary Cycle 3 (Grades 5–6)"
      EducationCycle.ESO_CYCLE_1 -> "Lower Secondary Cycle 1 (ESO 1–2)"
      EducationCycle.ESO_CYCLE_2 -> "Lower Secondary Cycle 2 (ESO 3–4)"
    }
  }

  fun stageName(stage: EducationStage, lang: AppLang): String = when (lang) {
    AppLang.ES -> if (stage == EducationStage.PRIMARIA) "Educación Primaria" else "Educación Secundaria Obligatoria (ESO)"
    AppLang.EU -> if (stage == EducationStage.PRIMARIA) "Lehen Hezkuntza" else "Derrigorrezko Bigarren Hezkuntza (DBH)"
    AppLang.EN -> if (stage == EducationStage.PRIMARIA) "Primary Education" else "Compulsory Secondary (ESO)"
  }

  fun subjectName(subject: CurriculumSubject, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (subject) {
      CurriculumSubject.EUSKARA -> "Lengua Vasca y Literatura"
      CurriculumSubject.CASTELLANO -> "Lengua Castellana y Literatura"
      CurriculumSubject.FOREIGN_LANG -> "Primera Lengua Extranjera"
      CurriculumSubject.MATH -> "Matemáticas"
      CurriculumSubject.MATH_AB -> "Matemáticas A / B"
      CurriculumSubject.KNOWLEDGE_ENV -> "Conocimiento del Medio"
      CurriculumSubject.NATURAL_SCIENCES -> "Ciencias de la Naturaleza"
      CurriculumSubject.BIOLOGY_GEOLOGY -> "Biología y Geología"
      CurriculumSubject.PHYSICS_CHEMISTRY -> "Física y Química"
      CurriculumSubject.GEO_HISTORY -> "Geografía e Historia"
      CurriculumSubject.ARTS -> "Educación Artística / Plástica y Música"
      CurriculumSubject.PE -> "Educación Física"
      CurriculumSubject.CIVIC_ETHICS -> "Valores Cívicos y Éticos"
      CurriculumSubject.TECH_DIGITAL -> "Tecnología y Digitalización"
      CurriculumSubject.ECONOMY_ENTREPRENEUR -> "Economía y Emprendimiento"
      CurriculumSubject.PERSONAL_CAREER -> "Formación y Orientación Personal y Profesional"
    }
    AppLang.EU -> when (subject) {
      CurriculumSubject.EUSKARA -> "Euskara eta Literatura"
      CurriculumSubject.CASTELLANO -> "Gaztelania eta Literatura"
      CurriculumSubject.FOREIGN_LANG -> "Atzerriko Lehen Hizkuntza"
      CurriculumSubject.MATH -> "Matematika"
      CurriculumSubject.MATH_AB -> "Matematika A / B"
      CurriculumSubject.KNOWLEDGE_ENV -> "Ingurunearen Ezagutza"
      CurriculumSubject.NATURAL_SCIENCES -> "Natur Zientziak"
      CurriculumSubject.BIOLOGY_GEOLOGY -> "Biologia eta Geologia"
      CurriculumSubject.PHYSICS_CHEMISTRY -> "Fisika eta Kimika"
      CurriculumSubject.GEO_HISTORY -> "Geografia eta Historia"
      CurriculumSubject.ARTS -> "Arte Hezkuntza / Plastika eta Musika"
      CurriculumSubject.PE -> "Gorputz Hezkuntza"
      CurriculumSubject.CIVIC_ETHICS -> "Balio Zibiko eta Etikoak"
      CurriculumSubject.TECH_DIGITAL -> "Teknologia eta Digitalizazioa"
      CurriculumSubject.ECONOMY_ENTREPRENEUR -> "Ekonomia eta Ekintzailetza"
      CurriculumSubject.PERSONAL_CAREER -> "Prestakuntza eta Orientazio Pertsonala eta Profesionala"
    }
    AppLang.EN -> when (subject) {
      CurriculumSubject.EUSKARA -> "Basque Language & Literature"
      CurriculumSubject.CASTELLANO -> "Spanish Language & Literature"
      CurriculumSubject.FOREIGN_LANG -> "First Foreign Language"
      CurriculumSubject.MATH -> "Mathematics"
      CurriculumSubject.MATH_AB -> "Mathematics A / B"
      CurriculumSubject.KNOWLEDGE_ENV -> "Natural, Social & Cultural Env."
      CurriculumSubject.NATURAL_SCIENCES -> "Natural Sciences"
      CurriculumSubject.BIOLOGY_GEOLOGY -> "Biology & Geology"
      CurriculumSubject.PHYSICS_CHEMISTRY -> "Physics & Chemistry"
      CurriculumSubject.GEO_HISTORY -> "Geography & History"
      CurriculumSubject.ARTS -> "Visual Arts & Music"
      CurriculumSubject.PE -> "Physical Education"
      CurriculumSubject.CIVIC_ETHICS -> "Civic & Ethical Values"
      CurriculumSubject.TECH_DIGITAL -> "Technology & Digitalization"
      CurriculumSubject.ECONOMY_ENTREPRENEUR -> "Economy & Entrepreneurship"
      CurriculumSubject.PERSONAL_CAREER -> "Personal & Career Guidance"
    }
  }

  fun axisName(axis: TransversalAxis, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (axis) {
      TransversalAxis.SUSTAINABILITY -> "Sostenibilidad, clima y ODS"
      TransversalAxis.COEDUCATION -> "Coeducación e igualdad"
      TransversalAxis.COEXISTENCE -> "Convivencia democrática y paz"
      TransversalAxis.WELLBEING -> "Salud integral y bienestar"
      TransversalAxis.DIGITAL_ETHICS -> "Ciudadanía digital y uso ético"
      TransversalAxis.PLURILINGUAL_BASQUE -> "Euskara, cultura vasca y plurilingüismo"
    }
    AppLang.EU -> when (axis) {
      TransversalAxis.SUSTAINABILITY -> "Jasangarritasuna, klima eta GJH"
      TransversalAxis.COEDUCATION -> "Hezkidetza eta berdintasuna"
      TransversalAxis.COEXISTENCE -> "Bizikidetza demokratikoa eta bakea"
      TransversalAxis.WELLBEING -> "Osasun integrala eta ongizatea"
      TransversalAxis.DIGITAL_ETHICS -> "Herritartasun digitala eta etika"
      TransversalAxis.PLURILINGUAL_BASQUE -> "Euskara, euskal kultura eta eleaniztasuna"
    }
    AppLang.EN -> when (axis) {
      TransversalAxis.SUSTAINABILITY -> "Sustainability, Climate & SDGs"
      TransversalAxis.COEDUCATION -> "Coeducation & Equality"
      TransversalAxis.COEXISTENCE -> "Democratic Coexistence & Peace"
      TransversalAxis.WELLBEING -> "Health & Emotional Wellbeing"
      TransversalAxis.DIGITAL_ETHICS -> "Ethical Digital Citizenship"
      TransversalAxis.PLURILINGUAL_BASQUE -> "Basque Culture & Plurilingualism"
    }
  }

  fun competenceLabel(comp: KeyCompetence, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (comp) {
      KeyCompetence.CCL -> "CCL · Comunicación lingüística"
      KeyCompetence.CP -> "CP · Plurilingüe"
      KeyCompetence.STEM -> "STEM · Ciencia y tecnología"
      KeyCompetence.CD -> "CD · Competencia digital"
      KeyCompetence.CPSAA -> "CPSAA · Aprender a aprender"
      KeyCompetence.CC -> "CC · Competencia ciudadana"
      KeyCompetence.CE -> "CE · Emprendedora"
      KeyCompetence.CCEC -> "CCEC · Expresión cultural"
    }
    AppLang.EU -> when (comp) {
      KeyCompetence.CCL -> "HK · Hizkuntza-komunikazioa"
      KeyCompetence.CP -> "EK · Eleaniztuna"
      KeyCompetence.STEM -> "STEM · Zientzia eta teknologia"
      KeyCompetence.CD -> "KD · Konpetentzia digitala"
      KeyCompetence.CPSAA -> "KPKSI · Ikasten ikasi"
      KeyCompetence.CC -> "HK2 · Herritartasun-konpetentzia"
      KeyCompetence.CE -> "EK2 · Ekintzailetza"
      KeyCompetence.CCEC -> "KKA · Kultura-adierazpena"
    }
    AppLang.EN -> when (comp) {
      KeyCompetence.CCL -> "CCL · Linguistic Communication"
      KeyCompetence.CP -> "CP · Plurilingual"
      KeyCompetence.STEM -> "STEM · Math, Science & Tech"
      KeyCompetence.CD -> "CD · Digital Competence"
      KeyCompetence.CPSAA -> "CPSAA · Personal & Learning"
      KeyCompetence.CC -> "CC · Citizenship"
      KeyCompetence.CE -> "CE · Entrepreneurship"
      KeyCompetence.CCEC -> "CCEC · Cultural Expression"
    }
  }
}
