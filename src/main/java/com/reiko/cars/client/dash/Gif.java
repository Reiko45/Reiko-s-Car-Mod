package com.reiko.cars.client.dash;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Writes moving pictures that anything can show: 256 colors, the ones that suit what's in them best. */
final class Gif {
    /** How much each dot of a square of 4 by 4 is pushed toward the next color, in sixteenths: it hides the steps between them. */
    private static final int[] DOTS = {0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};

    private Gif() {
    }

    /** That color, for a point at {@code x, y}, in 16 bits: 5 of red, 6 of green and 5 of blue. */
    static short pack(int x, int y, int r, int g, int b) {
        int dot = DOTS[(y & 3) * 4 + (x & 3)];
        return (short) (Math.min(r + dot / 2, 255) >> 3 << 11 | Math.min(g + dot / 4, 255) >> 2 << 5 | Math.min(b + dot / 2, 255) >> 3);
    }

    /** The same back again, as 0xRRGGBB. */
    static int unpack(short color) {
        int r = color >> 11 & 31;
        int g = color >> 5 & 63;
        int b = color & 31;
        return (r << 3 | r >> 2) << 16 | (g << 2 | g >> 4) << 8 | (b << 3 | b >> 2);
    }

    /** The 256 colors for {@code pictures}, and which of them goes for each there could be. */
    static final class Colors {
        private final int[] colors = new int[256];
        private final short[] nearest = new short[1 << 16];

        /** All the colors there are are put in one box, and then whichever box has the most in it is cut in two, till there are enough. */
        Colors(List<short[]> pictures) {
            int[] many = new int[1 << 16];
            for (short[] picture : pictures) {
                for (int i = 0; i < picture.length; i += 3) {
                    many[picture[i] & 0xFFFF]++;
                }
            }
            int[] all = new int[1 << 16];
            int count = 0;
            for (int i = 0; i < many.length; i++) {
                if (many[i] > 0) {
                    all[count++] = i;
                }
            }
            List<int[]> boxes = new ArrayList<>(); // where each starts and ends in that, which way it's longest, and how much it matters
            boxes.add(measure(all, many, 0, count));
            while (boxes.size() < colors.length) {
                int worst = -1;
                for (int i = 0; i < boxes.size(); i++) {
                    if (boxes.get(i)[3] > 0 && (worst < 0 || boxes.get(i)[3] > boxes.get(worst)[3])) {
                        worst = i;
                    }
                }
                if (worst < 0) {
                    break;
                }
                int[] box = boxes.remove(worst);
                sort(all, box[0], box[1], box[2]);
                long half = 0L;
                for (int i = box[0]; i < box[1]; i++) {
                    half += many[all[i]];
                }
                half /= 2L;
                int cut = box[0] + 1;
                for (long some = many[all[box[0]]]; cut < box[1] - 1 && some < half; cut++) {
                    some += many[all[cut]];
                }
                boxes.add(measure(all, many, box[0], cut));
                boxes.add(measure(all, many, cut, box[1]));
            }
            for (int i = 0; i < boxes.size(); i++) {
                long r = 0L;
                long g = 0L;
                long b = 0L;
                long sum = 0L;
                for (int at = boxes.get(i)[0]; at < boxes.get(i)[1]; at++) {
                    int color = unpack((short) all[at]);
                    long weight = many[all[at]];
                    r += (color >> 16) * weight;
                    g += (color >> 8 & 255) * weight;
                    b += (color & 255) * weight;
                    sum += weight;
                }
                colors[i] = sum == 0L ? 0 : (int) (r / sum) << 16 | (int) (g / sum) << 8 | (int) (b / sum);
            }
            Arrays.fill(nearest, (short) -1);
        }

        private static int along(int color, int way) {
            return way == 0 ? color >> 11 & 31 : way == 1 ? color >> 6 & 31 : color & 31;
        }

        private static int[] measure(int[] all, int[] many, int from, int to) {
            int way = 0;
            int longest = 0;
            for (int i = 0; i < 3; i++) {
                int least = 31;
                int most = 0;
                for (int at = from; at < to; at++) {
                    least = Math.min(least, along(all[at], i));
                    most = Math.max(most, along(all[at], i));
                }
                if (most - least > longest) {
                    longest = most - least;
                    way = i;
                }
            }
            long sum = 0L;
            for (int at = from; at < to; at++) {
                sum += many[all[at]];
            }
            return new int[] {from, to, way, to - from < 2 ? 0 : (int) Math.min(Integer.MAX_VALUE, Math.round(Math.sqrt(sum) * longest * longest) + 1L)};
        }

        /** By how much there is of one of the three in each. */
        private static void sort(int[] all, int from, int to, int way) {
            int[] places = new int[33];
            for (int at = from; at < to; at++) {
                places[along(all[at], way) + 1]++;
            }
            for (int i = 1; i < 33; i++) {
                places[i] += places[i - 1];
            }
            int[] sorted = new int[to - from];
            for (int at = from; at < to; at++) {
                sorted[places[along(all[at], way)]++] = all[at];
            }
            System.arraycopy(sorted, 0, all, from, sorted.length);
        }

        byte of(short color) {
            int at = color & 0xFFFF;
            if (nearest[at] < 0) {
                int rgb = unpack(color);
                int best = Integer.MAX_VALUE;
                for (int i = 0; i < colors.length; i++) {
                    int r = (rgb >> 16) - (colors[i] >> 16);
                    int g = (rgb >> 8 & 255) - (colors[i] >> 8 & 255);
                    int b = (rgb & 255) - (colors[i] & 255);
                    int off = r * r * 3 + g * g * 5 + b * b * 2;
                    if (off < best) {
                        best = off;
                        nearest[at] = (short) i;
                    }
                }
            }
            return (byte) nearest[at];
        }

        int color(int index) {
            return colors[index];
        }
    }

    static void start(OutputStream out, Colors colors, int wide, int high) throws IOException {
        out.write("GIF89a".getBytes(StandardCharsets.US_ASCII));
        two(out, wide);
        two(out, high);
        out.write(0xF7); // 256 colors, for all of them
        out.write(0);
        out.write(0);
        for (int i = 0; i < 256; i++) {
            int color = colors.color(i);
            out.write(color >> 16);
            out.write(color >> 8);
            out.write(color);
        }
        out.write(new byte[] {0x21, (byte) 0xFF, 11});
        out.write("NETSCAPE2.0".getBytes(StandardCharsets.US_ASCII));
        out.write(new byte[] {3, 1, 0, 0, 0}); // over and over
    }

    /** One picture, which stays for {@code hundredths} of a second. */
    static void picture(OutputStream out, Colors colors, short[] picture, int wide, int high, int hundredths) throws IOException {
        byte[] pixels = new byte[picture.length];
        for (int i = 0; i < pixels.length; i++) {
            pixels[i] = colors.of(picture[i]);
        }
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
