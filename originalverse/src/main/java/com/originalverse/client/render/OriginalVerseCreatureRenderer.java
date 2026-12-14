package com.originalverse.client.render;

import com.originalverse.client.model.OriginalVerseCreatureModel;
import com.originalverse.entity.OriginalVerseCreature;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class OriginalVerseCreatureRenderer extends GeoEntityRenderer<OriginalVerseCreature> {
    public OriginalVerseCreatureRenderer(EntityRendererProvider.Context context) {
        super(context, new OriginalVerseCreatureModel());
        this.shadowRadius = 0.55F;
    }
}
