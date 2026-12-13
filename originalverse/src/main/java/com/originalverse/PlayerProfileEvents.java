package com.originalverse;

import com.originalverse.domain.CharacterProfile;
import com.originalverse.domain.CombatState;
import com.originalverse.domain.CombatStats;
import net.minecraft.nbt.Tag;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class PlayerProfileEvents {
    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        var original = event.getOriginal().getPersistentData();
        if (original.contains(CharacterProfile.NBT_KEY, Tag.TAG_COMPOUND)) {
            event.getEntity().getPersistentData().put(
                    CharacterProfile.NBT_KEY, original.getCompound(CharacterProfile.NBT_KEY).copy());
        }
        if (original.contains(CombatState.NBT_KEY, Tag.TAG_COMPOUND)) {
            CombatState.restoreData(event.getEntity(), original.getCompound(CombatState.NBT_KEY));
        }
        CombatStats.apply(event.getEntity());
    }
}
