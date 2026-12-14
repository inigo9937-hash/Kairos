package com.example.domain.engine

import com.example.domain.i18n.ExerciseContentStrings
import com.example.domain.i18n.KairosStrings
import com.example.domain.model.AnswerOption
import com.example.domain.model.AppLang
import com.example.domain.model.BridgeStrategy
import com.example.domain.model.DuaLevel
import com.example.domain.model.DuaWorksheet
import com.example.domain.model.DuaWorksheetItem
import com.example.domain.model.ErrorPattern
import com.example.domain.model.FractionExercise
import com.example.domain.model.IntelligenceType
import com.example.domain.model.InterestTopic
import com.example.domain.model.PresentationFormat
import com.example.domain.model.SkillId
import com.example.domain.model.VisualKind
import com.example.domain.model.VisualSpec
import java.util.UUID
import kotlin.random.Random

object FractionGenerator {

  fun generate(
    skillId: SkillId,
    format: PresentationFormat,
    lang: AppLang,
    interest: InterestTopic,
    isScaffolding: Boolean = false,
    isSpacedReview: Boolean = false,
    seed: Int = Random.nextInt(1, 100_000),
    bridgeStrategy: BridgeStrategy? = null,
  ): FractionExercise {
    val rng = Random(seed)
    val baseExercise = when (skillId) {
      SkillId.F1_CONCEPT -> buildConcept(format, lang, interest, rng, isScaffolding, isSpacedReview)
      SkillId.F2_EQUIVALENT -> buildEquivalent(format, lang, interest, rng, isScaffolding, isSpacedReview)
      SkillId.F3_COMPARE -> buildCompare(format, lang, interest, rng, isScaffolding, isSpacedReview)
      SkillId.F4_ADD_SUB_SAME -> buildAddSubSame(format, lang, interest, rng, isScaffolding, isSpacedReview)
      SkillId.F5_PROBLEM_DIFF -> buildDiffProblem(format, lang, interest, rng, isScaffolding, isSpacedReview)
    }
    val exercise = baseExercise.copy(bridgeStrategy = bridgeStrategy)
    require(passesGuardrails(exercise)) { "Generated exercise failed guardrails" }
    return exercise
  }

  fun passesGuardrails(ex: FractionExercise): Boolean {
    if (ex.visual.denA <= 0 || ex.visual.denB <= 0) return false
    if (ex.visual.numA < 0 || ex.visual.numB < 0) return false
    if (ex.prompt.isBlank() || ex.options.size < 3 || ex.hints.size != 3) return false
    if (ex.options.none { it.id == ex.correctOptionId }) return false
    val distinctLabels = ex.options.map { it.label }.toSet()
    return distinctLabels.size == ex.options.size
  }

