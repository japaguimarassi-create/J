package com.originalverse.client.model;
import com.originalverse.OriginalVerse;
import com.originalverse.entity.OriginalVerseCreature;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public final class OriginalVerseCreatureModel extends GeoModel<OriginalVerseCreature> {
 @Override public ResourceLocation getModelResource(OriginalVerseCreature entity) {
  String id = entity.getCreatureId();
  return new ResourceLocation(OriginalVerse.MOD_ID, "geo/entity/creature/" + id + ".geo.json");
 }
 @Override public ResourceLocation getTextureResource(OriginalVerseCreature entity) {
  return new ResourceLocation(OriginalVerse.MOD_ID, "textures/entity/creature/" + entity.getCreatureId() + ".png");
 }
 @Override public ResourceLocation getAnimationResource(OriginalVerseCreature entity) {
  return new ResourceLocation(OriginalVerse.MOD_ID, "animations/entity/creature.animation.json");
 }
}
