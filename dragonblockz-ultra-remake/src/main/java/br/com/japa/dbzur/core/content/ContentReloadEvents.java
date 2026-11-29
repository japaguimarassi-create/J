package br.com.japa.dbzur.core.content;

import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ContentReloadEvents {
    private ContentReloadEvents() {
    }

    @SubscribeEvent
    public static void addReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new MechanicsReloadListener());
    }
}
