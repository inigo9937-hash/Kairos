package com.example.domain.i18n

import com.example.domain.model.AppLang
import com.example.domain.model.DuaLevel
import com.example.domain.model.ErrorPattern
import com.example.domain.model.InterestTopic
import com.example.domain.model.SkillId

object ExerciseContentStrings {
  fun errorFeedback(pattern: ErrorPattern, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (pattern) {
      ErrorPattern.NONE -> "¡Excelente razonamiento!"
      ErrorPattern.ADDED_DENOMINATORS -> "Recuerda: el denominador dice el tamaño de las partes y no cambia al sumar partes iguales. Solo sumamos los numeradores."
      ErrorPattern.INVERTED_PARTS -> "Fíjate bien: arriba (numerador) van las partes elegidas, y abajo (denominador) el total de partes iguales."
      ErrorPattern.LARGER_DENOM_BIGGER -> "Cuidado con esta trampa: cuantas más partes haces en una pizza, ¡más pequeño es cada trozo!"
      ErrorPattern.EQUIVALENCE_MISMATCH -> "Para que sean equivalentes, multiplica o divide arriba y abajo por el mismo número."
      ErrorPattern.ARITHMETIC_SLIP -> "La idea va bien encaminada; vuelve a contar las partes coloreadas paso a paso."
    }
    AppLang.EU -> when (pattern) {
      ErrorPattern.NONE -> "Arrazonamendu bikaina!"
      ErrorPattern.ADDED_DENOMINATORS -> "Gogoratu: izendatzaileak zatien tamaina adierazten du eta ez da batzen. Zenbakitzaileak bakarrik batzen dira."
      ErrorPattern.INVERTED_PARTS -> "Begira ondo: goian (zenbakitzailea) aukeratutako zatiak doaz, eta behean (izendatzailea) zati berdinen guztira."
      ErrorPattern.LARGER_DENOM_BIGGER -> "Kontuz tranpa honekin: pizza bat zenbat eta zati gehiagotan moztu, orduan eta txikiagoa da zati bakoitza!"
      ErrorPattern.EQUIVALENCE_MISMATCH -> "Baliokideak izateko, biderkatu edo zatitu goikoa eta behekoa zenbaki berarekin."
      ErrorPattern.ARITHMETIC_SLIP -> "Ideia ona da; zenbatu berriro koloreztatutako zatiak urratsez urrats."
    }
    AppLang.EN -> when (pattern) {
      ErrorPattern.NONE -> "Awesome reasoning!"
      ErrorPattern.ADDED_DENOMINATORS -> "Remember: the denominator tells the size of each piece, so it stays the same when adding equal parts. Only add the numerators!"
      ErrorPattern.INVERTED_PARTS -> "Look closely: the top number (numerator) counts the shaded parts, and the bottom number (denominator) is the total equal parts."
      ErrorPattern.LARGER_DENOM_BIGGER -> "Careful with this classic trick: the more equal pieces you cut a pizza into, the smaller each slice gets!"
      ErrorPattern.EQUIVALENCE_MISMATCH -> "For equivalent fractions, multiply or divide both top and bottom by the exact same number."
      ErrorPattern.ARITHMETIC_SLIP -> "Your strategy is on track—recount the shaded pieces one more time."
    }
  }

