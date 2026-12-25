package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.content.PaperSection
import com.example.data.content.ResQContent

object ExportHelper {
    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun shareText(context: Context, title: String, content: String, mimeType: String = "text/plain") {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        val chooser = Intent.createChooser(sendIntent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun openMailTo(context: Context, subject: String, body: String): Boolean {
        val uri = Uri.parse(
            "mailto:?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}"
        )
        val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun printConceptPaperPdf(context: Context, sections: List<PaperSection>) {
        val html = buildString {
            append("<!DOCTYPE html><html><head><meta charset='utf-8'/>")
            append("<style>")
            append("body{font-family:Georgia,serif;color:#0F172A;margin:28px;line-height:1.55;}")
            append("h1{color:#1E3A8A;font-size:24px;margin-bottom:4px;}")
            append("h2{color:#0F766E;font-size:16px;margin-top:22px;border-bottom:1px solid #DDE4EC;padding-bottom:4px;}")
            append(".meta{font-family:monospace;font-size:11px;color:#475569;margin-bottom:18px;}")
            append(".disclaimer{background:#FEF3C7;border-left:3px solid #B45309;padding:10px 12px;font-size:12px;margin-bottom:20px;}")
            append(".callout{background:#F1F5F9;padding:8px 12px;font-style:italic;font-size:12px;border-left:3px solid #0F766E;margin:10px 0;}")
            append("p{font-size:13px;margin:8px 0;}")
            append("</style></head><body>")
            append("<h1>Project ResQ &mdash; ZeroSeconds</h1>")
            append("<div class='meta'>Public Abstracted Edition &bull; Concept Paper &amp; Peer Critique Document</div>")
            append("<div class='disclaimer'>Concept &amp; simulation portal only &mdash; not a certified medical device. Proprietary implementation details are intentionally abstracted.</div>")
            sections.forEach { sec ->
                append("<h2>${escapeHtml(sec.number)}. ${escapeHtml(sec.title)}</h2>")
                sec.paragraphs.forEach { p -> append("<p>${escapeHtml(p)}</p>") }
                sec.callout?.let { c -> append("<div class='callout'>${escapeHtml(c)}</div>") }
            }
            append("<h2>Citation (APA)</h2><p>${escapeHtml(ResQContent.citationApa)}</p>")
            append("</body></html>")
        }

        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                if (printManager != null && view != null) {
                    val jobName = "ProjectResQ_ZeroSeconds_ConceptPaper"
                    val adapter = view.createPrintDocumentAdapter(jobName)
                    printManager.print(
                        jobName,
                        adapter,
                        PrintAttributes.Builder().build()
                    )
                }
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
    }

    private fun escapeHtml(input: String): String =
        input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
}
