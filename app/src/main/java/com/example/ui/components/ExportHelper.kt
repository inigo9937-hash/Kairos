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
