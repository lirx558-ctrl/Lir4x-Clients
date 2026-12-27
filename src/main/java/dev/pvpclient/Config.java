package dev.pvpclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvpclient.json");
    public static Config INSTANCE = new Config();

    public Map<String, Boolean> enabled = new LinkedHashMap<>();
    /** HUD element id -> {x, y} */
    public Map<String, int[]> positions = new LinkedHashMap<>();
    /** item id -> scale of the dropped item */
    public Map<String, Float> itemScales = new LinkedHashMap<>();
    /** key translation key -> id of the game action it triggers */
    public Map<String, String> extraKeys = new LinkedHashMap<>();
    /** file name inside config/pvpclient-skins, empty = normal skin */
    public String skinFile = "";
    public boolean skinSlim = false;
    /** key translation key -> chat message or /command */
    public Map<String, String> autoText = new LinkedHashMap<>();
    public int outlineColor = 0x00FFFF;
    public float handX, handY, handZ, handRotX, handRotY, handRotZ;
    public float handScale = 1f;
    public float stretchX = 1.33f, stretchY = 1f;
    public int theme = 1;
    /** menu accent colour, -1 = the colour of the theme */
    public int accent = -1;
    public int hudColor = 0xFFFFFF;
    public int hudBackground = 40; // percent
    public boolean hudShadow = true, hudChroma = false;
    public Map<String, Float> hudScales = new LinkedHashMap<>();
    public Map<String, Integer> hudColors = new LinkedHashMap<>();
    public int hitColor = 0xFF0000;
    public int hitStrength = 45; // percent
    public int crosshairColor = 0x00FF00;
    public int crosshairSize = 4;
    public int crosshairGap = 2;

    public static boolean on(Module m) {
        return INSTANCE.enabled.getOrDefault(m.name(), m.byDefault);
    }

    public static void toggle(Module m) {
        INSTANCE.enabled.put(m.name(), !on(m));
        save();
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Config read = GSON.fromJson(Files.readString(FILE), Config.class);
            if (read != null) INSTANCE = read;
        } catch (IOException | RuntimeException e) {
            System.err.println("[pvpclient] bad config, using defaults: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(INSTANCE));
        } catch (IOException e) {
            System.err.println("[pvpclient] cannot save config: " + e);
        }
    }
}
