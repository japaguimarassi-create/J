package com.japaguimarassi.arsenalanomaly.injury;

public final class InjuryRulesTest {
    private InjuryRulesTest() {
    }

    public static void run() {
        bloodNeverExceedsBounds();
        criticalWoundsInCriticalRegionsCauseRapidBleeding();
        criticalRegionsBleedOutWithinOneMinute();
        configuredCriticalBleedOutWindowIsRespected();
        criticalBleedOutWindowAccountsForResistanceAndMultiplier();
        nonHumanoidAnatomyUsesGenericRegion();
        lateralHitMappingResolvesLeftAndRightLimbs();
        lowBloodCausesIncapacitation();
        bleedingResistanceReducesBloodLoss();
        bedRecoveryStopsBleedingAndRestoresConsciousness();
        configuredBloodThresholdWorksWithoutBleeding();
        medicalTreatmentReducesBleedingAndCanRestoreConsciousness();
        incompleteTreatmentDoesNotForceConsciousness();
        configuredImpactThresholdsAreRespected();
        zeroShockThresholdDisablesShockIncapacitation();
        verticalOnlyMappingDoesNotInventAHitSide();
        centeredLowerBodyHitsDoNotDefaultToTheRight();
    }

    private static void bloodNeverExceedsBounds() {
        InjurySnapshot snapshot = new InjurySnapshot(140.0, -2.0, 2.0, null);
        require(snapshot.blood() == 100.0, "Blood must clamp to 100");
        require(snapshot.bleedingPerSecond() == 0.0, "Bleeding cannot be negative");
        require(snapshot.shock() == 1.0, "Shock must clamp to 1");
        require(snapshot.consciousness() == ConsciousnessState.CONSCIOUS, "Null state must default safely");
    }

    private static void criticalWoundsInCriticalRegionsCauseRapidBleeding() {
        InjurySnapshot wounded = InjuryRules.applyWound(
                InjurySnapshot.healthy(), BodyRegion.HEAD, WoundSeverity.CRITICAL
        );
        InjurySnapshot afterFortySeconds = InjuryRules.tick(wounded, 40.0);
        require(afterFortySeconds.blood() <= 0.0,
                "A critical-region critical wound must exhaust the 100-point reserve within 60 seconds");
    }

    private static void criticalRegionsBleedOutWithinOneMinute() {
        InjurySnapshot wounded = InjuryRules.applyWound(
                InjurySnapshot.healthy(), BodyRegion.NECK, WoundSeverity.MODERATE
        );
        require(InjuryRules.tick(wounded, 60.0).blood() <= 0.0,
                "A critical body-region wound must exhaust the 100-point reserve within one minute");
    }

    private static void configuredCriticalBleedOutWindowIsRespected() {
        InjurySnapshot wounded = InjuryRules.applyWound(
                InjurySnapshot.healthy(), BodyRegion.HEAD, WoundSeverity.MINOR, 0.0, 1.0, 30
        );
        require(InjuryRules.tick(wounded, 30.0).blood() <= 0.0,
                "A configured 30-second critical bleed-out window must be respected");
    }


    private static void criticalBleedOutWindowAccountsForResistanceAndMultiplier() {
        InjurySnapshot wounded = InjuryRules.applyWound(
                InjurySnapshot.healthy(), BodyRegion.HEAD, WoundSeverity.MINOR, 0.4, 1.5, 30
        );
        require(InjuryRules.tick(wounded, 29.9).blood() > 0.0,
                "The configured critical bleed-out window must not expire early");
        require(InjuryRules.tick(wounded, 30.0).blood() <= 0.0,
                "The configured critical bleed-out window must hold under resistance and multipliers");
    }

    private static void nonHumanoidAnatomyUsesGenericRegion() {
        require(InjuryRules.resolveRegion(0.95, false) == BodyRegion.GENERIC,
                "Unknown non-humanoid anatomy must not receive guessed critical zones");
        require(InjuryRules.resolveRegion(Double.NaN, true) == BodyRegion.GENERIC,
                "Invalid hit position must fall back to generic damage");
    }


    private static void lateralHitMappingResolvesLeftAndRightLimbs() {
        require(InjuryRules.resolveRegion(0.75, -0.85, true) == BodyRegion.LEFT_ARM,
                "An outer left upper-body impact must map to the left arm");
        require(InjuryRules.resolveRegion(0.75, 0.85, true) == BodyRegion.RIGHT_ARM,
                "An outer right upper-body impact must map to the right arm");
        require(InjuryRules.resolveRegion(0.18, -0.8, true) == BodyRegion.LEFT_LEG,
                "A left lower-leg impact must map to the left leg");
        require(InjuryRules.resolveRegion(0.05, 0.8, true) == BodyRegion.RIGHT_FOOT,
                "A right low impact must map to the right foot");
        require(InjuryRules.resolveRegion(0.42, -0.8, true) == BodyRegion.LEFT_HAND,
                "A low left arm impact must map to the left hand");
        require(InjuryRules.resolveRegion(0.42, 0.8, true) == BodyRegion.RIGHT_HAND,
                "A low right arm impact must map to the right hand");
    }

