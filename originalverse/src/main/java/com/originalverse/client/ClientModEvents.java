package com.originalverse.client;

import com.originalverse.OriginalVerse;
import com.originalverse.client.render.OriginalVerseCreatureRenderer;
import com.originalverse.client.render.OriginalVerseNpcRenderer;
import com.originalverse.registry.ModEntities;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;

@Mod.EventBusSubscriber(modid = OriginalVerse.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() { }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.NPC.get(), OriginalVerseNpcRenderer::new);
        event.registerEntityRenderer(ModEntities.CREATURE.get(), OriginalVerseCreatureRenderer::new);
    }
}
