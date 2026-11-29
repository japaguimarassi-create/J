package br.com.japa.dbzur.core.progression;

public final class LongValueMath {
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
}
