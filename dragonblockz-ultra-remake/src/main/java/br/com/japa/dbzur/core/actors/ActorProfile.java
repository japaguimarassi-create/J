package br.com.japa.dbzur.core.actors;

import br.com.japa.dbzur.DragonBlockZUltraRemake;
import br.com.japa.dbzur.core.content.MechanicDefinition;
import br.com.japa.dbzur.core.content.MechanicsCatalog;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record ActorProfile(
    String id,
    String displayName,
    String actorRole,
    String faction,
    String raceFamily,
    String modelProfile,
    boolean hostile,
    double maxHealth,
    double attackDamage,
    double movementSpeed,
    double followRange,
    double armor,
    String dialogue,
    String visualEra,
    List<String> visualFeatures,
    String trainingStat,
    long trainingUnits,
    long trainingCost,
    long minimumPower
) {
    public ActorProfile {
        visualFeatures = List.copyOf(visualFeatures);
        trainingStat = trainingStat == null ? "" : trainingStat;
    }

    public static Optional<ActorProfile> find(String id) {
        if (id == null || id.isBlank()) return Optional.empty();
        ResourceLocation key = ResourceLocation.tryParse(DragonBlockZUltraRemake.MOD_ID + ":" + id);
        if (key == null) return Optional.empty();
        MechanicDefinition definition = MechanicsCatalog.find("actors", key);
        return definition == null ? Optional.empty() : Optional.of(fromDefinition(id, definition));
    }

    public static ActorProfile fromDefinition(String id, MechanicDefinition definition) {
        JsonObject parameters = definition.parameters();
        JsonArray array = parameters.getAsJsonArray("visual_features");
        List<String> features = new ArrayList<>();
        for (JsonElement element : array) features.add(element.getAsString());
        String era = definition.stringValue("visual_era", "z");
        if (!List.of("classic", "z", "gt", "super").contains(era)) era = "z";
        return new ActorProfile(
            id,
            definition.name(),
            definition.stringValue("actor_role", "neutral"),
            definition.stringValue("faction", "neutral"),
            definition.stringValue("race_family", "human"),
            definition.stringValue("model_profile", "human"),
            parameters.get("hostile").getAsBoolean(),
            definition.doubleValue("max_health", 20.0D),
            definition.doubleValue("attack_damage", 1.0D),
            definition.doubleValue("movement_speed", 0.25D),
            definition.doubleValue("follow_range", 16.0D),
            definition.doubleValue("armor", 0.0D),
            definition.stringValue("dialogue", "This character has nothing to say."),
            era,
            features,
            definition.stringValue("training_stat", ""),
            definition.longValue("training_units", 1L),
            definition.longValue("training_cost", 0L),
            definition.longValue("minimum_power", 0L)
        );
    }

    public boolean hasFeature(String feature) { return visualFeatures.contains(feature); }
    public boolean isMaster() { return actorRole.equals("master") || actorRole.equals("mentor"); }
    public boolean isAlly() { return actorRole.equals("ally"); }
    public boolean isEnemy() { return actorRole.equals("enemy") && hostile; }

    public static ActorProfile fallback(String id) {
        return new ActorProfile(id, "Unknown Character", "neutral", "neutral", "human", "human", false,
            20.0D, 1.0D, 0.25D, 16.0D, 0.0D, "This character has no dialogue profile.",
            "z", List.of(), "", 1L, 0L, 0L);
    }
}