  private fun buildConcept(
    format: PresentationFormat,
    lang: AppLang,
    interest: InterestTopic,
    rng: Random,
    isScaffolding: Boolean,
    isSpacedReview: Boolean,
  ): FractionExercise {
    val pairs = listOf(1 to 2, 2 to 3, 3 to 4, 2 to 5, 3 to 6, 5 to 8, 3 to 5, 4 to 6)
    val (n, d) = pairs[rng.nextInt(pairs.size)]
    val correct = "$n/$d"
    val inverted = "$d/$n"
    val offOne = "${if (n < d) n + 1 else n - 1}/$d"
    val complement = "${(d - n).coerceAtLeast(1)}/$d"
    val alt = "$n/${d + 1}"

    val rawOptions = linkedMapOf(
      correct to ErrorPattern.NONE,
      inverted to ErrorPattern.INVERTED_PARTS,
      (if (complement != correct) complement else offOne) to ErrorPattern.ARITHMETIC_SLIP,
      alt to ErrorPattern.ARITHMETIC_SLIP,
    ).entries.take(4).mapIndexed { idx, entry ->
      AnswerOption(id = "opt_$idx", label = entry.key, errorPattern = entry.value)
    }.shuffled(rng)

    val correctId = rawOptions.first { it.label == correct }.id
    val noun = storyObject(interest, lang)
    val prompt = when (lang) {
      AppLang.ES -> when (format) {
        PresentationFormat.VISUAL -> "Observa el dibujo: ¿qué fracción del total está coloreada?"
        PresentationFormat.STORY -> "En $noun hay $d partes iguales y ya has usado $n. ¿Qué fracción representa lo usado?"
        PresentationFormat.EASY_READ -> "Cuenta las partes coloreadas ($n) y el total de partes iguales ($d). ¿Qué fracción es?"
      }
      AppLang.EU -> when (format) {
        PresentationFormat.VISUAL -> "Begira irudiari: guztizkoaren zer zatiki dago koloreztatuta?"
        PresentationFormat.STORY -> "$noun $d zati berdinetan banatu da eta $n erabili dira. Zer zatiki da?"
        PresentationFormat.EASY_READ -> "Zenbatu koloreztatutako zatiak ($n) eta zati guztiak ($d). Zer zatiki da?"
      }
      AppLang.EN -> when (format) {
        PresentationFormat.VISUAL -> "Look at the diagram: what fraction of the whole is shaded?"
        PresentationFormat.STORY -> "In $noun, there are $d equal parts and $n are used. Which fraction shows the used parts?"
        PresentationFormat.EASY_READ -> "Count the shaded parts ($n) and the total equal parts ($d). Which fraction matches?"
      }
    }

    val bullets = when (lang) {
      AppLang.ES -> listOf("Total de partes iguales: $d (abajo)", "Partes coloreadas: $n (arriba)", "Escribe: arriba / abajo")
      AppLang.EU -> listOf("Zati berdinak guztira: $d (behean)", "Koloreztatutakoak: $n (goian)", "Idatzi: goian / behean")
      AppLang.EN -> listOf("Total equal parts: $d (bottom)", "Shaded parts: $n (top)", "Write: top / bottom")
    }

    val hints = when (lang) {
      AppLang.ES -> listOf(
        "El número de abajo (denominador) cuenta TODAS las partes iguales de la figura.",
        "Hay $d partes iguales en total y $n están coloreadas.",
        "Pon $n arriba y $d abajo: $n/$d.",
      )
      AppLang.EU -> listOf(
        "Beheko zenbakiak (izendatzailea) irudiko zati berdin GUZTIAK zenbatzen ditu.",
        "Guztira $d zati berdin daude eta $n koloreztatuta daude.",
        "Jarri $n goian eta $d behean: $n/$d.",
      )
      AppLang.EN -> listOf(
        "The bottom number (denominator) counts ALL equal parts in the shape.",
        "There are $d equal parts in total and $n are shaded.",
        "Place $n on top and $d on bottom: $n/$d.",
      )
    }

    return FractionExercise(
      id = UUID.randomUUID().toString(),
      skillId = SkillId.F1_CONCEPT,
      format = format,
      lang = lang,
      interest = interest,
      prompt = prompt,
      easyReadBullets = bullets,
      visual = VisualSpec(kind = if (rng.nextBoolean()) VisualKind.PIE else VisualKind.BAR, numA = n, denA = d),
      options = rawOptions,
      correctOptionId = correctId,
      hints = hints,
      isScaffolding = isScaffolding,
      isSpacedReview = isSpacedReview,
    )
  }

