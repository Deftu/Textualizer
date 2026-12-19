package dev.deftu.textualizer

internal class LanguageTranslations(
    val language: Language,
    val templates: Map<String, Template>,
    private val replaced: Map<String, List<String>>
) {
    val pluralRule: PluralRule = PluralRule.of(language)

    /** The names in the text of the first source. Later ones can differ between a server and its players. */
    fun namesOf(key: String): List<String>? {
        return (replaced[key]?.first()?.let(Template::parse) ?: templates[key])?.names
    }

    /** Whether any source has [value] for [key], even if a later source replaced it. */
    fun isFromSource(key: String, value: String): Boolean {
        return templates[key]?.source == value || replaced[key]?.contains(value) == true
    }
}
