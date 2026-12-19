package dev.deftu.textualizer

import dev.deftu.textile.MutableText
import dev.deftu.textile.StringVisitor
import dev.deftu.textile.Text
import dev.deftu.textile.TextContent
import dev.deftu.textile.TextStyle
import kotlin.concurrent.Volatile
import kotlin.jvm.JvmField

/** Only looks its translation up again once the [Localization] has changed. */
public open class LocalizedTextContent private constructor(
    internal val localization: Localization,
    public val key: String,
    internal val arguments: Arguments,
    /** `null` to follow the active language. */
    public val language: Language?,
    internal val isStable: Boolean
) : TextContent {
    public companion object {
        @JvmField
        public val TYPE: TextContent.ContentType<LocalizedTextContent> = TextContent.ContentType("localized")
    }

    override val type: TextContent.ContentType<out TextContent>
        get() = TYPE

    public val values: Map<String, Any?>
        get() = arguments.values.asReversed().toMap()

    // One object, so that no thread sees a new state with the translation of the old one.
    @Volatile
    private var cache: CachedEntry? = null

    internal constructor(localization: Localization, key: String, arguments: Arguments, language: Language?) :
        this(localization, key, arguments, language, arguments.isStable(localization))

    protected constructor(other: LocalizedTextContent) :
        this(other.localization, other.key, other.arguments, other.language, other.isStable)

    override val string: String
        get() {
            val current = current()
            current.string?.let { string -> return string }

            val string = current.entry?.template?.format(arguments) ?: key
            if (isStable) {
                current.string = string
            }

            return string
        }

    /** The arguments that are text. Strings count as plain text, and numbers and the like do not. */
    override val children: List<Text>
        get() = arguments.values.mapNotNull { (_, value) -> childOf(value) }

    override fun withChildren(children: List<Text>): TextContent {
        var index = 0
        val replaced = arguments.map { value ->
            val child = childOf(value)
            if (child == null) value else children[index++].takeIf { it != child } ?: value
        }
        return localization.createText(key, replaced.frozen(), language).content
    }

    /** `null` if the key has no translation. */
    public fun translation(): ResolvedTranslation? {
        val current = current()
        return current.entry?.let(current.table::resolve)
    }

    /** The translated text with its arguments filled in. It no longer follows the language. */
    public fun resolve(): MutableText {
        val entry = current().entry ?: return Text.literal(key)
        val text = Text.empty()
        entry.template.forEach(arguments, { literal -> text.append(literal) }, { value ->
            if (value is Text) text.append(value) else text.append(value.string)
        })
        return text
    }

    override fun visit(visitor: StringVisitor.Plain) {
        visitor.visit(string)
    }

    override fun visit(visitor: StringVisitor.Styled, style: TextStyle) {
        val entry = current().entry
        if (entry == null) {
            visitor.visit(key, style)
            return
        }

        entry.template.forEach(arguments, { literal -> visitor.visit(literal, style) }, { value ->
            value.visit(visitor, style)
        })
    }

    internal inline fun inLanguage(language: Language, transform: (Text) -> Text): LocalizedText {
        val translated = arguments.map { value -> if (value is Text) transform(value) else value }
        return localization.createText(key, translated.frozen(), language)
    }

    private fun current(): CachedEntry {
        val state = localization.state
        cache?.takeIf { cached -> cached.state === state }?.let { cached -> return cached }

        val table = if (language == null) state.active else state.catalog.table(language)
        return CachedEntry(state, table, table.find(key, arguments)).also { current -> cache = current }
    }

    private fun childOf(value: Any?): Text? {
        return when (value) {
            is Text -> value
            is String -> Text.literal(value)
            else -> null
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        return other is LocalizedTextContent &&
            localization === other.localization &&
            key == other.key &&
            arguments == other.arguments &&
            language == other.language
    }

    override fun hashCode(): Int {
        var result = key.hashCode()
        result = 31 * result + arguments.hashCode()
        result = 31 * result + language.hashCode()
        return result
    }

    override fun toString(): String {
        val details = listOfNotNull(
            language?.let { "language=$it" },
            arguments.values.takeIf { it.isNotEmpty() }?.let { "arguments=$it" }
        )
        return if (details.isEmpty()) "Localized($key)" else "Localized($key) { ${details.joinToString()} }"
    }

    private class CachedEntry(val state: LocalizationState, val table: LanguageTable, val entry: Entry?) {
        @Volatile
        var string: String? = null
    }
}
