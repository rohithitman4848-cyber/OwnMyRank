package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Rule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AiInsightUiState
import com.example.data.model.AppLanguage
import com.example.data.model.EvaluationResult
import com.example.data.model.LocalAppStrings
import com.example.data.model.QuestionReview
import com.example.data.model.QuestionStatus
import com.example.data.model.formatDuration
import com.example.data.model.formatMark
import com.example.ui.components.AccuracyDonutChart
import com.example.ui.components.LanguageToggle
import com.example.ui.components.StaticBubbleSwatch
import com.example.ui.components.StretchBreakdownBars
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalOmrColors
import com.example.util.ShareHelper
import java.util.Locale

private enum class ReviewFilter {
    ALL,
    CORRECT,
    WRONG,
    MARKED_E,
    BLANK,
    FLAGGED
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    result: EvaluationResult,
    aiState: AiInsightUiState,
    isExportingPdf: Boolean,
    language: AppLanguage,
    onBack: () -> Unit,
    onOpenHistory: () -> Unit,
    onToggleLanguage: () -> Unit,
    onEditAnswerKey: () -> Unit,
    onToggleBlankPenalty: (Boolean) -> Unit,
    onGenerateAiInsights: () -> Unit,
    onDownloadPdf: () -> Unit,
    onCopiedToast: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val omrColors = LocalOmrColors.current
    val s = LocalAppStrings.current
    val ruleOn = result.config.fifthOptionRuleEnabled && result.config.optionsCount == 5
    var reviewFilter by remember { mutableStateOf(ReviewFilter.ALL) }
    var showShareDialog by remember { mutableStateOf(false) }

    val filteredReviews = remember(result.reviews, reviewFilter) {
        when (reviewFilter) {
            ReviewFilter.ALL -> result.reviews
            ReviewFilter.CORRECT -> result.reviews.filter { it.status == QuestionStatus.CORRECT }
            ReviewFilter.WRONG -> result.reviews.filter { it.status == QuestionStatus.INCORRECT }
            ReviewFilter.MARKED_E -> result.reviews.filter { it.status == QuestionStatus.MARKED_E }
            ReviewFilter.BLANK -> result.reviews.filter {
                it.status == QuestionStatus.BLANK || it.status == QuestionStatus.UNATTEMPTED
            }
            ReviewFilter.FLAGGED -> result.reviews.filter { it.wasFlagged }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("result_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to home")
                    }
                },
                title = {
                    Column {
                        Text(
                            text = if (result.hasAnswerKey) s.resultScorecardTitle else s.savedSheetTitle,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1
                        )
                        Text(
                            text = "${result.config.examName} • ${if (result.config.examCategory == com.example.data.model.ExamCategory.RAJASTHAN) s.pdfCategoryRaj else s.pdfCategoryOther}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                },
                actions = {
                    LanguageToggle(
                        language = language,
                        onToggle = onToggleLanguage
                    )
                    IconButton(onClick = onOpenHistory, modifier = Modifier.testTag("result_history_button")) {
                        Icon(Icons.Rounded.History, contentDescription = s.historyTooltip)
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showShareDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("share_result_button")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.shareBtn, maxLines = 1)
                    }
                    Button(
                        onClick = onDownloadPdf,
                        enabled = !isExportingPdf,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1.25f)
                            .height(48.dp)
                            .testTag("download_pdf_button")
                    ) {
                        if (isExportingPdf) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (isExportingPdf) s.buildingPdfText else s.downloadPdfBtn,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // DEDICATED RAJASTHAN 10% BLANK DISQUALIFICATION RISK ALERT
                if (ruleOn && result.isDisqualifiedRisk) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = omrColors.wrongBg,
                        border = BorderStroke(1.8.dp, omrColors.wrong),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("disqualified_risk_alert")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(omrColors.wrong),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = s.disqualificationTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = omrColors.wrong,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = s.disqualificationDesc(
                                        result.blankCount,
                                        result.config.totalQuestions,
                                        String.format(Locale.US, "%.1f", result.blankPercent)
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                } else if (ruleOn && result.blankCount == 0) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = omrColors.correctBg,
                        border = BorderStroke(1.dp, omrColors.correct.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = omrColors.correct)
                            Text(
                                text = s.safeCompliantText,
                                style = MaterialTheme.typography.labelLarge,
                                color = omrColors.correct
                            )
                        }
                    }
                }

