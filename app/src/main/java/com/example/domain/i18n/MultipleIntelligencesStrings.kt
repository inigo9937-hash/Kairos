package com.example.domain.i18n

import com.example.domain.model.AppLang
import com.example.domain.model.IntelligenceType
import com.example.domain.model.SkillId

data class MiUiStrings(
  val miSectionTitle: String,
  val miDiscoveryTitle: String,
  val miDiscoverySubtitle: String,
  val miDiscoveryScaleHigh: String,
  val miDiscoveryScaleMid: String,
  val miDiscoveryScaleLow: String,
  val miTopStrengthsTitle: String,
  val miGrowthTargetsTitle: String,
  val miBridgeBannerTitle: String,
  val miBridgeLabel: String,
  val miProfileButton: String,
  val miProfileSubtitle: String,
  val miRadarCaption: String,
  val miStepOnboarding1: String,
  val miStepOnboarding2: String,
  val miGroupsModeComplementary: String,
  val miGroupsModeDua: String,
  val miTeamSizeLabel: String,
  val miTeamFocusSkillLabel: String,
  val miComplementaryBadge: String,
  val miTeamTitle: String,
  val miPrintTeamsButton: String,
  val miTeacherAdaptTitle: String,
  val miTeacherAdaptDesc: String,
  val miTeacherAnchorLabel: String,
  val miTeacherTargetLabel: String,
  val miTeacherAutoOption: String,
  val miTeacherNoteLabel: String,
  val miTeacherSaveAdapt: String,
  val miTeacherAdaptSaved: String,
  val miWorksheetFilterLabel: String,
  val miFamilyStrengthsTitle: String,
  val miFamilyStrengthsSubtitle: String,
  val miFamilyTeacherNoteLabel: String,
)

object MultipleIntelligencesStrings {

