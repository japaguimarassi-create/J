package com.japaguimarassi.arsenalanomaly.vengeance;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class VengeanceRegistry {
    private static volatile Map<ResourceLocation, VengeanceRule> datapackRules = Map.of();

    private VengeanceRegistry() {
    }

    public static VengeanceRule get(ResourceLocation sourceEntity) {
        return sourceEntity == null ? null : datapackRules.get(sourceEntity);
    }

    public static void replaceDatapackRules(Map<ResourceLocation, VengeanceRule> rules) {
        datapackRules = Map.copyOf(rules);
    }

    public static int size() {
        return datapackRules.size();
    }
}
