package dev.deftu.textualizer

import dev.deftu.textile.StringVisitable

internal class Template private constructor(val source: String, private val parts: List<Part>) {
    companion object {
        private val PLACEHOLDER = "\\{([A-Za-z0-9_.-]+)\\}".toRegex()

        fun parse(source: String): Template {
            val parts = mutableListOf<Part>()
            var end = 0
            for (match in PLACEHOLDER.findAll(source)) {
                if (match.range.first > end) {
                    parts.add(Part.Literal(source.substring(end, match.range.first)))
                }

                parts.add(Part.Named(match.groupValues[1], match.value))
                end = match.range.last + 1
            }

            if (end < source.length || parts.isEmpty()) {
                parts.add(Part.Literal(source.substring(end)))
            }

            return Template(source, parts)
        }
    }

    internal sealed interface Part {
        class Literal(val text: String) : Part

        class Named(val name: String, val placeholder: String) : Part
    }

    /** In the order they first appear in. */
    val names: List<String>
        get() = parts.filterIsInstance<Part.Named>().map { part -> part.name }.distinct()

    fun format(arguments: Arguments): String {
        if (arguments.values.isEmpty()) {
            return source
        }

        return buildString {
            forEach(arguments, { text -> append(text) }, { value -> append(value.string) })
        }
    }

    inline fun forEach(arguments: Arguments, literal: (String) -> Unit, value: (StringVisitable) -> Unit) {
        for (index in parts.indices) {
            when (val part = parts[index]) {
                is Part.Literal -> literal(part.text)

                is Part.Named -> {
                    val argument = arguments.find(part.name)
                    if (argument == null) literal(part.placeholder) else value(argument)
                }
            }
        }
    }

    fun rewrite(literal: (String) -> String, value: (String) -> String): String {
        return parts.joinToString("") { part ->
            when (part) {
                is Part.Literal -> literal(part.text)
                is Part.Named -> value(part.name)
            }
        }
    }
}
