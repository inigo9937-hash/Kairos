package com.example.domain.engine

import com.example.domain.i18n.CurriculumStrings
import com.example.domain.model.AppLang
import com.example.domain.model.CurriculumSubject
import com.example.domain.model.EducationCycle
import com.example.domain.model.GradeCourse
import com.example.domain.model.IntelligenceType
import com.example.domain.model.TransversalAxis
import com.example.domain.model.TransversalProject
import java.util.UUID

object TransversalProjectEngine {

  fun generateBlueprint(
    classroomId: String,
    course: GradeCourse,
    axis: TransversalAxis,
    requestedSubjects: List<CurriculumSubject>,
    lang: AppLang,
    nowMs: Long = System.currentTimeMillis(),
  ): TransversalProject {
    val validSubjects = requestedSubjects
      .filter { it in course.subjects }
      .distinct()
      .ifEmpty { CurriculumCatalog.defaultSubjectsFor(course, axis) }

    val courseLabel = CurriculumStrings.courseShortName(course, lang)
    val cycleLabel = CurriculumStrings.cycleName(course.cycle, lang)
    val axisLabel = CurriculumStrings.axisName(axis, lang)
    val subjectNames = validSubjects.joinToString(" + ") { CurriculumStrings.subjectName(it, lang) }

    val title = buildTitle(course, axis, lang)
    val drivingQuestion = buildDrivingQuestion(course, axis, subjectNames, lang)
    val finalProduct = buildFinalProduct(course, axis, lang)
    val sessionsCount = when (course.cycle) {
      EducationCycle.EP_CYCLE_1 -> 6
      EducationCycle.EP_CYCLE_2 -> 8
      EducationCycle.EP_CYCLE_3 -> 10
      EducationCycle.ESO_CYCLE_1 -> 10
      EducationCycle.ESO_CYCLE_2 -> 12
    }

    val specificCompetencies = validSubjects.map { subj ->
      buildSpecificCompetency(course, subj, axis, lang)
    }

    val phaseInitial = buildPhaseInitial(course, axis, lang)
    val phaseDevelopment = buildPhaseDevelopment(course, subjectNames, lang)
    val phaseFinal = buildPhaseFinal(course, finalProduct, lang)
    val duaMeasures = buildDuaMeasures(course, lang)
    val miRoles = buildMiRoles(course, axis, lang)
    val evaluationInstruments = buildEvaluationInstruments(course, lang)

    return TransversalProject(
      id = UUID.randomUUID().toString(),
      classroomId = classroomId,
      title = "$title ($courseLabel)",
      course = course,
      axis = axis,
      subjects = validSubjects,
      keyCompetences = CurriculumCatalog.keyCompetencesFor(axis, validSubjects),
      stageObjectives = CurriculumCatalog.stageObjectivesFor(course, axis, lang),
      specificCompetencies = specificCompetencies,
      evaluationCriteria = CurriculumCatalog.evaluationCriteriaFor(course, validSubjects, lang),
      saberesBasicos = CurriculumCatalog.saberesBasicosFor(course, validSubjects, lang),
      drivingQuestion = drivingQuestion,
      finalProduct = finalProduct,
      sessionsCount = sessionsCount,
      phaseInitial = phaseInitial,
      phaseDevelopment = phaseDevelopment,
      phaseFinal = "$phaseFinal · [$cycleLabel · $axisLabel]",
      duaMeasures = duaMeasures,
      miTeamRoles = miRoles,
      evaluationInstruments = evaluationInstruments,
      createdAt = nowMs,
    )
  }

