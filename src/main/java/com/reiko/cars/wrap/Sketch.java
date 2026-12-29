package com.reiko.cars.wrap;

import com.reiko.cars.paint.PaintFinish;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Random;
import org.jetbrains.annotations.Nullable;

/**
 * A wrap while it's being drawn: its pixels and its palette, everything that can be done to them, and the way back. {@link #begin} goes
 * before each thing the player does, however many pixels that is.
 */
public final class Sketch {
    private static final int STEPS = 80;

    /** How it was at one time. */
    private record Step(byte[] pixels, int[] palette, PaintFinish finish) {
        boolean is(Sketch sketch) {
            return finish == sketch.finish && Arrays.equals(pixels, sketch.pixels) && Arrays.equals(palette, sketch.palette);
        }
    }

    private final byte[] pixels = new byte[View.PIXELS];
    private int[] palette = Wrap.usualColors();
    private PaintFinish finish = PaintFinish.STANDARD;
    private final Deque<Step> before = new ArrayDeque<>();
    private final Deque<Step> after = new ArrayDeque<>();
    /** Whether whatever's drawn on one side of the car goes on the other one too. */
    public boolean bothSides = true;

    public Sketch(Wrap wrap) {
        show(wrap);
    }

    private void show(Wrap wrap) {
        System.arraycopy(wrap.pixels(), 0, pixels, 0, View.PIXELS);
        palette = wrap.palette();
        finish = wrap.finish;
    }

    /** A copy to try something out on, without the way back. */
    public Sketch copy() {
        return new Sketch(this);
    }

    private Sketch(Sketch other) {
        copyFrom(other);
    }

    public void copyFrom(Sketch other) {
        System.arraycopy(other.pixels, 0, pixels, 0, View.PIXELS);
        palette = other.palette.clone();
        finish = other.finish;
        bothSides = other.bothSides;
    }

    /** As a wrap, by this name. */
    public Wrap wrap(String name, String author) {
        return new Wrap(name, author, finish, palette, pixels);
    }

    public int at(int index) {
        return pixels[index];
    }

    public int at(View view, int x, int y) {
        return view.has(x, y) ? pixels[view.index(x, y)] : Wrap.CLEAR;
    }

    /** Its pixels themselves, not to be changed. */
    public byte[] pixels() {
        return pixels;
    }

    /** Color {@code number}, from 1: red, green and blue. */
    public int color(int number) {
        return palette[number - 1];
    }

    public PaintFinish finish() {
        return finish;
    }

    public boolean isBlank() {
        for (byte pixel : pixels) {
            if (pixel != Wrap.CLEAR) {
                return false;
            }
        }
        return true;
    }

    // ---- the way back ----

    /** Remembers how it is, to go back to. */
    public void begin() {
        if (before.isEmpty() || !before.peek().is(this)) {
            before.push(new Step(pixels.clone(), palette.clone(), finish));
            if (before.size() > STEPS) {
                before.removeLast();
            }
        }
        after.clear();
    }

    /** Back to how it was before the last thing done to it; false if there's nothing to undo. */
    public boolean undo() {
        return step(before, after);
    }

    public boolean redo() {
        return step(after, before);
    }

    private boolean step(Deque<Step> from, Deque<Step> to) {
        while (!from.isEmpty()) {
            Step then = from.pop();
            if (!then.is(this)) {
                to.push(new Step(pixels.clone(), palette.clone(), finish));
                System.arraycopy(then.pixels, 0, pixels, 0, View.PIXELS);
                palette = then.palette.clone();
                finish = then.finish;
                return true;
            }
        }
        return false;
    }

    // ---- all of it at once ----

    /** One that's been pasted. */
    public void replace(Wrap wrap) {
        show(wrap);
    }

    /** Wipes {@code view} clean, and what's across from it if both sides go together; or everything if it's null. */
    public void clear(@Nullable View view) {
        for (View each : View.ALL) {
            if (view == null || each == view || bothSides && each == view.other()) {
                Arrays.fill(pixels, each.start(), each.start() + each.width * each.height, (byte) Wrap.CLEAR);
            }
        }
    }

