package dev.pvpclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** One key press sends one saved message. Never repeats while the key is held. */
public final class AutoText {
    private static final Set<String> HELD = new HashSet<>();
    private static long lastSent;

    public static void tick(MinecraftClient mc) {
        for (Map.Entry<String, String> e : Config.INSTANCE.autoText.entrySet()) {
            boolean down = InputUtil.isKeyPressed(mc.getWindow(), InputUtil.fromTranslationKey(e.getKey()).getCode());
            if (!down) {
                HELD.remove(e.getKey());
            } else if (HELD.add(e.getKey()) && mc.currentScreen == null && Config.on(Module.AUTO_TEXT)
                    && System.currentTimeMillis() - lastSent > 1000) {
                String text = e.getValue();
                if (text.startsWith("/")) mc.player.networkHandler.sendChatCommand(text.substring(1));
                else mc.player.networkHandler.sendChatMessage(text);
                lastSent = System.currentTimeMillis();
            }
        }
    }
}
