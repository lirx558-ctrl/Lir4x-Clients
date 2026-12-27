package dev.pvpclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

/** Numbers for the speed, combo and reach modules. Display only. */
public final class Stats {
    public static double speed, reach;
    public static int combo;
    private static double lastX, lastZ;
    private static long lastHit;

    public static void tick(MinecraftClient mc) {
        double dx = mc.player.getX() - lastX, dz = mc.player.getZ() - lastZ;
        speed = Math.sqrt(dx * dx + dz * dz) * 20;
        lastX = mc.player.getX();
        lastZ = mc.player.getZ();
        if (mc.player.hurtTime > 0 || System.currentTimeMillis() - lastHit > 3000) combo = 0;
    }

    public static void onAttack(Entity target) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || !(target instanceof LivingEntity living) || living.hurtTime > 0) return;
        reach = Math.sqrt(target.getBoundingBox().squaredMagnitude(mc.player.getEyePos()));
        combo++;
        lastHit = System.currentTimeMillis();
    }
}
