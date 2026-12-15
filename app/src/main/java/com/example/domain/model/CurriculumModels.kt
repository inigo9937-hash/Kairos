package com.example.domain.model

enum class EducationStage(val code: String) {
  PRIMARIA("ep"),
  ESO("eso");

  companion object {
    fun fromCode(code: String): EducationStage = entries.firstOrNull { it.code == code } ?: PRIMARIA
  }
}

enum class EducationCycle(val code: String, val stage: EducationStage) {
  EP_CYCLE_1("ep_c1", EducationStage.PRIMARIA),
  EP_CYCLE_2("ep_c2", EducationStage.PRIMARIA),
  EP_CYCLE_3("ep_c3", EducationStage.PRIMARIA),
  ESO_CYCLE_1("eso_c1", EducationStage.ESO),
  ESO_CYCLE_2("eso_c2", EducationStage.ESO),
}

enum class CurriculumSubject(val code: String, val emoji: String) {
  EUSKARA("euskara", "🗣️"),
  CASTELLANO("castellano", "📖"),
  FOREIGN_LANG("foreign_lang", "🌍"),
  MATH("math", "📐"),
  MATH_AB("math_ab", "📊"),
  KNOWLEDGE_ENV("knowledge_env", "🧭"),
  NATURAL_SCIENCES("natural_sciences", "🔬"),
  BIOLOGY_GEOLOGY("bio_geo", "🧬"),
  PHYSICS_CHEMISTRY("phy_chem", "⚗️"),
  GEO_HISTORY("geo_history", "🏛️"),
  ARTS("arts", "🎨"),
  PE("pe", "🏃"),
  CIVIC_ETHICS("civic_ethics", "⚖️"),
  TECH_DIGITAL("tech_digital", "💻"),
  ECONOMY_ENTREPRENEUR("economy_ent", "🚀"),
  PERSONAL_CAREER("personal_career", "🧭");

  companion object {
    fun fromCode(code: String): CurriculumSubject? =
      entries.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }
  }
}

