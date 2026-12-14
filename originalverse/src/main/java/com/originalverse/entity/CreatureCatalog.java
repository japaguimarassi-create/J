package com.originalverse.entity;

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

public final class CreatureCatalog {
    public record Definition(String id, String name, String type, String size, String habitat, String signature) {
        public boolean boss() { return "boss".equals(size); }
    }
    private static final Map<String, Definition> ALL = load();

    private CreatureCatalog() { }
    public static List<String> ids() { return List.copyOf(ALL.keySet()); }
    public static Definition find(String id) { return ALL.get(id); }

    private static Map<String, Definition> load() {
        String path = "/data/originalverse/catalogs/creatures.json";
        try (InputStream stream = CreatureCatalog.class.getResourceAsStream(path)) {
            if (stream == null) throw new IllegalStateException("Missing creature catalog " + path);
            JsonArray array = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonArray();
            Map<String, Definition> result = new LinkedHashMap<>();
            for (JsonElement element : array) {
                JsonObject object = element.getAsJsonObject();
                Definition definition = new Definition(object.get("id").getAsString(),
                        object.get("name").getAsString(), object.get("type").getAsString(),
                        object.get("size").getAsString(), object.get("habitat").getAsString(),
                        object.get("signature").getAsString());
                if (result.put(definition.id(), definition) != null)
                    throw new IllegalStateException("Duplicate creature id " + definition.id());
            }
            if (result.size() != 24) throw new IllegalStateException("Expected 24 creature archetypes");
            return Map.copyOf(result);
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to load OriginalVerse creature catalog", exception);
        }
    }
}
