package com.japaguimarassi.arsenalanomaly.profile;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ProfileRegistry {
    private static final Map<ResourceLocation, EntityProfile> PROFILES = new ConcurrentHashMap<>();
    private static final EntityProfile VANILLA_HUMANOID =
            new EntityProfile("arsenalanomaly:vanilla_humanoid", true, true, 0.0);

    private ProfileRegistry() {
    }

    public static void registerDefaults() {
        registerVanillaHumanoid("player");
        registerVanillaHumanoid("villager");
        registerVanillaHumanoid("wandering_trader");
        registerVanillaHumanoid("witch");
        registerVanillaHumanoid("pillager");
        registerVanillaHumanoid("vindicator");
        registerVanillaHumanoid("evoker");
        registerVanillaHumanoid("illusioner");
        EntityProfile arsenalHuman = new EntityProfile("arsenalanomaly:human_faction_npc", true, true, 0.0);
        register(new ResourceLocation("arsenalanomaly", "bandit"), arsenalHuman);
        register(new ResourceLocation("arsenalanomaly", "police"), arsenalHuman);
    }

    private static void registerVanillaHumanoid(String path) {
        register(new ResourceLocation("minecraft", path), VANILLA_HUMANOID);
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
