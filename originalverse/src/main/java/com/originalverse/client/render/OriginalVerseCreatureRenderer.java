package com.originalverse.client.render;

import com.originalverse.OriginalVerse;
import com.originalverse.entity.OriginalVerseCreature;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class OriginalVerseCreatureRenderer extends MobRenderer<OriginalVerseCreature, OriginalVerseCreatureModel> {
    public OriginalVerseCreatureRenderer(EntityRendererProvider.Context context) {
        super(context, new OriginalVerseCreatureModel(context.bakeLayer(OriginalVerseModelLayers.CREATURE)), 0.65F);
    }

    @Override
    public ResourceLocation getTextureLocation(OriginalVerseCreature entity) {
        return new ResourceLocation(OriginalVerse.MOD_ID,
                "textures/entity/creature/" + entity.getCreatureId() + ".png");
    }
}
