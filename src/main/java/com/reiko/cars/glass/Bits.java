package com.reiko.cars.glass;

import java.io.ByteArrayOutputStream;

/** Small numbers packed one after another, each in as few bits as it needs. */
public final class Bits {
    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final byte[] in;
    private int at;
    private int held;
    private boolean short_;

    /** To write. */
    public Bits() {
        this(null, 0);
    }

    /** To read what's in {@code in}, from {@code start}. */
    public Bits(byte[] in, int start) {
        this.in = in;
        this.at = start * 8;
    }

    public Bits put(int value, int bits) {
        for (int i = 0; i < bits; i++) {
            held |= (value >> i & 1) << at % 8;
            if (++at % 8 == 0) {
                out.write(held);
                held = 0;
            }
        }
        return this;
    }

    public Bits put(boolean value) {
        return put(value ? 1 : 0, 1);
    }

    /** All that's been written: the last byte's filled up with nothing. */
    public byte[] bytes() {
        if (at % 8 != 0) {
            put(0, 8 - at % 8);
        }
        return out.toByteArray();
    }

    public int get(int bits) {
        int value = 0;
        for (int i = 0; i < bits; i++, at++) {
            if (at / 8 >= in.length) {
                short_ = true;
                return 0;
            }
            value |= (in[at / 8] >> at % 8 & 1) << i;
        }
        return value;
    }

    public boolean get() {
        return get(1) == 1;
    }

    /** One of {@code all}, or the first of them if there's no such one. */
    public <E> E get(E[] all, int bits) {
        int which = get(bits);
        return all[which < all.length ? which : 0];
    }

    /** Whether there wasn't enough to read. */
    public boolean isShort() {
        return short_;
    }

    /** Which byte comes next, once whatever's left of this one's been passed over. */
    public int next() {
        return (at + 7) / 8;
    }
}
