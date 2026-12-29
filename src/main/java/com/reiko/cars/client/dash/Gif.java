package com.reiko.cars.client.dash;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** Writes moving pictures that anything can show. Every one has the same 252 colors, six reds by seven greens by six blues, with a pattern of dots for those in between. */
final class Gif {
    private static final int REDS = 6;
    private static final int GREENS = 7;
    private static final int BLUES = 6;
    /** How much each dot of a square of 4 by 4 is pushed toward the next color, in sixteenths. */
    private static final int[] DOTS = {0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};

    private Gif() {
    }

    /** Which of the colors goes at {@code x, y} for that much of each, 0 to 255. */
    static byte color(int x, int y, int r, int g, int b) {
        int dot = DOTS[(y & 3) * 4 + (x & 3)] * 16 + 8;
        int red = (r * (REDS - 1) * 256 / 255 + dot) >> 8;
        int green = (g * (GREENS - 1) * 256 / 255 + dot) >> 8;
        int blue = (b * (BLUES - 1) * 256 / 255 + dot) >> 8;
        return (byte) (Math.min(red, REDS - 1) * GREENS * BLUES + Math.min(green, GREENS - 1) * BLUES + Math.min(blue, BLUES - 1));
    }

    /** Color number {@code index}, as 0xRRGGBB. */
    static int color(int index) {
        int red = index / (GREENS * BLUES);
        int green = index / BLUES % GREENS;
        int blue = index % BLUES;
        return red >= REDS ? 0 : red * 255 / (REDS - 1) << 16 | green * 255 / (GREENS - 1) << 8 | blue * 255 / (BLUES - 1);
    }

    static void start(OutputStream out, int wide, int high) throws IOException {
        out.write("GIF89a".getBytes(StandardCharsets.US_ASCII));
        two(out, wide);
        two(out, high);
        out.write(0xF7); // 256 colors, for all of them
        out.write(0);
        out.write(0);
        for (int i = 0; i < 256; i++) {
            int color = color(i);
            out.write(color >> 16);
            out.write(color >> 8);
            out.write(color);
        }
        out.write(new byte[] {0x21, (byte) 0xFF, 11});
        out.write("NETSCAPE2.0".getBytes(StandardCharsets.US_ASCII));
        out.write(new byte[] {3, 1, 0, 0, 0}); // over and over
    }

    /** One picture, which stays for {@code hundredths} of a second. */
    static void picture(OutputStream out, byte[] pixels, int wide, int high, int hundredths) throws IOException {
        out.write(new byte[] {0x21, (byte) 0xF9, 4, 0});
        two(out, hundredths);
        out.write(0);
        out.write(0);
        out.write(0x2C);
        two(out, 0);
        two(out, 0);
        two(out, wide);
        two(out, high);
        out.write(0);
        out.write(8);
        byte[] packed = pack(pixels);
        for (int at = 0; at < packed.length; at += 255) {
            int some = Math.min(255, packed.length - at);
            out.write(some);
            out.write(packed, at, some);
        }
        out.write(0);
    }

    static void end(OutputStream out) throws IOException {
        out.write(0x3B);
    }

    private static void two(OutputStream out, int value) throws IOException {
        out.write(value);
        out.write(value >> 8);
    }

    /** What's in a row more than once is said once: LZW, as these have it, with codes from 9 bits to 12. */
    private static byte[] pack(byte[] pixels) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(pixels.length / 2);
        int clear = 256;
        int end = 257;
        int[] keys = new int[1 << 13];
        int[] codes = new int[1 << 13];
        Arrays.fill(keys, -1);
        int next = end + 1;
        int bits = 9;
        long held = clear;
        int holding = bits;
        int before = pixels[0] & 255;
        for (int i = 1; i < pixels.length; i++) {
            int pixel = pixels[i] & 255;
            int key = before << 8 | pixel;
            int slot = (key * 0x9E3779B1) >>> 19;
            while (keys[slot] != -1 && keys[slot] != key) {
                slot = slot + 1 & keys.length - 1;
            }
            if (keys[slot] == key) {
                before = codes[slot];
                continue;
            }
            held |= (long) before << holding;
            holding += bits;
            if (next < 4096) {
                keys[slot] = key;
                codes[slot] = next;
                if (next == 1 << bits && bits < 12) {
                    bits++;
                }
                next++;
            } else { // it's full: start over
                held |= (long) clear << holding;
                holding += bits;
                Arrays.fill(keys, -1);
                next = end + 1;
                bits = 9;
            }
            while (holding >= 8) {
                out.write((int) held);
                held >>>= 8;
                holding -= 8;
            }
            before = pixel;
        }
        held |= (long) before << holding;
        holding += bits;
        if (next == 1 << bits && bits < 12) {
            bits++;
        }
        held |= (long) end << holding;
        holding += bits;
        while (holding > 0) {
            out.write((int) held);
            held >>>= 8;
            holding -= 8;
        }
        return out.toByteArray();
    }
}
