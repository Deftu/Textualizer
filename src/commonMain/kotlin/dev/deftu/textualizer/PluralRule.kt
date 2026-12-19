package dev.deftu.textualizer

import dev.deftu.textualizer.PluralCategory.FEW
import dev.deftu.textualizer.PluralCategory.MANY
import dev.deftu.textualizer.PluralCategory.ONE
import dev.deftu.textualizer.PluralCategory.OTHER
import dev.deftu.textualizer.PluralCategory.TWO
import dev.deftu.textualizer.PluralCategory.ZERO
import kotlin.math.abs

/** The cardinal rules of Unicode CLDR, for whole numbers. */
internal fun interface PluralRule {
    companion object {
        private const val MILLION = 1_000_000L

        private val NONE = PluralRule { OTHER }
        private val ONE_ONLY = PluralRule { n -> if (n == 1L) ONE else OTHER }
        private val ZERO_OR_ONE = PluralRule { n -> if (n <= 1) ONE else OTHER }

        private val ONE_AND_MILLIONS = PluralRule { n ->
            when {
                n == 1L -> ONE
                n != 0L && n % MILLION == 0L -> MANY
                else -> OTHER
            }
        }

        private val ZERO_OR_ONE_AND_MILLIONS = PluralRule { n ->
            when {
                n <= 1 -> ONE
                n % MILLION == 0L -> MANY
                else -> OTHER
            }
        }

        private val EAST_SLAVIC = PluralRule { n ->
            when {
                n % 10 == 1L && n % 100 != 11L -> ONE
                n % 10 in 2..4 && n % 100 !in 12..14 -> FEW
                else -> MANY
            }
        }

        private val SOUTH_SLAVIC = PluralRule { n ->
            when {
                n % 10 == 1L && n % 100 != 11L -> ONE
                n % 10 in 2..4 && n % 100 !in 12..14 -> FEW
                else -> OTHER
            }
        }

        private val POLISH = PluralRule { n ->
            when {
                n == 1L -> ONE
                n % 10 in 2..4 && n % 100 !in 12..14 -> FEW
                else -> MANY
            }
        }

        private val CZECH = PluralRule { n ->
            when (n) {
                1L -> ONE
                in 2..4 -> FEW
                else -> OTHER
            }
        }

        private val SLOVENIAN = PluralRule { n ->
            when (n % 100) {
                1L -> ONE
                2L -> TWO
                in 3..4 -> FEW
                else -> OTHER
            }
        }

        private val LITHUANIAN = PluralRule { n ->
            when {
                n % 100 in 11..19 || n % 10 == 0L -> OTHER
                n % 10 == 1L -> ONE
                else -> FEW
            }
        }

        private val LATVIAN = PluralRule { n ->
            when {
                n % 10 == 0L || n % 100 in 11..19 -> ZERO
                n % 10 == 1L -> ONE
                else -> OTHER
            }
        }

        private val ROMANIAN = PluralRule { n ->
            when {
                n == 1L -> ONE
                n == 0L || n % 100 in 1..19 -> FEW
                else -> OTHER
            }
        }

        private val ARABIC = PluralRule { n ->
            when {
                n == 0L -> ZERO
                n == 1L -> ONE
                n == 2L -> TWO
                n % 100 in 3..10 -> FEW
                n % 100 in 11..99 -> MANY
                else -> OTHER
            }
        }

        private val HEBREW = PluralRule { n ->
            when (n) {
                1L -> ONE
                2L -> TWO
                else -> OTHER
            }
        }

        private val IRISH = PluralRule { n ->
            when (n) {
                1L -> ONE
                2L -> TWO
                in 3..6 -> FEW
                in 7..10 -> MANY
                else -> OTHER
            }
        }

        private val SCOTTISH_GAELIC = PluralRule { n ->
            when (n) {
                1L, 11L -> ONE
                2L, 12L -> TWO
                in 3..10, in 13..19 -> FEW
                else -> OTHER
            }
        }

        private val MANX = PluralRule { n ->
            when {
                n % 10 == 1L -> ONE
                n % 10 == 2L -> TWO
                n % 20 == 0L -> FEW
                else -> OTHER
            }
        }

        private val WELSH = PluralRule { n ->
            when (n) {
                0L -> ZERO
                1L -> ONE
                2L -> TWO
                3L -> FEW
                6L -> MANY
                else -> OTHER
            }
        }

        private val BRETON = PluralRule { n ->
            val tens = n % 100 / 10
            val hasOwnForm = tens != 1L && tens != 7L && tens != 9L
            when {
                n % 10 == 1L && hasOwnForm -> ONE
                n % 10 == 2L && hasOwnForm -> TWO
                (n % 10 in 3..4 || n % 10 == 9L) && hasOwnForm -> FEW
                n != 0L && n % MILLION == 0L -> MANY
                else -> OTHER
            }
        }

        private val MALTESE = PluralRule { n ->
            when {
                n == 1L -> ONE
                n == 2L -> TWO
                n == 0L || n % 100 in 3..10 -> FEW
                n % 100 in 11..19 -> MANY
                else -> OTHER
            }
        }

        private val CORNISH = PluralRule { n ->
            val twenties = n % 20
            val thousands = n % 100_000 / 1_000
            val isLargeTwo = n % 1_000 == 0L && (thousands in 1..20 || thousands != 0L && thousands % 20 == 0L) ||
                n % MILLION == 100_000L
            when {
                n == 0L -> ZERO
                n == 1L -> ONE
                twenties == 2L || isLargeTwo -> TWO
                twenties == 3L -> FEW
                twenties == 1L -> MANY
                else -> OTHER
            }
        }

        private val TACHELHIT = PluralRule { n ->
            when (n) {
                in 0..1 -> ONE
                in 2..10 -> FEW
                else -> OTHER
            }
        }

        private val ICELANDIC = PluralRule { n -> if (n % 10 == 1L && n % 100 != 11L) ONE else OTHER }

        private val FILIPINO = PluralRule { n ->
            if (n <= 3 || n % 10 != 4L && n % 10 != 6L && n % 10 != 9L) ONE else OTHER
        }

        private val TAMAZIGHT = PluralRule { n -> if (n <= 1 || n in 11..99) ONE else OTHER }

        private val ZERO_AND_ONE = PluralRule { n ->
            when (n) {
                0L -> ZERO
                1L -> ONE
                else -> OTHER
            }
        }

        @Suppress("CyclomaticComplexMethod")
        fun of(language: Language): PluralRule {
            return when (language.base) {
                "bm", "bo", "dz", "hnj", "id", "ig", "ii", "in", "ja", "jbo", "jv", "jw", "kde", "kea", "km", "ko",
                "lkt", "lo", "ms", "my", "nqo", "osa", "sah", "ses", "sg", "su", "th", "to", "tpi", "vi", "wo", "yo",
                "yue", "zh" -> NONE

                "ak", "am", "as", "bho", "bn", "csw", "doi", "fa", "ff", "gu", "guw", "hi", "hy", "kab", "kn", "ln",
                "mg", "nso", "pa", "pcm", "si", "ti", "wa", "zu" -> ZERO_OR_ONE

                "pt" -> if (language.code == "pt_pt") ONE_AND_MILLIONS else ZERO_OR_ONE_AND_MILLIONS
                "fr" -> ZERO_OR_ONE_AND_MILLIONS
                "ca", "es", "it", "lld", "scn", "vec" -> ONE_AND_MILLIONS
                "be", "ru", "uk" -> EAST_SLAVIC
                "bs", "hr", "sh", "sr" -> SOUTH_SLAVIC
                "pl" -> POLISH
                "cs", "sk" -> CZECH
                "dsb", "hsb", "sl" -> SLOVENIAN
                "lt" -> LITHUANIAN
                "lv", "prg" -> LATVIAN
                "mo", "ro" -> ROMANIAN
                "ar", "ars" -> ARABIC
                "he", "iw", "iu", "naq", "sat", "se", "sma", "smi", "smj", "smn", "sms" -> HEBREW
                "ga" -> IRISH
                "gd" -> SCOTTISH_GAELIC
                "gv" -> MANX
                "cy" -> WELSH
                "br" -> BRETON
                "kw" -> CORNISH
                "shi" -> TACHELHIT
                "mt" -> MALTESE
                "is", "mk" -> ICELANDIC
                "ceb", "fil", "tl" -> FILIPINO
                "tzm" -> TAMAZIGHT
                "blo", "ksh", "lag" -> ZERO_AND_ONE
                else -> ONE_ONLY
            }
        }
    }

    fun categoryOf(magnitude: Long): PluralCategory

    fun select(count: Long): PluralCategory {
        // Long.MIN_VALUE has no positive counterpart. No rule looks past the last six digits of a large number.
        return categoryOf(abs(if (count == Long.MIN_VALUE) count + MILLION else count))
    }
}