  private fun buildTitle(course: GradeCourse, axis: TransversalAxis, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (axis) {
      TransversalAxis.SUSTAINABILITY -> when (course.cycle) {
        EducationCycle.EP_CYCLE_1 -> "Guardianes del Patio Verde"
        EducationCycle.EP_CYCLE_2 -> "Observatorio de Ecosistemas y Agua"
        EducationCycle.EP_CYCLE_3 -> "Eco-Barrio 2030: Energía y Residuo Cero"
        EducationCycle.ESO_CYCLE_1 -> "Laboratorio Climático y Huella Escolar"
        EducationCycle.ESO_CYCLE_2 -> "Transición Ecosocial y Economía Circular"
      }
      TransversalAxis.COEDUCATION -> when (course.cycle) {
        EducationCycle.EP_CYCLE_1 -> "Cuentos Sin Etiquetas"
        EducationCycle.EP_CYCLE_2 -> "Pioneras y Referentes de Nuestro Entorno"
        EducationCycle.EP_CYCLE_3 -> "Patios y Ciencia en Igualdad"
        EducationCycle.ESO_CYCLE_1 -> "Desmontando Estereotipos con Datos"
        EducationCycle.ESO_CYCLE_2 -> "Observatorio Coeducativo y Liderazgo"
      }
      TransversalAxis.COEXISTENCE -> when (course.cycle) {
        EducationCycle.EP_CYCLE_1 -> "Puentes de Amistad en el Aula"
        EducationCycle.EP_CYCLE_2 -> "Consejo Escolar de Mediación"
        EducationCycle.EP_CYCLE_3 -> "Asamblea de Derechos y Cultura de Paz"
        EducationCycle.ESO_CYCLE_1 -> "Mediadores de Convivencia y Diálogo"
        EducationCycle.ESO_CYCLE_2 -> "Memoria Democrática y Justicia Social"
      }
      TransversalAxis.WELLBEING -> when (course.cycle) {
        EducationCycle.EP_CYCLE_1 -> "Mi Cuerpo Activo y Emociones en Calma"
        EducationCycle.EP_CYCLE_2 -> "Menú Saludable y Pausas con Ritmo"
        EducationCycle.EP_CYCLE_3 -> "Bienestar Integral y Descanso Digital"
        EducationCycle.ESO_CYCLE_1 -> "Hábitos Saludables y Mente en Equilibrio"
        EducationCycle.ESO_CYCLE_2 -> "Proyecto Vital: Salud, Estrés y Deporte"
      }
      TransversalAxis.DIGITAL_ETHICS -> when (course.cycle) {
        EducationCycle.EP_CYCLE_1 -> "Detectives Seguros de Pantallas"
        EducationCycle.EP_CYCLE_2 -> "Programamos con Respeto y Datos"
        EducationCycle.EP_CYCLE_3 -> "Agencia Escolar Anti-Bulos y Privacidad"
        EducationCycle.ESO_CYCLE_1 -> "Ciudadanía Digital, IoT y Netiqueta"
        EducationCycle.ESO_CYCLE_2 -> "IA Ética, Ciberseguridad y Huella Digital"
      }
      TransversalAxis.PLURILINGUAL_BASQUE -> when (course.cycle) {
        EducationCycle.EP_CYCLE_1 -> "Euskara y Lenguas en Nuestros Juegos"
        EducationCycle.EP_CYCLE_2 -> "Mapa Sonoro Plurilingüe del Pueblo"
        EducationCycle.EP_CYCLE_3 -> "Bertsolaritza, Memoria y Prensa Bilingüe"
        EducationCycle.ESO_CYCLE_1 -> "Voces de Euskal Herria en Tres Lenguas"
        EducationCycle.ESO_CYCLE_2 -> "Sociolingüística Viva y Creación Plurilingüe"
      }
    }

    AppLang.EU -> when (axis) {
      TransversalAxis.SUSTAINABILITY -> when (course.cycle) {
        EducationCycle.EP_CYCLE_1 -> "Patio Berdearen Zaindariak"
        EducationCycle.EP_CYCLE_2 -> "Ekosistemen eta Uraren Behatokia"
        EducationCycle.EP_CYCLE_3 -> "Eko-Auzoa 2030: Energia eta Zero Zabor"
        EducationCycle.ESO_CYCLE_1 -> "Klima Laborategia eta Eskola-Aztarna"
        EducationCycle.ESO_CYCLE_2 -> "Trantsizio Ekosoziala eta Ekonomia Zirkularra"
      }
      TransversalAxis.COEDUCATION -> when (course.cycle) {
        EducationCycle.EP_CYCLE_1 -> "Etiketarik Gabeko Ipuinak"
        EducationCycle.EP_CYCLE_2 -> "Gure Inguruko Emakume Aitzindariak"
        EducationCycle.EP_CYCLE_3 -> "Patioak eta Zientzia Berdintasunean"
        EducationCycle.ESO_CYCLE_1 -> "Estereotipoak Datuekin Desmuntatzen"
        EducationCycle.ESO_CYCLE_2 -> "Hezkidetza Behatokia eta Lidergoa"
      }
      TransversalAxis.COEXISTENCE -> when (course.cycle) {
        EducationCycle.EP_CYCLE_1 -> "Adiskidetasun Zubiak Gelan"
        EducationCycle.EP_CYCLE_2 -> "Bitartekaritzako Eskola Kontseilua"
        EducationCycle.EP_CYCLE_3 -> "Eskubideen eta Bake Kulturaren Batzarra"
        EducationCycle.ESO_CYCLE_1 -> "Bizikidetza eta Elkarrizketa Bitartekariak"
        EducationCycle.ESO_CYCLE_2 -> "Memoria Demokratikoa eta Justizia Soziala"
      }
      TransversalAxis.WELLBEING -> when (course.cycle) {
        EducationCycle.EP_CYCLE_1 -> "Nire Gorputz Aktiboa eta Emozioak Lasai"
        EducationCycle.EP_CYCLE_2 -> "Menu Osasungarria eta Atsedenaldi Erritmikoak"
        EducationCycle.EP_CYCLE_3 -> "Ongizate Integrala eta Atseden Digitala"
        EducationCycle.ESO_CYCLE_1 -> "Ohitura Osasungarriak eta Burua Orekan"
        EducationCycle.ESO_CYCLE_2 -> "Bizi-Proiektua: Osasuna, Estresa eta Kirola"
      }
      TransversalAxis.DIGITAL_ETHICS -> when (course.cycle) {
        EducationCycle.EP_CYCLE_1 -> "Pantaila Seguruen Detektibeak"
        EducationCycle.EP_CYCLE_2 -> "Errespetuz eta Datuekin Programatzen"
        EducationCycle.EP_CYCLE_3 -> "Zurrumurruen Aurkako Eskola Agentzia"
        EducationCycle.ESO_CYCLE_1 -> "Herritartasun Digitala, IoT eta Netiketa"
        EducationCycle.ESO_CYCLE_2 -> "AA Etikoa, Zibersegurtasuna eta Aztarna Digitala"
      }
      TransversalAxis.PLURILINGUAL_BASQUE -> when (course.cycle) {
        EducationCycle.EP_CYCLE_1 -> "Euskara eta Hizkuntzak Gure Jolasetan"
        EducationCycle.EP_CYCLE_2 -> "Herriko Soinu-Mapa Eleaniztuna"
        EducationCycle.EP_CYCLE_3 -> "Bertsolaritza, Memoria eta Prentsa Elebiduna"
        EducationCycle.ESO_CYCLE_1 -> "Euskal Herriko Ahotsak Hiru Hizkuntzatan"
        EducationCycle.ESO_CYCLE_2 -> "Soziolinguistika Bizia eta Sorkuntza Eleaniztuna"
      }
    }

    AppLang.EN -> when (axis) {
      TransversalAxis.SUSTAINABILITY -> "Eco-Action Lab"
      TransversalAxis.COEDUCATION -> "Equality & Changemakers Studio"
      TransversalAxis.COEXISTENCE -> "Democratic Peace & Mediation Lab"
      TransversalAxis.WELLBEING -> "Holistic Health & Active Balance"
      TransversalAxis.DIGITAL_ETHICS -> "Ethical Digital Citizens Lab"
      TransversalAxis.PLURILINGUAL_BASQUE -> "Plurilingual Voices & Basque Culture"
    }
  }

