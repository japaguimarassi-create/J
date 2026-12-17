package com.japaguimarassi.arsenalanomaly.profile;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ProfileRegistry {
    private static final Map<ResourceLocation, EntityProfile> PROFILES = new ConcurrentHashMap<>();

    private ProfileRegistry() {
    }

    public static void register(ResourceLocation entityTypeId, EntityProfile profile) {
        PROFILES.put(entityTypeId, profile);
    }

    public static EntityProfile resolve(LivingEntity entity) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        if (id == null) {
            return EntityProfile.unknown();
        }
        return PROFILES.getOrDefault(id, EntityProfile.unknown());
    }
}
