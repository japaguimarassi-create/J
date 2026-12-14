package com.originalverse.client;

import com.originalverse.client.screen.NpcDialogueScreen;
import net.minecraft.client.Minecraft;

import java.util.List;

public final class ClientPacketHandler {
    private ClientPacketHandler() { }

    public static void sync(int energy, int maxEnergy, int stamina, int maxStamina, int combo, boolean guarding) {
        ClientCombatData.update(energy, maxEnergy, stamina, maxStamina, combo, guarding);
    }

    public static void openNpcMenu(int entityId, String npcId, List<String> options) {
        Minecraft.getInstance().setScreen(new NpcDialogueScreen(entityId, npcId, options));
    }
}