enum class GradeCourse(
  val code: String,
  val stage: EducationStage,
  val cycle: EducationCycle,
  val order: Int,
  val subjects: List<CurriculumSubject>,
) {
  EP_1(
    code = "EP_1",
    stage = EducationStage.PRIMARIA,
    cycle = EducationCycle.EP_CYCLE_1,
    order = 1,
    subjects = listOf(
      CurriculumSubject.EUSKARA,
      CurriculumSubject.CASTELLANO,
      CurriculumSubject.FOREIGN_LANG,
      CurriculumSubject.MATH,
      CurriculumSubject.KNOWLEDGE_ENV,
      CurriculumSubject.ARTS,
      CurriculumSubject.PE,
    ),
  ),
  EP_2(
    code = "EP_2",
    stage = EducationStage.PRIMARIA,
    cycle = EducationCycle.EP_CYCLE_1,
    order = 2,
    subjects = listOf(
      CurriculumSubject.EUSKARA,
      CurriculumSubject.CASTELLANO,
      CurriculumSubject.FOREIGN_LANG,
      CurriculumSubject.MATH,
      CurriculumSubject.KNOWLEDGE_ENV,
      CurriculumSubject.ARTS,
      CurriculumSubject.PE,
    ),
  ),
  EP_3(
    code = "EP_3",
    stage = EducationStage.PRIMARIA,
    cycle = EducationCycle.EP_CYCLE_2,
    order = 3,
    subjects = listOf(
      CurriculumSubject.EUSKARA,
      CurriculumSubject.CASTELLANO,
      CurriculumSubject.FOREIGN_LANG,
      CurriculumSubject.MATH,
      CurriculumSubject.KNOWLEDGE_ENV,
      CurriculumSubject.ARTS,
      CurriculumSubject.PE,
    ),
  ),
  EP_4(
    code = "EP_4",
    stage = EducationStage.PRIMARIA,
    cycle = EducationCycle.EP_CYCLE_2,
    order = 4,
    subjects = listOf(
      CurriculumSubject.EUSKARA,
      CurriculumSubject.CASTELLANO,
      CurriculumSubject.FOREIGN_LANG,
      CurriculumSubject.MATH,
      CurriculumSubject.KNOWLEDGE_ENV,
      CurriculumSubject.ARTS,
      CurriculumSubject.PE,
    ),
  ),
  EP_5(
    code = "EP_5",
    stage = EducationStage.PRIMARIA,
    cycle = EducationCycle.EP_CYCLE_3,
    order = 5,
    subjects = listOf(
      CurriculumSubject.EUSKARA,
      CurriculumSubject.CASTELLANO,
      CurriculumSubject.FOREIGN_LANG,
      CurriculumSubject.MATH,
      CurriculumSubject.KNOWLEDGE_ENV,
      CurriculumSubject.ARTS,
      CurriculumSubject.PE,
    ),
  ),
  EP_6(
    code = "EP_6",
    stage = EducationStage.PRIMARIA,
    cycle = EducationCycle.EP_CYCLE_3,
    order = 6,
    subjects = listOf(
      CurriculumSubject.EUSKARA,
      CurriculumSubject.CASTELLANO,
      CurriculumSubject.FOREIGN_LANG,
      CurriculumSubject.MATH,
      CurriculumSubject.KNOWLEDGE_ENV,
      CurriculumSubject.ARTS,
      CurriculumSubject.PE,
      CurriculumSubject.CIVIC_ETHICS,
    ),
  ),
  ESO_1(
    code = "ESO_1",
    stage = EducationStage.ESO,
    cycle = EducationCycle.ESO_CYCLE_1,
    order = 7,
    subjects = listOf(
      CurriculumSubject.EUSKARA,
      CurriculumSubject.CASTELLANO,
      CurriculumSubject.FOREIGN_LANG,
      CurriculumSubject.MATH,
      CurriculumSubject.NATURAL_SCIENCES,
      CurriculumSubject.GEO_HISTORY,
      CurriculumSubject.ARTS,
      CurriculumSubject.PE,
      CurriculumSubject.CIVIC_ETHICS,
    ),
  ),
  ESO_2(
    code = "ESO_2",
    stage = EducationStage.ESO,
    cycle = EducationCycle.ESO_CYCLE_1,
    order = 8,
    subjects = listOf(
      CurriculumSubject.EUSKARA,
      CurriculumSubject.CASTELLANO,
      CurriculumSubject.FOREIGN_LANG,
      CurriculumSubject.MATH,
      CurriculumSubject.NATURAL_SCIENCES,
      CurriculumSubject.GEO_HISTORY,
      CurriculumSubject.TECH_DIGITAL,
      CurriculumSubject.ARTS,
      CurriculumSubject.PE,
    ),
  ),
  ESO_3(
    code = "ESO_3",
    stage = EducationStage.ESO,
    cycle = EducationCycle.ESO_CYCLE_2,
    order = 9,
    subjects = listOf(
      CurriculumSubject.EUSKARA,
      CurriculumSubject.CASTELLANO,
      CurriculumSubject.FOREIGN_LANG,
      CurriculumSubject.MATH,
      CurriculumSubject.BIOLOGY_GEOLOGY,
      CurriculumSubject.PHYSICS_CHEMISTRY,
      CurriculumSubject.GEO_HISTORY,
      CurriculumSubject.TECH_DIGITAL,
      CurriculumSubject.ARTS,
      CurriculumSubject.PE,
    ),
  ),
  ESO_4(
    code = "ESO_4",
    stage = EducationStage.ESO,
    cycle = EducationCycle.ESO_CYCLE_2,
    order = 10,
    subjects = listOf(
      CurriculumSubject.EUSKARA,
      CurriculumSubject.CASTELLANO,
      CurriculumSubject.FOREIGN_LANG,
      CurriculumSubject.MATH_AB,
      CurriculumSubject.BIOLOGY_GEOLOGY,
      CurriculumSubject.PHYSICS_CHEMISTRY,
      CurriculumSubject.GEO_HISTORY,
      CurriculumSubject.TECH_DIGITAL,
      CurriculumSubject.ECONOMY_ENTREPRENEUR,
      CurriculumSubject.PERSONAL_CAREER,
      CurriculumSubject.ARTS,
      CurriculumSubject.PE,
    ),
  );

  companion object {
    fun fromCode(code: String): GradeCourse =
      entries.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) } ?: EP_5
  }
}

enum class KeyCompetence(val code: String) {
  CCL("CCL"),
  CP("CP"),
  STEM("STEM"),
  CD("CD"),
  CPSAA("CPSAA"),
  CC("CC"),
  CE("CE"),
  CCEC("CCEC");

  companion object {
    fun fromCode(code: String): KeyCompetence? =
      entries.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }
  }
}

enum class TransversalAxis(val code: String, val emoji: String) {
  SUSTAINABILITY("sustainability", "🌱"),
  COEDUCATION("coeducation", "⚖️"),
  COEXISTENCE("coexistence", "🕊️"),
  WELLBEING("wellbeing", "💚"),
  DIGITAL_ETHICS("digital_ethics", "🛡️"),
  PLURILINGUAL_BASQUE("plurilingual_basque", "🏔️");

