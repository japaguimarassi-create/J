package com.japaguimarassi.arsenalanomaly.injury;

public final class InjuryRules {
    private static final double CRITICAL_BLEED_OUT_RATE = 100.0 / 60.0;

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
        BodyRegion safeRegion = region == null ? BodyRegion.GENERIC : region;
        WoundSeverity safeSeverity = severity == null ? WoundSeverity.MINOR : severity;
        double regionMultiplier = safeRegion.isCritical() ? 1.25 : 1.0;
        double resistance = Double.isFinite(bleedingResistance)
                ? Math.max(0.0, Math.min(1.0, bleedingResistance))
                : 0.0;

        double baseBleeding = safeSeverity.bleedingPerSecond();
        if (safeRegion.isCritical() && resistance < 1.0) {
            baseBleeding = Math.max(
                    baseBleeding,
                    CRITICAL_BLEED_OUT_RATE / (1.0 - resistance)
            );
        }

        double bleeding = state.bleedingPerSecond()
                + baseBleeding * regionMultiplier * (1.0 - resistance);
        double shock = Math.min(1.0, state.shock() + safeSeverity.shockAdded() * regionMultiplier);
        ConsciousnessState consciousness = state.consciousness();

        if (state.blood() <= 30.0 || shock >= 0.75) {
            consciousness = ConsciousnessState.INCAPACITATED;
        }

        return new InjurySnapshot(state.blood(), bleeding, shock, consciousness);
    }

    public static InjurySnapshot tick(InjurySnapshot state, double seconds) {
        if (!Double.isFinite(seconds) || seconds <= 0.0 || state.bleedingPerSecond() <= 0.0) {
            return state;
        }

        double elapsed = Math.min(seconds, 60.0);
        double bloodLost = Math.min(state.blood(), state.bleedingPerSecond() * elapsed);
        double blood = Math.max(0.0, state.blood() - bloodLost);
        double shock = Math.min(1.0, state.shock() + (bloodLost / 100.0) * 0.9);
        ConsciousnessState consciousness = state.consciousness();

        if (blood <= 30.0 || shock >= 0.75) {
            consciousness = ConsciousnessState.INCAPACITATED;
        }

        return new InjurySnapshot(blood, state.bleedingPerSecond(), shock, consciousness);
    }

    public static BodyRegion resolveRegion(double normalizedHeight, boolean hasHumanoidAnatomy) {
        if (!hasHumanoidAnatomy || !Double.isFinite(normalizedHeight)) {
            return BodyRegion.GENERIC;
        }

        double height = Math.max(0.0, Math.min(1.0, normalizedHeight));
        if (height >= 0.86) return BodyRegion.HEAD;
        if (height >= 0.64) return BodyRegion.CHEST;
        if (height >= 0.46) return BodyRegion.ABDOMEN;
        if (height >= 0.34) return BodyRegion.PELVIS;
        if (height >= 0.12) return BodyRegion.LEFT_LEG;
        return BodyRegion.LEFT_FOOT;
    }
}