  private fun buildEquivalent(
    format: PresentationFormat,
    lang: AppLang,
    interest: InterestTopic,
    rng: Random,
    isScaffolding: Boolean,
    isSpacedReview: Boolean,
  ): FractionExercise {
    val basePairs = listOf(1 to 2, 1 to 3, 2 to 3, 1 to 4, 3 to 4, 2 to 5)
    val (n, d) = basePairs[rng.nextInt(basePairs.size)]
    val mult = listOf(2, 3)[rng.nextInt(2)]
    val eqN = n * mult
    val eqD = d * mult
    val correct = "$eqN/$eqD"
    val wrongSameNum = "$n/$eqD"
    val wrongAdd = "${n + mult}/${d + mult}"
    val wrongSwap = "$eqD/$eqN"

    val rawOptions = linkedMapOf(
      correct to ErrorPattern.NONE,
      wrongSameNum to ErrorPattern.EQUIVALENCE_MISMATCH,
      wrongAdd to ErrorPattern.EQUIVALENCE_MISMATCH,
      wrongSwap to ErrorPattern.INVERTED_PARTS,
    ).entries.take(4).mapIndexed { idx, e ->
      AnswerOption(id = "opt_$idx", label = e.key, errorPattern = e.value)
    }.shuffled(rng)
    val correctId = rawOptions.first { it.label == correct }.id

    val noun = storyObject(interest, lang)
    val prompt = when (lang) {
      AppLang.ES -> when (format) {
        PresentationFormat.VISUAL -> "¿Qué fracción representa exactamente la misma cantidad que $n/$d?"
        PresentationFormat.STORY -> "En $noun completaste $n/$d del reto. Si partimos el total en $eqD partes iguales, ¿qué fracción equivale?"
        PresentationFormat.EASY_READ -> "Busca la fracción igual a $n/$d multiplicando arriba y abajo por $mult."
      }
      AppLang.EU -> when (format) {
        PresentationFormat.VISUAL -> "Zein zatikik adierazten du $n/$d kopuru bera?"
        PresentationFormat.STORY -> "$noun erronkan $n/$d osatu duzu. Guztira $eqD zati berdinetan banatuz gero, zer zatiki da baliokidea?"
        PresentationFormat.EASY_READ -> "Aurkitu $n/$d zatikiaren baliokidea goian eta behean $mult zenbakiaz biderkatuz."
      }
      AppLang.EN -> when (format) {
        PresentationFormat.VISUAL -> "Which fraction shows the exact same amount as $n/$d?"
        PresentationFormat.STORY -> "In $noun, you finished $n/$d of the goal. If split into $eqD equal parts, which fraction is equivalent?"
        PresentationFormat.EASY_READ -> "Find the fraction equal to $n/$d by multiplying top and bottom by $mult."
      }
    }

    val bullets = when (lang) {
      AppLang.ES -> listOf("Fracción inicial: $n/$d", "Multiplica arriba y abajo por $mult", "Compara las barras visuales")
      AppLang.EU -> listOf("Hasierako zatikia: $n/$d", "Biderkatu goian eta behean ${mult}ekin", "Alderatu barra bisualak")
      AppLang.EN -> listOf("Starting fraction: $n/$d", "Multiply top and bottom by $mult", "Check the matching bars")
    }

    val hints = when (lang) {
      AppLang.ES -> listOf(
        "Dos fracciones son equivalentes si cubren el mismo tamaño en la barra.",
        "Multiplica el numerador ($n) y el denominador ($d) por el mismo número ($mult).",
        "$n × $mult = $eqN y $d × $mult = $eqD → $eqN/$eqD.",
      )
      AppLang.EU -> listOf(
        "Bi zatiki baliokideak dira barran tamaina bera betetzen badute.",
        "Biderkatu zenbakitzailea ($n) eta izendatzailea ($d) zenbaki berarekin ($mult).",
        "$n × $mult = $eqN eta $d × $mult = $eqD → $eqN/$eqD.",
      )
      AppLang.EN -> listOf(
        "Equivalent fractions cover the exact same length on the bar.",
        "Multiply both numerator ($n) and denominator ($d) by $mult.",
        "$n × $mult = $eqN and $d × $mult = $eqD → $eqN/$eqD.",
      )
    }

    return FractionExercise(
      id = UUID.randomUUID().toString(),
      skillId = SkillId.F2_EQUIVALENT,
      format = format,
      lang = lang,
      interest = interest,
      prompt = prompt,
      easyReadBullets = bullets,
      visual = VisualSpec(kind = VisualKind.COMPARE_BARS, numA = n, denA = d, numB = eqN, denB = eqD),
      options = rawOptions,
      correctOptionId = correctId,
      hints = hints,
      isScaffolding = isScaffolding,
      isSpacedReview = isSpacedReview,
    )
  }

