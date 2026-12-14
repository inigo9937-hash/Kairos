package com.example.domain.model

enum class AppLang(val code: String, val label: String) {
  ES("es", "ES"),
  EU("eu", "EU"),
  EN("en", "EN");

  companion object {
    fun fromCode(code: String): AppLang = entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ES
  }
}

enum class SkillId(val code: String, val order: Int, val prerequisite: SkillId?) {
  F1_CONCEPT("F1", 1, null),
  F2_EQUIVALENT("F2", 2, F1_CONCEPT),
  F3_COMPARE("F3", 3, F2_EQUIVALENT),
  F4_ADD_SUB_SAME("F4", 4, F1_CONCEPT),
  F5_PROBLEM_DIFF("F5", 5, F3_COMPARE);

  companion object {
    fun fromCode(code: String): SkillId = entries.firstOrNull { it.code == code } ?: F1_CONCEPT
  }
}

enum class PresentationFormat(val code: String) {
  VISUAL("visual"),
  STORY("story"),
  EASY_READ("easy_read");

  companion object {
    fun fromCode(code: String): PresentationFormat = entries.firstOrNull { it.code == code } ?: VISUAL
  }
}

enum class MoodState(val code: String, val emoji: String) {
  GREAT("great", "😄"),
  GOOD("good", "🙂"),
  TIRED("tired", "😴"),
  FRUSTRATED("frustrated", "😣");

  companion object {
    fun fromCode(code: String): MoodState = entries.firstOrNull { it.code == code } ?: GOOD
  }
}

enum class InterestTopic(val code: String, val emoji: String) {
  SPORTS("sports", "⚽"),
  COOKING("cooking", "🍕"),
  MUSIC("music", "🎵"),
  SPACE("space", "🚀"),
  ANIMALS("animals", "🐾"),
  GAMING("gaming", "🎮");

  companion object {
    fun fromCode(code: String): InterestTopic = entries.firstOrNull { it.code == code } ?: COOKING
  }
}

enum class Pictogram(val code: String, val emoji: String) {
  DOG("dog", "🐶"),
  CAT("cat", "🐱"),
  FROG("frog", "🐸"),
  FOX("fox", "🦊"),
  PANDA("panda", "🐼"),
  STAR("star", "🌟"),
  ROCKET("rocket", "🚀"),
  BALL("ball", "⚽");

  companion object {
    fun fromCode(code: String): Pictogram? = entries.firstOrNull { it.code == code }
    val defaultPinCodes: List<String> = listOf(DOG.code, CAT.code, FROG.code)
  }
}

enum class BadgeId(val code: String, val emoji: String) {
  FIRST_STEP("first_step", "🌱"),
  PERSISTENT("persistent", "💪"),
  HINT_EXPLORER("hint_explorer", "🧭"),
  TEAM_PLAYER("team_player", "🤝"),
  FRACTION_BUILDER("fraction_builder", "🧩"),
  WELLBEING_CHAMP("wellbeing_champ", "☀️");

  companion object {
    fun fromCode(code: String): BadgeId? = entries.firstOrNull { it.code == code }
  }
}

enum class ErrorPattern(val code: String) {
  NONE("none"),
  ADDED_DENOMINATORS("added_denominators"),
  INVERTED_PARTS("inverted_parts"),
  LARGER_DENOM_BIGGER("larger_denom_bigger"),
  EQUIVALENCE_MISMATCH("equivalence_mismatch"),
  ARITHMETIC_SLIP("arithmetic_slip");

  companion object {
    fun fromCode(code: String): ErrorPattern = entries.firstOrNull { it.code == code } ?: ARITHMETIC_SLIP
  }
}

enum class DuaLevel(val code: String) {
  SUPPORT("support"),
  BASE("base"),
  CHALLENGE("challenge"),
}

enum class TextSizeLevel(val code: String, val scale: Float) {
  NORMAL("normal", 1.0f),
  LARGE("large", 1.15f),
  EXTRA_LARGE("xl", 1.3f);

  companion object {
    fun fromCode(code: String): TextSizeLevel = entries.firstOrNull { it.code == code } ?: NORMAL
  }
}

data class AccessibilitySettings(
  val textSize: TextSizeLevel = TextSizeLevel.NORMAL,
  val highContrast: Boolean = false,
  val dyslexiaMode: Boolean = false,
  val reduceMotion: Boolean = false,
)

enum class VisualKind {
  PIE,
  BAR,
  COMPARE_BARS,
  ADD_BARS,
}

data class VisualSpec(
  val kind: VisualKind,
  val numA: Int,
  val denA: Int,
  val numB: Int = 0,
  val denB: Int = 1,
)

data class AnswerOption(
  val id: String,
  val label: String,
  val errorPattern: ErrorPattern = ErrorPattern.NONE,
)

enum class IntelligenceType(
  val code: String,
  val emoji: String,
  val suggestedFormat: PresentationFormat,
) {
  LOGICAL_MATHEMATICAL("logical", "🧮", PresentationFormat.EASY_READ),
  VISUAL_SPATIAL("visual", "🎨", PresentationFormat.VISUAL),
  LINGUISTIC("linguistic", "📖", PresentationFormat.STORY),
  BODILY_KINESTHETIC("kinesthetic", "🤸", PresentationFormat.VISUAL),
  MUSICAL("musical", "🎵", PresentationFormat.STORY),
  INTERPERSONAL("interpersonal", "🤝", PresentationFormat.STORY),
  INTRAPERSONAL("intrapersonal", "🧭", PresentationFormat.EASY_READ),
  NATURALIST("naturalist", "🌿", PresentationFormat.VISUAL);

  companion object {
    fun fromCode(code: String): IntelligenceType? =
      entries.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }
  }
}

