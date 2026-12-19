package dev.deftu.textualizer

import dev.deftu.textile.Text
import dev.deftu.textile.TextStyle

/** A translated text. It cannot change, so it is safe to keep and share. Style it with [withStyle]. */
public class LocalizedText internal constructor(override val content: LocalizedTextContent) : Text {
    override val style: TextStyle
        get() = TextStyle.EMPTY

    override val siblings: List<Text>
        get() = emptyList()

    override val string: String
        get() = content.string

    public fun inLanguage(language: Language): LocalizedText {
        return TextLanguages.translate(this, language, 0)
    }

    public fun inLanguage(language: String): LocalizedText {
        return inLanguage(Language(language))
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        return other is Text && content == other.content && style == other.style && siblings == other.siblings
    }

    override fun hashCode(): Int {
        var result = content.hashCode()
        result = 31 * result + style.hashCode()
        result = 31 * result + siblings.hashCode()
        return result
    }

    override fun toString(): String {
        return content.toString()
    }
}
