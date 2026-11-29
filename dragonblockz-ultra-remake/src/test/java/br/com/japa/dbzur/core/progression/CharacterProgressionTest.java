package br.com.japa.dbzur.core.progression;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class CharacterProgressionTest {
    @Test
    void storesCharacterIdentity() {
        CharacterProgression progression = new CharacterProgression();
        progression.setRaceId("saiyan");
        progression.setClassId("warrior");
        progression.setActiveFormId("super_saiyan");

        assertEquals("saiyan", progression.getRaceId());
        assertEquals("warrior", progression.getClassId());
        assertEquals("super_saiyan", progression.getActiveFormId());
    }

    @Test
    void preservesIdentityAndLongStatsAcrossNbtRoundTrip() {
        CharacterProgression original = new CharacterProgression();
        original.setRaceId("namekian");
        original.setClassId("spiritualist");
        original.setActiveFormId("potential_unleashed");
        original.setValue(LongStat.POWER_LEVEL, 9_000_000_000L);

        CompoundTag saved = original.serializeNBT();
        CharacterProgression restored = new CharacterProgression();
        restored.deserializeNBT(saved);

        assertEquals("namekian", restored.getRaceId());
        assertEquals("spiritualist", restored.getClassId());
        assertEquals("potential_unleashed", restored.getActiveFormId());
        assertEquals(9_000_000_000L, restored.getValue(LongStat.POWER_LEVEL));
    }
}
