package com.japaguimarassi.arsenalanomaly.vengeance;

import com.japaguimarassi.arsenalanomaly.ArsenalAnomaly;
import com.japaguimarassi.arsenalanomaly.config.ArsenalConfig;
import com.japaguimarassi.arsenalanomaly.profile.ProfileRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

public final class VengeanceEvents {
    private static final String CONSEQUENCE_APPLIED_TAG = "arsenalanomaly_vengeance_applied";
    private static final String GENERATED_ENTITY_TAG = "arsenalanomaly_vengeance_generated";

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingDeath(LivingDeathEvent event) {
        LivingEntity source = event.getEntity();
        if (event.isCanceled()
                || !ArsenalConfig.VENGEANCE_ENABLED.get()
                || source.level().isClientSide
                || !(source.level() instanceof ServerLevel serverLevel)
                || source.getPersistentData().getBoolean(CONSEQUENCE_APPLIED_TAG)
                || source.getPersistentData().getBoolean(GENERATED_ENTITY_TAG)) {
            return;
        }

        ResourceLocation sourceId = ForgeRegistries.ENTITY_TYPES.getKey(source.getType());
        if (sourceId == null || !ProfileRegistry.isSorcerer(sourceId)) {
            return;
        }

        VengeanceRule rule = VengeanceRegistry.get(sourceId);
        if (rule == null) {
            return;
        }

        source.getPersistentData().putBoolean(CONSEQUENCE_APPLIED_TAG, true);
        EntityType<?> replacementType = ForgeRegistries.ENTITY_TYPES.getValue(rule.replacementEntity());
        if (replacementType == null) {
            ArsenalAnomaly.LOGGER.warn(
                    "Vengeance replacement {} for {} is not registered",
                    rule.replacementEntity(),
                    rule.sourceEntity()
            );
            return;
        }

        Entity replacement = replacementType.create(serverLevel);
        if (!(replacement instanceof LivingEntity)) {
            ArsenalAnomaly.LOGGER.warn(
                    "Vengeance replacement {} is not a living entity",
                    rule.replacementEntity()
            );
            return;
        }

        replacement.getPersistentData().putBoolean(GENERATED_ENTITY_TAG, true);
        replacement.setCustomName(source.getCustomName());
        replacement.setCustomNameVisible(source.isCustomNameVisible());

        if (!placeSafely(serverLevel, replacement, source)) {
            ArsenalAnomaly.LOGGER.warn(
                    "Could not find a safe loaded spawn position for vengeance replacement {}",
                    rule.replacementEntity()
            );
            return;
        }

        if (!serverLevel.addFreshEntity(replacement)) {
            ArsenalAnomaly.LOGGER.warn(
                    "Failed to add vengeance replacement {} to the world",
                    rule.replacementEntity()
            );
        }
    }

    private static boolean placeSafely(ServerLevel level, Entity replacement, LivingEntity source) {
        BlockPos origin = BlockPos.containing(source.getX(), source.getY(), source.getZ());
        int[][] offsets = {
                {0, 0, 0}, {0, 1, 0}, {0, 2, 0},
                {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1},
                {1, 1, 0}, {-1, 1, 0}, {0, 1, 1}, {0, 1, -1},
                {2, 0, 0}, {-2, 0, 0}, {0, 0, 2}, {0, 0, -2}
        };

        for (int[] offset : offsets) {
            BlockPos candidate = origin.offset(offset[0], offset[1], offset[2]);
            if (!level.hasChunkAt(candidate)
                    || !level.getFluidState(candidate).isEmpty()
                    || !level.getFluidState(candidate.above()).isEmpty()
                    || !level.getBlockState(candidate.below())
                    .isFaceSturdy(level, candidate.below(), Direction.UP)) {
                continue;
            }

            replacement.moveTo(
                    candidate.getX() + 0.5,
                    candidate.getY(),
                    candidate.getZ() + 0.5,
                    source.getYRot(),
                    0.0F
            );
            if (level.noCollision(replacement)) {
                return true;
            }
        }
        return false;
    }
}
