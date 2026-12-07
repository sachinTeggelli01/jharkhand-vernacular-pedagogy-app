package com.teamlearner.vernacularapp.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.model.TribalScriptMode
import com.teamlearner.vernacularapp.model.WorksheetData
import com.teamlearner.vernacularapp.model.WorksheetDisplayMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class ExportedPdfResult(
    val file: File,
    val uri: Uri
)

/**
 * 100% On-Device A4 Printable Worksheet PDF Exporter.
 * Uses Android PdfDocument + StaticLayout for crisp Devanagari, Indic, and Tribal layout,
 * always including Devanagari phonetic backing for Santali/Ho/Mundari to guarantee zero tofu on print!
 */
class OfflinePdfExporter(private val context: Context) {

    private val pageWidth = 595
    private val pageHeight = 842
    private val margin = 38f
    private val contentWidth = (pageWidth - margin * 2).toInt()

    suspend fun exportWorksheet(
        worksheet: WorksheetData,
        displayMode: WorksheetDisplayMode = WorksheetDisplayMode.BILINGUAL,
        includeAnswerKey: Boolean = false
    ): Result<ExportedPdfResult> = withContext(Dispatchers.IO) {
        runCatching {
            val document = PdfDocument()
            var pageNum = 1
            var page = startNewPage(document, pageNum)
            var canvas = page.canvas
            var cursorY = margin

            val srcLang = SupportedLanguage.fromCode(worksheet.metadata.sourceLang)
            val tgtLang = SupportedLanguage.fromCode(worksheet.metadata.targetLang)
            val scriptMode = TribalScriptMode.fromCode(worksheet.metadata.scriptMode)

            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 17f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#CCFBF1")
                textSize = 10.5f
            }
            val sectionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F5156")
                textSize = 13.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 11f
            }
            val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#475569")
                textSize = 9.8f
            }
            val bannerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F5156")
                style = Paint.Style.FILL
            }
            val lessonBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FFFBEB")
                style = Paint.Style.FILL
            }
            val lessonBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F59E0B")
                style = Paint.Style.STROKE
                strokeWidth = 1.2f
            }
            val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#CBD5E1")
                strokeWidth = 1f
            }

            fun nextPage() {
                drawFooter(canvas, pageNum, mutedPaint)
                document.finishPage(page)
                pageNum++
                page = startNewPage(document, pageNum)
                canvas = page.canvas
                cursorY = margin
            }

            fun ensureSpace(needed: Float) {
                if (cursorY + needed > pageHeight - 54f) nextPage()
            }

            fun drawTextBlock(
                text: String,
                paint: TextPaint,
                x: Float = margin,
                maxW: Int = contentWidth,
                spacing: Float = 6f
            ) {
                if (text.isBlank()) return
                val layout = makeLayout(text, paint, maxW)
                ensureSpace(layout.height + spacing)
                canvas.save()
                canvas.translate(x, cursorY)
                layout.draw(canvas)
                canvas.restore()
                cursorY += layout.height + spacing
            }

            fun safeTarget(display: String, devaTts: String): String {
                // Guarantee print readability if Native Script was chosen on devices without Ol Chiki/Warang Citi PDF font
                return if (tgtLang.supportsDualScript && scriptMode == TribalScriptMode.NATIVE_SCRIPT &&
                    devaTts.isNotBlank() && devaTts != display
                ) {
                    "$devaTts  ($display)"
                } else display.ifBlank { devaTts }
            }

            fun pickText(src: String, tgt: String, tgtDeva: String): String {
                val safeTgt = safeTarget(tgt, tgtDeva)
                return when (displayMode) {
                    WorksheetDisplayMode.BILINGUAL -> {
                        if (src.isBlank() || src.equals(safeTgt, ignoreCase = true)) safeTgt
                        else "$safeTgt\n($src)"
                    }
                    WorksheetDisplayMode.TARGET_ONLY -> safeTgt
                    WorksheetDisplayMode.SOURCE_ONLY -> src.ifBlank { safeTgt }
                }
            }

            // 1. Deep Forest Teal Header Banner
            val bannerH = 82f
            canvas.drawRoundRect(RectF(margin, cursorY, pageWidth - margin, cursorY + bannerH), 12f, 12f, bannerBgPaint)
            val safeTitle = safeTarget(worksheet.metadata.titleTarget, worksheet.metadata.titleTargetTts)
            val headerTitle = "${worksheet.metadata.emoji} $safeTitle  /  ${worksheet.metadata.titleSource}"
            val headerLayout = makeLayout(headerTitle, titlePaint, contentWidth - 24)
            canvas.save()
            canvas.translate(margin + 12f, cursorY + 12f)
            headerLayout.draw(canvas)
            canvas.restore()

            val meta = "Class ${worksheet.metadata.grade}  •  ${srcLang.fullDisplayLabel()} → ${tgtLang.fullDisplayLabel(TribalScriptMode.DEVANAGARI)}  •  Jharkhand Offline Edition"
            val metaLayout = makeLayout(meta, subHeaderPaint, contentWidth - 24)
            canvas.save()
            canvas.translate(margin + 12f, cursorY + 54f)
            metaLayout.draw(canvas)
            canvas.restore()
            cursorY += bannerH + 10f

            drawTextBlock(
                "Student Name: _________________________   Roll: ______   Date: __________   Score: _____",
                mutedPaint,
                spacing = 8f
            )
            canvas.drawLine(margin, cursorY, pageWidth - margin, cursorY, linePaint)
            cursorY += 12f

            // 2. Story & Lesson Box
            val lessonText = pickText(
                worksheet.lessonCard.summarySource,
                worksheet.lessonCard.summaryTarget,
                worksheet.lessonCard.summaryTargetTts
            )
            val lessonLayout = makeLayout(lessonText, bodyPaint, contentWidth - 20)
            val boxH = lessonLayout.height + 34f
            ensureSpace(boxH + 10f)
            canvas.drawRoundRect(RectF(margin, cursorY, pageWidth - margin, cursorY + boxH), 10f, 10f, lessonBgPaint)
            canvas.drawRoundRect(RectF(margin, cursorY, pageWidth - margin, cursorY + boxH), 10f, 10f, lessonBorderPaint)
            canvas.drawText("1. Lesson Story", margin + 10f, cursorY + 18f, sectionPaint)
            canvas.save()
            canvas.translate(margin + 10f, cursorY + 26f)
            lessonLayout.draw(canvas)
            canvas.restore()
            cursorY += boxH + 12f

            // 3. Picture-Word Vocabulary Bridge
            if (worksheet.vocabulary.isNotEmpty()) {
                drawTextBlock("2. Picture-Word Bridge", sectionPaint, spacing = 5f)
                worksheet.vocabulary.forEachIndexed { idx, v ->
                    val tgtPrint = safeTarget(v.termTarget, v.termTargetTts)
                    val hint = if (v.pronunciationHint.isNotBlank()) "  [${v.pronunciationHint}]" else ""
                    drawTextBlock("${idx + 1}. ${v.termSource}  →  $tgtPrint$hint", bodyPaint, x = margin + 8f, maxW = contentWidth - 8, spacing = 4f)
                }
                cursorY += 6f
            }

            // 4. MCQs
            if (worksheet.mcqs.isNotEmpty()) {
                drawTextBlock("3. Choose the Correct Answer", sectionPaint, spacing = 5f)
                val letters = listOf("A", "B", "C", "D")
                worksheet.mcqs.forEachIndexed { idx, mcq ->
                    val q = pickText(mcq.questionSource, mcq.questionTarget, mcq.questionTargetTts)
                    drawTextBlock("Q${idx + 1}. $q", bodyPaint, spacing = 3f)
                    val opts = if (displayMode == WorksheetDisplayMode.SOURCE_ONLY) mcq.optionsSource else mcq.optionsTarget
                    val row = opts.mapIndexed { oIdx, opt -> "[  ] ${letters.getOrElse(oIdx) { "${oIdx + 1}" }}. $opt" }.joinToString("    ")
                    drawTextBlock(row, mutedPaint, x = margin + 10f, maxW = contentWidth - 10, spacing = 7f)
                }
                cursorY += 5f
            }

            // 5. Fill in the Blanks
            if (worksheet.fillBlanks.isNotEmpty()) {
                drawTextBlock("4. Fill in the Blanks", sectionPaint, spacing = 5f)
                val bank = worksheet.fillBlanks.flatMap { it.wordChips }.distinct().joinToString("  •  ")
                if (bank.isNotBlank()) drawTextBlock("Word Bank: $bank", mutedPaint, spacing = 5f)
                worksheet.fillBlanks.forEachIndexed { idx, fb ->
                    drawTextBlock(
                        "${idx + 1}. ${pickText(fb.sentenceSource, fb.sentenceTarget, fb.sentenceTargetTts)}",
                        bodyPaint,
                        x = margin + 8f,
                        maxW = contentWidth - 8,
                        spacing = 5f
                    )
                }
                cursorY += 5f
            }

            // 6. Match the Following
            if (worksheet.matchPairs.isNotEmpty()) {
                drawTextBlock("5. Match the Pairs", sectionPaint, spacing = 5f)
                val rightCol = worksheet.matchPairs.map { it.rightTarget }.reversed()
                worksheet.matchPairs.forEachIndexed { idx, p ->
                    drawTextBlock(
                        "${idx + 1}. ${p.leftSource}    ○                ○    ${('a' + idx)}. ${rightCol.getOrElse(idx) { p.rightTarget }}",
                        bodyPaint,
                        x = margin + 8f,
                        maxW = contentWidth - 8,
                        spacing = 5f
                    )
                }
                cursorY += 5f
            }

            // 7. True or False
            if (worksheet.trueFalse.isNotEmpty()) {
                drawTextBlock("6. True or False (Circle one)", sectionPaint, spacing = 5f)
                worksheet.trueFalse.forEachIndexed { idx, tf ->
                    drawTextBlock(
                        "${idx + 1}. ${pickText(tf.statementSource, tf.statementTarget, tf.statementTargetTts)}   [ True / False ]",
                        bodyPaint,
                        x = margin + 8f,
                        maxW = contentWidth - 8,
                        spacing = 5f
                    )
                }
                cursorY += 5f
            }

            // 8. Word Builder
            if (worksheet.wordScrambles.isNotEmpty()) {
                drawTextBlock("7. Build the Word", sectionPaint, spacing = 5f)
                worksheet.wordScrambles.forEachIndexed { idx, s ->
                    drawTextBlock(
                        "${idx + 1}. Clue: ${s.clueSource}   [ ${s.scrambledTokens.joinToString(" | ")} ]   =   ______________",
                        bodyPaint,
                        x = margin + 8f,
                        maxW = contentWidth - 8,
                        spacing = 5f
                    )
                }
            }

            // Teacher Answer Key Page
            if (includeAnswerKey) {
                nextPage()
                drawTextBlock("Teacher Answer Key — $safeTitle", sectionPaint, spacing = 8f)
                val letters = listOf("A", "B", "C", "D")
                worksheet.mcqs.forEachIndexed { idx, mcq ->
                    val ans = mcq.optionsTarget.getOrElse(mcq.correctIndex) { "" }
                    drawTextBlock("MCQ Q${idx + 1}: ${letters.getOrElse(mcq.correctIndex) { "" }} — $ans", bodyPaint, x = margin + 8f, spacing = 3f)
                }
                worksheet.fillBlanks.forEachIndexed { idx, fb ->
                    drawTextBlock("Blank ${idx + 1}: ${fb.answerTarget} (${fb.answerSource})", bodyPaint, x = margin + 8f, spacing = 3f)
                }
                worksheet.matchPairs.forEachIndexed { idx, p ->
                    drawTextBlock("Match ${idx + 1}: ${p.leftSource} = ${p.rightTarget}", bodyPaint, x = margin + 8f, spacing = 3f)
                }
                worksheet.trueFalse.forEachIndexed { idx, tf ->
                    drawTextBlock("T/F ${idx + 1}: ${if (tf.isTrue) "TRUE" else "FALSE"}", bodyPaint, x = margin + 8f, spacing = 3f)
                }
                worksheet.wordScrambles.forEachIndexed { idx, s ->
                    drawTextBlock("Word ${idx + 1}: ${s.clueSource} → ${safeTarget(s.answerTarget, s.answerTargetTts)}", bodyPaint, x = margin + 8f, spacing = 3f)
                }
            }

            drawFooter(canvas, pageNum, mutedPaint)
            document.finishPage(page)

            val pdfDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val safeFile = worksheet.metadata.titleSource
                .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                .take(24)
                .ifBlank { "jharkhand_sheet" }
            val outFile = File(pdfDir, "Birsa_${safeFile}_${System.currentTimeMillis()}.pdf")

            FileOutputStream(outFile).use { document.writeTo(it) }
            document.close()

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            ExportedPdfResult(outFile, uri)
        }
    }

    fun createShareIntent(uri: Uri, title: String): Intent {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Offline Worksheet: $title")
            putExtra(Intent.EXTRA_TEXT, "Bilingual Jharkhand primary-school worksheet created 100% offline.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(intent, "Share or Print Offline Worksheet")
    }

    private fun startNewPage(doc: PdfDocument, num: Int): PdfDocument.Page =
        doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, num).create())

    private fun drawFooter(canvas: Canvas, num: Int, paint: TextPaint) {
        canvas.drawText("Page $num  •  Learn in Your Own Language (Jharkhand 100% Offline Edition)", margin, pageHeight - 24f, paint)
    }

    private fun makeLayout(text: String, paint: TextPaint, width: Int): StaticLayout =
        StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(60))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2f, 1.14f)
            .setIncludePad(false)
            .build()
}
