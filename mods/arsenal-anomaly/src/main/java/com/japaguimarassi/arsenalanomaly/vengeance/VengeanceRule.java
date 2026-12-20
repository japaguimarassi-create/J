package com.japaguimarassi.arsenalanomaly.vengeance;

import net.minecraft.resources.ResourceLocation;

public record VengeanceRule(
        ResourceLocation sourceEntity,
        ResourceLocation replacementEntity
) {
    public VengeanceRule {
        if (sourceEntity == null || replacementEntity == null) {
            throw new IllegalArgumentException("Vengeance source and replacement entity IDs are required");
        }
        if (sourceEntity.equals(replacementEntity)) {
            throw new IllegalArgumentException("Vengeance replacement must differ from its source entity");
        }
    }
}
