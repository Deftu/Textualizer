package dev.deftu.textualizer

/** The translation that is used for a key right now. */
public class ResolvedTranslation internal constructor(
    /** The key of the version that was picked, such as `tickets.one` for `tickets`. */
    public val key: String,
    private val template: Template,
    /** What the default language's text has in braces, in the order it first appears in. */
    public val names: List<String>
) {
    /** The text as it is in the language file. */
    public val pattern: String
        get() = template.source

    /** Writes the text for another program, from its [literal] parts and the names of its values. */
    public fun rewrite(literal: (String) -> String, value: (name: String) -> String): String {
        return template.rewrite(literal, value)
    }
}
