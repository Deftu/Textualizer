package dev.deftu.textualizer

import kotlin.concurrent.Volatile

internal class LanguageTable(
    val language: Language,
    private val localization: Localization,
    private val chain: List<LanguageTranslations>,
    private val isActive: Boolean,
    private val host: LocalizationHost? = null
) {
    val translator = LanguageTranslator(localization, language)

    private val overrides: Map<String, Template> by lazy(::loadOverrides)
    private val entries: Map<String, Entry> by lazy(::mergeEntries)

    // Bounded by what the host has.
    @Volatile
    private var hostEntries: Map<String, Entry> = emptyMap()

    val keys: Set<String>
        get() = entries.keys

    fun find(key: String): Entry? {
        return entries[key] ?: findInHost(key)
    }

    fun find(key: String, arguments: Arguments): Entry? {
        return arguments.selection?.let { selection -> findVersion(key, selection) } ?: find(key)
    }

    fun resolve(entry: Entry): ResolvedTranslation {
        return ResolvedTranslation(entry.key, entry.template, chain.last().namesOf(entry.key) ?: entry.template.names)
    }

    fun text(key: String): LocalizedText {
        return find(key)?.text { text(key, Arguments.NONE) } ?: text(key, Arguments.NONE)
    }

    fun text(key: String, arguments: Arguments): LocalizedText {
        return localization.createText(key, arguments.frozen(), if (isActive) null else language)
    }

    private fun findInHost(key: String): Entry? {
        if (host == null) {
            return null
        }

        hostEntries[key]?.let { entry -> return entry }
        val value = host.find(key) ?: return null
        return Entry(key, Template.parse(value)).also { entry -> hostEntries += key to entry }
    }

    /** A version in one language wins over a better one in the next language. */
    private fun findVersion(key: String, selection: Selection): Entry? {
        val hostLanguage = host?.language
        if (hostLanguage != null && chain.none { translations -> translations.isLike(hostLanguage) }) {
            findVersion(selection.keysOf(key, PluralRule.of(hostLanguage)), overrides::get)?.let { entry -> return entry }
        }

        return chain.firstNotNullOfOrNull { translations ->
            val isHostLanguage = hostLanguage != null && translations.isLike(hostLanguage)
            findVersion(selection.keysOf(key, translations.pluralRule)) { version ->
                (if (isHostLanguage) overrides[version] else null) ?: translations.templates[version]
            }
        }
    }

    private inline fun findVersion(versions: List<String>, find: (String) -> Template?): Entry? {
        return versions.firstNotNullOfOrNull { version -> find(version)?.let { template -> Entry(version, template) } }
    }

    private fun LanguageTranslations.isLike(other: Language): Boolean {
        return language.base == other.base && pluralRule === PluralRule.of(other)
    }

    private fun loadOverrides(): Map<String, Template> {
        val host = host ?: return emptyMap()
        val found = HashMap<String, Template>()
        for (key in overridableKeys()) {
            // The host may have loaded one of the sources itself. It then knows neither the sources that
            // replace it nor the closer languages of the chain.
            val value = host.findOverride(key) ?: continue
            if (chain.none { translations -> translations.isFromSource(key, value, host) }) {
                found[key] = Template.parse(value)
            }
        }

        return found
    }

    /** Also the plural forms that the sources lack, because the host's language may need them. */
    private fun overridableKeys(): Set<String> {
        val other = ".${PluralCategory.OTHER.key}"
        val keys = chain.flatMapTo(HashSet()) { translations -> translations.templates.keys }
        val plurals = keys.filter { key -> key.endsWith(other) }.map { key -> key.removeSuffix(other) }
        for (category in PluralCategory.entries) {
            plurals.mapTo(keys) { key -> "$key.${category.key}" }
        }

        return keys
    }

    private fun mergeEntries(): Map<String, Entry> {
        val merged = HashMap<String, Entry>()
        for (translations in chain.asReversed()) {
            translations.templates.forEach { (key, template) -> merged[key] = Entry(key, template) }
        }

        overrides.forEach { (key, template) -> merged[key] = Entry(key, template) }
        return merged
    }
}
