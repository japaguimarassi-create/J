package br.com.japa.dbzur.core.progression;

import java.util.Arrays;
import java.util.Optional;

public enum LongStat {
    POWER_LEVEL("power_level", 0L),
    EXPERIENCE("experience", 0L),
    TRAINING_POINTS("training_points", 0L),
    KI_CURRENT("ki_current", 0L),
    KI_MAXIMUM("ki_maximum", 0L),
    KI_REGENERATION("ki_regeneration", 1L),
    STAMINA_CURRENT("stamina_current", 0L),
    STAMINA_MAXIMUM("stamina_maximum", 0L),
    STAMINA_REGENERATION("stamina_regeneration", 1L),
    DIVINE_ENERGY_CURRENT("divine_energy_current", 0L),
    DIVINE_ENERGY_MAXIMUM("divine_energy_maximum", 0L),
    STRENGTH("strength", 0L),
    DEXTERITY("dexterity", 0L),
    CONSTITUTION("constitution", 0L),
    WILLPOWER("willpower", 0L),
    MIND("mind", 0L),
    CONCENTRATION("concentration", 0L),
    POTENTIAL("potential", 100L),
    TRANSFORMATION_MASTERY("transformation_mastery", 0L),
    TECHNIQUE_MASTERY("technique_mastery", 0L),
    DEFENSE_MASTERY("defense_mastery", 0L),
    MELEE_MASTERY("melee_mastery", 0L),
    FLIGHT_MASTERY("flight_mastery", 0L),
    BIOLOGICAL_AGE_TICKS("biological_age_ticks", 0L),
    LIFETIME_TICKS("lifetime_ticks", 0L),
    ZENKAI_COUNT("zenkai_count", 0L),
    GENERATION("generation", 1L),
    TRAINING_SESSIONS("training_sessions", 0L);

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

    public static Optional<LongStat> byKey(String key) {
        return Arrays.stream(values()).filter(stat -> stat.key.equals(key)).findFirst();
    }
}