  fun ui(lang: AppLang): MiUiStrings = when (lang) {
    AppLang.ES -> MiUiStrings(
      miSectionTitle = "Perfil de Inteligencias Múltiples",
      miDiscoveryTitle = "Descubre tus 8 inteligencias",
      miDiscoverySubtitle = "Marca cuánto te ayuda cada forma de aprender para apoyarnos en tus puntos fuertes.",
      miDiscoveryScaleHigh = "🌟 ¡Me encanta!",
      miDiscoveryScaleMid = "🙂 A veces",
      miDiscoveryScaleLow = "🌱 Quiero entrenarlo",
      miTopStrengthsTitle = "Tus fortalezas clave",
      miGrowthTargetsTitle = "Para potenciar desde ellas",
      miBridgeBannerTitle = "Puente de inteligencias",
      miBridgeLabel = "Desde tu fortaleza %s → entrenamos %s",
      miProfileButton = "Mis inteligencias",
      miProfileSubtitle = "Tu mapa visual crece cuando practicas con diferentes formatos y retos.",
      miRadarCaption = "Mapa visual (0–100)",
      miStepOnboarding1 = "Paso 1 de 2 · Preferencias",
      miStepOnboarding2 = "Paso 2 de 2 · Evaluación inicial",
      miGroupsModeComplementary = "Equipos complementarios (IM)",
      miGroupsModeDua = "Niveles DUA",
      miTeamSizeLabel = "Tamaño del equipo",
      miTeamFocusSkillLabel = "Reto del equipo",
      miComplementaryBadge = "Combinación complementaria · %d inteligencias",
      miTeamTitle = "Equipo %d · Retroalimentación mutua",
      miPrintTeamsButton = "Imprimir equipos",
      miTeacherAdaptTitle = "Adaptación docente por Inteligencias Múltiples",
      miTeacherAdaptDesc = "Elige en qué inteligencia fuerte apoyar las actividades y cuál reforzar.",
      miTeacherAnchorLabel = "Apoyar desde (fortaleza)",
      miTeacherTargetLabel = "Potenciar (objetivo)",
      miTeacherAutoOption = "Automático (perfil)",
      miTeacherNoteLabel = "Nota de adaptación para aula/familia",
      miTeacherSaveAdapt = "Guardar adaptación",
      miTeacherAdaptSaved = "Adaptación guardada",
      miWorksheetFilterLabel = "Adaptar por inteligencia (opcional)",
      miFamilyStrengthsTitle = "Inteligencias más desarrolladas",
      miFamilyStrengthsSubtitle = "Usamos sus fortalezas naturales como puente para ganar confianza en matemáticas.",
      miFamilyTeacherNoteLabel = "Orientación del profesorado",
    )
    AppLang.EU -> MiUiStrings(
      miSectionTitle = "Adimen Anitzen Profila",
      miDiscoveryTitle = "Ezagutu zure 8 adimenak",
      miDiscoverySubtitle = "Markatu ikasteko modu bakoitzak zenbat laguntzen dizun, zure indarguneetatik abiatzeko.",
      miDiscoveryScaleHigh = "🌟 Asko gustatzen zait!",
      miDiscoveryScaleMid = "🙂 Batzuetan",
      miDiscoveryScaleLow = "🌱 Landu nahi dut",
      miTopStrengthsTitle = "Zure indargune nagusiak",
      miGrowthTargetsTitle = "Indarguneetatik sustatzeko",
      miBridgeBannerTitle = "Adimen-zubia",
      miBridgeLabel = "Zure indargunetik (%s) → %s lantzen",
      miProfileButton = "Nire adimenak",
      miProfileSubtitle = "Zure mapa bisuala hazten da formatu eta erronka berriekin praktikatzean.",
      miRadarCaption = "Mapa bisuala (0–100)",
      miStepOnboarding1 = "1/2 urratsa · Hobespenak",
      miStepOnboarding2 = "2/2 urratsa · Hasierako ebaluazioa",
      miGroupsModeComplementary = "Talde osagarriak (AA)",
      miGroupsModeDua = "IUD mailak",
      miTeamSizeLabel = "Taldearen tamaina",
      miTeamFocusSkillLabel = "Taldearen erronka",
      miComplementaryBadge = "Konbinazio osagarria · %d adimen",
      miTeamTitle = "%d. taldea · Elkarrekiko laguntza",
      miPrintTeamsButton = "Inprimatu taldeak",
      miTeacherAdaptTitle = "Irakaslearen egokitzapena Adimen Anitzen bidez",
      miTeacherAdaptDesc = "Aukeratu zein adimen indartsutan oinarritu jarduerak eta zein sendotu.",
      miTeacherAnchorLabel = "Oinarria (indargunea)",
      miTeacherTargetLabel = "Sustatzeko (helburua)",
      miTeacherAutoOption = "Automatikoa (profila)",
      miTeacherNoteLabel = "Gelako/familiako egokitzapen-oharra",
      miTeacherSaveAdapt = "Gorde egokitzapena",
      miTeacherAdaptSaved = "Egokitzapena gordeta",
      miWorksheetFilterLabel = "Adimenaren arabera egokitu (aukerakoa)",
      miFamilyStrengthsTitle = "Adimen garatuenak",
      miFamilyStrengthsSubtitle = "Bere indargune naturalak zubi gisa erabiltzen ditugu matematikan konfiantza hartzeko.",
      miFamilyTeacherNoteLabel = "Irakaslearen oharra",
    )
    AppLang.EN -> MiUiStrings(
      miSectionTitle = "Multiple Intelligences Profile",
      miDiscoveryTitle = "Discover your 8 intelligences",
      miDiscoverySubtitle = "Tap how much each way of learning helps you so we can build from your strengths.",
      miDiscoveryScaleHigh = "🌟 Love it!",
      miDiscoveryScaleMid = "🙂 Sometimes",
      miDiscoveryScaleLow = "🌱 Want to grow",
      miTopStrengthsTitle = "Your top strengths",
      miGrowthTargetsTitle = "Growing from your strengths",
      miBridgeBannerTitle = "Intelligence Bridge",
      miBridgeLabel = "From %s strength → growing %s",
      miProfileButton = "My intelligences",
      miProfileSubtitle = "Your visual profile grows as you explore new formats and challenges.",
      miRadarCaption = "Visual profile (0–100)",
      miStepOnboarding1 = "Step 1 of 2 · Preferences",
      miStepOnboarding2 = "Step 2 of 2 · Initial assessment",
      miGroupsModeComplementary = "Complementary Teams (MI)",
      miGroupsModeDua = "UDL Levels",
      miTeamSizeLabel = "Team size",
      miTeamFocusSkillLabel = "Team focus skill",
      miComplementaryBadge = "Complementary mix · %d intelligences",
      miTeamTitle = "Team %d · Peer Feedback Loop",
      miPrintTeamsButton = "Print teams",
      miTeacherAdaptTitle = "Teacher Adaptation via Multiple Intelligences",
      miTeacherAdaptDesc = "Choose which strength anchors this student's activities and which intelligence to build.",
      miTeacherAnchorLabel = "Anchor strength",
      miTeacherTargetLabel = "Growth target",
      miTeacherAutoOption = "Auto (from profile)",
      miTeacherNoteLabel = "Classroom / family adaptation note",
      miTeacherSaveAdapt = "Save adaptation",
      miTeacherAdaptSaved = "Adaptation saved",
      miWorksheetFilterLabel = "Adapt by intelligence (optional)",
      miFamilyStrengthsTitle = "Most developed intelligences",
      miFamilyStrengthsSubtitle = "We lean on these natural strengths as a bridge to build math confidence.",
      miFamilyTeacherNoteLabel = "Teacher guidance",
    )
  }

