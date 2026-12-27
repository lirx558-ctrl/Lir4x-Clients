package dev.pvpclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class SkinScreen extends Screen {
    private String message = "Перетащи PNG 64x64 прямо в это окно";

    public SkinScreen() {
        super(Text.literal("Скин"));
    }

    @Override
    protected void init() {
        String file = Config.INSTANCE.skinFile;
        button("Скин: " + (file.isEmpty() ? "обычный" : file), 40, this::next);
        button("Руки: " + (Config.INSTANCE.skinSlim ? "тонкие" : "обычные"), 64, () -> {
            Config.INSTANCE.skinSlim = !Config.INSTANCE.skinSlim;
            Config.save();
            clearAndInit();
        });
        button("Готово", 112, this::close);
    }

    private void button(String text, int y, Runnable run) {
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> run.run())
                .dimensions(width / 2 - 100, y, 200, 20).build());
    }

    private void select(String file) {
        Config.INSTANCE.skinFile = file;
        message = Skins.reload() ? "Готово. F5 - посмотреть на себя" : "Это не скин 64x64";
        Config.save();
        clearAndInit();
    }

    /** Cycles: normal skin, then every file in the folder. */
    private void next() {
        List<String> files = Skins.files();
        int i = files.indexOf(Config.INSTANCE.skinFile) + 1;
        select(i < files.size() ? files.get(i) : "");
    }

    @Override
    public void onFilesDropped(List<Path> paths) {
        for (Path path : paths) {
            String name = path.getFileName().toString();
            if (!name.toLowerCase().endsWith(".png")) continue;
            try {
                Files.createDirectories(Skins.FOLDER);
                Files.copy(path, Skins.FOLDER.resolve(name), StandardCopyOption.REPLACE_EXISTING);
                select(name);
            } catch (IOException e) {
                message = "Не получилось скопировать файл";
            }
            return;
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawTextWithShadow(textRenderer, message, width / 2 - textRenderer.getWidth(message) / 2, 92, 0xFFFFFF55);
    }

    @Override
    public void close() {
        client.setScreen(new MenuScreen());
    }
}