  private fun buildCompare(
    format: PresentationFormat,
    lang: AppLang,
    interest: InterestTopic,
    rng: Random,
    isScaffolding: Boolean,
    isSpacedReview: Boolean,
  ): FractionExercise {
    val comparisons = listOf(
      Triple(1 to 3, 1 to 5, ErrorPattern.LARGER_DENOM_BIGGER),
      Triple(1 to 2, 1 to 4, ErrorPattern.LARGER_DENOM_BIGGER),
      Triple(2 to 3, 2 to 5, ErrorPattern.LARGER_DENOM_BIGGER),
      Triple(3 to 4, 2 to 3, ErrorPattern.ARITHMETIC_SLIP),
      Triple(3 to 5, 1 to 2, ErrorPattern.LARGER_DENOM_BIGGER),
    )
    val (bigger, smaller, trapPattern) = comparisons[rng.nextInt(comparisons.size)]
    val aStr = "${bigger.first}/${bigger.second}"
    val bStr = "${smaller.first}/${smaller.second}"

    val equalOpt = when (lang) {
      AppLang.ES -> "Son iguales"
      AppLang.EU -> "Berdinak dira"
      AppLang.EN -> "They are equal"
    }
    val cantTellOpt = when (lang) {
      AppLang.ES -> "No se puede saber"
      AppLang.EU -> "Ezin da jakin"
      AppLang.EN -> "Cannot tell"
    }

    val rawOptions = listOf(
      AnswerOption("opt_0", aStr, ErrorPattern.NONE),
      AnswerOption("opt_1", bStr, trapPattern),
      AnswerOption("opt_2", equalOpt, ErrorPattern.EQUIVALENCE_MISMATCH),
      AnswerOption("opt_3", cantTellOpt, ErrorPattern.ARITHMETIC_SLIP),
    ).shuffled(rng)
    val correctId = rawOptions.first { it.label == aStr }.id

    val noun = storyObject(interest, lang)
    val prompt = when (lang) {
      AppLang.ES -> when (format) {
        PresentationFormat.VISUAL -> "Compara las dos barras: ¿qué fracción es MAYOR, $aStr o $bStr?"
        PresentationFormat.STORY -> "En $noun, Alex tiene $aStr y Nora tiene $bStr. ¿Quién tiene una parte MAYOR?"
        PresentationFormat.EASY_READ -> "Mira cuál de las dos barras llega más lejos: ¿$aStr o $bStr?"
      }
      AppLang.EU -> when (format) {
        PresentationFormat.VISUAL -> "Alderatu bi barrak: zein zatiki da HANDIAGOA, $aStr ala $bStr?"
        PresentationFormat.STORY -> "$noun jardueran, Alexek $aStr du eta Norak $bStr. Nork du zati HANDIAGOA?"
        PresentationFormat.EASY_READ -> "Begira zein barra iristen den urrunago: $aStr ala $bStr?"
      }
      AppLang.EN -> when (format) {
        PresentationFormat.VISUAL -> "Compare both bars: which fraction is GREATER, $aStr or $bStr?"
        PresentationFormat.STORY -> "In $noun, Alex has $aStr and Nora has $bStr. Who has the GREATER share?"
        PresentationFormat.EASY_READ -> "See which bar reaches further: $aStr or $bStr?"
      }
    }

    val bullets = when (lang) {
      AppLang.ES -> listOf("Primera fracción: $aStr", "Segunda fracción: $bStr", "Cuanto menor el denominador, más grande es cada trozo")
      AppLang.EU -> listOf("Lehen zatikia: $aStr", "Bigarren zatikia: $bStr", "Izendatzailea txikiagoa bada, zati bakoitza handiagoa da")
      AppLang.EN -> listOf("First fraction: $aStr", "Second fraction: $bStr", "Smaller denominator = larger slices")
    }

    val hints = when (lang) {
      AppLang.ES -> listOf(
        "Compara el tamaño de cada barra coloreada en la pantalla.",
        "Si partes algo en ${bigger.second} trozos, cada trozo es más grande que si lo partes en ${smaller.second}.",
        "La barra de $aStr ocupa más espacio, así que $aStr es mayor.",
      )
      AppLang.EU -> listOf(
        "Alderatu pantailako bi barra koloreztatuen luzera.",
        "Zerbait ${bigger.second} zatitan banatzen baduzu, zatiak ${smaller.second} zatitan baino handiagoak dira.",
        "$aStr barra luzeagoa da; beraz, $aStr handiagoa da.",
      )
      AppLang.EN -> listOf(
        "Compare the shaded length of both bars on screen.",
        "Cutting into ${bigger.second} pieces makes bigger slices than cutting into ${smaller.second}.",
        "The $aStr bar is longer, so $aStr is greater.",
      )
    }

    return FractionExercise(
      id = UUID.randomUUID().toString(),
      skillId = SkillId.F3_COMPARE,
      format = format,
      lang = lang,
      interest = interest,
      prompt = prompt,
      easyReadBullets = bullets,
      visual = VisualSpec(
        kind = VisualKind.COMPARE_BARS,
        numA = bigger.first,
        denA = bigger.second,
        numB = smaller.first,
        denB = smaller.second,
      ),
      options = rawOptions,
      correctOptionId = correctId,
      hints = hints,
      isScaffolding = isScaffolding,
      isSpacedReview = isSpacedReview,
    )
  }

