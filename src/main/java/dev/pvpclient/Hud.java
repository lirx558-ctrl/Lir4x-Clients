package dev.pvpclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.block.Block;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Hud {
    public record Element(Module module, int x, int y, int w, int h) {}

    /** Default positions and sizes of everything that can be dragged. */
    public static final Map<Module, Element> ELEMENTS = new LinkedHashMap<>();
    private static void add(Module m, int x, int y, int w, int h) {
        ELEMENTS.put(m, new Element(m, x, y, w, h));
    }
    static {
        add(Module.FPS, 4, 4, 60, 11);
        add(Module.CPS, 4, 17, 60, 11);
        add(Module.PING, 4, 30, 60, 11);
        add(Module.COORDS, 4, 43, 140, 11);
        add(Module.KEYSTROKES, 4, 60, 58, 58);
        add(Module.ARMOR, 4, 124, 50, 72);
        add(Module.EFFECTS, 150, 4, 110, 55);
        Module[] column = {Module.CLOCK, Module.DIRECTION, Module.SPEED, Module.SERVER, Module.MEMORY,
                Module.SESSION, Module.DAY, Module.BIOME, Module.LIGHT, Module.COMBO, Module.REACH};
        for (int i = 0; i < column.length; i++) add(column[i], 270, 4 + i * 13, 100, 11);
        add(Module.HELD_ITEM, 150, 62, 60, 18);
        add(Module.TARGET_ARMOR, 220, 150, 90, 20);
        add(Module.ARMOR_WARN, 150, 85, 100, 11);
        add(Module.LOW_HP, 150, 98, 100, 11);
        add(Module.NO_TOTEM, 150, 111, 100, 11);
        add(Module.ATTACK_CHARGE, 150, 124, 80, 11);
        add(Module.MACE_FALL, 150, 137, 80, 11);
        add(Module.BLOCK_INFO, 150, 160, 100, 18);
        add(Module.COUNTERS, 70, 124, 40, 108);
    }

    private static final long STARTED = System.currentTimeMillis();
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final Item[] COUNTED = {Items.TOTEM_OF_UNDYING, Items.GOLDEN_APPLE, Items.ENDER_PEARL,
            Items.ARROW, Items.EXPERIENCE_BOTTLE, Items.END_CRYSTAL};

    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private static void warn(DrawContext ctx, MinecraftClient mc, String s, int x, int y) {
        line(ctx, mc, s, x, y, 0xFFFF5555);
    }

    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
    private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();
    private static boolean leftWas, rightWas;

    /** Called every frame so that fast clicks are not lost between ticks. */
    private static void countClicks(MinecraftClient mc) {
        long now = System.currentTimeMillis();
        boolean l = mc.options.attackKey.isPressed();
        boolean r = mc.options.useKey.isPressed();
        if (l && !leftWas) LEFT.add(now);
        if (r && !rightWas) RIGHT.add(now);
        leftWas = l;
        rightWas = r;
        while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.poll();
        while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.poll();
    }

    public static int x(Element e) {
        int[] p = Config.INSTANCE.positions.get(e.module().name());
        return p == null ? e.x() : p[0];
    }

    public static int y(Element e) {
        int[] p = Config.INSTANCE.positions.get(e.module().name());
        return p == null ? e.y() : p[1];
    }

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        countClicks(mc);
        for (Element e : ELEMENTS.values()) {
            if (!Config.on(e.module())) continue;
            int x = x(e), y = y(e);
            float s = scale(e);
            color = color(e.module());
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate(x, y);
            ctx.getMatrices().scale(s, s);
            ctx.getMatrices().translate(-x, -y);
            draw(ctx, mc, e.module(), x, y);
            ctx.getMatrices().popMatrix();
        }
    }

    private static void draw(DrawContext ctx, MinecraftClient mc, Module m, int x, int y) {
        switch (m) {
            case FPS -> text(ctx, mc, "FPS: " + mc.getCurrentFps(), x, y);
            case CPS -> text(ctx, mc, "CPS: " + LEFT.size() + " | " + RIGHT.size(), x, y);
            case PING -> {
                PlayerListEntry entry = mc.getNetworkHandler() == null ? null
                        : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                text(ctx, mc, "Ping: " + (entry == null ? 0 : entry.getLatency()) + " ms", x, y);
            }
            case COORDS -> text(ctx, mc, String.format("XYZ: %.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ()), x, y);
            case KEYSTROKES -> {
                key(ctx, mc, mc.options.forwardKey, "W", x + 20, y, 18);
                key(ctx, mc, mc.options.leftKey, "A", x, y + 20, 18);
                key(ctx, mc, mc.options.backKey, "S", x + 20, y + 20, 18);
                key(ctx, mc, mc.options.rightKey, "D", x + 40, y + 20, 18);
                key(ctx, mc, mc.options.jumpKey, "___", x, y + 40, 58);
            }
            case ARMOR -> {
                int row = 0;
                for (EquipmentSlot slot : SLOTS) {
                    ItemStack stack = mc.player.getEquippedStack(slot);
                    if (stack.isEmpty()) continue;
                    ctx.drawItem(stack, x, y + row);
                    if (stack.isDamageable()) {
                        int left = stack.getMaxDamage() - stack.getDamage();
                        int percent = left * 100 / stack.getMaxDamage();
                        int color = percent > 50 ? 0xFF55FF55 : percent > 20 ? 0xFFFFFF55 : 0xFFFF5555;
                        ctx.drawTextWithShadow(mc.textRenderer, left + " (" + percent + "%)", x + 20, y + row + 4, color);
                    }
                    row += 18;
                }
            }
            case EFFECTS -> {
                int row = 0;
                for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
                    if (PvpClient.isOwnFullbright(effect)) continue;
                    String time = effect.isInfinite() ? "∞"
                            : String.format("%d:%02d", effect.getDuration() / 1200, effect.getDuration() / 20 % 60);
                    String name = effect.getEffectType().value().getName().getString();
                    text(ctx, mc, name + " " + (effect.getAmplifier() + 1) + "  " + time, x, y + row);
                    row += 11;
                }
            }
            case CLOCK -> text(ctx, mc, LocalTime.now().format(TIME), x, y);
            case DIRECTION -> text(ctx, mc, "Смотришь: " + mc.player.getHorizontalFacing().asString(), x, y);
            case SPEED -> text(ctx, mc, String.format("%.1f блок/с", Stats.speed), x, y);
            case SERVER -> text(ctx, mc, mc.getCurrentServerEntry() == null ? "Одиночная игра" : mc.getCurrentServerEntry().address, x, y);
            case MEMORY -> {
                Runtime r = Runtime.getRuntime();
                text(ctx, mc, "RAM: " + (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " MB", x, y);
            }
            case SESSION -> {
                long s = (System.currentTimeMillis() - STARTED) / 1000;
                text(ctx, mc, String.format("Играешь: %d:%02d:%02d", s / 3600, s / 60 % 60, s % 60), x, y);
            }
            case DAY -> text(ctx, mc, "День " + mc.world.getTimeOfDay() / 24000, x, y);
            case BIOME -> text(ctx, mc, mc.world.getBiome(mc.player.getBlockPos()).getKey()
                    .map(k -> k.getValue().getPath()).orElse("?"), x, y);
            case LIGHT -> text(ctx, mc, "Свет: " + mc.world.getLightLevel(mc.player.getBlockPos()), x, y);
            case COMBO -> text(ctx, mc, "Комбо: " + Stats.combo, x, y);
            case REACH -> text(ctx, mc, String.format("Дистанция: %.2f", Stats.reach), x, y);
            case HELD_ITEM -> {
                ItemStack held = mc.player.getMainHandStack();
                if (held.isEmpty()) return;
                ctx.drawItem(held, x, y);
                if (held.isDamageable()) text(ctx, mc, String.valueOf(held.getMaxDamage() - held.getDamage()), x + 20, y + 4);
            }
            case COUNTERS -> {
                int row = 0;
                for (Item item : COUNTED) {
                    int total = 0;
                    for (int i = 0; i < mc.player.getInventory().size(); i++) {
                        ItemStack stack = mc.player.getInventory().getStack(i);
                        if (stack.isOf(item)) total += stack.getCount();
                    }
                    if (total == 0) continue;
                    ctx.drawItem(new ItemStack(item), x, y + row);
                    text(ctx, mc, String.valueOf(total), x + 20, y + row + 4);
                    row += 18;
                }
            }
            case TARGET_ARMOR -> {
                if (mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof PlayerEntity target) {
                    int column = 0;
                    for (EquipmentSlot slot : SLOTS) {
                        ItemStack stack = target.getEquippedStack(slot);
                        if (!stack.isEmpty()) ctx.drawItem(stack, x + column++ * 18, y);
                    }
                }
            }
            case ARMOR_WARN -> {
                for (EquipmentSlot slot : SLOTS) {
                    ItemStack stack = mc.player.getEquippedStack(slot);
                    if (stack.isDamageable() && (stack.getMaxDamage() - stack.getDamage()) * 10 < stack.getMaxDamage()) {
                        warn(ctx, mc, "Броня ломается!", x, y);
                        return;
                    }
                }
            }
            case LOW_HP -> {
                if (mc.player.getHealth() <= 8) warn(ctx, mc, "Мало здоровья!", x, y);
            }
            case NO_TOTEM -> {
                if (!mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)
                        && !mc.player.getMainHandStack().isOf(Items.TOTEM_OF_UNDYING)) warn(ctx, mc, "Нет тотема!", x, y);
            }
            case ATTACK_CHARGE -> {
                int charge = (int) (mc.player.getAttackCooldownProgress(0f) * 100);
                if (charge < 100) text(ctx, mc, "Удар: " + charge + "%", x, y);
            }
            case MACE_FALL -> {
                if (mc.player.getMainHandStack().isOf(Items.MACE) && mc.player.fallDistance > 1.5) {
                    warn(ctx, mc, String.format("СМЭШ: %.1f", mc.player.fallDistance), x, y);
                }
            }
            case BLOCK_INFO -> {
                if (mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
                    Block block = mc.world.getBlockState(hit.getBlockPos()).getBlock();
                    ctx.drawItem(new ItemStack(block.asItem()), x, y);
                    text(ctx, mc, block.getName().getString(), x + 20, y + 4);
                }
            }
            default -> {}
        }
    }

    private static int color = 0xFFFFFFFF;

    public static float scale(Element e) {
        return Config.INSTANCE.hudScales.getOrDefault(e.module().name(), 1f);
    }

    private static int color(Module m) {
        if (Config.INSTANCE.hudChroma) {
            return java.awt.Color.HSBtoRGB((System.currentTimeMillis() % 4000) / 4000f, 0.8f, 1f);
        }
        return 0xFF000000 | Config.INSTANCE.hudColors.getOrDefault(m.name(), Config.INSTANCE.hudColor);
    }

    private static void line(DrawContext ctx, MinecraftClient mc, String s, int x, int y, int argb) {
        int alpha = Math.clamp(Config.INSTANCE.hudBackground, 0, 100) * 255 / 100;
        if (alpha > 0) ctx.fill(x - 2, y - 2, x + mc.textRenderer.getWidth(s) + 2, y + 9, alpha << 24);
        ctx.drawText(mc.textRenderer, s, x, y, argb, Config.INSTANCE.hudShadow);
    }

    private static void text(DrawContext ctx, MinecraftClient mc, String s, int x, int y) {
        line(ctx, mc, s, x, y, color);
    }

    private static void key(DrawContext ctx, MinecraftClient mc, KeyBinding key, String label, int x, int y, int w) {
        boolean down = key.isPressed();
        ctx.fill(x, y, x + w, y + 18, down ? 0xB0FFFFFF : 0x70000000);
        ctx.drawText(mc.textRenderer, label, x + (w - mc.textRenderer.getWidth(label)) / 2, y + 5,
                down ? 0xFF000000 : color, false);
    }

    public static void crosshair(DrawContext ctx) {
        int cx = ctx.getScaledWindowWidth() / 2;
        int cy = ctx.getScaledWindowHeight() / 2;
        int c = 0xFF000000 | Config.INSTANCE.crosshairColor;
        int s = Config.INSTANCE.crosshairSize;
        int g = Config.INSTANCE.crosshairGap;
        ctx.fill(cx - g - s, cy, cx - g, cy + 1, c);
        ctx.fill(cx + g + 1, cy, cx + g + s + 1, cy + 1, c);
        ctx.fill(cx, cy - g - s, cx + 1, cy - g, c);
        ctx.fill(cx, cy + g + 1, cx + 1, cy + g + s + 1, c);
    }
}
