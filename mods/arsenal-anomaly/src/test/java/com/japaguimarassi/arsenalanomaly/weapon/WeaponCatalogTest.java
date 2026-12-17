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
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