  private fun buildAddSubSame(
    format: PresentationFormat,
    lang: AppLang,
    interest: InterestTopic,
    rng: Random,
    isScaffolding: Boolean,
    isSpacedReview: Boolean,
  ): FractionExercise {
    val den = listOf(4, 5, 6, 8)[rng.nextInt(4)]
    val a = rng.nextInt(1, den - 1)
    val b = rng.nextInt(1, den - a + 1)
    val sum = a + b
    val correct = "$sum/$den"
    val addedDenom = "$sum/${den * 2}"
    val offNum = "${(sum - 1).coerceAtLeast(1)}/$den"
    val multDen = "$sum/${den + 2}"

    val rawOptions = linkedMapOf(
      correct to ErrorPattern.NONE,
      addedDenom to ErrorPattern.ADDED_DENOMINATORS,
      (if (offNum != correct) offNum else "${sum + 1}/$den") to ErrorPattern.ARITHMETIC_SLIP,
      multDen to ErrorPattern.ADDED_DENOMINATORS,
    ).entries.take(4).mapIndexed { idx, e ->
      AnswerOption(id = "opt_$idx", label = e.key, errorPattern = e.value)
    }.shuffled(rng)
    val correctId = rawOptions.first { it.label == correct }.id

    val noun = storyObject(interest, lang)
    val prompt = when (lang) {
      AppLang.ES -> when (format) {
        PresentationFormat.VISUAL -> "Calcula la suma mirando la barra: $a/$den + $b/$den = ?"
        PresentationFormat.STORY -> "En $noun avanzaste $a/$den por la mañana y $b/$den por la tarde. ¿Cuánto llevas en total?"
        PresentationFormat.EASY_READ -> "Suma $a/$den + $b/$den. El número de abajo ($den) NO cambia."
      }
      AppLang.EU -> when (format) {
        PresentationFormat.VISUAL -> "Kalkulatu batuketa barrari begira: $a/$den + $b/$den = ?"
        PresentationFormat.STORY -> "$noun jardueran goizean $a/$den egin duzu eta arratsaldean $b/$den. Zenbat duzu guztira?"
        PresentationFormat.EASY_READ -> "Batu $a/$den + $b/$den. Beheko zenbakia ($den) EZ da aldatzen."
      }
      AppLang.EN -> when (format) {
        PresentationFormat.VISUAL -> "Use the bar to add: $a/$den + $b/$den = ?"
        PresentationFormat.STORY -> "In $noun, you completed $a/$den in the morning and $b/$den in the afternoon. What is the total?"
        PresentationFormat.EASY_READ -> "Add $a/$den + $b/$den. Keep the bottom number ($den) the same."
      }
    }

    val bullets = when (lang) {
      AppLang.ES -> listOf("Primer sumando: $a/$den", "Segundo sumando: $b/$den", "Suma arriba ($a + $b) y mantén el $den abajo")
      AppLang.EU -> listOf("Lehen batugaia: $a/$den", "Bigarren batugaia: $b/$den", "Batu goian ($a + $b) eta mantendu $den behean")
      AppLang.EN -> listOf("First part: $a/$den", "Second part: $b/$den", "Add tops ($a + $b), keep $den on bottom")
    }

    val hints = when (lang) {
      AppLang.ES -> listOf(
        "Todas las partes tienen el mismo tamaño ($den), así que el denominador se mantiene.",
        "Suma solo las partes coloreadas de arriba: $a + $b.",
        "$a + $b = $sum, con el mismo denominador $den → $sum/$den.",
      )
      AppLang.EU -> listOf(
        "Zati guztiek tamaina bera dute ($den); beraz, izendatzailea berdin mantentzen da.",
        "Batu goiko zatiak bakarrik: $a + $b.",
        "$a + $b = $sum, izendatzaile berarekin ($den) → $sum/$den.",
      )
      AppLang.EN -> listOf(
        "All pieces are the same size ($den), so the denominator stays unchanged.",
        "Add only the top numbers: $a + $b.",
        "$a + $b = $sum over the same denominator $den → $sum/$den.",
      )
    }

    return FractionExercise(
      id = UUID.randomUUID().toString(),
      skillId = SkillId.F4_ADD_SUB_SAME,
      format = format,
      lang = lang,
      interest = interest,
      prompt = prompt,
      easyReadBullets = bullets,
      visual = VisualSpec(kind = VisualKind.ADD_BARS, numA = a, denA = den, numB = b, denB = den),
      options = rawOptions,
      correctOptionId = correctId,
      hints = hints,
      isScaffolding = isScaffolding,
      isSpacedReview = isSpacedReview,
    )
  }