  private fun buildDrivingQuestion(
    course: GradeCourse,
    axis: TransversalAxis,
    subjects: String,
    lang: AppLang,
  ): String {
    val cName = CurriculumStrings.courseShortName(course, lang)
    val aName = CurriculumStrings.axisName(axis, lang)
    return when (course.stage) {
      com.example.domain.model.EducationStage.PRIMARIA -> when (lang) {
        AppLang.ES -> "¿Cómo podemos mejorar nuestro centro desde $aName uniendo $subjects en $cName?"
        AppLang.EU -> "Nola hobe dezakegu gure ikastetxea $aName ardatzetik $cName mailan ($subjects) uztartuz?"
        AppLang.EN -> "How can we improve our school through $aName by connecting $subjects in $cName?"
      }
      com.example.domain.model.EducationStage.ESO -> when (lang) {
        AppLang.ES -> "¿Qué solución basada en evidencias ($subjects) responde en $cName al reto de $aName en nuestra comunidad?"
        AppLang.EU -> "Zer irtenbide zientifiko-sozialek ($subjects) erantzuten dio $cName mailan gure komunitateko $aName erronkari?"
        AppLang.EN -> "What evidence-based solution ($subjects) can $cName design to tackle $aName locally?"
      }
    }
  }

  private fun buildFinalProduct(course: GradeCourse, axis: TransversalAxis, lang: AppLang): String =
    when (course.cycle) {
      EducationCycle.EP_CYCLE_1 -> when (lang) {
        AppLang.ES -> "Mural táctil ilustrado y audiocuento grupal para las familias"
        AppLang.EU -> "Horma-irudi taktil ilustratua eta familientzako audio-ipuin kolektiboa"
        AppLang.EN -> "Illustrated tactile mural and class audio-story for families"
      }
      EducationCycle.EP_CYCLE_2 -> when (lang) {
        AppLang.ES -> "Maqueta o prototipo guiado con infografía de datos y presentación oral"
        AppLang.EU -> "Maketa edo prototipo gidatua datu-infografiarekin eta ahozko aurkezpenarekin"
        AppLang.EN -> "Guided prototype/model with data infographic and oral showcase"
      }
      EducationCycle.EP_CYCLE_3 -> when (lang) {
        AppLang.ES -> "Exposición interactiva, boletín bilingüe con porcentajes reales y plan de acción de centro"
        AppLang.EU -> "Erakusketa interaktiboa, ehuneko errealeko buletin elebiduna eta ikastetxeko ekintza-plana"
        AppLang.EN -> "Interactive showcase, bilingual data bulletin, and school action plan"
      }
      EducationCycle.ESO_CYCLE_1 -> when (lang) {
        AppLang.ES -> "Informe de indagación con gráficas modeladas, prototipo funcional y campaña comunitaria"
        AppLang.EU -> "Grafiko modelizatuekin egindako ikerketa-txostena, prototipo funtzionala eta komunitate-kanpaina"
        AppLang.EN -> "Inquiry report with modeled graphs, working prototype, and community campaign"
      }
      EducationCycle.ESO_CYCLE_2 -> when (lang) {
        AppLang.ES -> "Dossier técnico-ético (DAFO + evidencias), recurso digital accesible y defensa pública ante audiencia real"
        AppLang.EU -> "Txosten tekniko-etikoa (AMIA + ebidentziak), baliabide digital irisgarria eta jendaurreko defentsa"
        AppLang.EN -> "Technical-ethical dossier (SWOT + evidence), accessible digital resource, and public defense"
      }
    } + " · (${CurriculumStrings.axisName(axis, lang)})"

