package dev.deftu.textualizer.minecraft.platform

import dev.deftu.textualizer.Localization
import dev.deftu.textualizer.Translator
import net.minecraft.server.level.ServerPlayer

/** Translates to the language [player] has selected, for text that a server sends. */
public fun Localization.forPlayer(player: ServerPlayer): Translator {
    //? if >=1.20.2 {
    return forLanguage(player.clientInformation().language())
    //?} else if fabric {
    /*return forLanguage(player.`textualizer$getLanguage`())
    *///?} else {
    /*return forLanguage(player.language)
    *///?}
}