  private fun buildDiffProblem(
    format: PresentationFormat,
    lang: AppLang,
    interest: InterestTopic,
    rng: Random,
    isScaffolding: Boolean,
    isSpacedReview: Boolean,
  ): FractionExercise {
    data class Case(val aN: Int, val aD: Int, val bN: Int, val bD: Int, val sumN: Int, val sumD: Int)
    val cases = listOf(
      Case(1, 2, 1, 4, 3, 4),
      Case(1, 3, 1, 6, 3, 6),
      Case(1, 2, 1, 6, 4, 6),
      Case(1, 4, 3, 8, 5, 8),
    )
    val c = cases[rng.nextInt(cases.size)]
    val correct = "${c.sumN}/${c.sumD}"
    val naiveAdd = "${c.aN + c.bN}/${c.aD + c.bD}"
    val wrongNum = "${(c.sumN - 1).coerceAtLeast(1)}/${c.sumD}"
    val wrongDen = "${c.aN + c.bN}/${c.sumD}"

    val rawOptions = linkedMapOf(
      correct to ErrorPattern.NONE,
      naiveAdd to ErrorPattern.ADDED_DENOMINATORS,
      wrongDen to ErrorPattern.EQUIVALENCE_MISMATCH,
      (if (wrongNum != correct) wrongNum else "${c.sumN + 1}/${c.sumD}") to ErrorPattern.ARITHMETIC_SLIP,
    ).entries.take(4).mapIndexed { idx, e ->
      AnswerOption(id = "opt_$idx", label = e.key, errorPattern = e.value)
    }.shuffled(rng)
    val correctId = rawOptions.first { it.label == correct }.id

    val noun = storyObject(interest, lang)
    val eqA = "${c.aN * (c.sumD / c.aD)}/${c.sumD}"
    val prompt = when (lang) {
      AppLang.ES -> "En $noun usas ${c.aN}/${c.aD} primero y luego ${c.bN}/${c.bD}. Pasa ${c.aN}/${c.aD} a denominador ${c.sumD} y súmalos."
      AppLang.EU -> "$noun jardueran lehenik ${c.aN}/${c.aD} eta gero ${c.bN}/${c.bD} erabiltzen dituzu. Bihurtu ${c.aN}/${c.aD} izendatzaile berera (${c.sumD}) eta batu."
      AppLang.EN -> "In $noun, you use ${c.aN}/${c.aD} first and then ${c.bN}/${c.bD}. Convert ${c.aN}/${c.aD} to denominator ${c.sumD} and add them."
    }

    val bullets = when (lang) {
      AppLang.ES -> listOf("Convierte ${c.aN}/${c.aD} en $eqA", "Suma $eqA + ${c.bN}/${c.bD}", "Mantén el denominador ${c.sumD}")
      AppLang.EU -> listOf("Bihurtu ${c.aN}/${c.aD} honetara: $eqA", "Batu $eqA + ${c.bN}/${c.bD}", "Mantendu ${c.sumD} izendatzailea")
      AppLang.EN -> listOf("Rewrite ${c.aN}/${c.aD} as $eqA", "Add $eqA + ${c.bN}/${c.bD}", "Keep denominator ${c.sumD}")
    }

    val hints = when (lang) {
      AppLang.ES -> listOf(
        "No sumes denominadores distintos directamente: busca una fracción equivalente con denominador ${c.sumD}.",
        "${c.aN}/${c.aD} equivale a $eqA.",
        "Ahora suma $eqA + ${c.bN}/${c.bD} = $correct.",
      )
      AppLang.EU -> listOf(
        "Ez batu izendatzaile desberdinak zuzenean: bilatu ${c.sumD} izendatzailedun zatiki baliokidea.",
        "${c.aN}/${c.aD} eta $eqA baliokideak dira.",
        "Orain batu $eqA + ${c.bN}/${c.bD} = $correct.",
      )
      AppLang.EN -> listOf(
        "Do not add different denominators directly—find an equivalent fraction with denominator ${c.sumD}.",
        "${c.aN}/${c.aD} equals $eqA.",
        "Now add $eqA + ${c.bN}/${c.bD} = $correct.",
      )
    }

    return FractionExercise(
      id = UUID.randomUUID().toString(),
      skillId = SkillId.F5_PROBLEM_DIFF,
      format = format,
      lang = lang,
      interest = interest,
      prompt = prompt,
      easyReadBullets = bullets,
      visual = VisualSpec(kind = VisualKind.COMPARE_BARS, numA = c.aN, denA = c.aD, numB = c.bN, denB = c.bD),
      options = rawOptions,
      correctOptionId = correctId,
      hints = hints,
      isScaffolding = isScaffolding,
      isSpacedReview = isSpacedReview,
    )
  }

