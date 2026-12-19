package dev.deftu.textualizer

/** What the sources before a [TranslationSource] have loaded. */
public class EarlierTranslations internal constructor(
    public val defaultLanguage: Language,
    private val templates: Map<Language, Map<String, Template>>
) {
    private companion object {
        /** A variant and a plural form. */
        private const val MAX_ENDINGS = 2
    }

    public val languages: Set<Language>
        get() = templates.keys.toSet()

    /**
     * Whether [value] can be a translation of [key]. The default language must have the key, and [value] must not be
     * blank, the same text, or have a `{name}` that the default text lacks.
     *
     * A version that only other languages have, such as `tickets.few`, is compared with `tickets.other`.
     */
    public fun accepts(key: String, value: String): Boolean {
        val defaults = templates[defaultLanguage] ?: return false
        // Such as `pets.female.few`, where the default language only has `pets.other`.
        val general = generateSequence(key) { version -> version.substringBeforeLast('.', "").ifEmpty { null } }
            .take(MAX_ENDINGS + 1)
        val original = defaults[key] ?: general.firstNotNullOfOrNull { version -> defaults["$version.other"] } ?: return false
        return value.isNotBlank() && value != original.source && original.names.containsAll(Template.parse(value).names)
    }
}
