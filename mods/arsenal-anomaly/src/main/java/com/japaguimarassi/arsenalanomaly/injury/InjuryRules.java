package com.japaguimarassi.arsenalanomaly.injury;

public final class InjuryRules {
    private InjuryRules() {
    }

    public static InjurySnapshot applyWound(
            InjurySnapshot state,
            BodyRegion region,
            WoundSeverity severity
    ) {
        return applyWound(state, region, severity, 0.0);
    }

    public static InjurySnapshot applyWound(
            InjurySnapshot state,
            BodyRegion region,
            WoundSeverity severity,
            double bleedingResistance
    ) {
        return applyWound(state, region, severity, bleedingResistance, 1.0, 60, 30.0, 0.75);
    }

    public static InjurySnapshot applyWound(
            InjurySnapshot state,
            BodyRegion region,
            WoundSeverity severity,
            double bleedingResistance,
            double bleedingMultiplier,
            int criticalBleedOutSeconds
    ) {
        return applyWound(
                state, region, severity, bleedingResistance, bleedingMultiplier,
                criticalBleedOutSeconds, 30.0, 0.75
        );
    }

    public static InjurySnapshot applyWound(
            InjurySnapshot state,
            BodyRegion region,
            WoundSeverity severity,
            double bleedingResistance,
            double bleedingMultiplier,
            int criticalBleedOutSeconds,
            double bloodThreshold,
            double shockThreshold
    ) {
        BodyRegion safeRegion = region == null ? BodyRegion.GENERIC : region;
        WoundSeverity safeSeverity = severity == null ? WoundSeverity.MINOR : severity;
        double regionMultiplier = safeRegion.isCritical() ? 1.25 : 1.0;
        double resistance = Double.isFinite(bleedingResistance)
                ? Math.max(0.0, Math.min(1.0, bleedingResistance))
                : 0.0;
        double multiplier = Double.isFinite(bleedingMultiplier)
                ? Math.max(0.0, Math.min(5.0, bleedingMultiplier))
                : 1.0;

        double baseBleeding = safeSeverity.bleedingPerSecond();
        double bleedingScale = regionMultiplier * (1.0 - resistance) * multiplier;
        if (safeRegion.isCritical() && bleedingScale > 0.0) {
            int safeSeconds = Math.max(1, Math.min(60, criticalBleedOutSeconds));
            baseBleeding = Math.max(baseBleeding, (100.0 / safeSeconds) / bleedingScale);
        }

        double bleeding = state.bleedingPerSecond() + baseBleeding * bleedingScale;
        double shock = Math.min(1.0, state.shock() + safeSeverity.shockAdded() * regionMultiplier);
        double safeBloodThreshold = Double.isFinite(bloodThreshold)
                ? Math.max(0.0, Math.min(100.0, bloodThreshold))
                : 30.0;
        double safeShockThreshold = Double.isFinite(shockThreshold)
                ? Math.max(0.0, Math.min(1.0, shockThreshold))
                : 0.75;
        ConsciousnessState consciousness = state.consciousness();

        if (state.blood() <= safeBloodThreshold
                || (safeShockThreshold > 0.0 && shock >= safeShockThreshold)) {
            consciousness = ConsciousnessState.INCAPACITATED;
        }

        return new InjurySnapshot(state.blood(), bleeding, shock, consciousness);
    }

    public static InjurySnapshot tick(InjurySnapshot state, double seconds) {
        return tick(state, seconds, 30.0, 0.75);
    }

    public static InjurySnapshot tick(
            InjurySnapshot state,
            double seconds,
            double bloodThreshold,
            double shockThreshold
    ) {
        if (!Double.isFinite(seconds) || seconds <= 0.0) {
            return state;
        }

        double elapsed = Math.min(seconds, 60.0);
        double bloodLost = Math.min(state.blood(), state.bleedingPerSecond() * elapsed);
        double blood = Math.max(0.0, state.blood() - bloodLost);
        double shock = Math.min(1.0, state.shock() + (bloodLost / 100.0) * 0.9);
        double safeBloodThreshold = Double.isFinite(bloodThreshold)
                ? Math.max(0.0, Math.min(100.0, bloodThreshold))
                : 30.0;
        double safeShockThreshold = Double.isFinite(shockThreshold)
                ? Math.max(0.0, Math.min(1.0, shockThreshold))
                : 0.75;
        ConsciousnessState consciousness = state.consciousness();

        if (blood <= safeBloodThreshold
                || (safeShockThreshold > 0.0 && shock >= safeShockThreshold)) {
            consciousness = ConsciousnessState.INCAPACITATED;
        }

        return new InjurySnapshot(blood, state.bleedingPerSecond(), shock, consciousness);
    }

