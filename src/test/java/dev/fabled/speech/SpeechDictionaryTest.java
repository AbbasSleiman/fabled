package dev.fabled.speech;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SpeechDictionaryTest {
    private JsonObject resource(String path) throws Exception {
        try (var stream = getClass().getResourceAsStream(path)) {
            assertNotNull(stream, "Missing bundled resource: " + path);
            try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader).getAsJsonObject();
            }
        }
    }

    private JsonObject dictionaryJson() throws Exception {
        return resource("/data/fabled/speech/villager.json");
    }

    private SpeechDictionary parse(JsonObject json) {
        return SpeechDictionary.parse(new StringReader(json.toString()));
    }

    @Test
    void everyCategoryHasFiveLocalizedSentences() throws Exception {
        JsonObject json = dictionaryJson();
        JsonObject translations = resource("/assets/fabled/lang/en_us.json");
        SpeechDictionary dictionary = parse(json);
        for (SpeechCategory category : SpeechCategory.values()) {
            var entries = json.getAsJsonObject("categories").getAsJsonArray(category.id());
            assertEquals(5, entries.size());
            for (var entry : entries) {
                assertTrue(translations.has(entry.getAsString()));
                assertFalse(translations.get(entry.getAsString()).getAsString().isBlank());
            }
            assertNotNull(dictionary.choose(category, null, bound -> 0));
        }
    }

    @Test
    void neverImmediatelyRepeatsAnAvailableAlternative() throws Exception {
        SpeechDictionary dictionary = parse(dictionaryJson());
        for (SpeechCategory category : SpeechCategory.values()) {
            String first = dictionary.choose(category, null, bound -> 0);
            for (int index = 0; index < 4; index++) {
                int choice = index;
                assertNotEquals(first, dictionary.choose(category, first, bound -> choice));
            }
        }
    }

    @Test
    void rejectsUnsupportedSchemasAndMissingCategories() throws Exception {
        JsonObject json = dictionaryJson();
        json.addProperty("schema_version", 2);
        assertThrows(IllegalArgumentException.class, () -> parse(json));
        json.addProperty("schema_version", 1);
        json.getAsJsonObject("categories").remove("danger");
        assertThrows(IllegalArgumentException.class, () -> parse(json));
    }

    @Test
    void rejectsDuplicateAndOversizedKeys() throws Exception {
        JsonObject duplicates = dictionaryJson();
        var greetings = duplicates.getAsJsonObject("categories").getAsJsonArray("greeting");
        greetings.add(greetings.get(0));
        assertThrows(IllegalArgumentException.class, () -> parse(duplicates));
        JsonObject oversized = dictionaryJson();
        oversized.getAsJsonObject("categories").getAsJsonArray("greeting").add("x".repeat(129));
        assertThrows(IllegalArgumentException.class, () -> parse(oversized));
    }

    @Test
    void rejectsEmptyCategoriesAndLiteralTextInPlaceOfKeys() throws Exception {
        JsonObject empty = dictionaryJson();
        empty.getAsJsonObject("categories").getAsJsonArray("greeting").asList().clear();
        assertThrows(IllegalArgumentException.class, () -> parse(empty));
        JsonObject literal = dictionaryJson();
        literal.getAsJsonObject("categories").getAsJsonArray("greeting").add("Hello there!");
        assertThrows(IllegalArgumentException.class, () -> parse(literal));
    }
}
