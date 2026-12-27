package dev.pvpclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Map;

public class AutoTextScreen extends Screen {
    private TextFieldWidget field;
    private String draft = "";
    private boolean waiting;

    public AutoTextScreen() {
        super(Text.literal("Auto Text"));
    }

    @Override
    protected void init() {
        field = new TextFieldWidget(textRenderer, width / 2 - 154, 24, 200, 20, Text.empty());
        field.setMaxLength(256);
        field.setText(draft);
        field.setChangedListener(s -> draft = s);
        addDrawableChild(field);
        button(waiting ? "Нажми клавишу" : "Привязать", 50, 24, 104, () -> {
            if (draft.isBlank()) return;
            waiting = true;
            clearAndInit();
        });
        int y = 50;
        for (Map.Entry<String, String> e : new ArrayList<>(Config.INSTANCE.autoText.entrySet())) {
            String key = InputUtil.fromTranslationKey(e.getKey()).getLocalizedText().getString();
            String text = e.getValue().length() > 30 ? e.getValue().substring(0, 30) + "..." : e.getValue();
            button(key + ": " + text + "   §c[удалить]", -154, y, 308, () -> {
                Config.INSTANCE.autoText.remove(e.getKey());
                Config.save();
                clearAndInit();
            });
            y += 22;
        }
        button("Готово", -75, height - 26, 150, this::close);
    }

    private void button(String text, int dx, int y, int w, Runnable run) {
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> run.run())
                .dimensions(width / 2 + dx, y, w, 20).build());
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (!waiting) return super.keyPressed(input);
        if (!input.isEscape()) {
            String key = InputUtil.fromKeyCode(input).getTranslationKey();
            // at most 6 entries fit on screen
            if (Config.INSTANCE.autoText.size() < 6 || Config.INSTANCE.autoText.containsKey(key)) {
                Config.INSTANCE.autoText.put(key, draft.trim());
                Config.save();
                draft = "";
            }
        }
        waiting = false;
        clearAndInit();
        return true;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawTextWithShadow(textRenderer, "Сообщение или /команда", width / 2 - 154, 10, 0xFFFFFFFF);
    }

    @Override
    public void close() {
        client.setScreen(new MenuScreen());
    }
}
