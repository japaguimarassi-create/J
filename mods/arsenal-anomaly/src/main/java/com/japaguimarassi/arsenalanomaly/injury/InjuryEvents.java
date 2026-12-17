package com.japaguimarassi.arsenalanomaly.injury;

import com.japaguimarassi.arsenalanomaly.config.ArsenalConfig;
import com.japaguimarassi.arsenalanomaly.profile.EntityProfile;
import com.japaguimarassi.arsenalanomaly.profile.ProfileRegistry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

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
        if (current.bleedingPerSecond() <= 0.0) {
            return;
        }

        InjuryStorage.write(entity, InjuryRules.tick(
                current,
                1.0,
                ArsenalConfig.INCAPACITATION_BLOOD_THRESHOLD.get(),
                ArsenalConfig.SHOCK_THRESHOLD.get()
        ));
    }

    private record WeaponImpact(LivingEntity target, BodyRegion region) {
    }
}
