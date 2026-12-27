package dev.pvpclient;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class KeysScreen extends Screen {
    private static final String[] ACTIONS = {"key.use", "key.attack", "key.jump", "key.sneak", "key.sprint",
            "key.drop", "key.swapOffhand", "key.inventory", "key.hotbar.1", "key.hotbar.2", "key.hotbar.3",
            "key.hotbar.4", "key.hotbar.5", "key.hotbar.6", "key.hotbar.7", "key.hotbar.8", "key.hotbar.9"};
    private static int action;
    private boolean waiting;

    public KeysScreen() {
        super(Text.literal("Доп. кнопки"));
    }

    @Override
    protected void init() {
        button("Действие: " + name(ACTIONS[action]), -154, 10, 150, () -> {
            action = (action + 1) % ACTIONS.length;
            clearAndInit();
        });
        button(waiting ? "Нажми клавишу... (ESC - отмена)" : "+ Добавить кнопку", 4, 10, 150, () -> {
            waiting = true;
            clearAndInit();
        });
        int y = 36;
        List<Map.Entry<String, String>> list = new ArrayList<>(Config.INSTANCE.extraKeys.entrySet());
        for (Map.Entry<String, String> e : list) {
            String key = InputUtil.fromTranslationKey(e.getKey()).getLocalizedText().getString();
            button(key + " -> " + name(e.getValue()) + "   §c[удалить]", -154, y, 308, () -> {
                Config.INSTANCE.extraKeys.remove(e.getKey());
                Config.save();
                clearAndInit();
            });
            y += 22;
        }
        button("Готово", -75, height - 26, 150, this::close);
    }

    private static String name(String id) {
        return Text.translatable(id).getString();
    }

    private void button(String text, int dx, int y, int w, Runnable run) {
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> run.run())
                .dimensions(width / 2 + dx, y, w, 20).build());
    }

    private void bind(InputUtil.Key key) {
        // at most 7 entries fit on screen
        if (Config.INSTANCE.extraKeys.size() < 7 || Config.INSTANCE.extraKeys.containsKey(key.getTranslationKey())) {
            Config.INSTANCE.extraKeys.put(key.getTranslationKey(), ACTIONS[action]);
            KeyBinding.unpressAll();
            Config.save();
        }
        waiting = false;
        clearAndInit();
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (!waiting) return super.keyPressed(input);
        if (input.isEscape()) {
            waiting = false;
            clearAndInit();
        } else {
            bind(InputUtil.fromKeyCode(input));
        }
        return true;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        // side and middle mouse buttons can be bound too; left and right keep working in menus
        if (waiting && click.button() > 1) {
            bind(InputUtil.Type.MOUSE.createFromCode(click.button()));
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        client.setScreen(new MenuScreen());
    }
}
