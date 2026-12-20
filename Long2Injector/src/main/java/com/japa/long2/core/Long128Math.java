package com.japa.long2.core;

import com.japa.long2.config.Long2Config.NumericMode;
import java.math.BigInteger;
import java.util.Objects;

/** Checked arithmetic with a native 64x64-to-128 fast path. */
public final class Long128Math {
    private Long128Math() {}

    private static BigInteger value(Long128 value, NumericMode mode) {
        return mode == NumericMode.UNSIGNED ? value.toUnsignedBigInteger() : value.toSignedBigInteger();
    }

    private static Long128 checked(BigInteger value, NumericMode mode) {
        return mode == NumericMode.UNSIGNED
                ? Long128.fromUnsignedBigInteger(value)
                : Long128.fromSignedBigInteger(value);
    }

    public static Long128 multiply64x64(long left, long right, NumericMode mode) {
        Objects.requireNonNull(mode, "mode");
        long low = left * right;
        long high = Math.multiplyHigh(left, right);
        if (mode == NumericMode.UNSIGNED) {
            if (left < 0L) high += right;
            if (right < 0L) high += left;
        }
        return new Long128(high, low);
    }

    public static Long128 add(Long128 left, Long128 right, NumericMode mode) {
        Objects.requireNonNull(left, "left");
        Objects.requireNonNull(right, "right");
        Objects.requireNonNull(mode, "mode");
        return checked(value(left, mode).add(value(right, mode)), mode);
    }

    public static Long128 subtract(Long128 left, Long128 right, NumericMode mode) {
        Objects.requireNonNull(left, "left");
        Objects.requireNonNull(right, "right");
        Objects.requireNonNull(mode, "mode");
        return checked(value(left, mode).subtract(value(right, mode)), mode);
    }

    public static Long128 multiply(Long128 left, Long128 right, NumericMode mode) {
        Objects.requireNonNull(left, "left");
        Objects.requireNonNull(right, "right");
        Objects.requireNonNull(mode, "mode");

        if (mode == NumericMode.SIGNED && left.fitsSignedLong() && right.fitsSignedLong()) {
            return multiply64x64(left.longValueExact(), right.longValueExact(), mode);
        }
        if (mode == NumericMode.UNSIGNED && left.high() == 0L && right.high() == 0L) {
            return multiply64x64(left.low(), right.low(), mode);
        }
        return checked(value(left, mode).multiply(value(right, mode)), mode);
    }

    public static Long128 divide(Long128 dividend, Long128 divisor, NumericMode mode) {
        Objects.requireNonNull(dividend, "dividend");
        Objects.requireNonNull(divisor, "divisor");
        Objects.requireNonNull(mode, "mode");
        BigInteger denominator = value(divisor, mode);
        if (denominator.signum() == 0) throw new ArithmeticException("Division by zero");
        return checked(value(dividend, mode).divide(denominator), mode);
    }

    public static Long128 remainder(Long128 dividend, Long128 divisor, NumericMode mode) {
        Objects.requireNonNull(dividend, "dividend");
        Objects.requireNonNull(divisor, "divisor");
        Objects.requireNonNull(mode, "mode");
        BigInteger denominator = value(divisor, mode);
        if (denominator.signum() == 0) throw new ArithmeticException("Division by zero");
        return checked(value(dividend, mode).remainder(denominator), mode);
    }
}