  fun intelligenceName(type: IntelligenceType, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (type) {
      IntelligenceType.LOGICAL_MATHEMATICAL -> "Lógico-Matemática"
      IntelligenceType.VISUAL_SPATIAL -> "Visual-Espacial"
      IntelligenceType.LINGUISTIC -> "Lingüística"
      IntelligenceType.BODILY_KINESTHETIC -> "Cinestésica"
      IntelligenceType.MUSICAL -> "Musical"
      IntelligenceType.INTERPERSONAL -> "Interpersonal"
      IntelligenceType.INTRAPERSONAL -> "Intrapersonal"
      IntelligenceType.NATURALIST -> "Naturalista"
    }
    AppLang.EU -> when (type) {
      IntelligenceType.LOGICAL_MATHEMATICAL -> "Logiko-Matematikoa"
      IntelligenceType.VISUAL_SPATIAL -> "Bisual-Espaziala"
      IntelligenceType.LINGUISTIC -> "Linguistikoa"
      IntelligenceType.BODILY_KINESTHETIC -> "Zinestesikoa"
      IntelligenceType.MUSICAL -> "Musikala"
      IntelligenceType.INTERPERSONAL -> "Pertsonartekoa"
      IntelligenceType.INTRAPERSONAL -> "Barne-pertsonala"
      IntelligenceType.NATURALIST -> "Naturalista"
    }
    AppLang.EN -> when (type) {
      IntelligenceType.LOGICAL_MATHEMATICAL -> "Logical-Math"
      IntelligenceType.VISUAL_SPATIAL -> "Visual-Spatial"
      IntelligenceType.LINGUISTIC -> "Linguistic"
      IntelligenceType.BODILY_KINESTHETIC -> "Kinesthetic"
      IntelligenceType.MUSICAL -> "Musical"
      IntelligenceType.INTERPERSONAL -> "Interpersonal"
      IntelligenceType.INTRAPERSONAL -> "Intrapersonal"
      IntelligenceType.NATURALIST -> "Naturalist"
    }
  }

