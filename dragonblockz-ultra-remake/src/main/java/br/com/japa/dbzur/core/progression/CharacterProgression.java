package br.com.japa.dbzur.core.progression;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public final class CharacterProgression implements ICharacterProgression {
    private static final String VALUES_KEY = "values";

    private final Map<LongStat, Long> values = new EnumMap<>(LongStat.class);

    public CharacterProgression() {
        for (LongStat stat : LongStat.values()) {
            values.put(stat, stat.defaultValue());
        }
    }

    @Override
    public long getValue(LongStat stat) {
        Objects.requireNonNull(stat, "stat");
        return values.getOrDefault(stat, stat.defaultValue());
    }

    @Override
    public long setValue(LongStat stat, long value) {
        Objects.requireNonNull(stat, "stat");
        long normalized = LongValueMath.clamp(value, stat.minimumValue(), stat.maximumValue());
        values.put(stat, normalized);
        return normalized;
    }

    @Override
    public long addValue(LongStat stat, long delta) {
        Objects.requireNonNull(stat, "stat");
        long result = LongValueMath.saturatingAdd(
            getValue(stat),
            delta,
            stat.minimumValue(),
            stat.maximumValue()
        );
        values.put(stat, result);
        return result;
    }

    @Override
    public void copyFrom(ICharacterProgression source) {
        Objects.requireNonNull(source, "source");
        for (LongStat stat : LongStat.values()) {
            setValue(stat, source.getValue(stat));
        }
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag root = new CompoundTag();
        root.putString("schema_version", "1");

        CompoundTag storedValues = new CompoundTag();
        for (LongStat stat : LongStat.values()) {
            storedValues.putLong(stat.key(), getValue(stat));
        }

        root.put(VALUES_KEY, storedValues);
        return root;
    }

    @Override
    public void deserializeNBT(CompoundTag root) {
        CompoundTag storedValues = root.getCompound(VALUES_KEY);
        for (LongStat stat : LongStat.values()) {
            if (storedValues.contains(stat.key(), Tag.TAG_LONG)) {
                setValue(stat, storedValues.getLong(stat.key()));
            }
        }
    }
}
