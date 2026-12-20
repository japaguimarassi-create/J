package com.japaguimarassi.arsenalanomaly.client;

import com.japaguimarassi.arsenalanomaly.ArsenalAnomaly;
import com.japaguimarassi.arsenalanomaly.entity.ArsenalNpc;
import com.japaguimarassi.arsenalanomaly.entity.Faction;
import com.japaguimarassi.arsenalanomaly.entity.ModEntities;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArsenalAnomaly.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ArsenalNpcRenderers {
    private ArsenalNpcRenderers() {
    }

    @SubscribeEvent
    public static void registerRenderers(net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.BANDIT.get(), ArsenalNpcRenderer::new);
        event.registerEntityRenderer(ModEntities.POLICE.get(), ArsenalNpcRenderer::new);
    }

    private static final class ArsenalNpcRenderer extends HumanoidMobRenderer<ArsenalNpc, PlayerModel<ArsenalNpc>> {
        private static final ResourceLocation BANDIT_TEXTURE =
                new ResourceLocation(ArsenalAnomaly.MOD_ID, "textures/entity/bandit.png");
        private static final ResourceLocation POLICE_TEXTURE =
                new ResourceLocation(ArsenalAnomaly.MOD_ID, "textures/entity/police.png");

        private ArsenalNpcRenderer(EntityRendererProvider.Context context) {
            super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
            this.addLayer(new HumanoidArmorLayer<>(
                    this,
                    new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                    new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
                    context.getModelManager()
            ));
            this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
        }

        @Override
        public ResourceLocation getTextureLocation(ArsenalNpc entity) {
            return entity.getFaction() == Faction.BANDIT ? BANDIT_TEXTURE : POLICE_TEXTURE;
        }
    }
}
