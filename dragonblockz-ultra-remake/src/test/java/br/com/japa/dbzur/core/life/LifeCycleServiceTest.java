package br.com.japa.dbzur.core.life;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
}
