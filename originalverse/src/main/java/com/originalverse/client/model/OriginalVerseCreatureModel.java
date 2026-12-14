package com.originalverse.client.model;
import com.originalverse.OriginalVerse;
import com.originalverse.entity.CreatureCatalog;
import com.originalverse.entity.OriginalVerseCreature;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
public final class OriginalVerseCreatureModel extends GeoModel<OriginalVerseCreature> {
 @Override public ResourceLocation getModelResource(OriginalVerseCreature entity) {
  CreatureCatalog.Definition definition = CreatureCatalog.find(entity.getCreatureId());
  String family = definition == null ? "spiritual" : definition.type();
  return new ResourceLocation(OriginalVerse.MOD_ID, "geo/entity/creature/" + family + ".geo.json");
 }
 @Override public ResourceLocation getTextureResource(OriginalVerseCreature entity) {
  return new ResourceLocation(OriginalVerse.MOD_ID, "textures/entity/creature/" + entity.getCreatureId() + ".png");
 }
 @Override public ResourceLocation getAnimationResource(OriginalVerseCreature entity) {
  return new ResourceLocation(OriginalVerse.MOD_ID, "animations/entity/creature.animation.json");
 }
}
