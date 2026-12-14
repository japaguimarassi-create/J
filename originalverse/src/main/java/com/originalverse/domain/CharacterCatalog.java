package com.originalverse.domain;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class CharacterCatalog {
    private static final Data DATA = load();

    private CharacterCatalog() { }

    public static List<String> classIds() { return DATA.classIds(); }
    public static List<String> energyDisciplineIds() { return EnergyDiscipline.ids(); }
    public static List<String> professionIds() { return DATA.professionIds(); }
    public static List<String> phenotypeIds() { return DATA.phenotypeIds(); }
    public static List<String> compatibleSecondarySpecies(String primary) {
        return DATA.compatiblePairs().getOrDefault(primary, List.of());
    }
    public static boolean isHybridCompatible(String primary, String secondary) {
        return compatibleSecondarySpecies(primary).contains(secondary);
    }
    public static boolean isValidClass(String id) { return DATA.classIds().contains(id); }
    public static boolean isValidProfession(String id) { return DATA.professionIds().contains(id); }
    public static boolean isValidPhenotype(String id) { return DATA.phenotypeIds().contains(id); }

    public static String speciesSkinVariant(String speciesId, int slot) {
        return variant(DATA.speciesSkins(), speciesId, slot);
    }

    public static String hybridSkinVariant(String primary, String secondary, String phenotype) {
        List<String> variants = DATA.hybridSkins().get(primary + "_" + secondary);
        if (variants == null || !variants.contains(phenotype)) {
            throw new IllegalArgumentException("No visual variant for this hybrid phenotype");
        }
        return phenotype;
    }

    public static List<String> speciesIds() {
        return SpeciesCatalog.all().stream().map(SpeciesDefinition::id).collect(Collectors.toUnmodifiableList());
    }

    private static String variant(Map<String, List<String>> variants, String key, int slot) {
        List<String> values = variants.get(key);
        if (values == null || slot < 1 || slot > values.size()) {
            throw new IllegalArgumentException("Invalid lineage slot for " + key + ": " + slot);
        }
        return values.get(slot - 1);
    }

    private static Data load() {
        List<String> classes = readIds("classes.json");
        List<String> professions = readIds("professions.json");
        Map<String, List<String>> pairs = readHybridPairs();
        Map<String, List<String>>[] skins = readSkinVariants();
        List<String> phenotypes = pairs.values().stream().findFirst().orElse(List.of());

        if (classes.size() != 32 || professions.size() != 24 || pairs.size() != 18) {
            throw new IllegalStateException("OriginalVerse runtime catalogs do not match the validated content contract");
        }
        if (phenotypes.size() != 4 || pairs.values().stream().anyMatch(value -> !value.equals(phenotypes))) {
            throw new IllegalStateException("Hybrid phenotype definitions must be consistent and contain four variants");
        }
        for (String speciesId : speciesIds()) {
            SpeciesDefinition species = SpeciesCatalog.find(speciesId);
            if (species == null || species.lineages().size() != 4 || !skins[0].containsKey(speciesId)
                    || skins[0].get(speciesId).size() != 4) {
                throw new IllegalStateException("Missing four-lineage or skin contract for species " + speciesId);
            }
        }
        for (Map.Entry<String, List<String>> pair : pairs.entrySet()) {
            if (!skins[1].containsKey(pair.getKey()) || !skins[1].get(pair.getKey()).equals(pair.getValue())) {
                throw new IllegalStateException("Hybrid skin catalog mismatch for " + pair.getKey());
            }
        }
        return new Data(classes, professions, phenotypes, pairs, skins[0], skins[1]);
    }

    private static List<String> readIds(String filename) {
        JsonArray array = readArray(filename);
        List<String> ids = new ArrayList<>();
        for (JsonElement element : array) {
            ids.add(element.getAsJsonObject().get("id").getAsString());
        }
        if (ids.size() != Set.copyOf(ids).size()) {
            throw new IllegalStateException("Duplicate IDs in " + filename);
        }
        return List.copyOf(ids);
    }

    private static Map<String, List<String>> readHybridPairs() {
        JsonArray array = readArray("hybrid_compatibility.json");
        Map<String, List<String>> pairs = new LinkedHashMap<>();
        for (JsonElement element : array) {
            JsonObject pair = element.getAsJsonObject();
            String primary = pair.get("primary").getAsString();
            String secondary = pair.get("secondary").getAsString();
            if (SpeciesCatalog.find(primary) == null || SpeciesCatalog.find(secondary) == null) {
                throw new IllegalStateException("Hybrid pair references an unknown species");
            }
            List<String> phenotypes = strings(pair.getAsJsonArray("phenotypes"));
            if (pairs.put(primary + "_" + secondary, phenotypes) != null) {
                throw new IllegalStateException("Duplicate hybrid compatibility pair");
            }
        }
        return Collections.unmodifiableMap(pairs);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, List<String>>[] readSkinVariants() {
        JsonObject root = readObject("skin_variants.json");
        Map<String, List<String>> species = readStringMap(root.getAsJsonObject("species"));
        Map<String, List<String>> hybrids = readStringMap(root.getAsJsonObject("hybrids"));
        return new Map[] { species, hybrids };
    }

    private static Map<String, List<String>> readStringMap(JsonObject object) {
        Map<String, List<String>> result = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            result.put(entry.getKey(), strings(entry.getValue().getAsJsonArray()));
        }
        return Collections.unmodifiableMap(result);
    }

    private static List<String> strings(JsonArray array) {
        List<String> result = new ArrayList<>();
        for (JsonElement element : array) result.add(element.getAsString());
        return List.copyOf(result);
    }

    private static JsonArray readArray(String filename) {
        return readJson(filename).getAsJsonArray();
    }

    private static JsonObject readObject(String filename) {
        return readJson(filename).getAsJsonObject();
    }

    private static JsonElement readJson(String filename) {
        String path = "/data/originalverse/catalogs/" + filename;
        try (InputStream stream = CharacterCatalog.class.getResourceAsStream(path)) {
            if (stream == null) throw new IllegalStateException("Missing runtime catalog: " + path);
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read runtime catalog: " + path, exception);
        }
    }

    private record Data(List<String> classIds, List<String> professionIds, List<String> phenotypeIds,
                        Map<String, List<String>> compatiblePairs, Map<String, List<String>> speciesSkins,
                        Map<String, List<String>> hybridSkins) { }
}
