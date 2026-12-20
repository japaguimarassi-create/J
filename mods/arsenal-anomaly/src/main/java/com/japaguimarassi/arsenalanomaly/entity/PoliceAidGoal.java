package com.japaguimarassi.arsenalanomaly.entity;

import com.japaguimarassi.arsenalanomaly.config.ArsenalConfig;
import com.japaguimarassi.arsenalanomaly.effect.ModEffects;
import com.japaguimarassi.arsenalanomaly.injury.ConsciousnessState;
import com.japaguimarassi.arsenalanomaly.injury.InjuryRules;
import com.japaguimarassi.arsenalanomaly.injury.InjurySnapshot;
import com.japaguimarassi.arsenalanomaly.injury.InjuryStorage;
import com.japaguimarassi.arsenalanomaly.profile.ProfileRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.Comparator;
import java.util.EnumSet;

public final class PoliceAidGoal extends Goal {
    private static final String AID_COOLDOWN_TAG = "arsenalanomaly_police_aid_until";
    private final ArsenalNpc officer;
    private Player patient;
    private int nextSearchTick;

    public PoliceAidGoal(ArsenalNpc officer) {
        this.officer = officer;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (officer.getFaction() != Faction.POLICE || officer.tickCount < nextSearchTick) {
            return false;
        }

        long gameTime = officer.level().getGameTime();
        patient = officer.level().getEntitiesOfClass(
                        Player.class,
                        officer.getBoundingBox().inflate(24.0),
                        candidate -> candidate.isAlive()
                                && !candidate.isCreative()
                                && !candidate.isSpectator()
                                && InjuryStorage.read(candidate).consciousness() == ConsciousnessState.INCAPACITATED
                                && candidate.getPersistentData().getLong(AID_COOLDOWN_TAG) <= gameTime
                                && ProfileRegistry.resolve(candidate).supportsBleeding()
                ).stream()
                .min(Comparator.comparingDouble(officer::distanceToSqr))
                .orElse(null);
        return patient != null;
    }

    @Override
    public boolean canContinueToUse() {
        return patient != null
                && patient.isAlive()
                && InjuryStorage.read(patient).consciousness() == ConsciousnessState.INCAPACITATED
                && officer.distanceToSqr(patient) <= 576.0;
    }

    @Override
    public void start() {
        officer.getNavigation().moveTo(patient, 1.15);
    }

    @Override
    public void tick() {
        if (patient == null) {
            return;
        }

        officer.getLookControl().setLookAt(patient, 30.0F, 30.0F);
        if (officer.distanceToSqr(patient) > 6.25) {
            officer.getNavigation().moveTo(patient, 1.15);
            return;
        }

        InjurySnapshot current = InjuryStorage.read(patient);
        InjurySnapshot treated = InjuryRules.treat(current, 0.9, 24.0, 0.3,
                ArsenalConfig.INCAPACITATION_BLOOD_THRESHOLD.get(),
                ArsenalConfig.SHOCK_THRESHOLD.get());
        InjuryStorage.write(patient, treated);
        InjuryStorage.reduceWounds(patient, 3);
        patient.heal(4.0F);
        if (treated.consciousness() == ConsciousnessState.CONSCIOUS
                && current.consciousness() == ConsciousnessState.INCAPACITATED) {
            patient.removeEffect(ModEffects.INCAPACITATED.get());
            patient.removeEffect(ModEffects.LEG_INJURY.get());
        }
        patient.getPersistentData().putLong(AID_COOLDOWN_TAG, officer.level().getGameTime() + 200L);
        patient.displayClientMessage(Component.translatable("message.arsenalanomaly.police_aid"), true);
        officer.getNavigation().stop();
        patient = null;
        nextSearchTick = officer.tickCount + 100;
    }

    @Override
    public void stop() {
        officer.getNavigation().stop();
        patient = null;
    }
}