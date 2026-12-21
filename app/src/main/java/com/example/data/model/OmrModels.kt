package com.example.data.model

import com.example.ui.theme.OmrThemeId
import kotlin.math.abs
import kotlin.math.roundToInt

enum class AppScreen {
    SETUP,
    SHEET,
    RESULT,
    HISTORY
}

enum class ExamCategory(val label: String, val badge: String) {
    RAJASTHAN("Rajasthan (RPSC/RSSB)", "Rajasthan RPSC/RSSB"),
    OTHER("Other Exams", "National / Other")
}

enum class TimerMode(val label: String, val subtitle: String) {
    COUNTDOWN("Countdown", "Timed exam"),
    STOPWATCH("Stopwatch", "Track elapsed"),
    PRACTICE("No Timer", "Free practice")
}

data class ExamPreset(
    val id: String,
    val category: ExamCategory,
    val title: String,
    val subtitle: String,
    val examName: String,
    val subject: String,
    val totalQuestions: Int,
    val optionsCount: Int,
    val marksPerCorrect: Double,
    val negativeMarks: Double,
    val timerMinutes: Int,
    val fifthOptionRuleEnabled: Boolean,
    val defaultTheme: OmrThemeId
)

object ExamPresets {
    val rajasthanPresets = listOf(
        ExamPreset(
            id = "cet",
            category = ExamCategory.RAJASTHAN,
            title = "CET (Grad / 12th)",
            subtitle = "150 Qs • A–E • +2 / No Neg • 180m",
            examName = "RSSB CET",
            subject = "Rajasthan GK, Maths & Reasoning",
            totalQuestions = 150,
            optionsCount = 5,
            marksPerCorrect = 2.0,
            negativeMarks = 0.0,
            timerMinutes = 180,
            fifthOptionRuleEnabled = true,
            defaultTheme = OmrThemeId.CLASSIC_RED
        ),
        ExamPreset(
            id = "reet",
            category = ExamCategory.RAJASTHAN,
            title = "REET (Level 1 / 2)",
            subtitle = "150 Qs • A–E • +1 / No Neg • 150m",
            examName = "REET",
            subject = "CDP, Language & Subject",
            totalQuestions = 150,
            optionsCount = 5,
            marksPerCorrect = 1.0,
            negativeMarks = 0.0,
            timerMinutes = 150,
            fifthOptionRuleEnabled = true,
            defaultTheme = OmrThemeId.ROYAL_BLUE
        ),
        ExamPreset(
            id = "ras_pre",
            category = ExamCategory.RAJASTHAN,
            title = "RAS Prelims",
            subtitle = "150 Qs • A–E • +1.33 / -0.44 • 180m",
            examName = "RPSC RAS Prelims",
            subject = "General Knowledge & Science",
            totalQuestions = 150,
            optionsCount = 5,
            marksPerCorrect = 1.33,
            negativeMarks = 0.44,
            timerMinutes = 180,
            fifthOptionRuleEnabled = true,
            defaultTheme = OmrThemeId.CLASSIC_RED
        ),
        ExamPreset(
            id = "patwari_vdo_ldc",
            category = ExamCategory.RAJASTHAN,
            title = "Patwari / VDO / LDC",
            subtitle = "150 Qs • A–E • +2 / -0.66 • 180m",
            examName = "RSSB Patwari / VDO / LDC",
            subject = "General Paper (Editable)",
            totalQuestions = 150,
            optionsCount = 5,
            marksPerCorrect = 2.0,
            negativeMarks = 0.66,
            timerMinutes = 180,
            fifthOptionRuleEnabled = true,
            defaultTheme = OmrThemeId.FOREST_GREEN
        ),
        ExamPreset(
            id = "custom_raj",
            category = ExamCategory.RAJASTHAN,
            title = "Custom Rajasthan",
            subtitle = "Configure any RPSC / RSSB paper",
            examName = "Rajasthan Practice Paper",
            subject = "RPSC / RSSB Mock",
            totalQuestions = 100,
            optionsCount = 5,
            marksPerCorrect = 2.0,
            negativeMarks = 0.66,
            timerMinutes = 120,
            fifthOptionRuleEnabled = true,
            defaultTheme = OmrThemeId.SLEEK_SLATE
        )
    )

