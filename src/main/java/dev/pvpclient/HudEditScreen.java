package dev.pvpclient;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditScreen extends Screen {
    private Hud.Element dragged;
    private int offX, offY;

    public HudEditScreen() {
        super(Text.literal("HUD"));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        for (Hud.Element e : Hud.ELEMENTS.values()) {
            if (!Config.on(e.module())) continue;
            int x = Hud.x(e), y = Hud.y(e);
            ctx.fill(x - 1, y - 1, x + w(e), y + h(e), e == dragged ? 0x8055FF55 : 0x50FFFFFF);
            ctx.drawTextWithShadow(textRenderer, e.module().title, x + 2, y + 2, 0xFFFFFFFF);
        }
        ctx.drawTextWithShadow(textRenderer, "Тащи мышью | колёсико - размер | ПКМ - цвет | СКМ - сброс | ESC",
                width / 2 - 160, height - 20, 0xFFFFFF55);
    }

    private static final int[] COLORS = {0xFFFFFF, 0xFF5555, 0xFFAA00, 0xFFFF55, 0x55FF55, 0x55FFFF, 0x5599FF, 0xFF55FF};

    private static int w(Hud.Element e) {
        return Math.round(e.w() * Hud.scale(e));
    }

    private static int h(Hud.Element e) {
        return Math.round(e.h() * Hud.scale(e));
    }

    private Hud.Element at(double mx, double my) {
        for (Hud.Element e : Hud.ELEMENTS.values()) {
            int x = Hud.x(e), y = Hud.y(e);
            if (Config.on(e.module()) && mx >= x && mx < x + w(e) && my >= y && my < y + h(e)) return e;
        }
        return null;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        Hud.Element e = at(click.x(), click.y());
        if (e == null) return super.mouseClicked(click, doubled);
        String id = e.module().name();
        if (click.button() == 1) {
            int current = Config.INSTANCE.hudColors.getOrDefault(id, Config.INSTANCE.hudColor);
            int i = 0;
            while (i < COLORS.length && COLORS[i] != current) i++;
            Config.INSTANCE.hudColors.put(id, COLORS[(i + 1) % COLORS.length]);
        } else if (click.button() == 2) {
            Config.INSTANCE.hudColors.remove(id);
            Config.INSTANCE.hudScales.remove(id);
            Config.INSTANCE.positions.remove(id);
        } else {
            dragged = e;
            offX = (int) click.x() - Hud.x(e);
            offY = (int) click.y() - Hud.y(e);
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        Hud.Element e = at(mouseX, mouseY);
        if (e == null) return false;
        float s = Math.clamp(Hud.scale(e) + (float) Math.signum(vertical) * 0.1f, 0.5f, 3f);
        Config.INSTANCE.hudScales.put(e.module().name(), Math.round(s * 10) / 10f);
        return true;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // keep the real HUD sharp while editing
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragged == null) return super.mouseDragged(click, dx, dy);
        int x = Math.max(0, Math.min((int) click.x() - offX, width - w(dragged)));
        int y = Math.max(0, Math.min((int) click.y() - offY, height - h(dragged)));
        Config.INSTANCE.positions.put(dragged.module().name(), new int[]{x, y});
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragged = null;
        return super.mouseReleased(click);
    }

    @Override
    public void close() {
        Config.save();
        client.setScreen(new MenuScreen());
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
