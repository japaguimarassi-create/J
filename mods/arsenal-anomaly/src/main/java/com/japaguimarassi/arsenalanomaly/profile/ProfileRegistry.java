package com.japaguimarassi.arsenalanomaly.profile;

import com.japaguimarassi.arsenalanomaly.ArsenalAnomaly;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ProfileRegistry {
    private static final Map<ResourceLocation, EntityProfile> PROFILES = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, EntityProfile> DATAPACK_PROFILES = new ConcurrentHashMap<>();
    private static final List<EntityProfileProvider> PROVIDERS = new CopyOnWriteArrayList<>();
    private static final EntityProfile VANILLA_HUMANOID =
            new EntityProfile("arsenalanomaly:vanilla_humanoid", true, true, 0.0, false);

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
        EntityProfile arsenalHuman = new EntityProfile("arsenalanomaly:human_faction_npc", true, true, 0.0, false);
        register(new ResourceLocation("arsenalanomaly", "bandit"), arsenalHuman);
        register(new ResourceLocation("arsenalanomaly", "police"), arsenalHuman);
    }

    private static void registerVanillaHumanoid(String path) {
        register(new ResourceLocation("minecraft", path), VANILLA_HUMANOID);
    }

    public static void register(ResourceLocation entityTypeId, EntityProfile profile) {
        if (entityTypeId != null && profile != null) {
            PROFILES.put(entityTypeId, profile);
        }
    }

    public static void replaceDatapackProfiles(Map<ResourceLocation, EntityProfile> profiles) {
        DATAPACK_PROFILES.clear();
        DATAPACK_PROFILES.putAll(profiles);
    }

    public static void registerProvider(EntityProfileProvider provider) {
        if (provider != null && !PROVIDERS.contains(provider)) {
            PROVIDERS.add(provider);
        }
    }

    public static void unregisterProvider(EntityProfileProvider provider) {
        PROVIDERS.remove(provider);
    }

    public static EntityProfile resolve(LivingEntity entity) {
        for (EntityProfileProvider provider : PROVIDERS) {
            try {
                Optional<EntityProfile> profile = provider.getProfile(entity);
                if (profile != null && profile.isPresent()) {
                    return profile.get();
                }
            } catch (RuntimeException exception) {
                ArsenalAnomaly.LOGGER.warn("Entity profile provider failed; continuing with fallback resolution", exception);
            }
        }

        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        return id == null ? EntityProfile.unknown() : resolve(id);
    }

    public static EntityProfile resolve(ResourceLocation entityTypeId) {
        if (entityTypeId == null) {
            return EntityProfile.unknown();
        }
        EntityProfile datapackProfile = DATAPACK_PROFILES.get(entityTypeId);
        if (datapackProfile != null) {
            return datapackProfile;
        }
        return PROFILES.getOrDefault(entityTypeId, EntityProfile.unknown());
    }

    public static boolean isSorcerer(ResourceLocation entityTypeId) {
        return entityTypeId != null && resolve(entityTypeId).sorcerer();
    }

    public static List<ResourceLocation> discoverSorcererEntityTypes() {
        List<ResourceLocation> discovered = new ArrayList<>();
        PROFILES.forEach((id, profile) -> {
            if (profile.sorcerer()) {
                discovered.add(id);
            }
        });
        DATAPACK_PROFILES.forEach((id, profile) -> {
            if (profile.sorcerer() && !discovered.contains(id)) {
                discovered.add(id);
            }
        });
        discovered.sort(Comparator.comparing(ResourceLocation::toString));
        return List.copyOf(discovered);
    }
}
