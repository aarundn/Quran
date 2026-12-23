package com.example.quran.domain.search

import com.example.quran.domain.model.SurahInfo
import java.text.Normalizer

private const val SMALL_ALEF = '\u0670'

/**
 * Uthmani text reduced to letters that ordinary spelling can find, so that الكتاب finds ٱلۡكِتَٰبُ.
 * An alef that is written small, or as a waw or ya, becomes ~ and a hamza without a letter becomes '.
 */
class SearchableText(private val text: String) {
    private val letters: String
    private val positions: IntArray

    init {
        val letters = StringBuilder()
        val positions = mutableListOf<Int>()
        var index = 0
        while (index < text.length) {
            val char = text[index]
            val writtenAsAlef = text.getOrNull(index + 1) == SMALL_ALEF &&
                (char == 'و' || (char == 'ى' || char == 'ي') && text.wordGoesOnAt(index + 2))
            val letter = when {
                writtenAsAlef || char == SMALL_ALEF -> '~'
                char == 'ء' || char == '\u0654' || char == '\u0655' -> '\''
                char in "أإآٱا" -> 'ا'
                char == 'ة' -> 'ه'
                char in "ىئ\u06D2\u06E7" -> 'ي'
                char == 'ؤ' -> 'و'
                char.isArabicLetter() -> char
                char.isWhitespace() && letters.isNotEmpty() && letters.last() != ' ' -> ' '
                else -> null
            }
            if (letter != null) {
                letters.append(letter)
                positions += index
            }
            index += if (writtenAsAlef) 2 else 1
        }
        this.letters = letters.toString()
        this.positions = positions.toIntArray()
    }

    /** The whole words of the text that hold the first match. */
    fun find(pattern: Regex): IntRange? {
        val match = pattern.find(letters)?.range?.takeUnless { it.isEmpty() } ?: return null
        val start = (positions[match.first] downTo 0).firstOrNull { text[it].isWhitespace() }?.plus(1) ?: 0
        val end = (positions[match.last]..text.lastIndex).firstOrNull { text[it].isWhitespace() } ?: text.length
        return start until end
    }
}

/** Finds the words however their hamzas, alefs and spaces are typed. Null without Arabic letters. */
fun searchPattern(query: String): Regex? {
    val letters = query.trim().filter { it.isArabicLetter() || it.isWhitespace() }
    if (letters.isBlank()) return null
    val parts = letters.mapIndexedNotNull { index, char ->
        val doubled = letters.getOrNull(index - 1) == char
        when {
            char.isWhitespace() -> if (doubled) null else " ?"
            // The Mushaf writes one letter in words such as الليل, but two in the name of Allah.
            doubled && (char == 'ي' || char == 'و' || char == 'ل' && letters.getOrNull(index + 1) != 'ه') -> "$char?"
            char == 'ا' || char == 'ٱ' -> "[ا~]"
            char in "أإآ" -> "[ا~']"
            char == 'ئ' -> "[ي']"
            char == 'ؤ' -> "[و']"
            char == 'ء' -> "'?"
            char == 'ة' -> "[هت]"
            char == 'ى' -> "[يا]"
            else -> char.toString()
        }
    }
    return Regex(parts.joinToString("[~']*"))
}

fun SurahInfo.matches(query: String): Boolean {
    val name = query.trim().removePrefix("سورة ")
    val latin = name.latinLetters()
    return searchPattern(name)?.let { SearchableText(this.name).find(it) } != null ||
        latin.isNotEmpty() && latin in englishName.latinLetters()
}

private fun String.latinLetters() = Normalizer.normalize(lowercase(), Normalizer.Form.NFD).filter { it in 'a'..'z' }

private fun String.wordGoesOnAt(start: Int): Boolean =
    (start..lastIndex).firstOrNull { this[it].isArabicLetter() || this[it].isWhitespace() }?.let { this[it].isArabicLetter() } ?: false

private fun Char.isArabicLetter() = this in '\u0621'..'\u063A' || this in '\u0641'..'\u064A' || this == 'ٱ' || this == '\u06D2'
