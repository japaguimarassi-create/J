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
        assertEquals(0, progression.getNoseStyle());
        assertEquals(0, progression.getMouthStyle());
        assertEquals(0, progression.getEyeStyle());
    }

    @Test
    void clampsAppearanceOptions() {
        CharacterProgression progression = new CharacterProgression();
        progression.setNoseStyle(7);
        progression.setMouthStyle(-2);
        progression.setEyeStyle(99);
        progression.setHairStyle(99);
        progression.setHairColor(90);

        assertEquals(1, progression.getNoseStyle());
        assertEquals(0, progression.getMouthStyle());
        assertEquals(5, progression.getEyeStyle());
        assertEquals(7, progression.getHairStyle());
        assertEquals(7, progression.getHairColor());
    }

    @Test
    void preservesIdentityAndLongStatsAcrossNbtRoundTrip() {
        CharacterProgression original = new CharacterProgression();
        original.setRaceId("namekian");
        original.setClassId("spiritualist");
        original.setActiveFormId("potential_unleashed");
        original.setValue(LongStat.POWER_LEVEL, 9_000_000_000L);
        original.setAppearanceEnabled(true);
        original.setNoseStyle(1);
        original.setMouthStyle(2);
        original.setEyeStyle(5);
        original.setHairStyle(4);
        original.setHairColor(7);
        original.setAppearanceEra("gt");

        CompoundTag saved = original.serializeNBT();
        CharacterProgression restored = new CharacterProgression();
        restored.deserializeNBT(saved);

        assertEquals("namekian", restored.getRaceId());
        assertEquals("spiritualist", restored.getClassId());
        assertEquals("potential_unleashed", restored.getActiveFormId());
        assertEquals(9_000_000_000L, restored.getValue(LongStat.POWER_LEVEL));
        org.junit.jupiter.api.Assertions.assertTrue(restored.isAppearanceEnabled());
        assertEquals(1, restored.getNoseStyle());
        assertEquals(2, restored.getMouthStyle());
        assertEquals(5, restored.getEyeStyle());
        assertEquals(4, restored.getHairStyle());
        assertEquals(7, restored.getHairColor());
        assertEquals("gt", restored.getAppearanceEra());
    }
}