  private fun buildSpecificCompetency(
    course: GradeCourse,
    subject: CurriculumSubject,
    axis: TransversalAxis,
    lang: AppLang,
  ): String {
    val sName = CurriculumStrings.subjectName(subject, lang)
    val cName = CurriculumStrings.courseShortName(course, lang)
    val aName = CurriculumStrings.axisName(axis, lang)
    return when (lang) {
      AppLang.ES -> "$sName ($cName): Transferir destrezas propias del área para analizar y actuar cooperativamente sobre $aName."
      AppLang.EU -> "$sName ($cName): Arloko trebetasunak transferitzea $aName gaiaren inguruan modu kooperatiboan aztertu eta ekiteko."
      AppLang.EN -> "$sName ($cName): Transfer subject skills to investigate and act collaboratively on $aName."
    }
  }

  private fun buildPhaseInitial(course: GradeCourse, axis: TransversalAxis, lang: AppLang): String {
    val cName = CurriculumStrings.courseShortName(course, lang)
    val aName = CurriculumStrings.axisName(axis, lang)
    return when (lang) {
      AppLang.ES -> "Sesiones 1–2 ($cName): Activación emocional, observación de una situación real sobre $aName, detección de saberes previos y constitución de equipos heterogéneos por Inteligencias Múltiples."
      AppLang.EU -> "1–2. saioak ($cName): Aktibazio emozionala, $aName gaiari buruzko egoera erreal baten behaketa, aurrezagutzak jasotzea eta Adimen Anitzetan oinarritutako talde heterogeneoak sortzea."
      AppLang.EN -> "Sessions 1–2 ($cName): Emotional hook, real-world stimulus on $aName, prior-knowledge check, and forming complementary Multiple Intelligences teams."
    }
  }

