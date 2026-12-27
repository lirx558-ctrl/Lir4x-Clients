package dev.pvpclient.mixin;

import dev.pvpclient.Skins;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class SkinMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void pvpclient$skin(CallbackInfoReturnable<SkinTextures> cir) {
        if ((Object) this == MinecraftClient.getInstance().player) {
            cir.setReturnValue(Skins.apply(cir.getReturnValue()));
        }
    }
}
