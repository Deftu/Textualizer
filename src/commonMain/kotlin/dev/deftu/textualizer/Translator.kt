package dev.deftu.textualizer

/**
 * Looks up translations. A key without one is returned as it is.
 *
 * A pair such as `"name" to "Alex"` fills `{name}`.
 */
public sealed class Translator {
    internal abstract val table: LanguageTable

    /** The language in use, which is the closest one available to the one asked for. */
    public abstract val language: Language

    public fun has(key: String): Boolean {
        return table.find(key) != null
    }

    public fun string(key: String): String {
        return table.find(key)?.template?.source ?: key
    }

    public fun string(key: String, vararg arguments: Pair<String, Any?>): String {
        return table.find(key)?.template?.format(Arguments.of(arguments)) ?: key
    }

    /** `null` if there is none. */
    public fun translation(key: String): ResolvedTranslation? {
        val table = table
        return table.find(key)?.let(table::resolve)
    }

    public fun text(key: String): LocalizedText {
        return table.text(key)
    }

    /** Keep the result to read it again without formatting it again. */
    public fun text(key: String, vararg arguments: Pair<String, Any?>): LocalizedText {
        return table.text(key, Arguments.of(arguments))
    }

    /** The version of [key] for [count], such as `tickets.one` or `tickets.other`. [count] fills `{count}`. */
    public fun plural(key: String, count: Int, vararg arguments: Pair<String, Any?>): LocalizedText {
        return table.text(key, Arguments.of(null, count, arguments))
    }

    public fun plural(key: String, count: Long, vararg arguments: Pair<String, Any?>): LocalizedText {
        return table.text(key, Arguments.of(null, count, arguments))
    }

    /** The version of [key] for [variant], such as `joined.female`, or `joined.other` if a language has no such one. */
    public fun variant(key: String, variant: String, vararg arguments: Pair<String, Any?>): LocalizedText {
        return table.text(key, Arguments.of(variant, null, arguments))
    }

    /** The version for both, such as `pets.female.one`. [count] fills `{count}`. */
    public fun variant(
        key: String,
        variant: String,
        count: Int,
        vararg arguments: Pair<String, Any?>
    ): LocalizedText {
        return table.text(key, Arguments.of(variant, count, arguments))
    }

    public fun variant(
        key: String,
        variant: String,
        count: Long,
        vararg arguments: Pair<String, Any?>
    ): LocalizedText {
        return table.text(key, Arguments.of(variant, count, arguments))
    }
}
