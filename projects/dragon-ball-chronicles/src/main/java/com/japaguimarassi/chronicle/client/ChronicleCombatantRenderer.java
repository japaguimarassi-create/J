package com.japaguimarassi.chronicle.client;

import com.japaguimarassi.chronicle.ChronicleMod;
import com.japaguimarassi.chronicle.entity.ChronicleCombatantEntity;
import com.japaguimarassi.chronicle.registry.ChronicleEntities;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ChronicleCombatantRenderer extends HumanoidMobRenderer<ChronicleCombatantEntity, HumanoidModel<ChronicleCombatantEntity>> {
    private final String texture;

    public ChronicleCombatantRenderer(EntityRendererProvider.Context context, String texture) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.45F);
        this.texture = texture;
    }

    @Override
    public ResourceLocation getTextureLocation(ChronicleCombatantEntity entity) {
        return new ResourceLocation(ChronicleMod.MOD_ID, "textures/entity/mobs/" + texture + ".png");
    }
}
