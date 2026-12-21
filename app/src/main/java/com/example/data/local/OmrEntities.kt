package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "omr_attempts")
data class OmrAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val examCategory: String = "RAJASTHAN",
    val examName: String,
    val subject: String,
    val paperCode: String,
    val studentName: String,
    val rollNumber: String,
    val totalQuestions: Int,
    val optionsCount: Int,
    val marksPerCorrect: Double,
    val negativeMarks: Double,
    val timerMode: String,
    val timerMinutes: Int,
    val extraTenMinutesForE: Boolean = false,
    val fifthOptionRuleEnabled: Boolean = false,
    val blankPenaltyEnabled: Boolean = false,
    val themeId: String,
    val strictMode: Boolean,
    val answersJson: String,
    val answerKeyJson: String,
    val markedJson: String,
    val timeTakenSeconds: Long,
    val finalScore: Double,
    val maxMarks: Double,
    val accuracyPercent: Double,
    val correctCount: Int,
    val incorrectCount: Int,
    val markedECount: Int = 0,
    val blankCount: Int = 0,
    val blankPenaltyLost: Double = 0.0,
    val unattemptedCount: Int,
    val hasAnswerKey: Boolean,
    val aiInsightJson: String?,
    val completedAtMillis: Long
)

@Entity(tableName = "active_session")
data class ActiveSessionEntity(
    @PrimaryKey val id: Int = 1,
    val examCategory: String = "RAJASTHAN",
    val examName: String,
    val subject: String,
    val paperCode: String,
    val studentName: String,
    val rollNumber: String,
    val totalQuestions: Int,
    val optionsCount: Int,
    val marksPerCorrect: Double,
    val negativeMarks: Double,
    val timerMode: String,
    val timerMinutes: Int,
    val extraTenMinutesForE: Boolean = false,
    val fifthOptionRuleEnabled: Boolean = false,
    val blankPenaltyEnabled: Boolean = false,
    val themeId: String,
    val strictMode: Boolean,
    val answersJson: String,
    val markedJson: String,
    val elapsedSeconds: Long,
    val remainingSeconds: Long,
    val updatedAtMillis: Long
)
