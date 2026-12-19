package dev.deftu.textualizer.minecraft.platform

import dev.deftu.textualizer.Localization
import dev.deftu.textualizer.LocalizationBuilder
import dev.deftu.textualizer.classpath

/** Loads a mod's language files and adds them to Minecraft's own translations. */
public object MCLocalization {
    /**
     * Reads `assets/<modId>/lang/` from the mod's jar. Create one for each mod, when it starts.
     *
     * The language is the one selected in the game, and resource packs can replace translations.
     *
     * @param block adds more, such as a folder that overrides the files of the mod
     */
    public operator fun invoke(
        modId: String,
        defaultLanguage: String = "en_us",
        block: LocalizationBuilder.() -> Unit = {}
    ): Localization {
        val localization = Localization(defaultLanguage) {
            classpath("assets/$modId/lang", MCLocalization::class.java.classLoader)
            block()
            host(VanillaHost)
        }
        return localization.also(LoadedTranslations::add)
    }

    @JvmStatic
    public fun create(modId: String): Localization {
        return invoke(modId)
    }
}
