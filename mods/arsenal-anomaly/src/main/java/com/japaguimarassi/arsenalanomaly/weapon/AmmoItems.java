package com.japaguimarassi.arsenalanomaly.weapon;

import net.minecraft.world.item.Item;

public final class AmmoItems {
    private AmmoItems() {
    }

    public static Item get(AmmoType type) {
        return switch (type) {
            case PISTOL -> ModItems.PISTOL_AMMO.get();
            case HEAVY -> ModItems.HEAVY_AMMO.get();
            case SHOTGUN -> ModItems.SHOTGUN_AMMO.get();
            case RIFLE -> ModItems.RIFLE_AMMO.get();
        };
    }
}
