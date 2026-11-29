package br.com.japa.dbzur.core.progression;

import java.math.BigInteger;

public final class LongValueMath {
    private static final BigInteger LONG_MAX = BigInteger.valueOf(Long.MAX_VALUE);

    private LongValueMath() {
    }

    public static long clamp(long value, long minimum, long maximum) {
        if (minimum > maximum) {
            throw new IllegalArgumentException("minimum cannot exceed maximum");
        }
        return Math.max(minimum, Math.min(maximum, value));
    }

    public static long saturatingAdd(long current, long delta, long minimum, long maximum) {
        if (minimum > maximum) {
            throw new IllegalArgumentException("minimum cannot exceed maximum");
        }

        long result;
        try {
            result = Math.addExact(current, delta);
        } catch (ArithmeticException exception) {
            result = delta >= 0L ? Long.MAX_VALUE : Long.MIN_VALUE;
        }

        return clamp(result, minimum, maximum);
    }

    public static long saturatingMultiply(long left, long right, long minimum, long maximum) {
        if (minimum > maximum) {
            throw new IllegalArgumentException("minimum cannot exceed maximum");
        }

        long result;
        try {
            result = Math.multiplyExact(left, right);
        } catch (ArithmeticException exception) {
            result = ((left ^ right) < 0L) ? Long.MIN_VALUE : Long.MAX_VALUE;
        }

        return clamp(result, minimum, maximum);
    }

    public static long progressionCost(long current, long units, long baseCost, long growth) {
        if (current < 0L || units < 0L || baseCost < 0L || growth < 0L) {
            throw new IllegalArgumentException("progression inputs cannot be negative");
        }
        if (units == 0L) {
            return 0L;
        }

        BigInteger count = BigInteger.valueOf(units);
        BigInteger currentValue = BigInteger.valueOf(current);
        BigInteger base = BigInteger.valueOf(baseCost);
        BigInteger growthValue = BigInteger.valueOf(growth);
        BigInteger steppedCurrent = count.multiply(currentValue)
            .add(count.multiply(count.subtract(BigInteger.ONE)).divide(BigInteger.TWO));
        BigInteger total = count.multiply(base).add(growthValue.multiply(steppedCurrent));
        return total.compareTo(LONG_MAX) >= 0 ? Long.MAX_VALUE : total.longValue();
    }
}
