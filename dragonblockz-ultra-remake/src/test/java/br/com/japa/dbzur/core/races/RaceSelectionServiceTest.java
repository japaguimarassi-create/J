package br.com.japa.dbzur.core.races;

import br.com.japa.dbzur.core.content.MechanicDefinition;
import br.com.japa.dbzur.core.content.MechanicsCatalog;
import br.com.japa.dbzur.core.forms.TransformationService;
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

final class RaceSelectionServiceTest {
    @AfterEach
    void resetCatalog() {
        MechanicsCatalog.replaceAll(Map.of());
    }

    @Test
    void selectsHybridRaceAndEnablesSaiyanFamilyForms() {
        MechanicDefinition race = MechanicDefinition.parse(
            "races",
            new ResourceLocation("dbzur", "half_saiyan"),
            JsonParser.parseString("""
                {"schema":1,"category":"races","name":"Half-Saiyan","description":"A hybrid Saiyan lineage.",
                 "parameters":{"family":"saiyan","lifespan_years":100,
                 "base_stats":{"strength":12,"dexterity":8,"constitution":9,"willpower":10,"mind":7,"concentration":6},
                 "ki_capacity":2000,"stamina_capacity":1500,"ki_regeneration":3,"stamina_regeneration":2,
                 "hybrid":true}}
                """).getAsJsonObject()
        );
        MechanicDefinition form = MechanicDefinition.parse(
            "forms",
            new ResourceLocation("dbzur", "super_saiyan"),
            JsonParser.parseString("""
                {"schema":1,"category":"forms","name":"Super Saiyan","description":"A golden ascendant state.",
                 "parameters":{"race_family":"saiyan","required_power":1,"minimum_mastery":0,"power_multiplier":2.0,
                 "ki_drain_per_second":1,"stamina_drain_per_second":0,"unlock_condition":"power","visual_profile":"golden"}}
                """).getAsJsonObject()
        );
        MechanicsCatalog.replaceAll(Map.of(
            "races", Map.of(race.id(), race),
            "forms", Map.of(form.id(), form)
        ));

        CharacterProgression data = new CharacterProgression();
        RaceSelectionService.Result result = RaceSelectionService.select(data, "half_saiyan");

        assertTrue(result.success());
        assertEquals("half_saiyan", data.getRaceId());
        assertEquals(52L, data.getValue(LongStat.POWER_LEVEL));
        assertEquals(2000L, data.getValue(LongStat.KI_MAXIMUM));
        assertEquals(2000L, data.getValue(LongStat.KI_CURRENT));
        assertEquals(1500L, data.getValue(LongStat.STAMINA_CURRENT));
        assertTrue(TransformationService.activate(data, "super_saiyan").success());
    }

    @Test
    void unknownRaceDoesNotMutateCharacter() {
        CharacterProgression data = new CharacterProgression();

        RaceSelectionService.Result result = RaceSelectionService.select(data, "missing_race");

        assertFalse(result.success());
        assertEquals("human", data.getRaceId());
        assertEquals(0L, data.getValue(LongStat.POWER_LEVEL));
    }
}
