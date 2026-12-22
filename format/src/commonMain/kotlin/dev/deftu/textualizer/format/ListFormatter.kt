package dev.deftu.textualizer.format

import dev.deftu.textualizer.Language
import dev.deftu.textualizer.Localization

internal class ListFormatter(localization: Localization) {
    companion object {
        private val FINDER = WordFinder("list.and.two", ::ListFormatter)

        // CLDR's data does not have these. ICU has the same rules in its code.
        private val SPECIAL_CASES = listOf(
            // Before the sound of the word itself: "Ana e Inés", but "Ana y Hiena".
            SpecialCase("es", " y ", " e ", "[iI].*|[hH][iI]([^aeAE].*)?".toRegex()),
            SpecialCase("es", " o ", " u ", "([oO]|[hH][oO]|8).*|11".toRegex()),
            // Before anything that does not start with a Hebrew letter.
            SpecialCase("he", " \u05D5", " \u05D5-", "[^\u0590-\u05FF].*".toRegex())
        )

        fun of(language: Language): ListFormatter {
            return FINDER.find(language)
        }
    }

    private val specialCases = SPECIAL_CASES.filter { case -> case.language == localization.language.base }
    private val and = Patterns(localization, "list.and")
    private val or = Patterns(localization, "list.or")

    /** [last] is the text of the last value, which can change the word before it. */
    inline fun <T> forEach(
        values: List<T>,
        type: ListType,
        last: String,
        literal: (String) -> Unit,
        value: (T) -> Unit
    ) {
        val patterns = if (type == ListType.AND) and else or
        for ((index, current) in values.withIndex()) {
            if (index == 0) {
                value(current)
                continue
            }

            val isLast = index == values.lastIndex
            val pattern = patterns.at(index, isLast)
            literal(if (isLast) separatorBefore(last, pattern.separator) else pattern.separator)
            value(current)
            literal(pattern.end)
        }
    }

    fun separatorBefore(last: String, separator: String): String {
        val case = specialCases.firstOrNull { case ->
            case.separator == separator && case.names.matches(last)
        }
        return case?.replacement ?: separator
    }

    class Patterns(localization: Localization, key: String) {
        private val two = Pattern(localization, "$key.two")
        private val start = Pattern(localization, "$key.start")
        private val middle = Pattern(localization, "$key.middle")
        private val end = Pattern(localization, "$key.end")

        /** The pattern that adds the value at [index] to those before it. */
        fun at(index: Int, isLast: Boolean): Pattern {
            return when {
                index == 1 -> if (isLast) two else start
                isLast -> end
                else -> middle
            }
        }
    }

    /** `{first}` always comes first in CLDR, so a list can be written from start to end. */
    class Pattern(localization: Localization, key: String) {
        val separator: String
        val end: String

        init {
            val (separator, end) = localization.string(key).removePrefix("{first}").split("{second}")
            this.separator = separator
            this.end = end
        }
    }

    private class SpecialCase(val language: String, val separator: String, val replacement: String, val names: Regex)
}
