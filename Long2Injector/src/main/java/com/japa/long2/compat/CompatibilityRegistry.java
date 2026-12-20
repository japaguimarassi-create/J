package com.japa.long2.compat;

import com.japa.long2.Long2Injector;
import com.japa.long2.config.Long2Config;
import com.japa.long2.core.Long128;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/** Registry for integrations that explicitly opt into Long². */
public final class CompatibilityRegistry {
    private static final Map<String, Long2Adapter<?>> ADAPTERS = new ConcurrentHashMap<>();

    private CompatibilityRegistry() {}

    public static void register(Long2Adapter<?> adapter) {
        Objects.requireNonNull(adapter, "adapter");
        if (adapter.id() == null || adapter.id().isBlank()) {
            throw new IllegalArgumentException("Adapter id must be non-empty");
        }
        if (adapter.targetType() == null) {
            throw new IllegalArgumentException("Adapter target type must be non-null");
        }
        ADAPTERS.put(adapter.id(), adapter);
        Long2Injector.LOGGER.info("Registered Long² adapter {}", adapter.id());
    }

    public static void unregister(String id) {
        ADAPTERS.remove(Objects.requireNonNull(id, "id"));
    }

    public static Long128 read(String id, Object instance) {
        requireEnabled();
        Long2Adapter<?> adapter = required(id);
        if (!adapter.targetType().isInstance(instance)) {
            throw new IllegalArgumentException("Wrong instance type for adapter " + id);
        }
        return readUnchecked(adapter, instance);
    }

    public static void write(String id, Object instance, Long128 value) {
        requireEnabled();
        Long2Adapter<?> adapter = required(id);
        if (!adapter.targetType().isInstance(instance)) {
            throw new IllegalArgumentException("Wrong instance type for adapter " + id);
        }
        writeUnchecked(adapter, instance, Objects.requireNonNull(value, "value"));
    }

    private static Long2Adapter<?> required(String id) {
        Long2Adapter<?> adapter = ADAPTERS.get(id);
        if (adapter == null) throw new IllegalArgumentException("No registered Long² adapter: " + id);
        return adapter;
    }

    private static <T> Long128 readUnchecked(Long2Adapter<T> adapter, Object instance) {
        return adapter.read(adapter.targetType().cast(instance));
    }

    private static <T> void writeUnchecked(Long2Adapter<T> adapter, Object instance, Long128 value) {
        adapter.write(adapter.targetType().cast(instance), value);
    }

    private static void requireEnabled() {
        if (!Long2Config.ENABLED.get() || !Long2Config.RUNTIME_ADAPTERS.get()) {
            throw new IllegalStateException("Long² adapters are disabled in config");
        }
    }

    public static int adapterCount() { return ADAPTERS.size(); }
    public static Map<String, Long2Adapter<?>> snapshot() { return Map.copyOf(ADAPTERS); }
}
