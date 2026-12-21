package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage

@Composable
fun LanguageToggle(
    language: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBg = MaterialTheme.colorScheme.primary
    val activeFg = MaterialTheme.colorScheme.onPrimary
    val inactiveFg = MaterialTheme.colorScheme.onSurfaceVariant
    val desc = if (language == AppLanguage.EN) {
        "Switch language to Hindi"
    } else {
        "भाषा अंग्रेजी में बदलें"
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("language_toggle")
            .semantics { contentDescription = desc }
            .clickable(role = Role.Button, onClick = onToggle)
    ) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier.padding(2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                LanguageChipSegment(
                    label = AppLanguage.EN.shortLabel,
                    selected = language == AppLanguage.EN,
                    activeBg = activeBg,
                    activeFg = activeFg,
                    inactiveFg = inactiveFg
                )
                LanguageChipSegment(
                    label = AppLanguage.HI.shortLabel,
                    selected = language == AppLanguage.HI,
                    activeBg = activeBg,
                    activeFg = activeFg,
                    inactiveFg = inactiveFg
                )
            }
        }
    }
}

@Composable
private fun LanguageChipSegment(
    label: String,
    selected: Boolean,
    activeBg: Color,
    activeFg: Color,
    inactiveFg: Color
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) activeBg else Color.Transparent)
            .padding(horizontal = 7.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) activeFg else inactiveFg,
            maxLines = 1
        )
    }
}
