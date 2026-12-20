package com.japa.long2.core;

import com.japa.long2.config.Long2Config.NumericMode;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class Long128MathTest {
    @Test
    void signed64By64MatchesBigIntegerAcrossDeterministicSamples() {
        Random random = new Random(0x12864L);
        for (int i = 0; i < 10_000; i++) {
            long left = random.nextLong();
            long right = random.nextLong();
            BigInteger expected = BigInteger.valueOf(left).multiply(BigInteger.valueOf(right));
            assertEquals(expected,
                    Long128Math.multiply64x64(left, right, NumericMode.SIGNED).toSignedBigInteger());
        }
    }

    @Test
    void unsigned64By64MatchesBigIntegerAcrossDeterministicSamples() {
        Random random = new Random(0x64_128L);
        for (int i = 0; i < 10_000; i++) {
            long left = random.nextLong();
            long right = random.nextLong();
            BigInteger unsignedLeft = new BigInteger(Long.toUnsignedString(left));
            BigInteger unsignedRight = new BigInteger(Long.toUnsignedString(right));
            BigInteger expected = unsignedLeft.multiply(unsignedRight);
            assertEquals(expected,
                    Long128Math.multiply64x64(left, right, NumericMode.UNSIGNED).toUnsignedBigInteger());
        }
    }

    @Test
    void carryMovesAcrossTheLowWordBoundary() {
        Long128 result = Long128Math.add(new Long128(0, -1L), Long128.ONE, NumericMode.SIGNED);
        assertEquals(1L, result.high());
        assertEquals(0L, result.low());
    }

    @Test
    void signedOverflowIsRejected() {
        Long128 max = Long128.fromSignedBigInteger(Long128.SIGNED_MAX);
        assertThrows(ArithmeticException.class,
                () -> Long128Math.add(max, Long128.ONE, NumericMode.SIGNED));
    }

    @Test
    void unsignedOverflowIsRejected() {
        Long128 max = Long128.fromUnsignedBigInteger(Long128.UNSIGNED_MAX);
        assertThrows(ArithmeticException.class,
                () -> Long128Math.add(max, Long128.ONE, NumericMode.UNSIGNED));
    }

    @Test
    void divisionAndRemainderAreExact() {
        Long128 dividend = Long128.fromSignedBigInteger(BigInteger.valueOf(1000));
        Long128 divisor = Long128.fromSignedBigInteger(BigInteger.valueOf(33));
        assertEquals(BigInteger.valueOf(30),
                Long128Math.divide(dividend, divisor, NumericMode.SIGNED).toSignedBigInteger());
        assertEquals(BigInteger.TEN,
                Long128Math.remainder(dividend, divisor, NumericMode.SIGNED).toSignedBigInteger());
    }
}
