package com.japa.long2.runtime;

import com.japa.long2.core.Long128;
import java.lang.reflect.Field;

/** Handles a selected legacy long field without changing its JVM descriptor. */
public final class Long2FieldHandle {
    private final Object owner;
    private final Field field;
    private final String key;

    Long2FieldHandle(Object owner, Field field, String key) {
        this.owner = owner;
        this.field = field;
        this.key = key;
    }

    public Long128 get() {
        Long2Runtime.assertRuntimeEnabled();
        Long128 stored = Long2Runtime.getSidecar(owner, key);
        try {
            long legacyValue = field.getLong(owner);
            if (stored == null) return Long128.fromLong(legacyValue);
            if (stored.low() != legacyValue) {
                stored = stored.fitsSignedLong()
                        ? Long128.fromLong(legacyValue)
                        : new Long128(stored.high(), legacyValue);
                Long2Runtime.putSidecar(owner, key, stored);
            }
            return stored;
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot read " + field, e);
        }
    }

    /** Persists the complete value in the sidecar and mirrors its low word to legacy code. */
    public void set(Long128 value) {
        Long2Runtime.assertRuntimeEnabled();
        if (value == null) throw new IllegalArgumentException("value");
        try {
            field.setLong(owner, value.low());
            Long2Runtime.putSidecar(owner, key, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot write " + field, e);
        }
    }

    public String fieldName() { return field.getName(); }
    public String ownerClass() { return field.getDeclaringClass().getName(); }
}
