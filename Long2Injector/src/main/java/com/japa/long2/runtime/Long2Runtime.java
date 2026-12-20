package com.japa.long2.runtime;

import com.japa.long2.compat.Long2Field;
import com.japa.long2.config.Long2Config;
import com.japa.long2.core.Long128;
import com.japa.long2.core.Long128Math;
import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Explicit runtime adapter API. Full values live in an identity-based weak sidecar;
 * old code continues to see the low 64-bit mirror in the original field.
 */
public final class Long2Runtime {
    private static final ReferenceQueue<Object> QUEUE = new ReferenceQueue<>();
    private static final Map<IdentityRef, Map<String, Long128>> VALUES = new ConcurrentHashMap<>();
    private static volatile Long128 defaultValue = Long128.ZERO;

    private Long2Runtime() {}

    public static void setDefaultValue(Long128 value) {
        defaultValue = Objects.requireNonNull(value, "value");
    }

    public static Long128 getDefaultValue() {
        return defaultValue;
    }

    public static Long128 newDefaultValue() {
        assertRuntimeEnabled();
        return defaultValue;
    }

    private static Long2Config.NumericMode mode() {
        return Long2Config.MODE.get();
    }

    public static Long128 add(Long128 a, Long128 b) {
        assertRuntimeEnabled();
        return Long128Math.add(a, b, mode());
    }

    public static Long128 subtract(Long128 a, Long128 b) {
        assertRuntimeEnabled();
        return Long128Math.subtract(a, b, mode());
    }

    public static Long128 multiply(Long128 a, Long128 b) {
        assertRuntimeEnabled();
        return Long128Math.multiply(a, b, mode());
    }

    public static Long128 divide(Long128 a, Long128 b) {
        assertRuntimeEnabled();
        return Long128Math.divide(a, b, mode());
    }

    public static Long128 remainder(Long128 a, Long128 b) {
        assertRuntimeEnabled();
        return Long128Math.remainder(a, b, mode());
    }

    public static void assertRuntimeEnabled() {
        if (!Long2Config.ENABLED.get() || !Long2Config.RUNTIME_ADAPTERS.get()) {
            throw new IllegalStateException("Long² runtime adapters are disabled in config");
        }
    }

    public static Long2FieldHandle bind(Object owner, String fieldName) {
        assertRuntimeEnabled();
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(fieldName, "fieldName");

        Field field = findField(owner.getClass(), fieldName);
        if (field.getType() != long.class) {
            throw new IllegalArgumentException("Field must be primitive long: " + field);
        }
        if (Modifier.isStatic(field.getModifiers())) {
            throw new IllegalArgumentException("Static fields are not supported by instance bind()");
        }
        if (!field.trySetAccessible()) {
            throw new IllegalStateException("Field is not accessible: " + field);
        }

        String key = field.getDeclaringClass().getName() + "#" + field.getName();
        Long2FieldHandle handle = new Long2FieldHandle(owner, field, key);
        if (getSidecar(owner, key) == null) {
            putSidecar(owner, key, Long128.fromLong(readRaw(field, owner)));
        }
        return handle;
    }

    public static Long2FieldHandle bindAnnotated(Object owner, String fieldName) {
        Objects.requireNonNull(owner, "owner");
        Field field = findField(owner.getClass(), fieldName);
        if (!field.isAnnotationPresent(Long2Field.class)) {
            throw new IllegalArgumentException("Field is not annotated @Long2Field: " + field);
        }
        return bind(owner, fieldName);
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // Continue through the superclass chain.
            }
        }
        throw new IllegalArgumentException("No field '" + name + "' on " + type.getName());
    }

    private static long readRaw(Field field, Object owner) {
        try {
            return field.getLong(owner);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot read " + field, e);
        }
    }

    static synchronized Long128 getSidecar(Object owner, String key) {
        purge();
        Map<String, Long128> map = VALUES.get(new IdentityRef(owner));
        return map == null ? null : map.get(key);
    }

    static synchronized void putSidecar(Object owner, String key, Long128 value) {
        purge();
        IdentityRef lookup = new IdentityRef(owner);
        Map<String, Long128> map = VALUES.get(lookup);
        if (map == null) {
            map = new ConcurrentHashMap<>();
            // Only queue the reference that is actually stored in the map.
            VALUES.put(new IdentityRef(owner, QUEUE), map);
        }
        map.put(key, value);
    }

    public static synchronized void cleanup() {
        purge();
    }

    private static void purge() {
        Reference<?> dead;
        while ((dead = QUEUE.poll()) != null) {
            VALUES.remove(dead);
        }
    }

    private static final class IdentityRef extends WeakReference<Object> {
        private final int hash;

        /** Temporary lookup reference: deliberately not registered with the queue. */
        IdentityRef(Object value) {
            super(value);
            hash = System.identityHashCode(value);
        }

        /** Stored key: queued only after the map is known not to contain this identity. */
        IdentityRef(Object value, ReferenceQueue<Object> queue) {
            super(value, queue);
            hash = System.identityHashCode(value);
        }

        @Override public int hashCode() {
            return hash;
        }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof IdentityRef ref)) return false;
            Object left = get();
            return left != null && left == ref.get();
        }
    }
}
