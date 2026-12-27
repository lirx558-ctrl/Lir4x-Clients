package dev.pvpclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;

/** Sliders for the held item and the screen stretch, with a live preview behind them. */
public class ViewScreen extends Screen {
    private static final int W = 130;
    private int row;

    public ViewScreen() {
        super(Text.literal("Вид в руке и растяг"));
    }

    @Override
    protected void init() {
        Config c = Config.INSTANCE;
        row = 0;
        toggle(Module.VIEW_MODEL);
        slider("Вправо/влево", -1.5f, 1f, c.handX, v -> c.handX = v);
        slider("Вверх/вниз", -1f, 1f, c.handY, v -> c.handY = v);
        slider("Ближе/дальше", -1f, 0.5f, c.handZ, v -> c.handZ = v);
        slider("Размер", 0.2f, 2f, c.handScale, v -> c.handScale = v);
        slider("Поворот X", -180f, 180f, c.handRotX, v -> c.handRotX = v);
        slider("Поворот Y", -180f, 180f, c.handRotY, v -> c.handRotY = v);
        slider("Поворот Z", -180f, 180f, c.handRotZ, v -> c.handRotZ = v);
        toggle(Module.STRETCH);
        slider("Растяг в ширину", 1f, 1.8f, c.stretchX, v -> c.stretchX = v);
        slider("Растяг в высоту", 1f, 1.5f, c.stretchY, v -> c.stretchY = v);
        button("Сбросить", () -> {
            c.handX = c.handY = c.handZ = c.handRotX = c.handRotY = c.handRotZ = 0f;
            c.handScale = c.stretchX = c.stretchY = 1f;
            clearAndInit();
        });
        button("Готово", this::close);
    }

    // two columns on the left, so the sword on the right stays visible
    private int nextX() {
        return 4 + (row % 2) * (W + 4);
    }

    private int nextY() {
        return 4 + (row++ / 2) * 22;
    }

    private void slider(String label, float min, float max, float value, Consumer<Float> setter) {
        int x = nextX();
        addDrawableChild(new ValueSlider(x, nextY(), W, label, min, max, value, setter));
    }

    private void toggle(Module m) {
        button(m.title + (Config.on(m) ? ": §aВКЛ" : ": §cВЫКЛ"), () -> {
            Config.toggle(m);
            clearAndInit();
        });
    }

    private void button(String text, Runnable run) {
        int x = nextX();
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> run.run())
                .dimensions(x, nextY(), W, 20).build());
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // no blur and no darkening: the changes must be visible right away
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
