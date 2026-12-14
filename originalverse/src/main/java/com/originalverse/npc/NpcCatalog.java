package com.originalverse.npc;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class NpcCatalog {
    public record Definition(String id, String name, String role, String skinVariant, String greeting) { }
    private static final Map<String, Definition> ALL = load();

    private NpcCatalog() { }

    public static List<String> ids() { return List.copyOf(ALL.keySet()); }
    public static Definition find(String id) { return ALL.get(id); }
    public static String defaultVariant(String id) {
        Definition definition = find(id);
        return definition == null ? "master" : definition.skinVariant();
    }
    public static List<String> actions(String id) {
        Definition definition = find(id);
        if (definition == null) return List.of("talk");
        return switch (definition.role()) {
            case "mentor" -> List.of("talk", "train");
            case "trader" -> List.of("talk", "trade");
            case "healer" -> List.of("talk", "heal");
            case "quest" -> List.of("talk", "contract");
            case "trial" -> List.of("talk", "trial");
            default -> List.of("talk", "guide");
        };
    }

    private static Map<String, Definition> load() {
        String path = "/data/originalverse/catalogs/npcs.json";
        try (InputStream stream = NpcCatalog.class.getResourceAsStream(path)) {
            if (stream == null) throw new IllegalStateException("Missing NPC catalog " + path);
            JsonArray array = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonArray();
            Map<String, Definition> result = new LinkedHashMap<>();
            for (JsonElement element : array) {
                JsonObject object = element.getAsJsonObject();
                Definition definition = new Definition(
                        object.get("id").getAsString(), object.get("name").getAsString(),
                        object.get("role").getAsString(), object.get("skin_variant").getAsString(),
                        object.get("greeting").getAsString());
                if (result.put(definition.id(), definition) != null)
                    throw new IllegalStateException("Duplicate NPC id " + definition.id());
            }
            if (result.size() != 20) throw new IllegalStateException("Expected 20 NPC archetypes");
            return Map.copyOf(result);
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to load OriginalVerse NPC catalog", exception);
        }
    }
}
