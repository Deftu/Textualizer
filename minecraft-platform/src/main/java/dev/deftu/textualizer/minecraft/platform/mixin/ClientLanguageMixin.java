package dev.deftu.textualizer.minecraft.platform.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.deftu.textualizer.minecraft.platform.LoadedTranslations;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=1.20 {
import net.minecraft.client.resources.language.ClientLanguage;
//?} else {
/*import net.minecraft.client.resource.language.Locale;
*///?}

@MixinEnvironment(type = MixinEnvironment.Env.CLIENT)
//? if >=1.20 {
@Mixin(ClientLanguage.class)
//?} else {
/*@Mixin(Locale.class)
*///?}
public class ClientLanguageMixin {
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
    private boolean textualizer$hasTranslation(boolean original, String key) {
        return original || LoadedTranslations.find(key) != null;
    }
    //?}
}
