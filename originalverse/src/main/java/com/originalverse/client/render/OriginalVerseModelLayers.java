package com.originalverse.client.render;

import com.originalverse.OriginalVerse;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

public final class OriginalVerseModelLayers {
    public static final ModelLayerLocation NPC = new ModelLayerLocation(
            new ResourceLocation(OriginalVerse.MOD_ID, "npc"), "main");
    public static final ModelLayerLocation CREATURE = new ModelLayerLocation(
            new ResourceLocation(OriginalVerse.MOD_ID, "creature"), "main");

    private OriginalVerseModelLayers() {
    }
}
