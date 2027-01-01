package com.japaguimarassi.arsenalanomaly.profile;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

import java.util.Optional;

@FunctionalInterface
public interface EntityProfileProvider {
    Optional<EntityProfile> getProfile(LivingEntity entity);

    default Optional<EntityProfile> getProfile(ResourceLocation entityTypeId) {
        return Optional.empty();
    }
}
