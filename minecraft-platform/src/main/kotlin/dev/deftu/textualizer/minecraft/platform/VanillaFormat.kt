package dev.deftu.textualizer.minecraft.platform

import dev.deftu.textualizer.ResolvedTranslation

/** Converts between the `{name}` of language files and the `%s` that Minecraft fills in. */
internal object VanillaFormat {
    private val NUMBER = "%(\\d+\\$)?[\\d.]*[df]".toRegex()
    private val PLACEHOLDER = "%(?:(\\d+)\\$)?([A-Za-z%])".toRegex()

    /** Minecraft turns `%d` and `%f` into `%s` in every language file, also where they only start a word, as in `%date%`. */
    fun load(text: String): String {
        return NUMBER.replace(text, "%$1s")
    }

    /** Minecraft's values have no names, so they become `{1}`, `{2}` and so on. */
    fun read(text: String): String {
        var next = 1
        var isValid = true
        val converted = PLACEHOLDER.replace(text) { match ->
            val (position, specifier) = match.destructured
            isValid = isValid && (match.value == "%%" || specifier == "s")
            when {
                match.value == "%%" -> "%"
                position.isEmpty() -> "{${next++}}"
                else -> "{$position}"
            }
        }

        // Minecraft shows a text as it is if it has any other use of a percent sign.
        return if (isValid && '%' !in PLACEHOLDER.replace(text, "")) converted else text
    }

    /** Numbers the values in the order of the default language, which is the same for a server and its players. */
    fun write(translation: ResolvedTranslation): String {
        return translation.rewrite({ text -> text.replace("%", "%%") }) { name ->
            val index = translation.names.indexOf(name)
            if (index < 0) "{$name}" else "%${index + 1}\$s"
        }
    }
}
