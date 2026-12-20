package com.japa.long2.compat;

import com.japa.long2.core.Long128;

/** Explicit contract for one mod-owned type that exposes a widened numeric value. */
public interface Long2Adapter<T> {
    String id();
    Class<T> targetType();
    Long128 read(T instance);
    void write(T instance, Long128 value);
}
