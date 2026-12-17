package com.japaguimarassi.arsenalanomaly.vengeance;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.japaguimarassi.arsenalanomaly.ArsenalAnomaly;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

public final class VengeanceReloadListener extends SimpleJsonResourceReloadListener {
    public VengeanceReloadListener() {
        super(new Gson(), "vengeance_profiles");
    }

    @Override
    protected void apply(
            Map<ResourceLocation, JsonElement> resources,
            ResourceManager resourceManager,
            ProfilerFiller profiler
    ) {
        Map<ResourceLocation, VengeanceRule> loaded = new HashMap<>();
        resources.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(ResourceLocation::toString)))
                .forEach(entry -> {
                    try {
                        JsonObject json = GsonHelper.convertToJsonObject(entry.getValue(), "vengeance profile");
                        ResourceLocation source = ResourceLocation.tryParse(GsonHelper.getAsString(json, "source"));
                        ResourceLocation replacement = ResourceLocation.tryParse(
                                GsonHelper.getAsString(json, "replacement")
                        );
                        VengeanceRule rule = new VengeanceRule(source, replacement);
                        if (loaded.put(source, rule) != null) {
                            ArsenalAnomaly.LOGGER.warn(
                                    "Multiple vengeance profiles target {}; the lexically later profile wins",
                                    source
                            );
                        }
                    } catch (RuntimeException exception) {
                        ArsenalAnomaly.LOGGER.error(
                                "Invalid Arsenal Anomaly vengeance profile at {}",
                                entry.getKey(),
                                exception
                        );
                    }
                });

        VengeanceRegistry.replaceDatapackRules(loaded);
        ArsenalAnomaly.LOGGER.info("Loaded {} Arsenal Anomaly vengeance profiles", loaded.size());
    }
}
