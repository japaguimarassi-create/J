package br.com.japa.dbzur.core.life;

import br.com.japa.dbzur.core.progression.CharacterProgression;
import br.com.japa.dbzur.core.progression.LongStat;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class LifeCycleServiceTest {
    @Test
    void resolvesLifeStagesAtExactYearBoundaries() {
        long ticks = LifeCycleService.TICKS_PER_YEAR;
        assertEquals("child", LifeCycleService.stageFor(7L * ticks, ticks, 8L, 18L, 60L));
        assertEquals("teen", LifeCycleService.stageFor(8L * ticks, ticks, 8L, 18L, 60L));
        assertEquals("adult", LifeCycleService.stageFor(18L * ticks, ticks, 8L, 18L, 60L));
        assertEquals("elder", LifeCycleService.stageFor(60L * ticks, ticks, 8L, 18L, 60L));
    }

    @Test
    void rejectsInvalidAgeBoundaries() {
        assertThrows(IllegalArgumentException.class, () -> LifeCycleService.stageFor(0L, 0L, 8L, 18L, 60L));
        assertThrows(IllegalArgumentException.class, () -> LifeCycleService.stageFor(0L, 10L, 18L, 8L, 60L));
    }

    @Test
    void detectsLifeExpirationAgainstRaceLifespan() {
        CharacterProgression data = new CharacterProgression();
        data.setValue(LongStat.BIOLOGICAL_AGE_TICKS, 80L * LifeCycleService.TICKS_PER_YEAR);
        assertTrue(LifeCycleService.hasReachedLifespan(data));
        data.setValue(LongStat.BIOLOGICAL_AGE_TICKS, 79L * LifeCycleService.TICKS_PER_YEAR);
        assertFalse(LifeCycleService.hasReachedLifespan(data));
    }

    @Test
    void startsANewGenerationAfterNaturalDeath() {
        CharacterProgression data = new CharacterProgression();
        data.setValue(LongStat.BIOLOGICAL_AGE_TICKS, 80L * LifeCycleService.TICKS_PER_YEAR);
        data.setValue(LongStat.LIFETIME_TICKS, 90L * LifeCycleService.TICKS_PER_YEAR);
        data.setValue(LongStat.GENERATION, 4L);
        data.setActiveFormId("super_saiyan");

        LifeCycleService.beginNextGeneration(data);

        assertEquals(0L, data.getValue(LongStat.BIOLOGICAL_AGE_TICKS));
        assertEquals(90L * LifeCycleService.TICKS_PER_YEAR, data.getValue(LongStat.LIFETIME_TICKS));
        assertEquals(5L, data.getValue(LongStat.GENERATION));
        assertEquals("", data.getActiveFormId());
    }
}