    public static InjurySnapshot treat(
            InjurySnapshot state,
            double bleedingReduction,
            double restoredBlood,
            double shockReduction,
            double consciousnessBloodThreshold,
            double consciousnessShockThreshold
    ) {
        double bleedFactor = Double.isFinite(bleedingReduction)
                ? Math.max(0.0, Math.min(1.0, bleedingReduction))
                : 0.0;
        double bloodGain = Double.isFinite(restoredBlood)
                ? Math.max(0.0, Math.min(100.0, restoredBlood))
                : 0.0;
        double shockGain = Double.isFinite(shockReduction)
                ? Math.max(0.0, Math.min(1.0, shockReduction))
                : 0.0;
        double bloodThreshold = Double.isFinite(consciousnessBloodThreshold)
                ? Math.max(0.0, Math.min(100.0, consciousnessBloodThreshold))
                : 30.0;
        double shockThreshold = Double.isFinite(consciousnessShockThreshold)
                ? Math.max(0.0, Math.min(1.0, consciousnessShockThreshold))
                : 0.75;

        double blood = Math.min(100.0, state.blood() + bloodGain);
        double bleeding = state.bleedingPerSecond() * (1.0 - bleedFactor);
        double shock = Math.max(0.0, state.shock() - shockGain);
        ConsciousnessState consciousness = state.consciousness();
        boolean bloodRecovered = blood >= bloodThreshold;
        boolean shockRecovered = shockThreshold <= 0.0 || shock < shockThreshold;
        if (consciousness == ConsciousnessState.INCAPACITATED
                && bloodRecovered
                && shockRecovered) {
            consciousness = ConsciousnessState.CONSCIOUS;
        }
        return new InjurySnapshot(blood, bleeding, shock, consciousness);
    }

    public static InjurySnapshot recover(InjurySnapshot state, double restoredBlood) {
        double restored = Double.isFinite(restoredBlood)
                ? Math.max(1.0, Math.min(100.0, restoredBlood))
                : 65.0;
        return new InjurySnapshot(
                Math.max(state.blood(), restored),
                0.0,
                0.0,
                ConsciousnessState.CONSCIOUS
        );
    }

    public static BodyRegion resolveRegion(double normalizedHeight, boolean hasHumanoidAnatomy) {
        return resolveRegion(normalizedHeight, 0.0, hasHumanoidAnatomy);
    }

    public static BodyRegion resolveRegion(
            double normalizedHeight,
            double normalizedLateral,
            boolean hasHumanoidAnatomy
    ) {
        if (!hasHumanoidAnatomy || !Double.isFinite(normalizedHeight)) {
            return BodyRegion.GENERIC;
        }

        double height = Math.max(0.0, Math.min(1.0, normalizedHeight));
        double lateral = Double.isFinite(normalizedLateral)
                ? Math.max(-1.0, Math.min(1.0, normalizedLateral))
                : 0.0;
        boolean left = lateral < 0.0;
        boolean outerSide = Math.abs(lateral) >= 0.58;

        if (height >= 0.86) return BodyRegion.HEAD;
        if (height >= 0.64) {
            if (outerSide) return left ? BodyRegion.LEFT_ARM : BodyRegion.RIGHT_ARM;
            return BodyRegion.CHEST;
        }
        if (height >= 0.55) {
            if (Math.abs(lateral) >= 0.62) {
                return left ? BodyRegion.LEFT_ARM : BodyRegion.RIGHT_ARM;
            }
            return BodyRegion.ABDOMEN;
        }
        if (height >= 0.46) return BodyRegion.ABDOMEN;
        if (height >= 0.38 && Math.abs(lateral) >= 0.58) {
            return left ? BodyRegion.LEFT_HAND : BodyRegion.RIGHT_HAND;
        }
        if (height >= 0.34) return BodyRegion.PELVIS;
        if (height >= 0.23) {
            if (Math.abs(lateral) < 0.35) return BodyRegion.PELVIS;
            return left ? BodyRegion.LEFT_THIGH : BodyRegion.RIGHT_THIGH;
        }
        if (height >= 0.12) {
            if (Math.abs(lateral) < 0.35) return BodyRegion.GENERIC;
            return left ? BodyRegion.LEFT_LEG : BodyRegion.RIGHT_LEG;
        }
        if (Math.abs(lateral) < 0.35) return BodyRegion.GENERIC;
        return left ? BodyRegion.LEFT_FOOT : BodyRegion.RIGHT_FOOT;
    }
}