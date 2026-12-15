package com.example.domain.engine

import com.example.domain.model.AppLang
import com.example.domain.model.CourseDiagnosticItem
import com.example.domain.model.EducationCycle
import com.example.domain.model.GradeCourse
import com.example.domain.model.KeyCompetence

object CourseDiagnosticEngine {

  fun generateDiagnostic(course: GradeCourse, lang: AppLang): List<CourseDiagnosticItem> {
    return listOf(
      stemItem(course, lang),
      cclItem(course, lang),
      cdItem(course, lang),
      ccItem(course, lang),
    )
  }

  private fun stemItem(course: GradeCourse, lang: AppLang): CourseDiagnosticItem {
    return when (course.cycle) {
      EducationCycle.EP_CYCLE_1 -> when (lang) {
        AppLang.ES -> CourseDiagnosticItem(
          id = "${course.code}_stem",
          course = course,
          competence = KeyCompetence.STEM,
          prompt = "Repartimos 1 manzana en 2 partes iguales para dos amigos. ¿Qué fracción recibe cada uno?",
          options = listOf("1/2 (un medio)", "2/1 (dos enteros)", "1/4 (un cuarto)"),
          correctIndex = 0,
        )
        AppLang.EU -> CourseDiagnosticItem(
          id = "${course.code}_stem",
          course = course,
          competence = KeyCompetence.STEM,
          prompt = "Sagar 1 bi zati berdinetan banatu dugu bi lagunen artean. Zer zatiki jasoko du bakoitzak?",
          options = listOf("1/2 (erdi bat)", "2/1 (bi oso)", "1/4 (laurden bat)"),
          correctIndex = 0,
        )
        AppLang.EN -> CourseDiagnosticItem(
          id = "${course.code}_stem",
          course = course,
          competence = KeyCompetence.STEM,
          prompt = "We split 1 apple into 2 equal parts for two friends. What fraction does each get?",
          options = listOf("1/2 (one half)", "2/1 (two wholes)", "1/4 (one quarter)"),
          correctIndex = 0,
        )
      }

      EducationCycle.EP_CYCLE_2 -> when (lang) {
        AppLang.ES -> CourseDiagnosticItem(
          id = "${course.code}_stem",
          course = course,
          competence = KeyCompetence.STEM,
          prompt = "Una botella tiene 3/4 de litro de agua. ¿Cuánto falta para completar 1 litro entero?",
          options = listOf("1/4 de litro", "2/4 de litro", "1/3 de litro"),
          correctIndex = 0,
        )
        AppLang.EU -> CourseDiagnosticItem(
          id = "${course.code}_stem",
          course = course,
          competence = KeyCompetence.STEM,
          prompt = "Botila batek litro baten 3/4 ditu urez. Zenbat falta da litro oso bat betetzeko?",
          options = listOf("Litroaren 1/4", "Litroaren 2/4", "Litroaren 1/3"),
          correctIndex = 0,
        )
        AppLang.EN -> CourseDiagnosticItem(
          id = "${course.code}_stem",
          course = course,
          competence = KeyCompetence.STEM,
          prompt = "A bottle holds 3/4 of a liter of water. How much more is needed to reach 1 full liter?",
          options = listOf("1/4 liter", "2/4 liter", "1/3 liter"),
          correctIndex = 0,
        )
      }

      EducationCycle.EP_CYCLE_3 -> when (lang) {
        AppLang.ES -> CourseDiagnosticItem(
          id = "${course.code}_stem",
          course = course,
          competence = KeyCompetence.STEM,
          prompt = "En una clase de 20 estudiantes, el 25% viene en bicicleta. ¿Cuántos alumnos son?",
          options = listOf("5 estudiantes", "4 estudiantes", "10 estudiantes"),
          correctIndex = 0,
        )
        AppLang.EU -> CourseDiagnosticItem(
          id = "${course.code}_stem",
          course = course,
          competence = KeyCompetence.STEM,
          prompt = "20 ikasleko gela batean, %25 bizikletaz dator. Zenbat ikasle dira?",
          options = listOf("5 ikasle", "4 ikasle", "10 ikasle"),
          correctIndex = 0,
        )
        AppLang.EN -> CourseDiagnosticItem(
          id = "${course.code}_stem",
          course = course,
          competence = KeyCompetence.STEM,
          prompt = "In a class of 20 students, 25% commute by bicycle. How many students is that?",
          options = listOf("5 students", "4 students", "10 students"),
          correctIndex = 0,
        )
      }

      EducationCycle.ESO_CYCLE_1 -> when (lang) {
        AppLang.ES -> CourseDiagnosticItem(
          id = "${course.code}_stem",
          course = course,
          competence = KeyCompetence.STEM,
          prompt = "Si un panel solar reduce el consumo en 3x + 15 = 60 kWh, ¿cuál es el valor de x?",
          options = listOf("x = 15", "x = 25", "x = 20"),
          correctIndex = 0,
        )
        AppLang.EU -> CourseDiagnosticItem(
          id = "${course.code}_stem",
          course = course,
          competence = KeyCompetence.STEM,
          prompt = "Eguzki-panel batek kontsumoa 3x + 15 = 60 kWh murrizten badu, zein da x-ren balioa?",
          options = listOf("x = 15", "x = 25", "x = 20"),
          correctIndex = 0,
        )
        AppLang.EN -> CourseDiagnosticItem(
          id = "${course.code}_stem",
          course = course,
          competence = KeyCompetence.STEM,
          prompt = "If 3x + 15 = 60 kWh saved by a solar panel, what is x?",
          options = listOf("x = 15", "x = 25", "x = 20"),
          correctIndex = 0,
        )
      }

      EducationCycle.ESO_CYCLE_2 -> when (lang) {
        AppLang.ES -> CourseDiagnosticItem(
          id = "${course.code}_stem",
          course = course,
          competence = KeyCompetence.STEM,
          prompt = "Un proyecto reduce emisiones de 200 kg a 150 kg de CO₂. ¿Qué porcentaje de reducción logra?",
          options = listOf("25%", "50%", "33%"),
          correctIndex = 0,
        )
        AppLang.EU -> CourseDiagnosticItem(
          id = "${course.code}_stem",
          course = course,
          competence = KeyCompetence.STEM,
          prompt = "Proiektu batek CO₂ isuriak 200 kg-tik 150 kg-ra murriztu ditu. Zer ehunekotan jaitsi da?",
          options = listOf("%25", "%50", "%33"),
          correctIndex = 0,
        )
        AppLang.EN -> CourseDiagnosticItem(
          id = "${course.code}_stem",
          course = course,
          competence = KeyCompetence.STEM,
          prompt = "A project cuts CO₂ emissions from 200 kg to 150 kg. What percentage reduction is achieved?",
          options = listOf("25%", "50%", "33%"),
          correctIndex = 0,
        )
      }
    }
  }

