package dev.deftu.textualizer

/**
 * An application that has translations of its own, such as Minecraft. They win over the sources.
 *
 * A value that any of the sources also has does not count as its own.
 */
public interface LocalizationHost {
    public val language: Language

    /** The host's text for a [key] that the sources lack, or `null`. Values are written as `{name}`. */
    public fun find(key: String): String?

    /** What the host has instead of the sources' text for [key], or `null`. */
    public fun findOverride(key: String): String? {
        return find(key)
    }

    /** What the host makes of a [text] when it loads the same language files. The result does not count as its own either. */
    public fun load(text: String): String {
        return text
    }

    /** Calls [listener] after [language] or any translation has changed. */
    public fun onChange(listener: () -> Unit)

    /** Replaces the content of every localized text, for example with a type that the host can convert. */
    public fun wrap(content: LocalizedTextContent): LocalizedTextContent {
        return content
    }
}
