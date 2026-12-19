package dev.deftu.textualizer.minecraft.platform.mixin;

import dev.deftu.textualizer.minecraft.platform.VanillaHost;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.20 {
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.server.packs.resources.ResourceManager;
//?} else {
/*import net.minecraft.client.resource.language.LanguageManager;
import net.minecraft.client.resource.manager.ResourceManager;
*///?}

@MixinEnvironment(type = MixinEnvironment.Env.CLIENT)
@Mixin(LanguageManager.class)
public class LanguageManagerMixin {
    @Shadow
    private String currentCode;

    //? if >=1.20 {
    @Inject(method = "onResourceManagerReload", at = @At("TAIL"))
    //?} else {
    /*@Inject(method = "reload(Lnet/minecraft/client/resource/manager/ResourceManager;)V", at = @At("TAIL"))
    *///?}
    private void textualizer$onLanguageLoaded(ResourceManager manager, CallbackInfo ci) {
        VanillaHost.onLanguageLoaded(currentCode);
    }
}
