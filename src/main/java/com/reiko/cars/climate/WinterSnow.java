package com.reiko.cars.climate;

import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.stream.LongStream;

/** Which of a chunk's 256 columns of blocks winter's snow fell on, a bit each. */
public record WinterSnow(long a, long b, long c, long d) {
    public static final WinterSnow NONE = new WinterSnow(0L, 0L, 0L, 0L);
    public static final Codec<WinterSnow> CODEC = Codec.LONG_STREAM.xmap(bits -> of(Arrays.copyOf(bits.toArray(), 4)), snow -> LongStream.of(snow.a, snow.b, snow.c, snow.d));

    private static WinterSnow of(long[] bits) {
        return new WinterSnow(bits[0], bits[1], bits[2], bits[3]);
    }

    public boolean has(int column) {
        return ((column < 64 ? a : column < 128 ? b : column < 192 ? c : d) >>> (column & 63) & 1L) != 0L;
    }

    public WinterSnow with(int column, boolean fell) {
        long[] bits = {a, b, c, d};
        long bit = 1L << (column & 63);
        bits[column >> 6] = fell ? bits[column >> 6] | bit : bits[column >> 6] & ~bit;
        return of(bits);
    }

    public boolean isNone() {
        return (a | b | c | d) == 0L;
    }
}
