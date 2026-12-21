package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.AppStrings
import com.example.data.model.EvaluationResult
import com.example.data.model.ExamCategory
import com.example.data.model.QuestionStatus
import com.example.data.model.formatDuration
import com.example.data.model.formatMark
import com.example.data.model.stringsFor
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

object OmrPdfGenerator {
    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN = 26f

    fun generatePdf(
        context: Context,
        result: EvaluationResult,
        language: AppLanguage = AppLanguage.EN
    ): File {
        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val safeName = result.config.examName.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(28).ifBlank { "OMR" }
        val outFile = File(dir, "${safeName}_${System.currentTimeMillis()}.pdf")

        val s = stringsFor(language)
        val bodyTypeface: Typeface = if (language == AppLanguage.HI) {
            ResourcesCompat.getFont(context, R.font.noto_sans_devanagari) ?: Typeface.DEFAULT
        } else {
            Typeface.DEFAULT
        }
        val boldTypeface: Typeface = Typeface.create(bodyTypeface, Typeface.BOLD)
        val categoryLabel = if (result.config.examCategory == ExamCategory.RAJASTHAN) s.pdfCategoryRaj else s.pdfCategoryOther

        val pdf = PdfDocument()
        val theme = result.config.themeId
        val ruleOn = result.config.fifthOptionRuleEnabled && result.config.optionsCount == 5

        val primaryColor = theme.primaryHex
        val tintColor = theme.tintHex
        val borderColor = theme.borderHex

        val greenColor = 0xFF16A34A.toInt()
        val greenTint = 0xFFE6F7EC.toInt()
        val redColor = 0xFFDC2626.toInt()
        val optionEColor = 0xFF476282.toInt()
        val optionETint = 0xFFE9EFF6.toInt()
        val blankOrange = 0xFFEA580C.toInt()
        val blankOrangeTint = 0xFFFFF1E6.toInt()
        val charcoalColor = 0xFF1F242D.toInt()
        val slateText = 0xFF334155.toInt()
        val mutedText = 0xFF64748B.toInt()

        val totalQ = result.config.totalQuestions
        val options = result.config.optionLabels
        val columnsPerPage = if (options.size == 5) 3 else 4
        val firstPageRowsPerCol = 25
        val otherPageRowsPerCol = 32
        val firstPageCapacity = columnsPerPage * firstPageRowsPerCol
        val otherPageCapacity = columnsPerPage * otherPageRowsPerCol

        val remainingAfterFirst = (totalQ - firstPageCapacity).coerceAtLeast(0)
        val extraPages = if (remainingAfterFirst == 0) 0 else ceil(remainingAfterFirst.toDouble() / otherPageCapacity).toInt()
        val totalPages = 1 + extraPages

        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            .format(Date(result.completedAtMillis))

        var currentQ = 1

        for (pageIndex in 0 until totalPages) {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageIndex + 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas

            canvas.drawRect(0f, 0f, PAGE_W.toFloat(), PAGE_H.toFloat(), Paint().apply { color = Color.WHITE })

            val outerFrame = RectF(MARGIN - 7f, MARGIN - 7f, PAGE_W - MARGIN + 7f, PAGE_H - MARGIN + 7f)
            canvas.drawRoundRect(outerFrame, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = primaryColor
                style = Paint.Style.STROKE
                strokeWidth = 2.1f
            })

            drawTimingMarks(canvas, primaryColor)

            var y = MARGIN + 2f
            y = if (pageIndex == 0) {
                drawFullHeader(canvas, result, s, categoryLabel, bodyTypeface, boldTypeface, dateStr, ruleOn, primaryColor, tintColor, borderColor, slateText, mutedText, y)
            } else {
                drawCompactHeader(canvas, result, s, categoryLabel, boldTypeface, pageIndex + 1, totalPages, primaryColor, tintColor, y)
            }

            y = drawLegend(canvas, s, bodyTypeface, result.hasAnswerKey, ruleOn, primaryColor, charcoalColor, greenColor, redColor, optionEColor, blankOrange, mutedText, y)

            val reserveBottom = if (pageIndex == totalPages - 1) 136f else 28f
            val gridTop = y + 5f
            val gridBottom = PAGE_H - MARGIN - reserveBottom
            val rowsPerCol = if (pageIndex == 0) firstPageRowsPerCol else otherPageRowsPerCol

            val gridWidth = PAGE_W - 2 * MARGIN
            val colGap = 10f
            val colWidth = (gridWidth - (columnsPerPage - 1) * colGap) / columnsPerPage
            val rowHeight = ((gridBottom - gridTop - 22f) / rowsPerCol).coerceIn(14.5f, 20.5f)

            for (col in 0 until columnsPerPage) {
                if (currentQ > totalQ) break
                val colLeft = MARGIN + col * (colWidth + colGap)
                val colRight = colLeft + colWidth
                val rowsInThisCol = (totalQ - currentQ + 1).coerceAtMost(rowsPerCol)
                val colBottom = gridTop + 20f + rowsInThisCol * rowHeight + 4f

                val colBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = borderColor
                    style = Paint.Style.STROKE
                    strokeWidth = 1f
                }
                canvas.drawRoundRect(RectF(colLeft, gridTop, colRight, colBottom), 4f, 4f, colBorder)
                canvas.drawRect(RectF(colLeft, gridTop, colRight, gridTop + 18f), Paint().apply { color = tintColor })
                canvas.drawLine(colLeft, gridTop + 18f, colRight, gridTop + 18f, colBorder)

                val qLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = primaryColor
                    textSize = 7.4f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
                val numColW = 24f
                canvas.drawText("Q#", colLeft + numColW / 2f, gridTop + 12f, qLabelPaint)
                val bubbleAreaW = colWidth - numColW - 6f
                val step = bubbleAreaW / options.size
                options.forEachIndexed { i, opt ->
                    val cx = colLeft + numColW + step * i + step / 2f
                    val paint = if (ruleOn && opt == "E") Paint(qLabelPaint).apply { color = optionEColor } else qLabelPaint
                    canvas.drawText(if (ruleOn && opt == "E") "E*" else opt, cx, gridTop + 12f, paint)
                }

                val rowNumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = slateText
                    textSize = 7.5f
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
                val optTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = 6.2f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
                val dividerPaint = Paint().apply { color = 0xFFECEFF4.toInt(); strokeWidth = 0.6f }

                for (r in 0 until rowsInThisCol) {
                    val qNum = currentQ + r
                    val rowTop = gridTop + 20f + r * rowHeight
                    val centerY = rowTop + rowHeight / 2f
                    val review = result.reviews.getOrNull(qNum - 1)
                    val userAns = review?.userAnswer
                    val keyAns = review?.correctAnswer
                    val status = review?.status
                    val isBlankRiskRow = ruleOn && status == QuestionStatus.BLANK

                    // Row tint: orange warning tint for blank questions under 5th option rule!
                    if (isBlankRiskRow) {
                        canvas.drawRect(colLeft + 1f, rowTop, colRight - 1f, rowTop + rowHeight, Paint().apply { color = blankOrangeTint })
                        canvas.drawRect(colLeft + 1f, rowTop + 0.5f, colRight - 1f, rowTop + rowHeight - 0.5f, Paint().apply {
                            color = blankOrange
                            style = Paint.Style.STROKE
                            strokeWidth = 1.1f
                        })
                    } else if (ruleOn && status == QuestionStatus.MARKED_E) {
                        canvas.drawRect(colLeft + 1f, rowTop, colRight - 1f, rowTop + rowHeight, Paint().apply { color = optionETint })
                    } else if ((r / 5) % 2 == 1) {
                        canvas.drawRect(colLeft + 1f, rowTop, colRight - 1f, rowTop + rowHeight, Paint().apply { color = tintColor; alpha = 85 })
                    }

                    if (r > 0 && !isBlankRiskRow) {
                        canvas.drawLine(colLeft + 1f, rowTop, colRight - 1f, rowTop, if (r % 5 == 0) Paint().apply { color = borderColor; strokeWidth = 0.7f } else dividerPaint)
                    }

                    val fm = rowNumPaint.fontMetrics
                    rowNumPaint.color = if (isBlankRiskRow) blankOrange else slateText
                    canvas.drawText(qNum.toString(), colLeft + numColW / 2f, centerY - (fm.ascent + fm.descent) / 2f, rowNumPaint)

                    val radius = (minOf(rowHeight, step) * 0.37f).coerceIn(4.8f, 6.7f)

                    options.forEachIndexed { idx, opt ->
                        val cx = colLeft + numColW + step * idx + step / 2f
                        val isUser = userAns == opt
                        val isCorrectOpt = result.hasAnswerKey && keyAns == opt
                        val isEOption = ruleOn && opt == "E"

                        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
                        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1f }

                        when {
                            isEOption && isUser -> {
                                fillPaint.color = optionEColor
                                canvas.drawCircle(cx, centerY, radius, fillPaint)
                                optTextPaint.color = Color.WHITE
                                val ofm = optTextPaint.fontMetrics
                                canvas.drawText("E", cx, centerY - (ofm.ascent + ofm.descent) / 2f, optTextPaint)
                            }
                            result.hasAnswerKey && isUser && status == QuestionStatus.CORRECT -> {
                                fillPaint.color = greenColor
                                canvas.drawCircle(cx, centerY, radius, fillPaint)
                                strokePaint.color = greenColor
                                strokePaint.strokeWidth = 1.3f
                                canvas.drawCircle(cx, centerY, radius + 1.3f, strokePaint)
                                drawCheckInside(canvas, cx, centerY, radius * 0.65f, Color.WHITE)
                            }
                            result.hasAnswerKey && isUser && status == QuestionStatus.INCORRECT -> {
                                fillPaint.color = redColor
                                canvas.drawCircle(cx, centerY, radius, fillPaint)
                                drawCrossInside(canvas, cx, centerY, radius * 0.55f, Color.WHITE)
                            }
                            result.hasAnswerKey && isCorrectOpt && !isUser -> {
                                fillPaint.color = greenTint
                                canvas.drawCircle(cx, centerY, radius, fillPaint)
                                strokePaint.color = greenColor
                                strokePaint.strokeWidth = 1.5f
                                canvas.drawCircle(cx, centerY, radius, strokePaint)
                                optTextPaint.color = greenColor
                                val ofm = optTextPaint.fontMetrics
                                canvas.drawText(opt, cx, centerY - (ofm.ascent + ofm.descent) / 2f, optTextPaint)
                            }
                            !result.hasAnswerKey && isUser -> {
                                fillPaint.color = charcoalColor
                                canvas.drawCircle(cx, centerY, radius, fillPaint)
                                optTextPaint.color = Color.WHITE
                                val ofm = optTextPaint.fontMetrics
                                canvas.drawText(opt, cx, centerY - (ofm.ascent + ofm.descent) / 2f, optTextPaint)
                            }
                            else -> {
                                val ring = if (isEOption) optionEColor else primaryColor
                                strokePaint.color = ring
                                strokePaint.alpha = 185
                                canvas.drawCircle(cx, centerY, radius, strokePaint)
                                optTextPaint.color = ring
                                optTextPaint.alpha = 200
                                val ofm = optTextPaint.fontMetrics
                                canvas.drawText(opt, cx, centerY - (ofm.ascent + ofm.descent) / 2f, optTextPaint)
                            }
                        }
                    }
                }
                currentQ += rowsInThisCol
            }

            if (pageIndex == totalPages - 1) {
                drawScorecardBox(canvas, result, s, bodyTypeface, boldTypeface, ruleOn, primaryColor, tintColor, greenColor, redColor, optionEColor, blankOrange, slateText, mutedText)
            }

            canvas.drawText(
                "Own My Rank • OMR • $categoryLabel • ${s.pdfPageOf(pageIndex + 1, totalPages)}",
                PAGE_W / 2f,
                PAGE_H - 11f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = mutedText
                    textSize = 7.3f
                    typeface = bodyTypeface
                    textAlign = Paint.Align.CENTER
                }
            )

            pdf.finishPage(page)
        }

        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()
        return outFile
    }

    private fun drawTimingMarks(canvas: Canvas, color: Int) {
        val markPaint = Paint().apply { this.color = color }
        var y = 58f
        while (y < PAGE_H - 58f) {
            canvas.drawRect(9f, y, 15f, y + 5f, markPaint)
            canvas.drawRect(PAGE_W - 15f, y, PAGE_W - 9f, y + 5f, markPaint)
            y += 28f
        }
    }

    private fun drawBrandEmblem(canvas: Canvas, cx: Float, cy: Float, size: Float) {
        val navy = 0xFF10243E.toInt()
        val saffron = 0xFFF97316.toInt()
        val ringR = size * 0.34f
        val strokeW = size * 0.095f
        val centerY = cy - size * 0.06f

        canvas.drawArc(
            RectF(cx - ringR, centerY - ringR, cx + ringR, centerY + ringR),
            140f,
            260f,
            false,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = navy
                style = Paint.Style.STROKE
                strokeWidth = strokeW
                strokeCap = Paint.Cap.ROUND
            }
        )

        val nibTopY = centerY - ringR * 0.88f
        val nibMidY = centerY + ringR * 0.08f
        val nibBaseY = centerY + ringR * 0.72f
        val nibPath = android.graphics.Path().apply {
            moveTo(cx, nibTopY)
            lineTo(cx + ringR * 0.50f, nibMidY)
            lineTo(cx + ringR * 0.25f, nibBaseY)
            lineTo(cx - ringR * 0.25f, nibBaseY)
            lineTo(cx - ringR * 0.50f, nibMidY)
            close()
        }
        canvas.drawPath(nibPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = saffron })
        canvas.drawLine(
            cx,
            nibTopY + ringR * 0.14f,
            cx,
            centerY + ringR * 0.06f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                strokeWidth = (size * 0.036f).coerceAtLeast(0.8f)
                strokeCap = Paint.Cap.ROUND
            }
        )
        canvas.drawCircle(cx, centerY + ringR * 0.10f, ringR * 0.115f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })

        val dotArcR = ringR * 1.24f
        val dotR = size * 0.044f
        val angles = listOf(122.0, 106.0, 90.0, 74.0, 58.0)
        angles.forEachIndexed { idx, deg ->
            val rad = Math.toRadians(deg)
            val dx = cx + kotlin.math.cos(rad).toFloat() * dotArcR
            val dy = centerY + kotlin.math.sin(rad).toFloat() * dotArcR
            canvas.drawCircle(dx, dy, dotR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (idx == 4) saffron else navy })
        }
    }

    private fun drawFullHeader(
        canvas: Canvas,
        result: EvaluationResult,
        s: AppStrings,
        categoryLabel: String,
        bodyTypeface: Typeface,
        boldTypeface: Typeface,
        dateStr: String,
        ruleOn: Boolean,
        primaryColor: Int,
        tintColor: Int,
        borderColor: Int,
        slateText: Int,
        mutedText: Int,
        startY: Float
    ): Float {
        canvas.drawRoundRect(RectF(MARGIN, startY, PAGE_W - MARGIN, startY + 48f), 6f, 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColor })

        // Clean white emblem tile on left of banner
        val logoTile = RectF(MARGIN + 8f, startY + 6f, MARGIN + 44f, startY + 42f)
        canvas.drawRoundRect(logoTile, 5f, 5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        drawBrandEmblem(canvas, logoTile.centerX(), logoTile.centerY(), 29f)

        val textX = MARGIN + 52f
        canvas.drawText(
            "OWN MY RANK • OMR",
            textX,
            startY + 13f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFD8B8.toInt()
                textSize = 6.8f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
        )
        canvas.drawText(
            result.config.examName.uppercase(Locale.getDefault()),
            textX,
            startY + 28f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 13.5f
                typeface = boldTypeface
            }
        )
        val subLine = "$categoryLabel  •  ${result.config.subject}" +
            if (result.config.paperCode.isNotBlank()) "  •  Code: ${result.config.paperCode}" else ""
        canvas.drawText(
            subLine,
            textX,
            startY + 40f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; alpha = 225; textSize = 7.6f; typeface = bodyTypeface }
        )

        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 7.6f
            typeface = boldTypeface
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("${result.config.totalQuestions} Qs | ${if (result.config.optionsCount == 5) "A–E" else "A–D"}", PAGE_W - MARGIN - 12f, startY + 20f, badgePaint)
        canvas.drawText(if (ruleOn) s.pdfFifthRuleOn else s.pdfFifthRuleOff, PAGE_W - MARGIN - 12f, startY + 35f, badgePaint)

        val infoTop = startY + 53f
        val infoRect = RectF(MARGIN, infoTop, PAGE_W - MARGIN, infoTop + 44f)
        canvas.drawRoundRect(infoRect, 5f, 5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = tintColor })
        canvas.drawRoundRect(infoRect, 5f, 5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 0.9f })

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = mutedText; textSize = 6.5f; typeface = boldTypeface }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = slateText; textSize = 8.4f; typeface = boldTypeface }

        val c1 = MARGIN + 10f
        val c2 = MARGIN + 150f
        val c3 = MARGIN + 275f
        val c4 = MARGIN + 410f

        canvas.drawText(s.pdfStudentName, c1, infoTop + 13f, labelPaint)
        canvas.drawText(result.config.studentName.ifBlank { "—" }, c1, infoTop + 26f, valPaint)
        canvas.drawText("${s.pdfDate}: $dateStr", c1, infoTop + 38f, Paint(labelPaint).apply { typeface = bodyTypeface; textSize = 7f })

        canvas.drawText(s.pdfRollNo, c2, infoTop + 13f, labelPaint)
        canvas.drawText(result.config.rollNumber.ifBlank { "—" }, c2, infoTop + 26f, valPaint)

        canvas.drawText(s.pdfTotalMarksRule, c3, infoTop + 13f, labelPaint)
        canvas.drawText("${formatMark(result.config.maxMarks)}  (${result.config.formatMarkingRule()})", c3, infoTop + 26f, valPaint)
        canvas.drawText(
            if (ruleOn) s.optionEHeader else "A–D",
            c3,
            infoTop + 38f,
            Paint(labelPaint).apply { typeface = bodyTypeface; textSize = 6.8f }
        )

        canvas.drawText(s.pdfTimeTaken, c4, infoTop + 13f, labelPaint)
        canvas.drawText(formatDuration(result.timeTakenSeconds), c4, infoTop + 26f, valPaint)
        if (result.totalAllowedSeconds > 0) {
            canvas.drawText("${s.pdfOfLabel} ${formatDuration(result.totalAllowedSeconds)}", c4, infoTop + 38f, labelPaint)
        }

        return infoTop + 49f
    }

    private fun drawCompactHeader(
        canvas: Canvas,
        result: EvaluationResult,
        s: AppStrings,
        categoryLabel: String,
        boldTypeface: Typeface,
        pageNo: Int,
        totalPages: Int,
        primaryColor: Int,
        tintColor: Int,
        startY: Float
    ): Float {
        canvas.drawRoundRect(RectF(MARGIN, startY, PAGE_W - MARGIN, startY + 26f), 5f, 5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = tintColor })
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColor; textSize = 9.2f; typeface = boldTypeface }
        canvas.drawText("${result.config.examName} ($categoryLabel) — ${s.pdfContinued}", MARGIN + 10f, startY + 17f, p)
        canvas.drawText("${s.pdfOfText} $pageNo / $totalPages", PAGE_W - MARGIN - 10f, startY + 16f, Paint(p).apply { textAlign = Paint.Align.RIGHT; textSize = 8.2f })
        return startY + 31f
    }

    private fun drawLegend(
        canvas: Canvas,
        s: AppStrings,
        bodyTypeface: Typeface,
        hasKey: Boolean,
        ruleOn: Boolean,
        primaryColor: Int,
        charcoalColor: Int,
        greenColor: Int,
        redColor: Int,
        optionEColor: Int,
        blankOrange: Int,
        mutedText: Int,
        startY: Float
    ): Float {
        val items = mutableListOf<Triple<String, Int, Boolean>>()
        if (hasKey) {
            items += Triple(s.correctLabel, greenColor, true)
            items += Triple(s.wrongLabel, redColor, true)
            items += Triple(s.keyLabel, greenColor, false)
        } else {
            items += Triple(s.attemptedADLabel, charcoalColor, true)
        }
        if (ruleOn) {
            items += Triple(s.pdfELegend, optionEColor, true)
            items += Triple(s.pdfBlankLegend, blankOrange, false)
        } else {
            items += Triple(s.skippedLabel, primaryColor, false)
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = mutedText; textSize = 7.2f; typeface = bodyTypeface }
        var x = MARGIN + 4f
        val cy = startY + 7f
        items.forEach { (label, color, filled) ->
            if (filled) {
                canvas.drawCircle(x + 4f, cy, 3.8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
            } else {
                canvas.drawCircle(x + 4f, cy, 3.8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; style = Paint.Style.STROKE; strokeWidth = 1.3f })
            }
            canvas.drawText(label, x + 11f, cy + 2.5f, textPaint)
            x += 20f + textPaint.measureText(label) + 10f
        }
        return startY + 14f
    }

    private fun drawScorecardBox(
        canvas: Canvas,
        result: EvaluationResult,
        s: AppStrings,
        bodyTypeface: Typeface,
        boldTypeface: Typeface,
        ruleOn: Boolean,
        primaryColor: Int,
        tintColor: Int,
        greenColor: Int,
        redColor: Int,
        optionEColor: Int,
        blankOrange: Int,
        slateText: Int,
        mutedText: Int
    ) {
        val boxTop = PAGE_H - MARGIN - 122f
        val boxBottom = PAGE_H - MARGIN - 10f
        val rect = RectF(MARGIN, boxTop, PAGE_W - MARGIN, boxBottom)
        canvas.drawRoundRect(rect, 7f, 7f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = tintColor })
        canvas.drawRoundRect(rect, 7f, 7f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColor; style = Paint.Style.STROKE; strokeWidth = 1.5f })

        val hdrColor = if (ruleOn && result.isDisqualifiedRisk) redColor else primaryColor
        canvas.drawRect(RectF(MARGIN, boxTop, PAGE_W - MARGIN, boxTop + 21f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = hdrColor })
        val hdrTitle = when {
            ruleOn && result.isDisqualifiedRisk -> s.pdfDisqHeader
            result.hasAnswerKey -> s.pdfScorecardTitle
            else -> s.pdfSummaryHeader
        }
        canvas.drawText(
            hdrTitle,
            MARGIN + 12f,
            boxTop + 14f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 8.2f; typeface = boldTypeface }
        )

        val stats = mutableListOf<Triple<String, String, Int>>()
        if (result.hasAnswerKey) {
            stats += Triple(s.pdfScoreCol, "${formatMark(result.finalScore)}/${formatMark(result.config.maxMarks)}", primaryColor)
            stats += Triple(s.pdfAccuracyCol, "${String.format(Locale.US, "%.1f", result.accuracyPercent)}%", slateText)
            stats += Triple(s.pdfCorrectCol, result.correctCount.toString(), greenColor)
            stats += Triple(s.pdfWrongCol, result.incorrectCount.toString(), redColor)
        } else {
            stats += Triple(s.pdfTotalQsCol, result.config.totalQuestions.toString(), primaryColor)
            stats += Triple(s.pdfADFilledCol, result.attemptedCount.toString(), slateText)
        }
        if (ruleOn) {
            stats += Triple(s.pdfOptionECol, result.markedECount.toString(), optionEColor)
            stats += Triple(s.pdfBlankCol, "${result.blankCount}", if (result.blankCount > 0) blankOrange else greenColor)
        } else if (result.hasAnswerKey) {
            stats += Triple(s.pdfSkippedCol, result.unattemptedCount.toString(), mutedText)
        }

        val cellW = (PAGE_W - 2 * MARGIN - 16f) / stats.size
        stats.forEachIndexed { idx, (label, value, color) ->
            val cx = MARGIN + 8f + idx * cellW + cellW / 2f
            val card = RectF(MARGIN + 8f + idx * cellW + 3f, boxTop + 29f, MARGIN + 8f + (idx + 1) * cellW - 3f, boxBottom - 30f)
            canvas.drawRoundRect(card, 5f, 5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = Color.WHITE })
            canvas.drawText(
                label,
                cx,
                boxTop + 44f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = mutedText; textSize = 6.6f; typeface = boldTypeface; textAlign = Paint.Align.CENTER }
            )
            canvas.drawText(
                value,
                cx,
                boxTop + 65f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; textSize = if (value.length > 7) 10f else 13f; typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD); textAlign = Paint.Align.CENTER }
            )
        }

        val metaLine = buildString {
            append("${s.attemptedADLabel}: ${result.attemptedCount}")
            append("  •  ${s.pdfTimeTaken}: ${formatDuration(result.timeTakenSeconds)}")
            if (result.hasAnswerKey) append("  •  ${s.overallPrefix}: ${String.format(Locale.US, "%.1f", result.overallPercent)}%")
            if (ruleOn && result.blankPenaltyLost > 0.0) append("  •  ${s.blankShortLabel}: -${formatMark(result.blankPenaltyLost)}")
            if (result.marksLostToNegative > 0.0) append("  •  ${s.negShortLabel}: -${formatMark(result.marksLostToNegative)}")
        }
        canvas.drawText(metaLine, PAGE_W / 2f, boxBottom - 11f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = slateText; textSize = 7.4f; typeface = bodyTypeface; textAlign = Paint.Align.CENTER })
    }

    private fun drawCheckInside(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; strokeWidth = 1.4f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
        canvas.drawLine(cx - r * 0.7f, cy, cx - r * 0.15f, cy + r * 0.55f, p)
        canvas.drawLine(cx - r * 0.15f, cy + r * 0.55f, cx + r * 0.75f, cy - r * 0.55f, p)
    }

    private fun drawCrossInside(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; strokeWidth = 1.3f; strokeCap = Paint.Cap.ROUND }
        canvas.drawLine(cx - r, cy - r, cx + r, cy + r, p)
        canvas.drawLine(cx + r, cy - r, cx - r, cy + r, p)
    }
}
