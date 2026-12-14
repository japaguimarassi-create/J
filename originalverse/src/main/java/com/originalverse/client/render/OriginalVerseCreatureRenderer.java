package com.originalverse.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.originalverse.client.model.OriginalVerseCreatureModel;
import com.originalverse.entity.CreatureCatalog;
import com.originalverse.entity.OriginalVerseCreature;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class OriginalVerseCreatureRenderer extends GeoEntityRenderer<OriginalVerseCreature> {
    public OriginalVerseCreatureRenderer(EntityRendererProvider.Context context) {
        super(context, new OriginalVerseCreatureModel());
        this.shadowRadius = 0.55F;
    }

    @Override
    public void preRender(PoseStack poseStack, OriginalVerseCreature entity, BakedGeoModel model,
                          @Nullable MultiBufferSource bufferSource, @Nullable VertexConsumer buffer,
                          boolean isReRender, float partialTick, int packedLight, int packedOverlay,
                          float red, float green, float blue, float alpha) {
        if (!isReRender) {
            CreatureCatalog.Definition definition = CreatureCatalog.find(entity.getCreatureId());
            float scale = definition == null ? 0.9F : switch (definition.size()) {
                case "small" -> 0.425F;
                case "large" -> 1.175F;
                case "boss" -> 1.65F;
                default -> 0.9F;
            };
            poseStack.scale(scale, scale, scale);
        }
        super.preRender(poseStack, entity, model, bufferSource, buffer,
                isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
