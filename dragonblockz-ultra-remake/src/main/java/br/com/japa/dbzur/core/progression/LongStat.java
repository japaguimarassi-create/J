package br.com.japa.dbzur.core.progression;

public enum LongStat {
    POWER_LEVEL("power_level", 0L),
    EXPERIENCE("experience", 0L),
    TRAINING_POINTS("training_points", 0L),
    KI_CURRENT("ki_current", 0L),
    KI_MAXIMUM("ki_maximum", 0L),
    DIVINE_ENERGY_CURRENT("divine_energy_current", 0L),
    DIVINE_ENERGY_MAXIMUM("divine_energy_maximum", 0L),
    STRENGTH("strength", 0L),
    DEXTERITY("dexterity", 0L),
    CONSTITUTION("constitution", 0L),
    WILLPOWER("willpower", 0L),
    MIND("mind", 0L),
    CONCENTRATION("concentration", 0L),
    TRANSFORMATION_MASTERY("transformation_mastery", 0L),
    BIOLOGICAL_AGE_TICKS("biological_age_ticks", 0L),
    LIFETIME_TICKS("lifetime_ticks", 0L),
    ZENKAI_COUNT("zenkai_count", 0L),
    GENERATION("generation", 1L);

    private final String key;
    private final long defaultValue;

    LongStat(String key, long defaultValue) {
        this.key = key;
        this.defaultValue = defaultValue;
    }

    public String key() {
        return key;
    }

    public long defaultValue() {
        return defaultValue;
    }

    public long minimumValue() {
        return 0L;
    }

    public long maximumValue() {
        return Long.MAX_VALUE;
    }
}
