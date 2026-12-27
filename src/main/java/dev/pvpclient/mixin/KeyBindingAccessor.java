package dev.pvpclient.mixin;

import net.minecraft.client.option.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyBinding.class)
public interface KeyBindingAccessor {
    @Accessor("timesPressed")
    int pvpclient$timesPressed();

    @Accessor("timesPressed")
    void pvpclient$setTimesPressed(int value);
}
