package com.reiko.cars.glass;

import java.util.Arrays;

/**
 * What's behind a lens: a board of little lamps, {@code cols} across and {@code rows} down, and for each what it's for and when it comes
 * on, if whoever drew it wants it in an order of their own. Never changed once it's made.
 */
public final class LampCells {
    /** How many steps there are to somebody's own order. */
    public static final int STEPS = 16;

    /** What a lamp on the board's for. */
    public enum Kind {
        /** Nothing there. */
        NONE,
        /** What lights the road; and what's only there to be seen: at the back, tail lights. */
        BEAM, RUNNING,
        /** Turn signals; and running lights that turn into them. */
        SIGNAL, SWITCHBACK,
        /** Brake lights; and tail lights that get brighter. */
        BRAKE, TAIL_BRAKE,
        REVERSE,
        /** No lamp at all, but glass that throws light back. */
        REFLECTOR;

        /** Whether there's any call for it at that end of a car. */
        public boolean goes(boolean rear) {
            return switch (this) {
                case BEAM -> !rear;
                case BRAKE, TAIL_BRAKE, REVERSE -> rear;
                default -> true;
            };
        }

        public boolean signals() {
            return this == SIGNAL || this == SWITCHBACK;
        }

        public net.minecraft.network.chat.Component displayName(boolean rear) {
            String name = name().toLowerCase(java.util.Locale.ROOT);
            return net.minecraft.network.chat.Component.translatable("lamps.reikocars.kind." + (this == RUNNING && rear ? "tail" : name));
        }
    }

    /** Says what goes in the middle of each: how far across and down that is, 0 to 1, and how many lamps in from the edge of the lens. */
    public interface Plan {
        Kind at(float u, float v, float edge, int x, int y);
    }

    private static final Kind[] KINDS = Kind.values();

    public final int cols;
    public final int rows;
    /** Its kind, and in the four bits over that, which step it comes on at. */
    private final byte[] at;
    private final int hash;

    private LampCells(int cols, int rows, byte[] at) {
        this.cols = cols;
        this.rows = rows;
        this.at = at;
        this.hash = Arrays.hashCode(at) * 31 + cols;
    }

    public static LampCells empty(int cols, int rows) {
        return new LampCells(cols, rows, new byte[cols * rows]);
    }

