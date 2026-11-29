package br.com.japa.dbzur.core.content;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;

import java.util.Objects;

public final class MechanicDefinition {
    private final String category;
    private final ResourceLocation id;
    private final String name;
    private final String description;
    private final JsonObject parameters;

    private MechanicDefinition(String category, ResourceLocation id, String name, String description, JsonObject parameters) {
        this.category = category;
        this.id = id;
        this.name = name;
        this.description = description;
        this.parameters = parameters.deepCopy();
    }

    public static MechanicDefinition parse(String category, ResourceLocation id, JsonObject json) {
        Objects.requireNonNull(id, "id");
        MechanicDefinitionValidator.validate(category, id, json);
        return new MechanicDefinition(
            category,
            id,
            json.get("name").getAsString(),
            json.get("description").getAsString(),
            json.getAsJsonObject("parameters")
        );
    }

    public String category() {
        return category;
    }

    public ResourceLocation id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public JsonObject parameters() {
        return parameters.deepCopy();
    }

    public String stringValue(String key, String fallback) {
        JsonElement value = parameters.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : fallback;
    }

    public long longValue(String key, long fallback) {
        JsonElement value = parameters.get(key);
        if (value == null || !value.isJsonPrimitive()) {
            return fallback;
        }
        try {
            return value.getAsLong();
        } catch (RuntimeException exception) {
            return fallback;
        }
    }

    public double doubleValue(String key, double fallback) {
        JsonElement value = parameters.get(key);
        if (value == null || !value.isJsonPrimitive()) {
            return fallback;
        }
        try {
            double result = value.getAsDouble();
            return Double.isFinite(result) ? result : fallback;
        } catch (RuntimeException exception) {
            return fallback;
        }
    }

    public JsonObject objectValue(String key) {
        JsonElement value = parameters.get(key);
        return value != null && value.isJsonObject() ? value.getAsJsonObject().deepCopy() : new JsonObject();
    }
}
