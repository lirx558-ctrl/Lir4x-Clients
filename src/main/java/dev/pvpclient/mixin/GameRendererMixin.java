package dev.pvpclient.mixin;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.util.math.MatrixStack;
import dev.pvpclient.Config;
import dev.pvpclient.Module;
import dev.pvpclient.PvpClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"))
    private void pvpclient$stretch(float fovDegrees, CallbackInfoReturnable<Matrix4f> cir) {
        if (Config.on(Module.STRETCH)) {
            cir.getReturnValue().scaleLocal(Config.INSTANCE.stretchX, Config.INSTANCE.stretchY, 1f);
        }
    }

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void pvpclient$zoom(Camera camera, float tickProgress, boolean changingFov,
                                CallbackInfoReturnable<Float> cir) {
        if (changingFov && Config.on(Module.ZOOM) && PvpClient.zoomKey.isPressed()) {
            cir.setReturnValue(cir.getReturnValue() * 0.3f);
        }
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void pvpclient$tiltViewWhenHurt(MatrixStack matrices, float tickProgress, CallbackInfo ci) {
        if (Config.on(Module.NO_HURTCAM)) ci.cancel();
    }
}
