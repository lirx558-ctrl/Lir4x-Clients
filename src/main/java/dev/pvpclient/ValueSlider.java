package dev.pvpclient;

import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;

/** A slider with a label and the current number on it. */
public class ValueSlider extends SliderWidget {
    private final String label;
    private final float min, max;
    private final Consumer<Float> setter;

    public ValueSlider(int x, int y, int w, String label, float min, float max, float current, Consumer<Float> setter) {
        super(x, y, w, 20, Text.empty(), Math.clamp((current - min) / (max - min), 0f, 1f));
        this.label = label;
        this.min = min;
        this.max = max;
        this.setter = setter;
        updateMessage();
    }

    private float number() {
        return Math.round((min + (float) value * (max - min)) * 100) / 100f;
    }

    @Override
    protected void updateMessage() {
        setMessage(Text.literal(label + ": " + number()));
    }

    @Override
    protected void applyValue() {
        setter.accept(number());
    }
}
