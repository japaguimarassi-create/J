package com.originalverse.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.originalverse.client.model.OriginalVerseNpcModel;
import com.originalverse.entity.OriginalVerseNpc;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class OriginalVerseNpcRenderer extends GeoEntityRenderer<OriginalVerseNpc> {
    public OriginalVerseNpcRenderer(EntityRendererProvider.Context context) {
        super(context, new OriginalVerseNpcModel());
        this.shadowRadius = 0.45F;
    }

    @Override
    public void preRender(PoseStack poseStack, OriginalVerseNpc entity, BakedGeoModel model,
                          @Nullable MultiBufferSource bufferSource, @Nullable VertexConsumer buffer,
                          boolean isReRender, float partialTick, int packedLight, int packedOverlay,
                          float red, float green, float blue, float alpha) {
        if (!isReRender) {
            poseStack.scale(0.975F, 0.975F, 0.975F);
        }
        super.preRender(poseStack, entity, model, bufferSource, buffer,
                isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