data class IntelligenceProfile(
  val scores: Map<IntelligenceType, Int> = IntelligenceType.entries.associateWith { 50 },
) {
  fun scoreOf(type: IntelligenceType): Int = (scores[type] ?: 50).coerceIn(10, 100)

  val dominant: IntelligenceType
    get() = IntelligenceType.entries.maxByOrNull { scoreOf(it) } ?: IntelligenceType.VISUAL_SPATIAL

  fun topStrengths(count: Int = 2): List<IntelligenceType> =
    IntelligenceType.entries.sortedByDescending { scoreOf(it) }.take(count)

  fun growthTargets(count: Int = 2): List<IntelligenceType> =
    IntelligenceType.entries.sortedBy { scoreOf(it) }.take(count)

  val bridgeFormat: PresentationFormat
    get() = dominant.suggestedFormat

  fun toCsv(): String = IntelligenceType.entries.joinToString(",") { "${it.code}:${scoreOf(it)}" }

  companion object {
    fun defaultBaseline(): IntelligenceProfile =
      IntelligenceProfile(IntelligenceType.entries.associateWith { 50 })

    fun fromCsv(csv: String): IntelligenceProfile {
      if (csv.isBlank()) return defaultBaseline()
      val parsed = mutableMapOf<IntelligenceType, Int>()
      csv.split(",").forEach { entry ->
        val parts = entry.split(":")
        if (parts.size == 2) {
          val type = IntelligenceType.fromCode(parts[0])
          val value = parts[1].trim().toIntOrNull()
          if (type != null && value != null) {
            parsed[type] = value.coerceIn(10, 100)
          }
        }
      }
      if (parsed.isEmpty()) return defaultBaseline()
      val filled = IntelligenceType.entries.associateWith { parsed[it] ?: 50 }
      return IntelligenceProfile(filled)
    }
  }
}

data class BridgeStrategy(
  val anchor: IntelligenceType,
  val target: IntelligenceType,
  val bridgeFormat: PresentationFormat,
)

data class ComplementaryMember(
  val studentId: String,
  val studentCode: String,
  val avatar: String,
  val dominantIntelligence: IntelligenceType,
  val secondaryIntelligence: IntelligenceType,
  val avgMastery: Double,
)

data class ComplementaryGroup(
  val groupNumber: Int,
  val members: List<ComplementaryMember>,
  val coveredIntelligences: List<IntelligenceType>,
  val focusSkill: SkillId,
  val feedbackPrompt: String,
)

data class FractionExercise(
  val id: String,
  val skillId: SkillId,
  val format: PresentationFormat,
  val lang: AppLang,
  val interest: InterestTopic,
  val prompt: String,
  val easyReadBullets: List<String>,
  val visual: VisualSpec,
  val options: List<AnswerOption>,
  val correctOptionId: String,
  val hints: List<String>, // 3 gradual levels
  val isScaffolding: Boolean = false,
  val isSpacedReview: Boolean = false,
  val bridgeStrategy: BridgeStrategy? = null,
)

enum class AdaptationReason {
  CALIBRATION,
  NEXT_FRONTIER,
  SCAFFOLDING_PREREQUISITE,
  SPACED_REVIEW,
  FATIGUE_ACTIVE_BREAK,
  CONSOLIDATION,
}

data class AdaptiveDecision(
  val targetSkill: SkillId,
  val format: PresentationFormat,
  val reason: AdaptationReason,
  val recommendBreak: Boolean = false,
  val bridgeStrategy: BridgeStrategy? = null,
)

data class StudentMasterySnapshot(
  val skillId: SkillId,
  val pMastery: Double,
  val attempts: Int,
  val correctCount: Int,
  val lastPracticedAt: Long,
  val nextReviewAt: Long,
)

enum class AlertSeverity {
  HIGH,
  MEDIUM,
}

enum class AlertType {
  BLOCKED,
  FATIGUE,
  FRUSTRATION,
}

data class StudentAlert(
  val studentId: String,
  val studentCode: String,
  val type: AlertType,
  val severity: AlertSeverity,
  val skillId: SkillId?,
  val timestamp: Long,
)

data class SuggestedGroup(
  val level: DuaLevel,
  val studentCodes: List<String>,
  val focusSkill: SkillId,
  val activityPrompt: String,
)

data class ErrorPatternCount(
  val pattern: ErrorPattern,
  val count: Int,
)

data class DuaWorksheetItem(
  val number: Int,
  val prompt: String,
  val visual: VisualSpec,
  val scaffoldNote: String,
)

data class DuaWorksheet(
  val classroomCode: String,
  val level: DuaLevel,
  val skillId: SkillId,
  val lang: AppLang,
  val title: String,
  val instructions: String,
  val items: List<DuaWorksheetItem>,
  val generatedAt: Long,
  val targetIntelligence: IntelligenceType? = null,
)

data class FamilySummary(
  val studentCode: String,
  val avatar: String,
  val classroomName: String,
  val practiceMinutesWeek: Int,
  val effortPoints: Int,
  val badges: List<BadgeId>,
  val focusSkill: SkillId,
  val mood: MoodState,
  val interests: List<InterestTopic>,
  val homeIdeas: List<String>,
  val expiresAt: Long,
  val isRevoked: Boolean,
  val intelligenceProfile: IntelligenceProfile = IntelligenceProfile.defaultBaseline(),
  val teacherAdaptationNote: String = "",
)