  companion object {
    fun fromCode(code: String): TransversalAxis =
      entries.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) } ?: SUSTAINABILITY
  }
}

data class TransversalProject(
  val id: String,
  val classroomId: String,
  val title: String,
  val course: GradeCourse,
  val axis: TransversalAxis,
  val subjects: List<CurriculumSubject>,
  val keyCompetences: List<KeyCompetence>,
  val stageObjectives: List<String>,
  val specificCompetencies: List<String>,
  val evaluationCriteria: List<String>,
  val saberesBasicos: List<String>,
  val drivingQuestion: String,
  val finalProduct: String,
  val sessionsCount: Int,
  val phaseInitial: String,
  val phaseDevelopment: String,
  val phaseFinal: String,
  val duaMeasures: String,
  val miTeamRoles: Map<IntelligenceType, String>,
  val evaluationInstruments: String,
  val createdAt: Long,
  val isActiveForClass: Boolean = false,
)

enum class DuaSupportFlag(val code: String, val emoji: String) {
  EASY_READ("easy_read", "📖"),
  VISUAL_SCAFFOLD("visual_scaffold", "🖼️"),
  FREQUENT_BREAKS("frequent_breaks", "🧘"),
  AUDIO_TTS("audio_tts", "🔊"),
  ENRICHMENT("enrichment", "🚀");

  companion object {
    fun fromCode(code: String): DuaSupportFlag? =
      entries.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }

    fun parseCsv(csv: String): Set<DuaSupportFlag> {
      if (csv.isBlank()) return emptySet()
      return csv.split(",").mapNotNull { fromCode(it) }.toSet()
    }

    fun toCsv(flags: Set<DuaSupportFlag>): String = flags.joinToString(",") { it.code }
  }
}

data class CourseDiagnosticItem(
  val id: String,
  val course: GradeCourse,
  val competence: KeyCompetence,
  val prompt: String,
  val options: List<String>,
  val correctIndex: Int,
)

data class CourseDiagnosticSummary(
  val course: GradeCourse,
  val totalQuestions: Int,
  val correctCount: Int,
  val masteryByCompetence: Map<KeyCompetence, Int>,
) {
  fun encode(): String {
    val compPart = masteryByCompetence.entries.joinToString(",") { "${it.key.code}:${it.value}" }
    return "${course.code}|$correctCount/$totalQuestions|$compPart"
  }

  companion object {
    fun decode(raw: String): CourseDiagnosticSummary? {
      if (raw.isBlank()) return null
      val parts = raw.split("|")
      if (parts.size < 3) return null
      val course = GradeCourse.fromCode(parts[0])
      val counts = parts[1].split("/")
      val correct = counts.getOrNull(0)?.toIntOrNull() ?: 0
      val total = counts.getOrNull(1)?.toIntOrNull() ?: 4
      val map = linkedMapOf<KeyCompetence, Int>()
      parts[2].split(",").forEach { entry ->
        val kv = entry.split(":")
        val kc = kv.getOrNull(0)?.let { KeyCompetence.fromCode(it) }
        val score = kv.getOrNull(1)?.toIntOrNull()
        if (kc != null && score != null) map[kc] = score
      }
      return CourseDiagnosticSummary(course, total, correct, map)
    }
  }
}

data class ProjectEvaluationRecord(
  val id: String,
  val projectId: String,
  val classroomId: String,
  val studentId: String,
  val criteriaLevels: Map<Int, Int>, // criterion index -> level 1..4
  val evidenceNote: String,
  val updatedAt: Long,
) {
  fun averagePercent(): Int {
    if (criteriaLevels.isEmpty()) return 0
    val avg = criteriaLevels.values.average()
    return ((avg / 4.0) * 100.0).toInt().coerceIn(0, 100)
  }

  companion object {
    fun encodeLevels(map: Map<Int, Int>): String =
      map.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value.coerceIn(1, 4)}" }

    fun decodeLevels(csv: String): Map<Int, Int> {
      if (csv.isBlank()) return emptyMap()
      val out = linkedMapOf<Int, Int>()
      csv.split(",").forEach { entry ->
        val kv = entry.split(":")
        val idx = kv.getOrNull(0)?.toIntOrNull()
        val lvl = kv.getOrNull(1)?.toIntOrNull()
        if (idx != null && lvl != null) out[idx] = lvl.coerceIn(1, 4)
      }
      return out
    }
  }
}
