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
    private boolean appearanceEnabled;
    private int noseStyle;
    private int mouthStyle;
    private int eyeStyle;
    private int hairStyle = 1;
    private int hairColor;
    private String appearanceEra = "z";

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

    @Override
    public boolean isAppearanceEnabled() {
        return appearanceEnabled;
    }

    @Override
    public void setAppearanceEnabled(boolean enabled) {
        appearanceEnabled = enabled;
    }

    @Override
    public int getNoseStyle() {
        return noseStyle;
    }

    @Override
    public void setNoseStyle(int style) {
        noseStyle = Math.max(0, Math.min(1, style));
    }

    @Override
    public int getMouthStyle() {
        return mouthStyle;
    }

    @Override
    public void setMouthStyle(int style) {
        mouthStyle = Math.max(0, Math.min(2, style));
    }

    @Override
    public int getEyeStyle() {
        return eyeStyle;
    }

    @Override
    public void setEyeStyle(int style) {
        eyeStyle = Math.max(0, Math.min(5, style));
    }

    @Override
    public int getHairStyle() {
        return hairStyle;
    }

    @Override
    public void setHairStyle(int style) {
        hairStyle = Math.max(0, Math.min(7, style));
    }

    @Override
    public int getHairColor() {
        return hairColor;
    }

    @Override
    public void setHairColor(int color) {
        hairColor = Math.max(0, Math.min(7, color));
    }

    @Override
    public String getAppearanceEra() {
        return appearanceEra;
    }

    @Override
    public void setAppearanceEra(String era) {
        String normalized = era == null ? "z" : era.trim().toLowerCase(java.util.Locale.ROOT);
        appearanceEra = switch (normalized) {
            case "classic", "z", "gt", "super" -> normalized;
            default -> "z";
        };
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
        setAppearanceEnabled(source.isAppearanceEnabled());
        setNoseStyle(source.getNoseStyle());
        setMouthStyle(source.getMouthStyle());
        setEyeStyle(source.getEyeStyle());
        setHairStyle(source.getHairStyle());
        setHairColor(source.getHairColor());
        setAppearanceEra(source.getAppearanceEra());
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag root = new CompoundTag();
        root.putString("schema_version", "4");
        root.putString("race_id", raceId);
        root.putString("class_id", classId);
        root.putString("active_form_id", activeFormId);
        root.putBoolean("appearance_enabled", appearanceEnabled);
        root.putInt("nose_style", noseStyle);
        root.putInt("mouth_style", mouthStyle);
        root.putInt("eye_style", eyeStyle);
        root.putInt("hair_style", hairStyle);
        root.putInt("hair_color", hairColor);
        root.putString("appearance_era", appearanceEra);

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
        if (root.contains("appearance_enabled", Tag.TAG_BYTE)) setAppearanceEnabled(root.getBoolean("appearance_enabled"));
        if (root.contains("nose_style", Tag.TAG_INT)) setNoseStyle(root.getInt("nose_style"));
        if (root.contains("mouth_style", Tag.TAG_INT)) setMouthStyle(root.getInt("mouth_style"));
        if (root.contains("eye_style", Tag.TAG_INT)) setEyeStyle(root.getInt("eye_style"));
        if (root.contains("hair_style", Tag.TAG_INT)) setHairStyle(root.getInt("hair_style"));
        if (root.contains("hair_color", Tag.TAG_INT)) setHairColor(root.getInt("hair_color"));
        if (root.contains("appearance_era", Tag.TAG_STRING)) setAppearanceEra(root.getString("appearance_era"));
    }
}
