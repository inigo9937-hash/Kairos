package com.example.domain.engine

import com.example.domain.i18n.CurriculumStrings
import com.example.domain.model.AppLang
import com.example.domain.model.CurriculumSubject
import com.example.domain.model.EducationCycle
import com.example.domain.model.EducationStage
import com.example.domain.model.GradeCourse
import com.example.domain.model.KeyCompetence
import com.example.domain.model.TransversalAxis

object CurriculumCatalog {

  fun defaultSubjectsFor(course: GradeCourse, axis: TransversalAxis): List<CurriculumSubject> {
    val valid = course.subjects
    val preferred = when (axis) {
      TransversalAxis.SUSTAINABILITY -> listOf(
        CurriculumSubject.KNOWLEDGE_ENV,
        CurriculumSubject.NATURAL_SCIENCES,
        CurriculumSubject.BIOLOGY_GEOLOGY,
        CurriculumSubject.MATH,
        CurriculumSubject.MATH_AB,
        CurriculumSubject.GEO_HISTORY,
        CurriculumSubject.ARTS,
      )
      TransversalAxis.COEDUCATION -> listOf(
        CurriculumSubject.CASTELLANO,
        CurriculumSubject.EUSKARA,
        CurriculumSubject.GEO_HISTORY,
        CurriculumSubject.CIVIC_ETHICS,
        CurriculumSubject.ARTS,
        CurriculumSubject.KNOWLEDGE_ENV,
      )
      TransversalAxis.COEXISTENCE -> listOf(
        CurriculumSubject.CIVIC_ETHICS,
        CurriculumSubject.EUSKARA,
        CurriculumSubject.CASTELLANO,
        CurriculumSubject.GEO_HISTORY,
        CurriculumSubject.KNOWLEDGE_ENV,
        CurriculumSubject.PERSONAL_CAREER,
      )
      TransversalAxis.WELLBEING -> listOf(
        CurriculumSubject.PE,
        CurriculumSubject.NATURAL_SCIENCES,
        CurriculumSubject.BIOLOGY_GEOLOGY,
        CurriculumSubject.KNOWLEDGE_ENV,
        CurriculumSubject.MATH,
        CurriculumSubject.MATH_AB,
        CurriculumSubject.ARTS,
      )
      TransversalAxis.DIGITAL_ETHICS -> listOf(
        CurriculumSubject.TECH_DIGITAL,
        CurriculumSubject.MATH,
        CurriculumSubject.MATH_AB,
        CurriculumSubject.CASTELLANO,
        CurriculumSubject.PHYSICS_CHEMISTRY,
        CurriculumSubject.ECONOMY_ENTREPRENEUR,
        CurriculumSubject.ARTS,
      )
      TransversalAxis.PLURILINGUAL_BASQUE -> listOf(
        CurriculumSubject.EUSKARA,
        CurriculumSubject.CASTELLANO,
        CurriculumSubject.FOREIGN_LANG,
        CurriculumSubject.GEO_HISTORY,
        CurriculumSubject.KNOWLEDGE_ENV,
        CurriculumSubject.ARTS,
      )
    }
    val selected = preferred.filter { it in valid }.take(3)
    return if (selected.size >= 2) selected else valid.take(3)
  }

