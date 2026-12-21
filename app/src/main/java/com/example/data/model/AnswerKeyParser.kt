package com.example.data.model

/**
 * Parses bulk-pasted answer keys in common student formats:
 * - "1-A, 2-C, 3-B, 4-D"
 * - "1.A 2.C 3:B 4)D"
 * - "1 A\n2 C\n3 B"
 * - "ACBDACBD..." (contiguous letters)
 * - "A, C, B, D" (delimited letters)
 */
object AnswerKeyParser {
    private val indexedRegex = Regex("(\\d+)\\s*[-.:)=\\s]\\s*([A-Ea-e])\\b")

    fun parse(rawInput: String, totalQuestions: Int, optionsCount: Int): Map<Int, String> {
        val cleaned = rawInput.trim()
        if (cleaned.isEmpty()) return emptyMap()

        val validLetters = if (optionsCount == 5) setOf('A', 'B', 'C', 'D', 'E') else setOf('A', 'B', 'C', 'D')
        val result = linkedMapOf<Int, String>()

        val matches = indexedRegex.findAll(cleaned).toList()
        if (matches.isNotEmpty()) {
            for (m in matches) {
                val qNum = m.groupValues[1].toIntOrNull() ?: continue
                val letter = m.groupValues[2].uppercase()[0]
                if (qNum in 1..totalQuestions && letter in validLetters) {
                    result[qNum] = letter.toString()
                }
            }
            if (result.isNotEmpty()) return result
        }

        // Fallback: sequential letters only (strip separators and digits)
        val letterTokens = Regex("[A-Ea-e]").findAll(cleaned.uppercase())
            .map { it.value[0] }
            .filter { it in validLetters }
            .toList()

        letterTokens.take(totalQuestions).forEachIndexed { idx, ch ->
            result[idx + 1] = ch.toString()
        }
        return result
    }
}
