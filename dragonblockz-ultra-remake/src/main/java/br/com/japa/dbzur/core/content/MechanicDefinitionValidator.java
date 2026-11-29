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
        Map.entry("events", List.of("trigger", "duration_ticks", "difficulty", "reward_profile", "activation_window")),
        Map.entry("actors", List.of("actor_role", "faction", "race_family", "model_profile", "hostile", "max_health", "attack_damage", "movement_speed", "follow_range", "armor", "dialogue", "visual_features"))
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
        if (category.equals("techniques") && (!parameters.get("range").isJsonPrimitive() ||
            !parameters.getAsJsonPrimitive("range").isNumber())) {
            throw new IllegalArgumentException("technique range must be numeric: " + id);
        }
        if (category.equals("actors")) {
            validateActor(parameters, id);
        }
    }

    private static void validateActor(JsonObject parameters, ResourceLocation id) {
        for (String key : List.of("actor_role", "faction", "race_family", "model_profile", "dialogue")) {
            JsonElement value = parameters.get(key);
            if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString() ||
                value.getAsString().isBlank()) {
                throw new IllegalArgumentException("actor field must be non-empty text '" + key + "': " + id);
            }
        }
        String role = parameters.get("actor_role").getAsString();
        if (!List.of("enemy", "master", "mentor", "ally").contains(role)) {
            throw new IllegalArgumentException("unsupported actor role '" + role + "': " + id);
        }
        String era = parameters.has("visual_era") ? parameters.get("visual_era").getAsString() : "z";
        if (!List.of("classic", "z", "gt", "super").contains(era)) {
            throw new IllegalArgumentException("unsupported actor visual era: " + id);
        }
        JsonElement hostile = parameters.get("hostile");
        if (hostile == null || !hostile.isJsonPrimitive() || !hostile.getAsJsonPrimitive().isBoolean()) {
            throw new IllegalArgumentException("actor hostile must be boolean: " + id);
        }
        boolean isHostile = hostile.getAsBoolean();
        if ((role.equals("enemy") && !isHostile) || (!role.equals("enemy") && isHostile)) {
            throw new IllegalArgumentException("actor role and hostile flag disagree: " + id);
        }
        for (String key : List.of("max_health", "attack_damage", "movement_speed", "follow_range", "armor")) {
            JsonElement value = parameters.get(key);
            if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
                throw new IllegalArgumentException("actor field must be numeric '" + key + "': " + id);
            }
            double number = value.getAsDouble();
            if (!Double.isFinite(number) || number < 0.0D) {
                throw new IllegalArgumentException("actor field must be finite and non-negative '" + key + "': " + id);
            }
        }
        if (parameters.get("max_health").getAsDouble() <= 0.0D ||
            parameters.get("movement_speed").getAsDouble() <= 0.0D ||
            parameters.get("follow_range").getAsDouble() <= 0.0D) {
            throw new IllegalArgumentException("actor health, movement speed and follow range must be positive: " + id);
        }
        JsonElement features = parameters.get("visual_features");
        if (features == null || !features.isJsonArray() || features.getAsJsonArray().isEmpty()) {
            throw new IllegalArgumentException("actor visual_features must be a non-empty array: " + id);
        }
        for (JsonElement feature : features.getAsJsonArray()) {
            if (!feature.isJsonPrimitive() || !feature.getAsJsonPrimitive().isString() || feature.getAsString().isBlank()) {
                throw new IllegalArgumentException("actor visual feature must be non-empty text: " + id);
            }
        }
        if (role.equals("master") || role.equals("mentor")) {
            requireLong(parameters, "training_units", id, true);
            requireLong(parameters, "training_cost", id, true);
            requireLong(parameters, "minimum_power", id, false);
            JsonElement stat = parameters.get("training_stat");
            if (stat == null || !stat.isJsonPrimitive() || !stat.getAsJsonPrimitive().isString() ||
                !List.of("strength", "dexterity", "constitution", "willpower", "mind", "concentration").contains(stat.getAsString())) {
                throw new IllegalArgumentException("master training_stat is invalid: " + id);
            }
        }
    }

    private static void requireLong(JsonObject parameters, String key, ResourceLocation id, boolean positive) {
        JsonElement value = parameters.get(key);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException("actor field must be a long '" + key + "': " + id);
        }
        long number = value.getAsLong();
        if (number < 0L || positive && number == 0L) {
            throw new IllegalArgumentException("actor field has invalid long value '" + key + "': " + id);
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
