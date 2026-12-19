package dev.deftu.textualizer

import kotlin.concurrent.Volatile

internal class Entry(val key: String, val template: Template) {
    @Volatile
    private var text: LocalizedText? = null

    inline fun text(create: () -> LocalizedText): LocalizedText {
        return text ?: create().also { created -> text = created }
    }
}
