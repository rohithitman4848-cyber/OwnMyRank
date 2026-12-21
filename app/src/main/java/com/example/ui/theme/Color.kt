package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Shared semantic surface tokens — Precision Academic Stationery aesthetic
val PaperLight = Color(0xFFFAF8F3)
val SurfaceCardLight = Color(0xFFFFFFFF)
val SurfaceSubtleLight = Color(0xFFF2EFE8)
val InkDark = Color(0xFF1A1E28)
val InkMuted = Color(0xFF5D6577)
val OutlineLight = Color(0xFFDCD6C9)

val NightBackground = Color(0xFF101319)
val NightCard = Color(0xFF181D26)
val NightSubtle = Color(0xFF212734)
val NightInk = Color(0xFFF2F4F8)
val NightMuted = Color(0xFF9AA3B5)
val NightOutline = Color(0xFF2E3646)

// Evaluation semantic colors
val CorrectGreen = Color(0xFF16A34A)
val CorrectGreenBgLight = Color(0xFFE6F7EC)
val CorrectGreenBgDark = Color(0xFF132D1E)

val WrongRed = Color(0xFFDC2626)
val WrongRedBgLight = Color(0xFFFEECEC)
val WrongRedBgDark = Color(0xFF341618)

val ReviewAmber = Color(0xFFD97706)
val ReviewAmberBgLight = Color(0xFFFEF3C7)
val ReviewAmberBgDark = Color(0xFF362811)

val OptionEBlueGrey = Color(0xFF476282)
val OptionEBlueGreyBgLight = Color(0xFFE9EFF6)
val OptionEBlueGreyBgDark = Color(0xFF1D2938)

val BlankOrange = Color(0xFFEA580C)
val BlankOrangeBgLight = Color(0xFFFFF1E6)
val BlankOrangeBgDark = Color(0xFF382012)

val TimerDanger = Color(0xFFDC2626)

// Graphite pencil bubble fill tones
val BubbleGraphiteCore = Color(0xFF1F2329)
val BubbleGraphiteMid = Color(0xFF353B45)
val BubbleGraphiteLight = Color(0xFF4F5765)

enum class OmrThemeId(
    val displayName: String,
    val primaryHex: Int,
    val accentHex: Int,
    val tintHex: Int,
    val borderHex: Int,
    val primary: Color,
    val primaryContainerLight: Color,
    val primaryContainerDark: Color,
    val borderLight: Color,
    val borderDark: Color,
    val bubbleRingLight: Color,
    val bubbleRingDark: Color
) {
    CLASSIC_RED(
        displayName = "Classic Pink/Red",
        primaryHex = 0xFFC82848.toInt(),
        accentHex = 0xFFE0526F.toInt(),
        tintHex = 0xFFFCEBF0.toInt(),
        borderHex = 0xFFD96B82.toInt(),
        primary = Color(0xFFC82848),
        primaryContainerLight = Color(0xFFFCEBF0),
        primaryContainerDark = Color(0xFF3A1822),
        borderLight = Color(0xFFE296A6),
        borderDark = Color(0xFF6B2A3A),
        bubbleRingLight = Color(0xFFC82848),
        bubbleRingDark = Color(0xFFF0738D)
    ),
    ROYAL_BLUE(
        displayName = "Royal Blue",
        primaryHex = 0xFF1D4ED8.toInt(),
        accentHex = 0xFF3B82F6.toInt(),
        tintHex = 0xFFEDF3FF.toInt(),
        borderHex = 0xFF6C96E8.toInt(),
        primary = Color(0xFF1D4ED8),
        primaryContainerLight = Color(0xFFEBF2FF),
        primaryContainerDark = Color(0xFF172546),
        borderLight = Color(0xFF8AAEEF),
        borderDark = Color(0xFF2D4A8C),
        bubbleRingLight = Color(0xFF1D4ED8),
        bubbleRingDark = Color(0xFF6CA0FF)
    ),
    FOREST_GREEN(
        displayName = "Forest Green",
        primaryHex = 0xFF147A4B.toInt(),
        accentHex = 0xFF22A066.toInt(),
        tintHex = 0xFFE9F7F0.toInt(),
        borderHex = 0xFF67B992.toInt(),
        primary = Color(0xFF147A4B),
        primaryContainerLight = Color(0xFFE7F6EE),
        primaryContainerDark = Color(0xFF132D22),
        borderLight = Color(0xFF7EC5A2),
        borderDark = Color(0xFF285F47),
        bubbleRingLight = Color(0xFF147A4B),
        bubbleRingDark = Color(0xFF4FD191)
    ),
    SLEEK_SLATE(
        displayName = "Sleek Slate",
        primaryHex = 0xFF242936.toInt(),
        accentHex = 0xFF475569.toInt(),
        tintHex = 0xFFECEFF4.toInt(),
        borderHex = 0xFF828CA0.toInt(),
        primary = Color(0xFF242936),
        primaryContainerLight = Color(0xFFEAECEF),
        primaryContainerDark = Color(0xFF282F3D),
        borderLight = Color(0xFF9AA3B5),
        borderDark = Color(0xFF4A5568),
        bubbleRingLight = Color(0xFF333B4D),
        bubbleRingDark = Color(0xFFC2CAD8)
    )
}
