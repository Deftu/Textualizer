package dev.deftu.textualizer

import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.update
import kotlin.jvm.JvmStatic

/** Translates to the active [language]. Safe to use from several threads. */
@OptIn(ExperimentalAtomicApi::class)
public class Localization internal constructor(
    public val defaultLanguage: Language,
    private val sources: List<TranslationSource>,
    private val fallbacks: Map<Language, Language>,
    private val host: LocalizationHost?
) : Translator() {
    public companion object {
        /** @throws IllegalStateException if the sources have nothing for [defaultLanguage]. */
        public operator fun invoke(defaultLanguage: String, block: LocalizationBuilder.() -> Unit): Localization {
            return builder(defaultLanguage).apply(block).build()
        }

        @JvmStatic
        public fun builder(defaultLanguage: String): LocalizationBuilder {
            return LocalizationBuilder(Language(defaultLanguage))
        }
    }

    private val current = AtomicReference(createState(loadCatalog(), defaultLanguage))
    private val listeners = AtomicReference<List<ChangeListener>>(emptyList())

    internal val state: LocalizationState
        get() = current.load()

    override val table: LanguageTable
        get() = state.active

    /** The active language. Cannot be set if a [LocalizationHost] decides it. */
    override var language: Language
        get() = table.language
        set(value) {
            check(host == null) { "The host decides the language" }
            if (value != state.selected) {
                change { state -> createState(state.catalog, value) }
            }
        }

    /** The language that was asked for, even if there are no translations for it. */
    public val selectedLanguage: Language
        get() = host?.language ?: state.selected

    public val languages: Set<Language>
        get() = state.catalog.translations.keys

    /** Every key the sources have for [language] or the languages it falls back to. */
    public val keys: Set<String>
        get() = table.keys

    /** Another object after every change. Use it as a key to cache what you build from translations. */
    public val revision: Any
        get() = state

    init {
        host?.onChange { change { state -> createState(state.catalog, state.selected) } }
    }

    /** A translator that stays on [language], or on the closest one available. */
    public fun forLanguage(language: Language): Translator {
        return state.catalog.table(language).translator
    }

    public fun forLanguage(language: String): Translator {
        return forLanguage(Language(language))
    }

    public fun allLanguages(key: String): Map<Language, String> {
        val found = LinkedHashMap<Language, String>()
        for ((language, translations) in state.catalog.translations) {
            translations.templates[key]?.let { template -> found[language] = template.source }
        }

        return found
    }

    /** Reads the sources again. If that fails, the old translations stay. */
    public fun reload() {
        val catalog = loadCatalog()
        change { state -> createState(catalog, state.selected) }
    }

    /** Calls [listener] after every change, on the thread that made it, until the result is closed. */
    public fun onChange(listener: () -> Unit): AutoCloseable {
        // Its own object, so that a listener added twice can be removed once.
        val added = ChangeListener(listener)
        listeners.update { current -> current + added }
        return AutoCloseable { listeners.update { current -> current - added } }
    }

    internal fun createText(key: String, arguments: Arguments, language: Language?): LocalizedText {
        val content = LocalizedTextContent(this, key, arguments, language)
        return LocalizedText(host?.wrap(content) ?: content)
    }

    private inline fun change(transform: (LocalizationState) -> LocalizationState) {
        current.update(transform)
        for (listener in listeners.load()) {
            listener.action()
        }
    }

    private fun createState(catalog: Catalog, selected: Language): LocalizationState {
        return LocalizationState(catalog, selected, catalog.activeTable(host?.language ?: selected, host))
    }

    private fun loadCatalog(): Catalog {
        val templates = LinkedHashMap<Language, MutableMap<String, Template>>()
        val replaced = HashMap<Language, MutableMap<String, MutableList<String>>>()
        for (source in sources) {
            for ((language, translations) in source.load(EarlierTranslations(defaultLanguage, templates))) {
                val merged = templates.getOrPut(language, ::HashMap)
                for ((key, value) in translations) {
                    val template = Template.parse(value)
                    val previous = merged.put(key, template)?.source
                    if (previous != null && previous != template.source) {
                        replaced.getOrPut(language, ::HashMap).getOrPut(key, ::ArrayList).add(previous)
                    }
                }
            }
        }

        check(defaultLanguage in templates) {
            "There are no translations for the default language '$defaultLanguage'. Found: ${templates.keys}"
        }

        val translations = templates.mapValues { (language, loaded) ->
            LanguageTranslations(language, loaded, replaced[language].orEmpty())
        }
        return Catalog(this, translations, defaultLanguage, fallbacks)
    }

    private class ChangeListener(val action: () -> Unit)
}
