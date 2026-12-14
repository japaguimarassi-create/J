package com.originalverse.client;

import com.originalverse.OriginalVerse;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;

@Mod.EventBusSubscriber(modid = OriginalVerse.MOD_ID, value = Dist.CLIENT)
public final class ClientAppearanceEvents {
    private ClientAppearanceEvents() { }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientPlayerAppearanceCache.clear();
    }
}