  fun keyCompetencesFor(axis: TransversalAxis, subjects: List<CurriculumSubject>): List<KeyCompetence> {
    val set = linkedSetOf(KeyCompetence.CPSAA, KeyCompetence.CC)
    when (axis) {
      TransversalAxis.SUSTAINABILITY -> {
        set += KeyCompetence.STEM
        set += KeyCompetence.CE
      }
      TransversalAxis.COEDUCATION, TransversalAxis.COEXISTENCE -> {
        set += KeyCompetence.CCL
        set += KeyCompetence.CCEC
      }
      TransversalAxis.WELLBEING -> {
        set += KeyCompetence.STEM
        set += KeyCompetence.CCL
      }
      TransversalAxis.DIGITAL_ETHICS -> {
        set += KeyCompetence.CD
        set += KeyCompetence.STEM
      }
      TransversalAxis.PLURILINGUAL_BASQUE -> {
        set += KeyCompetence.CP
        set += KeyCompetence.CCL
        set += KeyCompetence.CCEC
      }
    }
    subjects.forEach { subj ->
      when (subj) {
        CurriculumSubject.MATH, CurriculumSubject.MATH_AB,
        CurriculumSubject.NATURAL_SCIENCES, CurriculumSubject.BIOLOGY_GEOLOGY,
        CurriculumSubject.PHYSICS_CHEMISTRY, CurriculumSubject.KNOWLEDGE_ENV -> set += KeyCompetence.STEM
        CurriculumSubject.TECH_DIGITAL -> set += KeyCompetence.CD
        CurriculumSubject.FOREIGN_LANG, CurriculumSubject.EUSKARA -> set += KeyCompetence.CP
        CurriculumSubject.ARTS -> set += KeyCompetence.CCEC
        CurriculumSubject.ECONOMY_ENTREPRENEUR, CurriculumSubject.PERSONAL_CAREER -> set += KeyCompetence.CE
        else -> set += KeyCompetence.CCL
      }
    }
    return set.toList()
  }

  fun stageObjectivesFor(course: GradeCourse, axis: TransversalAxis, lang: AppLang): List<String> {
    val cName = CurriculumStrings.courseShortName(course, lang)
    return when (course.stage) {
      EducationStage.PRIMARIA -> when (lang) {
        AppLang.ES -> listOf(
          "Art. 7 EP ($cName): Conocer y apreciar valores y normas de convivencia democrática, igualdad y derechos humanos.",
          "Art. 7 EP ($cName): Desarrollar hábitos de trabajo en equipo, esfuerzo, autonomía e iniciativa emprendedora.",
          when (axis) {
            TransversalAxis.SUSTAINABILITY -> "Art. 7 EP ($cName): Valorar el entorno natural y social de Euskadi actuando en favor de la sostenibilidad."
            TransversalAxis.PLURILINGUAL_BASQUE -> "Art. 7 EP ($cName): Utilizar adecuadamente euskara, castellano y lengua extranjera en situaciones reales."
            TransversalAxis.WELLBEING -> "Art. 7 EP ($cName): Desarrollar capacidades afectivas y hábitos saludables de alimentación, descanso y actividad física."
            else -> "Art. 7 EP ($cName): Iniciarse en la resolución cooperativa de problemas aplicando las TIC de forma segura."
          },
        )
        AppLang.EU -> listOf(
          "7. art. LH ($cName): Bizikidetza demokratikoaren balioak, berdintasuna eta giza eskubideak ezagutu eta preziatzea.",
          "7. art. LH ($cName): Talde-laneko ohiturak, ahalegina, autonomia eta ekimen ekintzailea garatzea.",
          when (axis) {
            TransversalAxis.SUSTAINABILITY -> "7. art. LH ($cName): Euskadiko ingurune naturala eta soziala baloratzea, jasangarritasunaren alde jokatuz."
            TransversalAxis.PLURILINGUAL_BASQUE -> "7. art. LH ($cName): Euskara, gaztelania eta atzerriko hizkuntza egoera errealetan egoki erabiltzea."
            TransversalAxis.WELLBEING -> "7. art. LH ($cName): Gaitasun afektiboak eta elikadura, atseden eta jarduera fisikoko ohitura osasungarriak garatzea."
            else -> "7. art. LH ($cName): Problemak lankidetzan ebazten hastea, IKTak segurtasunez erabiliz."
          },
        )
        AppLang.EN -> listOf(
          "Art. 7 Primary ($cName): Practice democratic coexistence, gender equality, and respect for human rights.",
          "Art. 7 Primary ($cName): Build teamwork habits, personal effort, autonomy, and entrepreneurial initiative.",
          "Art. 7 Primary ($cName): Investigate our natural/social environment and communicate findings ethically across languages.",
        )
      }

      EducationStage.ESO -> when (lang) {
        AppLang.ES -> listOf(
          "Art. 7 ESO ($cName): Asumir responsablemente deberes democráticos, coeducación y rechazo a cualquier discriminación.",
          "Art. 7 ESO ($cName): Concebir el conocimiento científico como saber integrado, aplicando indagación y pensamiento crítico.",
          when (axis) {
            TransversalAxis.SUSTAINABILITY -> "Art. 7 ESO ($cName): Analizar críticamente el impacto ambiental y hábitos de consumo desde los ODS."
            TransversalAxis.DIGITAL_ETHICS -> "Art. 7 ESO ($cName): Desarrollar destrezas tecnológicas con sentido ético, seguridad digital y verificación de fuentes."
            else -> "Art. 7 ESO ($cName): Fortalecer el espíritu emprendedor, la autoconfianza y el plurilingüismo en el ámbito académico y social."
          },
        )
        AppLang.EU -> listOf(
          "7. art. DBH ($cName): Betebehar demokratikoak, hezkidetza eta diskriminazioaren aurkako jarrera arduraz bereganatzea.",
          "7. art. DBH ($cName): Ezagutza zientifikoa jakintza integratu gisa ulertzea, ikerketa eta pentsamendu kritikoa aplikatuz.",
          when (axis) {
            TransversalAxis.SUSTAINABILITY -> "7. art. DBH ($cName): Ingurumen-inpaktua eta kontsumo-ohiturak ikuspegi kritikoz aztertzea GJHtik abiatuta."
            TransversalAxis.DIGITAL_ETHICS -> "7. art. DBH ($cName): Trebetasun teknologikoak zentzu etikoarekin, segurtasun digitalarekin eta iturri-egiaztapenarekin garatzea."
            else -> "7. art. DBH ($cName): Ekintzailetza, autokonfiantza eta eleaniztasuna indartzea arlo akademiko eta sozialean."
          },
        )
        AppLang.EN -> listOf(
          "Art. 7 ESO ($cName): Uphold democratic duties, equality, and peaceful conflict resolution.",
          "Art. 7 ESO ($cName): Integrate scientific, mathematical, and humanistic inquiry with critical thinking.",
          "Art. 7 ESO ($cName): Exercise ethical digital citizenship, academic orientation, and sustainable decision-making.",
        )
      }
    }
  }