  fun errorShortName(pattern: ErrorPattern, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (pattern) {
      ErrorPattern.NONE -> "Sin error"
      ErrorPattern.ADDED_DENOMINATORS -> "Suma denominadores"
      ErrorPattern.INVERTED_PARTS -> "Invierte num./den."
      ErrorPattern.LARGER_DENOM_BIGGER -> "Mayor den. = mayor fracción"
      ErrorPattern.EQUIVALENCE_MISMATCH -> "Error de equivalencia"
      ErrorPattern.ARITHMETIC_SLIP -> "Desliz de cálculo"
    }
    AppLang.EU -> when (pattern) {
      ErrorPattern.NONE -> "Akatsik gabe"
      ErrorPattern.ADDED_DENOMINATORS -> "Izendatzaileak batu"
      ErrorPattern.INVERTED_PARTS -> "Zenb./izend. alderantziz"
      ErrorPattern.LARGER_DENOM_BIGGER -> "Izend. handia = zatiki handia"
      ErrorPattern.EQUIVALENCE_MISMATCH -> "Baliokidetasun akatsa"
      ErrorPattern.ARITHMETIC_SLIP -> "Kalkulu akats txikia"
    }
    AppLang.EN -> when (pattern) {
      ErrorPattern.NONE -> "No error"
      ErrorPattern.ADDED_DENOMINATORS -> "Added denominators"
      ErrorPattern.INVERTED_PARTS -> "Inverted num./den."
      ErrorPattern.LARGER_DENOM_BIGGER -> "Larger den. = larger fraction"
      ErrorPattern.EQUIVALENCE_MISMATCH -> "Equivalence mismatch"
      ErrorPattern.ARITHMETIC_SLIP -> "Arithmetic slip"
    }
  }

  fun screenFreeChallenge(lang: AppLang, index: Int): String {
    val list = when (lang) {
      AppLang.ES -> listOf(
        "Dobla una hoja de papel por la mitad y otra vez por la mitad: ¿qué fracción es cada rectángulo?",
        "Levanta los brazos, respira hondo 3 veces y busca en el aula algo dividido en partes iguales.",
        "Estira los hombros 10 segundos y dibuja con el dedo en el aire una pizza partida en 4.",
      )
      AppLang.EU -> listOf(
        "Tolestu paper orri bat erditik eta berriro erditik: zer zatiki da laukizuzen bakoitza?",
        "Altxatu besoak, hartu arnasa sakon 3 aldiz eta bilatu gelan zati berdinetan banatutako zerbait.",
        "Luzatu sorbaldak 10 segundoz eta marraztu airean hatzarekin 4 zatitan banatutako pizza bat.",
      )
      AppLang.EN -> listOf(
        "Fold a sheet of paper in half, then in half again: what fraction is each rectangle?",
        "Reach your arms up, take 3 deep breaths, and spot something in the room split into equal parts.",
        "Stretch your shoulders for 10 seconds and trace a 4-slice pizza in the air with your finger.",
      )
    }
    return list[index % list.size]
  }

  fun homeIdeas(interests: List<InterestTopic>, lang: AppLang): List<String> {
    val primary = interests.firstOrNull() ?: InterestTopic.COOKING
    val secondary = interests.getOrNull(1) ?: InterestTopic.SPORTS
    val list = mutableListOf<String>()
    list += interestIdea(primary, lang)
    if (secondary != primary) list += interestIdea(secondary, lang)
    list += when (lang) {
      AppLang.ES -> "Al plegar servilletas o repartir fruta en casa, preguntad: «¿qué fracción te ha tocado?»"
      AppLang.EU -> "Etxean ezpainzapiak tolestean edo fruta banatzean, galdetu: «zer zatiki egokitu zaizu?»"
      AppLang.EN -> "When folding napkins or sharing fruit at home, ask: 'What fraction is your share?'"
    }
    return list
  }

