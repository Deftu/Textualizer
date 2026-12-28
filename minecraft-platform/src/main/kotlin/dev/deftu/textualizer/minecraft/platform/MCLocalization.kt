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

    /**
     * The text of [key] as it is in the language file of the mod that loaded it here, with its values as `{name}`.
     * Minecraft itself has it with `%1$s` and `%%`.
     *
     * If a resource pack replaces the text, it is the one of the pack. If two mods have the same key, the one that
     * created its localization last wins, as it does in the game. `null` if no mod has it, also for Minecraft's own keys.
     */
    @JvmStatic
    public fun pattern(key: String): String? {
        return LoadedTranslations.pattern(key)
    }
}
