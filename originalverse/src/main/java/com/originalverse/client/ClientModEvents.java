package com.originalverse.client;

import com.originalverse.OriginalVerse;
import com.originalverse.client.render.OriginalVerseCreatureRenderer;
import com.originalverse.client.render.OriginalVerseNpcRenderer;
import com.originalverse.client.render.PlayerPhenotypeLayer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import com.originalverse.registry.ModEntities;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;

@Mod.EventBusSubscriber(modid = OriginalVerse.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() { }


    @SubscribeEvent
    public static void addPlayerAppearanceLayers(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer == null) continue;
            boolean slim = "slim".equals(skin);
            PlayerModel<net.minecraft.client.player.AbstractClientPlayer> model =
                    new PlayerModel<>(event.getEntityModels().bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim);
            renderer.addLayer(new PlayerPhenotypeLayer(renderer, model));
        }
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.NPC.get(), OriginalVerseNpcRenderer::new);
        event.registerEntityRenderer(ModEntities.CREATURE.get(), OriginalVerseCreatureRenderer::new);
    }
}
