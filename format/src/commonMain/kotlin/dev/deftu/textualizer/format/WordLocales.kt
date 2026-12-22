package dev.deftu.textualizer.format

import dev.deftu.textualizer.Language

internal object WordLocales {
    private const val DEFAULT = "en"

    // Script codes have four.
    private const val MAX_REGION_LENGTH = 3

    /** Old codes, which Java 8 and Minecraft still use. */
    private val ALIASES = mapOf(
        "in" to "id",
        "iw" to "he",
        "jw" to "jv",
        "mo" to "ro",
        "sh" to "sr_latn",
        "tl" to "fil"
    )

    /** Codes that do not say which script they mean. `sr_cs` is Latin in Minecraft. */
    private val SCRIPTS = mapOf(
        "sr_ba" to "sr_cyrl",
        "sr_cs" to "sr_latn",
        "sr_me" to "sr_latn",
        "yue_cn" to "yue_hans",
        "zh_hk" to "zh_hant",
        "zh_mo" to "zh_hant",
        "zh_sg" to "zh_hans",
        "zh_tw" to "zh_hant"
    )

    /** Locales with the words of another one that their code does not name. */
    private val PARENTS = mapOf(
        "ht" to "fr",
        "nb" to "no",
        "nn" to "no",
        "zh_hans_mo" to "zh_hans_hk",
        "zh_hans_sg" to "zh_hans_hk",
        "zh_hant_mo" to "zh_hant_hk"
    )

    /** What most regions of a language share, where that is not what its main region uses. */
    private val SHARED = mapOf("en" to "en_001", "es" to "es_419", "pt" to "pt_pt")

    /** The regions that [SHARED] is not for. `en_ud` is Minecraft's upside down English. */
    private val MAIN_REGIONS = setOf(
        "en_us", "en_ae", "en_as", "en_bi", "en_gu", "en_mh", "en_mp", "en_ph", "en_pr", "en_ud", "en_um", "en_vi",
        "es_es", "es_ea", "es_gq", "es_ic", "es_ph",
        "pt_br"
    )

    /** The locales whose words suit [language], the closest one first. */
    fun candidates(language: Language): Set<String> {
        val base = SCRIPTS[language.code] ?: ALIASES[language.base] ?: language.base

        val found = LinkedHashSet<String>()
        var next: String? = base + language.code.removePrefix(language.base)
        while (next != null) {
            found.add(next)
            next = parentOf(next)
        }

        found.add(DEFAULT)
        return found
    }

    private fun parentOf(locale: String): String? {
        PARENTS[locale]?.let { parent -> return parent }
        if ('_' !in locale) {
            return null
        }

        val parent = locale.substringBeforeLast('_')
        val isRegion = locale.length - parent.length - 1 <= MAX_REGION_LENGTH
        val shared = if (isRegion && locale !in MAIN_REGIONS) SHARED[parent] else null
        return if (shared == null || shared == locale) parent else shared
    }
}
