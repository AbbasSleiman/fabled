package dev.fabled.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class ThemePreferencesTest {
    @TempDir Path directory;

    @Test
    void missingPreferencesDefaultToDarkWithoutCreatingFiles() throws Exception {
        Path path = directory.resolve("fabled-client.json");
        assertEquals(AppearanceSettings.defaults(), new ThemePreferences(path).load());
        assertFalse(Files.exists(path));
    }

    @Test
    void eachThemeRoundTripsAndTemporaryFilesAreCleanedUp() throws Exception {
        Path path = directory.resolve("config/fabled-client.json");
        ThemePreferences preferences = new ThemePreferences(path);
        for (FabledTheme theme : FabledTheme.values()) {
            for (SpeechFontSize fontSize : SpeechFontSize.values()) {
                AppearanceSettings settings = new AppearanceSettings(theme, fontSize);
                preferences.save(settings);
                assertEquals(settings, new ThemePreferences(path).load());
            }
        }
        try (var files = Files.list(path.getParent())) {
            assertEquals(1, files.count());
        }
    }

    @Test
    void invalidFilesAreReportedAndPreserved() throws Exception {
        Path path = directory.resolve("fabled-client.json");
        for (String invalid : new String[] {"not json", "{}", "{\"schema_version\":2,\"theme\":\"dark\"}",
                "{\"schema_version\":1,\"theme\":\"unknown\"}"}) {
            Files.writeString(path, invalid);
            assertThrows(IOException.class, () -> new ThemePreferences(path).load());
            assertEquals(invalid, Files.readString(path));
        }
    }

    @Test
    void failedReplacementPreservesExistingTargetAndCleansUpTemporaryFiles() throws Exception {
        Path path = directory.resolve("fabled-client.json");
        Files.createDirectory(path);
        Files.writeString(path.resolve("keep.txt"), "keep");
        assertThrows(IOException.class, () -> new ThemePreferences(path).save(new AppearanceSettings(FabledTheme.ACACIA, SpeechFontSize.MEDIUM)));
        assertEquals("keep", Files.readString(path.resolve("keep.txt")));
        try (var files = Files.list(directory)) {
            assertEquals(1, files.count());
        }
    }

    @Test
    void legacyThemeOnlyPreferencesKeepTheirThemeAndCurrentFontSize() throws Exception {
        Path path = directory.resolve("fabled-client.json");
        Files.writeString(path, "{\"schema_version\":1,\"theme\":\"white\"}");
        assertEquals(new AppearanceSettings(FabledTheme.WHITE, SpeechFontSize.LARGE), new ThemePreferences(path).load());
    }

    @Test
    void unsupportedFontSizesAreReportedWithoutOverwritingPreferences() throws Exception {
        Path path = directory.resolve("fabled-client.json");
        String invalid = "{\"schema_version\":1,\"theme\":\"white\",\"font_size\":\"tiny\"}";
        Files.writeString(path, invalid);
        assertThrows(IOException.class, () -> new ThemePreferences(path).load());
        assertEquals(invalid, Files.readString(path));
    }

    @Test
    void fontChoicesStayWithinTheApprovedRangeAndLargeKeepsItsOriginalSize() {
        assertEquals(1.0F, SpeechFontSize.LARGE.scale());
        assertTrue(SpeechFontSize.SMALL.scale() >= 0.8F);
        assertTrue(SpeechFontSize.SMALL.scale() < SpeechFontSize.MEDIUM.scale());
        assertTrue(SpeechFontSize.MEDIUM.scale() < SpeechFontSize.LARGE.scale());
        for (SpeechFontSize size : SpeechFontSize.values()) {
            assertEquals(size, SpeechFontSize.fromId(size.id()));
        }
    }

    @Test
    void palettesHaveOpaqueReadableTextAndStableIds() {
        for (FabledTheme theme : FabledTheme.values()) {
            assertEquals(theme, FabledTheme.fromId(theme.id()));
            assertEquals(255, theme.text() >>> 24);
            assertTrue(contrast(theme.text(), theme.background()) >= 4.5);
            assertTrue(contrast(theme.text(), theme.surface()) >= 4.5);
        }
        assertEquals("light", FabledTheme.WHITE.textureSuffix());
        assertThrows(IllegalArgumentException.class, () -> FabledTheme.fromId("unknown"));
    }

    private double contrast(int first, int second) {
        double a = luminance(first);
        double b = luminance(second);
        return (Math.max(a, b) + 0.05) / (Math.min(a, b) + 0.05);
    }

    private double luminance(int color) {
        return 0.2126 * linear((color >> 16) & 255)
                + 0.7152 * linear((color >> 8) & 255) + 0.0722 * linear(color & 255);
    }

    private double linear(int value) {
        double channel = value / 255.0;
        return channel <= 0.04045 ? channel / 12.92 : Math.pow((channel + 0.055) / 1.055, 2.4);
    }
}
