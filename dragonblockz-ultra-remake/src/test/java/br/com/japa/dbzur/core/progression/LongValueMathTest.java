package br.com.japa.dbzur.core.progression;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class LongValueMathTest {
    @Test
    void preservesValuesAboveIntegerRange() {
        assertEquals(8_000_000_000L, LongValueMath.clamp(8_000_000_000L, 0L, Long.MAX_VALUE));
    }

    @Test
    void saturatesPositiveOverflow() {
        assertEquals(
            Long.MAX_VALUE,
            LongValueMath.saturatingAdd(Long.MAX_VALUE, 1L, 0L, Long.MAX_VALUE)
        );
    }

    @Test
    void clampsNegativeOverflowToMinimum() {
        assertEquals(
            0L,
            LongValueMath.saturatingAdd(0L, Long.MIN_VALUE, 0L, Long.MAX_VALUE)
        );
    }

    @Test
    void clampsValuesBelowTheMinimum() {
        assertEquals(0L, LongValueMath.clamp(-5L, 0L, Long.MAX_VALUE));
    }

    @Test
    void rejectsInvalidBounds() {
        assertThrows(
            IllegalArgumentException.class,
            () -> LongValueMath.clamp(1L, 5L, 2L)
        );
    }
}
