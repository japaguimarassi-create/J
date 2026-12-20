package com.japaguimarassi.arsenalanomaly.injury;

import java.util.Objects;

public record InjurySnapshot(
        double blood,
        double bleedingPerSecond,
        double shock,
        ConsciousnessState consciousness
) {
    public InjurySnapshot {
        blood = clampFinite(blood, 0.0, 100.0);
        bleedingPerSecond = clampFinite(bleedingPerSecond, 0.0, 100.0);
        shock = clampFinite(shock, 0.0, 1.0);
        consciousness = Objects.requireNonNullElse(consciousness, ConsciousnessState.CONSCIOUS);
    }

    public static InjurySnapshot healthy() {
        return new InjurySnapshot(100.0, 0.0, 0.0, ConsciousnessState.CONSCIOUS);
    }

    private static double clampFinite(double value, double min, double max) {
        if (!Double.isFinite(value)) return min;
        return Math.max(min, Math.min(max, value));
    }
}
