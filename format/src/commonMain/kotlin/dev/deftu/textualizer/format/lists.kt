package dev.deftu.textualizer.format

import dev.deftu.textile.Text
import dev.deftu.textualizer.Translator
import kotlin.jvm.JvmOverloads

/** `Alex, Sam, and Jo`, or `Alex, Sam, or Jo` with [ListType.OR]. */
@JvmOverloads
public fun Translator.list(values: List<String>, type: ListType = ListType.AND): String {
    if (values.size < 2) {
        return values.firstOrNull().orEmpty()
    }

    return buildString {
        ListFormatter.of(language).forEach(values, type, values.last(), ::append, ::append)
    }
}

/** Like [list], for names with styles. Styles do not change the words between them. */
@JvmOverloads
public fun Translator.textList(values: List<Text>, type: ListType = ListType.AND): Text {
    if (values.size < 2) {
        return values.firstOrNull() ?: Text.empty()
    }

    val list = Text.empty()
    ListFormatter.of(language).forEach(
        values,
        type,
        values.last().string,
        { literal -> list.append(literal) },
        { value -> list.append(value.deepCopy()) }
    )
    return list
}
