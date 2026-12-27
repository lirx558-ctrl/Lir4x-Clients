package dev.pvpclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class SettingsScreen extends Screen {
    private TextFieldWidget hit, strength, cross, outline;

    public SettingsScreen() {
        super(Text.literal("Настройки"));
    }

    @Override
    protected void init() {
        int x = width / 2;
        hit = field(x, 30, String.format("%06X", Config.INSTANCE.hitColor));
        strength = field(x, 54, String.valueOf(Config.INSTANCE.hitStrength));
        cross = field(x, 78, String.format("%06X", Config.INSTANCE.crosshairColor));
        outline = field(x, 102, String.format("%06X", Config.INSTANCE.outlineColor));
        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close())
                .dimensions(x - 75, 190, 150, 20).build());
    }

    private TextFieldWidget field(int x, int y, String value) {
        TextFieldWidget f = new TextFieldWidget(textRenderer, x + 4, y, 150, 20, Text.empty());
        f.setMaxLength(64);
        f.setText(value);
        return addDrawableChild(f);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        String[] labels = {"Цвет удара (RRGGBB)", "Сила цвета (0-100)", "Цвет прицела", "Цвет обводки блока"};
        int[] ys = {36, 60, 84, 108};
        for (int i = 0; i < labels.length; i++) {
            ctx.drawTextWithShadow(textRenderer, labels[i], width / 2 - 150, ys[i], 0xFFFFFFFF);
        }
    }

    private static int color(String text, int fallback) {
        String s = text.trim().replace("#", "");
        return s.matches("[0-9a-fA-F]{6}") ? Integer.parseInt(s, 16) : fallback;
    }

    @Override
    public void close() {
        Config c = Config.INSTANCE;
        c.hitColor = color(hit.getText(), c.hitColor);
        c.crosshairColor = color(cross.getText(), c.crosshairColor);
        if (strength.getText().trim().matches("\\d{1,3}")) {
            c.hitStrength = Math.min(100, Integer.parseInt(strength.getText().trim()));
        }
        c.outlineColor = color(outline.getText(), c.outlineColor);
        Config.save();
        client.setScreen(new MenuScreen());
    }
}
