package dev.pvpclient.mixin;

import dev.pvpclient.Config;
import dev.pvpclient.Module;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Window;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.item.ItemStack;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

@Mixin(HeldItemRenderer.class)
public class HandMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void pvpclient$push(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand, float swing, ItemStack stack, float equip, MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.push();
        if (Config.on(Module.LOW_HANDS)) matrices.translate(0f, -0.15f, 0f);
        // keep the hand on screen: pull it in on narrow (1:1, 4:3) windows and undo the stretch push-out
        if (Config.on(Module.VIEW_MODEL) || Config.on(Module.STRETCH)) {
            Window window = MinecraftClient.getInstance().getWindow();
            float aspect = (float) window.getFramebufferWidth() / Math.max(1, window.getFramebufferHeight());
            float fitX = Math.min(1f, aspect / (16f / 9f));
            float fitY = 1f;
            if (Config.on(Module.STRETCH)) {
                fitX /= Config.INSTANCE.stretchX;
                fitY /= Config.INSTANCE.stretchY;
            }
            float side2 = hand == Hand.MAIN_HAND ? 1f : -1f;
            matrices.translate(0.56f * side2 * (fitX - 1f), -0.52f * (fitY - 1f), 0f);
        }
        if (Config.on(Module.VIEW_MODEL)) {
            Config c = Config.INSTANCE;
            float side = hand == Hand.MAIN_HAND ? 1f : -1f; // the off hand is mirrored
            // turn and resize around the hand itself, not around the camera
            float px = 0.56f * side, py = -0.52f, pz = -0.72f;
            matrices.translate(px + c.handX * side, py + c.handY, pz + c.handZ);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(c.handRotX));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(c.handRotY * side));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(c.handRotZ * side));
            matrices.scale(c.handScale, c.handScale, c.handScale);
            matrices.translate(-px, -py, -pz);
        }
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void pvpclient$pop(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand, float swing, ItemStack stack, float equip, MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
