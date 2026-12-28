package dev.deftu.textualizer

internal class Catalog(
    private val localization: Localization,
    val translations: Map<Language, LanguageTranslations>,
    private val defaultLanguage: Language,
    private val fallbacks: Map<Language, Language>
) {
    private companion object {
        // Readers of one script often cannot read the other.
        val TRADITIONAL_CHINESE = setOf("zh_tw", "zh_hk", "zh_mo")
    }

    private val tables: Map<Language, LanguageTable> = translations.keys.associateWith { language ->
        LanguageTable(language, localization, chainOf(language), isActive = false)
    }

    fun table(language: Language): LanguageTable {
        return tables[language] ?: tables.getValue(resolve(language))
    }

    fun activeTable(language: Language, host: LocalizationHost?): LanguageTable {
        val resolved = if (language in translations) language else resolve(language)
        return LanguageTable(
            language = if (host == null) resolved else language,
            localization = localization,
            chain = chainOf(resolved),
            isActive = true,
            host = host
        )
    }

    private fun resolve(language: Language): Language {
        return declaredFallbacks(language).firstOrNull { fallback -> fallback in translations }
            ?: closest(language)
            ?: defaultLanguage
    }

    private fun chainOf(language: Language): List<LanguageTranslations> {
        val languages = LinkedHashSet<Language>()
        languages.add(language)
        languages.addAll(declaredFallbacks(language))
        closest(language)?.let(languages::add)
        if (language != defaultLanguage) languages.remove(defaultLanguage)
        languages.add(defaultLanguage)
        return languages.mapNotNull(translations::get)
    }

    private fun declaredFallbacks(language: Language): Set<Language> {
        val found = LinkedHashSet<Language>()
        var next = fallbacks[language]
        while (next != null && found.add(next)) {
            next = fallbacks[next]
        }

        return found
    }

    private fun closest(language: Language): Language? {
        val candidates = translations.keys.filter { candidate ->
            candidate != language &&
                candidate.base == language.base &&
                isTraditionalChinese(candidate) == isTraditionalChinese(language)
        }
        return candidates.minWithOrNull(
            compareBy<Language> { candidate -> candidate != defaultLanguage }
                .thenBy { candidate -> candidate.code != "${language.base}_${language.base}" }
                .thenBy { candidate -> candidate.code }
        )
    }

    private fun isTraditionalChinese(language: Language): Boolean {
        return language.code in TRADITIONAL_CHINESE || language.code.startsWith("zh_hant")
    }
}
