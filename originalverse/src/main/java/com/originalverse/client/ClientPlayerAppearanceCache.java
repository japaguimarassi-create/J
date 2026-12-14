package com.originalverse.client;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ClientPlayerAppearanceCache {
    private static final Map<UUID, ResourceLocation> APPEARANCES = new ConcurrentHashMap<>();

    private ClientPlayerAppearanceCache() { }

    public static void update(UUID playerId, String texturePath) {
        if (playerId == null) return;
        if (texturePath == null || texturePath.isBlank()) {
            APPEARANCES.remove(playerId);
            return;
        }
        if (!texturePath.matches("textures/entity/player/[a-z0-9_]+\\.png")) return;
        APPEARANCES.put(playerId, new ResourceLocation("originalverse", texturePath));
    }

    public static ResourceLocation get(UUID playerId) {
        return APPEARANCES.get(playerId);
    }

    public static void clear() {
        APPEARANCES.clear();
    }
}
