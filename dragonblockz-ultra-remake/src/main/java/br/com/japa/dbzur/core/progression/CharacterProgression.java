package br.com.japa.dbzur.core.progression;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public final class CharacterProgression implements ICharacterProgression {
    private static final String VALUES_KEY = "values";
    private final Map<LongStat, Long> values = new EnumMap<>(LongStat.class);
    private String raceId = "human";
    private String classId = "balanced";
    private String activeFormId = "";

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
    public String getRaceId() {
        return raceId;
    }

    @Override
    public void setRaceId(String raceId) {
        this.raceId = normalizeIdentifier(raceId, "human");
    }

    @Override
    public String getClassId() {
        return classId;
    }

    @Override
    public void setClassId(String classId) {
        this.classId = normalizeIdentifier(classId, "balanced");
    }

    @Override
    public String getActiveFormId() {
        return activeFormId;
    }

    @Override
    public void setActiveFormId(String formId) {
        this.activeFormId = normalizeIdentifier(formId, "");
    }

    private static String normalizeIdentifier(String value, String fallback) {
        Objects.requireNonNull(value, "value");
        String normalized = value.trim().toLowerCase(java.util.Locale.ROOT);
        if (normalized.isEmpty()) {
            return fallback;
        }
        if (normalized.length() > 128 || !normalized.matches("[a-z0-9_.:/-]+")) {
            throw new IllegalArgumentException("invalid identifier");
        }
        return normalized;
    }

    @Override
    public void copyFrom(ICharacterProgression source) {
        Objects.requireNonNull(source, "source");
        for (LongStat stat : LongStat.values()) {
            setValue(stat, source.getValue(stat));
        }
        setRaceId(source.getRaceId());
        setClassId(source.getClassId());
        setActiveFormId(source.getActiveFormId());
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag root = new CompoundTag();
        root.putString("schema_version", "2");
        root.putString("race_id", raceId);
        root.putString("class_id", classId);
        root.putString("active_form_id", activeFormId);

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
        if (root.contains("race_id", Tag.TAG_STRING)) {
            setRaceId(root.getString("race_id"));
        }
        if (root.contains("class_id", Tag.TAG_STRING)) {
            setClassId(root.getString("class_id"));
        }
        if (root.contains("active_form_id", Tag.TAG_STRING)) {
            setActiveFormId(root.getString("active_form_id"));
        }
    }
}
