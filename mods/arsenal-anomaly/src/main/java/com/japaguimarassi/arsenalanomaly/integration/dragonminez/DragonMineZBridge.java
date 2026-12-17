package com.japaguimarassi.arsenalanomaly.integration.dragonminez;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class DragonMineZBridge {
    private static final String MOD_ID = "dragonminez";
    private static volatile Accessors accessors;

    private DragonMineZBridge() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    public static DragonMineZSnapshot readPlayer(Player player) {
        if (player == null || !isLoaded()) {
            return null;
        }

        try {
            Accessors api = accessors();
            Object capability = api.capabilityField().get(null);
            Object lazyOptional = api.getCapability().invoke(player, capability);
            Object stats = api.orElse().invoke(lazyOptional, new Object[]{null});
            if (stats == null) {
                return null;
            }

            Object character = api.getCharacter().invoke(stats);
            Object resources = api.getResources().invoke(stats);
            if (character == null || resources == null) {
                return null;
            }

            String race = String.valueOf(api.getRaceName().invoke(character));
            String form = String.valueOf(api.getActiveForm().invoke(character));
            float currentKi = ((Number) api.getCurrentEnergy().invoke(resources)).floatValue();
            float currentStamina = ((Number) api.getCurrentStamina().invoke(resources)).floatValue();
            float maximumKi = ((Number) api.getMaxEnergy().invoke(stats)).floatValue();
            float maximumStamina = ((Number) api.getMaxStamina().invoke(stats)).floatValue();

            return new DragonMineZSnapshot(race, form, currentKi, maximumKi, currentStamina, maximumStamina);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            return null;
        }
    }

    private static Accessors accessors() throws ReflectiveOperationException {
        Accessors current = accessors;
        if (current != null) {
            return current;
        }

        synchronized (DragonMineZBridge.class) {
            if (accessors != null) {
                return accessors;
            }

            Class<?> capabilityOwner = Class.forName("com.dragonminez.common.stats.StatsCapability");
            Field capabilityField = capabilityOwner.getField("INSTANCE");
            Method getCapability = LivingEntity.class.getMethod("getCapability", Capability.class);
            Class<?> lazyOptionalClass = Class.forName("net.minecraftforge.common.util.LazyOptional");
            Method orElse = lazyOptionalClass.getMethod("orElse", Object.class);

            Class<?> statsClass = Class.forName("com.dragonminez.common.stats.StatsData");
            Class<?> characterClass = Class.forName("com.dragonminez.common.stats.character.Character");
            Class<?> resourcesClass = Class.forName("com.dragonminez.common.stats.character.Resources");

            accessors = new Accessors(
                    capabilityField,
                    getCapability,
                    orElse,
                    statsClass.getMethod("getCharacter"),
                    statsClass.getMethod("getResources"),
                    statsClass.getMethod("getMaxEnergy"),
                    statsClass.getMethod("getMaxStamina"),
                    characterClass.getMethod("getRaceName"),
                    characterClass.getMethod("getActiveForm"),
                    resourcesClass.getMethod("getCurrentEnergy"),
                    resourcesClass.getMethod("getCurrentStamina")
            );
            return accessors;
        }
    }

    private record Accessors(
            Field capabilityField,
            Method getCapability,
            Method orElse,
            Method getCharacter,
            Method getResources,
            Method getMaxEnergy,
            Method getMaxStamina,
            Method getRaceName,
            Method getActiveForm,
            Method getCurrentEnergy,
            Method getCurrentStamina
    ) {
    }
}
