package br.com.japa.dbzur.core.content;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.HashMap;
import java.util.Map;

public final class MechanicsReloadListener extends SimpleJsonResourceReloadListener {
    public MechanicsReloadListener() {
        super(new GsonBuilder().create(), "dbzur");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> resources, ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<String, Map<ResourceLocation, MechanicDefinition>> next = new HashMap<>();
        for (Map.Entry<ResourceLocation, JsonElement> entry : resources.entrySet()) {
            String path = entry.getKey().getPath();
            int separator = path.indexOf('/');
            if (separator <= 0 || separator == path.length() - 1 || !entry.getValue().isJsonObject()) {
                throw new IllegalArgumentException("invalid mechanic resource path: " + entry.getKey());
            }

            String category = path.substring(0, separator);
            ResourceLocation id = new ResourceLocation(
                entry.getKey().getNamespace(),
                path.substring(separator + 1)
            );
            MechanicDefinition definition = MechanicDefinition.parse(category, id, entry.getValue().getAsJsonObject());
            Map<ResourceLocation, MechanicDefinition> categoryEntries =
                next.computeIfAbsent(category, ignored -> new HashMap<>());
            if (categoryEntries.putIfAbsent(id, definition) != null) {
                throw new IllegalArgumentException("duplicate mechanic definition: " + category + "/" + id);
            }
        }
        MechanicsCatalog.replaceAll(next);
    }
}
