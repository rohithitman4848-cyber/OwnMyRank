package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.LocalAppStrings
import com.example.data.model.stringsFor

data class OmrExtendedColors(
    val omrThemeId: OmrThemeId,
    val sheetBorder: Color,
    val bubbleRing: Color,
    val correct: Color,
    val correctBg: Color,
    val wrong: Color,
    val wrongBg: Color,
    val review: Color,
    val reviewBg: Color,
    val optionE: Color,
    val optionEBg: Color,
    val blankWarn: Color,
    val blankWarnBg: Color,
    val subtleSurface: Color,
    val isDark: Boolean
)

val LocalOmrColors = staticCompositionLocalOf {
    OmrExtendedColors(
        omrThemeId = OmrThemeId.ROYAL_BLUE,
        sheetBorder = OmrThemeId.ROYAL_BLUE.borderLight,
        bubbleRing = OmrThemeId.ROYAL_BLUE.bubbleRingLight,
        correct = CorrectGreen,
        correctBg = CorrectGreenBgLight,
        wrong = WrongRed,
        wrongBg = WrongRedBgLight,
        review = ReviewAmber,
        reviewBg = ReviewAmberBgLight,
        optionE = OptionEBlueGrey,
        optionEBg = OptionEBlueGreyBgLight,
        blankWarn = BlankOrange,
        blankWarnBg = BlankOrangeBgLight,
        subtleSurface = SurfaceSubtleLight,
        isDark = false
    )
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun OmrSheetTheme(
    omrThemeId: OmrThemeId = OmrThemeId.ROYAL_BLUE,
    darkTheme: Boolean = false,
    language: AppLanguage = AppLanguage.EN,
    content: @Composable () -> Unit
) {
    val accentForDark = when (omrThemeId) {
        OmrThemeId.CLASSIC_RED -> Color(0xFFFF6B87)
        OmrThemeId.ROYAL_BLUE -> Color(0xFF6EA2FF)
        OmrThemeId.FOREST_GREEN -> Color(0xFF4AD295)
        OmrThemeId.SLEEK_SLATE -> Color(0xFFCBD5E1)
    }
    val onAccentDark = if (omrThemeId == OmrThemeId.SLEEK_SLATE) Color(0xFF101319) else Color(0xFF0E1218)

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accentForDark,
            onPrimary = onAccentDark,
            primaryContainer = omrThemeId.primaryContainerDark,
            onPrimaryContainer = NightInk,
            secondary = accentForDark.copy(alpha = 0.85f),
            onSecondary = onAccentDark,
            secondaryContainer = NightSubtle,
            onSecondaryContainer = NightInk,
            background = NightBackground,
            onBackground = NightInk,
            surface = NightCard,
            onSurface = NightInk,
            surfaceVariant = NightSubtle,
            onSurfaceVariant = NightMuted,
            outline = NightOutline,
            outlineVariant = NightOutline.copy(alpha = 0.6f),
            error = Color(0xFFF87171),
            onError = Color(0xFF1A090A)
        )
    } else {
        lightColorScheme(
            primary = omrThemeId.primary,
            onPrimary = Color.White,
            primaryContainer = omrThemeId.primaryContainerLight,
            onPrimaryContainer = omrThemeId.primary,
            secondary = omrThemeId.primary.copy(alpha = 0.82f),
            onSecondary = Color.White,
            secondaryContainer = SurfaceSubtleLight,
            onSecondaryContainer = InkDark,
            background = PaperLight,
            onBackground = InkDark,
            surface = SurfaceCardLight,
            onSurface = InkDark,
            surfaceVariant = SurfaceSubtleLight,
            onSurfaceVariant = InkMuted,
            outline = OutlineLight,
            outlineVariant = OutlineLight.copy(alpha = 0.65f),
            error = WrongRed,
            onError = Color.White
        )
    }

    val extended = OmrExtendedColors(
        omrThemeId = omrThemeId,
        sheetBorder = if (darkTheme) omrThemeId.borderDark else omrThemeId.borderLight,
        bubbleRing = if (darkTheme) omrThemeId.bubbleRingDark else omrThemeId.bubbleRingLight,
        correct = if (darkTheme) Color(0xFF4ADE80) else CorrectGreen,
        correctBg = if (darkTheme) CorrectGreenBgDark else CorrectGreenBgLight,
        wrong = if (darkTheme) Color(0xFFF87171) else WrongRed,
        wrongBg = if (darkTheme) WrongRedBgDark else WrongRedBgLight,
        review = if (darkTheme) Color(0xFFFBBF24) else ReviewAmber,
        reviewBg = if (darkTheme) ReviewAmberBgDark else ReviewAmberBgLight,
        optionE = if (darkTheme) Color(0xFF93B4D8) else OptionEBlueGrey,
        optionEBg = if (darkTheme) OptionEBlueGreyBgDark else OptionEBlueGreyBgLight,
        blankWarn = if (darkTheme) Color(0xFFFB923C) else BlankOrange,
        blankWarnBg = if (darkTheme) BlankOrangeBgDark else BlankOrangeBgLight,
        subtleSurface = if (darkTheme) NightSubtle else SurfaceSubtleLight,
        isDark = darkTheme
    )

    CompositionLocalProvider(
        LocalOmrColors provides extended,
        LocalAppStrings provides stringsFor(language)
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = appTypographyFor(language),
            shapes = AppShapes,
            content = content
        )
    }
}
