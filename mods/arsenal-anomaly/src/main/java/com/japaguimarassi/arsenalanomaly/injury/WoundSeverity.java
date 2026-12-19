package com.japaguimarassi.arsenalanomaly.injury;

public enum WoundSeverity {
    MINOR(0.05, 0.02),
    MODERATE(0.20, 0.08),
    SEVERE(0.65, 0.20),
    CRITICAL(2.10, 0.40);

    private final double bleedingPerSecond;
    private final double shockAdded;

    WoundSeverity(double bleedingPerSecond, double shockAdded) {
        this.bleedingPerSecond = bleedingPerSecond;
        this.shockAdded = shockAdded;
    }

    public double bleedingPerSecond() {
        return bleedingPerSecond;
    }

    public double shockAdded() {
        return shockAdded;
    }

    public static WoundSeverity fromDamage(double damage) {
        if (damage >= 10.0) return CRITICAL;
        if (damage >= 6.0) return SEVERE;
        if (damage >= 2.0) return MODERATE;
        return MINOR;
    }
}