    val otherPresets = listOf(
        ExamPreset(
            id = "ssc",
            category = ExamCategory.OTHER,
            title = "SSC CGL / CHSL",
            subtitle = "100 Qs • A–D • +2 / -0.5 • 60m",
            examName = "SSC CGL Mock",
            subject = "Tier 1 General",
            totalQuestions = 100,
            optionsCount = 4,
            marksPerCorrect = 2.0,
            negativeMarks = 0.5,
            timerMinutes = 60,
            fifthOptionRuleEnabled = false,
            defaultTheme = OmrThemeId.ROYAL_BLUE
        ),
        ExamPreset(
            id = "neet",
            category = ExamCategory.OTHER,
            title = "NEET UG",
            subtitle = "180 Qs • A–D • +4 / -1 • 180m",
            examName = "NEET UG Mock",
            subject = "Physics, Chemistry & Biology",
            totalQuestions = 180,
            optionsCount = 4,
            marksPerCorrect = 4.0,
            negativeMarks = 1.0,
            timerMinutes = 180,
            fifthOptionRuleEnabled = false,
            defaultTheme = OmrThemeId.CLASSIC_RED
        ),
        ExamPreset(
            id = "jee",
            category = ExamCategory.OTHER,
            title = "JEE Main",
            subtitle = "75 Qs • A–D • +4 / -1 • 180m",
            examName = "JEE Main Mock",
            subject = "Physics, Chemistry & Maths",
            totalQuestions = 75,
            optionsCount = 4,
            marksPerCorrect = 4.0,
            negativeMarks = 1.0,
            timerMinutes = 180,
            fifthOptionRuleEnabled = false,
            defaultTheme = OmrThemeId.FOREST_GREEN
        ),
        ExamPreset(
            id = "ctet",
            category = ExamCategory.OTHER,
            title = "CTET",
            subtitle = "150 Qs • A–D • +1 / No Neg • 150m",
            examName = "CTET Paper",
            subject = "Pedagogy & Subjects",
            totalQuestions = 150,
            optionsCount = 4,
            marksPerCorrect = 1.0,
            negativeMarks = 0.0,
            timerMinutes = 150,
            fifthOptionRuleEnabled = false,
            defaultTheme = OmrThemeId.SLEEK_SLATE
        ),
        ExamPreset(
            id = "custom_other",
            category = ExamCategory.OTHER,
            title = "Custom Exam",
            subtitle = "Configure any national/state exam",
            examName = "Practice Mock Test",
            subject = "General",
            totalQuestions = 50,
            optionsCount = 4,
            marksPerCorrect = 1.0,
            negativeMarks = 0.25,
            timerMinutes = 60,
            fifthOptionRuleEnabled = false,
            defaultTheme = OmrThemeId.ROYAL_BLUE
        )
    )
}

