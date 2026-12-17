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
        }

        require(ids.size() == WeaponId.values().length, "Every declared weapon ID must have a catalog entry");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
