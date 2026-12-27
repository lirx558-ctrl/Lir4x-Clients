package dev.pvpclient;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/** Local skin from a PNG file. Only this client sees it, nothing is sent to Mojang or servers. */
public final class Skins {
    public static final Path FOLDER = FabricLoader.getInstance().getConfigDir().resolve("pvpclient-skins");
    private static final Identifier ID = Identifier.of("pvpclient", "custom_skin");
    private static AssetInfo.TextureAssetInfo current;

    public static List<String> files() {
        try {
            Files.createDirectories(FOLDER);
            try (Stream<Path> files = Files.list(FOLDER)) {
                return files.map(p -> p.getFileName().toString())
                        .filter(n -> n.toLowerCase().endsWith(".png")).sorted().toList();
            }
        } catch (IOException e) {
            return List.of();
        }
    }

    /** Loads the chosen file. Returns false if it is missing or not a 64x64 skin. */
    public static boolean reload() {
        current = null;
        String name = Config.INSTANCE.skinFile;
        if (name.isEmpty()) return true;
        try (InputStream in = Files.newInputStream(FOLDER.resolve(name))) {
            NativeImage image = NativeImage.read(in);
            if (image.getWidth() != 64 || image.getHeight() != 64) {
                image.close();
                return false;
            }
            MinecraftClient.getInstance().getTextureManager()
                    .registerTexture(ID, new NativeImageBackedTexture(() -> "pvpclient skin", image));
            current = new AssetInfo.TextureAssetInfo(ID, ID);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static SkinTextures apply(SkinTextures original) {
        if (current == null) return original;
        return SkinTextures.create(current, original.cape(), original.elytra(),
                Config.INSTANCE.skinSlim ? PlayerSkinType.SLIM : PlayerSkinType.WIDE);
    }
}
