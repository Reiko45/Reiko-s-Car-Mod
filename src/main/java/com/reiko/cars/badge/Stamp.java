package com.reiko.cars.badge;

/** Something to stamp on a badge: a shape with a rim, an emblem or a letter. Each pixel's 0 where it's clear, {@link #FILL} or {@link #RIM}. */
public record Stamp(int width, int height, byte[] pixels) {
    public static final int FILL = 1;
    public static final int RIM = 2;
    /** The shapes on the sheet, by name, in order; the emblems come after them. (See tools/badges/stamps.py.) */
    public static final String[] SHAPES = {"circle", "oval", "shield", "crest", "square", "diamond", "hexagon", "triangle", "wings", "banner", "burst", "plate"};
    public static final String[] EMBLEMS = {"star", "bolt", "crown", "flame", "wing", "gear", "steering", "piston", "wrench", "flag", "horse", "bull", "cat", "eagle",
            "snake", "skull", "mountain", "wave", "heart", "paw", "sun", "snow", "chevrons", "diamonds"};
    /** How big the sheet's pictures are, and how many there are in a row. */
    public static final int CELL = 24;
    public static final int COLUMNS = 8;

    public int at(int x, int y) {
        return pixels[y * width + x];
    }

    /** The other way round. */
    public Stamp flipped() {
        byte[] out = new byte[pixels.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = pixels[i / width * width + width - 1 - i % width];
        }
        return new Stamp(width, height, out);
    }

    /** Only what's drawn on it, without the clear pixels around that. */
    public Stamp trimmed() {
        int x0 = width;
        int y0 = height;
        int x1 = 0;
        int y1 = 0;
        for (int i = 0; i < pixels.length; i++) {
            if (pixels[i] != 0) {
                x0 = Math.min(x0, i % width);
                y0 = Math.min(y0, i / width);
                x1 = Math.max(x1, i % width + 1);
                y1 = Math.max(y1, i / width + 1);
            }
        }
        if (x1 <= x0) {
            return this;
        }
        byte[] out = new byte[(x1 - x0) * (y1 - y0)];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) at(x0 + i % (x1 - x0), y0 + i / (x1 - x0));
        }
        return new Stamp(x1 - x0, y1 - y0, out);
    }

    /** {@code by} times as big: a pixel's drawn where at least half of it is. */
    public Stamp scaled(float by) {
        if (by == 1.0F) {
            return this;
        }
        int w = Math.max(1, Math.round(width * by));
        int h = Math.max(1, Math.round(height * by));
        byte[] out = new byte[w * h];
        int fine = 4;
        for (int i = 0; i < out.length; i++) {
            int on = 0;
            for (int k = 0; k < fine * fine; k++) {
                float x = (i % w + (k % fine + 0.5F) / fine) / w * width;
                float y = (i / w + (k / fine + 0.5F) / fine) / h * height;
                on += at(Math.min(width - 1, (int) x), Math.min(height - 1, (int) y)) != 0 ? 1 : 0;
            }
            out[i] = (byte) (on * 2 >= fine * fine ? FILL : 0);
        }
        return new Stamp(w, h, out);
    }
}