  fun generateDuaWorksheet(
    classroomCode: String,
    level: DuaLevel,
    skillId: SkillId,
    lang: AppLang,
    targetIntelligence: IntelligenceType? = null,
  ): DuaWorksheet {
    val skillTitle = KairosStrings.skillName(skillId, lang)
    val levelTitle = KairosStrings.duaLevelName(level, lang)
    val format = targetIntelligence?.suggestedFormat ?: when (level) {
      DuaLevel.SUPPORT -> PresentationFormat.EASY_READ
      DuaLevel.BASE -> PresentationFormat.VISUAL
      DuaLevel.CHALLENGE -> PresentationFormat.STORY
    }
    val baseScaffoldNote = when (lang) {
      AppLang.ES -> when (level) {
        DuaLevel.SUPPORT -> "Apoyo DUA: usa colores o tiras recortables antes de responder."
        DuaLevel.BASE -> "Pauta: comprueba tu resultado con un dibujo de barra."
        DuaLevel.CHALLENGE -> "Profundización: explica con tus palabras por qué funciona."
      }
      AppLang.EU -> when (level) {
        DuaLevel.SUPPORT -> "IUD laguntza: erabili koloreak edo paperezko zerrendak erantzun aurretik."
        DuaLevel.BASE -> "Gida: egiaztatu emaitza barra-irudi batekin."
        DuaLevel.CHALLENGE -> "Sakontzea: azaldu zure hitzekin zergatik funtzionatzen duen."
      }
      AppLang.EN -> when (level) {
        DuaLevel.SUPPORT -> "UDL support: shade the diagram or use fraction strips first."
        DuaLevel.BASE -> "Guide: verify your answer with a quick bar sketch."
        DuaLevel.CHALLENGE -> "Extension: explain in your own words why your rule works."
      }
    }
    val scaffoldNote = if (targetIntelligence != null) {
      ExerciseContentStrings.intelligenceWorksheetNote(targetIntelligence, lang)
    } else {
      baseScaffoldNote
    }

    val miTag = targetIntelligence?.let { " · ${it.emoji} ${KairosStrings.intelligenceName(it, lang)}" } ?: ""
    val instructions = when (lang) {
      AppLang.ES -> "Ficha multinivel DUA · Aula $classroomCode$miTag · Responde apoyándote en tu estilo más fuerte."
      AppLang.EU -> "IUD fitxa mailakatua · $classroomCode gela$miTag · Erantzun zure indarguneetan oinarrituta."
      AppLang.EN -> "Multilevel UDL Worksheet · Class $classroomCode$miTag · Build from your strongest intelligence."
    }

    val targetSkill = if (level == DuaLevel.SUPPORT && skillId.prerequisite != null) skillId.prerequisite else skillId
    val interests = InterestTopic.entries
    val items = (1..4).map { idx ->
      val ex = generate(
        skillId = targetSkill,
        format = format,
        lang = lang,
        interest = interests[idx % interests.size],
        seed = (classroomCode.hashCode() + level.ordinal * 97 + skillId.ordinal * 31 + (targetIntelligence?.ordinal ?: 0) * 19 + idx * 13),
      )
      DuaWorksheetItem(
        number = idx,
        prompt = ex.prompt,
        visual = ex.visual,
        scaffoldNote = scaffoldNote,
      )
    }

    return DuaWorksheet(
      classroomCode = classroomCode,
      level = level,
      skillId = skillId,
      lang = lang,
      title = "$skillTitle · $levelTitle$miTag",
      instructions = instructions,
      items = items,
      generatedAt = System.currentTimeMillis(),
      targetIntelligence = targetIntelligence,
    )
  }

