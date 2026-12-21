package com.example.data.ai

import android.util.Log
import com.example.data.model.AiInsightReport
import com.example.data.model.AppLanguage
import com.example.data.model.EvaluationResult
import com.example.data.model.formatDuration
import com.example.data.model.formatMark
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiInsightsService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AiInsightsService {

    private val insightSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(description = "Short 4-7 word performance headline"),
            "summary" to Schema.string(description = "2 sentence overall diagnosis of the attempt"),
            "weakStretchesNote" to Schema.string(description = "Analysis of which question ranges had drops in accuracy or clusters of errors"),
            "guessingPenaltyNote" to Schema.string(description = "Analysis of marks lost to negative marking and blank-question penalty"),
            "timeStrategyNote" to Schema.string(description = "Pacing feedback based on time taken vs allowed and average seconds per question"),
            "eOptionHabitNote" to Schema.string(description = "Feedback on filling Option E (Anuttarit) vs leaving blank questions and disqualification risk under Rajasthan RPSC/RSSB rules"),
            "actionTips" to Schema.array(
                items = Schema.string(description = "One concrete, actionable exam study tip"),
                description = "3 to 4 crisp actionable study tips tailored to this attempt"
            )
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = insightSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun analyzeAttempt(
        result: EvaluationResult,
        language: AppLanguage = AppLanguage.EN
    ): AiInsightReport {
        val stretchSummary = if (result.stretches.isEmpty()) {
            "Not available (answer key skipped)."
        } else {
            result.stretches.joinToString("\n") { s ->
                "- ${s.label}: ${s.correct} correct, ${s.incorrect} wrong, ${s.unattempted} non-attempted (${s.accuracyPercent.toInt()}% accuracy)"
            }
        }

        val wrongQuestions = result.reviews
            .filter { it.status == com.example.data.model.QuestionStatus.INCORRECT }
            .take(30)
            .joinToString(", ") { "Q${it.questionNumber}" }
            .ifBlank { "None" }

        val flaggedCount = result.markedForReview.size
        val flaggedWrong = result.reviews.count {
            it.wasFlagged && it.status == com.example.data.model.QuestionStatus.INCORRECT
        }

        val ruleInfo = if (result.config.fifthOptionRuleEnabled) {
            "ON (E = Anuttarit / Not Attempted; Marked E: ${result.markedECount}; Blank Penalty Risk: ${result.blankCount} (${String.format(java.util.Locale.US, "%.1f", result.blankPercent)}%); Disqualified Risk (>10% blank): ${result.isDisqualifiedRisk}; E-Option Habit Score: ${String.format(java.util.Locale.US, "%.0f", result.eOptionHabitScore)}%; Blank Penalty Lost: -${formatMark(result.blankPenaltyLost)})"
        } else {
            "OFF"
        }

        val languageInstruction = if (language == AppLanguage.HI) {
            "IMPORTANT: Write ALL JSON string values (headline, summary, weakStretchesNote, guessingPenaltyNote, timeStrategyNote, eOptionHabitNote, and every item in actionTips) in natural, clear Hindi using Devanagari script (keep exam acronyms like RPSC, RSSB, CET, REET, RAS, OMR, Q1-Q25 in standard form). Do NOT use Hinglish/Roman Hindi."
        } else {
            "IMPORTANT: Write all JSON string values in clear, natural English."
        }

        val prompt = """
            You are an expert competitive exam coach specializing in Rajasthan RPSC/RSSB exams (CET, REET, RAS Prelims, Patwari, VDO, LDC) as well as SSC, NEET, and JEE.
            Be direct, encouraging, quantitative, and practical.
            $languageInstruction

            Category: ${result.config.examCategory.badge}
            Exam: ${result.config.examName} (${result.config.subject})
            Questions: ${result.config.totalQuestions} (${result.config.optionsCount} options)
            Marking Scheme: ${result.config.formatMarkingRule()}
            5th Option Rule (Option E): $ruleInfo
            Has Official Answer Key: ${result.hasAnswerKey}
            Final Score: ${formatMark(result.finalScore)} / ${formatMark(result.config.maxMarks)} (${String.format(java.util.Locale.US, "%.1f", result.overallPercent)}%)
            Accuracy: ${String.format(java.util.Locale.US, "%.1f", result.accuracyPercent)}%
            Attempted (A-D): ${result.attemptedCount} | Correct: ${result.correctCount} | Incorrect: ${result.incorrectCount} | Marked E: ${result.markedECount} | Blank: ${result.blankCount}
            Marks Gained: +${formatMark(result.marksGained)} | Negative Penalty: -${formatMark(result.marksLostToNegative)} | Blank Penalty: -${formatMark(result.blankPenaltyLost)}
            Time Taken: ${formatDuration(result.timeTakenSeconds)} (Allowed: ${if (result.totalAllowedSeconds > 0) formatDuration(result.totalAllowedSeconds) else "Untimed"})
            Average Time per Question: ${String.format(java.util.Locale.US, "%.1f", result.avgSecondsPerQuestion)}s
            Flagged for Review: $flaggedCount (of which wrong: $flaggedWrong)
            Wrong Question Numbers (sample): $wrongQuestions

            Stretch-by-Stretch Performance:
            $stretchSummary

            Provide a crisp, tailored analysis covering weak stretches, negative & blank penalty impact, E-option habit compliance (if rule is ON), pacing strategy, and 3-4 concise actionable study tips.
        """.trimIndent()

        val jsonString = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty response.")
        }

        val json = JSONObject(jsonString)
        val tipsArray = json.optJSONArray("actionTips")
        val tips = if (tipsArray != null) {
            (0 until tipsArray.length()).mapNotNull { i ->
                tipsArray.optString(i).takeIf { it.isNotBlank() }
            }
        } else emptyList()

        return AiInsightReport(
            headline = json.optString("headline", "Performance Breakdown"),
            summary = json.optString("summary"),
            weakStretchesNote = json.optString("weakStretchesNote"),
            guessingPenaltyNote = json.optString("guessingPenaltyNote"),
            timeStrategyNote = json.optString("timeStrategyNote"),
            eOptionHabitNote = json.optString("eOptionHabitNote"),
            actionTips = tips
        )
    }
}
