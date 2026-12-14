package com.originalverse.client.model;
import com.originalverse.OriginalVerse;
import com.originalverse.entity.OriginalVerseNpc;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public final class OriginalVerseNpcModel extends GeoModel<OriginalVerseNpc> {
 @Override public ResourceLocation getModelResource(OriginalVerseNpc entity) {
  return new ResourceLocation(OriginalVerse.MOD_ID, "geo/entity/npc/" + entity.getArchetype() + ".geo.json");
 }
 @Override public ResourceLocation getTextureResource(OriginalVerseNpc entity) {
  return new ResourceLocation(OriginalVerse.MOD_ID, "textures/entity/npc/" + entity.getArchetype() + "_" + entity.getSkinVariant() + ".png");
 }
 @Override public ResourceLocation getAnimationResource(OriginalVerseNpc entity) {
  return new ResourceLocation(OriginalVerse.MOD_ID, "animations/entity/npc.animation.json");
 }
}
