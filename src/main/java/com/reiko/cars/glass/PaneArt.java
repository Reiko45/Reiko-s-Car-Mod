package com.reiko.cars.glass;

import com.reiko.cars.badge.Stamp;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/**
 * What's etched and stained into a pane of glass: a sheet of little squares, each clear, frosted more or less, or stained a color. There are
 * {@link #FINEST} of them along its longer side, and as many along the other as makes them square.
 */
public final class PaneArt {
    public static final int FINEST = 48;
    private static final int FEWEST = 6;
    public static final int CLEAR = 0;
    /** The inks: what the acid does, lightest first, and then what's painted on and fired. */
    public static final Ink[] INKS = Ink.values();

    public enum Ink {
        CLEAR(0, 0.0F), MIST(0xE8F0F4, 0.32F), FROST(0xEEF4F7, 0.58F), DEEP(0xF8FBFC, 0.86F),
        WHITE(0xF4F4F0, 0.72F), SILVER(0xB4B8BC, 0.7F), GREY(0x5A5E64, 0.72F), BLACK(0x16171A, 0.94F), BROWN(0x7A4A26, 0.72F), RED(0xD6201C, 0.66F), ORANGE(0xF07A18, 0.64F),
        YELLOW(0xF8D22A, 0.62F), LIME(0x8CD62A, 0.62F), GREEN(0x1E8A3A, 0.68F), CYAN(0x1EA8B4, 0.64F), SKY(0x58B8F0, 0.6F), BLUE(0x2440C8, 0.68F), PURPLE(0x7A2CC0, 0.68F),
        MAGENTA(0xC83CC4, 0.64F), PINK(0xF492B4, 0.62F);

        public final int rgb;
        /** How much of what's behind it it hides, 0 to 1. */
        public final float thick;

        Ink(int rgb, float thick) {
            this.rgb = rgb;
            this.thick = thick;
        }

        /** Whether it's painted on, rather than eaten into the glass. */
        public boolean isStain() {
            return ordinal() > DEEP.ordinal();
        }

        public Component displayName() {
            return Component.translatable("glass.reikocars.ink." + name().toLowerCase(Locale.ROOT));
        }
    }

    public final int cols;
    public final int rows;
    private final byte[] cells;

    private PaneArt(int cols, int rows, byte[] cells) {
        this.cols = cols;
        this.rows = rows;
        this.cells = cells;
    }

    private static int cells(int side, int longest) {
        return Math.clamp(Math.round((float) FINEST * side / longest), FEWEST, FINEST);
    }

    /** With nothing on it, for a pane {@code wide} by {@code tall}. */
    public static PaneArt empty(int wide, int tall) {
        int cols = cells(wide, Math.max(wide, tall));
        int rows = cells(tall, Math.max(wide, tall));
        return new PaneArt(cols, rows, new byte[cols * rows]);
    }

    /** What {@link #bytes} gave, or null if that isn't right. */
    static PaneArt read(int wide, int tall, byte[] bytes) {
        PaneArt out = empty(wide, tall);
        for (byte ink : bytes) {
            if (ink < 0 || ink >= INKS.length) {
                return null;
            }
        }
        return bytes.length == out.cells.length ? new PaneArt(out.cols, out.rows, bytes.clone()) : null;
    }

    byte[] bytes() {
        return cells;
    }

    public int at(int x, int y) {
        return cells[y * cols + x];
    }

    /** The ink at a place 0 to 1 across and down. */
    public Ink ink(float u, float v) {
        return INKS[at(Math.clamp((int) (u * cols), 0, cols - 1), Math.clamp((int) (v * rows), 0, rows - 1))];
    }

    public boolean isEmpty() {
        for (byte ink : cells) {
            if (ink != CLEAR) {
                return false;
            }
        }
        return true;
    }

    /** How much of it's been worked on: 0 to 1. */
    public float share() {
        int count = 0;
        for (byte ink : cells) {
            count += ink == CLEAR ? 0 : 1;
        }
        return (float) count / cells.length;
    }

    public boolean has(boolean stain) {
        for (byte ink : cells) {
            if (ink != CLEAR && INKS[ink].isStain() == stain) {
                return true;
            }
        }
        return false;
    }

    /** All its squares, to work on: hand them back to {@link #with(byte[])}. */
    public byte[] copy() {
        return cells.clone();
    }

    public PaneArt with(byte[] cells) {
        return new PaneArt(cols, rows, cells.clone());
    }

    /** The same picture on a pane {@code wide} by {@code tall}: in the middle, and no more stretched than it was. */
    PaneArt resized(int wide, int tall) {
        PaneArt out = empty(wide, tall);
        if (out.cols == cols && out.rows == rows) {
            return this;
        }
        float scale = Math.min((float) out.cols / cols, (float) out.rows / rows);
        for (int i = 0; i < out.cells.length; i++) {
            float x = (i % out.cols + 0.5F - out.cols / 2.0F) / scale + cols / 2.0F;
            float y = (i / out.cols + 0.5F - out.rows / 2.0F) / scale + rows / 2.0F;
            if (x >= 0.0F && y >= 0.0F && x < cols && y < rows) {
                out.cells[i] = cells[(int) y * cols + (int) x];
            }
        }
        return out;
    }

    public PaneArt mirrored() {
        byte[] out = new byte[cells.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = cells[i / cols * cols + cols - 1 - i % cols];
        }
        return new PaneArt(cols, rows, out);
    }

    /** With {@code stamp} in {@code ink}, its middle at a square. */
    public PaneArt stamped(Stamp stamp, int x, int y, int ink) {
        byte[] out = cells.clone();
        stamp(out, cols, rows, stamp, x, y, ink);
        return new PaneArt(cols, rows, out);
    }

    /** The same, on squares that are being worked on. */
    public static void stamp(byte[] cells, int cols, int rows, Stamp stamp, int x, int y, int ink) {
        for (int i = 0; i < stamp.pixels().length; i++) {
            int px = x - stamp.width() / 2 + i % stamp.width();
            int py = y - stamp.height() / 2 + i / stamp.width();
            if (stamp.pixels()[i] != 0 && px >= 0 && py >= 0 && px < cols && py < rows) {
                cells[py * cols + px] = (byte) ink;
            }
        }
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof PaneArt art && cols == art.cols && Arrays.equals(cells, art.cells);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(cells);
    }
}
