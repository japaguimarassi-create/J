package com.originalverse.domain;

import java.util.List;
import java.util.Objects;

public record SpeciesDefinition(String id, String displayName, List<String> lineages,
                                EnergyDiscipline naturalAffinity, int vitality, int agility, int potential) {
    public SpeciesDefinition {
        Objects.requireNonNull(id);
        Objects.requireNonNull(displayName);
        Objects.requireNonNull(lineages);
        Objects.requireNonNull(naturalAffinity);
        lineages = List.copyOf(lineages);
        if (!id.matches("[a-z0-9_]+") || lineages.isEmpty())
            throw new IllegalArgumentException("Invalid species identity or empty lineage list");
        if (!valid(vitality) || !valid(agility) || !valid(potential))
            throw new IllegalArgumentException("Species attributes must be in range 0..100");
    }
    private static boolean valid(int value) { return value >= 0 && value <= 100; }
}
