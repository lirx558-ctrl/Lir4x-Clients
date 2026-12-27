package dev.pvpclient.mixin;

import dev.pvpclient.Config;
import dev.pvpclient.Module;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

@Mixin(World.class)
public class RainMixin {
    @Inject(method = "getRainGradient", at = @At("HEAD"), cancellable = true)
    private void pvpclient$rain(float tickProgress, CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof ClientWorld && Config.on(Module.NO_RAIN)) cir.setReturnValue(0f);
    }
}
