package com.japaguimarassi.chronicle.client;

import com.japaguimarassi.chronicle.ChronicleMod;
import com.japaguimarassi.chronicle.registry.ChronicleEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChronicleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ChronicleClientEvents {
    private ChronicleClientEvents() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ChronicleEntities.RED_RIBBON_SOLDIER.get(),
            context -> new ChronicleCombatantRenderer(context, "red_ribbon_soldier"));
        event.registerEntityRenderer(ChronicleEntities.FRIEZA_FORCE_SCOUT.get(),
            context -> new ChronicleCombatantRenderer(context, "frieza_force_scout"));
        event.registerEntityRenderer(ChronicleEntities.SAIBAMAN.get(),
            context -> new ChronicleCombatantRenderer(context, "saibaman"));
    }
}
