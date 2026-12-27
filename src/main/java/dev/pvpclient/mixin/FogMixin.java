package dev.pvpclient.mixin;

import dev.pvpclient.Config;
import dev.pvpclient.Module;
import net.minecraft.client.render.fog.FogRenderer;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FogRenderer.class)
public abstract class FogMixin {
    @ModifyVariable(method = "applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private float pvpclient$start(float value) {
        return Config.on(Module.NO_FOG) ? 1.0e7f : value;
    }

    @ModifyVariable(method = "applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private float pvpclient$end(float value) {
        return Config.on(Module.NO_FOG) ? 1.0e7f : value;
    }
}
