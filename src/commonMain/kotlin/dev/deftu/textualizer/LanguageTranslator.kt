package dev.deftu.textualizer

internal class LanguageTranslator(
    private val localization: Localization,
    override val language: Language
) : Translator() {
    override val table: LanguageTable
        get() = localization.state.catalog.table(language)
}