  fun discoveryQuestion(type: IntelligenceType, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (type) {
      IntelligenceType.LOGICAL_MATHEMATICAL -> "Me gusta descubrir patrones, acertijos y comprobar por qué funciona una regla."
      IntelligenceType.VISUAL_SPATIAL -> "Entiendo mejor las ideas cuando veo dibujos, colores, barras o esquemas."
      IntelligenceType.LINGUISTIC -> "Disfruto leyendo historias, inventando problemas o explicando con palabras."
      IntelligenceType.BODILY_KINESTHETIC -> "Aprendo genial tocando piezas, doblando papel o moviéndome."
      IntelligenceType.MUSICAL -> "Se me da bien seguir ritmos, compases y canciones mientras pienso."
      IntelligenceType.INTERPERSONAL -> "Me encanta trabajar en equipo, escuchar ideas y ayudar a compañeros/as."
      IntelligenceType.INTRAPERSONAL -> "Prefiero ir a mi ritmo, pensar en calma y revisar mis propias pistas."
      IntelligenceType.NATURALIST -> "Me fijo en la naturaleza, animales y cómo clasificar cosas en grupos."
    }
    AppLang.EU -> when (type) {
      IntelligenceType.LOGICAL_MATHEMATICAL -> "Gustatzen zait ereduak, igarkizunak eta arauen zergatia aurkitzea."
      IntelligenceType.VISUAL_SPATIAL -> "Hobeto ulertzen dut marrazkiak, koloreak, barrak edo eskemak ikusten ditudanean."
      IntelligenceType.LINGUISTIC -> "Gozatzen dut istorioak irakurtzen, problemak asmatzen edo hitzez azaltzen."
      IntelligenceType.BODILY_KINESTHETIC -> "Oso ondo ikasten dut piezak ukituz, papera tolestuz edo mugituz."
      IntelligenceType.MUSICAL -> "Erritmoak, konpasak eta abestiak jarraitzea erraz zait pentsatzen dudan bitartean."
      IntelligenceType.INTERPERSONAL -> "Asko gustatzen zait taldean lan egitea, ideiak entzutea eta laguntzea."
      IntelligenceType.INTRAPERSONAL -> "Nahiago dut nire erritmoan joan, lasai pentsatu eta nire pistak berrikusi."
      IntelligenceType.NATURALIST -> "Naturari, animaliei eta gauzak taldeka sailkatzeari asko erreparatzen diet."
    }
    AppLang.EN -> when (type) {
      IntelligenceType.LOGICAL_MATHEMATICAL -> "I enjoy spotting patterns, puzzles, and figuring out why a math rule works."
      IntelligenceType.VISUAL_SPATIAL -> "I understand ideas best when I can see drawings, colors, bars, or diagrams."
      IntelligenceType.LINGUISTIC -> "I enjoy reading stories, inventing word problems, or explaining out loud."
      IntelligenceType.BODILY_KINESTHETIC -> "I learn great by touching pieces, folding paper, or moving around."
      IntelligenceType.MUSICAL -> "I easily notice beats, rhythms, and musical patterns while thinking."
      IntelligenceType.INTERPERSONAL -> "I love working in teams, sharing ideas, and helping classmates understand."
      IntelligenceType.INTRAPERSONAL -> "I prefer going at my own pace, reflecting calmly, and checking my own hints."
      IntelligenceType.NATURALIST -> "I notice patterns in nature, animals, and sorting things into real-world groups."
    }
  }

  fun cooperativeRoleTitle(type: IntelligenceType, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (type) {
      IntelligenceType.LOGICAL_MATHEMATICAL -> "Verificador/a lógico"
      IntelligenceType.VISUAL_SPATIAL -> "Arquitecto/a visual"
      IntelligenceType.LINGUISTIC -> "Narrador/a del reto"
      IntelligenceType.BODILY_KINESTHETIC -> "Constructor/a manipulativo"
      IntelligenceType.MUSICAL -> "Guía de ritmo y tiempos"
      IntelligenceType.INTERPERSONAL -> "Dinamizador/a de equipo"
      IntelligenceType.INTRAPERSONAL -> "Estratega reflexivo/a"
      IntelligenceType.NATURALIST -> "Explorador/a de ejemplos"
    }
    AppLang.EU -> when (type) {
      IntelligenceType.LOGICAL_MATHEMATICAL -> "Egiaztatzaile logikoa"
      IntelligenceType.VISUAL_SPATIAL -> "Arkitekto bisuala"
      IntelligenceType.LINGUISTIC -> "Erronkaren kontalaria"
      IntelligenceType.BODILY_KINESTHETIC -> "Eraikitzaile manipulatiboa"
      IntelligenceType.MUSICAL -> "Erritmo-gidaria"
      IntelligenceType.INTERPERSONAL -> "Talde-dinamizatzailea"
      IntelligenceType.INTRAPERSONAL -> "Estratega gogoetatsua"
      IntelligenceType.NATURALIST -> "Adibide-esploratzailea"
    }
    AppLang.EN -> when (type) {
      IntelligenceType.LOGICAL_MATHEMATICAL -> "Logic Checker"
      IntelligenceType.VISUAL_SPATIAL -> "Visual Architect"
      IntelligenceType.LINGUISTIC -> "Story Narrator"
      IntelligenceType.BODILY_KINESTHETIC -> "Hands-On Builder"
      IntelligenceType.MUSICAL -> "Rhythm Guide"
      IntelligenceType.INTERPERSONAL -> "Team Connector"
      IntelligenceType.INTRAPERSONAL -> "Reflective Strategist"
      IntelligenceType.NATURALIST -> "Real-World Mapper"
    }
  }

