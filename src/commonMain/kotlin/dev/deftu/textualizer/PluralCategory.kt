package dev.deftu.textualizer

internal enum class PluralCategory {
    ZERO,
    ONE,
    TWO,
    FEW,
    MANY,
    OTHER;

    val key: String = name.lowercase()
}
