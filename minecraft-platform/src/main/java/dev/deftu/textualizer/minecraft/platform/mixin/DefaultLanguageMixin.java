package dev.deftu.textualizer.minecraft.platform.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.deftu.textualizer.minecraft.platform.LoadedTranslations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if <1.20
/*import net.minecraft.locale.Language;*/

/** The language of dedicated servers, and on 1.8.9 of every text that is not only for the client. */
//? if >=1.20 {
@Mixin(targets = "net.minecraft.locale.Language$1")
//?} else {
/*@Mixin(Language.class)
*///?}
public class DefaultLanguageMixin {
    //? if >=1.20 {
    @ModifyReturnValue(method = "getOrDefault", at = @At("RETURN"))
    //?} else {
    /*@ModifyReturnValue(method = "getTranslationOrKey", at = @At("RETURN"))
    *///?}
    private String textualizer$translate(String original, String key) {
        String translation = LoadedTranslations.find(key);
        return translation != null ? translation : original;
    }

    //? if >=1.20 {
    @ModifyReturnValue(method = "has", at = @At("RETURN"))
    //?} else {
    /*@ModifyReturnValue(method = "hasTranslation", at = @At("RETURN"))
    *///?}
    private boolean textualizer$hasTranslation(boolean original, String key) {
        return original || LoadedTranslations.find(key) != null;
    }
}
