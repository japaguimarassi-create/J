package com.japaguimarassi.arsenalanomaly.injury;

import com.japaguimarassi.arsenalanomaly.config.ArsenalConfig;
import com.japaguimarassi.arsenalanomaly.profile.EntityProfile;
import com.japaguimarassi.arsenalanomaly.profile.ProfileRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Locale;

public final class InjuryEvents {
    private static final ThreadLocal<WeaponImpact> ACTIVE_IMPACT = new ThreadLocal<>();
    private static final String INCAPACITATED_SINCE_TAG = "arsenalanomaly_incapacitated_since";
    private static final String EXTRACTION_RETRY_TAG = "arsenalanomaly_extraction_retry";

    public static void withWeaponImpact(LivingEntity target, BodyRegion region, Runnable action) {
        WeaponImpact previous = ACTIVE_IMPACT.get();
        ACTIVE_IMPACT.set(new WeaponImpact(target, region));
        try {
            action.run();
        } finally {
            if (previous == null) {
                ACTIVE_IMPACT.remove();
            } else {
                ACTIVE_IMPACT.set(previous);
            }
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide
                || !Float.isFinite(event.getAmount())
                || event.getAmount() <= 0.0F) {
            return;
        }

        EntityProfile profile = ProfileRegistry.resolve(entity);
        if (!profile.supportsBleeding()) {
            return;
        }

        WeaponImpact impact = ACTIVE_IMPACT.get();
        BodyRegion region = impact != null && impact.target() == entity
                ? impact.region()
                : BodyRegion.GENERIC;
        InjurySnapshot current = InjuryStorage.read(entity);
        WoundSeverity severity = WoundSeverity.fromDamage(event.getAmount());
        InjurySnapshot updated = InjuryRules.applyWound(
                current,
                region,
                severity,
                profile.bleedingResistance(),
                ArsenalConfig.BLEEDING_MULTIPLIER.get(),
                ArsenalConfig.CRITICAL_BLEED_OUT_SECONDS.get(),
                ArsenalConfig.INCAPACITATION_BLOOD_THRESHOLD.get(),
                ArsenalConfig.SHOCK_THRESHOLD.get()
        );
        InjuryStorage.write(entity, updated);
        InjuryStorage.addWound(entity, region, severity);
    }

