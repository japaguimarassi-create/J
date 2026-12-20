package com.japa.long2.core;

import java.math.BigInteger;
import java.util.Objects;

/** Immutable 128-bit bit pattern represented by two 64-bit words. */
public final class Long128 implements Comparable<Long128> {
    public static final int BITS = 128;
    public static final BigInteger MODULUS = BigInteger.ONE.shiftLeft(BITS);
    public static final BigInteger SIGNED_MIN = BigInteger.ONE.shiftLeft(127).negate();
    public static final BigInteger SIGNED_MAX = BigInteger.ONE.shiftLeft(127).subtract(BigInteger.ONE);
    public static final BigInteger UNSIGNED_MAX = MODULUS.subtract(BigInteger.ONE);
    private static final BigInteger TWO_64 = BigInteger.ONE.shiftLeft(64);
    private static final BigInteger MASK_64 = TWO_64.subtract(BigInteger.ONE);

    public static final Long128 ZERO = new Long128(0L, 0L);
    public static final Long128 ONE = new Long128(0L, 1L);

    private final long high;
    private final long low;

    public Long128(long high, long low) {
        this.high = high;
        this.low = low;
    }

    public long high() { return high; }
    public long low() { return low; }

    public static Long128 fromLong(long value) {
        return new Long128(value < 0 ? -1L : 0L, value);
    }

    public static Long128 fromSignedBigInteger(BigInteger value) {
        Objects.requireNonNull(value, "value");
        if (value.compareTo(SIGNED_MIN) < 0 || value.compareTo(SIGNED_MAX) > 0) {
            throw new ArithmeticException("Signed 128-bit overflow: " + value);
        }
        return fromBits(value.signum() < 0 ? value.add(MODULUS) : value);
    }

    public static Long128 fromUnsignedBigInteger(BigInteger value) {
        Objects.requireNonNull(value, "value");
        if (value.signum() < 0 || value.compareTo(UNSIGNED_MAX) > 0) {
            throw new ArithmeticException("Unsigned 128-bit overflow: " + value);
        }
        return fromBits(value);
    }

    private static Long128 fromBits(BigInteger bits) {
        return new Long128(bits.shiftRight(64).longValue(), bits.and(MASK_64).longValue());
    }

    public BigInteger toUnsignedBigInteger() {
        BigInteger hi = BigInteger.valueOf(high);
        BigInteger lo = BigInteger.valueOf(low);
        if (high < 0) hi = hi.add(TWO_64);
        if (low < 0) lo = lo.add(TWO_64);
        return hi.multiply(TWO_64).add(lo);
    }

    public BigInteger toSignedBigInteger() {
        BigInteger value = toUnsignedBigInteger();
        return high < 0 ? value.subtract(MODULUS) : value;
    }

    public boolean fitsSignedLong() {
        return (high == 0L && low >= 0L) || (high == -1L && low < 0L);
    }

    public long longValueExact() {
        if (!fitsSignedLong()) throw new ArithmeticException("Value does not fit signed 64-bit long");
        return low;
    }

    @Override
    public int compareTo(Long128 other) {
        return toSignedBigInteger().compareTo(other.toSignedBigInteger());
    }

    public int compareUnsigned(Long128 other) {
        return toUnsignedBigInteger().compareTo(other.toUnsignedBigInteger());
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Long128 value && high == value.high && low == value.low;
    }

    @Override
    public int hashCode() {
        return 31 * Long.hashCode(high) + Long.hashCode(low);
    }

    @Override
    public String toString() { return toSignedBigInteger().toString(); }
    public String toUnsignedString() { return toUnsignedBigInteger().toString(); }
}
