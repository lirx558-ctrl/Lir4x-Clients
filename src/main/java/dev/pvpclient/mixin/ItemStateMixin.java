package dev.pvpclient.mixin;

import dev.pvpclient.ScaledItem;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
public class ItemStateMixin implements ScaledItem {
    @Unique
    private float pvpclient$scale = 1f;

    @Override
    public float pvpclient$scale() {
        return pvpclient$scale;
    }

    @Override
    public void pvpclient$setScale(float scale) {
        pvpclient$scale = scale;
    }
}
