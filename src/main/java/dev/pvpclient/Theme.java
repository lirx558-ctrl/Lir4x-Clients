package dev.pvpclient;

/** Menu looks in the spirit of popular clients. */
public record Theme(String name, int panel, int card, int hover, int on, int off, int onText, int accent, boolean list) {
    public static final Theme[] ALL = {
            new Theme("Лунный", 0xD0101820, 0xF01B2836, 0xF0263A4F, 0xFF2D7DD2, 0xFF2B3947, 0xFFFFFFFF, 0x3FA7FF, false),
            new Theme("Перо", 0xD00C0D10, 0xF0141619, 0xF02A2D33, 0xFF1F6B2A, 0xFF33363C, 0xFF7CFF8A, 0xE0353B, false),
            new Theme("Лаби (список)", 0xC0000000, 0xC0181818, 0xE0303030, 0xFF2E8B57, 0xFF5A2A2A, 0xFFFFFFFF, 0xF5A623, true),
    };

    public static Theme current() {
        return ALL[Math.floorMod(Config.INSTANCE.theme, ALL.length)];
    }

    public static int accentColor() {
        int custom = Config.INSTANCE.accent;
        return 0xFF000000 | (custom < 0 ? current().accent() : custom);
    }
}
