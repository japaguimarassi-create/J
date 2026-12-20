package com.japaguimarassi.arsenalanomaly.profile;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.japaguimarassi.arsenalanomaly.ArsenalAnomaly;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

public final class EntityProfileReloadListener extends SimpleJsonResourceReloadListener {
    public EntityProfileReloadListener() {
        super(new Gson(), "entity_profiles");
    }

    @Override
    protected void apply(
            Map<ResourceLocation, JsonElement> resources,
            ResourceManager resourceManager,
            ProfilerFiller profiler
    ) {
        Map<ResourceLocation, EntityProfile> loaded = new HashMap<>();

        resources.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(ResourceLocation::toString)))
                .forEach(entry -> {
                    try {
                        JsonObject json = GsonHelper.convertToJsonObject(entry.getValue(), "entity profile");
                        ResourceLocation entityId = ResourceLocation.tryParse(GsonHelper.getAsString(json, "entity"));
                        if (entityId == null) {
                            throw new IllegalArgumentException("Invalid entity resource location");
                        }
                        if (ForgeRegistries.ENTITY_TYPES.getValue(entityId) == null) {
                            throw new IllegalArgumentException("Entity type is not registered: " + entityId);
                        }

                        String profileId = GsonHelper.getAsString(json, "profile", entry.getKey().toString());
                        boolean humanoid = GsonHelper.getAsBoolean(json, "humanoidAnatomy", false);
                        boolean bleeding = GsonHelper.getAsBoolean(json, "supportsBleeding", false);
                        double resistance = GsonHelper.getAsDouble(json, "bleedingResistance", 0.0);
                        boolean sorcerer = GsonHelper.getAsBoolean(json, "sorcerer", false);

                        EntityProfile profile = new EntityProfile(profileId, humanoid, bleeding, resistance, sorcerer);
                        if (loaded.put(entityId, profile) != null) {
                            ArsenalAnomaly.LOGGER.warn("Multiple datapack profiles target {}; the lexically later profile wins", entityId);
                        }
                    } catch (RuntimeException exception) {
                        ArsenalAnomaly.LOGGER.error("Invalid Arsenal Anomaly entity profile at {}", entry.getKey(), exception);
                    }
                });

        ProfileRegistry.replaceDatapackProfiles(loaded);
        ArsenalAnomaly.LOGGER.info(
                "Loaded {} Arsenal Anomaly entity profiles; discovered {} sorcerer entity types",
                loaded.size(),
                ProfileRegistry.discoverSorcererEntityTypes().size()
        );
    }
}
