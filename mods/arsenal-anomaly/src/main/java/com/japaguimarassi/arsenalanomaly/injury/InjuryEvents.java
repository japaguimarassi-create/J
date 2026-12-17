package com.japaguimarassi.arsenalanomaly.injury;

import com.japaguimarassi.arsenalanomaly.config.ArsenalConfig;
import com.japaguimarassi.arsenalanomaly.profile.EntityProfile;
import com.japaguimarassi.arsenalanomaly.profile.ProfileRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Locale;

public final class InjuryEvents {
    private static final ThreadLocal<WeaponImpact> ACTIVE_IMPACT = new ThreadLocal<>();

    public static void withWeaponImpact(LivingEntity target, BodyRegion region, Runnable action) {
        ACTIVE_IMPACT.set(new WeaponImpact(target, region));
        try {
            action.run();
        } finally {
            ACTIVE_IMPACT.remove();
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || event.getAmount() <= 0.0F) {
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
                ArsenalConfig.CRITICAL_BLEED_OUT_SECONDS.get()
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
                    Component.translatable(statusKey),
                    InjuryStorage.totalWounds(player)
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
