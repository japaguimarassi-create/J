package br.com.japa.dbzur.core.content;

import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class MechanicsCatalog {
    private static volatile Map<String, Map<ResourceLocation, MechanicDefinition>> definitions = Map.of();

    private MechanicsCatalog() {
    }

    public static void replaceAll(Map<String, Map<ResourceLocation, MechanicDefinition>> replacement) {
        Map<String, Map<ResourceLocation, MechanicDefinition>> outer = new TreeMap<>();
        replacement.forEach((category, entries) -> {
            Map<ResourceLocation, MechanicDefinition> inner = new TreeMap<>(
                java.util.Comparator.comparing(ResourceLocation::toString)
            );
            inner.putAll(entries);
            outer.put(category, Collections.unmodifiableMap(inner));
        });
        definitions = Collections.unmodifiableMap(outer);
    }

    public static MechanicDefinition find(String category, ResourceLocation id) {
        return definitions.getOrDefault(category, Map.of()).get(id);
    }

    public static List<MechanicDefinition> all(String category) {
        return List.copyOf(definitions.getOrDefault(category, Map.of()).values());
    }

    public static int count(String category) {
        return definitions.getOrDefault(category, Map.of()).size();
    }

    public static Map<String, List<MechanicDefinition>> snapshot() {
        Map<String, List<MechanicDefinition>> result = new LinkedHashMap<>();
        definitions.forEach((category, entries) -> result.put(category, new ArrayList<>(entries.values())));
        return Collections.unmodifiableMap(result);
    }
}
