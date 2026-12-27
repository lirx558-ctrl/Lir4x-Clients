package dev.pvpclient;

import dev.pvpclient.mixin.OverlayTextureAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;

/** Repaints the "hurt" rows of the vanilla overlay texture. Costs nothing per frame. */
public final class HitColor {
    private static int applied;

    public static void refresh() {
        int rgb = 0xFF0000;
        int strength = 30; // vanilla look
        if (Config.on(Module.HIT_COLOR)) {
            rgb = Config.INSTANCE.hitColor & 0xFFFFFF;
            strength = Math.clamp(Config.INSTANCE.hitStrength, 0, 100);
        }
        // in this texture alpha is inverted: lower alpha = stronger color
        int argb = ((255 - strength * 255 / 100) << 24) | rgb;
        if (argb == applied) return;

        NativeImageBackedTexture texture = ((OverlayTextureAccessor) MinecraftClient.getInstance()
                .gameRenderer.getOverlayTexture()).pvpclient$texture();
        NativeImage image = texture.getImage();
        if (image == null) return;
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 16; x++) image.setColorArgb(x, y, argb);
        }
        texture.upload();
        applied = argb;
    }
}
