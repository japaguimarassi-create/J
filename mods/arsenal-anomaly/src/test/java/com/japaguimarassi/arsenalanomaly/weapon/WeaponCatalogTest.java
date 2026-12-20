package com.japaguimarassi.arsenalanomaly.weapon;

import java.util.HashSet;
import java.util.Set;

public final class WeaponCatalogTest {
    private WeaponCatalogTest() {
    }

    public static void run() {
        require(WeaponCatalog.all().size() == 12, "The initial catalog must contain exactly 12 weapons");
        Set<String> names = new HashSet<>();
        Set<WeaponId> ids = new HashSet<>();

        for (WeaponSpec spec : WeaponCatalog.all()) {
            require(names.add(spec.registryName()), "Weapon registry names must be unique");
            require(ids.add(spec.id()), "Weapon IDs must be unique");
            require(spec.magazineSize() > 0, "Magazine sizes must be positive");
            require(spec.damage() > 0.0, "Damage values must be positive");
            require(spec.range() > 0.0, "Weapon ranges must be positive");
            require(spec.cooldownTicks() > 0, "Cooldowns must be positive");
            require(spec.spreadDegrees() >= 0.0 && spec.spreadDegrees() <= 15.0,
                    "Weapon spread must remain in the supported range");
            require(spec.pellets() >= 1 && spec.pellets() <= 16,
                    "Pellet counts must remain in the supported range");
        }

        require(ids.size() == WeaponId.values().length, "Every declared weapon ID must have a catalog entry");
        require(WeaponCatalog.byId(WeaponId.BOLT_SNIPER).spreadDegrees()
                        < WeaponCatalog.byId(WeaponId.PUMP_SHOTGUN).spreadDegrees(),
                "The sniper rifle must be more accurate than the pump shotgun");
        require(WeaponCatalog.byId(WeaponId.PUMP_SHOTGUN).pellets() == 8,
                "The pump shotgun must fire eight pellets per shell");
        require(WeaponCatalog.byId(WeaponId.DOUBLE_BARREL).pellets() == 10,
                "The double-barrel shotgun must fire ten pellets per shell");
        require(WeaponCatalog.byId(WeaponId.GLOCK).pellets() == 1,
                "A pistol round must remain a single projectile ray");
        require(!WeaponCatalog.byId(WeaponId.GLOCK).automatic(),
                "The Glock-style pistol must be semi-automatic");
        require(WeaponCatalog.byId(WeaponId.AK_PATTERN_RIFLE).automatic()
                        && WeaponCatalog.byId(WeaponId.LIGHT_MACHINE_GUN).automatic(),
                "Military rifles and the light machine gun must support automatic fire");
        require(!WeaponCatalog.byId(WeaponId.BOLT_SNIPER).automatic(),
                "The bolt-action sniper rifle must remain manually fired");
        rejectsInvalidSpec(Double.NaN, 10.0);
        rejectsInvalidSpec(Double.POSITIVE_INFINITY, 10.0);
        rejectsInvalidSpec(10.0, Double.POSITIVE_INFINITY);
    }


    private static void rejectsInvalidSpec(double damage, double range) {
        boolean rejected = false;
        try {
            new WeaponSpec(
                    WeaponId.GLOCK, "test_weapon", 12, damage, range,
                    4, 1.0, 1, false, AmmoType.PISTOL
            );
        } catch (IllegalArgumentException expected) {
            rejected = true;
        }
        require(rejected, "Weapon specs must reject NaN and infinite damage/range values");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