                // Hero Score Banner
                Surface(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        omrColors.omrThemeId.primary,
                                        omrColors.omrThemeId.primary.copy(alpha = 0.82f)
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column {
                                    Text(
                                        text = if (result.hasAnswerKey) s.finalScoreLabel else s.attemptedADLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.82f)
                                    )
                                    Text(
                                        text = if (result.hasAnswerKey) {
                                            "${formatMark(result.finalScore)} / ${formatMark(result.config.maxMarks)}"
                                        } else {
                                            "${result.attemptedCount} / ${result.config.totalQuestions}"
                                        },
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 30.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (result.hasAnswerKey) {
                                            "${s.overallPrefix} ${String.format(Locale.US, "%.1f", result.overallPercent)}%  •  ${result.config.formatMarkingRule()}"
                                        } else {
                                            s.enterKeyBtn
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                                Surface(color = Color.White.copy(alpha = 0.18f), shape = RoundedCornerShape(12.dp)) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = if (result.hasAnswerKey) {
                                                "${String.format(Locale.US, "%.1f", result.accuracyPercent)}%"
                                            } else {
                                                "${((result.attemptedCount * 100f) / result.config.totalQuestions.coerceAtLeast(1)).toInt()}%"
                                            },
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = Color.White
                                        )
                                        Text(
                                            text = if (result.hasAnswerKey) s.accuracyLabel else s.filledLabel,
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = Color.White.copy(alpha = 0.22f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(16.dp))
                                    Text(
                                        text = if (result.totalAllowedSeconds > 0) {
                                            "${formatDuration(result.timeTakenSeconds)} / ${formatDuration(result.totalAllowedSeconds)}"
                                        } else {
                                            formatDuration(result.timeTakenSeconds)
                                        },
                                        fontFamily = JetBrainsMono,
                                        fontSize = 12.sp,
                                        color = Color.White
                                    )
                                }
                                Text(
                                    text = "${s.avgPrefix} ${String.format(Locale.US, "%.1f", result.avgSecondsPerQuestion)}s / Q",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }
                    }
                }

                // Live 1/3rd Blank Penalty Toggle & E-Option Habit Score Card
                if (ruleOn) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, omrColors.optionE.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(omrColors.optionEBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Rule, contentDescription = null, tint = omrColors.optionE, modifier = Modifier.size(20.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.eHabitTitle, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = s.eHabitSub(result.markedECount, result.blankCount, String.format(Locale.US, "%.1f", result.blankPercent)),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${String.format(Locale.US, "%.0f", result.eOptionHabitScore)}%",
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = when {
                                        result.eOptionHabitScore >= 90 -> omrColors.correct
                                        result.eOptionHabitScore >= 60 -> omrColors.review
                                        else -> omrColors.blankWarn
                                    }
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (result.eOptionHabitScore / 100.0).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (result.isDisqualifiedRisk) omrColors.wrong else omrColors.optionE,
                                trackColor = omrColors.blankWarnBg
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(omrColors.blankWarnBg.copy(alpha = 0.7f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.applyBlankPenaltyTitle, style = MaterialTheme.typography.labelLarge, color = omrColors.blankWarn)
                                    Text(
                                        text = s.applyBlankPenaltySub(formatMark(result.blankPenaltyLost), result.blankCount),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Switch(
                                    checked = result.config.blankPenaltyEnabled,
                                    onCheckedChange = onToggleBlankPenalty,
                                    modifier = Modifier.testTag("result_blank_penalty_switch")
                                )
                            }
                        }
                    }
                }

