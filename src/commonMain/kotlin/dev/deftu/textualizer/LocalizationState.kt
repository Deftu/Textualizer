package dev.deftu.textualizer

/** Replaced as a whole, so its identity tells whether anything has changed. */
internal class LocalizationState(
    val catalog: Catalog,
    val selected: Language,
    val active: LanguageTable
)
