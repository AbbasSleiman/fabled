package dev.fabled.config;

import java.util.Objects;

public record AppearanceSettings(FabledTheme theme, SpeechFontSize fontSize) {
    public AppearanceSettings {
        Objects.requireNonNull(theme);
        Objects.requireNonNull(fontSize);
    }

    public static AppearanceSettings defaults() {
        return new AppearanceSettings(FabledTheme.DARK, SpeechFontSize.LARGE);
    }
}
