package dev.pvpclient.mixin;

import dev.pvpclient.Config;
import dev.pvpclient.Hud;
import dev.pvpclient.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void pvpclient$crosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (Config.on(Module.CROSSHAIR) && MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) {
            Hud.crosshair(context);
            ci.cancel();
        }
    }

    @Inject(method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At("HEAD"), cancellable = true)
    private void pvpclient$renderScoreboardSidebar(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (Config.on(Module.NO_SCOREBOARD)) ci.cancel();
    }
}
