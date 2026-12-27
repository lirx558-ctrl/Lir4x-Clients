package dev.pvpclient.mixin;

import dev.pvpclient.Freelook;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Redirect(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V"))
    private void pvpclient$freelook(Camera camera, float yaw, float pitch) {
        if (Freelook.active) setRotation(Freelook.yaw, Freelook.pitch);
        else setRotation(yaw, pitch);
    }
}