    /** Changes color {@code number}, wherever it is. */
    public void recolor(int number, int rgb) {
        palette[number - 1] = rgb & 0xFFFFFF;
    }

    public void setFinish(PaintFinish finish) {
        this.finish = finish;
    }

    /** Whether any pixel is color {@code number}. */
    public boolean uses(int number) {
        for (byte pixel : pixels) {
            if (pixel == number) {
                return true;
            }
        }
        return false;
    }

    /** Draws {@code pattern} in {@code first} and {@code second} over what's there: on all of it, or only on {@code only}. */
    public void pattern(Pattern pattern, @Nullable View only, int first, int second) {
        for (View view : View.ALL) {
            if (only != null && view != only && !(bothSides && view == only.other())) {
                continue;
            }
            for (int y = 0; y < view.height; y++) {
                for (int x = 0; x < view.width; x++) {
                    int is = pattern.at(view, x, y);
                    if (is != 0) {
                        pixels[view.index(x, y)] = (byte) (is == 1 ? first : second);
                    }
                }
            }
        }
    }

    /** Slides everything on {@code view} over, and what's across from it the same way if both sides go together. */
    public void slide(View view, int dx, int dy) {
        slideOne(view, dx, dy);
        if (bothSides && view.other() != view) {
            slideOne(view.other(), -dx, dy);
        }
    }

    private void slideOne(View view, int dx, int dy) {
        byte[] was = Arrays.copyOfRange(pixels, view.start(), view.start() + view.width * view.height);
        for (int y = 0; y < view.height; y++) {
            for (int x = 0; x < view.width; x++) {
                pixels[view.index(x, y)] = view.has(x - dx, y - dy) ? was[(y - dy) * view.width + x - dx] : Wrap.CLEAR;
            }
        }
    }

    // ---- a bit at a time ----

    public void put(View view, int x, int y, int color) {
        if (view.has(x, y)) {
            pixels[view.index(x, y)] = (byte) color;
            if (bothSides) {
                pixels[view.other().index(view.otherX(x), view.otherY(y))] = (byte) color;
            }
        }
    }

    /** Something done with each pixel of a dab. */
    public interface Each {
        void at(int x, int y);
    }

    /** Goes over a dab {@code wide} pixels across about (x, y): square if it's small, and round if it's not. */
    public static void dab(int x, int y, int wide, Each each) {
        int from = -((wide - 1) / 2);
        float middle = from + (wide - 1) / 2.0F;
        float reach = wide * wide / 4.0F + 0.3F;
        for (int dy = from; dy < from + wide; dy++) {
            for (int dx = from; dx < from + wide; dx++) {
                if (wide < 4 || (dx - middle) * (dx - middle) + (dy - middle) * (dy - middle) <= reach) {
                    each.at(x + dx, y + dy);
                }
            }
        }
    }

    public void dab(View view, int x, int y, int wide, int color) {
        dab(x, y, wide, (px, py) -> put(view, px, py, color));
    }

    /** A few drops somewhere in a dab. */
    public void spray(View view, int x, int y, int wide, int color, Random random) {
        dab(x, y, wide, (px, py) -> {
            if (random.nextInt(6) == 0) {
                put(view, px, py, color);
            }
        });
    }

    public void line(View view, int x0, int y0, int x1, int y1, int wide, int color) {
        int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        for (int i = 0; i <= steps; i++) {
            float t = steps == 0 ? 0.0F : (float) i / steps;
            dab(view, Math.round(x0 + (x1 - x0) * t), Math.round(y0 + (y1 - y0) * t), wide, color);
        }
    }

