package dev.fabled.config;

import java.util.Arrays;

public enum SpeechFontSize {
    SMALL("small", 0.8F), MEDIUM("medium", 0.9F), LARGE("large", 1.0F);

    private final String id;
    private final float scale;

    SpeechFontSize(String id, float scale) {
        this.id = id;
        this.scale = scale;
    }

    public String id() { return id; }
    public float scale() { return scale; }
    public String translationKey() { return "font_size.fabled." + id; }

    public static SpeechFontSize fromId(String id) {
        return Arrays.stream(values()).filter(size -> size.id.equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown speech font size: " + id));
    }
}
