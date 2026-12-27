package dev.pvpclient;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Card menu with categories and search. */
public class MenuScreen extends Screen {
    private static final int CARD_W = 90, CARD_H = 52, GAP = 4, TOP = 52;
    private static final String[] TABS = {"Все", "HUD", "PvP", "Вид"};
    private static final Set<Module> PVP = EnumSet.of(Module.TOGGLE_SPRINT, Module.COMBO, Module.REACH,
            Module.COUNTERS, Module.HIT_COLOR, Module.TARGET_ARMOR, Module.ARMOR_WARN, Module.LOW_HP,
            Module.NO_TOTEM, Module.ATTACK_CHARGE, Module.MACE_FALL, Module.AUTO_TEXT);
    private static final Set<Module> VISUAL = EnumSet.of(Module.ZOOM, Module.FULLBRIGHT, Module.CROSSHAIR,
            Module.ITEM_SIZE, Module.NO_HURTCAM, Module.LOW_FIRE, Module.NO_SCOREBOARD, Module.NO_BOSSBAR,
            Module.NO_RAIN, Module.LOW_HANDS, Module.FREELOOK, Module.BLOCK_OUTLINE, Module.NO_FOG,
            Module.VIEW_MODEL, Module.STRETCH);
    private static int tab;
    private final List<Module> shown = new ArrayList<>();
    private String query = "";
    private int scroll;

    public MenuScreen() {
        super(Text.literal("PvP Client"));
    }

    @Override
    protected void init() {
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            button(TABS[i], width / 2 - 154 + i * 44, 6, 42, () -> {
                tab = index;
                filter();
            });
        }
        TextFieldWidget search = new TextFieldWidget(textRenderer, width / 2 + 24, 6, 130, 20, Text.empty());
        search.setText(query);
        search.setChangedListener(s -> {
            query = s;
            filter();
        });
        addDrawableChild(search);

