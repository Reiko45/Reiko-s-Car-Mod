package com.reiko.cars.wrap;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;

/**
 * Packs a wrap's pixels as small as they'll go, so that its code can be pasted anywhere. Each pixel is guessed from the ones round it that
 * are known already, and from the one at the same place on the car's other side; how often each sort of guess has been right so far says how
 * little has to be written when it's right again. (It's an arithmetic coder, with a chance for each guess.) A stripe or a patch of one color
 * takes next to nothing, and a drawing about a third of what zipping it does.
 *
 * <p>Changing anything here makes every wrap there is unreadable: a new way of packing needs a new number in {@link Wrap}.
 */
final class Squeeze {
    private static final int HALF = 1 << 15;
    /** The guesses: the other side, what's to the left, above, up and left, and up and right. */
    private static final int GUESSES = 5;

    /** The chance that each sort of guess is right, out of 65536, and how many times it's been tried (up to a limit). */
    private final int[] chance = new int[GUESSES * 1024 + 32];
    private final int[] tried = new int[chance.length];

    private Squeeze() {
        Arrays.fill(chance, HALF);
    }

    /** Writes or reads one yes or no. */
    private interface Coder {
        boolean code(boolean yes, int chance);
    }

    private static final class Writer implements Coder {
        private final ByteArrayOutputStream out = new ByteArrayOutputStream();
        private long low;
        private long high = 0xFFFFFFFFL;

        @Override
        public boolean code(boolean yes, int chance) {
            long middle = low + (high - low >>> 16) * chance;
            if (yes) {
                high = middle;
            } else {
                low = middle + 1;
            }
            while (((low ^ high) & 0xFF000000L) == 0) {
                out.write((int) (high >>> 24));
                low = low << 8 & 0xFFFFFFFFL;
                high = high << 8 & 0xFFFFFFFFL | 255;
            }
            return yes;
        }

        /** Enough of the end that it's read right with nothing but zeros after it, and no more. */
        byte[] done() {
            for (int bytes = 1; bytes <= 4; bytes++) {
                long keep = 0xFFFFFFFFL << 32 - 8 * bytes & 0xFFFFFFFFL;
                long end = high & keep;
                if (end >= low) {
                    for (int i = 0; i < bytes; i++) {
                        out.write((int) (end >>> 24 - 8 * i));
                    }
                    break;
                }
            }
            return out.toByteArray();
        }
    }

    private static final class Reader implements Coder {
        private final byte[] in;
        private int at;
        private long low;
        private long high = 0xFFFFFFFFL;
        private long value;

        Reader(byte[] in, int from) {
            this.in = in;
            this.at = from;
            for (int i = 0; i < 4; i++) {
                value = value << 8 | next();
            }
        }

        private int next() {
            return at < in.length ? in[at++] & 255 : 0;
        }

        @Override
        public boolean code(boolean ignored, int chance) {
            long middle = low + (high - low >>> 16) * chance;
            boolean yes = value <= middle;
            if (yes) {
                high = middle;
            } else {
                low = middle + 1;
            }
            while (((low ^ high) & 0xFF000000L) == 0) {
                low = low << 8 & 0xFFFFFFFFL;
                high = high << 8 & 0xFFFFFFFFL | 255;
                value = value << 8 & 0xFFFFFFFFL | next();
            }
            return yes;
        }
    }

    static byte[] write(byte[] pixels) {
        Writer writer = new Writer();
        new Squeeze().run(writer, pixels.clone(), true);
        return writer.done();
    }

    /** What {@link #write} made, from {@code from} on. Whatever's there, some picture comes out. */
    static byte[] read(byte[] in, int from) {
        byte[] pixels = new byte[View.PIXELS];
        new Squeeze().run(new Reader(in, from), pixels, false);
        return pixels;
    }

    private boolean code(Coder coder, boolean yes, int sort) {
        yes = coder.code(yes, chance[sort]);
        int times = tried[sort];
        chance[sort] = Math.clamp(chance[sort] + ((yes ? 65535 : 0) - chance[sort]) * 2 / (2 * times + 3), 24, 65536 - 24);
        tried[sort] = Math.min(times + 1, 60);
        return yes;
    }

    private void run(Coder coder, byte[] pixels, boolean writing) {
        for (View view : View.ALL) {
            boolean blank = writing;
            for (int i = 0; blank && i < view.width * view.height; i++) {
                blank = pixels[view.start() + i] == Wrap.CLEAR;
            }
            if (coder.code(blank, HALF)) {
                continue;
            }
            for (int y = 0; y < view.height; y++) {
                for (int x = 0; x < view.width; x++) {
                    int at = view.index(x, y);
                    int is = one(coder, pixels, view, x, y, pixels[at]);
                    pixels[at] = (byte) is;
                }
            }
        }
    }

    private static int at(byte[] pixels, View view, int x, int y) {
        return view.has(x, y) ? pixels[view.index(x, y)] : Wrap.CLEAR;
    }

    /** The pixel at the same place on the other side, or -1 if that comes later. */
    private static int across(byte[] pixels, View view, int x, int y) {
        int other = view.has(x, y) ? view.other().index(view.otherX(x), view.otherY(y)) : -1;
        return other >= 0 && other < view.index(x, y) ? pixels[other] : -1;
    }

    private int one(Coder coder, byte[] pixels, View view, int x, int y, int is) {
        int w = at(pixels, view, x - 1, y);
        int n = at(pixels, view, x, y - 1);
        int nw = at(pixels, view, x - 1, y - 1);
        int ne = at(pixels, view, x + 1, y - 1);
        int ww = at(pixels, view, x - 2, y);
        int nn = at(pixels, view, x, y - 2);
        int across = across(pixels, view, x, y);
        int alike = (w == n ? 1 : 0) | (w == nw ? 2 : 0) | (n == nw ? 4 : 0) | (n == ne ? 8 : 0) | (w == ww ? 16 : 0) | (n == nn ? 32 : 0) | (w == Wrap.CLEAR ? 64 : 0);
        int ruled = 0; // what it's been found not to be
        int[] guesses = {across, w, n, nw, ne};
        for (int guess = 0; guess < GUESSES; guess++) {
            int color = guesses[guess];
            if (color < 0 || (ruled >>> color & 1) != 0) {
                continue;
            }
            int sort = guess == 0 ? (across(pixels, view, x - 1, y) == w ? 1 : 0) | (across(pixels, view, x, y - 1) == n ? 2 : 0) | (across(pixels, view, x + 1, y - 1) == ne ? 4 : 0)
                    | (across == w ? 8 : 0) | (across == n ? 16 : 0) : alike | (across >= 0 ? 128 : 0) | (guess > 1 && ruled != 1 << w ? 256 : 0);
            if (code(coder, is == color, guess * 1024 + sort)) {
                return color;
            }
            ruled |= 1 << color;
        }
        // None of them: its color, half of those left at a time.
        int found = 1;
        for (int bit = 4; bit >= 0; bit--) {
            found = found << 1 | (code(coder, (is >> bit & 1) != 0, GUESSES * 1024 + found) ? 1 : 0);
        }
        return found & 31;
    }
}
