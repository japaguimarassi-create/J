package com.japaguimarassi.arsenalanomaly.weapon;

public record WeaponSpec(
        WeaponId id,
        String registryName,
        int magazineSize,
        double damage,
        double range,
        int cooldownTicks,
        double spreadDegrees,
        int pellets,
        boolean automatic,
        AmmoType ammunitionType
) {
    public WeaponSpec {
        if (id == null || ammunitionType == null) {
            throw new IllegalArgumentException("Weapon identity and ammunition type are required");
        }
        if (registryName == null || !registryName.matches("[a-z0-9_]+")) {
            throw new IllegalArgumentException("Invalid weapon registry name");
        }
        if (magazineSize < 1 || magazineSize > 256
                || !Double.isFinite(damage) || damage <= 0.0 || damage > 1000.0
                || !Double.isFinite(range) || range <= 0.0 || range > 512.0
                || cooldownTicks < 1 || cooldownTicks > 72000
                || !Double.isFinite(spreadDegrees) || spreadDegrees < 0.0 || spreadDegrees > 15.0
                || pellets < 1 || pellets > 16) {
            throw new IllegalArgumentException("Weapon values, spread and pellet count are outside supported bounds");
        }
    }
}
