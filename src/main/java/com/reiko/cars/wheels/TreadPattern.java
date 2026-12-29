package com.reiko.cars.wheels;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/**
 * The pattern cut in a tire: {@link #SIZE} squares across it and as many along, and then the same again, right round. Each is rubber
 * that touches the road, or a groove. What the shape of it does for the tire is worked out here, by what a groove's for: one that
 * leads out to the side or right round carries water off, edges across it bite in snow, and wide gaps throw the mud out again.
 */
public final class TreadPattern {
    public static final int SIZE = 16;
    public static final int BYTES = SIZE * SIZE / 8;

    /** Two bytes for each row of it, bit by bit: 1 for rubber. */
    private final byte[] cells;
    private final int hash;
    /** How much of it's rubber, 0 to 1. */
    public final float rubber;
    /** How much of it's grooves that go somewhere; */
    public final float open;
    /** how many edges there are across it, for each square: 1 for every other row a groove; */
    public final float bite;
    /** how much is cuts one square wide, with rubber before and behind; */
    public final float sipes;
    /** how much is gaps wide enough for mud to drop out of again; */
    public final float gaps;
    /** and how much of the rubber is in blocks so small they bend. */
    public final float squirm;

    private TreadPattern(byte[] cells) {
        this.cells = cells;
        this.hash = Arrays.hashCode(cells);
        int rubber = 0;
        int edges = 0;
        int cuts = 0;
        int wide = 0;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                boolean on = is(x, y);
                rubber += on ? 1 : 0;
                edges += on != is(x, y + 1) ? 1 : 0;
                cuts += !on && is(x, y - 1) && is(x, y + 1) ? 1 : 0;
                wide += on ? 0 : isGap(x, y, 3) ? 4 : isGap(x, y, 2) ? 1 : 0;
            }
        }
        float all = SIZE * SIZE;
        this.rubber = rubber / all;
        this.bite = edges / all;
        this.sipes = cuts / all;
        this.gaps = wide / all / 4.0F;
        int[] open = {0};
        groups(false, (size, edge, round) -> open[0] += edge || round ? size : 0);
        this.open = open[0] / all;
        int[] small = {0};
        groups(true, (size, edge, round) -> small[0] += !round && size < 9 ? size : 0);
        this.squirm = rubber == 0 ? 1.0F : (float) small[0] / rubber;
    }

    /** Whether there's a groove at least {@code size} squares by {@code size} round about here. */
    private boolean isGap(int x, int y, int size) {
        for (int left = x - size + 1; left <= x; left++) {
            for (int top = y - size + 1; top <= y; top++) {
                boolean clear = true;
                for (int i = 0; i < size * size && clear; i++) {
                    int at = left + i % size;
                    clear = at < 0 || at >= SIZE || !is(at, top + i / size); // (past the edge there's nothing in the way)
                }
                if (clear) {
                    return true;
                }
            }
        }
        return false;
    }

    private interface Group {
        /** One of {@code size} squares; whether it comes out at the {@code edge}, or goes right {@code round}. */
        void found(int size, boolean edge, boolean round);
    }

    /** Every lot of squares that are {@code rubber}, or not, and touch each other. */
    private void groups(boolean rubber, Group group) {
        boolean[] seen = new boolean[SIZE * SIZE];
        int[] turns = new int[SIZE * SIZE]; // how many times round it was when we got to each
        for (int start = 0; start < seen.length; start++) {
            if (seen[start] || is(start % SIZE, start / SIZE) != rubber) {
                continue;
            }
            Deque<int[]> next = new ArrayDeque<>();
            next.add(new int[] {start % SIZE, start / SIZE});
            seen[start] = true;
            int size = 0;
            boolean edge = false;
            boolean round = false;
            while (!next.isEmpty()) {
                int[] at = next.poll();
                size++;
                edge |= at[0] == 0 || at[0] == SIZE - 1;
                turns[at(at[0], at[1])] = Math.floorDiv(at[1], SIZE);
                for (int[] step : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                    int x = at[0] + step[0];
                    int y = at[1] + step[1];
                    if (x < 0 || x >= SIZE || is(x, y) != rubber) {
                        continue;
                    }
                    int cell = at(x, y);
                    if (!seen[cell]) {
                        seen[cell] = true;
                        turns[cell] = Math.floorDiv(y, SIZE);
                        next.add(new int[] {x, y});
                    } else {
                        round |= turns[cell] != Math.floorDiv(y, SIZE);
                    }
                }
            }
            group.found(size, edge, round);
        }
    }

    private static int at(int x, int y) {
        return Math.floorMod(y, SIZE) * SIZE + x;
    }

    /** Whether the square {@code x} across and {@code y} along is rubber. (It goes round and round, but not over the side.) */
    public boolean is(int x, int y) {
        int cell = at(x, y);
        return (cells[cell >> 3] & 1 << (cell & 7)) != 0;
    }

    public static TreadPattern of(byte[] cells) {
        return new TreadPattern(Arrays.copyOf(cells, BYTES));
    }

    public byte[] bytes() {
        return cells.clone();
    }

    /** With the square at {@code x}, {@code y} made {@code rubber}, or a groove. */
    public TreadPattern with(int x, int y, boolean rubber) {
        if (x < 0 || x >= SIZE || is(x, y) == rubber) {
            return this;
        }
        byte[] out = cells.clone();
        int cell = at(x, y);
        out[cell >> 3] ^= (byte) (1 << (cell & 7));
        return new TreadPattern(out);
    }

    /** What's rubber, by where it is. */
    public interface Shape {
        boolean rubber(int x, int y);
    }

    public static TreadPattern drawn(Shape shape) {
        byte[] out = new byte[BYTES];
        for (int cell = 0; cell < SIZE * SIZE; cell++) {
            if (shape.rubber(cell % SIZE, cell / SIZE)) {
                out[cell >> 3] |= (byte) (1 << (cell & 7));
            }
        }
        return new TreadPattern(out);
    }

    /** Moved along by {@code rows}. */
    public TreadPattern moved(int rows) {
        return drawn((x, y) -> is(x, y - rows));
    }

    /** With grooves for rubber, and rubber for grooves. */
    public TreadPattern inverted() {
        return drawn((x, y) -> !is(x, y));
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TreadPattern pattern && hash == pattern.hash && Arrays.equals(cells, pattern.cells);
    }

    @Override
    public int hashCode() {
        return hash;
    }

    private static final String[] PAW = {
        "................", "...##......##...", "...##..##..##...", "......####......", ".##...####...##.", ".##..........##.", ".....######.....", "....########....",
        "....########....", ".....##..##.....", "................", "##....####....##", "##....####....##", "................", "...##......##...", "...##......##..."};
    private static final String[] HEART = {
        "................", "##..##....##..##", "##.####..####.##", "...##########...", "...##########...", "##..########..##", "##...######...##", "......####......",
        ".......##.......", "####........####", "#####......#####", "######.##.######", "#####.####.#####", "####...##...####", "###..........###", "##............##"};
    private static final String[] BOLT = {
        "##.....####...##", "##....####....##", "##...####.....##", "....########....", "##..########..##", "##.....####...##", "##....####....##", "......###.......",
        "##...###......##", "##...##.......##", "##..##........##", "....#......##...", "##........###.##", "##.......###..##", "##......####..##", ".......####....."};

    private static Shape drawing(String[] rows) {
        return (x, y) -> rows[y].charAt(x) == '#';
    }

    /** How far from the middle {@code x} is, in squares: 0 for the two in the middle, 7 for the two at the edges. */
    private static int out(int x) {
        return x < 8 ? 7 - x : x - 8;
    }

    /** Ones to start from. */
    public enum Preset {
        HIGHWAY((x, y) -> !(out(x) == 3 || out(x) == 0 && y % 8 == 3 || out(x) > 3 && (y + (x < 8 ? 0 : 2)) % 4 == 0)),
        SPORT((x, y) -> !(out(x) == 2 || out(x) > 2 && (y + out(x)) % 8 == 0)),
        SLICK((x, y) -> true),
        RAIN((x, y) -> !(out(x) == 0 || out(x) == 4 || (y + out(x)) % 6 == 0 && y < 12 || y == 14 && out(x) > 4)),
        SNOW((x, y) -> !(out(x) == 0 && y % 8 < 5 || (y + out(x)) % 8 < 1 || out(x) == 4 || (y + out(x)) % 2 == 0 && out(x) != 1 && out(x) != 6)),
        ALL_TERRAIN((x, y) -> !((out(x) == (y / 4 % 2 == 0 ? 3 : 2)) || y % 8 < 2 && out(x) < 4 || (y + 4) % 8 < 3 && out(x) > 2)),
        MUD((x, y) -> x < 8 ? (y + out(x) / 3) % 8 < 4 && x < 8 : (y + 4 + out(x) / 3) % 8 < 4),
        ROCKS((x, y) -> !(y % 8 < 3 && out(x) < 4 || (y + 4) % 8 < 3 && out(x) > 2 || out(x) == 3 || y % 8 == 5 && out(x) < 3)),
        VINTAGE((x, y) -> out(x) % 2 != 1 || out(x) == 7),
        BRICKS((x, y) -> y % 4 != 0 && (x + (y / 4 % 2) * 4) % 8 != 0),
        PAWS(drawing(PAW)),
        HEARTS(drawing(HEART)),
        LIGHTNING(drawing(BOLT));

        public final TreadPattern pattern;

        Preset(Shape shape) {
            this.pattern = drawn(shape);
        }

        /** Whether {@code pattern} is one of these. */
        public static boolean has(TreadPattern pattern) {
            return java.util.Arrays.stream(values()).anyMatch(preset -> preset.pattern.equals(pattern));
        }

        public Component displayName() {
            return Component.translatable("wheels.reikocars.tread." + name().toLowerCase(Locale.ROOT));
        }
    }
}
