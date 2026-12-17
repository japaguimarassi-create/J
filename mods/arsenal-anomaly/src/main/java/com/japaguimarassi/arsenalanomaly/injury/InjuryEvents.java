package com.japaguimarassi.arsenalanomaly.injury;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class InjuryEvents {
    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || event.getAmount() <= 0.0F) {
            return;
        }

        InjurySnapshot current = InjuryStorage.read(entity);
        WoundSeverity severity = WoundSeverity.fromDamage(event.getAmount());
        InjurySnapshot updated = InjuryRules.applyWound(current, BodyRegion.GENERIC, severity);
        InjuryStorage.write(entity, updated);
    }

    @SubscribeEvent
    public void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || entity.tickCount % 20 != 0) {
            return;
        }

        InjurySnapshot current = InjuryStorage.read(entity);
        if (current.bleedingPerSecond() <= 0.0) {
            return;
        }

        InjuryStorage.write(entity, InjuryRules.tick(current, 1.0));
    }
}
