package com.japaguimarassi.arsenalanomaly.injury;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

public final class InjuryStorage {
    private static final String ROOT_KEY = "arsenalanomaly_injury";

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

        return new InjurySnapshot(
                data.getDouble("blood"),
                data.getDouble("bleeding"),
                data.getDouble("shock"),
                consciousness
        );
    }

    public static void write(LivingEntity entity, InjurySnapshot snapshot) {
        CompoundTag data = new CompoundTag();
        data.putDouble("blood", snapshot.blood());
        data.putDouble("bleeding", snapshot.bleedingPerSecond());
        data.putDouble("shock", snapshot.shock());
        data.putString("consciousness", snapshot.consciousness().name());
        entity.getPersistentData().put(ROOT_KEY, data);
    }
}
