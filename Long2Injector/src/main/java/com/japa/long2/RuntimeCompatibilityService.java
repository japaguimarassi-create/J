package com.japa.long2;

import com.japa.long2.config.Long2Config;
import com.japa.long2.runtime.Long2Runtime;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class RuntimeCompatibilityService {
    private long ticks;

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END ||
                !Long2Config.ENABLED.get() ||
                !Long2Config.RUNTIME_ADAPTERS.get()) return;

        if (++ticks % 200 == 0) Long2Runtime.cleanup();
    }
}
