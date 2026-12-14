package com.originalverse.domain;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public enum EnergyDiscipline {
    NONE,
    VITAL_FORCE,
    DREAD_CURRENT,
    BREATH_FORMS,
    HEMAL_ARTS,
    MANA,
    SPIRIT_ESSENCE,
    CINARY_CORE,
    RESONANCE,
    VOID_TENSION,
    VERDANT_PULSE,
    TIDAL_PRESSURE,
    AERIAL_FLOW,
    LUMEN;

    public String id() {
        if (this == CINARY_CORE) return "cinerary_core";
        return name().toLowerCase(Locale.ROOT);
    }

    public static EnergyDiscipline fromId(String id) {
        if (id == null || id.isBlank()) return VITAL_FORCE;
        return Arrays.stream(values())
                .filter(value -> value != NONE && value.id().equals(id))
                .findFirst().orElse(VITAL_FORCE);
    }

    public static List<String> ids() {
        return Arrays.stream(values())
                .filter(value -> value != NONE)
                .map(EnergyDiscipline::id)
                .toList();
    }

    public static EnergyDiscipline affinityForSpecies(String speciesId) {
        return switch (speciesId) {
            case "emberkin", "cinerian", "draconic", "wyrmblood" -> CINARY_CORE;
            case "glassborn", "resonant" -> RESONANCE;
            case "mycelian", "verdant" -> VERDANT_PULSE;
            case "abyssari", "tideborn" -> TIDAL_PRESSURE;
            case "ferrosanguine" -> HEMAL_ARTS;
            case "riftbound", "umbral", "hollowborn" -> VOID_TENSION;
            case "skyrend" -> AERIAL_FLOW;
            case "astral", "lumenborn" -> LUMEN;
            default -> VITAL_FORCE;
        };
    }

    public static EnergyDiscipline defaultForSpecies(String speciesId) {
        return switch (speciesId) {
            case "human" -> VITAL_FORCE;
            case "emberkin", "cinerian", "draconic", "wyrmblood" -> CINARY_CORE;
            case "glassborn", "resonant" -> RESONANCE;
            case "mycelian", "verdant" -> VERDANT_PULSE;
            case "abyssari", "tideborn" -> TIDAL_PRESSURE;
            case "ferrosanguine" -> HEMAL_ARTS;
            case "riftbound", "umbral", "hollowborn" -> VOID_TENSION;
            case "skyrend" -> AERIAL_FLOW;
            case "astral", "lumenborn" -> LUMEN;
            default -> VITAL_FORCE;
        };
    }
}
