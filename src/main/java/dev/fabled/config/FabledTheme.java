package dev.fabled.config;

import java.util.Arrays;

/** Shared palette data; preferences and rendering are owned by the client. */
public enum FabledTheme {
    DARK("dark", "dark", 0xFF17191F, 0xFF272B34, 0xFF464D5C, 0xFFC6A56D, 0xFFEEE8DA),
    WHITE("white", "light", 0xFFDCD6CA, 0xFFF5F0E6, 0xFFAAA294, 0xFF967444, 0xFF34312C),
    ACACIA("acacia", "acacia", 0xFF30231D, 0xFF493126, 0xFF80533A, 0xFFD58B45, 0xFFFFF0DB);

    private final String id;
    private final String textureSuffix;
    private final int background;
    private final int surface;
    private final int border;
    private final int accent;
    private final int text;

    FabledTheme(String id, String textureSuffix, int background, int surface, int border, int accent, int text) {
        this.id = id;
        this.textureSuffix = textureSuffix;
        this.background = background;
        this.surface = surface;
        this.border = border;
        this.accent = accent;
        this.text = text;
    }

    public String id() { return id; }
    public String textureSuffix() { return textureSuffix; }
    public String translationKey() { return "theme.fabled." + id; }
    public int background() { return background; }
    public int surface() { return surface; }
    public int border() { return border; }
    public int accent() { return accent; }
    public int text() { return text; }

    public static FabledTheme fromId(String id) {
        return Arrays.stream(values()).filter(theme -> theme.id.equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown Fabled theme: " + id));
    }
}
