package com.originalverse.client;

import com.originalverse.client.screen.NpcDialogueScreen;
import net.minecraft.client.Minecraft;

import java.util.List;
import java.util.UUID;

public final class ClientPacketHandler {
    private ClientPacketHandler() { }

    public static void sync(int energy, int maxEnergy, int stamina, int maxStamina,
                            int combo, boolean guarding, boolean awakened, int masteryLevel) {
        ClientCombatData.update(energy, maxEnergy, stamina, maxStamina,
                combo, guarding, awakened, masteryLevel);
    }

    public static void syncPlayerAppearance(UUID playerId, String texturePath) {
        ClientPlayerAppearanceCache.update(playerId, texturePath);
    }

    public static void openNpcMenu(int entityId, String npcId, List<String> options) {
        Minecraft.getInstance().setScreen(new NpcDialogueScreen(entityId, npcId, options));
    }
}
