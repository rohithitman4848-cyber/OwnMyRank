package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.model.AppLanguage
import com.example.data.model.EvaluationResult
import com.example.data.model.ExamCategory
import com.example.data.model.formatDuration
import com.example.data.model.formatMark
import com.example.data.model.stringsFor
import java.io.File
import java.util.Locale

object ShareHelper {

    fun buildSummaryText(
        result: EvaluationResult,
        language: AppLanguage = AppLanguage.EN
    ): String {
        val cfg = result.config
        val ruleOn = cfg.fifthOptionRuleEnabled && cfg.optionsCount == 5
        val s = stringsFor(language)
        val catLabel = if (cfg.examCategory == ExamCategory.RAJASTHAN) s.pdfCategoryRaj else s.pdfCategoryOther
        return if (language == AppLanguage.HI) {
            buildString {
                appendLine("Own My Rank — OMR")
                appendLine("परीक्षा: ${cfg.examName}")
                appendLine("श्रेणी: $catLabel")
                if (cfg.subject.isNotBlank()) appendLine("विषय: ${cfg.subject}")
                if (cfg.studentName.isNotBlank()) {
                    val roll = if (cfg.rollNumber.isNotBlank()) " (रोल नं.: ${cfg.rollNumber})" else ""
                    appendLine("अभ्यर्थी: ${cfg.studentName}$roll")
                }
                appendLine("----------------------------")
                if (result.hasAnswerKey) {
                    appendLine("अंक: ${formatMark(result.finalScore)} / ${formatMark(cfg.maxMarks)} (${String.format(Locale.US, "%.1f", result.overallPercent)}%)")
                    appendLine("सटीकता: ${String.format(Locale.US, "%.1f", result.accuracyPercent)}%")
                    appendLine("सही: ${result.correctCount} | गलत: ${result.incorrectCount}")
                    if (ruleOn) {
                        appendLine("विकल्प 'E' (अनुत्तरित): ${result.markedECount} | खाली: ${result.blankCount}")
                        if (result.blankPenaltyLost > 0.0) {
                            appendLine("खाली प्रश्न कटौती: -${formatMark(result.blankPenaltyLost)}")
                        }
                        if (result.isDisqualifiedRisk) {
                            appendLine("चेतावनी: अयोग्यता का खतरा (10% से अधिक प्रश्न खाली!)")
                        }
                    } else {
                        appendLine("छोड़े गए प्रश्न: ${result.unattemptedCount}")
                    }
                    if (result.marksLostToNegative > 0.0) {
                        appendLine("नेगेटिव कटौती: -${formatMark(result.marksLostToNegative)}")
                    }
                } else {
                    appendLine("हल प्रश्न (A-D): ${result.attemptedCount} / ${cfg.totalQuestions}")
                    if (ruleOn) {
                        appendLine("विकल्प 'E' (अनुत्तरित): ${result.markedECount} | खाली: ${result.blankCount}")
                    } else {
                        appendLine("छोड़े गए प्रश्न: ${result.unattemptedCount}")
                    }
                }
                appendLine("लिया गया समय: ${formatDuration(result.timeTakenSeconds)}")
                append("नियम: ${cfg.formatMarkingRule()}${if (ruleOn) " • 5वां विकल्प नियम चालू" else ""}")
            }
        } else {
            buildString {
                appendLine("Own My Rank — OMR")
                appendLine("Exam: ${cfg.examName}")
                appendLine("Category: $catLabel")
                if (cfg.subject.isNotBlank()) appendLine("Subject: ${cfg.subject}")
                if (cfg.studentName.isNotBlank()) {
                    val roll = if (cfg.rollNumber.isNotBlank()) " (Roll: ${cfg.rollNumber})" else ""
                    appendLine("Student: ${cfg.studentName}$roll")
                }
                appendLine("----------------------------")
                if (result.hasAnswerKey) {
                    appendLine("Score: ${formatMark(result.finalScore)} / ${formatMark(cfg.maxMarks)} (${String.format(Locale.US, "%.1f", result.overallPercent)}%)")
                    appendLine("Accuracy: ${String.format(Locale.US, "%.1f", result.accuracyPercent)}%")
                    appendLine("Correct: ${result.correctCount} | Wrong: ${result.incorrectCount}")
                    if (ruleOn) {
                        appendLine("Marked 'E' (Anuttarit): ${result.markedECount} | Blank: ${result.blankCount}")
                        if (result.blankPenaltyLost > 0.0) {
                            appendLine("Blank Penalty: -${formatMark(result.blankPenaltyLost)}")
                        }
                        if (result.isDisqualifiedRisk) {
                            appendLine("ALERT: Disqualification Risk (>10% questions blank!)")
                        }
                    } else {
                        appendLine("Unattempted: ${result.unattemptedCount}")
                    }
                    if (result.marksLostToNegative > 0.0) {
                        appendLine("Negative Penalty: -${formatMark(result.marksLostToNegative)}")
                    }
                } else {
                    appendLine("Attempted (A-D): ${result.attemptedCount} / ${cfg.totalQuestions}")
                    if (ruleOn) {
                        appendLine("Marked 'E': ${result.markedECount} | Blank: ${result.blankCount}")
                    } else {
                        appendLine("Unattempted: ${result.unattemptedCount}")
                    }
                }
                appendLine("Time Taken: ${formatDuration(result.timeTakenSeconds)}")
                append("Rule: ${cfg.formatMarkingRule()}${if (ruleOn) " • 5th Option ON" else ""}")
            }
        }
    }

    fun copyToClipboard(context: Context, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("OMR Result", text))
    }

    fun shareText(context: Context, text: String, preferWhatsApp: Boolean = false) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            if (preferWhatsApp) {
                setPackage("com.whatsapp")
            }
        }
        val launched = runCatching {
            if (preferWhatsApp) {
                context.startActivity(sendIntent)
            } else {
                context.startActivity(Intent.createChooser(sendIntent, "Share OMR Result"))
            }
        }.isSuccess

        if (!launched && preferWhatsApp) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(fallback, "Share OMR Result"))
        }
    }

    fun sharePdf(context: Context, pdfFile: File, title: String) {
        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, pdfFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Save or Share OMR PDF"))
    }
}