  private fun buildPhaseDevelopment(course: GradeCourse, subjects: String, lang: AppLang): String {
    val scaffold = when (course.cycle) {
      EducationCycle.EP_CYCLE_1 -> when (lang) {
        AppLang.ES -> "estaciones manipulativas y modelado paso a paso"
        AppLang.EU -> "estazio manipulatiboak eta urratsez urratseko modelatzea"
        AppLang.EN -> "hands-on stations and step-by-step modeling"
      }
      EducationCycle.EP_CYCLE_2 -> when (lang) {
        AppLang.ES -> "recogida de datos pautada y borradores cooperativos"
        AppLang.EU -> "datu-bilketa gidatua eta zirriborro kooperatiboak"
        AppLang.EN -> "structured data collection and cooperative drafts"
      }
      EducationCycle.EP_CYCLE_3 -> when (lang) {
        AppLang.ES -> "investigación autónoma con contraste de fuentes y prototipado"
        AppLang.EU -> "ikerketa autonomoa iturri-egiaztapenarekin eta prototipatzearekin"
        AppLang.EN -> "autonomous inquiry, source verification, and prototyping"
      }
      EducationCycle.ESO_CYCLE_1 -> when (lang) {
        AppLang.ES -> "experimentación científica, modelado matemático y coevaluación entre pares"
        AppLang.EU -> "esperimentazio zientifikoa, modelizazio matematikoa eta berdinen arteko koebaluazioa"
        AppLang.EN -> "scientific experimentation, mathematical modeling, and peer review"
      }
      EducationCycle.ESO_CYCLE_2 -> when (lang) {
        AppLang.ES -> "metodologías ágiles, análisis crítico interdisciplinar y validación ética"
        AppLang.EU -> "metodologia arinak, analisi kritiko diziplinartekoa eta baliozkotze etikoa"
        AppLang.EN -> "agile iterations, interdisciplinary critical analysis, and ethical validation"
      }
    }
    return when (lang) {
      AppLang.ES -> "Fase de desarrollo: Talleres rotativos conectando $subjects mediante $scaffold, con pausas activas y retroalimentación entre inteligencias."
      AppLang.EU -> "Garapen fasea: Tailer birakariak $subjects uztartuz ($scaffold), atsedenaldi aktiboekin eta adimenen arteko feedbackarekin."
      AppLang.EN -> "Development Phase: Rotating workshops bridging $subjects through $scaffold, active breaks, and peer feedback."
    }
  }

  private fun buildPhaseFinal(course: GradeCourse, product: String, lang: AppLang): String =
    when (lang) {
      AppLang.ES -> "Fase final: Socialización de «$product», reflexión metacognitiva individual/grupal y transferencia al entorno escolar o familiar."
      AppLang.EU -> "Azken fasea: «$product» gizarteratzea, hausnarketa metakognitiboa eta eskola- edo familia-ingurunera transferitzea."
      AppLang.EN -> "Final Phase: Public sharing of \"$product\", individual/team metacognitive reflection, and school-community transfer."
    }

  private fun buildDuaMeasures(course: GradeCourse, lang: AppLang): String = when (lang) {
    AppLang.ES -> "DUA (${CurriculumStrings.courseShortName(course, lang)}): Múltiples formas de representación (visual, audio TTS, lectura fácil y esquemas), acción/expresión flexible (maqueta, exposición oral, cómic o informe) e implicación mediante elección de reto y pausas activas."
    AppLang.EU -> "IUD (${CurriculumStrings.courseShortName(course, lang)}): Adierazpide anitzak (bisuala, TTS audioa, irakurketa erraza eta eskemak), adierazpen malgua (maketa, ahozkoa, komikia edo txostena) eta inplikazioa erronkak aukeratuz eta atsedenaldi aktiboekin."
    AppLang.EN -> "UDL (${CurriculumStrings.courseShortName(course, lang)}): Multiple means of representation (visuals, TTS audio, easy read), flexible expression (model, talk, comic, or report), and engagement via student choice and active breaks."
  }

