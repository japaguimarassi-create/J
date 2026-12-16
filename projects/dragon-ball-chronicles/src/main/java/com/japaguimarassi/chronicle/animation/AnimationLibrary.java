package com.japaguimarassi.chronicle.animation;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public final class AnimationLibrary {
    private final Map<ResourceLocation, AnimationClip> clips = new HashMap<>();

    public void reload(ResourceManager manager) {
        Map<ResourceLocation, AnimationClip> loaded = new HashMap<>();
        Map<ResourceLocation, Resource> resources = manager.listResources("animations",
                location -> location.getPath().endsWith(".json"));
        resources.forEach((location, resource) -> {
            try (var reader = resource.openAsReader()) {
                String path = location.getPath();
                String name = path.substring(path.lastIndexOf('/') + 1, path.length() - 5);
                loaded.put(new ResourceLocation(location.getNamespace(), name), AnimationClip.read(reader));
            } catch (IOException | RuntimeException ignored) {
            }
        });
        clips.clear();
        clips.putAll(loaded);
    }

    public AnimationClip get(ResourceLocation id) {
        return clips.get(id);
    }

    public int size() {
        return clips.size();
    }
}