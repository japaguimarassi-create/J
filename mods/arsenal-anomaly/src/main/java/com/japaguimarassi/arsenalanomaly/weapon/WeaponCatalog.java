package com.japaguimarassi.arsenalanomaly.weapon;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class WeaponCatalog {
    private static final List<WeaponSpec> WEAPONS = List.of(
            new WeaponSpec(WeaponId.GLOCK, "glock", 17, 5.5, 28.0, 8, 1.5, 1, false, AmmoType.PISTOL),
            new WeaponSpec(WeaponId.HEAVY_REVOLVER, "heavy_revolver", 6, 8.5, 24.0, 18, 1.0, 1, false, AmmoType.HEAVY),
            new WeaponSpec(WeaponId.MACHINE_PISTOL, "machine_pistol", 24, 4.2, 22.0, 3, 2.2, 1, true, AmmoType.PISTOL),
            new WeaponSpec(WeaponId.PUMP_SHOTGUN, "pump_shotgun", 8, 7.0, 14.0, 24, 4.5, 8, false, AmmoType.SHOTGUN),
            new WeaponSpec(WeaponId.DOUBLE_BARREL, "double_barrel", 2, 7.8, 12.0, 20, 5.0, 10, false, AmmoType.SHOTGUN),
            new WeaponSpec(WeaponId.COMPACT_SMG, "compact_smg", 30, 4.5, 30.0, 3, 2.5, 1, true, AmmoType.PISTOL),
            new WeaponSpec(WeaponId.TACTICAL_SMG, "tactical_smg", 32, 4.1, 36.0, 3, 1.8, 1, true, AmmoType.PISTOL),
            new WeaponSpec(WeaponId.AK_PATTERN_RIFLE, "ak_pattern_rifle", 30, 6.0, 52.0, 2, 2.2, 1, true, AmmoType.RIFLE),
            new WeaponSpec(WeaponId.MODULAR_RIFLE, "modular_rifle", 30, 5.4, 58.0, 2, 1.4, 1, true, AmmoType.RIFLE),
            new WeaponSpec(WeaponId.BATTLE_RIFLE, "battle_rifle", 20, 7.4, 65.0, 4, 1.1, 1, false, AmmoType.HEAVY),
            new WeaponSpec(WeaponId.BOLT_SNIPER, "bolt_sniper", 5, 12.0, 90.0, 30, 0.35, 1, false, AmmoType.HEAVY),
            new WeaponSpec(WeaponId.LIGHT_MACHINE_GUN, "light_machine_gun", 60, 4.0, 48.0, 2, 2.8, 1, true, AmmoType.RIFLE)
    );

    private static final Map<WeaponId, WeaponSpec> BY_ID = WEAPONS.stream()
            .collect(Collectors.toUnmodifiableMap(WeaponSpec::id, Function.identity()));

    private WeaponCatalog() {
    }

    public static List<WeaponSpec> all() {
        return WEAPONS;
    }

    public static WeaponSpec byId(WeaponId id) {
        WeaponSpec spec = BY_ID.get(id);
        if (spec == null) {
            throw new IllegalArgumentException("Unknown weapon id: " + id);
        }
        return spec;
    }
}
