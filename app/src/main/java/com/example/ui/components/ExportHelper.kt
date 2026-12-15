package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.FileProvider
import com.example.data.local.StudentEntity
import com.example.domain.i18n.KairosStrings
import com.example.domain.model.AppLang
import com.example.domain.model.DuaWorksheet
import com.example.domain.model.Pictogram
import java.io.File

object ExportHelper {

  fun shareTextFile(
    context: Context,
    fileName: String,
    mimeType: String,
    content: String,
    chooserTitle: String,
  ) {
    val dir = File(context.cacheDir, "exports").apply { mkdirs() }
    val file = File(dir, fileName)
    file.writeText(content, Charsets.UTF_8)
    val uri = FileProvider.getUriForFile(
      context,
      "${context.packageName}.fileprovider",
      file,
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = mimeType
      putExtra(Intent.EXTRA_STREAM, uri)
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, chooserTitle))
  }

  fun sharePlainText(context: Context, text: String, chooserTitle: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, chooserTitle))
  }

  fun worksheetToHtml(worksheet: DuaWorksheet): String {
    val itemsHtml = worksheet.items.joinToString("") { item ->
      """
      <div style="border:1px solid #d4cec0;border-radius:12px;padding:14px;margin-bottom:12px;background:#ffffff;">
        <div style="font-weight:700;color:#294cc0;margin-bottom:6px;">#${item.number} · ${item.visual.numA}/${item.visual.denA}</div>
        <p style="margin:0 0 8px 0;font-size:15px;">${escapeHtml(item.prompt)}</p>
        <div style="font-size:12px;color:#555d70;background:#f1ede3;padding:6px 10px;border-radius:8px;">${escapeHtml(item.scaffoldNote)}</div>
      </div>
      """.trimIndent()
    }
    return """
      <!DOCTYPE html>
      <html>
      <head><meta charset="utf-8"><title>${escapeHtml(worksheet.title)}</title></head>
      <body style="font-family:sans-serif;background:#faf8f3;color:#1a1e2b;padding:24px;">
        <h1 style="color:#294cc0;margin-bottom:4px;">KAIROS EDU · ${escapeHtml(worksheet.title)}</h1>
        <p style="color:#555d70;margin-top:0;">${escapeHtml(worksheet.instructions)}</p>
        $itemsHtml
      </body>
      </html>
    """.trimIndent()
  }

  fun pinCardsToHtml(classCode: String, students: List<StudentEntity>, lang: AppLang): String {
    val title = KairosStrings.ui(lang).printPinCards
    val cards = students.joinToString("") { st ->
      val emojis = st.pinCodesCsv.split(",").mapNotNull { Pictogram.fromCode(it)?.emoji }.joinToString(" ")
      """
      <div style="display:inline-block;width:44%;margin:8px;padding:12px;border:2px dashed #294cc0;border-radius:12px;background:#fff;">
        <div style="font-size:12px;color:#555d70;">KAIROS EDU · $classCode</div>
        <div style="font-size:20px;font-weight:700;margin:4px 0;">${st.avatar} ${st.studentCode}</div>
        <div style="font-size:22px;letter-spacing:4px;">PIN: $emojis</div>
      </div>
      """.trimIndent()
    }
    return """
      <!DOCTYPE html>
      <html>
      <head><meta charset="utf-8"><title>$title</title></head>
      <body style="font-family:sans-serif;padding:16px;background:#faf8f3;">
        <h2>KAIROS EDU · $classCode · $title</h2>
        <div>$cards</div>
      </body>
      </html>
    """.trimIndent()
  }

  fun complementaryGroupsToHtml(
    classCode: String,
    groups: List<com.example.domain.model.ComplementaryGroup>,
    lang: AppLang,
  ): String {
    val mi = com.example.domain.i18n.MultipleIntelligencesStrings.ui(lang)
    val cards = groups.joinToString("") { g ->
      val membersHtml = g.members.joinToString("") { m ->
        val intel = com.example.domain.i18n.MultipleIntelligencesStrings.intelligenceName(m.dominantIntelligence, lang)
        val role = com.example.domain.i18n.MultipleIntelligencesStrings.cooperativeRoleTitle(m.dominantIntelligence, lang)
        "<li style=\"margin:4px 0;\"><strong>${m.avatar} ${m.studentCode}</strong> · ${m.dominantIntelligence.emoji} $intel — <em>$role</em></li>"
      }
      """
      <div style="border:1px solid #d4cec0;border-radius:12px;padding:14px;margin-bottom:12px;background:#ffffff;">
        <div style="font-weight:700;color:#294cc0;font-size:16px;margin-bottom:6px;">${mi.miTeamTitle.format(g.groupNumber)}</div>
        <p style="margin:0 0 8px 0;font-size:13px;color:#555d70;">${escapeHtml(g.feedbackPrompt)}</p>
        <ul style="margin:0;padding-left:18px;font-size:14px;">$membersHtml</ul>
      </div>
      """.trimIndent()
    }
    return """
      <!DOCTYPE html>
      <html>
      <head><meta charset="utf-8"><title>${mi.miGroupsModeComplementary}</title></head>
      <body style="font-family:sans-serif;padding:20px;background:#faf8f3;color:#1a1e2b;">
        <h1 style="color:#294cc0;">KAIROS EDU · $classCode · ${mi.miGroupsModeComplementary}</h1>
        $cards
      </body>
      </html>
    """.trimIndent()
  }

  fun transversalProjectToHtml(
    classCode: String,
    project: com.example.domain.model.TransversalProject,
    lang: AppLang,
  ): String {
    val cs = com.example.domain.i18n.CurriculumStrings.ui(lang)
    val courseLabel = com.example.domain.i18n.CurriculumStrings.courseShortName(project.course, lang)
    val cycleLabel = com.example.domain.i18n.CurriculumStrings.cycleName(project.course.cycle, lang)
    val axisLabel = com.example.domain.i18n.CurriculumStrings.axisName(project.axis, lang)
    val subjectsStr = project.subjects.joinToString(" · ") {
      com.example.domain.i18n.CurriculumStrings.subjectName(it, lang)
    }
    val competencesStr = project.keyCompetences.joinToString(" | ") { it.code }
    val objList = project.stageObjectives.joinToString("") { "<li>${escapeHtml(it)}</li>" }
    val specList = project.specificCompetencies.joinToString("") { "<li>${escapeHtml(it)}</li>" }
    val critList = project.evaluationCriteria.joinToString("") { "<li>${escapeHtml(it)}</li>" }
    val saberesList = project.saberesBasicos.joinToString("") { "<li>${escapeHtml(it)}</li>" }
    val miRolesList = project.miTeamRoles.entries.joinToString("") { (type, role) ->
      val name = com.example.domain.i18n.MultipleIntelligencesStrings.intelligenceName(type, lang)
      "<li><strong>${type.emoji} ${escapeHtml(name)}:</strong> ${escapeHtml(role)}</li>"
    }
    return """
      <!DOCTYPE html>
      <html>
      <head><meta charset="utf-8"><title>${escapeHtml(project.title)}</title></head>
      <body style="font-family:sans-serif;background:#faf8f3;color:#1a1e2b;padding:24px;line-height:1.45;">
        <h1 style="color:#294cc0;margin-bottom:4px;">KAIROS EDU · ${escapeHtml(project.title)}</h1>
        <p style="color:#555d70;margin-top:0;">$classCode · $courseLabel ($cycleLabel) · ${project.axis.emoji} ${escapeHtml(axisLabel)} · ${project.sessionsCount} sesiones</p>
        <div style="background:#fff;border:1px solid #d4cec0;border-radius:12px;padding:14px;margin-bottom:12px;">
          <div><strong>${escapeHtml(cs.drivingQuestionLabel)}:</strong> ${escapeHtml(project.drivingQuestion)}</div>
          <div style="margin-top:6px;"><strong>${escapeHtml(cs.finalProductLabel)}:</strong> ${escapeHtml(project.finalProduct)}</div>
          <div style="margin-top:6px;"><strong>${escapeHtml(cs.subjectsSelectorLabel)}:</strong> ${escapeHtml(subjectsStr)}</div>
          <div style="margin-top:6px;"><strong>${escapeHtml(cs.keyCompetencesLabel)}:</strong> $competencesStr</div>
        </div>
        <h3>${escapeHtml(cs.stageObjectivesLabel)}</h3><ul>$objList</ul>
        <h3>${escapeHtml(cs.specificCompetenciesLabel)}</h3><ul>$specList</ul>
        <h3>${escapeHtml(cs.evaluationCriteriaLabel)}</h3><ul>$critList</ul>
        <h3>${escapeHtml(cs.saberesBasicosLabel)}</h3><ul>$saberesList</ul>
        <h3>${escapeHtml(cs.sequenceTitle)}</h3>
        <div style="background:#fff;border:1px solid #d4cec0;border-radius:12px;padding:14px;margin-bottom:12px;">
          <p><strong>${escapeHtml(cs.phaseInitialLabel)}:</strong> ${escapeHtml(project.phaseInitial)}</p>
          <p><strong>${escapeHtml(cs.phaseDevelopmentLabel)}:</strong> ${escapeHtml(project.phaseDevelopment)}</p>
          <p><strong>${escapeHtml(cs.phaseFinalLabel)}:</strong> ${escapeHtml(project.phaseFinal)}</p>
        </div>
        <h3>${escapeHtml(cs.duaMeasuresLabel)}</h3><p>${escapeHtml(project.duaMeasures)}</p>
        <h3>${escapeHtml(cs.miRolesTitle)}</h3><ul>$miRolesList</ul>
        <h3>${escapeHtml(cs.evaluationInstrumentsLabel)}</h3><p>${escapeHtml(project.evaluationInstruments)}</p>
      </body>
      </html>
    """.trimIndent()
  }

  fun projectEvaluationsToHtml(
    classCode: String,
    project: com.example.domain.model.TransversalProject,
    students: List<StudentEntity>,
    evaluations: List<com.example.domain.model.ProjectEvaluationRecord>,
    lang: AppLang,
  ): String {
    val ts = com.example.domain.i18n.TeacherSuiteStrings.ui(lang)
    val evalMap = evaluations.filter { it.projectId == project.id }.associateBy { it.studentId }
    val rows = students.mapNotNull { st ->
      val rec = evalMap[st.id] ?: return@mapNotNull null
      val criteriaSummary = project.evaluationCriteria.mapIndexed { idx, _ ->
        val lvl = rec.criteriaLevels[idx] ?: 0
        "C${idx + 1}: ${if (lvl > 0) "$lvl/4" else "—"}"
      }.joinToString(" · ")
      """
      <tr>
        <td style="padding:8px;border-bottom:1px solid #d4cec0;"><strong>${st.avatar} ${st.studentCode}</strong></td>
        <td style="padding:8px;border-bottom:1px solid #d4cec0;">${escapeHtml(criteriaSummary)}</td>
        <td style="padding:8px;border-bottom:1px solid #d4cec0;font-weight:700;color:#294cc0;">${rec.averagePercent()}%</td>
        <td style="padding:8px;border-bottom:1px solid #d4cec0;">${escapeHtml(rec.evidenceNote)}</td>
      </tr>
      """.trimIndent()
    }.joinToString("")
    return """
      <!DOCTYPE html>
      <html>
      <head><meta charset="utf-8"><title>${escapeHtml(ts.rubricDialogTitle)}</title></head>
      <body style="font-family:sans-serif;background:#faf8f3;color:#1a1e2b;padding:24px;">
        <h1 style="color:#294cc0;margin-bottom:4px;">KAIROS EDU · $classCode · ${escapeHtml(ts.rubricDialogTitle)}</h1>
        <h2 style="margin-top:0;color:#555d70;">${escapeHtml(project.title)}</h2>
        <table style="width:100%;border-collapse:collapse;background:#fff;">
          <thead>
            <tr style="background:#f1ede3;text-align:left;">
              <th style="padding:8px;">Alumno</th>
              <th style="padding:8px;">Criterios</th>
              <th style="padding:8px;">Logro</th>
              <th style="padding:8px;">Evidencia</th>
            </tr>
          </thead>
          <tbody>$rows</tbody>
        </table>
      </body>
      </html>
    """.trimIndent()
  }

  fun printHtmlDocument(context: Context, jobName: String, html: String) {
    val webView = WebView(context)
    webView.webViewClient = object : WebViewClient() {
      override fun onPageFinished(view: WebView?, url: String?) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        val adapter = webView.createPrintDocumentAdapter(jobName)
        printManager?.print(jobName, adapter, PrintAttributes.Builder().build())
      }
    }
    webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
  }

  private fun escapeHtml(raw: String): String = raw
    .replace("&", "&amp;")
    .replace("<", "&lt;")
    .replace(">", "&gt;")
}
