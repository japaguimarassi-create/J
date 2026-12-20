package com.japa.long2.serialization;

import com.japa.long2.core.Long128;
import net.minecraft.nbt.CompoundTag;

import java.util.Objects;

/** Stores both 64-bit words under separate NBT keys. */
public final class Long2Nbt {
    private Long2Nbt() {}

    public static void write(CompoundTag tag, String key, Long128 value) {
        Objects.requireNonNull(tag, "tag");
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        tag.putLong(key + "_high", value.high());
        tag.putLong(key + "_low", value.low());
    }

    public static Long128 read(CompoundTag tag, String key, Long128 fallback) {
        Objects.requireNonNull(tag, "tag");
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(fallback, "fallback");
        String highKey = key + "_high";
        String lowKey = key + "_low";
        if (!tag.contains(highKey) || !tag.contains(lowKey)) return fallback;
        return new Long128(tag.getLong(highKey), tag.getLong(lowKey));
    }
}