  private fun buildMiRoles(
    course: GradeCourse,
    axis: TransversalAxis,
    lang: AppLang,
  ): Map<IntelligenceType, String> {
    val isEso = course.stage == com.example.domain.model.EducationStage.ESO
    val axisShort = CurriculumStrings.axisName(axis, lang)
    return when (lang) {
      AppLang.ES -> mapOf(
        IntelligenceType.LOGICAL_MATHEMATICAL to if (isEso) "Modelado de datos, porcentajes/estadística y lógica del reto ($axisShort)" else "Conteo, medición, fracciones y organización de datos",
        IntelligenceType.VISUAL_SPATIAL to "Infografías, cartelería accesible, planos y maqueta visual del producto",
        IntelligenceType.LINGUISTIC to if (isEso) "Redacción bilingüe, guion argumentativo y verificación de fuentes" else "Relato, entrevistas breves, vocabulario clave y presentación",
        IntelligenceType.BODILY_KINESTHETIC to "Construcción física del prototipo, dinámicas teatrales y pausas activas",
        IntelligenceType.MUSICAL to "Paisaje sonoro, jingle o ritmo nemotécnico para difundir el mensaje",
        IntelligenceType.INTERPERSONAL to "Coordinación de turnos, mediación del equipo y feedback constructivo",
        IntelligenceType.INTRAPERSONAL to "Diario de progreso, checklist metacognitiva y gestión del ritmo",
        IntelligenceType.NATURALIST to "Conexión ecológica con el entorno de Euskadi y sostenibilidad de materiales",
      )
      AppLang.EU -> mapOf(
        IntelligenceType.LOGICAL_MATHEMATICAL to if (isEso) "Datuen modelizazioa, ehunekoak/estatistika eta erronkaren logika ($axisShort)" else "Zenbaketa, neurketa, zatikiak eta datuen antolaketa",
        IntelligenceType.VISUAL_SPATIAL to "Infografiak, kartel irisgarriak, planoak eta produktuaren maketa bisuala",
        IntelligenceType.LINGUISTIC to if (isEso) "Idazketa elebiduna, gidoi argudiatzailea eta iturrien egiaztapena" else "Kontakizuna, elkarrizketa laburrak, hiztegi gakoa eta aurkezpena",
        IntelligenceType.BODILY_KINESTHETIC to "Prototipoaren eraikuntza fisikoa, dinamikak eta atsedenaldi aktiboak",
        IntelligenceType.MUSICAL to "Soinu-paisaia, lelo musikatua edo erritmo mnemoteknikoa mezua zabaltzeko",
        IntelligenceType.INTERPERSONAL to "Txanden koordinazioa, taldeko bitartekaritza eta feedback eraikitzailea",
        IntelligenceType.INTRAPERSONAL to "Aurrerapen-egunkaria, kontrol-zerrenda metakognitiboa eta erritmoaren kudeaketa",
        IntelligenceType.NATURALIST to "Euskadiko ingurunearekiko lotura ekologikoa eta materialen jasangarritasuna",
      )
      AppLang.EN -> mapOf(
        IntelligenceType.LOGICAL_MATHEMATICAL to if (isEso) "Data modeling, statistics, and logical verification ($axisShort)" else "Counting, measurement, fractions, and organizing tables",
        IntelligenceType.VISUAL_SPATIAL to "Infographics, accessible posters, sketches, and visual prototype",
        IntelligenceType.LINGUISTIC to if (isEso) "Bilingual script, persuasive argument, and fact-checking" else "Storytelling, short interviews, key terms, and presentation",
        IntelligenceType.BODILY_KINESTHETIC to "Physical prototyping, role-play, and leading active breaks",
        IntelligenceType.MUSICAL to "Soundscape, jingle, or rhythmic chant to share key ideas",
        IntelligenceType.INTERPERSONAL to "Turn coordination, team mediation, and constructive peer feedback",
        IntelligenceType.INTRAPERSONAL to "Progress journal, self-check rubric, and pace regulation",
        IntelligenceType.NATURALIST to "Local ecosystem connection and eco-friendly material choices",
      )
    }
  }

  private fun buildEvaluationInstruments(course: GradeCourse, lang: AppLang): String =
    when (course.stage) {
      com.example.domain.model.EducationStage.PRIMARIA -> when (lang) {
        AppLang.ES -> "Rúbrica visual de proceso (esfuerzo, cooperación e indicadores), lista de cotejo del producto final, diario de aprendizaje y coevaluación entre iguales con diana sencilla."
        AppLang.EU -> "Prozesuaren errubrika bisuala (ahalegina, lankidetza eta adierazleak), azken produktuaren kontrol-zerrenda, ikaskuntza-egunkaria eta berdinen arteko koebaluazioa."
        AppLang.EN -> "Visual process rubric (effort, cooperation, indicators), final product checklist, learning journal, and simple peer-feedback target."
      }
      com.example.domain.model.EducationStage.ESO -> when (lang) {
        AppLang.ES -> "Rúbrica competencial por criterios del curso, portfolio digital de evidencias (fases I-III), escala de coevaluación de roles IM y autoevaluación metacognitiva."
        AppLang.EU -> "Mailako irizpideen araberako konpetentzia-errubrika, ebidentzien portfolio digitala (I-III faseak), AA rolen koebaluazio-eskala eta autoebaluazio metakognitiboa."
        AppLang.EN -> "Course-criteria competency rubric, digital evidence portfolio (Phases I–III), MI role peer-assessment scale, and metacognitive self-evaluation."
      }
    }
}
