package dev.deftu.textualizer.download

import dev.deftu.textualizer.Language

/** Crowdin leaves the region out for most languages: French is `fr` there, and `fr_fr` in most language files. */
internal object CrowdinLanguages {
    private val ALIASES = mapOf("in" to "id", "iw" to "he", "nb" to "no", "tl" to "fil")

    /** For languages whose main region is not named like the language, and which have files for others too. */
    private val MAIN_REGIONS = mapOf("be" to "be_by", "en" to "en_us", "sr" to "sr_sp")

    /** The one of [known] that Crowdin means by [language], or [language] itself. */
    fun match(language: Language, known: Set<Language>): Language {
        if (language in known || language.code != language.base) {
            return language
        }

        val candidates = known.filter { candidate -> candidate.base == language.base }
            .ifEmpty { known.filter { candidate -> areRelated(candidate, language) } }
        return candidates.singleOrNull()
            ?: candidates.firstOrNull { candidate -> candidate.code == "${candidate.base}_${candidate.base}" }
            ?: candidates.firstOrNull { candidate -> candidate.code == MAIN_REGIONS[candidate.base] }
            ?: language
    }

    fun areRelated(first: Language, second: Language): Boolean {
        return familyOf(first) == familyOf(second)
    }

    private fun familyOf(language: Language): String {
        return ALIASES[language.base] ?: language.base
    }
}
