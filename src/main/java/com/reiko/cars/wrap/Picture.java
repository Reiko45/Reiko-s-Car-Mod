package com.reiko.cars.wrap;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/** A picture from somewhere else, to be stamped on a wrap: shrunk to its pixels, and in the colors of its palette. */
public final class Picture {
    /** As wide and as high as one's kept. */
    public static final int MOST = 128;
    /** The palette's colors from here on may be changed for a picture's own, if nothing's drawn in them yet: the ones before are the dyes. */
    private static final int SPARE = 17;
    private static final int MOST_OWN = 12;

    public final int width;
    public final int height;
    /** Alpha, red, green and blue. */
    private final int[] colors;

    private Picture(int width, int height, int[] colors) {
        this.width = width;
        this.height = height;
        this.colors = colors;
    }

    /** What color each pixel is: alpha, red, green and blue. */
    public interface Source {
        int at(int x, int y);
    }

    /** A picture {@code width} by {@code height}, without what's see-through around it, shrunk if it's a big one; or null if there's nothing on it. */
    public static Picture of(int width, int height, Source from) {
        int x0 = width;
        int y0 = height;
        int x1 = 0;
        int y1 = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (from.at(x, y) >>> 24 >= 128) {
                    x0 = Math.min(x0, x);
                    y0 = Math.min(y0, y);
                    x1 = Math.max(x1, x + 1);
                    y1 = Math.max(y1, y + 1);
                }
            }
        }
        if (x1 <= x0) {
            return null;
        }
        float shrink = Math.min(1.0F, (float) MOST / Math.max(x1 - x0, y1 - y0));
        return cut(from, x0, y0, x1, y1, Math.max(1, Math.round((x1 - x0) * shrink)), Math.max(1, Math.round((y1 - y0) * shrink)));
    }

    /** That part of {@code from}, made {@code width} by {@code height}: each pixel's what there is in its place, on average. */
    private static Picture cut(Source from, int x0, int y0, int x1, int y1, int width, int height) {
        int[] out = new int[width * height];
        for (int i = 0; i < out.length; i++) {
            int left = x0 + (int) ((long) (i % width) * (x1 - x0) / width);
            int right = Math.max(left + 1, x0 + (int) ((long) (i % width + 1) * (x1 - x0) / width));
            int top = y0 + (int) ((long) (i / width) * (y1 - y0) / height);
            int bottom = Math.max(top + 1, y0 + (int) ((long) (i / width + 1) * (y1 - y0) / height));
            long a = 0;
            long r = 0;
            long g = 0;
            long b = 0;
            for (int y = top; y < bottom; y++) {
                for (int x = left; x < right; x++) {
                    int color = from.at(x, y);
                    int alpha = color >>> 24;
                    a += alpha;
                    r += (long) alpha * (color >> 16 & 255);
                    g += (long) alpha * (color >> 8 & 255);
                    b += (long) alpha * (color & 255);
                }
            }
            if (a >= 128L * (right - left) * (bottom - top)) {
                out[i] = 0xFF000000 | (int) (r / a) << 16 | (int) (g / a) << 8 | (int) (b / a);
            }
        }
        return new Picture(width, height, out);
    }

    /**
     * Has {@code sketch}'s palette take on the colors there's most of in it, in place of ones nothing's drawn in (never the dyes), so it looks
     * like itself. True if any changed.
     */
    public boolean lend(Sketch sketch) {
        List<Integer> spare = new ArrayList<>();
        for (int number = Wrap.COLORS; number >= SPARE && spare.size() < MOST_OWN; number--) {
            if (!sketch.uses(number)) {
                spare.add(number);
            }
        }
        List<Integer> kept = new ArrayList<>();
        for (int number = 1; number <= Wrap.COLORS; number++) {
            if (!spare.contains(number)) {
                kept.add(sketch.color(number));
            }
        }
        boolean any = false;
        for (int color : main(spare.size())) {
            // (One it has already, or as good as, will do.)
            if (!spare.isEmpty() && kept.stream().noneMatch(has -> apart(has, color) < 700)) {
                sketch.recolor(spare.removeLast(), color);
                kept.add(color);
                any = true;
            }
        }
        return any;
    }

    /** Its {@code most} main colors: all of them split in two where they're spread the furthest, and again, and the middle of each lot. */
    private List<Integer> main(int most) {
        int[] all = Arrays.stream(colors).filter(color -> color != 0).toArray();
        List<int[]> lots = new ArrayList<>(List.of(all));
        while (lots.size() < most) {
            int[] widest = null;
            int channel = 0;
            long best = 0;
            for (int[] lot : lots) {
                for (int shift = 0; shift <= 16; shift += 8) {
                    int low = 255;
                    int high = 0;
                    for (int color : lot) {
                        low = Math.min(low, color >> shift & 255);
                        high = Math.max(high, color >> shift & 255);
                    }
                    long spread = (long) (high - low) * (long) Math.sqrt(lot.length);
                    if (high - low > 12 && spread > best) {
                        best = spread;
                        widest = lot;
                        channel = shift;
                    }
                }
            }
            if (widest == null) {
                break;
            }
            int by = channel;
            int[] sorted = Arrays.stream(widest).boxed().sorted(Comparator.comparingInt(color -> color >> by & 255)).mapToInt(Integer::intValue).toArray();
            // Halfway between its ends, not halfway through it: a thin line's color counts as well.
            int middle = ((sorted[0] >> by & 255) + (sorted[sorted.length - 1] >> by & 255)) / 2;
            int at = 1;
            while (at < sorted.length - 1 && (sorted[at] >> by & 255) <= middle) {
                at++;
            }
            lots.remove(widest);
            lots.add(Arrays.copyOf(sorted, at));
            lots.add(Arrays.copyOfRange(sorted, at, sorted.length));
        }
        lots.sort((a, b) -> b.length - a.length);
        List<Integer> out = new ArrayList<>();
        for (int[] lot : lots) {
            long r = 0;
            long g = 0;
            long b = 0;
            for (int color : lot) {
                r += color >> 16 & 255;
                g += color >> 8 & 255;
                b += color & 255;
            }
            out.add((int) (r / lot.length) << 16 | (int) (g / lot.length) << 8 | (int) (b / lot.length));
        }
        return out;
    }

    /** How different two colors look. */
    private static int apart(int one, int other) {
        int r = (one >> 16 & 255) - (other >> 16 & 255);
        int g = (one >> 8 & 255) - (other >> 8 & 255);
        int b = (one & 255) - (other & 255);
        return 2 * r * r + 4 * g * g + 3 * b * b;
    }

    /** It as a stamp, {@code size} pixels from end to end, turned {@code quarters} quarters clockwise, each pixel in the nearest of {@code sketch}'s colors. */
    public Motif motif(Sketch sketch, int size, int quarters, boolean flipped) {
        float by = (float) size / Math.max(width, height);
        Picture sized = cut((x, y) -> colors[y * width + x], 0, 0, width, height, Math.max(1, Math.round(width * by)), Math.max(1, Math.round(height * by)));
        byte[] out = new byte[sized.colors.length];
        for (int i = 0; i < out.length; i++) {
            int color = sized.colors[flipped ? i / sized.width * sized.width + sized.width - 1 - i % sized.width : i];
            int best = Integer.MAX_VALUE;
            for (int number = 1; number <= Wrap.COLORS && color != 0; number++) {
                int apart = apart(sketch.color(number), color);
                if (apart < best) {
                    best = apart;
                    out[i] = (byte) number;
                }
            }
        }
        return new Motif(sized.width, sized.height, out).turned(quarters);
    }
}