    private static void lowBloodCausesIncapacitation() {
        InjurySnapshot wounded = new InjurySnapshot(25.0, 0.0, 0.2, ConsciousnessState.CONSCIOUS);
        InjurySnapshot updated = InjuryRules.applyWound(wounded, BodyRegion.GENERIC, WoundSeverity.MINOR);
        require(updated.consciousness() == ConsciousnessState.INCAPACITATED,
                "Blood at or below 30 must cause incapacitation");
    }

    private static void bleedingResistanceReducesBloodLoss() {
        InjurySnapshot wounded = InjuryRules.applyWound(
                InjurySnapshot.healthy(), BodyRegion.GENERIC, WoundSeverity.SEVERE, 0.5
        );
        require(Math.abs(wounded.bleedingPerSecond() - 0.325) < 0.000001,
                "50 percent resistance must halve bleeding intensity");
    }

    private static void configuredBloodThresholdWorksWithoutBleeding() {
        InjurySnapshot injured = new InjurySnapshot(40.0, 0.0, 0.0, ConsciousnessState.CONSCIOUS);
        InjurySnapshot updated = InjuryRules.tick(injured, 1.0, 50.0, 0.75);
        require(updated.consciousness() == ConsciousnessState.INCAPACITATED,
                "Configured blood threshold must apply even when bleeding has stopped");
    }

    private static void bedRecoveryStopsBleedingAndRestoresConsciousness() {
        InjurySnapshot wounded = new InjurySnapshot(12.0, 2.5, 0.9, ConsciousnessState.INCAPACITATED);
        InjurySnapshot recovered = InjuryRules.recover(wounded, 65.0);
        require(recovered.blood() == 65.0, "Bed recovery must restore the configured blood reserve");
        require(recovered.bleedingPerSecond() == 0.0, "Bed recovery must stop bleeding");
        require(recovered.shock() == 0.0, "Bed recovery must clear shock");
        require(recovered.consciousness() == ConsciousnessState.CONSCIOUS,
                "Bed recovery must restore consciousness");
    }


    private static void medicalTreatmentReducesBleedingAndCanRestoreConsciousness() {
        InjurySnapshot wounded = new InjurySnapshot(18.0, 4.0, 0.9, ConsciousnessState.INCAPACITATED);
        InjurySnapshot treated = InjuryRules.treat(wounded, 1.0, 30.0, 0.35, 30.0, 0.75);
        require(treated.bleedingPerSecond() == 0.0, "A first-aid kit must stop active bleeding");
        require(treated.blood() == 48.0, "A first-aid kit must restore its configured blood amount");
        require(treated.shock() < 0.75, "A first-aid kit must reduce shock");
        require(treated.consciousness() == ConsciousnessState.CONSCIOUS,
                "A patient above both recovery thresholds must regain consciousness");
    }

    private static void incompleteTreatmentDoesNotForceConsciousness() {
        InjurySnapshot wounded = new InjurySnapshot(8.0, 3.0, 1.0, ConsciousnessState.INCAPACITATED);
        InjurySnapshot treated = InjuryRules.treat(wounded, 0.65, 4.0, 0.05, 30.0, 0.75);
        require(treated.consciousness() == ConsciousnessState.INCAPACITATED,
                "Minor treatment must not wake a patient below recovery thresholds");
        require(treated.bleedingPerSecond() > 0.0,
                "A bandage must reduce but not necessarily eliminate severe bleeding");
    }


    private static void configuredImpactThresholdsAreRespected() {
        InjurySnapshot injured = new InjurySnapshot(45.0, 0.0, 0.0, ConsciousnessState.CONSCIOUS);
        InjurySnapshot updated = InjuryRules.applyWound(
                injured, BodyRegion.GENERIC, WoundSeverity.MINOR,
                0.0, 1.0, 60, 50.0, 1.0
        );
        require(updated.consciousness() == ConsciousnessState.INCAPACITATED,
                "Impact-time incapacitation must use the configured blood threshold");
    }

    private static void zeroShockThresholdDisablesShockIncapacitation() {
        InjurySnapshot healthy = new InjurySnapshot(100.0, 0.0, 0.0, ConsciousnessState.CONSCIOUS);
        InjurySnapshot updated = InjuryRules.tick(healthy, 1.0, 30.0, 0.0);
        require(updated.consciousness() == ConsciousnessState.CONSCIOUS,
                "A zero shock threshold must disable shock-based incapacitation");
    }

    private static void verticalOnlyMappingDoesNotInventAHitSide() {
        require(InjuryRules.resolveRegion(0.75, true) == BodyRegion.CHEST,
                "A vertical-only upper-body impact must not be labeled as a left-arm hit");
        require(InjuryRules.resolveRegion(0.18, true) == BodyRegion.GENERIC,
                "A vertical-only lower-leg impact must not invent a side");
    }

    private static void centeredLowerBodyHitsDoNotDefaultToTheRight() {
        require(InjuryRules.resolveRegion(0.18, 0.0, true) == BodyRegion.GENERIC,
                "A centered lower-leg impact must remain generic instead of becoming a right-leg wound");
        require(InjuryRules.resolveRegion(0.28, 0.0, true) == BodyRegion.PELVIS,
                "A centered thigh-height impact must map to the pelvis, not an arbitrary thigh");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
