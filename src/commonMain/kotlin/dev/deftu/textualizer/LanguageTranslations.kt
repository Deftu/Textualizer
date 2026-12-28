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

    /** Whether [host] took [value] for [key] from any source, even if a later source replaced it. */
    fun isFromSource(key: String, value: String, host: LocalizationHost): Boolean {
        return isSame(templates[key]?.source, value, host) || replaced[key]?.any { text -> isSame(text, value, host) } == true
    }

    private fun isSame(text: String?, value: String, host: LocalizationHost): Boolean {
        return text != null && (text == value || host.load(text) == value)
    }
}
