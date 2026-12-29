package com.reiko.cars.wrap;

import com.reiko.cars.badge.Stamp;
import java.util.List;

/** Something to stamp on a wrap: a picture of its own, each pixel a number on the palette, or {@link Wrap#CLEAR}. */
public record Motif(int width, int height, byte[] pixels) {
    /** An emblem or a letter in one color, turned {@code quarters} quarters clockwise. */
    public static Motif of(Stamp stamp, int color, int quarters) {
        byte[] out = new byte[stamp.pixels().length];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) (stamp.pixels()[i] != 0 ? color : Wrap.CLEAR);
        }
        return new Motif(stamp.width(), stamp.height(), out).turned(quarters);
    }

    /** It, turned {@code quarters} quarters clockwise. */
    public Motif turned(int quarters) {
        if ((quarters & 3) == 0) {
            return this;
        }
        boolean lying = (quarters & 1) != 0;
        int wide = lying ? height : width;
        int high = lying ? width : height;
        byte[] out = new byte[pixels.length];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                out[switch (quarters & 3) {
                    case 1 -> x * wide + wide - 1 - y;
                    case 2 -> (high - 1 - y) * wide + wide - 1 - x;
                    default -> (high - 1 - x) * wide + y;
                }] = pixels[y * width + x];
            }
        }
        return new Motif(wide, high, out);
    }

    /** {@code stamp} made {@code by} times as big, with its corners rounded off when that's bigger. */
    public static Stamp sized(Stamp stamp, float by) {
        if (by <= 1.2F) {
            return stamp.scaled(by);
        }
        int width = Math.max(1, Math.round(stamp.width() * by));
        int height = Math.max(1, Math.round(stamp.height() * by));
        byte[] out = new byte[width * height];
        for (int i = 0; i < out.length; i++) {
            float x = (i % width + 0.5F) / width * stamp.width() - 0.5F;
            float y = (i / width + 0.5F) / height * stamp.height() - 0.5F;
            int x0 = (int) Math.floor(x);
            int y0 = (int) Math.floor(y);
            float tx = x - x0;
            float ty = y - y0;
            float on = (1.0F - ty) * ((1.0F - tx) * on(stamp, x0, y0) + tx * on(stamp, x0 + 1, y0)) + ty * ((1.0F - tx) * on(stamp, x0, y0 + 1) + tx * on(stamp, x0 + 1, y0 + 1));
            out[i] = (byte) (on >= 0.49F ? Stamp.FILL : 0);
        }
        return new Stamp(width, height, out);
    }

    private static int on(Stamp stamp, int x, int y) {
        return x >= 0 && y >= 0 && x < stamp.width() && y < stamp.height() && stamp.at(x, y) != 0 ? 1 : 0;
    }

    /** Letters side by side, a pixel apart, standing on one line: one stamp of them all. Null among them is a space. */
    public static Stamp word(List<Stamp> letters) {
        int width = -1;
        int height = 1;
        for (Stamp letter : letters) {
            width += letter == null ? 4 : letter.width() + 1;
            height = letter == null ? height : Math.max(height, letter.height());
        }
        width = Math.max(1, width);
        byte[] out = new byte[width * height];
        int at = 0;
        for (Stamp letter : letters) {
            if (letter != null) {
                for (int i = 0; i < letter.pixels().length; i++) {
                    if (letter.pixels()[i] != 0) {
                        out[(height - letter.height() + i / letter.width()) * width + at + i % letter.width()] = Stamp.FILL;
                    }
                }
            }
            at += letter == null ? 4 : letter.width() + 1;
        }
        return new Stamp(width, height, out);
    }

    public int at(int x, int y) {
        return pixels[y * width + x];
    }
}
