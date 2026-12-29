package com.reiko.cars.badge;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * A badge while it's being drawn: its pixels, everything that can be done to them, and the way back. {@link #begin} goes before each
 * thing the player does, however many pixels that is.
 */
public final class Canvas {
    private static final int SIZE = Badge.SIZE;
    private static final int STEPS = 60;

    private final char[] pixels = new char[Badge.PIXELS];
    private final Deque<String> before = new ArrayDeque<>();
    private final Deque<String> after = new ArrayDeque<>();
    /** Whether everything's drawn on both halves alike. */
    public boolean mirrored;

    public Canvas(String art) {
        set(art);
    }

    /** As a badge's art. */
    public String art() {
        return new String(pixels);
    }

    private void set(String art) {
        for (int i = 0; i < pixels.length; i++) {
            pixels[i] = i < art.length() && Ink.isOne(art.charAt(i)) ? art.charAt(i) : Badge.CLEAR;
        }
    }

    public char at(int x, int y) {
        return inside(x, y) ? pixels[y * SIZE + x] : Badge.CLEAR;
    }

    public static boolean inside(int x, int y) {
        return x >= 0 && y >= 0 && x < SIZE && y < SIZE;
    }

    /** Remembers how it is, to go back to. */
    public void begin() {
        String now = art();
        if (!now.equals(before.peek())) {
            before.push(now);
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

    private boolean step(Deque<String> from, Deque<String> to) {
        String now = art();
        while (!from.isEmpty()) {
            String then = from.pop();
            if (!then.equals(now)) {
                to.push(now);
                set(then);
                return true;
            }
        }
        return false;
    }

    public void clear() {
        Arrays.fill(pixels, Badge.CLEAR);
    }

    /** All of it at once: a badge that's been pasted. */
    public void replace(Badge badge) {
        set(badge.art());
    }

    private void put(int x, int y, char ink) {
        if (inside(x, y)) {
            pixels[y * SIZE + x] = ink;
            if (mirrored) {
                pixels[y * SIZE + SIZE - 1 - x] = ink;
            }
        }
    }

    /** A dab {@code wide} pixels square about (x, y). */
    public void dab(int x, int y, int wide, char ink) {
        int from = -((wide - 1) / 2);
        for (int dy = from; dy < from + wide; dy++) {
            for (int dx = from; dx < from + wide; dx++) {
                put(x + dx, y + dy, ink);
            }
        }
    }

    public void line(int x0, int y0, int x1, int y1, int wide, char ink) {
        int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        for (int i = 0; i <= steps; i++) {
            float t = steps == 0 ? 0.0F : (float) i / steps;
            dab(Math.round(x0 + (x1 - x0) * t), Math.round(y0 + (y1 - y0) * t), wide, ink);
        }
    }

    /** Fills everything in one color that (x, y) is part of. */
    public void fill(int x, int y, char ink) {
        flood(x, y, ink);
        if (mirrored) {
            flood(SIZE - 1 - x, y, ink);
        }
    }

    private void flood(int x, int y, char ink) {
        char old = at(x, y);
        if (!inside(x, y) || old == ink) {
            return;
        }
        Deque<int[]> todo = new ArrayDeque<>();
        todo.push(new int[] {x, y});
        while (!todo.isEmpty()) {
            int[] p = todo.pop();
            if (inside(p[0], p[1]) && at(p[0], p[1]) == old) {
                pixels[p[1] * SIZE + p[0]] = ink;
                todo.push(new int[] {p[0] + 1, p[1]});
                todo.push(new int[] {p[0] - 1, p[1]});
                todo.push(new int[] {p[0], p[1] + 1});
                todo.push(new int[] {p[0], p[1] - 1});
            }
        }
    }

    /** Puts {@code stamp} with its top left corner at (x, y): only where it isn't clear. */
    public void stamp(Stamp stamp, int x, int y, char ink, char rim) {
        for (int dy = 0; dy < stamp.height(); dy++) {
            for (int dx = 0; dx < stamp.width(); dx++) {
                int is = stamp.at(dx, dy);
                if (is != 0) {
                    put(x + dx, y + dy, is == Stamp.RIM ? rim : ink);
                }
            }
        }
    }
}