                // Edit Answer Key CTA
                OutlinedButton(
                    onClick = onEditAnswerKey,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("edit_answer_key_button")
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (result.hasAnswerKey) s.editKeyBtn else s.enterKeyBtn)
                }

                // Breakdown metric tiles
                if (result.hasAnswerKey) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricTile(s.correctLabel, result.correctCount.toString(), omrColors.correct, omrColors.correctBg, Modifier.weight(1f))
                        MetricTile(s.wrongLabel, result.incorrectCount.toString(), omrColors.wrong, omrColors.wrongBg, Modifier.weight(1f))
                        if (ruleOn) {
                            MetricTile(s.markedELabel, result.markedECount.toString(), omrColors.optionE, omrColors.optionEBg, Modifier.weight(1f))
                            MetricTile(s.blankLabel, result.blankCount.toString(), omrColors.blankWarn, omrColors.blankWarnBg, Modifier.weight(1f))
                        } else {
                            MetricTile(s.skippedLabel, result.unattemptedCount.toString(), MaterialTheme.colorScheme.onSurfaceVariant, omrColors.subtleSurface, Modifier.weight(1f))
                        }
                    }

                    // Penalty Summary Callout
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(omrColors.wrongBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.TrendingDown, contentDescription = null, tint = omrColors.wrong)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.scoreCalcTitle, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = buildString {
                                        append("+${formatMark(result.marksGained)} ${s.gainedLabel}")
                                        append(" • -${formatMark(result.marksLostToNegative)} ${s.negShortLabel}")
                                        if (ruleOn && result.blankPenaltyLost > 0.0) {
                                            append(" • -${formatMark(result.blankPenaltyLost)} ${s.blankShortLabel}")
                                        }
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "-${formatMark(result.marksLostToNegative + result.blankPenaltyLost)}",
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                color = if (result.marksLostToNegative + result.blankPenaltyLost > 0) omrColors.wrong else omrColors.correct
                            )
                        }
                    }

                    // Donut + Weak Stretches Card
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(s.visualAnalyticsTitle, style = MaterialTheme.typography.titleLarge)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                AccuracyDonutChart(
                                    correct = result.correctCount,
                                    incorrect = result.incorrectCount,
                                    unattempted = result.unattemptedCount,
                                    centerLabel = "${String.format(Locale.US, "%.0f", result.accuracyPercent)}%",
                                    centerSublabel = s.accuracyLabel
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SummaryLine(s.totalQsLabel, "${result.config.totalQuestions}")
                                    SummaryLine(s.attemptedADLabel, "${result.attemptedCount}")
                                    if (ruleOn) {
                                        SummaryLine(s.markedELabel, "${result.markedECount}")
                                        SummaryLine(s.blankLabel, "${result.blankCount}")
                                    }
                                    SummaryLine(s.markedReviewLabel, "${result.markedForReview.size}")
                                }
                            }
                            if (result.stretches.isNotEmpty()) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Text(s.stretchAccuracyTitle, style = MaterialTheme.typography.titleMedium)
                                StretchBreakdownBars(stretches = result.stretches)
                            }
                        }
                    }
                }

                // AI Performance Insights Card (Firebase AI Logic)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                            Text(s.aiInsightsTitle, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                            if (aiState is AiInsightUiState.Success) {
                                IconButton(onClick = onGenerateAiInsights, modifier = Modifier.testTag("refresh_ai_insights_button")) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = s.retryBtn)
                                }
                            }
                        }

                        when (aiState) {
                            AiInsightUiState.Idle -> {
                                Text(
                                    text = s.aiInsightsPrompt,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = onGenerateAiInsights,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("generate_ai_insights_button")
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(s.generateAiBtn)
                                }
                            }

                            AiInsightUiState.Loading -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(s.analyzingAiText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            is AiInsightUiState.Error -> {
                                Surface(shape = RoundedCornerShape(12.dp), color = omrColors.wrongBg, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = omrColors.wrong)
                                            Text(aiState.message, style = MaterialTheme.typography.bodyMedium)
                                        }
                                        OutlinedButton(onClick = onGenerateAiInsights) {
                                            Text(s.retryBtn)
                                        }
                                    }
                                }
                            }

                            is AiInsightUiState.Success -> {
                                val report = aiState.report
                                Text(report.headline, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                Text(report.summary, style = MaterialTheme.typography.bodyMedium)
                                if (report.eOptionHabitNote.isNotBlank() && ruleOn) {
                                    InsightCallout(s.aiEOptionHabit, report.eOptionHabitNote, omrColors.optionEBg)
                                }
                                InsightCallout(s.aiWeakStretches, report.weakStretchesNote, omrColors.reviewBg)
                                InsightCallout(s.aiNegativeBlank, report.guessingPenaltyNote, omrColors.wrongBg)
                                InsightCallout(s.aiTimeStrategy, report.timeStrategyNote, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                                if (report.actionTips.isNotEmpty()) {
                                    Text(s.aiActionTips, style = MaterialTheme.typography.titleMedium)
                                    report.actionTips.forEach { tip ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = omrColors.correct, modifier = Modifier.padding(top = 2.dp).size(16.dp))
                                            Text(tip, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Question-wise Visual Review Grid
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(s.reviewTitle, style = MaterialTheme.typography.titleLarge)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ReviewFilter.entries.forEach { f ->
                                if (f == ReviewFilter.MARKED_E && !ruleOn) return@forEach
                                if ((f == ReviewFilter.CORRECT || f == ReviewFilter.WRONG) && !result.hasAnswerKey) return@forEach
                                val fLabel = when (f) {
                                    ReviewFilter.ALL -> s.filterAll
                                    ReviewFilter.CORRECT -> s.correctLabel
                                    ReviewFilter.WRONG -> s.wrongLabel
                                    ReviewFilter.MARKED_E -> s.filterOptionE
                                    ReviewFilter.BLANK -> s.filterBlank
                                    ReviewFilter.FLAGGED -> s.filterFlagged
                                }
                                FilterChip(
                                    selected = reviewFilter == f,
                                    onClick = { reviewFilter = f },
                                    label = { Text(fLabel) }
                                )
                            }
                        }

                        if (filteredReviews.isEmpty()) {
                            Text(
                                text = s.reviewEmpty,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            filteredReviews.forEach { review ->
                                ReviewRowItem(review = review, hasKey = result.hasAnswerKey)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    if (showShareDialog) {
        val summaryText = remember(result, language) { ShareHelper.buildSummaryText(result, language) }
        AlertDialog(
            onDismissRequest = { showShareDialog = false },
            title = { Text(s.shareDialogTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(shape = RoundedCornerShape(12.dp), color = omrColors.subtleSurface, modifier = Modifier.fillMaxWidth()) {
                        Text(summaryText, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                ShareHelper.copyToClipboard(context, summaryText)
                                onCopiedToast()
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.copyBtn, maxLines = 1)
                        }
                        Button(
                            onClick = {
                                ShareHelper.shareText(context, summaryText, preferWhatsApp = true)
                                showShareDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = omrColors.correct),
                            modifier = Modifier.weight(1.2f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.whatsappBtn, maxLines = 1)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    ShareHelper.shareText(context, summaryText, preferWhatsApp = false)
                    showShareDialog = false
                }) { Text(s.moreAppsBtn) }
            },
            dismissButton = {
                TextButton(onClick = { showShareDialog = false }) { Text(s.closeBtn) }
            }
        )
    }
}

@Composable
private fun MetricTile(label: String, value: String, fg: Color, bg: Color, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(14.dp), color = bg, modifier = modifier) {
        Column(modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = fg)
            Text(label, style = MaterialTheme.typography.labelMedium, color = fg, maxLines = 1)
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun InsightCallout(title: String, body: String, bg: Color) {
    if (body.isBlank()) return
    Surface(shape = RoundedCornerShape(12.dp), color = bg, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ReviewRowItem(review: QuestionReview, hasKey: Boolean) {
    val omrColors = LocalOmrColors.current
    val s = LocalAppStrings.current
    val bgColor = when (review.status) {
        QuestionStatus.CORRECT -> omrColors.correctBg
        QuestionStatus.INCORRECT -> omrColors.wrongBg
        QuestionStatus.MARKED_E -> omrColors.optionEBg
        QuestionStatus.BLANK -> omrColors.blankWarnBg
        QuestionStatus.UNATTEMPTED, QuestionStatus.MARKED_ONLY -> omrColors.subtleSurface.copy(alpha = 0.65f)
    }
    val border = if (review.status == QuestionStatus.BLANK) {
        BorderStroke(1.dp, omrColors.blankWarn.copy(alpha = 0.7f))
    } else null
    val markColor = when (review.status) {
        QuestionStatus.CORRECT -> omrColors.correct
        QuestionStatus.INCORRECT -> omrColors.wrong
        QuestionStatus.MARKED_E -> omrColors.optionE
        QuestionStatus.BLANK -> omrColors.blankWarn
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(shape = RoundedCornerShape(12.dp), color = bgColor, border = border, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Q${review.questionNumber.toString().padStart(2, '0')}",
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.width(40.dp)
            )

            when {
                review.status == QuestionStatus.MARKED_E -> {
                    StaticBubbleSwatch("E", omrColors.optionE, omrColors.optionE, Color.White, 26.dp)
                    Text(s.anuttaritShort, style = MaterialTheme.typography.labelMedium, color = omrColors.optionE)
                }
                review.userAnswer != null -> {
                    StaticBubbleSwatch(
                        label = review.userAnswer,
                        fillColor = when (review.status) {
                            QuestionStatus.CORRECT -> omrColors.correct
                            QuestionStatus.INCORRECT -> omrColors.wrong
                            else -> Color(0xFF242936)
                        },
                        borderColor = Color.Transparent,
                        textColor = Color.White,
                        size = 26.dp
                    )
                }
                review.status == QuestionStatus.BLANK -> {
                    StaticBubbleSwatch("!", omrColors.blankWarnBg, omrColors.blankWarn, omrColors.blankWarn, 26.dp)
                    Text(s.blankLabel, style = MaterialTheme.typography.labelMedium, color = omrColors.blankWarn, fontWeight = FontWeight.Bold)
                }
                else -> {
                    StaticBubbleSwatch("—", Color.Transparent, MaterialTheme.colorScheme.outline, MaterialTheme.colorScheme.onSurfaceVariant, 26.dp)
                }
            }

            if (hasKey && review.correctAnswer != null) {
                Text(s.keyLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                StaticBubbleSwatch(review.correctAnswer, omrColors.correctBg, omrColors.correct, omrColors.correct, 26.dp)
            }

            if (review.wasFlagged) {
                Icon(Icons.Rounded.Bookmark, contentDescription = "Flagged", tint = omrColors.review, modifier = Modifier.size(16.dp))
            }

            Spacer(modifier = Modifier.weight(1f))

            if (hasKey || review.marksAwarded < 0) {
                val markStr = when {
                    review.marksAwarded > 0 -> "+${formatMark(review.marksAwarded)}"
                    review.marksAwarded < 0 -> formatMark(review.marksAwarded)
                    else -> "0"
                }
                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)) {
                    Text(
                        text = markStr,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = markColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            } else {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = if (review.userAnswer != null) omrColors.correct else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
