package br.com.japa.dbzur.core.content;

import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class MechanicDefinitionValidatorTest {
    @Test
    void acceptsCompleteRaceDefinition() {
        String raw = """
            {
              "schema": 1,
              "category": "races",
              "name": "Saiyan",
              "description": "A warrior lineage with adaptive growth.",
              "parameters": {
                "family": "saiyan",
                "lifespan_years": 90,
                "base_stats": {"strength": 12, "constitution": 10}
              }
            }
            """;

        assertDoesNotThrow(() -> MechanicDefinitionValidator.validate(
            "races",
            new ResourceLocation("dbzur", "saiyan"),
            JsonParser.parseString(raw).getAsJsonObject()
        ));
    }

    @Test
    void rejectsMissingDescription() {
        String raw = """
            {
              "schema": 1,
              "category": "races",
              "name": "Saiyan",
              "parameters": {
                "family": "saiyan",
                "lifespan_years": 90,
                "base_stats": {"strength": 12}
              }
            }
            """;

        assertThrows(IllegalArgumentException.class, () -> MechanicDefinitionValidator.validate(
            "races",
            new ResourceLocation("dbzur", "saiyan"),
            JsonParser.parseString(raw).getAsJsonObject()
        ));
    }

    @Test
    void rejectsCategoryMismatch() {
        String raw = """
            {
              "schema": 1,
              "category": "forms",
              "name": "Ascendant",
              "description": "A transformation state.",
              "parameters": {
                "race_family": "saiyan",
                "required_power": 100,
                "power_multiplier": 2.0
              }
            }
            """;

        assertThrows(IllegalArgumentException.class, () -> MechanicDefinitionValidator.validate(
            "races",
            new ResourceLocation("dbzur", "ascendant"),
            JsonParser.parseString(raw).getAsJsonObject()
        ));
    }

    @Test
    void rejectsMissingCategoryMechanics() {
        String raw = """
            {
              "schema": 1,
              "category": "techniques",
              "name": "Focused Pulse",
              "description": "A controlled energy strike.",
              "parameters": {
                "kind": "projectile"
              }
            }
            """;

        assertThrows(IllegalArgumentException.class, () -> MechanicDefinitionValidator.validate(
            "techniques",
            new ResourceLocation("dbzur", "focused_pulse"),
            JsonParser.parseString(raw).getAsJsonObject()
        ));
    }
}