  private fun cclItem(course: GradeCourse, lang: AppLang): CourseDiagnosticItem {
    val isEso = course.stage == com.example.domain.model.EducationStage.ESO
    return when (lang) {
      AppLang.ES -> CourseDiagnosticItem(
        id = "${course.code}_ccl",
        course = course,
        competence = KeyCompetence.CCL,
        prompt = if (isEso) {
          "Para defender una propuesta en un debate, ¿qué da más solidez al argumento?"
        } else {
          "Cuando lees un texto para explicarlo a tu equipo, ¿qué ayuda más a comprenderlo?"
        },
        options = if (isEso) {
          listOf("Aportar datos contrastados y ejemplos reales", "Repetir la opinión sin fuentes", "Hablar más rápido")
        } else {
          listOf("Identificar la idea principal y palabras clave", "Leer sin hacer pausas", "Cambiar el final")
        },
        correctIndex = 0,
      )
      AppLang.EU -> CourseDiagnosticItem(
        id = "${course.code}_ccl",
        course = course,
        competence = KeyCompetence.CCL,
        prompt = if (isEso) {
          "Eztabaida batean proposamen bat defendatzeko, zerk ematen dio sendotasun handiena argudioari?"
        } else {
          "Taldeari testu bat azaltzeko irakurtzen duzunean, zerk laguntzen du hobeto ulertzen?"
        },
        options = if (isEso) {
          listOf("Datu egiaztatuak eta benetako adibideak emateak", "Iturririk gabe iritzia errepikatzeak", "Azkarregi hitz egiteak")
        } else {
          listOf("Ideia nagusia eta hitz gakoak identifikatzeak", "Etenik gabe irakurtzeak", "Amaiera aldatzeak")
        },
        correctIndex = 0,
      )
      AppLang.EN -> CourseDiagnosticItem(
        id = "${course.code}_ccl",
        course = course,
        competence = KeyCompetence.CCL,
        prompt = if (isEso) {
          "When defending a proposal in a debate, what makes an argument strongest?"
        } else {
          "When reading a text to explain it to your team, what helps understanding most?"
        },
        options = if (isEso) {
          listOf("Using verified evidence and concrete examples", "Repeating opinions without sources", "Speaking faster")
        } else {
          listOf("Finding the main idea and key words", "Skipping pauses", "Guessing the ending")
        },
        correctIndex = 0,
      )
    }
  }

