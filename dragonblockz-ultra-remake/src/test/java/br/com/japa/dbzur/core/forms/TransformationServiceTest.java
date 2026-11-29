package br.com.japa.dbzur.core.forms;

import br.com.japa.dbzur.core.content.MechanicDefinition;
import br.com.japa.dbzur.core.content.MechanicsCatalog;
import br.com.japa.dbzur.core.progression.CharacterProgression;
import br.com.japa.dbzur.core.progression.LongStat;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class TransformationServiceTest {
    @AfterEach
    void clearCatalog() {
        MechanicsCatalog.replaceAll(Map.of());
    }

    @Test
    void activatesOnlyWhenRequirementsAreMet() {
        MechanicDefinition race = race("saiyan", "saiyan");
        MechanicDefinition form = form("super_saiyan", "saiyan", 100L, 5L);
        MechanicsCatalog.replaceAll(Map.of(
            "races", Map.of(race.id(), race),
            "forms", Map.of(form.id(), form)
        ));
        CharacterProgression data = new CharacterProgression();
        data.setRaceId("saiyan");
        data.setValue(LongStat.POWER_LEVEL, 100L);
        data.setValue(LongStat.TRANSFORMATION_MASTERY, 5L);

        TransformationService.Result result = TransformationService.activate(data, "super_saiyan");

        assertTrue(result.success());
        assertEquals("super_saiyan", data.getActiveFormId());
    }

    @Test
    void rejectsFormsWithInsufficientPower() {
        MechanicDefinition race = race("saiyan", "saiyan");
        MechanicDefinition form = form("super_saiyan", "saiyan", 100L, 5L);
        MechanicsCatalog.replaceAll(Map.of(
            "races", Map.of(race.id(), race),
            "forms", Map.of(form.id(), form)
        ));
        CharacterProgression data = new CharacterProgression();
        data.setRaceId("saiyan");
        data.setValue(LongStat.POWER_LEVEL, 99L);
        data.setValue(LongStat.TRANSFORMATION_MASTERY, 5L);

        assertFalse(TransformationService.activate(data, "super_saiyan").success());
        assertEquals("", data.getActiveFormId());
    }

    private static MechanicDefinition race(String id, String family) {
        return MechanicDefinition.parse("races", new ResourceLocation("dbzur", id), JsonParser.parseString("""
            {"schema":1,"category":"races","name":"Saiyan","description":"Warrior lineage.",
             "parameters":{"family":"%s","lifespan_years":90,"base_stats":{},"ki_capacity":1000,
             "stamina_capacity":1000,"ki_regeneration":1,"stamina_regeneration":1}}
            """.formatted(family)).getAsJsonObject());
    }

    private static MechanicDefinition form(String id, String family, long power, long mastery) {
        return MechanicDefinition.parse("forms", new ResourceLocation("dbzur", id), JsonParser.parseString("""
            {"schema":1,"category":"forms","name":"Super Saiyan","description":"A controlled ascendant state.",
             "parameters":{"race_family":"%s","required_power":%d,"minimum_mastery":%d,"power_multiplier":2.0,
             "ki_drain_per_second":1,"stamina_drain_per_second":0,"unlock_condition":"power_and_mastery",
             "visual_profile":"golden_aura"}}
            """.formatted(family, power, mastery)).getAsJsonObject());
    }
}
