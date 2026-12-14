package com.originalverse.client.render;

import com.originalverse.client.model.OriginalVerseNpcModel;
import com.originalverse.entity.OriginalVerseNpc;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class OriginalVerseNpcRenderer extends GeoEntityRenderer<OriginalVerseNpc> {
    public OriginalVerseNpcRenderer(EntityRendererProvider.Context context) {
        super(context, new OriginalVerseNpcModel());
        this.shadowRadius = 0.45F;
    }
}