  fun complementaryGroupPrompt(
    covered: List<IntelligenceType>,
    skill: SkillId,
    lang: AppLang,
  ): String {
    val skillName = KairosStrings.skillName(skill, lang)
    val roleList = covered.joinToString(" + ") { "${it.emoji} ${cooperativeRoleTitle(it, lang)}" }
    return when (lang) {
      AppLang.ES -> "Misión compartida sobre «$skillName»: cada integrante aporta su fortaleza ($roleList) y da retroalimentación al grupo explicando cómo ve el mismo problema."
      AppLang.EU -> "«$skillName» misio partekatua: kide bakoitzak bere indargunea ekartzen du ($roleList) eta taldekideei beste ikuspegi batetik azaltzen die."
      AppLang.EN -> "Shared mission on '$skillName': each member contributes their strength ($roleList) and gives peer feedback from a fresh angle."
    }
  }

  fun worksheetNote(type: IntelligenceType, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (type) {
      IntelligenceType.LOGICAL_MATHEMATICAL -> "Enfoque Lógico: busca la regla numérica que conecta numerador y denominador."
      IntelligenceType.VISUAL_SPATIAL -> "Enfoque Visual-Espacial: colorea las barras o círculos antes de elegir."
      IntelligenceType.LINGUISTIC -> "Enfoque Lingüístico: lee el enunciado como una historia y subraya los datos clave."
      IntelligenceType.BODILY_KINESTHETIC -> "Enfoque Cinestésico: recorta o dobla una tira de papel en las partes indicadas."
      IntelligenceType.MUSICAL -> "Enfoque Musical: marca el denominador con palmas como un compás (ej. 4 tiempos)."
      IntelligenceType.INTERPERSONAL -> "Enfoque Interpersonal: contrasta tu respuesta con un compañero y explícale tu porqué."
      IntelligenceType.INTRAPERSONAL -> "Enfoque Intrapersonal: respira, elige una pista si la necesitas y revisa tu paso."
      IntelligenceType.NATURALIST -> "Enfoque Naturalista: agrupa objetos del entorno (hojas, semillas) según la fracción."
    }
    AppLang.EU -> when (type) {
      IntelligenceType.LOGICAL_MATHEMATICAL -> "Ikuspegi Logikoa: bilatu zenbakitzailea eta izendatzailea lotzen dituen araua."
      IntelligenceType.VISUAL_SPATIAL -> "Ikuspegi Bisuala: koloreztatu barrak edo zirkuluak erantzun aurretik."
      IntelligenceType.LINGUISTIC -> "Ikuspegi Linguistikoa: irakurri istorio moduan eta azpimarratu datu nagusiak."
      IntelligenceType.BODILY_KINESTHETIC -> "Ikuspegi Zinestesikoa: tolestu edo moztu paper-zerrenda bat adierazitako zatietan."
      IntelligenceType.MUSICAL -> "Ikuspegi Musikala: markatu izendatzailea txaloekin konpas bat bezala."
      IntelligenceType.INTERPERSONAL -> "Ikuspegi Pertsonartekoa: partekatu erantzuna ikaskide batekin eta azaldu zergatia."
      IntelligenceType.INTRAPERSONAL -> "Ikuspegi Barne-pertsonala: hartu arnasa, erabili pista bat behar baduzu eta berrikusi."
      IntelligenceType.NATURALIST -> "Ikuspegi Naturalista: sailkatu inguruko elementuak (hostoak, haziak) zatikiaren arabera."
    }
    AppLang.EN -> when (type) {
      IntelligenceType.LOGICAL_MATHEMATICAL -> "Logical lens: spot the number pattern linking numerator and denominator."
      IntelligenceType.VISUAL_SPATIAL -> "Visual-Spatial lens: shade the bars or circles before choosing an answer."
      IntelligenceType.LINGUISTIC -> "Linguistic lens: read the prompt like a story and underline key quantities."
      IntelligenceType.BODILY_KINESTHETIC -> "Kinesthetic lens: fold or cut a paper strip into the matching equal parts."
      IntelligenceType.MUSICAL -> "Musical lens: clap the denominator like a steady measure (e.g., 4 beats)."
      IntelligenceType.INTERPERSONAL -> "Interpersonal lens: compare your reasoning with a partner and explain why."
      IntelligenceType.INTRAPERSONAL -> "Intrapersonal lens: go at your own pace, use a hint if needed, and self-check."
      IntelligenceType.NATURALIST -> "Naturalist lens: sort everyday or nature items (leaves, seeds) by fraction."
    }
  }

