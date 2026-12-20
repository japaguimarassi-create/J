package com.japaguimarassi.arsenalanomaly.vengeance;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;

public final class VengeanceRuleTest {
    private VengeanceRuleTest() {
    }

    public static void run() {
        ResourceLocation source = new ResourceLocation("testaddon", "eligible_human");
        ResourceLocation replacement = new ResourceLocation("testaddon", "vengeful_form");
        VengeanceRule rule = new VengeanceRule(source, replacement);

        require(rule.sourceEntity().equals(source), "The source entity ID must be retained");
        require(rule.replacementEntity().equals(replacement), "The replacement entity ID must be retained");

        VengeanceRegistry.replaceDatapackRules(Map.of(source, rule));
        require(VengeanceRegistry.get(source) == rule, "The registry must resolve the configured source ID");
        require(VengeanceRegistry.get(new ResourceLocation("testaddon", "unknown")) == null,
                "Unconfigured source IDs must have no consequence");
        VengeanceRegistry.replaceDatapackRules(Map.of());

        boolean rejected = false;
        try {
            new VengeanceRule(null, replacement);
        } catch (IllegalArgumentException expected) {
            rejected = true;
        }
        require(rejected, "Rules with missing entity IDs must be rejected");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
