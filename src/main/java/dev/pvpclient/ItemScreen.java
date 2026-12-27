package dev.pvpclient;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Grid of all items: pick one and change how big it looks on the ground. */
public class ItemScreen extends Screen {
    private static final int COLS = 12, ROWS = 6, CELL = 20, TOP = 34;
    private final List<Item> shown = new ArrayList<>();
    private Item selected;
    private int scroll;

    public ItemScreen() {
        super(Text.literal("Размер предметов"));
    }

    @Override
    protected void init() {
        TextFieldWidget search = new TextFieldWidget(textRenderer, width / 2 - 120, 8, 240, 20, Text.empty());
        search.setChangedListener(this::filter);
        addDrawableChild(search);
        filter("");
        int y = TOP + ROWS * CELL + 18;
        button("Меньше", -154, y, () -> change(-0.25f));
        button("Больше", -50, y, () -> change(0.25f));
        button("Сбросить", 54, y, () -> change(0));
        button("Готово", -50, y + 24, this::close);
    }

    private void button(String text, int dx, int y, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> action.run())
                .dimensions(width / 2 + dx, y, 100, 20).build());
    }

    private void filter(String query) {
        String q = query.toLowerCase(Locale.ROOT).trim();
        shown.clear();
        for (Item item : Registries.ITEM) {
            ItemStack stack = new ItemStack(item);
            if (stack.isEmpty()) continue;
            if (Registries.ITEM.getId(item).getPath().contains(q)
                    || stack.getName().getString().toLowerCase(Locale.ROOT).contains(q)) shown.add(item);
        }
        scroll = 0;
    }

    private float scale(Item item) {
        return Config.INSTANCE.itemScales.getOrDefault(Registries.ITEM.getId(item).toString(), 1f);
    }

    private void change(float by) {
        if (selected == null) return;
        String id = Registries.ITEM.getId(selected).toString();
        if (by == 0) Config.INSTANCE.itemScales.remove(id);
        else Config.INSTANCE.itemScales.put(id, Math.clamp(scale(selected) + by, 0.25f, 8f));
        Config.save();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int left = width / 2 - COLS * CELL / 2;
        for (int i = 0; i < COLS * ROWS && scroll * COLS + i < shown.size(); i++) {
            Item item = shown.get(scroll * COLS + i);
            int x = left + i % COLS * CELL, y = TOP + i / COLS * CELL;
            ctx.fill(x, y, x + 19, y + 19, item == selected ? 0xA055FF55 : 0x40FFFFFF);
            ctx.drawItem(new ItemStack(item), x + 1, y + 1);
        }
        String info = selected == null ? "Выбери предмет (колёсико - листать)"
                : new ItemStack(selected).getName().getString() + ": x" + scale(selected);
        ctx.drawTextWithShadow(textRenderer, info, left, TOP + ROWS * CELL + 4, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int left = width / 2 - COLS * CELL / 2;
        int col = (int) Math.floor((click.x() - left) / CELL);
        int row = (int) Math.floor((click.y() - TOP) / CELL);
        int i = (scroll + row) * COLS + col;
        if (col >= 0 && col < COLS && row >= 0 && row < ROWS && i < shown.size()) {
            selected = shown.get(i);
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        int max = Math.max(0, (shown.size() + COLS - 1) / COLS - ROWS);
        scroll = Math.clamp(scroll - (int) Math.signum(vertical), 0, max);
        return true;
    }

    @Override
    public void close() {
        client.setScreen(new MenuScreen());
    }
}
