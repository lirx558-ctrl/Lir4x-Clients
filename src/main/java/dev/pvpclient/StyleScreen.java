package dev.pvpclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.function.IntConsumer;

public class StyleScreen extends Screen {
    public StyleScreen() {
        super(Text.literal("Стиль и HUD"));
    }

    @Override
    protected void init() {
        Config c = Config.INSTANCE;
        button("Стиль меню: " + Theme.current().name(), 10, () -> {
            c.theme = Math.floorMod(c.theme + 1, Theme.ALL.length);
            clearAndInit();
        });
        hexField(46, c.accent < 0 ? "" : String.format("%06X", c.accent), v -> c.accent = v);
        hexField(82, String.format("%06X", c.hudColor), v -> {
            c.hudColor = v;
            c.hudColors.clear();
        });
        addDrawableChild(new ValueSlider(width / 2 - 100, 108, 200, "Фон HUD, %", 0f, 100f, c.hudBackground,
                v -> c.hudBackground = Math.round(v)));
        button("Тень текста: " + (c.hudShadow ? "§aВКЛ" : "§cВЫКЛ"), 132, () -> {
            c.hudShadow = !c.hudShadow;
            clearAndInit();
        });
        button("Радужный HUD: " + (c.hudChroma ? "§aВКЛ" : "§cВЫКЛ"), 156, () -> {
            c.hudChroma = !c.hudChroma;
            clearAndInit();
        });
        button("Расставить элементы", 180, () -> client.setScreen(new HudEditScreen()));
        button("Готово", 204, this::close);
    }

    private void button(String text, int y, Runnable run) {
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> run.run())
                .dimensions(width / 2 - 100, y, 200, 20).build());
    }

    /** Applies the value as soon as six hex digits are typed. */
    private void hexField(int y, String value, IntConsumer setter) {
        TextFieldWidget f = new TextFieldWidget(textRenderer, width / 2 - 100, y, 200, 20, Text.empty());
        f.setMaxLength(6);
        f.setText(value);
        f.setChangedListener(s -> {
            if (s.matches("[0-9a-fA-F]{6}")) setter.accept(Integer.parseInt(s, 16));
        });
        addDrawableChild(f);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawTextWithShadow(textRenderer, "Цвет меню (RRGGBB)", width / 2 - 100, 35, Theme.accentColor());
        ctx.drawTextWithShadow(textRenderer, "Цвет текста HUD (RRGGBB)", width / 2 - 100, 71,
                0xFF000000 | Config.INSTANCE.hudColor);
    }

    @Override
    public void close() {
        Config.save();
        client.setScreen(new MenuScreen());
    }
}
