package br.com.japa.dbzur.core.ki;

import br.com.japa.dbzur.core.progression.CharacterProgression;
import br.com.japa.dbzur.core.progression.LongStat;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class KiServiceTest {
    @Test
    void spendsBothResourcesTogether() {
        CharacterProgression data = new CharacterProgression();
        data.setValue(LongStat.KI_CURRENT, 100L);
        data.setValue(LongStat.STAMINA_CURRENT, 50L);

        assertTrue(KiService.spend(data, 40L, 20L));
        assertEquals(60L, data.getValue(LongStat.KI_CURRENT));
        assertEquals(30L, data.getValue(LongStat.STAMINA_CURRENT));
    }

    @Test
    void doesNotSpendEitherResourceWhenOneIsInsufficient() {
        CharacterProgression data = new CharacterProgression();
        data.setValue(LongStat.KI_CURRENT, 100L);
        data.setValue(LongStat.STAMINA_CURRENT, 5L);

        assertFalse(KiService.spend(data, 40L, 20L));
        assertEquals(100L, data.getValue(LongStat.KI_CURRENT));
        assertEquals(5L, data.getValue(LongStat.STAMINA_CURRENT));
    }

    @Test
    void regenerationRespectsConfiguredMaximums() {
        CharacterProgression data = new CharacterProgression();
        data.setValue(LongStat.KI_MAXIMUM, 100L);
        data.setValue(LongStat.KI_CURRENT, 95L);
        data.setValue(LongStat.STAMINA_MAXIMUM, 40L);
        data.setValue(LongStat.STAMINA_CURRENT, 39L);

        KiService.regenerate(data, 20L, 20L);

        assertEquals(100L, data.getValue(LongStat.KI_CURRENT));
        assertEquals(40L, data.getValue(LongStat.STAMINA_CURRENT));
    }
}
