package com.originalverse.client.render;

import com.originalverse.OriginalVerse;
import com.originalverse.entity.OriginalVerseCreature;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class OriginalVerseCreatureRenderer extends MobRenderer<OriginalVerseCreature, ZombieModel<OriginalVerseCreature>> {
    public OriginalVerseCreatureRenderer(EntityRendererProvider.Context context) {
        super(context, new ZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.65F);
    }

    @Override
    public ResourceLocation getTextureLocation(OriginalVerseCreature entity) {
        return new ResourceLocation(OriginalVerse.MOD_ID,
                "textures/entity/creature/" + entity.getCreatureId() + ".png");
    }
}
