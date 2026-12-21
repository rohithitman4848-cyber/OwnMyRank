package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Rule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.PersistedActiveSession
import com.example.data.model.AppLanguage
import com.example.data.model.ExamCategory
import com.example.data.model.ExamConfig
import com.example.data.model.ExamPreset
import com.example.data.model.ExamPresets
import com.example.data.model.LocalAppStrings
import com.example.data.model.TimerMode
import com.example.data.model.formatDuration
import com.example.data.model.formatMark
import com.example.ui.components.LanguageToggle
import com.example.ui.components.StaticBubbleSwatch
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalOmrColors
import com.example.ui.theme.OmrThemeId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(
    config: ExamConfig,
    isDarkMode: Boolean,
    language: AppLanguage,
    historyCount: Int,
    savedSession: PersistedActiveSession?,
    onConfigChange: ((ExamConfig) -> ExamConfig) -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenHistory: () -> Unit,
    onStartTest: () -> Unit,
    onResumeSession: (PersistedActiveSession) -> Unit,
    onDiscardSession: () -> Unit
) {
    val omrColors = LocalOmrColors.current
    val s = LocalAppStrings.current
    var customQText by remember(config.totalQuestions) { mutableStateOf(config.totalQuestions.toString()) }
    var customPosText by remember(config.marksPerCorrect) { mutableStateOf(formatMark(config.marksPerCorrect)) }
    var customNegText by remember(config.negativeMarks) { mutableStateOf(formatMark(config.negativeMarks)) }
    var customMinText by remember(config.timerMinutes) { mutableStateOf(config.timerMinutes.toString()) }

    val selectedTabIndex = if (config.examCategory == ExamCategory.RAJASTHAN) 0 else 1
    val presetsForTab = if (config.examCategory == ExamCategory.RAJASTHAN) {
        ExamPresets.rajasthanPresets
    } else {
        ExamPresets.otherPresets
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                com.example.ui.components.OwnMyRankLogo(size = 30.dp)
                            }
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    color = com.example.ui.components.BrandSaffron.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "OMR",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = com.example.ui.components.BrandSaffron,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = s.appSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    LanguageToggle(
                        language = language,
                        onToggle = onToggleLanguage
                    )
                    IconButton(
                        onClick = onOpenHistory,
                        modifier = Modifier.testTag("open_history_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (historyCount > 0) {
                                    Badge { Text(historyCount.toString()) }
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.History, contentDescription = s.historyTooltip)
                        }
                    }
                    IconButton(
                        onClick = onToggleDarkMode,
                        modifier = Modifier.testTag("toggle_dark_mode_button")
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = s.themeToggleTooltip
                        )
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(0.85f)) {
                            Text(
                                text = "${config.totalQuestions} Qs • ${if (config.optionsCount == 5) "A–E" else "A–D"} • ${formatMark(config.maxMarks)} M",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = "${config.formatMarkingRule()} • ${
                                    when (config.timerMode) {
                                        TimerMode.COUNTDOWN -> {
                                            if (config.fifthOptionRuleEnabled && config.extraTenMinutesForE) {
                                                "${config.timerMinutes}+10m"
                                            } else {
                                                "${config.timerMinutes} min"
                                            }
                                        }
                                        TimerMode.STOPWATCH -> s.stopwatchLabel
                                        TimerMode.PRACTICE -> s.noTimerLabel
                                    }
                                }",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        Button(
                            onClick = onStartTest,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("start_omr_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = s.startOmrButton,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        }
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
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero banner card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, omrColors.sheetBorder.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_setup_hero),
                            contentDescription = stringResource(R.string.desc_hero_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            omrColors.omrThemeId.primary.copy(alpha = 0.94f),
                                            omrColors.omrThemeId.primary.copy(alpha = 0.74f),
                                            omrColors.omrThemeId.primary.copy(alpha = 0.22f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                                .widthIn(max = 280.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = s.heroBadge,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontFamily = if (language == AppLanguage.HI) null else JetBrainsMono
                                    )
                                }
                            }
                            Text(
                                text = s.heroTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = s.heroSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                }

                // Resume unfinished draft banner
                if (savedSession != null) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = omrColors.reviewBg,
                        border = BorderStroke(1.dp, omrColors.review.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Restore, contentDescription = null, tint = omrColors.review)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.unfinishedTitle, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${savedSession.config.examName} • ${savedSession.answers.size}/${savedSession.config.totalQuestions} • ${formatDuration(savedSession.elapsedSeconds)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = onDiscardSession,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("discard_draft_button")
                                ) {
                                    Text(s.discard)
                                }
                                Button(
                                    onClick = { onResumeSession(savedSession) },
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .height(48.dp)
                                        .testTag("resume_draft_button")
                                ) {
                                    Text(s.resumeTest)
                                }
                            }
                        }
                    }
                }

                // 1. Category Tabs (Rajasthan First!) & Quick Presets
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        PrimaryTabRow(
                            selectedTabIndex = selectedTabIndex,
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                        ) {
                            Tab(
                                selected = selectedTabIndex == 0,
                                onClick = {
                                    if (config.examCategory != ExamCategory.RAJASTHAN) {
                                        val firstPreset = ExamPresets.rajasthanPresets.first()
                                        onConfigChange { it.applyPreset(firstPreset) }
                                    }
                                },
                                text = { Text(s.tabRajasthan, maxLines = 1, fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.testTag("tab_rajasthan_exams")
                            )
                            Tab(
                                selected = selectedTabIndex == 1,
                                onClick = {
                                    if (config.examCategory != ExamCategory.OTHER) {
                                        val firstPreset = ExamPresets.otherPresets.first()
                                        onConfigChange { it.applyPreset(firstPreset) }
                                    }
                                },
                                text = { Text(s.tabOther, maxLines = 1, fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.testTag("tab_other_exams")
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (config.examCategory == ExamCategory.RAJASTHAN) {
                                    s.presetsRajasthanTitle
                                } else {
                                    s.presetsOtherTitle
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            presetsForTab.forEach { preset ->
                                PresetCard(
                                    preset = preset,
                                    isSelected = config.selectedPresetId == preset.id,
                                    onClick = { onConfigChange { it.applyPreset(preset) } }
                                )
                            }
                        }
                    }
                }

                // 2. Special Rajasthan 5th Option (E) Rule Card
                SetupSectionCard(title = s.fifthRuleCardTitle) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(omrColors.optionEBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Rule,
                                contentDescription = null,
                                tint = omrColors.optionE,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.fifthRuleTitle,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = s.fifthRuleDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = config.fifthOptionRuleEnabled,
                            onCheckedChange = { enabled ->
                                onConfigChange {
                                    it.copy(
                                        fifthOptionRuleEnabled = enabled,
                                        optionsCount = if (enabled) 5 else it.optionsCount,
                                        blankPenaltyEnabled = enabled
                                    )
                                }
                            },
                            modifier = Modifier.testTag("fifth_option_rule_switch")
                        )
                    }

                    if (config.fifthOptionRuleEnabled) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = omrColors.blankWarnBg,
                            border = BorderStroke(1.dp, omrColors.blankWarn.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = s.blankPenaltyTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = omrColors.blankWarn
                                    )
                                    Text(
                                        text = s.blankPenaltyDesc(formatMark(config.blankPenaltyPerQuestion)),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Switch(
                                    checked = config.blankPenaltyEnabled,
                                    onCheckedChange = { onConfigChange { c -> c.copy(blankPenaltyEnabled = it) } },
                                    modifier = Modifier.testTag("blank_penalty_switch")
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = omrColors.optionEBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = s.extraTenTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = omrColors.optionE
                                    )
                                    Text(
                                        text = s.extraTenDesc,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = config.extraTenMinutesForE,
                                    onCheckedChange = { onConfigChange { c -> c.copy(extraTenMinutesForE = it) } },
                                    modifier = Modifier.testTag("extra_10_min_setup_switch")
                                )
                            }
                        }
                    }
                }

                // 3. Exam Details Card
                SetupSectionCard(title = s.examDetailsTitle) {
                    OutlinedTextField(
                        value = config.examName,
                        onValueChange = { v -> onConfigChange { it.copy(examName = v) } },
                        label = { Text(s.examNameLabel) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exam_name_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = config.subject,
                            onValueChange = { v -> onConfigChange { it.copy(subject = v) } },
                            label = { Text(s.subjectLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = config.paperCode,
                            onValueChange = { v -> onConfigChange { it.copy(paperCode = v) } },
                            label = { Text(s.paperCodeLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(0.9f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = config.studentName,
                            onValueChange = { v -> onConfigChange { it.copy(studentName = v) } },
                            label = { Text(s.studentNameLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = config.rollNumber,
                            onValueChange = { v -> onConfigChange { it.copy(rollNumber = v) } },
                            label = { Text(s.rollNoLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(0.9f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                // 4. OMR Sheet Color Theme Picker
                SetupSectionCard(title = s.themePickerTitle) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OmrThemeId.entries.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { themeItem ->
                                    val selected = config.themeId == themeItem
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) {
                                            if (isDarkMode) themeItem.primaryContainerDark else themeItem.primaryContainerLight
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                        },
                                        border = BorderStroke(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) themeItem.primary else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(60.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .testTag("theme_option_${themeItem.name.lowercase()}")
                                            .clickable {
                                                onConfigChange { it.copy(themeId = themeItem) }
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                                                StaticBubbleSwatch("A", Color.White, themeItem.primary, themeItem.primary, 22.dp)
                                                StaticBubbleSwatch("B", themeItem.primary, themeItem.primary, Color.White, 22.dp)
                                            }
                                            Text(
                                                text = if (themeItem == OmrThemeId.CLASSIC_RED) "RSSB Pink/Red" else themeItem.displayName,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. Questions & Marking Structure
                SetupSectionCard(title = s.questionsMarkingTitle) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(25, 50, 100, 150, 200).forEach { count ->
                            FilterChip(
                                selected = config.totalQuestions == count,
                                onClick = {
                                    customQText = count.toString()
                                    onConfigChange { it.copy(totalQuestions = count) }
                                },
                                label = { Text(count.toString(), fontFamily = JetBrainsMono) }
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = customQText,
                            onValueChange = { txt ->
                                customQText = txt.filter { it.isDigit() }.take(3)
                                customQText.toIntOrNull()?.takeIf { it in 1..300 }?.let { valid ->
                                    onConfigChange { it.copy(totalQuestions = valid) }
                                }
                            },
                            label = { Text(s.customQsLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1.2f)) {
                            listOf(4 to "A–D", 5 to "A–E").forEach { (opts, lbl) ->
                                FilterChip(
                                    selected = config.optionsCount == opts,
                                    onClick = {
                                        onConfigChange {
                                            it.copy(
                                                optionsCount = opts,
                                                fifthOptionRuleEnabled = if (opts == 4) false else it.fifthOptionRuleEnabled
                                            )
                                        }
                                    },
                                    label = { Text("$opts ($lbl)", maxLines = 1) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = customPosText,
                            onValueChange = { txt ->
                                customPosText = txt.filter { it.isDigit() || it == '.' }.take(5)
                                customPosText.toDoubleOrNull()?.takeIf { it > 0.0 }?.let { valid ->
                                    onConfigChange { it.copy(marksPerCorrect = valid) }
                                }
                            },
                            label = { Text(s.posMarksLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = customNegText,
                            onValueChange = { txt ->
                                customNegText = txt.filter { it.isDigit() || it == '.' }.take(5)
                                customNegText.toDoubleOrNull()?.takeIf { it >= 0.0 }?.let { valid ->
                                    onConfigChange { it.copy(negativeMarks = valid) }
                                }
                            },
                            label = { Text(s.negPenaltyLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(0.0, 0.25, 0.33, 0.44, 0.5, 0.66, 1.0).forEach { neg ->
                            FilterChip(
                                selected = config.negativeMarks == neg,
                                onClick = {
                                    customNegText = formatMark(neg)
                                    onConfigChange { it.copy(negativeMarks = neg) }
                                },
                                label = {
                                    Text(if (neg == 0.0) s.noNegLabel else "-${formatMark(neg)}", fontFamily = if (neg == 0.0 && language == AppLanguage.HI) null else JetBrainsMono)
                                }
                            )
                        }
                    }
                }

                // 6. Timer & Strict Mode
                SetupSectionCard(title = s.timerRulesTitle) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TimerMode.entries.forEach { mode ->
                            val modeLabel = when (mode) {
                                TimerMode.COUNTDOWN -> s.countdownLabel
                                TimerMode.STOPWATCH -> s.stopwatchLabel
                                TimerMode.PRACTICE -> s.noTimerLabel
                            }
                            FilterChip(
                                selected = config.timerMode == mode,
                                onClick = { onConfigChange { it.copy(timerMode = mode) } },
                                label = { Text(modeLabel, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (config.timerMode == TimerMode.COUNTDOWN) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(60, 120, 150, 180).forEach { mins ->
                                FilterChip(
                                    selected = config.timerMinutes == mins,
                                    onClick = {
                                        customMinText = mins.toString()
                                        onConfigChange { it.copy(timerMinutes = mins) }
                                    },
                                    label = { Text("${mins}m", fontFamily = JetBrainsMono) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = customMinText,
                            onValueChange = { txt ->
                                customMinText = txt.filter { it.isDigit() }.take(3)
                                customMinText.toIntOrNull()?.takeIf { it in 1..600 }?.let { valid ->
                                    onConfigChange { it.copy(timerMinutes = valid) }
                                }
                            },
                            label = { Text(s.baseDurationLabel) },
                            leadingIcon = { Icon(Icons.Rounded.Timer, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = omrColors.subtleSurface.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.strictModeTitle, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = s.strictModeDesc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = config.strictMode,
                                onCheckedChange = { checked -> onConfigChange { it.copy(strictMode = checked) } },
                                modifier = Modifier.testTag("strict_mode_switch")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun PresetCard(
    preset: ExamPreset,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val omrColors = LocalOmrColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
        else omrColors.subtleSurface.copy(alpha = 0.5f),
        border = BorderStroke(
            width = if (isSelected) 1.8.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .testTag("preset_card_${preset.id}")
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(preset.defaultTheme.primary)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = preset.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = preset.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isSelected) {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = "Selected preset",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            } else if (preset.fifthOptionRuleEnabled) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = omrColors.optionEBg
                ) {
                    Text(
                        text = "E Rule",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMono,
                        color = omrColors.optionE,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}