  private fun cdItem(course: GradeCourse, lang: AppLang): CourseDiagnosticItem {
    val isEso = course.stage == com.example.domain.model.EducationStage.ESO
    return when (lang) {
      AppLang.ES -> CourseDiagnosticItem(
        id = "${course.code}_cd",
        course = course,
        competence = KeyCompetence.CD,
        prompt = if (isEso) {
          "Antes de compartir una gráfica o noticia encontrada en internet, ¿qué debes comprobar?"
        } else {
          "Si encuentras un enlace desconocido en un juego o mensaje, ¿qué es lo más seguro?"
        },
        options = if (isEso) {
          listOf("Autoría, fecha y licencia de uso (p. ej. Creative Commons)", "Solo si tiene muchos likes", "Si el título llama la atención")
        } else {
          listOf("No pulsarlo y avisar a una persona adulta o docente", "Compartirlo con toda la clase", "Escribir tu contraseña")
        },
        correctIndex = 0,
      )
      AppLang.EU -> CourseDiagnosticItem(
        id = "${course.code}_cd",
        course = course,
        competence = KeyCompetence.CD,
        prompt = if (isEso) {
          "Interneteko grafiko edo albiste bat partekatu aurretik, zer egiaztatu behar duzu?"
        } else {
          "Joko edo mezu batean esteka ezezagun bat ikusten baduzu, zer da seguruena?"
        },
        options = if (isEso) {
          listOf("Egiletza, data eta erabilera-lizentzia (adib. Creative Commons)", "Atsegite kopurua soilik", "Izenburu deigarria duen")
        } else {
          listOf("Ez sakatzea eta heldu edo irakasle bati abisatzea", "Gela osoarekin partekatzea", "Zure pasahitza idaztea")
        },
        correctIndex = 0,
      )
      AppLang.EN -> CourseDiagnosticItem(
        id = "${course.code}_cd",
        course = course,
        competence = KeyCompetence.CD,
        prompt = if (isEso) {
          "Before reusing an online chart or article, what should you verify first?"
        } else {
          "If you see an unknown link in a game or chat, what is safest?"
        },
        options = if (isEso) {
          listOf("Source reliability, date, and usage license", "Only the number of likes", "Whether the headline is catchy")
        } else {
          listOf("Do not tap it and ask a teacher or trusted adult", "Forward it to friends", "Type your password")
        },
        correctIndex = 0,
      )
    }
  }

  private fun ccItem(course: GradeCourse, lang: AppLang): CourseDiagnosticItem {
    return when (lang) {
      AppLang.ES -> CourseDiagnosticItem(
        id = "${course.code}_cc",
        course = course,
        competence = KeyCompetence.CC,
        prompt = "En un equipo donde cada persona destaca en una inteligencia diferente, ¿cómo avanzáis mejor?",
        options = listOf(
          "Repartiendo roles complementarios y escuchando todas las ideas",
          "Haciendo todo una sola persona",
          "Ignorando a quien piensa distinto",
        ),
        correctIndex = 0,
      )
      AppLang.EU -> CourseDiagnosticItem(
        id = "${course.code}_cc",
        course = course,
        competence = KeyCompetence.CC,
        prompt = "Pertsona bakoitza adimen desberdin batean nabarmentzen den taldean, nola egiten da aurrera hobeto?",
        options = listOf(
          "Rol osagarriak banatuz eta ideia guztiak entzunez",
          "Pertsona bakar batek dena eginez",
          "Ezberdin pentsatzen duena baztertuz",
        ),
        correctIndex = 0,
      )
      AppLang.EN -> CourseDiagnosticItem(
        id = "${course.code}_cc",
        course = course,
        competence = KeyCompetence.CC,
        prompt = "In a team where each member has different strengths, how do you work best together?",
        options = listOf(
          "Sharing complementary roles and listening to everyone",
          "Letting one person do everything",
          "Ignoring different ideas",
        ),
        correctIndex = 0,
      )
    }
  }
}
