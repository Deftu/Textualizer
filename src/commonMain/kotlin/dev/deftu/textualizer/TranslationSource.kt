package dev.deftu.textualizer

public fun interface TranslationSource {
    /**
     * Every translation this source has, for each language.
     *
     * Runs when a [Localization] is built and on every reload.
     */
    public fun load(): Map<Language, Map<String, String>>

    /** The same, for a source that depends on what the sources before it have. */
    public fun load(earlier: EarlierTranslations): Map<Language, Map<String, String>> {
        return load()
    }
}