  fun homeIdea(type: IntelligenceType, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (type) {
      IntelligenceType.VISUAL_SPATIAL -> "Desde su fortaleza Visual-Espacial 🎨: dibujad juntos barras de colores para comparar mitades y cuartos."
      IntelligenceType.MUSICAL -> "Desde su fortaleza Musical 🎵: marcad compases de 4 o 3 tiempos con palmas para sentir fracciones como 3/4."
      IntelligenceType.LINGUISTIC -> "Desde su fortaleza Lingüística 📖: pedidle que os cuente una historia breve inventada usando una fracción."
      IntelligenceType.BODILY_KINESTHETIC -> "Desde su fortaleza Cinestésica 🤸: doblando papel o repartiendo piezas físicas de fruta descubrirá equivalencias."
      IntelligenceType.LOGICAL_MATHEMATICAL -> "Desde su fortaleza Lógica 🧮: jugad a encontrar patrones («si 1/2 = 2/4, ¿cuál sigue?»)."
      IntelligenceType.INTERPERSONAL -> "Desde su fortaleza Interpersonal 🤝: dejad que os haga de «profe por 2 minutos» explicando un reparto."
      IntelligenceType.INTRAPERSONAL -> "Desde su fortaleza Intrapersonal 🧭: celebrad cómo elige qué pista usar o cuándo tomar un descanso."
      IntelligenceType.NATURALIST -> "Desde su fortaleza Naturalista 🌿: clasificad hojas, frutos secos o conchas en grupos fraccionarios."
    }
    AppLang.EU -> when (type) {
      IntelligenceType.VISUAL_SPATIAL -> "Bere indargune Bisual-Espazialetik 🎨: marraztu elkarrekin koloretako barrak erdiak eta laurdenak alderatzeko."
      IntelligenceType.MUSICAL -> "Bere indargune Musikaletik 🎵: jo txalo 4 edo 3 denborako konpasetan 3/4 bezalako zatikiak sentitzeko."
      IntelligenceType.LINGUISTIC -> "Bere indargune Linguistikotik 📖: eskatu zatiki bat erabiltzen duen istorio labur bat kontatzeko."
      IntelligenceType.BODILY_KINESTHETIC -> "Bere indargune Zinestesikotik 🤸: papera tolestuz edo fruta banatuz baliokidetasunak ikusiko ditu."
      IntelligenceType.LOGICAL_MATHEMATICAL -> "Bere indargune Logikotik 🧮: jolastu ereduak aurkitzera («1/2 = 2/4 bada, zein dator gero?»)."
      IntelligenceType.INTERPERSONAL -> "Bere indargune Pertsonartekotik 🤝: utzi «2 minutuz irakasle» izaten banaketa bat azalduz."
      IntelligenceType.INTRAPERSONAL -> "Bere indargune Barne-pertsonaletik 🧭: ospatu pista noiz eskatu edo atseden noiz hartu erabakitzea."
      IntelligenceType.NATURALIST -> "Bere indargune Naturalistatik 🌿: sailkatu hostoak edo fruituak zatiki-taldeetan."
    }
    AppLang.EN -> when (type) {
      IntelligenceType.VISUAL_SPATIAL -> "From Visual-Spatial strength 🎨: sketch colorful fraction bars together to compare halves and quarters."
      IntelligenceType.MUSICAL -> "From Musical strength 🎵: clap 3-beat or 4-beat bars to feel fractions like 3/4 in rhythm."
      IntelligenceType.LINGUISTIC -> "From Linguistic strength 📖: invite them to tell a 30-second story featuring a fraction."
      IntelligenceType.BODILY_KINESTHETIC -> "From Kinesthetic strength 🤸: fold paper strips or slice fruit to feel equivalent parts."
      IntelligenceType.LOGICAL_MATHEMATICAL -> "From Logical strength 🧮: play a pattern puzzle ('if 1/2 = 2/4, what comes next?')."
      IntelligenceType.INTERPERSONAL -> "From Interpersonal strength 🤝: let them be 'teacher for 2 minutes' explaining a fair share."
      IntelligenceType.INTRAPERSONAL -> "From Intrapersonal strength 🧭: praise how thoughtfully they pick hints and pace themselves."
      IntelligenceType.NATURALIST -> "From Naturalist strength 🌿: group leaves, stones, or snacks into nature fractions."
    }
  }
}
