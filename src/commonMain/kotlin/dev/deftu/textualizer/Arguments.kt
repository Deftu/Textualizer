package dev.deftu.textualizer

import dev.deftu.textile.StringVisitable
import dev.deftu.textile.Text
import dev.deftu.textile.TextContent
import kotlin.concurrent.Volatile

/** The [values] that fill a text. Without a [selection], the text has only one version. */
internal class Arguments(val values: List<Pair<String, Any?>>, val selection: Selection? = null) {
    companion object {
        val NONE = Arguments(emptyList())

        const val COUNT = "count"

        fun of(values: Array<out Pair<String, Any?>>): Arguments {
            return Arguments(values.asList())
        }

        fun of(variant: String?, count: Number?, values: Array<out Pair<String, Any?>>): Arguments {
            val all = if (count == null) values.asList() else values.asList() + (COUNT to count)
            return Arguments(all, Selection(variant, count?.toLong()))
        }

        private fun freeze(value: Any?): Any? {
            return when (value) {
                null, is String, is Boolean, is Char, is LocalizedText -> value
                is Byte, is Short, is Int, is Long, is Float, is Double -> value
                is Text -> value.deepCopy()
                is StringVisitable -> value
                else -> value.toString()
            }
        }

        private fun isStable(value: Any?, localization: Localization): Boolean {
            return when (value) {
                is Text -> isStable(value.content, localization) &&
                    value.siblings.all { sibling -> isStable(sibling, localization) }

                is LocalizedTextContent -> value.localization === localization && value.isStable
                is TextContent -> value is TextContent.Plain
                is StringVisitable -> value is StringVisitable.Plain || value is StringVisitable.Empty
                else -> true
            }
        }
    }

    // Texts are drawn every frame, and turning a number into a string allocates.
    @Volatile
    private var printed: List<StringVisitable>? = null

    fun frozen(): Arguments {
        return map(::freeze)
    }

    /** Whether the text stays the same until [localization] changes. */
    fun isStable(localization: Localization): Boolean {
        return values.all { (_, value) -> isStable(value, localization) }
    }

    /** `null` if there is no value called [name]. */
    fun find(name: String): StringVisitable? {
        for (index in values.indices) {
            if (values[index].first == name) {
                return (printed ?: print())[index]
            }
        }

        return null
    }

    private fun print(): List<StringVisitable> {
        return values.map { (_, value) -> value as? StringVisitable ?: StringVisitable.plain(value.toString()) }
            .also { visitable -> printed = visitable }
    }

    inline fun map(transform: (Any?) -> Any?): Arguments {
        return if (values.isEmpty()) this else Arguments(values.map { (name, value) -> name to transform(value) }, selection)
    }

    override fun equals(other: Any?): Boolean {
        return other is Arguments && selection == other.selection && values == other.values
    }

    override fun hashCode(): Int {
        return 31 * values.hashCode() + selection.hashCode()
    }
}