data class ExamConfig(
    val examCategory: ExamCategory = ExamCategory.RAJASTHAN,
    val selectedPresetId: String = "cet",
    val examName: String = "RSSB CET",
    val subject: String = "Rajasthan GK, Maths & Reasoning",
    val paperCode: String = "SET-A",
    val studentName: String = "",
    val rollNumber: String = "",
    val totalQuestions: Int = 150,
    val optionsCount: Int = 5, // 4 (A-D) or 5 (A-E)
    val marksPerCorrect: Double = 2.0,
    val negativeMarks: Double = 0.0, // stored as positive penalty magnitude
    val timerMode: TimerMode = TimerMode.COUNTDOWN,
    val timerMinutes: Int = 180,
    val extraTenMinutesForE: Boolean = false,
    val fifthOptionRuleEnabled: Boolean = true,
    val blankPenaltyEnabled: Boolean = true, // optional 1/3rd penalty on blank (non-E) Qs
    val themeId: OmrThemeId = OmrThemeId.CLASSIC_RED,
    val strictMode: Boolean = false
) {
    val maxMarks: Double
        get() = totalQuestions * marksPerCorrect

    val effectiveTimerMinutes: Int
        get() = timerMinutes + if (fifthOptionRuleEnabled && extraTenMinutesForE) 10 else 0

    val blankPenaltyPerQuestion: Double
        get() = marksPerCorrect / 3.0

    val optionLabels: List<String>
        get() = if (optionsCount == 5) listOf("A", "B", "C", "D", "E") else listOf("A", "B", "C", "D")

    val keyOptionLabels: List<String>
        get() = listOf("A", "B", "C", "D") + if (optionsCount == 5 && !fifthOptionRuleEnabled) listOf("E") else emptyList()

    fun formatMarkingRule(): String {
        val pos = formatMark(marksPerCorrect)
        val neg = if (negativeMarks <= 0.0) "No Neg." else "-${formatMark(negativeMarks)}"
        return "+$pos / $neg"
    }

    fun applyPreset(preset: ExamPreset): ExamConfig = copy(
        examCategory = preset.category,
        selectedPresetId = preset.id,
        examName = preset.examName,
        subject = preset.subject,
        totalQuestions = preset.totalQuestions,
        optionsCount = preset.optionsCount,
        marksPerCorrect = preset.marksPerCorrect,
        negativeMarks = preset.negativeMarks,
        timerMode = TimerMode.COUNTDOWN,
        timerMinutes = preset.timerMinutes,
        fifthOptionRuleEnabled = preset.fifthOptionRuleEnabled,
        blankPenaltyEnabled = preset.fifthOptionRuleEnabled,
        themeId = preset.defaultTheme
    )
}

enum class QuestionStatus {
    CORRECT,
    INCORRECT,
    MARKED_E,      // Intentionally bubbled E (Anuttarit / Not Attempted)
    BLANK,         // Completely blank (Penalty / Disqualification Risk under 5th-option rule)
    UNATTEMPTED,   // Normal unattempted when 5th-option rule is OFF
    MARKED_ONLY    // Answer key skipped (user chose A-D)
}

data class QuestionReview(
    val questionNumber: Int,
    val userAnswer: String?,
    val correctAnswer: String?,
    val status: QuestionStatus,
    val marksAwarded: Double,
    val wasFlagged: Boolean
)

data class StretchAccuracy(
    val label: String,
    val startQ: Int,
    val endQ: Int,
    val correct: Int,
    val incorrect: Int,
    val unattempted: Int,
    val accuracyPercent: Double
)

data class EvaluationResult(
    val attemptId: Long = 0L,
    val config: ExamConfig,
    val answers: Map<Int, String>,
    val answerKey: Map<Int, String>,
    val markedForReview: Set<Int>,
    val timeTakenSeconds: Long,
    val totalAllowedSeconds: Long,
    val hasAnswerKey: Boolean,
    val completedAtMillis: Long,
    val finalScore: Double,
    val correctCount: Int,
    val incorrectCount: Int,
    val markedECount: Int,
    val blankCount: Int,          // completely unmarked Qs
    val unattemptedCount: Int,    // markedE + blank (or just blank when rule OFF)
    val attemptedCount: Int,      // A-D (or A-E if 5th-option rule OFF)
    val marksGained: Double,
    val marksLostToNegative: Double,
    val blankPenaltyLost: Double,
    val blankPercent: Double,
    val isDisqualifiedRisk: Boolean,
    val eOptionHabitScore: Double, // % of non-attempted questions safely marked with E
    val accuracyPercent: Double,
    val overallPercent: Double,
    val avgSecondsPerQuestion: Double,
    val reviews: List<QuestionReview>,
    val stretches: List<StretchAccuracy>,
    val aiInsightText: String? = null
)

data class AiInsightReport(
    val headline: String,
    val summary: String,
    val weakStretchesNote: String,
    val guessingPenaltyNote: String,
    val timeStrategyNote: String,
    val eOptionHabitNote: String = "",
    val actionTips: List<String>
)