        int x = width / 2 - 154;
        button("Меч и растяг", x, height - 68, 152, () -> client.setScreen(new ViewScreen()));
        button("Стиль и HUD", x + 156, height - 68, 152, () -> client.setScreen(new StyleScreen()));
        button("Цвета", x, height - 46, 100, () -> client.setScreen(new SettingsScreen()));
        button("Предметы", x + 104, height - 46, 100, () -> client.setScreen(new ItemScreen()));
        button("Мой скин", x + 208, height - 46, 100, () -> client.setScreen(new SkinScreen()));
        button("HUD", x, height - 24, 100, () -> client.setScreen(new HudEditScreen()));
        button("Доп. кнопки", x + 104, height - 24, 100, () -> client.setScreen(new KeysScreen()));
        button("Auto Text", x + 208, height - 24, 100, () -> client.setScreen(new AutoTextScreen()));
        filter();
    }

    private void button(String text, int x, int y, int w, Runnable run) {
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> run.run()).dimensions(x, y, w, 20).build());
    }

    private void filter() {
        shown.clear();
        String q = query.toLowerCase(Locale.ROOT).trim();
        for (Module m : Module.values()) {
            boolean inTab = switch (tab) {
                case 1 -> Hud.ELEMENTS.containsKey(m);
                case 2 -> PVP.contains(m);
                case 3 -> VISUAL.contains(m);
                default -> true;
            };
            if (inTab && m.title.toLowerCase(Locale.ROOT).contains(q)) shown.add(m);
        }
        scroll = 0;
    }

    private int cardW() {
        return Theme.current().list() ? Math.min(308, width - 20) : CARD_W;
    }

    private int cardH() {
        return Theme.current().list() ? 22 : CARD_H;
    }

    private int cols() {
        return Theme.current().list() ? 1 : Math.clamp((width - 20) / (CARD_W + GAP), 1, 4);
    }

    private int rows() {
        return Math.max(1, (height - TOP - 72) / (cardH() + GAP));
    }

    private int cardX(int i) {
        return width / 2 - (cols() * (cardW() + GAP) - GAP) / 2 + i % cols() * (cardW() + GAP);
    }

    private int cardY(int i) {
        return TOP + i / cols() * (cardH() + GAP);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Theme theme = Theme.current();
        int half = Math.max(160, (cols() * (cardW() + GAP)) / 2 + 4);
        ctx.fill(width / 2 - half, 2, width / 2 + half, height - 2, theme.panel());
        ctx.fill(width / 2 - half, 2, width / 2 + half, 4, Theme.accentColor());
        // underline of the selected tab
        ctx.fill(width / 2 - 154 + tab * 44, 27, width / 2 - 154 + tab * 44 + 42, 29, Theme.accentColor());
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawTextWithShadow(textRenderer, "Клик - вкл/выкл, колёсико - листать",
                width / 2 - 154, 36, 0xFFAAAAAA);
        for (int i = 0; i < cols() * rows() && scroll * cols() + i < shown.size(); i++) {
            Module m = shown.get(scroll * cols() + i);
            int x = cardX(i), y = cardY(i), w = cardW(), h = cardH();
            boolean on = Config.on(m);
            boolean hover = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
            ctx.fill(x, y, x + w, y + h, hover ? theme.hover() : theme.card());
            if (hover) ctx.fill(x, y, x + 2, y + h, Theme.accentColor());
            String state = on ? "Включено" : "Выключено";
            int stateColor = on ? theme.onText() : 0xFFAAAAAA;
            if (theme.list()) {
                ctx.drawItem(new ItemStack(icon(m)), x + 4, y + 3);
                ctx.drawTextWithShadow(textRenderer, m.title, x + 26, y + 7, 0xFFFFFFFF);
                ctx.fill(x + w - 70, y + 4, x + w - 4, y + h - 4, on ? theme.on() : theme.off());
                ctx.drawTextWithShadow(textRenderer, state, x + w - 37 - textRenderer.getWidth(state) / 2, y + 7, stateColor);
            } else {
                String title = textRenderer.getWidth(m.title) > w - 6
                        ? textRenderer.trimToWidth(m.title, w - 12) + ".." : m.title;
                ctx.drawTextWithShadow(textRenderer, title, x + 4, y + 4, 0xFFFFFFFF);
                ctx.drawItem(new ItemStack(icon(m)), x + w / 2 - 8, y + 17);
                ctx.fill(x + 4, y + 37, x + w - 4, y + 49, on ? theme.on() : theme.off());
                ctx.drawTextWithShadow(textRenderer, state, x + (w - textRenderer.getWidth(state)) / 2, y + 39, stateColor);
            }
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (int i = 0; i < cols() * rows() && scroll * cols() + i < shown.size(); i++) {
            int x = cardX(i), y = cardY(i);
            if (click.x() >= x && click.x() < x + cardW() && click.y() >= y && click.y() < y + cardH()) {
                Config.toggle(shown.get(scroll * cols() + i));
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        int max = Math.max(0, (shown.size() + cols() - 1) / cols() - rows());
        scroll = Math.clamp(scroll - (int) Math.signum(vertical), 0, max);
        return true;
    }

    private static Item icon(Module m) {
        return switch (m) {
            case FPS, MEMORY -> Items.REDSTONE;
            case CLOCK, SESSION, DAY -> Items.CLOCK;
            case COORDS, DIRECTION -> Items.COMPASS;
            case SPEED, TOGGLE_SPRINT -> Items.FEATHER;
            case ARMOR, TARGET_ARMOR, ARMOR_WARN -> Items.DIAMOND_CHESTPLATE;
            case EFFECTS -> Items.POTION;
            case ZOOM, FREELOOK -> Items.SPYGLASS;
            case FULLBRIGHT, LIGHT -> Items.TORCH;
            case CPS, KEYSTROKES, COMBO, REACH, ATTACK_CHARGE, HIT_COLOR -> Items.DIAMOND_SWORD;
            case MACE_FALL -> Items.MACE;
            case VIEW_MODEL -> Items.NETHERITE_SWORD;
            case STRETCH -> Items.PAINTING;
            case NO_TOTEM -> Items.TOTEM_OF_UNDYING;
            case LOW_HP -> Items.GOLDEN_APPLE;
            case LOW_FIRE -> Items.FLINT_AND_STEEL;
            case NO_RAIN, NO_FOG -> Items.WATER_BUCKET;
            case BLOCK_INFO, BLOCK_OUTLINE -> Items.GRASS_BLOCK;
            case AUTO_TEXT, SERVER, PING -> Items.PAPER;
            default -> Items.NETHER_STAR;
        };
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
