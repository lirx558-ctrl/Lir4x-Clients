package dev.pvpclient.mixin;

import dev.pvpclient.Config;
import dev.pvpclient.Module;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.equipment.EquipmentModel;
import net.minecraft.client.render.entity.equipment.EquipmentRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.equipment.EquipmentAsset;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Makes armor light up together with the body when the entity is hit. */
@Mixin(EquipmentRenderer.class)
public class EquipmentRendererMixin {
    @Unique
    private static final String RENDER = "render(Lnet/minecraft/client/render/entity/equipment/EquipmentModel$LayerType;Lnet/minecraft/registry/RegistryKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/util/Identifier;II)V";

    @Unique
    private boolean pvpclient$hurt;

    @Inject(method = RENDER, at = @At("HEAD"))
    private void pvpclient$begin(EquipmentModel.LayerType type, RegistryKey<EquipmentAsset> key, Model<?> model,
                                 Object state, ItemStack stack, MatrixStack matrices, OrderedRenderCommandQueue queue,
                                 int light, Identifier texture, int outline, int order, CallbackInfo ci) {
        pvpclient$hurt = Config.on(Module.HIT_COLOR)
                && state instanceof LivingEntityRenderState living && living.hurt;
    }

    // the vanilla armor layer ignores the overlay, so hurt entities get a layer that uses it
    @Redirect(method = RENDER, require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/RenderLayers;armorCutoutNoCull(Lnet/minecraft/util/Identifier;)Lnet/minecraft/client/render/RenderLayer;"))
    private RenderLayer pvpclient$layer(Identifier texture) {
        return pvpclient$hurt ? RenderLayers.entityCutoutNoCull(texture) : RenderLayers.armorCutoutNoCull(texture);
    }

    @ModifyArg(method = RENDER, require = 0, index = 5, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/command/RenderCommandQueue;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/RenderLayer;IIILnet/minecraft/client/texture/Sprite;ILnet/minecraft/client/render/command/ModelCommandRenderer$CrumblingOverlayCommand;)V"))
    private int pvpclient$overlay(int overlay) {
        return pvpclient$hurt ? OverlayTexture.packUv(0, OverlayTexture.getV(true)) : overlay;
    }
}
