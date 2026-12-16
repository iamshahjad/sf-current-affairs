package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.local.ArticleEntity
import com.example.data.local.MonthlyMagazineEntity
import com.example.data.local.OneLinerEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object OfflinePdfGenerator {

    suspend fun generateMagazinePdf(
        context: Context,
        magazine: MonthlyMagazineEntity,
        articles: List<ArticleEntity>,
        oneLiners: List<OneLinerEntity>,
        hindi: Boolean
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "magazines").apply { mkdirs() }
            val langSuffix = if (hindi) "hi" else "en"
            val outFile = File(dir, "${magazine.id}_$langSuffix.pdf")

            val document = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val margin = 40
            val contentWidth = pageWidth - (margin * 2)

            val headerPaint = Paint().apply {
                color = Color.parseColor("#6D28D9")
                style = Paint.Style.FILL
            }
            val titlePaint = TextPaint().apply {
                color = Color.WHITE
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subPaint = TextPaint().apply {
                color = Color.parseColor("#EDE9FE")
                textSize = 11f
            }
            val sectionPaint = TextPaint().apply {
                color = Color.parseColor("#6D28D9")
                textSize = 13f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = TextPaint().apply {
                color = Color.parseColor("#1E293B")
                textSize = 10.5f
            }

            var pageNumber = 1
            var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            var canvas = page.canvas

            // Header Banner
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), 96f, headerPaint)
            val magTitle = if (hindi) magazine.titleHi else magazine.titleEn
            canvas.drawText("SF Current Affairs", margin.toFloat(), 36f, titlePaint)
            canvas.drawText(magTitle, margin.toFloat(), 58f, subPaint)
            canvas.drawText("${magazine.monthLabel} • Verified Exam Digest", margin.toFloat(), 76f, subPaint)

            var y = 120f

            fun ensureSpace(neededHeight: Float) {
                if (y + neededHeight > pageHeight - margin) {
                    document.finishPage(page)
                    pageNumber += 1
                    page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                    canvas = page.canvas
                    y = margin.toFloat()
                }
            }

            fun drawWrappedText(text: String, paint: TextPaint, extraSpacing: Float = 8f) {
                val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, contentWidth)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(2f, 1.1f)
                    .build()
                ensureSpace(layout.height.toFloat() + extraSpacing)
                canvas.save()
                canvas.translate(margin.toFloat(), y)
                layout.draw(canvas)
                canvas.restore()
                y += layout.height + extraSpacing
            }

            drawWrappedText(
                if (hindi) "मुख्य आकर्षण (Monthly Highlights)" else "Monthly Highlights",
                sectionPaint,
                6f
            )
            drawWrappedText(if (hindi) magazine.highlightsHi else magazine.highlightsEn, bodyPaint, 12f)

            drawWrappedText(
                if (hindi) "प्रमुख घटनाक्रम समयरेखा (Timeline)" else "Important Events Timeline",
                sectionPaint,
                6f
            )
            drawWrappedText(magazine.timelineItems, bodyPaint, 14f)

            drawWrappedText(
                if (hindi) "चयनित समसामयिकी लेख" else "Curated Current Affairs Briefing",
                sectionPaint,
                8f
            )
            articles.take(6).forEachIndexed { idx, article ->
                val heading = "${idx + 1}. ${if (hindi) article.titleHi else article.titleEn}"
                val bullets = if (hindi) article.summaryPointsHi else article.summaryPointsEn
                val src = "Source: ${article.sourceName} (${article.date})"
                drawWrappedText(heading, sectionPaint.apply { textSize = 11f }, 3f)
                drawWrappedText("$bullets\n$src", bodyPaint, 10f)
            }

            drawWrappedText(
                if (hindi) "त्वरित पुनरीक्षण वन-लाइनर्स" else "Quick Revision One-Liners",
                sectionPaint.apply { textSize = 13f },
                6f
            )
            oneLiners.take(8).forEachIndexed { idx, ol ->
                drawWrappedText("${idx + 1}. ${if (hindi) ol.textHi else ol.textEn}", bodyPaint, 5f)
            }

            document.finishPage(page)
            FileOutputStream(outFile).use { fos ->
                document.writeTo(fos)
            }
            document.close()
            outFile
        }
    }

    fun openPdfExternally(context: Context, file: File): Boolean {
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Open Offline Magazine PDF"))
            true
        }.getOrDefault(false)
    }
}
