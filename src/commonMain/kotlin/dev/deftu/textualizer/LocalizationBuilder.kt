package dev.deftu.textualizer

public class LocalizationBuilder internal constructor(public val defaultLanguage: Language) {
    private val sources = mutableListOf<TranslationSource>()
    private val fallbacks = mutableMapOf<Language, Language>()
    private var host: LocalizationHost? = null

    /** Where two sources have the same translation, the one added last wins. */
    public fun source(source: TranslationSource): LocalizationBuilder {
        sources.add(source)
        return this
    }

    public fun translations(language: String, translations: Map<String, String>): LocalizationBuilder {
        val loaded = mapOf(Language(language) to translations.toMap())
        return source { loaded }
    }

    public fun translations(language: String, vararg translations: Pair<String, String>): LocalizationBuilder {
        return translations(language, translations.toMap())
    }

    /** Adds the content of a language file. */
    public fun json(language: String, text: String): LocalizationBuilder {
        return translations(language, LanguageFile.parse(language, text))
    }

    /** Uses [to] for what [from] does not have, before trying other regions and the default language. */
    public fun fallback(from: String, to: String): LocalizationBuilder {
        fallbacks[Language(from)] = Language(to)
        return this
    }

    public fun host(host: LocalizationHost): LocalizationBuilder {
        this.host = host
        return this
    }

    public fun build(): Localization {
        return Localization(defaultLanguage, sources.toList(), fallbacks.toMap(), host)
    }
}
