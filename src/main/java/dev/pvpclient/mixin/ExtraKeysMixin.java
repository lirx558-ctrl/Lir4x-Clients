package dev.pvpclient.mixin;

import dev.pvpclient.Config;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** An extra key triggers exactly one game action and no longer does its old one. */
@Mixin(KeyBinding.class)
public class ExtraKeysMixin {
    @Inject(method = "setKeyPressed", at = @At("HEAD"), cancellable = true)
    private static void pvpclient$held(InputUtil.Key key, boolean pressed, CallbackInfo ci) {
        String action = Config.INSTANCE.extraKeys.get(key.getTranslationKey());
        KeyBinding target = action == null ? null : KeyBinding.byId(action);
        if (target == null) return;
        target.setPressed(pressed);
        ci.cancel();
    }

    @Inject(method = "onKeyPressed", at = @At("HEAD"), cancellable = true)
    private static void pvpclient$clicked(InputUtil.Key key, CallbackInfo ci) {
        String action = Config.INSTANCE.extraKeys.get(key.getTranslationKey());
        KeyBinding target = action == null ? null : KeyBinding.byId(action);
        if (target == null) return;
        KeyBindingAccessor access = (KeyBindingAccessor) target;
        access.pvpclient$setTimesPressed(access.pvpclient$timesPressed() + 1);
        ci.cancel();
    }
}
