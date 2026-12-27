package dev.pvpclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class PvpClient implements ClientModInitializer {
    public static KeyBinding zoomKey, freelookKey;
    private static KeyBinding menuKey;
    private static boolean sprintForced;

    @Override
    public void onInitializeClient() {
        Config.load();
        FabricLoader.getInstance().getModContainer("pvpclient").ifPresent(mod -> ResourceLoader.registerBuiltinPack(
                Identifier.of("pvpclient", "mace_colors"), mod, Text.literal("Цветные булавы"),
                PackActivationType.DEFAULT_ENABLED));
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("pvpclient", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.pvpclient.menu",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.pvpclient.zoom",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        ClientLifecycleEvents.CLIENT_STARTED.register(mc -> Skins.reload());
        freelookKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.pvpclient.freelook",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, category));
        HudElementRegistry.addLast(Identifier.of("pvpclient", "hud"), (ctx, tick) -> Hud.render(ctx));
        ClientTickEvents.END_CLIENT_TICK.register(PvpClient::tick);
    }

    private static void tick(MinecraftClient mc) {
        while (menuKey.wasPressed()) mc.setScreen(new MenuScreen());
        HitColor.refresh();
        if (mc.player == null) return;
        Stats.tick(mc);
        Freelook.tick(mc);
        AutoText.tick(mc);

        boolean sprint = Config.on(Module.TOGGLE_SPRINT) && mc.options.forwardKey.isPressed();
        if (sprint) mc.options.sprintKey.setPressed(true);
        else if (sprintForced) mc.options.sprintKey.setPressed(false);
        sprintForced = sprint;

        StatusEffectInstance current = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
        if (Config.on(Module.FULLBRIGHT)) {
            if (current == null) {
                mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION,
                        StatusEffectInstance.INFINITE, 0, false, false, false));
            }
        } else if (current != null && isOwnFullbright(current)) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }

    public static boolean isOwnFullbright(StatusEffectInstance effect) {
        return effect.getEffectType().equals(StatusEffects.NIGHT_VISION)
                && effect.isInfinite() && !effect.shouldShowParticles();
    }
}
