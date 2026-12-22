package dev.deftu.textualizer.format

import dev.deftu.textualizer.Language
import dev.deftu.textualizer.Localization
import kotlin.concurrent.Volatile

/** A language can lack a topic, such as lists. That topic then comes from the next locale, down to English. */
internal class WordFinder<T : Any>(topicKey: String, private val create: (Localization) -> T) {
    private companion object {
        const val MAX_LANGUAGES = 256
    }

    private val topicMark = "\"$topicKey\""

    // Bounded by the locales there are words for.
    @Volatile
    private var byLocale: Map<String, T> = emptyMap()

    // Languages can have any code, so this one needs a limit.
    @Volatile
    private var byLanguage: Map<Language, T> = emptyMap()

    fun find(language: Language): T {
        return byLanguage[language] ?: findClosest(language).also { found ->
            val known = byLanguage
            byLanguage = (if (known.size < MAX_LANGUAGES) known else emptyMap()) + (language to found)
        }
    }

    private fun findClosest(language: Language): T {
        return WordLocales.candidates(language).firstNotNullOf { locale -> byLocale[locale] ?: load(locale) }
    }

    private fun load(locale: String): T? {
        val words = Words.find(locale)
        if (words == null || topicMark !in words) {
            return null
        }

        return create(Localization(locale) { json(locale, words) }).also { created -> byLocale += locale to created }
    }
}
