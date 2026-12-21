package com.example.data.local

import android.content.Context
import com.example.data.model.AiInsightReport
import com.example.data.model.AppLanguage
import com.example.data.model.EvaluationCalculator
import com.example.data.model.EvaluationResult
import com.example.data.model.ExamCategory
import com.example.data.model.ExamConfig
import com.example.data.model.TimerMode
import com.example.ui.theme.OmrThemeId
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

data class PersistedActiveSession(
    val config: ExamConfig,
    val answers: Map<Int, String>,
    val markedForReview: Set<Int>,
    val elapsedSeconds: Long,
    val remainingSeconds: Long,
    val updatedAtMillis: Long
)

class OmrRepository(
    context: Context,
    private val dao: OmrDao = OmrDatabase.getInstance(context).omrDao()
) {
    private val prefs = context.getSharedPreferences("omr_ui_prefs", Context.MODE_PRIVATE)

    val attempts: Flow<List<OmrAttemptEntity>> = dao.observeAttempts()
    val activeSession: Flow<ActiveSessionEntity?> = dao.observeActiveSession()

    fun isDarkMode(): Boolean = prefs.getBoolean("dark_mode", false)
    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean("dark_mode", enabled).apply()
    }

    fun isSoundEnabled(): Boolean = prefs.getBoolean("sound_enabled", true)
    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("sound_enabled", enabled).apply()
    }

    fun getLastThemeId(): OmrThemeId {
        val raw = prefs.getString("last_theme_id", OmrThemeId.CLASSIC_RED.name)
        return runCatching { OmrThemeId.valueOf(raw ?: "") }.getOrDefault(OmrThemeId.CLASSIC_RED)
    }

    fun setLastThemeId(themeId: OmrThemeId) {
        prefs.edit().putString("last_theme_id", themeId.name).apply()
    }

    fun getLanguage(): AppLanguage {
        val code = prefs.getString("app_language", AppLanguage.EN.code)
        return AppLanguage.entries.firstOrNull { it.code == code } ?: AppLanguage.EN
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString("app_language", language.code).apply()
    }

    suspend fun saveActiveSession(
        config: ExamConfig,
        answers: Map<Int, String>,
        marked: Set<Int>,
        elapsedSeconds: Long,
        remainingSeconds: Long
    ) {
        dao.saveActiveSession(
            ActiveSessionEntity(
                id = 1,
                examCategory = config.examCategory.name,
                examName = config.examName,
                subject = config.subject,
                paperCode = config.paperCode,
                studentName = config.studentName,
                rollNumber = config.rollNumber,
                totalQuestions = config.totalQuestions,
                optionsCount = config.optionsCount,
                marksPerCorrect = config.marksPerCorrect,
                negativeMarks = config.negativeMarks,
                timerMode = config.timerMode.name,
                timerMinutes = config.timerMinutes,
                extraTenMinutesForE = config.extraTenMinutesForE,
                fifthOptionRuleEnabled = config.fifthOptionRuleEnabled,
                blankPenaltyEnabled = config.blankPenaltyEnabled,
                themeId = config.themeId.name,
                strictMode = config.strictMode,
                answersJson = encodeAnswerMap(answers),
                markedJson = encodeIntSet(marked),
                elapsedSeconds = elapsedSeconds,
                remainingSeconds = remainingSeconds,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearActiveSession() = dao.clearActiveSession()

    suspend fun saveAttempt(result: EvaluationResult): Long {
        val entity = OmrAttemptEntity(
            id = result.attemptId,
            examCategory = result.config.examCategory.name,
            examName = result.config.examName,
            subject = result.config.subject,
            paperCode = result.config.paperCode,
            studentName = result.config.studentName,
            rollNumber = result.config.rollNumber,
            totalQuestions = result.config.totalQuestions,
            optionsCount = result.config.optionsCount,
            marksPerCorrect = result.config.marksPerCorrect,
            negativeMarks = result.config.negativeMarks,
            timerMode = result.config.timerMode.name,
            timerMinutes = result.config.timerMinutes,
            extraTenMinutesForE = result.config.extraTenMinutesForE,
            fifthOptionRuleEnabled = result.config.fifthOptionRuleEnabled,
            blankPenaltyEnabled = result.config.blankPenaltyEnabled,
            themeId = result.config.themeId.name,
            strictMode = result.config.strictMode,
            answersJson = encodeAnswerMap(result.answers),
            answerKeyJson = encodeAnswerMap(result.answerKey),
            markedJson = encodeIntSet(result.markedForReview),
            timeTakenSeconds = result.timeTakenSeconds,
            finalScore = result.finalScore,
            maxMarks = result.config.maxMarks,
            accuracyPercent = result.accuracyPercent,
            correctCount = result.correctCount,
            incorrectCount = result.incorrectCount,
            markedECount = result.markedECount,
            blankCount = result.blankCount,
            blankPenaltyLost = result.blankPenaltyLost,
            unattemptedCount = result.unattemptedCount,
            hasAnswerKey = result.hasAnswerKey,
            aiInsightJson = result.aiInsightText,
            completedAtMillis = result.completedAtMillis
        )
        return dao.insertAttempt(entity)
    }

    suspend fun updateAttemptInsight(attemptId: Long, report: AiInsightReport) {
        if (attemptId <= 0L) return
        val json = encodeInsight(report)
        dao.updateAttemptInsight(attemptId, json)
    }

    suspend fun deleteAttempt(id: Long) = dao.deleteAttempt(id)

    fun toPersistedSession(entity: ActiveSessionEntity): PersistedActiveSession {
        return PersistedActiveSession(
            config = ExamConfig(
                examCategory = runCatching { ExamCategory.valueOf(entity.examCategory) }.getOrDefault(ExamCategory.RAJASTHAN),
                examName = entity.examName,
                subject = entity.subject,
                paperCode = entity.paperCode,
                studentName = entity.studentName,
                rollNumber = entity.rollNumber,
                totalQuestions = entity.totalQuestions,
                optionsCount = entity.optionsCount,
                marksPerCorrect = entity.marksPerCorrect,
                negativeMarks = entity.negativeMarks,
                timerMode = runCatching { TimerMode.valueOf(entity.timerMode) }.getOrDefault(TimerMode.COUNTDOWN),
                timerMinutes = entity.timerMinutes,
                extraTenMinutesForE = entity.extraTenMinutesForE,
                fifthOptionRuleEnabled = entity.fifthOptionRuleEnabled,
                blankPenaltyEnabled = entity.blankPenaltyEnabled,
                themeId = runCatching { OmrThemeId.valueOf(entity.themeId) }.getOrDefault(OmrThemeId.CLASSIC_RED),
                strictMode = entity.strictMode
            ),
            answers = decodeAnswerMap(entity.answersJson),
            markedForReview = decodeIntSet(entity.markedJson),
            elapsedSeconds = entity.elapsedSeconds,
            remainingSeconds = entity.remainingSeconds,
            updatedAtMillis = entity.updatedAtMillis
        )
    }

    fun toEvaluationResult(entity: OmrAttemptEntity): EvaluationResult {
        val config = ExamConfig(
            examCategory = runCatching { ExamCategory.valueOf(entity.examCategory) }.getOrDefault(ExamCategory.RAJASTHAN),
            examName = entity.examName,
            subject = entity.subject,
            paperCode = entity.paperCode,
            studentName = entity.studentName,
            rollNumber = entity.rollNumber,
            totalQuestions = entity.totalQuestions,
            optionsCount = entity.optionsCount,
            marksPerCorrect = entity.marksPerCorrect,
            negativeMarks = entity.negativeMarks,
            timerMode = runCatching { TimerMode.valueOf(entity.timerMode) }.getOrDefault(TimerMode.COUNTDOWN),
            timerMinutes = entity.timerMinutes,
            extraTenMinutesForE = entity.extraTenMinutesForE,
            fifthOptionRuleEnabled = entity.fifthOptionRuleEnabled,
            blankPenaltyEnabled = entity.blankPenaltyEnabled,
            themeId = runCatching { OmrThemeId.valueOf(entity.themeId) }.getOrDefault(OmrThemeId.CLASSIC_RED),
            strictMode = entity.strictMode
        )
        return EvaluationCalculator.evaluate(
            config = config,
            answers = decodeAnswerMap(entity.answersJson),
            answerKey = decodeAnswerMap(entity.answerKeyJson),
            markedForReview = decodeIntSet(entity.markedJson),
            timeTakenSeconds = entity.timeTakenSeconds,
            completedAtMillis = entity.completedAtMillis,
            attemptId = entity.id,
            aiInsightText = entity.aiInsightJson
        )
    }

    companion object {
        fun encodeAnswerMap(map: Map<Int, String>): String {
            val obj = JSONObject()
            map.forEach { (k, v) -> obj.put(k.toString(), v) }
            return obj.toString()
        }

        fun decodeAnswerMap(json: String): Map<Int, String> {
            if (json.isBlank()) return emptyMap()
            return runCatching {
                val obj = JSONObject(json)
                val out = linkedMapOf<Int, String>()
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val q = k.toIntOrNull() ?: continue
                    val v = obj.optString(k)
                    if (v.isNotBlank()) out[q] = v
                }
                out
            }.getOrDefault(emptyMap())
        }

        fun encodeIntSet(set: Set<Int>): String {
            val arr = JSONArray()
            set.sorted().forEach { arr.put(it) }
            return arr.toString()
        }

        fun decodeIntSet(json: String): Set<Int> {
            if (json.isBlank()) return emptySet()
            return runCatching {
                val arr = JSONArray(json)
                val out = linkedSetOf<Int>()
                for (i in 0 until arr.length()) {
                    out.add(arr.getInt(i))
                }
                out
            }.getOrDefault(emptySet())
        }

        fun encodeInsight(report: AiInsightReport): String {
            val tipsArr = JSONArray()
            report.actionTips.forEach { tipsArr.put(it) }
            return JSONObject()
                .put("headline", report.headline)
                .put("summary", report.summary)
                .put("weakStretchesNote", report.weakStretchesNote)
                .put("guessingPenaltyNote", report.guessingPenaltyNote)
                .put("timeStrategyNote", report.timeStrategyNote)
                .put("eOptionHabitNote", report.eOptionHabitNote)
                .put("actionTips", tipsArr)
                .toString()
        }

        fun decodeInsight(json: String?): AiInsightReport? {
            if (json.isNullOrBlank()) return null
            return runCatching {
                val obj = JSONObject(json)
                val tipsArr = obj.optJSONArray("actionTips") ?: JSONArray()
                val tips = (0 until tipsArr.length()).map { tipsArr.getString(it) }
                AiInsightReport(
                    headline = obj.optString("headline"),
                    summary = obj.optString("summary"),
                    weakStretchesNote = obj.optString("weakStretchesNote"),
                    guessingPenaltyNote = obj.optString("guessingPenaltyNote"),
                    timeStrategyNote = obj.optString("timeStrategyNote"),
                    eOptionHabitNote = obj.optString("eOptionHabitNote"),
                    actionTips = tips
                )
            }.getOrNull()
        }
    }
}
