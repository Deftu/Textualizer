package dev.deftu.textualizer

import dev.deftu.textile.MutableText
import dev.deftu.textile.Text
import dev.deftu.textile.TextContent
import dev.deftu.textile.TextDepthException
import dev.deftu.textile.TextLimits

internal object TextLanguages {
    fun translate(text: LocalizedText, language: Language, depth: Int): LocalizedText {
        return text.content.inLanguage(language) { child -> translate(child, language, depth + 1) }
    }

    fun translate(text: Text, language: Language, depth: Int): Text {
        if (depth > TextLimits.MAX_DEPTH) {
            throw TextDepthException(depth)
        }

        if (text is LocalizedText) {
            return translate(text, language, depth)
        }

        return MutableText(
            content = translate(text.content, language, depth),
            siblings = text.siblings.map { sibling -> translate(sibling, language, depth + 1) },
            style = text.style
        )
    }

    private fun translate(content: TextContent, language: Language, depth: Int): TextContent {
        if (content is LocalizedTextContent) {
            return content.inLanguage(language) { child -> translate(child, language, depth + 1) }.content
        }

        val children = content.children
        if (children.isEmpty()) {
            return content
        }

        return content.withChildren(children.map { child -> translate(child, language, depth + 1) })
    }
}
