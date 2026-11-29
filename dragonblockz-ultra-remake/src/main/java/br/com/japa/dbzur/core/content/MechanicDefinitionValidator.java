package br.com.japa.dbzur.core.content;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Map;

public final class MechanicDefinitionValidator {
    private static final Map<String, List<String>> REQUIRED_PARAMETERS = Map.ofEntries(
        Map.entry("races", List.of("family", "lifespan_years", "base_stats", "ki_capacity", "stamina_capacity", "ki_regeneration", "stamina_regeneration")),
        Map.entry("classes", List.of("role", "stat_modifiers", "training_discount", "technique_affinities")),
        Map.entry("forms", List.of("race_family", "required_power", "minimum_mastery", "power_multiplier", "ki_drain_per_second", "stamina_drain_per_second", "unlock_condition", "visual_profile")),
        Map.entry("techniques", List.of("kind", "ki_cost", "stamina_cost", "cooldown_ticks", "range", "base_power", "scaling_stat", "scale_factor", "effect")),
        Map.entry("planets", List.of("gravity", "temperature_c", "radiation", "oxygen", "atmosphere", "resources", "radius_km", "star_system")),
        Map.entry("missions", List.of("objective", "target", "target_count", "minimum_power", "reward_tp", "reward_experience", "difficulty")),
        Map.entry("masters", List.of("discipline", "tier", "lessons", "minimum_power", "affinity")),
        Map.entry("traits", List.of("trigger", "effects", "applies_to", "priority")),
        Map.entry("wishes", List.of("requirements", "effects", "category", "cooldown_days")),
        Map.entry("life_stages", List.of("stage", "minimum_years", "maximum_years", "growth_modifier", "stat_modifiers")),
        Map.entry("recipes", List.of("inputs", "output", "processing_ticks", "station")),
        Map.entry("events", List.of("trigger", "duration_ticks", "difficulty", "reward_profile", "activation_window"))
    );

    private MechanicDefinitionValidator() {
    }

    public static void validate(String category, ResourceLocation id, JsonObject json) {
        if (!REQUIRED_PARAMETERS.containsKey(category)) {
            throw new IllegalArgumentException("unknown mechanic category: " + category);
        }
        if (json == null) {
            throw new IllegalArgumentException("definition is null: " + id);
        }
        if (!json.has("schema") || !json.get("schema").isJsonPrimitive() || json.get("schema").getAsInt() != 1) {
            throw new IllegalArgumentException("unsupported schema version: " + id);
        }
        if (!json.has("category") || !category.equals(json.get("category").getAsString())) {
            throw new IllegalArgumentException("category mismatch for " + id);
        }
        requireText(json, "name", id);
        requireText(json, "description", id);
        if (!json.has("parameters") || !json.get("parameters").isJsonObject()) {
            throw new IllegalArgumentException("parameters must be an object: " + id);
        }

        JsonObject parameters = json.getAsJsonObject("parameters");
        for (String key : REQUIRED_PARAMETERS.get(category)) {
            JsonElement value = parameters.get(key);
            if (value == null || value.isJsonNull()) {
                throw new IllegalArgumentException("missing parameter '" + key + "' in " + id);
            }
        }
        if (category.equals("races") && !parameters.get("base_stats").isJsonObject()) {
            throw new IllegalArgumentException("base_stats must be an object: " + id);
        }
        if (category.equals("classes") && !parameters.get("stat_modifiers").isJsonObject()) {
            throw new IllegalArgumentException("stat_modifiers must be an object: " + id);
        }
        if (category.equals("techniques") && !parameters.get("range").isJsonPrimitive()) {
            throw new IllegalArgumentException("technique range must be numeric: " + id);
        }
    }

    private static void requireText(JsonObject json, String key, ResourceLocation id) {
        if (!json.has(key) || !json.get(key).isJsonPrimitive()) {
            throw new IllegalArgumentException("missing text field '" + key + "' in " + id);
        }
        String value = json.get(key).getAsString().trim();
        if (value.isEmpty() || value.length() > (key.equals("name") ? 96 : 512)) {
            throw new IllegalArgumentException("invalid text field '" + key + "' in " + id);
        }
    }
}