    /** A rectangle between two corners, filled or with a border {@code wide} pixels wide. */
    public void box(View view, int x0, int y0, int x1, int y1, boolean filled, int wide, int color) {
        int left = Math.min(x0, x1);
        int top = Math.min(y0, y1);
        int right = Math.max(x0, x1);
        int bottom = Math.max(y0, y1);
        for (int y = Math.max(0, top); y <= Math.min(view.height - 1, bottom); y++) {
            for (int x = Math.max(0, left); x <= Math.min(view.width - 1, right); x++) {
                if (filled || x < left + wide || x > right - wide || y < top + wide || y > bottom - wide) {
                    put(view, x, y, color);
                }
            }
        }
    }

    /** The same, but as round as fits in there. */
    public void oval(View view, int x0, int y0, int x1, int y1, boolean filled, int wide, int color) {
        float cx = (x0 + x1) / 2.0F;
        float cy = (y0 + y1) / 2.0F;
        float rx = Math.abs(x1 - x0) / 2.0F + 0.5F;
        float ry = Math.abs(y1 - y0) / 2.0F + 0.5F;
        for (int y = Math.max(0, Math.min(y0, y1)); y <= Math.min(view.height - 1, Math.max(y0, y1)); y++) {
            for (int x = Math.max(0, Math.min(x0, x1)); x <= Math.min(view.width - 1, Math.max(x0, x1)); x++) {
                if (within(x - cx, y - cy, rx, ry) && (filled || !within(x - cx, y - cy, rx - wide, ry - wide))) {
                    put(view, x, y, color);
                }
            }
        }
    }

    private static boolean within(float x, float y, float rx, float ry) {
        return rx > 0.0F && ry > 0.0F && x * x / (rx * rx) + y * y / (ry * ry) <= 1.0F;
    }

    /** Fills everything in one color that (x, y) is part of. */
    public void fill(View view, int x, int y, int color) {
        if (!view.has(x, y)) {
            return;
        }
        flood(view, x, y, color);
        if (bothSides) {
            flood(view.other(), view.otherX(x), view.otherY(y), color);
        }
    }

    private void flood(View view, int x, int y, int color) {
        int old = at(view, x, y);
        if (old == color) {
            return;
        }
        int[] todo = new int[view.width * view.height * 4 + 1];
        int count = 0;
        todo[count++] = y * view.width + x;
        while (count > 0) {
            int at = todo[--count];
            if (pixels[view.start() + at] != old) {
                continue;
            }
            pixels[view.start() + at] = (byte) color;
            int px = at % view.width;
            if (px > 0) {
                todo[count++] = at - 1;
            }
            if (px < view.width - 1) {
                todo[count++] = at + 1;
            }
            if (at >= view.width) {
                todo[count++] = at - view.width;
            }
            if (at + view.width < view.width * view.height) {
                todo[count++] = at + view.width;
            }
        }
    }

    /**
     * Puts {@code motif} with its top left corner at (x, y), only where it isn't clear. If both sides go together it's on the other one too:
     * turned over, or, if it's to be {@code read}, the same way round in the same place. (Not where that would land on itself.)
     */
    public void stamp(Motif motif, View view, int x, int y, boolean read) {
        stampOne(motif, view, x, y, false, false);
        if (!bothSides) {
            return;
        }
        View other = view.other();
        int ox = view == View.TOP ? x : view.width - x - motif.width();
        int oy = view == View.TOP ? view.height - y - motif.height() : y;
        if (!read) {
            stampOne(motif, other, ox, oy, view != View.TOP, view == View.TOP);
        } else if (other != view || Math.abs(ox - x) >= motif.width() || Math.abs(oy - y) >= motif.height()) {
            stampOne(motif, other, ox, oy, false, false);
        }
    }

    private void stampOne(Motif motif, View view, int x, int y, boolean flipped, boolean over) {
        for (int dy = 0; dy < motif.height(); dy++) {
            for (int dx = 0; dx < motif.width(); dx++) {
                int color = motif.at(flipped ? motif.width() - 1 - dx : dx, over ? motif.height() - 1 - dy : dy);
                if (color != Wrap.CLEAR && view.has(x + dx, y + dy)) {
                    pixels[view.index(x + dx, y + dy)] = (byte) color;
                }
            }
        }
    }
}
