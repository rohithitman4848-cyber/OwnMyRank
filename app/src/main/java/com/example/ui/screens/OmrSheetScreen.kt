package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddAlarm
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.ExamConfig
import com.example.data.model.LocalAppStrings
import com.example.data.model.TimerMode
import com.example.data.model.formatDuration
import com.example.ui.components.LanguageToggle
import com.example.ui.components.OmrBubble
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalOmrColors
import com.example.ui.theme.TimerDanger

private enum class SheetFilter {
    ALL,
    BLANK,
    MARKED_E,
    FLAGGED
}

@Composable
fun OmrSheetScreen(
    config: ExamConfig,
    answers: Map<Int, String>,
    markedForReview: Set<Int>,
    elapsedSeconds: Long,
    remainingSeconds: Long,
    isPaused: Boolean,
    isSoundEnabled: Boolean,
    isDarkMode: Boolean,
    language: AppLanguage,
    isFocusMode: Boolean,
    onBack: () -> Unit,
    onSelectBubble: (Int, String) -> Unit,
    onClearBubble: (Int) -> Unit,
    onToggleMark: (Int) -> Unit,
    onTogglePause: () -> Unit,
    onToggleExtraTenMin: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleFocusMode: () -> Unit,
    onOpenSubmitModal: () -> Unit
) {
    BackHandler {
        if (isFocusMode) onToggleFocusMode() else onBack()
    }

    val omrColors = LocalOmrColors.current
    val s = LocalAppStrings.current
    val ruleOn = config.fifthOptionRuleEnabled && config.optionsCount == 5
    var filter by remember { mutableStateOf(SheetFilter.ALL) }
    var forceCompactTwoCol by remember { mutableStateOf(false) }

    val attemptedADCount = answers.values.count { !ruleOn || it != "E" }
    val markedECount = if (ruleOn) answers.values.count { it == "E" } else 0
    val blankCount = (config.totalQuestions - attemptedADCount - markedECount).coerceAtLeast(0)
    val totalFilledCount = answers.size
    val isLowTime = config.timerMode == TimerMode.COUNTDOWN && remainingSeconds in 1..300
    val timerText = when (config.timerMode) {
        TimerMode.COUNTDOWN -> formatDuration(remainingSeconds)
        TimerMode.STOPWATCH -> formatDuration(elapsedSeconds)
        TimerMode.PRACTICE -> s.practiceBadge
    }

    val blankPercent = (blankCount * 100f) / config.totalQuestions.coerceAtLeast(1)
    val isBlankRisk = ruleOn && blankPercent > 10f

    val filteredQuestions = remember(config.totalQuestions, answers, markedForReview, filter, ruleOn) {
        val all = (1..config.totalQuestions).toList()
        when (filter) {
            SheetFilter.ALL -> all
            SheetFilter.BLANK -> all.filter { !answers.containsKey(it) }
            SheetFilter.MARKED_E -> all.filter { answers[it] == "E" }
            SheetFilter.FLAGGED -> all.filter { it in markedForReview }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    // Main sticky control bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isFocusMode) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("sheet_back_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to setup")
                            }
                        } else {
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        // Timer badge (turns red in last 5 mins!)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isLowTime -> TimerDanger.copy(alpha = 0.14f)
                                config.timerMode == TimerMode.COUNTDOWN -> MaterialTheme.colorScheme.primaryContainer
                                else -> omrColors.subtleSurface
                            },
                            border = BorderStroke(1.dp, if (isLowTime) TimerDanger else Color.Transparent)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = if (isLowTime) TimerDanger else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = timerText,
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isLowTime) TimerDanger else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        if (!isFocusMode) {
                            LanguageToggle(
                                language = language,
                                onToggle = onToggleLanguage
                            )
                        }
                        if (config.timerMode != TimerMode.PRACTICE) {
                            IconButton(
                                onClick = onTogglePause,
                                modifier = Modifier.testTag("pause_timer_button")
                            ) {
                                Icon(
                                    imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                    contentDescription = if (isPaused) "Resume timer" else "Pause timer"
                                )
                            }
                        }
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier.testTag("toggle_sound_button")
                        ) {
                            Icon(
                                imageVector = if (isSoundEnabled) Icons.AutoMirrored.Rounded.VolumeUp
                                else Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = if (isSoundEnabled) "Mute pencil sound" else "Unmute pencil sound"
                            )
                        }
                        IconButton(
                            onClick = onToggleFocusMode,
                            modifier = Modifier.testTag("toggle_focus_mode_button")
                        ) {
                            Icon(
                                imageVector = if (isFocusMode) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                contentDescription = if (isFocusMode) "Exit focus mode" else "Enter focus mode"
                            )
                        }
                        if (!isFocusMode) {
                            IconButton(onClick = onToggleDarkMode) {
                                Icon(
                                    imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = s.themeToggleTooltip
                                )
                            }
                        }
                    }

                    // Progress indicator strip
                    LinearProgressIndicator(
                        progress = { totalFilledCount.toFloat() / config.totalQuestions.coerceAtLeast(1).toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.outlineVariant
                    )

                    // Live counters & E-option rule strip
                    AnimatedVisibility(visible = !isFocusMode) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                if (ruleOn) {
                                    StatPill("A–D", attemptedADCount, omrColors.correct, omrColors.correctBg)
                                    StatPill(s.eAnuttPill, markedECount, omrColors.optionE, omrColors.optionEBg)
                                    StatPill(
                                        s.blankPill,
                                        blankCount,
                                        if (isBlankRisk) omrColors.blankWarn else MaterialTheme.colorScheme.onSurfaceVariant,
                                        if (isBlankRisk) omrColors.blankWarnBg else omrColors.subtleSurface
                                    )
                                } else {
                                    StatPill(s.donePill, attemptedADCount, omrColors.correct, omrColors.correctBg)
                                    StatPill(s.leftPill, blankCount, MaterialTheme.colorScheme.onSurfaceVariant, omrColors.subtleSurface)
                                }

                                // +10 Mins for Filling E-Option toggle chip right by live status
                                if (ruleOn && config.timerMode == TimerMode.COUNTDOWN) {
                                    FilterChip(
                                        selected = config.extraTenMinutesForE,
                                        onClick = onToggleExtraTenMin,
                                        leadingIcon = {
                                            Icon(Icons.Rounded.AddAlarm, contentDescription = null, modifier = Modifier.size(16.dp))
                                        },
                                        label = {
                                            Text(
                                                if (config.extraTenMinutesForE) "+10m E ON" else "+10m E",
                                                fontFamily = JetBrainsMono,
                                                fontSize = 11.sp
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = omrColors.optionEBg,
                                            selectedLabelColor = omrColors.optionE
                                        ),
                                        modifier = Modifier.testTag("extra_10_min_timer_chip")
                                    )
                                }
                                if (config.strictMode) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = omrColors.wrongBg) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = omrColors.wrong, modifier = Modifier.size(12.dp))
                                            Text(s.strictPill, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = omrColors.wrong)
                                        }
                                    }
                                }
                            }

                            // Subtle Option E reminder header for Rajasthan RPSC/RSSB sheets
                            if (ruleOn) {
                                Surface(
                                    color = omrColors.optionEBg.copy(alpha = 0.8f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = s.optionEHeader,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = omrColors.optionE
                                        )
                                        Text(
                                            text = s.blankHeader(String.format(java.util.Locale.US, "%.0f", blankPercent).toInt(), isBlankRisk),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isBlankRisk) omrColors.blankWarn else omrColors.correct
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 12.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SheetFilter.entries.forEach { f ->
                                    if (f == SheetFilter.MARKED_E && !ruleOn) return@forEach
                                    val count = when (f) {
                                        SheetFilter.ALL -> config.totalQuestions
                                        SheetFilter.BLANK -> blankCount
                                        SheetFilter.MARKED_E -> markedECount
                                        SheetFilter.FLAGGED -> markedForReview.size
                                    }
                                    val label = when (f) {
                                        SheetFilter.ALL -> s.filterAll
                                        SheetFilter.BLANK -> s.filterBlank
                                        SheetFilter.MARKED_E -> s.filterOptionE
                                        SheetFilter.FLAGGED -> s.filterFlagged
                                    }
                                    FilterChip(
                                        selected = filter == f,
                                        onClick = { filter = f },
                                        label = { Text("$label ($count)") }
                                    )
                                }
                                if (config.optionsCount == 4) {
                                    FilterChip(
                                        selected = forceCompactTwoCol,
                                        onClick = { forceCompactTwoCol = !forceCompactTwoCol },
                                        leadingIcon = {
                                            Icon(
                                                if (forceCompactTwoCol) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = { Text(if (forceCompactTwoCol) "1-Col" else "2-Col") }
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(config.examName, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text(
                            text = if (ruleOn) {
                                "$attemptedADCount A–D • $markedECount E • $blankCount ${s.blankPill}"
                            } else {
                                "$totalFilledCount / ${config.totalQuestions} • ${s.autoSavedSuffix}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    Button(
                        onClick = onOpenSubmitModal,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("save_finish_button")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.saveFinishButton, maxLines = 1)
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (filteredQuestions.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = omrColors.correct, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(s.emptyFilterTitle, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = s.emptyFilterSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val cols = when {
                        maxWidth >= 1020.dp && config.optionsCount == 4 -> 3
                        maxWidth >= 660.dp -> 2
                        forceCompactTwoCol && config.optionsCount == 4 -> 2
                        else -> 1
                    }
                    val availableWidth = maxWidth
                    val rows = remember(filteredQuestions, cols) {
                        filteredQuestions.chunked(cols)
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            horizontal = if (cols > 1) 8.dp else 10.dp,
                            vertical = 10.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(rows, key = { it.first() }) { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { qNum ->
                                    OmrQuestionCard(
                                        questionNumber = qNum,
                                        options = config.optionLabels,
                                        selectedOption = answers[qNum],
                                        isMarked = qNum in markedForReview,
                                        ruleOn = ruleOn,
                                        strictMode = config.strictMode,
                                        compact = cols > 1 && availableWidth < 600.dp,
                                        onSelect = { opt -> onSelectBubble(qNum, opt) },
                                        onClear = { onClearBubble(qNum) },
                                        onToggleMark = { onToggleMark(qNum) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(cols - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(12.dp)) }
                    }
                }
            }

            if (isPaused) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.9f)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, omrColors.sheetBorder),
                        tonalElevation = 8.dp,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Pause, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                                }
                            }
                            Text(s.testPausedTitle, style = MaterialTheme.typography.headlineMedium)
                            Text(
                                text = s.testPausedDesc(totalFilledCount, config.totalQuestions),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = onTogglePause,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("resume_from_pause_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.resumeExamButton)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OmrQuestionCard(
    questionNumber: Int,
    options: List<String>,
    selectedOption: String?,
    isMarked: Boolean,
    ruleOn: Boolean,
    strictMode: Boolean,
    compact: Boolean,
    onSelect: (String) -> Unit,
    onClear: () -> Unit,
    onToggleMark: () -> Unit,
    modifier: Modifier = Modifier
) {
    val omrColors = LocalOmrColors.current
    val isEvenBlock = ((questionNumber - 1) / 5) % 2 == 1
    val isMarkedE = ruleOn && selectedOption == "E"

    val cardColor = when {
        isMarked -> omrColors.reviewBg.copy(alpha = if (omrColors.isDark) 0.55f else 0.72f)
        isMarkedE -> omrColors.optionEBg.copy(alpha = if (omrColors.isDark) 0.55f else 0.75f)
        isEvenBlock -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (omrColors.isDark) 0.2f else 0.26f)
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        isMarked -> omrColors.review
        isMarkedE -> omrColors.optionE.copy(alpha = 0.7f)
        else -> omrColors.sheetBorder.copy(alpha = 0.52f)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = cardColor,
        border = BorderStroke(width = if (isMarked || isMarkedE) 1.3.dp else 1.dp, color = borderColor),
        modifier = modifier
    ) {
        if (compact) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = questionNumber.toString().padStart(2, '0'),
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = onToggleMark, modifier = Modifier.testTag("flag_q_$questionNumber")) {
                        Icon(
                            imageVector = if (isMarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Mark question $questionNumber",
                            tint = if (isMarked) omrColors.review else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    options.forEach { opt ->
                        val isEOption = ruleOn && opt == "E"
                        OmrBubble(
                            optionLabel = opt,
                            questionNumber = questionNumber,
                            isSelected = selectedOption == opt,
                            onClick = { onSelect(opt) },
                            bubbleSize = 27.dp,
                            enforceMinTouchTarget = false,
                            ringColorOverride = if (isEOption) omrColors.optionE else null,
                            fillColorOverride = if (isEOption) omrColors.optionE else null,
                            testTagValue = "bubble_${questionNumber}_$opt"
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = questionNumber.toString().padStart(2, '0'),
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.width(28.dp)
                )

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    options.forEach { opt ->
                        val isEOption = ruleOn && opt == "E"
                        OmrBubble(
                            optionLabel = opt,
                            questionNumber = questionNumber,
                            isSelected = selectedOption == opt,
                            onClick = { onSelect(opt) },
                            bubbleSize = if (options.size == 5) 29.dp else 31.dp,
                            enforceMinTouchTarget = true,
                            ringColorOverride = if (isEOption) omrColors.optionE else null,
                            fillColorOverride = if (isEOption) omrColors.optionE else null,
                            testTagValue = "bubble_${questionNumber}_$opt"
                        )
                    }
                }

                if (selectedOption != null && !strictMode && options.size == 4) {
                    IconButton(onClick = onClear, modifier = Modifier.testTag("clear_q_$questionNumber")) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Clear question $questionNumber",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                IconButton(onClick = onToggleMark, modifier = Modifier.testTag("flag_q_$questionNumber")) {
                    Icon(
                        imageVector = if (isMarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (isMarked) "Unmark question $questionNumber" else "Mark question $questionNumber",
                        tint = if (isMarked) omrColors.review else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatPill(label: String, count: Int, fg: Color, bg: Color) {
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = fg)
            Text(count.toString(), fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = fg)
        }
    }
}
