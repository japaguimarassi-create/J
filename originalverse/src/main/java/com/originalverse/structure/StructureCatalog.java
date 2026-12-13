package com.originalverse.structure;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class StructureCatalog {
    public record Definition(String id, String name, String kind, int width, int height, int depth,
                             List<String> npcs, List<String> creatures, String description) { }
    private static final Map<String, Definition> ALL = load();

    private StructureCatalog() { }
    public static Definition find(String id) { return ALL.get(id); }
    public static List<String> ids() { return List.copyOf(ALL.keySet()); }

    private static Map<String, Definition> load() {
        String path = "/data/originalverse/catalogs/structures.json";
        try (InputStream stream = StructureCatalog.class.getResourceAsStream(path)) {
            if (stream == null) throw new IllegalStateException("Missing structure catalog " + path);
            JsonArray array = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonArray();
            Map<String, Definition> result = new LinkedHashMap<>();
            for (JsonElement element : array) {
                JsonObject json = element.getAsJsonObject();
                Definition definition = new Definition(json.get("id").getAsString(), json.get("name").getAsString(),
                        json.get("kind").getAsString(), json.get("width").getAsInt(), json.get("height").getAsInt(),
                        json.get("depth").getAsInt(), readStrings(json.getAsJsonArray("npcs")),
                        readStrings(json.getAsJsonArray("creatures")), json.get("description").getAsString());
                if (result.put(definition.id(), definition) != null)
                    throw new IllegalStateException("Duplicate structure id " + definition.id());
                if (definition.width() < 5 || definition.depth() < 5 || definition.height() < 3)
                    throw new IllegalStateException("Structure dimensions are too small: " + definition.id());
            }
            if (result.size() != 4) throw new IllegalStateException("Expected four OriginalVerse structure blueprints");
            return Map.copyOf(result);
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to load OriginalVerse structure catalog", exception);
        }
    }

    private static List<String> readStrings(JsonArray array) {
        java.util.ArrayList<String> values = new java.util.ArrayList<>();
        for (JsonElement element : array) values.add(element.getAsString());
        return List.copyOf(values);
    }
}
