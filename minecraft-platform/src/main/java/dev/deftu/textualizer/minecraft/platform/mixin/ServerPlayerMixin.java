//? if 1.20.1 && fabric {
/*package dev.deftu.textualizer.minecraft.platform.mixin;

import dev.deftu.textualizer.minecraft.platform.PlayerLanguage;
import net.minecraft.network.protocol.game.ServerboundClientInformationPacket;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin implements PlayerLanguage {
    @Unique
    private String textualizer$language = "en_us";

    @Inject(method = "updateOptions", at = @At("HEAD"))
    private void textualizer$rememberLanguage(ServerboundClientInformationPacket packet, CallbackInfo ci) {
        textualizer$language = packet.language();
    }

    @Override
    public String textualizer$getLanguage() {
        return textualizer$language;
    }
}
*///?}
