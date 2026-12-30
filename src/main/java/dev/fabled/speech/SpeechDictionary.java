package dev.fabled.speech;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntUnaryOperator;

/** Dictionary values are translation keys, so each client keeps its own language. */
public final class SpeechDictionary {
    private final Map<SpeechCategory, List<String>> lines;

    private SpeechDictionary(Map<SpeechCategory, List<String>> lines) {
        this.lines = Map.copyOf(lines);
    }

    public static SpeechDictionary parse(Reader reader) {
        JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
        if (root.get("schema_version").getAsInt() != 1) {
            throw new IllegalArgumentException("Unsupported speech dictionary schema_version");
        }
        JsonObject categories = root.getAsJsonObject("categories");
        if (categories.size() != SpeechCategory.values().length) {
            throw new IllegalArgumentException("Expected exactly the ten villager speech categories");
        }
        Map<SpeechCategory, List<String>> parsed = new EnumMap<>(SpeechCategory.class);
        for (SpeechCategory category : SpeechCategory.values()) {
            List<String> entries = new ArrayList<>();
            for (JsonElement entry : categories.getAsJsonArray(category.id())) {
                if (!entry.isJsonPrimitive() || !entry.getAsJsonPrimitive().isString()) {
                    throw new IllegalArgumentException("Speech entries must be translation keys");
                }
                String key = entry.getAsString();
                if (key.length() > 128 || !key.matches("[a-z0-9_.-]+") || entries.contains(key)) {
                    throw new IllegalArgumentException("Invalid or duplicate speech key: " + key);
                }
                entries.add(key);
                if (entries.size() > 64) {
                    throw new IllegalArgumentException("Too many lines in " + category.id());
                }
            }
            if (entries.isEmpty()) {
                throw new IllegalArgumentException("Missing lines for " + category.id());
            }
            parsed.put(category, List.copyOf(entries));
        }
        return new SpeechDictionary(parsed);
    }

    public String choose(SpeechCategory category, String previous, IntUnaryOperator randomIndex) {
        List<String> options = lines.get(category);
        int previousIndex = previous == null ? -1 : options.indexOf(previous);
        if (previousIndex < 0 || options.size() == 1) {
            return options.get(randomIndex.applyAsInt(options.size()));
        }
        int index = randomIndex.applyAsInt(options.size() - 1);
        return options.get(index >= previousIndex ? index + 1 : index);
    }
}
