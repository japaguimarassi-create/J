package com.japaguimarassi.arsenalanomaly.profile;

import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import com.japaguimarassi.arsenalanomaly.vengeance.VengeanceReloadListener;

public final class ProfileReloadEvents {
    @SubscribeEvent
    public void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new EntityProfileReloadListener());
        event.addListener(new VengeanceReloadListener());
    }
}
