package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AnswerKeyParser
import com.example.data.model.ExamConfig
import com.example.data.model.LocalAppStrings
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalOmrColors

@Composable
fun AnswerKeyModal(
    config: ExamConfig,
    initialKey: Map<Int, String> = emptyMap(),
    isTimeUp: Boolean = false,
    onDismiss: () -> Unit,
    onEvaluate: (Map<Int, String>) -> Unit
) {
    val omrColors = LocalOmrColors.current
    val s = LocalAppStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val keyMap = remember {
        mutableStateMapOf<Int, String>().apply { putAll(initialKey) }
    }
    var bulkText by remember { mutableStateOf("") }
    val parsedBulk = remember(bulkText, config.totalQuestions, config.optionsCount, config.fifthOptionRuleEnabled) {
        AnswerKeyParser.parse(bulkText, config.totalQuestions, config.keyOptionLabels.size)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                        .padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isTimeUp) s.answerKeyTimeUpTitle else s.answerKeyTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = s.answerKeySubtitle(config.totalQuestions),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_answer_key_modal")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = s.closeBtn)
                    }
                }

                // 3-tab selector: Quick Grid / Bulk Paste / Skip
                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text(s.tabQuickGrid, maxLines = 1) },
                        icon = { Icon(Icons.Rounded.GridView, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("tab_quick_grid")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text(s.tabBulkPaste, maxLines = 1) },
                        icon = { Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("tab_bulk_paste")
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text(s.tabSkipKey, maxLines = 1) },
                        icon = { Icon(Icons.Rounded.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("tab_skip_key")
                    )
                }

                when (selectedTab) {
                    0 -> {
                        // Quick Grid Input
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = s.keysFilled(keyMap.size, config.totalQuestions),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (keyMap.isNotEmpty()) {
                                    OutlinedButton(
                                        onClick = { keyMap.clear() },
                                        modifier = Modifier.testTag("clear_all_keys_button")
                                    ) {
                                        Text(s.clearAll)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 200.dp, max = 330.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items((1..config.totalQuestions).toList(), key = { it }) { q ->
                                    val selectedOpt = keyMap[q]
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(omrColors.subtleSurface.copy(alpha = 0.65f))
                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Q$q",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = JetBrainsMono,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.width(44.dp),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            config.keyOptionLabels.forEach { opt ->
                                                val isChosen = selectedOpt == opt
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .size(38.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isChosen) omrColors.correct
                                                            else MaterialTheme.colorScheme.surface
                                                        )
                                                        .border(
                                                            width = 1.5.dp,
                                                            color = if (isChosen) omrColors.correct
                                                            else MaterialTheme.colorScheme.outline,
                                                            shape = CircleShape
                                                        )
                                                        .clickable {
                                                            if (isChosen) keyMap.remove(q) else keyMap[q] = opt
                                                        }
                                                ) {
                                                    Text(
                                                        text = opt,
                                                        fontFamily = JetBrainsMono,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        color = if (isChosen) MaterialTheme.colorScheme.surface
                                                        else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // Bulk Paste Input
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = s.bulkFormatTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "1-A, 2-C, 3-B  •  1.A 2.B 3.D  •  ACBD...",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = bulkText,
                                onValueChange = { bulkText = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .testTag("bulk_answer_key_input"),
                                placeholder = {
                                    Text(
                                        s.bulkPlaceholder,
                                        fontFamily = JetBrainsMono
                                    )
                                },
                                shape = RoundedCornerShape(14.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (parsedBulk.isNotEmpty()) omrColors.correctBg else omrColors.subtleSurface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = if (parsedBulk.isNotEmpty()) omrColors.correct
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = if (parsedBulk.isNotEmpty()) {
                                            val preview = parsedBulk.entries.take(5).joinToString(", ") { "${it.key}-${it.value}" } +
                                                if (parsedBulk.size > 5) "…" else ""
                                            s.bulkDetected(parsedBulk.size, preview)
                                        } else {
                                            s.bulkEmpty
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            if (parsedBulk.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        keyMap.clear()
                                        keyMap.putAll(parsedBulk)
                                        selectedTab = 0
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(s.previewInGrid)
                                }
                            }
                        }
                    }

                    2 -> {
                        // Skip Answer Key
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.SkipNext,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = s.skipTitle,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = s.skipDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Footer CTA bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (selectedTab != 2) {
                        OutlinedButton(
                            onClick = { onEvaluate(emptyMap()) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("skip_key_footer_button")
                        ) {
                            Text(s.skipKeyBtn, maxLines = 1)
                        }
                        Button(
                            onClick = {
                                val finalKey = if (selectedTab == 1 && parsedBulk.isNotEmpty()) {
                                    parsedBulk
                                } else {
                                    keyMap.toMap()
                                }
                                onEvaluate(finalKey)
                            },
                            enabled = (selectedTab == 0 && keyMap.isNotEmpty()) ||
                                (selectedTab == 1 && parsedBulk.isNotEmpty()),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("evaluate_sheet_button")
                        ) {
                            Text(s.evaluateBtn, maxLines = 1)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(s.backBtn, maxLines = 1)
                        }
                        Button(
                            onClick = { onEvaluate(emptyMap()) },
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("confirm_skip_save_button")
                        ) {
                            Text(s.saveDownloadBtn, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
