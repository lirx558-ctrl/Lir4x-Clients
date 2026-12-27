package dev.pvpclient.mixin;

import dev.pvpclient.Config;
import dev.pvpclient.Module;
import dev.pvpclient.ScaledItem;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.registry.Registries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {
    @Unique
    private static final String RENDER = "render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V";

    @Inject(method = "updateRenderState(Lnet/minecraft/entity/ItemEntity;Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;F)V", at = @At("TAIL"))
    private void pvpclient$read(ItemEntity entity, ItemEntityRenderState state, float tickProgress, CallbackInfo ci) {
        float scale = 1f;
        if (Config.on(Module.ITEM_SIZE) && !Config.INSTANCE.itemScales.isEmpty()) {
            String id = Registries.ITEM.getId(entity.getStack().getItem()).toString();
            scale = Config.INSTANCE.itemScales.getOrDefault(id, 1f);
        }
        ((ScaledItem) state).pvpclient$setScale(scale);
    }

    @Inject(method = RENDER, at = @At("HEAD"))
    private void pvpclient$push(ItemEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue,
                                CameraRenderState camera, CallbackInfo ci) {
        float scale = ((ScaledItem) state).pvpclient$scale();
        matrices.push();
        matrices.scale(scale, scale, scale);
    }

    @Inject(method = RENDER, at = @At("RETURN"))
    private void pvpclient$pop(ItemEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue,
                               CameraRenderState camera, CallbackInfo ci) {
        matrices.pop();
    }
}
