package dev.pvpclient.mixin;

import dev.pvpclient.Config;
import dev.pvpclient.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

@Mixin(BossBarHud.class)
public class BossBarMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void pvpclient$render(DrawContext context, CallbackInfo ci) {
        if (Config.on(Module.NO_BOSSBAR)) ci.cancel();
    }
}
