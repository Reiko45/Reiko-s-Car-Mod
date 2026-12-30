package com.reiko.cars.plating;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.network.chat.Component;

/**
 * What's cut into metal: {@link #SIZE} squares across and as many down, each cut away or left standing, and then the same again on every
 * side. There are some to start from, which {@code tools/plating/patterns.py} draws, and no end of others that people draw themselves.
 */
public final class EngravingPattern {
    public static final int SIZE = 32;
    public static final int BYTES = SIZE * SIZE / 8;
    public static final EngravingPattern NOTHING = new EngravingPattern(new byte[BYTES]);

    /** Four bytes for each row, bit by bit: 1 for what's cut. */
    private final byte[] cells;
    private final int hash;

    private EngravingPattern(byte[] cells) {
        this.cells = cells;
        this.hash = Arrays.hashCode(cells);
    }

    public static EngravingPattern of(byte[] cells) {
        return new EngravingPattern(Arrays.copyOf(cells, BYTES));
    }

    public byte[] bytes() {
        return cells.clone();
    }

    /** Whether the square {@code x} across and {@code y} down is cut. (It goes on and on, every way.) */
    public boolean is(int x, int y) {
        int cell = Math.floorMod(y, SIZE) * SIZE + Math.floorMod(x, SIZE);
        return (cells[cell >> 3] & 1 << (cell & 7)) != 0;
    }

    /** With the square at {@code x}, {@code y} {@code cut}, or not. */
    public EngravingPattern with(int x, int y, boolean cut) {
        if (x < 0 || y < 0 || x >= SIZE || y >= SIZE || is(x, y) == cut) {
            return this;
        }
        byte[] out = cells.clone();
        int cell = y * SIZE + x;
        out[cell >> 3] ^= (byte) (1 << (cell & 7));
        return new EngravingPattern(out);
    }

    /** What's cut, by where it is. */
    public interface Shape {
        boolean cut(int x, int y);
    }

    public static EngravingPattern drawn(Shape shape) {
        byte[] out = new byte[BYTES];
        for (int cell = 0; cell < SIZE * SIZE; cell++) {
            if (shape.cut(cell % SIZE, cell / SIZE)) {
                out[cell >> 3] |= (byte) (1 << (cell & 7));
            }
        }
        return new EngravingPattern(out);
    }

    /** With what's cut left standing, and the other way round. */
    public EngravingPattern inverted() {
        return drawn((x, y) -> !is(x, y));
    }

    /** Slid along by so many squares. */
    public EngravingPattern moved(int across, int down) {
        return drawn((x, y) -> is(x - across, y - down));
    }

    /** How much of it's cut, 0 to 1. */
    public float much() {
        int cut = 0;
        for (byte each : cells) {
            cut += Integer.bitCount(each & 255);
        }
        return (float) cut / (SIZE * SIZE);
    }

    public boolean isEmpty() {
        return equals(NOTHING);
    }

    /** Which of the {@link #READY} ones it is, or -1. */
    public int ready() {
        for (int i = 0; i < READY.size(); i++) {
            if (READY.get(i).pattern.equals(this)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof EngravingPattern pattern && hash == pattern.hash && Arrays.equals(cells, pattern.cells);
    }

    @Override
    public int hashCode() {
        return hash;
    }

    /** One that's there to start from. */
    public record Ready(String id, EngravingPattern pattern) {
        public Component displayName() {
            return Component.translatable("plating.reikocars.pattern." + id);
        }
    }

    /** All of those, in order. (Saved by their places in this list: new ones go at the end.) */
    public static final List<Ready> READY = read();

    private static List<Ready> read() {
        List<Ready> out = new ArrayList<>();
        try (InputStream in = EngravingPattern.class.getResourceAsStream("/data/reikocars/plating/patterns.txt");
                BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            List<String> lines = reader.lines().toList();
            for (int i = 0; i + SIZE < lines.size(); i += SIZE + 1) {
                List<String> rows = lines.subList(i + 1, i + 1 + SIZE);
                out.add(new Ready(lines.get(i), drawn((x, y) -> rows.get(y).charAt(x) == '#')));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return List.copyOf(out);
    }

    public static EngravingPattern ready(String id) {
        return READY.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow().pattern;
    }
}