    @SubscribeEvent
    public void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || entity.tickCount % 20 != 0) {
            return;
        }

        EntityProfile profile = ProfileRegistry.resolve(entity);
        if (!profile.supportsBleeding()) {
            return;
        }

        InjurySnapshot current = InjuryStorage.read(entity);
        current = InjuryRules.tick(
                current,
                1.0,
                ArsenalConfig.INCAPACITATION_BLOOD_THRESHOLD.get(),
                ArsenalConfig.SHOCK_THRESHOLD.get()
        );
        InjuryStorage.write(entity, current);

        if (entity instanceof ServerPlayer player) {
            long gameTime = entity.level().getGameTime();
            if (current.consciousness() == ConsciousnessState.INCAPACITATED) {
                var data = player.getPersistentData();
                if (!data.contains(INCAPACITATED_SINCE_TAG)) {
                    data.putLong(INCAPACITATED_SINCE_TAG, gameTime);
                }
                long since = data.getLong(INCAPACITATED_SINCE_TAG);
                long retryAt = data.getLong(EXTRACTION_RETRY_TAG);
                long delay = ArsenalConfig.SAFE_EXTRACTION_DELAY_SECONDS.get() * 20L;
                if (ArsenalConfig.SAFE_EXTRACTION_ENABLED.get()
                        && gameTime >= retryAt
                        && gameTime - since >= delay) {
                    if (extractToSafeLocation(player, current)) {
                        return;
                    }
                    data.putLong(EXTRACTION_RETRY_TAG, gameTime + 600L);
                }
            } else {
                player.getPersistentData().remove(INCAPACITATED_SINCE_TAG);
                player.getPersistentData().remove(EXTRACTION_RETRY_TAG);
            }
        }

        if (current.blood() <= 0.0 && ArsenalConfig.BLEED_OUT_CAUSES_DEATH.get()) {
            entity.hurt(entity.damageSources().generic(), Math.max(1.0F, entity.getHealth() + 1.0F));
            return;
        }

        if (entity instanceof Player player
                && ArsenalConfig.INJURY_ACTIONBAR_ENABLED.get()
                && entity.tickCount % 40 == 0
                && (current.blood() < 100.0
                || current.bleedingPerSecond() > 0.0
                || current.shock() > 0.0
                || current.consciousness() == ConsciousnessState.INCAPACITATED)) {
            String statusKey = current.consciousness() == ConsciousnessState.INCAPACITATED
                    ? "hud.arsenalanomaly.incapacitated"
                    : "hud.arsenalanomaly.conscious";
            player.displayClientMessage(Component.translatable(
                    "hud.arsenalanomaly.injury",
                    Math.round(current.blood()),
                    String.format(Locale.ROOT, "%.2f", current.bleedingPerSecond()),
                    Math.round(current.shock() * 100.0),
                    InjuryStorage.totalWounds(player),
                    Component.translatable(statusKey)
            ), true);
        }

        if (current.consciousness() == ConsciousnessState.INCAPACITATED) {
            enforceDownedState(entity);
        } else if (Math.max(
                Math.max(InjuryStorage.woundLevel(entity, BodyRegion.LEFT_LEG),
                        InjuryStorage.woundLevel(entity, BodyRegion.RIGHT_LEG)),
                Math.max(InjuryStorage.woundLevel(entity, BodyRegion.LEFT_THIGH),
                        InjuryStorage.woundLevel(entity, BodyRegion.RIGHT_THIGH))
        ) >= 3) {
            int legTrauma = Math.max(
                    Math.max(InjuryStorage.woundLevel(entity, BodyRegion.LEFT_LEG),
                            InjuryStorage.woundLevel(entity, BodyRegion.RIGHT_LEG)),
                    Math.max(InjuryStorage.woundLevel(entity, BodyRegion.LEFT_THIGH),
                            InjuryStorage.woundLevel(entity, BodyRegion.RIGHT_THIGH))
            );
            entity.addEffect(new MobEffectInstance(
                    MobEffects.MOVEMENT_SLOWDOWN, 30, legTrauma >= 6 ? 1 : 0, false, false, true
            ));
        }
    }


    private static boolean extractToSafeLocation(ServerPlayer player, InjurySnapshot current) {
        ServerLevel currentLevel = player.serverLevel();
        ServerLevel destinationLevel = null;
        BlockPos destination = null;
        float destinationYaw = player.getYRot();

        if (player.getRespawnPosition() != null) {
            ServerLevel bedLevel = currentLevel.getServer().getLevel(player.getRespawnDimension());
            if (bedLevel != null) {
                destination = findSafePosition(bedLevel, player, player.getRespawnPosition());
                if (destination != null) {
                    destinationLevel = bedLevel;
                    destinationYaw = player.getRespawnAngle();
                }
            }
        }

        if (destination == null) {
            destination = findSafePosition(currentLevel, player, currentLevel.getSharedSpawnPos());
            destinationLevel = currentLevel;
            destinationYaw = player.getYRot();
        }

        if (destination == null || destinationLevel == null) {
            return false;
        }

        player.teleportTo(
                destinationLevel,
                destination.getX() + 0.5,
                destination.getY(),
                destination.getZ() + 0.5,
                destinationYaw,
                0.0F
        );

        InjuryStorage.write(player, InjuryRules.recover(current, ArsenalConfig.SAFE_EXTRACTION_BLOOD.get()));
        InjuryStorage.clearWounds(player);
        player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        player.removeEffect(MobEffects.WEAKNESS);
        player.setHealth(Math.max(player.getHealth(), player.getMaxHealth() * 0.25F));
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0.0F;
        player.getPersistentData().remove(INCAPACITATED_SINCE_TAG);
        player.getPersistentData().remove(EXTRACTION_RETRY_TAG);
        player.displayClientMessage(Component.translatable("message.arsenalanomaly.safe_extraction"), true);
        return true;
    }

    private static BlockPos findSafePosition(ServerLevel level, ServerPlayer player, BlockPos origin) {
        for (int radius = 0; radius <= 8; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
                        continue;
                    }
                    for (int dy = -1; dy <= 2; dy++) {
                        BlockPos feet = origin.offset(dx, dy, dz);
                        BlockPos floor = feet.below();
                        if (!level.hasChunkAt(feet)
                                || !level.hasChunkAt(feet.above())
                                || !level.getFluidState(feet).isEmpty()
                                || !level.getFluidState(feet.above()).isEmpty()
                                || !level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)) {
                            continue;
                        }

                        double x = feet.getX() + 0.5;
                        double y = feet.getY();
                        double z = feet.getZ() + 0.5;
                        AABB box = player.getBoundingBox().move(
                                x - player.getX(),
                                y - player.getY(),
                                z - player.getZ()
                        );
                        if (!level.getWorldBorder().isWithinBounds(box) || !level.noCollision(player, box)) {
                            continue;
                        }
                        if (!level.getEntitiesOfClass(
                                Monster.class,
                                box.inflate(8.0, 3.0, 8.0),
                                Monster::isAlive
                        ).isEmpty()) {
                            continue;
                        }
                        return feet;
                    }
                }
            }
        }
        return null;
    }

    private static void enforceDownedState(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 4, false, false, true));
        entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 30, 4, false, false, true));
        if (entity instanceof Player) {
            entity.setSprinting(false);
            entity.setDeltaMovement(entity.getDeltaMovement().x * 0.15, entity.getDeltaMovement().y,
                    entity.getDeltaMovement().z * 0.15);
        } else if (entity instanceof Mob mob) {
            mob.getNavigation().stop();
        }
    }

    private record WeaponImpact(LivingEntity target, BodyRegion region) {
    }
}
