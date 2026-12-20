package com.japaguimarassi.arsenalanomaly.injury;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

public final class InjuryStorage {
    private static final String ROOT_KEY = "arsenalanomaly_injury";
    private static final String WOUNDS_KEY = "arsenalanomaly_wounds";

    private InjuryStorage() {
    }

    public static InjurySnapshot read(LivingEntity entity) {
        CompoundTag root = entity.getPersistentData();
        if (!root.contains(ROOT_KEY, CompoundTag.TAG_COMPOUND)) {
            return InjurySnapshot.healthy();
        }

        CompoundTag data = root.getCompound(ROOT_KEY);
        ConsciousnessState consciousness;
        try {
            consciousness = ConsciousnessState.valueOf(data.getString("consciousness"));
        } catch (IllegalArgumentException exception) {
            consciousness = ConsciousnessState.CONSCIOUS;
        }

        double blood = data.contains("blood", CompoundTag.TAG_DOUBLE) ? data.getDouble("blood") : 100.0;
        double bleeding = data.contains("bleeding", CompoundTag.TAG_DOUBLE) ? data.getDouble("bleeding") : 0.0;
        double shock = data.contains("shock", CompoundTag.TAG_DOUBLE) ? data.getDouble("shock") : 0.0;
        return new InjurySnapshot(blood, bleeding, shock, consciousness);
    }

    public static void write(LivingEntity entity, InjurySnapshot snapshot) {
        CompoundTag data = new CompoundTag();
        data.putDouble("blood", snapshot.blood());
        data.putDouble("bleeding", snapshot.bleedingPerSecond());
        data.putDouble("shock", snapshot.shock());
        data.putString("consciousness", snapshot.consciousness().name());
        entity.getPersistentData().put(ROOT_KEY, data);
    }

    public static void addWound(LivingEntity entity, BodyRegion region, WoundSeverity severity) {
        if (region == null || severity == null) {
            return;
        }
        int points = switch (severity) {
            case MINOR -> 1;
            case MODERATE -> 2;
            case SEVERE -> 3;
            case CRITICAL -> 4;
        };
        CompoundTag wounds = entity.getPersistentData().getCompound(WOUNDS_KEY);
        int current = wounds.getInt(region.name());
        wounds.putInt(region.name(), Math.min(10, current + points));
        entity.getPersistentData().put(WOUNDS_KEY, wounds);
    }

    public static int woundLevel(LivingEntity entity, BodyRegion region) {
        if (region == null) {
            return 0;
        }
        return Math.max(0, Math.min(10,
                entity.getPersistentData().getCompound(WOUNDS_KEY).getInt(region.name())));
    }

    public static int totalWounds(LivingEntity entity) {
        CompoundTag wounds = entity.getPersistentData().getCompound(WOUNDS_KEY);
        int total = 0;
        for (BodyRegion region : BodyRegion.values()) {
            total += Math.max(0, wounds.getInt(region.name()));
        }
        return total;
    }

    public static void reduceWounds(LivingEntity entity, int points) {
        if (points <= 0) {
            return;
        }
        CompoundTag wounds = entity.getPersistentData().getCompound(WOUNDS_KEY);
        for (int remaining = points; remaining > 0; remaining--) {
            BodyRegion mostSevere = null;
            int highest = 0;
            for (BodyRegion region : BodyRegion.values()) {
                int level = wounds.getInt(region.name());
                if (level > highest) {
                    highest = level;
                    mostSevere = region;
                }
            }
            if (mostSevere == null) {
                break;
            }
            wounds.putInt(mostSevere.name(), highest - 1);
        }
        entity.getPersistentData().put(WOUNDS_KEY, wounds);
    }

    public static void clearWounds(LivingEntity entity) {
        entity.getPersistentData().remove(WOUNDS_KEY);
    }
}