  private fun interestIdea(topic: InterestTopic, lang: AppLang): String = when (lang) {
    AppLang.ES -> when (topic) {
      InterestTopic.COOKING -> "Cocina en familia: cortad una tortilla o pizza en 8 porciones y preparad platos de 3/8 o 1/2."
      InterestTopic.SPORTS -> "En deporte o juegos: contad 10 tiros a puerta o canastas y expresad los aciertos como fracción."
      InterestTopic.MUSIC -> "Con música: dad palmas en compás de 4 tiempos; 2 palmas son 2/4 (¡la mitad del compás!)."
      InterestTopic.SPACE -> "Juego espacial: imaginad la barra de combustible de un cohete dividida en cuartos antes del despegue."
      InterestTopic.ANIMALS -> "Con mascotas o animales: repartid imaginariamente 6 galletas entre 3 cachorros para ver equivalencias."
      InterestTopic.GAMING -> "En juegos de mesa o cartas: calculad qué fracción de fichas o cartas lleváis conseguidas."
    }
    AppLang.EU -> when (topic) {
      InterestTopic.COOKING -> "Sukaldean familian: moztu tortilla edo pizza bat 8 zatitan eta prestatu 3/8 edo 1/2 platerak."
      InterestTopic.SPORTS -> "Kirolean: zenbatu 10 jaurtiketa eta adierazi asmatutakoak zatiki gisa."
      InterestTopic.MUSIC -> "Musikarekin: jo txalo 4 konpasetan; 2 txalo 2/4 dira (konpasaren erdia!)."
      InterestTopic.SPACE -> "Espazioko jolasa: irudikatu suziri baten erregai-barra lauretan banatuta aireratu aurretik."
      InterestTopic.ANIMALS -> "Animaliekin: banatu 6 gaileta 3 txakurkumeren artean baliokidetasunak ikusteko."
      InterestTopic.GAMING -> "Mahai-jokoetan: kalkulatu bildutako fitxa edo karten zer zatiki duzuen."
    }
    AppLang.EN -> when (topic) {
      InterestTopic.COOKING -> "Family kitchen lab: slice a pizza or flatbread into 8 pieces and serve 3/8 or 1/2."
      InterestTopic.SPORTS -> "Sports count: take 10 free throws or passes and express the hits as a fraction."
      InterestTopic.MUSIC -> "Music rhythm: clap a 4-beat bar; 2 claps equal 2/4 — half the measure!"
      InterestTopic.SPACE -> "Space mission: picture a rocket fuel bar split into quarters before liftoff."
      InterestTopic.ANIMALS -> "Animal treats: split 6 snacks fairly among 3 puppies to explore equivalent parts."
      InterestTopic.GAMING -> "Board game math: find what fraction of tokens or cards each player has collected."
    }
  }

  fun groupActivityPrompt(level: DuaLevel, skill: SkillId, lang: AppLang): String {
    val skillLabel = KairosStrings.skillName(skill, lang)
    return when (lang) {
      AppLang.ES -> when (level) {
        DuaLevel.SUPPORT -> "Mesa manipulativa (regletas/círculos) para $skillLabel con apoyo visual paso a paso."
        DuaLevel.BASE -> "Parejas cooperativas resolviendo tarjetas visuales e historias de $skillLabel."
        DuaLevel.CHALLENGE -> "Reto abierto: inventar 2 problemas propios sobre $skillLabel y explicarlos al grupo."
      }
      AppLang.EU -> when (level) {
        DuaLevel.SUPPORT -> "Mahai manipulatiboa (zirkuluak/erregelak) «$skillLabel» lantzeko urratsez urrats."
        DuaLevel.BASE -> "Bikote kooperatiboak «$skillLabel» txartel bisual eta istorioekin."
        DuaLevel.CHALLENGE -> "Erronka irekia: «$skillLabel» buruzko 2 problema asmatu eta taldeari azaldu."
      }
      AppLang.EN -> when (level) {
        DuaLevel.SUPPORT -> "Hands-on fraction tiles station for $skillLabel with step-by-step visual cues."
        DuaLevel.BASE -> "Think-pair-share cards combining visuals and stories for $skillLabel."
        DuaLevel.CHALLENGE -> "Open challenge: design 2 original $skillLabel puzzles and present the solution."
      }
    }
  }

  fun complementaryGroupPrompt(
    covered: List<com.example.domain.model.IntelligenceType>,
    skill: SkillId,
    lang: AppLang,
  ): String = MultipleIntelligencesStrings.complementaryGroupPrompt(covered, skill, lang)

  fun intelligenceWorksheetNote(
    type: com.example.domain.model.IntelligenceType,
    lang: AppLang,
  ): String = MultipleIntelligencesStrings.worksheetNote(type, lang)

  fun intelligenceHomeIdea(
    type: com.example.domain.model.IntelligenceType,
    lang: AppLang,
  ): String = MultipleIntelligencesStrings.homeIdea(type, lang)
}
