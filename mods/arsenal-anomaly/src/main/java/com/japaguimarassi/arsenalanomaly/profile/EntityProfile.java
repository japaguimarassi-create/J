package com.japaguimarassi.arsenalanomaly.profile;

public record EntityProfile(
        String id,
        boolean humanoidAnatomy,
        boolean supportsBleeding,
        double bleedingResistance,
        boolean sorcerer
) {
    public EntityProfile {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Profile id cannot be blank");
        }
        if (!Double.isFinite(bleedingResistance)) {
            bleedingResistance = 0.0;
        }
        bleedingResistance = Math.max(0.0, Math.min(1.0, bleedingResistance));
    }

    public static EntityProfile unknown() {
        return new EntityProfile("arsenalanomaly:unknown", false, false, 0.0, false);
    }
}
