package com.originalverse.client.render;

import com.originalverse.OriginalVerse;
import com.originalverse.entity.OriginalVerseNpc;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class OriginalVerseNpcRenderer extends MobRenderer<OriginalVerseNpc, PlayerModel<OriginalVerseNpc>> {
    public OriginalVerseNpcRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(OriginalVerseNpc entity) {
        return new ResourceLocation(OriginalVerse.MOD_ID, "textures/entity/npc/"
                + entity.getArchetype() + "_" + entity.getSkinVariant() + ".png");
    }
}
