package dev.deftu.textualizer.minecraft.platform

import dev.deftu.textualizer.Language
import dev.deftu.textualizer.LocalizationHost
import dev.deftu.textualizer.LocalizedTextContent
import java.util.concurrent.CopyOnWriteArrayList

internal object VanillaHost : LocalizationHost {
    private val listeners = CopyOnWriteArrayList<() -> Unit>()

    /** A dedicated server never loads another one. */
    @Volatile
    override var language: Language = Language("en_us")
        private set

    @JvmStatic
    fun onLanguageLoaded(code: String) {
        language = Language(code)
        listeners.forEach { listener -> listener() }
    }

    override fun find(key: String): String? {
        return LoadedTranslations.findInGame(key)?.let(VanillaFormat::read)
    }

    /** From the mod's own files, or a resource pack that replaces them. */
    override fun findOverride(key: String): String? {
        return LoadedTranslations.findInGame(key)
    }

    override fun load(text: String): String {
        return VanillaFormat.load(text)
    }

    override fun onChange(listener: () -> Unit) {
        listeners.add(listener)
    }

    override fun wrap(content: LocalizedTextContent): LocalizedTextContent {
        return VanillaLocalizedTextContent(content)
    }
}
