package com.japaguimarassi.arsenalanomaly.weapon;

public record WeaponSpec(
        WeaponId id,
        String registryName,
        int magazineSize,
        double damage,
        double range,
        int cooldownTicks,
        double spreadDegrees,
        AmmoType ammunitionType
) {
    public WeaponSpec {
        if (id == null || ammunitionType == null) {
            throw new IllegalArgumentException("Weapon identity and ammunition type are required");
        }
        if (registryName == null || !registryName.matches("[a-z0-9_]+")) {
            throw new IllegalArgumentException("Invalid weapon registry name");
        }
        if (magazineSize < 1 || damage <= 0.0 || range <= 0.0 || cooldownTicks < 1
                || !Double.isFinite(spreadDegrees) || spreadDegrees < 0.0 || spreadDegrees > 15.0) {
            throw new IllegalArgumentException("Weapon values must be positive and spread must be between 0 and 15 degrees");
        }
    }
}
