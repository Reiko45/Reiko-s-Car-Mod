package com.reiko.cars.glass;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.zip.CRC32;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import org.jetbrains.annotations.Nullable;

/** Designs as text to give somebody else: a mark that says what it's for, the design, and four letters that say if any of it's gone missing on the way. */
public final class ShareCode {
    private ShareCode() {
    }

    public static String of(String mark, String code) {
        return mark + code + "-" + check(code);
    }

    /** What's between the two in {@code text}, or null if it isn't one with this mark, or isn't right. */
    @Nullable
    public static String read(String mark, String text) {
        String code = text.strip();
        if (!code.startsWith(mark) || code.length() < mark.length() + 6) {
            return null;
        }
        String middle = code.substring(mark.length(), code.length() - 5);
        return code.endsWith("-" + check(middle)) ? middle : null;
    }

    private static String check(String code) {
        CRC32 sum = new CRC32();
        sum.update(code.getBytes(StandardCharsets.UTF_8));
        return String.format(Locale.ROOT, "%04X", sum.getValue() & 0xFFFF);
    }

    /** {@code bytes}, made as small as they go. */
    static byte[] pack(byte[] bytes) {
        Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION, true);
        try {
            deflater.setInput(bytes);
            deflater.finish();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] some = new byte[512];
            while (!deflater.finished()) {
                out.write(some, 0, deflater.deflate(some));
            }
            return out.toByteArray();
        } finally {
            deflater.end();
        }
    }

    /** What {@link #pack} was given, from {@code start} on: {@code size} bytes, or null if it's not that many. */
    @Nullable
    static byte[] unpack(byte[] packed, int start, int size) {
        if (start >= packed.length) {
            return null;
        }
        Inflater inflater = new Inflater(true);
        try {
            inflater.setInput(packed, start, packed.length - start);
            byte[] out = new byte[size];
            int got = 0;
            while (got < size) {
                int more = inflater.inflate(out, got, size - got);
                if (more == 0) {
                    return null;
                }
                got += more;
            }
            return inflater.inflate(new byte[1]) == 0 ? out : null;
        } catch (DataFormatException e) {
            return null;
        } finally {
            inflater.end();
        }
    }
}