    /** The ones {@code outline} has room for, drawn up by {@code plan}. */
    public static LampCells of(int cols, int rows, Outline outline, Plan plan) {
        byte[] at = new byte[cols * rows];
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                float u = (x + 0.5F) / cols;
                float v = (y + 0.5F) / rows;
                if (outline.holds(u, v)) {
                    at[y * cols + x] = (byte) (plan.at(u, v, outline.toEdge(u, v, cols, rows), x, y).ordinal() | x * STEPS / cols << 4);
                }
            }
        }
        return new LampCells(cols, rows, at);
    }

    /** One that's been written down, or null if it's not right. */
    @org.jetbrains.annotations.Nullable
    static LampCells read(int cols, int rows, byte[] at) {
        for (byte cell : at) {
            if ((cell & 15) >= KINDS.length) {
                return null;
            }
        }
        return new LampCells(cols, rows, at);
    }

    byte[] bytes() {
        return at.clone();
    }

    public Kind kind(int x, int y) {
        return KINDS[at[y * cols + x] & 15];
    }

    /** When it comes on, 0 to {@link #STEPS} - 1. */
    public int step(int x, int y) {
        return at[y * cols + x] >> 4 & 15;
    }

    public boolean holds(int x, int y) {
        return x >= 0 && y >= 0 && x < cols && y < rows;
    }

    public LampCells with(int x, int y, Kind kind) {
        return put(x, y, kind.ordinal() | step(x, y) << 4);
    }

    public LampCells with(int x, int y, int step) {
        return put(x, y, kind(x, y).ordinal() | Math.clamp(step, 0, STEPS - 1) << 4);
    }

    private LampCells put(int x, int y, int value) {
        if ((byte) value == at[y * cols + x]) {
            return this;
        }
        byte[] out = at.clone();
        out[y * cols + x] = (byte) value;
        return new LampCells(cols, rows, out);
    }

    /** With {@code kind} wherever there's the same as at ({@code x}, {@code y}), all the way out from there. */
    public LampCells filled(int x, int y, Kind kind, Outline outline) {
        Kind was = kind(x, y);
        if (was == kind) {
            return this;
        }
        byte[] out = at.clone();
        java.util.ArrayDeque<int[]> todo = new java.util.ArrayDeque<>();
        todo.add(new int[] {x, y});
        while (!todo.isEmpty()) {
            int[] next = todo.pop();
            int i = next[1] * cols + next[0];
            if (!holds(next[0], next[1]) || (out[i] & 15) != was.ordinal() || !outline.holds((next[0] + 0.5F) / cols, (next[1] + 0.5F) / rows)) {
                continue;
            }
            out[i] = (byte) (out[i] & 0xF0 | kind.ordinal());
            for (int[] way : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                if (holds(next[0] + way[0], next[1] + way[1])) {
                    todo.push(new int[] {next[0] + way[0], next[1] + way[1]});
                }
            }
        }
        return new LampCells(cols, rows, out);
    }

    /** The same, as near as can be, on a board of another size. */
    public LampCells resized(int cols, int rows) {
        if (cols == this.cols && rows == this.rows) {
            return this;
        }
        byte[] out = new byte[cols * rows];
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                out[y * cols + x] = at[(int) ((y + 0.5F) * this.rows / rows) * this.cols + (int) ((x + 0.5F) * this.cols / cols)];
            }
        }
        return new LampCells(cols, rows, out);
    }

    /** With what {@code to} says in place of each kind there is. */
    public LampCells changed(java.util.function.UnaryOperator<Kind> to) {
        byte[] out = at.clone();
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) (out[i] & 0xF0 | to.apply(KINDS[out[i] & 15]).ordinal());
        }
        return new LampCells(cols, rows, out);
    }

    /** For a lens that was {@code was} and is now {@code now}: where there's more of it than there was, more of whatever's nearest. */
    public LampCells spread(Outline was, Outline now) {
        byte[] out = at.clone();
        for (int i = 0; i < out.length; i++) {
            float u = (i % cols + 0.5F) / cols;
            float v = (i / cols + 0.5F) / rows;
            if (kind(i % cols, i / cols) != Kind.NONE || !now.holds(u, v) || was.holds(u, v)) {
                continue;
            }
            double least = Double.MAX_VALUE;
            for (int j = 0; j < at.length; j++) {
                double away = Math.hypot(j % cols - i % cols, j / cols - i / cols);
                if (away < least && was.holds((j % cols + 0.5F) / cols, (j / cols + 0.5F) / rows)) {
                    least = away;
                    out[i] = (byte) (out[i] & 0xF0 | at[j] & 15);
                }
            }
        }
        return new LampCells(cols, rows, out);
    }

    /** The other way about, left for right. */
    public LampCells mirrored() {
        byte[] out = new byte[at.length];
        for (int i = 0; i < at.length; i++) {
            out[i] = at[i / cols * cols + cols - 1 - i % cols];
        }
        return new LampCells(cols, rows, out);
    }

    /** How many of {@code kind} there are behind {@code outline}. */
    public int count(Outline outline, Kind kind) {
        int count = 0;
        for (int i = 0; i < at.length; i++) {
            count += (at[i] & 15) == kind.ordinal() && outline.holds((i % cols + 0.5F) / cols, (i / cols + 0.5F) / rows) ? 1 : 0;
        }
        return count;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof LampCells cells && cols == cells.cols && hash == cells.hash && Arrays.equals(at, cells.at);
    }

    @Override
    public int hashCode() {
        return hash;
    }
}
