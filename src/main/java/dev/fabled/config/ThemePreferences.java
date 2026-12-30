package dev.fabled.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Portable storage, with no Minecraft or machine-specific paths. */
public final class ThemePreferences {
    private static final Gson JSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path path;

    public ThemePreferences(Path path) {
        this.path = path.toAbsolutePath();
    }

    public AppearanceSettings load() throws IOException {
        if (!Files.exists(path)) {
            return AppearanceSettings.defaults();
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonObject data = JsonParser.parseReader(reader).getAsJsonObject();
            if (data.get("schema_version").getAsInt() != 1) {
                throw new IllegalArgumentException("Unsupported client preference schema");
            }
            SpeechFontSize fontSize = data.has("font_size")
                    ? SpeechFontSize.fromId(data.get("font_size").getAsString()) : SpeechFontSize.LARGE;
            return new AppearanceSettings(FabledTheme.fromId(data.get("theme").getAsString()), fontSize);
        } catch (RuntimeException exception) {
            throw new IOException("Invalid Fabled client preferences", exception);
        }
    }

    public void save(AppearanceSettings settings) throws IOException {
        JsonObject data = new JsonObject();
        data.addProperty("schema_version", 1);
        data.addProperty("theme", settings.theme().id());
        data.addProperty("font_size", settings.fontSize().id());
        Files.createDirectories(path.getParent());
        Path temporary = Files.createTempFile(path.getParent(), "fabled-client-", ".tmp");
        try {
            Files.writeString(temporary, JSON.toJson(data) + "\n", StandardCharsets.UTF_8);
            try {
                Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
