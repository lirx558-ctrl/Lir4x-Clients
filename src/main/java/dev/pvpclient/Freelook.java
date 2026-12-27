package dev.pvpclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;

/** Hold the key to look around without turning the player. */
public final class Freelook {
    public static boolean active;
    public static float yaw, pitch;
    private static Perspective before;

    public static void tick(MinecraftClient mc) {
        boolean want = Config.on(Module.FREELOOK) && mc.currentScreen == null && PvpClient.freelookKey.isPressed();
        if (want == active) return;
        active = want;
        if (want) {
            before = mc.options.getPerspective();
            yaw = mc.player.getYaw();
            pitch = mc.player.getPitch();
            mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        } else {
            mc.options.setPerspective(before);
        }
    }

    public static void turn(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = Math.clamp(pitch + (float) dy * 0.15f, -90f, 90f);
    }
}