  private fun storyObject(interest: InterestTopic, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (interest) {
      InterestTopic.SPORTS -> "el entrenamiento de fútbol"
      InterestTopic.COOKING -> "la receta de pizza"
      InterestTopic.MUSIC -> "el ensayo musical"
      InterestTopic.SPACE -> "la misión espacial"
      InterestTopic.ANIMALS -> "el refugio de animales"
      InterestTopic.GAMING -> "la partida cooperativa"
    }
    AppLang.EU -> when (interest) {
      InterestTopic.SPORTS -> "futbol entrenamenduan"
      InterestTopic.COOKING -> "pizza errezetan"
      InterestTopic.MUSIC -> "musika entseguan"
      InterestTopic.SPACE -> "espazio misioan"
      InterestTopic.ANIMALS -> "animalien babeslekuan"
      InterestTopic.GAMING -> "taldeko jokoan"
    }
    AppLang.EN -> when (interest) {
      InterestTopic.SPORTS -> "soccer practice"
      InterestTopic.COOKING -> "the pizza recipe"
      InterestTopic.MUSIC -> "band rehearsal"
      InterestTopic.SPACE -> "the space mission"
      InterestTopic.ANIMALS -> "the animal sanctuary"
      InterestTopic.GAMING -> "the co-op game"
    }
  }
}