  fun evaluationCriteriaFor(
    course: GradeCourse,
    subjects: List<CurriculumSubject>,
    lang: AppLang,
  ): List<String> {
    val cLabel = CurriculumStrings.courseShortName(course, lang)
    return subjects.take(4).map { subj ->
      val sName = CurriculumStrings.subjectName(subj, lang)
      when (course.cycle) {
        EducationCycle.EP_CYCLE_1 -> when (lang) {
          AppLang.ES -> "$sName ($cLabel · 1.º Ciclo): Observa, describe de forma guiada con vocabulario cercano y colabora en producciones manipulativas."
          AppLang.EU -> "$sName ($cLabel · 1. Zikloa): Ingurune hurbila modu gidatuan behatzen eta deskribatzen du, ekoizpen manipulatiboetan lagunduz."
          AppLang.EN -> "$sName ($cLabel · Cycle 1): Observes and describes familiar phenomena with guided scaffolding and hands-on teamwork."
        }
        EducationCycle.EP_CYCLE_2 -> when (lang) {
          AppLang.ES -> "$sName ($cLabel · 2.º Ciclo): Planifica indagaciones pautadas, organiza datos sencillos (tablas/fracciones) y justifica conclusiones en grupo."
          AppLang.EU -> "$sName ($cLabel · 2. Zikloa): Ikerketa gidatuak planifikatzen ditu, datu errazak antolatzen ditu eta ondorioak taldean argudiatzen ditu."
          AppLang.EN -> "$sName ($cLabel · Cycle 2): Plans structured inquiries, organizes basic tables/fractions, and explains group conclusions."
        }
        EducationCycle.EP_CYCLE_3 -> when (lang) {
          AppLang.ES -> "$sName ($cLabel · 3.º Ciclo): Formula hipótesis autónomas, interpreta evidencias con rigor y difunde propuestas de mejora en la comunidad."
          AppLang.EU -> "$sName ($cLabel · 3. Zikloa): Hipotesiak autonomiaz formulatzen ditu, ebidentziak zorroztasunez interpretatzen ditu eta hobekuntza-proposamenak zabaltzen ditu."
          AppLang.EN -> "$sName ($cLabel · Cycle 3): Formulates autonomous hypotheses, interprets evidence accurately, and shares community proposals."
        }
        EducationCycle.ESO_CYCLE_1 -> when (lang) {
          AppLang.ES -> "$sName ($cLabel · 1.º Ciclo ESO): Aplica métodos de indagación disciplinar, modela variables con rigor y argumenta con fuentes contrastadas."
          AppLang.EU -> "$sName ($cLabel · DBH 1. Zikloa): Diziplina-ikerketako metodoak aplikatzen ditu, aldagaiak zorroztasunez modelizatzen ditu eta iturri egiaztatuekin argudiatzen du."
          AppLang.EN -> "$sName ($cLabel · ESO Cycle 1): Applies inquiry methods, models quantitative variables, and argues using verified sources."
        }
        EducationCycle.ESO_CYCLE_2 -> when (lang) {
          AppLang.ES -> "$sName ($cLabel · 2.º Ciclo ESO): Diseña soluciones transferibles e interdisciplinares evaluando su impacto científico, ético y socioeconómico."
          AppLang.EU -> "$sName ($cLabel · DBH 2. Zikloa): Irtenbide transferigarri eta diziplinartekoak diseinatzen ditu, horien eragin zientifiko, etiko eta sozioekonomikoa ebaluatuz."
          AppLang.EN -> "$sName ($cLabel · ESO Cycle 2): Designs transferable interdisciplinary solutions evaluating scientific, ethical, and socio-economic impact."
        }
      }
    }
  }