sealed interface AiInsightUiState {
    data object Idle : AiInsightUiState
    data object Loading : AiInsightUiState
    data class Success(val report: AiInsightReport) : AiInsightUiState
    data class Error(val message: String) : AiInsightUiState
}

fun formatMark(value: Double): String {
    val rounded = (value * 100.0).roundToInt() / 100.0
    return if (abs(rounded - rounded.roundToInt()) < 0.001) {
        rounded.roundToInt().toString()
    } else {
        String.format(java.util.Locale.US, "%.2f", rounded).trimEnd('0').trimEnd('.')
    }
}

fun formatDuration(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val hrs = safe / 3600
    val mins = (safe % 3600) / 60
    val secs = safe % 60
    return if (hrs > 0) {
        String.format(java.util.Locale.US, "%d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format(java.util.Locale.US, "%02d:%02d", mins, secs)
    }
}

object EvaluationCalculator {
    fun evaluate(
        config: ExamConfig,
        answers: Map<Int, String>,
        answerKey: Map<Int, String>,
        markedForReview: Set<Int>,
        timeTakenSeconds: Long,
        completedAtMillis: Long = System.currentTimeMillis(),
        attemptId: Long = 0L,
        aiInsightText: String? = null,
        applyBlankPenaltyOverride: Boolean? = null
    ): EvaluationResult {
        val ruleOn = config.fifthOptionRuleEnabled && config.optionsCount == 5
        val applyBlankPenalty = ruleOn && (applyBlankPenaltyOverride ?: config.blankPenaltyEnabled)
        val effectiveConfig = config.copy(blankPenaltyEnabled = applyBlankPenaltyOverride ?: config.blankPenaltyEnabled)

        val hasKey = answerKey.isNotEmpty()
        var correct = 0
        var incorrect = 0
        var markedE = 0
        var blank = 0
        var attemptedAD = 0
        val reviews = mutableListOf<QuestionReview>()

        val blankPenaltyPerQ = if (applyBlankPenalty) effectiveConfig.blankPenaltyPerQuestion else 0.0

        for (q in 1..effectiveConfig.totalQuestions) {
            val userAns = answers[q]?.uppercase()
            val keyAns = answerKey[q]?.uppercase()
            val flagged = q in markedForReview

            if (ruleOn && userAns == "E") {
                markedE++
                reviews += QuestionReview(
                    questionNumber = q,
                    userAnswer = "E",
                    correctAnswer = keyAns,
                    status = QuestionStatus.MARKED_E,
                    marksAwarded = 0.0,
                    wasFlagged = flagged
                )
                continue
            }

            if (userAns == null) {
                blank++
                reviews += QuestionReview(
                    questionNumber = q,
                    userAnswer = null,
                    correctAnswer = keyAns,
                    status = if (ruleOn) QuestionStatus.BLANK else QuestionStatus.UNATTEMPTED,
                    marksAwarded = if (ruleOn && applyBlankPenalty) -blankPenaltyPerQ else 0.0,
                    wasFlagged = flagged
                )
                continue
            }

            attemptedAD++
            if (!hasKey || keyAns == null) {
                reviews += QuestionReview(
                    questionNumber = q,
                    userAnswer = userAns,
                    correctAnswer = keyAns,
                    status = QuestionStatus.MARKED_ONLY,
                    marksAwarded = 0.0,
                    wasFlagged = flagged
                )
            } else if (userAns == keyAns) {
                correct++
                reviews += QuestionReview(
                    questionNumber = q,
                    userAnswer = userAns,
                    correctAnswer = keyAns,
                    status = QuestionStatus.CORRECT,
                    marksAwarded = effectiveConfig.marksPerCorrect,
                    wasFlagged = flagged
                )
            } else {
                incorrect++
                reviews += QuestionReview(
                    questionNumber = q,
                    userAnswer = userAns,
                    correctAnswer = keyAns,
                    status = QuestionStatus.INCORRECT,
                    marksAwarded = -effectiveConfig.negativeMarks,
                    wasFlagged = flagged
                )
            }
        }

        val marksGained = correct * effectiveConfig.marksPerCorrect
        val marksLostNeg = incorrect * effectiveConfig.negativeMarks
        val blankPenaltyLost = if (ruleOn && applyBlankPenalty) blank * blankPenaltyPerQ else 0.0
        val finalScore = marksGained - marksLostNeg - blankPenaltyLost

        val totalQ = effectiveConfig.totalQuestions.coerceAtLeast(1)
        val blankPercent = (blank.toDouble() / totalQ.toDouble()) * 100.0
        val disqualifiedRisk = ruleOn && blankPercent > 10.0

        val nonAttemptedTotal = markedE + blank
        val eHabitScore = if (!ruleOn) 100.0
        else if (nonAttemptedTotal == 0) 100.0
        else (markedE.toDouble() / nonAttemptedTotal.toDouble()) * 100.0

        val gradedAttempted = correct + incorrect
        val accuracy = if (hasKey && gradedAttempted > 0) {
            (correct.toDouble() / gradedAttempted.toDouble()) * 100.0
        } else 0.0
        val overallPercent = if (hasKey && effectiveConfig.maxMarks > 0.0) {
            (finalScore / effectiveConfig.maxMarks) * 100.0
        } else 0.0
        val totalBubbled = attemptedAD + markedE
        val avgPerQ = if (totalBubbled > 0) timeTakenSeconds.toDouble() / totalBubbled.toDouble() else 0.0

        val totalAllowedSeconds = if (effectiveConfig.timerMode == TimerMode.COUNTDOWN) {
            effectiveConfig.effectiveTimerMinutes * 60L
        } else 0L

        val stretchSize = when {
            effectiveConfig.totalQuestions <= 30 -> 5
            effectiveConfig.totalQuestions <= 60 -> 10
            effectiveConfig.totalQuestions <= 120 -> 20
            else -> 25
        }
        val stretches = mutableListOf<StretchAccuracy>()
        if (hasKey) {
            var start = 1
            while (start <= effectiveConfig.totalQuestions) {
                val end = (start + stretchSize - 1).coerceAtMost(effectiveConfig.totalQuestions)
                val slice = reviews.subList(start - 1, end)
                val c = slice.count { it.status == QuestionStatus.CORRECT }
                val w = slice.count { it.status == QuestionStatus.INCORRECT }
                val u = slice.count {
                    it.status == QuestionStatus.UNATTEMPTED ||
                        it.status == QuestionStatus.MARKED_E ||
                        it.status == QuestionStatus.BLANK
                }
                val acc = if (c + w > 0) (c.toDouble() / (c + w)) * 100.0 else 0.0
                stretches += StretchAccuracy(
                    label = "Q$start-$end",
                    startQ = start,
                    endQ = end,
                    correct = c,
                    incorrect = w,
                    unattempted = u,
                    accuracyPercent = acc
                )
                start = end + 1
            }
        }

        return EvaluationResult(
            attemptId = attemptId,
            config = effectiveConfig,
            answers = answers,
            answerKey = answerKey,
            markedForReview = markedForReview,
            timeTakenSeconds = timeTakenSeconds,
            totalAllowedSeconds = totalAllowedSeconds,
            hasAnswerKey = hasKey,
            completedAtMillis = completedAtMillis,
            finalScore = finalScore,
            correctCount = correct,
            incorrectCount = incorrect,
            markedECount = markedE,
            blankCount = blank,
            unattemptedCount = nonAttemptedTotal,
            attemptedCount = attemptedAD,
            marksGained = marksGained,
            marksLostToNegative = marksLostNeg,
            blankPenaltyLost = blankPenaltyLost,
            blankPercent = blankPercent,
            isDisqualifiedRisk = disqualifiedRisk,
            eOptionHabitScore = eHabitScore,
            accuracyPercent = accuracy,
            overallPercent = overallPercent,
            avgSecondsPerQuestion = avgPerQ,
            reviews = reviews,
            stretches = stretches,
            aiInsightText = aiInsightText
        )
    }
}
