package dev.deftu.textualizer.minecraft.platform

import dev.deftu.textualizer.Localization
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger

//? if >=1.20 {
import net.minecraft.locale.Language
//?} else {
/*import net.minecraft.locale.I18n
*///?}

internal object LoadedTranslations {
    private val localizations = CopyOnWriteArrayList<Localization>()
    private val revision = AtomicInteger()

    // Set while a localization asks for the game's own value, which would lead back here.
    private val isReadingGame = ThreadLocal.withInitial { false }

    @Volatile
    private var snapshot = Snapshot(0, emptyMap())

    fun add(localization: Localization) {
        localizations.add(localization)
        localization.onChange { revision.incrementAndGet() }
        revision.incrementAndGet()
    }

    @JvmStatic
    fun find(key: String): String? {
        return if (isReadingGame.get()) null else translations()[key]?.vanilla
    }

    fun pattern(key: String): String? {
        return translations()[key]?.pattern
    }

    fun findInGame(key: String): String? {
        isReadingGame.set(true)
        try {
            //? if >=1.20 {
            val language = Language.getInstance()
            return if (language.has(key)) language.getOrDefault(key) else null
            //?} else {
            /*return if (I18n.hasTranslation(key)) I18n.translate(key) else null
            *///?}
        } finally {
            isReadingGame.set(false)
        }
    }

    private fun translations(): Map<String, Loaded> {
        val current = revision.get()
        val cached = snapshot
        if (cached.revision == current) {
            return cached.translations
        }

        val merged = HashMap<String, Loaded>()
        for (localization in localizations) {
            for (key in localization.keys) {
                localization.translation(key)?.let { translation ->
                    merged[key] = Loaded(VanillaFormat.write(translation), translation.pattern)
                }
            }
        }

        snapshot = Snapshot(current, merged)
        return merged
    }

    private class Snapshot(val revision: Int, val translations: Map<String, Loaded>)

    private class Loaded(val vanilla: String, val pattern: String)
}