  fun saberesBasicosFor(
    course: GradeCourse,
    subjects: List<CurriculumSubject>,
    lang: AppLang,
  ): List<String> {
    return subjects.map { subj -> saberForCourseAndSubject(course, subj, lang) }
  }

  private fun saberForCourseAndSubject(
    course: GradeCourse,
    subject: CurriculumSubject,
    lang: AppLang,
  ): String {
    val tag = "${CurriculumStrings.subjectName(subject, lang)} (${CurriculumStrings.courseShortName(course, lang)})"
    return when (subject) {
      CurriculumSubject.MATH, CurriculumSubject.MATH_AB -> when (course) {
        GradeCourse.EP_1, GradeCourse.EP_2 -> when (lang) {
          AppLang.ES -> "$tag: Números hasta 3 cifras, mitades/tercios/cuartos manipulativos, medida directa y pictogramas."
          AppLang.EU -> "$tag: 3 zifra arteko zenbakiak, erdiak/herenak/laurdenak modu manipulatiboan, neurketa zuzena eta piktogramak."
          AppLang.EN -> "$tag: Up to 3-digit numbers, hands-on halves/thirds/quarters, direct measurement, and pictograms."
        }
        GradeCourse.EP_3, GradeCourse.EP_4 -> when (lang) {
          AppLang.ES -> "$tag: Fracciones con denominador hasta 10, estimación de magnitudes, tablas de frecuencias y simetrías."
          AppLang.EU -> "$tag: 10 arteko izendatzaileko zatikiak, magnitudeen estimazioa, maiztasun-taulak eta simetriak."
          AppLang.EN -> "$tag: Fractions up to denominator 10, magnitude estimation, frequency tables, and symmetries."
        }
        GradeCourse.EP_5, GradeCourse.EP_6 -> when (lang) {
          AppLang.ES -> "$tag: Fracciones equivalentes, porcentajes, proporcionalidad directa, media/mediana y descomposición algorítmica."
          AppLang.EU -> "$tag: Zatiki baliokideak, ehunekoak, proportzionaltasun zuzena, batezbestekoa/mediana eta deskonposizio algoritmikoa."
          AppLang.EN -> "$tag: Equivalent fractions, percentages, direct proportionality, mean/median, and algorithmic decomposition."
        }
        GradeCourse.ESO_1, GradeCourse.ESO_2 -> when (lang) {
          AppLang.ES -> "$tag: Racionales, álgebra lineal inicial, Pitágoras/Thales, escala y probabilidad de Laplace."
          AppLang.EU -> "$tag: Zenbaki arrazionalak, hasierako aljebra lineala, Pitagoras/Tales, eskala eta Laplace-ren probabilitatea."
          AppLang.EN -> "$tag: Rationals, introductory linear algebra, Pythagoras/Thales, scale modeling, and Laplace probability."
        }
        GradeCourse.ESO_3 -> when (lang) {
          AppLang.ES -> "$tag: Notación científica, progresiones, funciones lineales/cuadráticas y estadística bidimensional inicial."
          AppLang.EU -> "$tag: Idazkera zientifikoa, progresioak, funtzio lineal/koadratikoak eta hasierako estatistika bidimentsionala."
          AppLang.EN -> "$tag: Scientific notation, progressions, linear/quadratic functions, and introductory bivariate data."
        }
        GradeCourse.ESO_4 -> when (lang) {
          AppLang.ES -> "$tag: Matemáticas A/B: matemática financiera cotidiana, trigonometría, geometría analítica y análisis estadístico."
          AppLang.EU -> "$tag: Matematika A/B: eguneroko finantza-matematika, trigonometria, geometria analitikoa eta analisi estatistikoa."
          AppLang.EN -> "$tag: Math A/B: everyday financial math, trigonometry, analytic geometry, and statistical inference."
        }
      }

      CurriculumSubject.KNOWLEDGE_ENV -> when (course.cycle) {
        EducationCycle.EP_CYCLE_1 -> when (lang) {
          AppLang.ES -> "$tag: Seres vivos del entorno cercano, ciclos del agua/día, historia familiar y seguridad vial."
          AppLang.EU -> "$tag: Inguru hurbileko izaki bizidunak, uraren/egunaren zikloak, familia-historia eta bide-segurtasuna."
          AppLang.EN -> "$tag: Nearby living beings, water/day cycles, family history, and basic road safety."
        }
        EducationCycle.EP_CYCLE_2 -> when (lang) {
          AppLang.ES -> "$tag: Ecosistemas de Euskadi, calor y máquinas simples, Prehistoria/Edad Antigua e instituciones locales/forales."
          AppLang.EU -> "$tag: Euskadiko ekosistemak, beroa eta makina sinpleak, Historiaurrea/Antzinaroa eta tokiko/foru erakundeak."
          AppLang.EN -> "$tag: Basque ecosystems, heat and simple machines, Prehistory/Antiquity, and local/foral institutions."
        }
        else -> when (lang) {
          AppLang.ES -> "$tag: Densidad y energías renovables, pubertad y alimentación eco-responsable, Edad Contemporánea en Euskal Herria y sensores."
          AppLang.EU -> "$tag: Dentsitatea eta energia berriztagarriak, pubertaroa eta elikadura eko-arduratsua, Euskal Herriko Aro Garaikidea eta sentsoreak."
          AppLang.EN -> "$tag: Density and renewable energy, eco-responsible nutrition, Contemporary Basque Country, and micro-sensors."
        }
      }

      CurriculumSubject.NATURAL_SCIENCES, CurriculumSubject.BIOLOGY_GEOLOGY -> when (course) {
        GradeCourse.ESO_1, GradeCourse.ESO_2 -> when (lang) {
          AppLang.ES -> "$tag: Célula y reinos, biodiversidad y redes tróficas, hábitos saludables y conservación de ecosistemas."
          AppLang.EU -> "$tag: Zelula eta erreinuak, biodibertsitatea eta sare trofikoak, ohitura osasungarriak eta ekosistemen kontserbazioa."
          AppLang.EN -> "$tag: Cells and kingdoms, trophic networks, healthy habits, and ecosystem conservation."
        }
        GradeCourse.ESO_3 -> when (lang) {
          AppLang.ES -> "$tag: Salud y enfermedad, sistema inmunitario y neuroendocrino, y geodiversidad del relieve de Euskadi."
          AppLang.EU -> "$tag: Osasuna eta gaixotasuna, sistema immune eta neuroendokrinoa, eta Euskadiko erliebearen geodibertsitatea."
          AppLang.EN -> "$tag: Health and disease, immune/neuroendocrine systems, and Basque geodiversity."
        }
        else -> when (lang) {
          AppLang.ES -> "$tag: Genética mendeliana, ADN y evolución, tectónica de placas y gestión de la huella ecológica global."
          AppLang.EU -> "$tag: Mendelen genetika, DNA eta eboluzioa, plaken tektonika eta aztarna ekologiko globalaren kudeaketa."
          AppLang.EN -> "$tag: Mendelian genetics, DNA and evolution, plate tectonics, and global ecological footprint."
        }
      }

      CurriculumSubject.PHYSICS_CHEMISTRY -> when (course) {
        GradeCourse.ESO_3 -> when (lang) {
          AppLang.ES -> "$tag: Estructura atómica, formulación IUPAC, reacciones químicas, conservación de masa y circuitos eléctricos."
          AppLang.EU -> "$tag: Egitura atomikoa, IUPAC formulazioa, erreakzio kimikoak, masaren kontserbazioa eta zirkuitu elektrikoak."
          AppLang.EN -> "$tag: Atomic structure, IUPAC naming, chemical reactions, mass conservation, and electrical circuits."
        }
        else -> when (lang) {
          AppLang.ES -> "$tag: Estequiometría, dinámica vectorial y leyes de Newton, trabajo/potencia y eficiencia energética."
          AppLang.EU -> "$tag: Estekiometria, dinamika bektoriala eta Newtonen legeak, lana/potentzia eta efizientzia energetikoa."
          AppLang.EN -> "$tag: Stoichiometry, vector dynamics and Newton's laws, work/power, and energy efficiency."
        }
      }

      CurriculumSubject.GEO_HISTORY -> when (course) {
        GradeCourse.ESO_1, GradeCourse.ESO_2 -> when (lang) {
          AppLang.ES -> "$tag: Prehistoria a Edad Moderna en Euskal Herria y Europa, paisajes, demografía y patrimonio cultural."
          AppLang.EU -> "$tag: Historiaurretik Aro Berrira Euskal Herrian eta Europan, paisaiak, demografia eta ondare kulturala."
          AppLang.EN -> "$tag: Prehistory to Early Modern Era in the Basque Country & Europe, demographics, and heritage."
        }
        GradeCourse.ESO_3 -> when (lang) {
          AppLang.ES -> "$tag: Revolución industrial en el País Vasco, Conciertos Económicos, Estatutos de 1936/1979 y conflictos contemporáneos."
          AppLang.EU -> "$tag: Euskal Herriko industria-iraultza, Kontzertu Ekonomikoak, 1936/1979ko Estatutuak eta gatazka garaikideak."
          AppLang.EN -> "$tag: Basque Industrial Revolution, Economic Agreements, 1936/1979 Statutes, and modern conflicts."
        }
        else -> when (lang) {
          AppLang.ES -> "$tag: Geopolítica siglo XX-XXI, desigualdad norte-sur, memoria democrática y retos climáticos territoriales."
          AppLang.EU -> "$tag: XX-XXI. mendeko geopolitika, ipar-hego desberdintasuna, memoria demokratikoa eta lurralde-erronka klimatikoak."
          AppLang.EN -> "$tag: 20th-21st century geopolitics, global inequality, democratic memory, and climate challenges."
        }
      }

      CurriculumSubject.TECH_DIGITAL -> when (course) {
        GradeCourse.ESO_2, GradeCourse.ESO_3 -> when (lang) {
          AppLang.ES -> "$tag: Electrónica básica, diseño CAD 2D/3D, programación por bloques/texto, IoT y netiqueta segura."
          AppLang.EU -> "$tag: Oinarrizko elektronika, 2D/3D CAD diseinua, programazioa, IoT eta netiketa segurua."
          AppLang.EN -> "$tag: Basic electronics, 2D/3D CAD prototyping, coding, IoT sensors, and safe netiquette."
        }
        else -> when (lang) {
          AppLang.ES -> "$tag: Inteligencia artificial ética, Big Data, ciberseguridad personal y licencias abiertas (Creative Commons)."
          AppLang.EU -> "$tag: Adimen artifizial etikoa, Big Data, zibersegurtasun pertsonala eta lizentzia irekiak (Creative Commons)."
          AppLang.EN -> "$tag: Ethical AI literacy, Big Data, personal cybersecurity, and Creative Commons licensing."
        }
      }

      CurriculumSubject.ECONOMY_ENTREPRENEUR -> when (lang) {
        AppLang.ES -> "$tag: Metodologías ágiles, análisis DAFO, economía circular/social vasca y plan de proyecto emprendedor."
        AppLang.EU -> "$tag: Metodologia arinak, AMIA analisia, euskal ekonomia zirkularra/soziala eta proiektu ekintzailearen plana."
        AppLang.EN -> "$tag: Agile project workflows, SWOT analysis, circular/social economy, and entrepreneurial canvas."
      }

      CurriculumSubject.PERSONAL_CAREER -> when (lang) {
        AppLang.ES -> "$tag: Inteligencias múltiples y autoconocimiento, gestión emocional, aprendizaje cooperativo y proyecto vocacional."
        AppLang.EU -> "$tag: Adimen anitzak eta autoezagutza, kudeaketa emozionala, ikaskuntza kooperatiboa eta proiektu bokazionala."
        AppLang.EN -> "$tag: Multiple intelligences & self-awareness, emotional regulation, cooperative learning, and career pathways."
      }

      CurriculumSubject.EUSKARA, CurriculumSubject.CASTELLANO, CurriculumSubject.FOREIGN_LANG -> when (course.stage) {
        EducationStage.PRIMARIA -> when (course.cycle) {
          EducationCycle.EP_CYCLE_1 -> when (lang) {
            AppLang.ES -> "$tag: Cuentos populares, narración oral guiada, vocabulario inclusivo y textos breves ilustrados."
            AppLang.EU -> "$tag: Herri-ipuinak, ahozko narrazio gidatua, hiztegi inklusiboa eta testu labur ilustratuak."
            AppLang.EN -> "$tag: Folk tales, guided oral storytelling, inclusive vocabulary, and short illustrated texts."
          }
          EducationCycle.EP_CYCLE_2 -> when (lang) {
            AppLang.ES -> "$tag: Textos instructivos y expositivos pautados, diálogo respetuoso y glosario plurilingüe del aula."
            AppLang.EU -> "$tag: Testu instrukzional eta azalpenezkoak, elkarrizketa errespetuzkoa eta gelako glosario eleaniztuna."
            AppLang.EN -> "$tag: Structured explanatory/instructional texts, respectful dialogue, and classroom multilingual glossary."
          }
          else -> when (lang) {
            AppLang.ES -> "$tag: Bertsolarismo/tradición oral, debate argumentado, verificación de noticias y campaña multimodal bilingüe."
            AppLang.EU -> "$tag: Bertsolaritza/ahozko tradizioa, eztabaida argudiatua, albisteen egiaztapena eta kanpaina multimodal elebiduna."
            AppLang.EN -> "$tag: Oral traditions (bertsolarismo), structured debate, fact-checking, and bilingual multimodal campaign."
          }
        }
        EducationStage.ESO -> when (lang) {
          AppLang.ES -> "$tag: Discurso argumentativo crítico, sociolingüística del euskara, ensayo breve y mediación plurilingüe."
          AppLang.EU -> "$tag: Diskurtso argudiatzaile kritikoa, euskararen soziolinguistika, saiakera laburra eta bitartekaritza eleaniztuna."
          AppLang.EN -> "$tag: Critical argumentation, Basque sociolinguistics, analytical essays, and plurilingual mediation."
        }
      }

      CurriculumSubject.CIVIC_ETHICS -> when (course) {
        GradeCourse.EP_6 -> when (lang) {
          AppLang.ES -> "$tag: Pensamiento complejo, dilemas morales cotidianos, derechos de la infancia y ecodependencia."
          AppLang.EU -> "$tag: Pentsamendu konplexua, eguneroko dilema moralak, haurren eskubideak eta ekodependentzia."
          AppLang.EN -> "$tag: Complex thinking, everyday moral dilemmas, children's rights, and eco-interdependence."
        }
        else -> when (lang) {
          AppLang.ES -> "$tag: Ética pública y democracia participativa, igualdad real, justicia ecosocial y resolución pacífica de conflictos."
          AppLang.EU -> "$tag: Etika publikoa eta demokrazia parte-hartzailea, benetako berdintasuna, justizia ekosoziala eta gatazken konponbide baketsua."
          AppLang.EN -> "$tag: Public ethics and participatory democracy, equality, eco-social justice, and peaceful mediation."
        }
      }

      CurriculumSubject.ARTS -> when (course.stage) {
        EducationStage.PRIMARIA -> when (lang) {
          AppLang.ES -> "$tag: Murales cooperativos reciclados, paisajes sonoros rítmicos y cartelería visual inclusiva."
          AppLang.EU -> "$tag: Horma-irudi kooperatibo birziklatuak, soinu-paisaia erritmikoak eta kartelgintza bisual inklusiboa."
          AppLang.EN -> "$tag: Upcycled collaborative murals, rhythmic soundscapes, and inclusive visual posters."
        }
        EducationStage.ESO -> when (lang) {
          AppLang.ES -> "$tag: Diseño gráfico y audiovisual comprometido, composición sonora y exposición artística con perspectiva DUA."
          AppLang.EU -> "$tag: Diseinu grafiko eta ikus-entzunezko konprometitua, soinu-konposizioa eta IUD ikuspegiko erakusketa artistikoa."
          AppLang.EN -> "$tag: Socially engaged graphic/audiovisual design, sound composition, and UDL-accessible art showcase."
        }
      }

      CurriculumSubject.PE -> when (course.stage) {
        EducationStage.PRIMARIA -> when (lang) {
          AppLang.ES -> "$tag: Juegos cooperativos tradicionales vascos, higiene postural, pausas activas y juego limpio sin estereotipos."
          AppLang.EU -> "$tag: Euskal joko kooperatibo tradizionalak, jarrera-higienea, atsedenaldi aktiboak eta joko garbia estereotiporik gabe."
          AppLang.EN -> "$tag: Cooperative traditional Basque games, posture awareness, active breaks, and stereotype-free fair play."
        }
        EducationStage.ESO -> when (lang) {
          AppLang.ES -> "$tag: Planificación autónoma de condición física saludable, bienestar emocional en el deporte y retos en el medio natural."
          AppLang.EU -> "$tag: Egoera fisiko osasungarriaren plangintza autonomoa, ongizate emozionala kirolean eta ingurune naturaleko erronkak."
          AppLang.EN -> "$tag: Autonomous healthy fitness planning, emotional wellbeing in sport, and sustainable outdoor challenges."
        }
      }
    }
  }
}
