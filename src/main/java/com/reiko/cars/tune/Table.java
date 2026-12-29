package com.reiko.cars.tune;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

/**
 * One of the maps in an engine computer: a number for how fast the engine's turning, across, and how hard it's working, down. They're steps
 * away from the factory's map, so a table of nothing but zeros is the one the engine came with. It never changes: setting a cell makes a new one.
 *
 * <p>Between two cells it's something between the two, as it is in a real one.
 */
public final class Table {
    /** Eighths of the revs it can turn, the last being its redline. */
    public static final int COLUMNS = 8;
    /** Rolling along; half the pedal; all of it; and with half of its boost, and all of that. */
    public static final int ROWS = 5;
    public static final int CRUISE = 0;
    public static final int FULL = 2;
    public static final int BOOSTED = 4;
    public static final int CELLS = COLUMNS * ROWS;
    /** Further than any computer goes. */
    static final int MOST = 40;

    public static final Table FACTORY = new Table(new byte[CELLS]);

    static final Codec<Table> CODEC = Codec.INT.listOf().xmap(Table::of, table -> IntStream.range(0, CELLS).mapToObj(i -> (int) table.cells[i]).toList());
    static final StreamCodec<ByteBuf, Table> STREAM_CODEC = StreamCodec.of((buffer, table) -> buffer.writeBytes(table.cells), buffer -> {
        byte[] cells = new byte[CELLS];
        buffer.readBytes(cells);
        return new Table(cells);
    });

    private final byte[] cells;

    private Table(byte[] cells) {
        this.cells = cells;
        for (int i = 0; i < cells.length; i++) {
            cells[i] = (byte) Mth.clamp(cells[i], -MOST, MOST);
        }
    }

    private static Table of(List<Integer> cells) {
        byte[] out = new byte[CELLS];
        for (int i = 0; i < Math.min(CELLS, cells.size()); i++) {
            out[i] = cells.get(i).byteValue();
        }
        return new Table(out);
    }

    public static int cell(int column, int row) {
        return row * COLUMNS + column;
    }

    public int get(int column, int row) {
        return cells[cell(column, row)];
    }

    public Table with(int column, int row, int value) {
        byte[] out = cells.clone();
        out[cell(column, row)] = (byte) Mth.clamp(value, -MOST, MOST);
        return new Table(out);
    }

    /** With no cell further than {@code most} from the factory's. */
    public Table within(int most) {
        byte[] out = cells.clone();
        for (int i = 0; i < CELLS; i++) {
            out[i] = (byte) Mth.clamp(out[i], -most, most);
        }
        return new Table(out);
    }

    /** What it says for an engine turning at {@code revs} of its redline (0 to 1), working as hard as row {@code load}. */
    public double at(double revs, double load) {
        double across = Mth.clamp(revs * COLUMNS - 1.0, 0.0, COLUMNS - 1.0);
        double down = Mth.clamp(load, 0.0, ROWS - 1.0);
        int column = Math.min(COLUMNS - 2, (int) across);
        int row = Math.min(ROWS - 2, (int) down);
        double right = across - column;
        double low = down - row;
        return (get(column, row) * (1.0 - right) + get(column + 1, row) * right) * (1.0 - low) + (get(column, row + 1) * (1.0 - right) + get(column + 1, row + 1) * right) * low;
    }

    /** The cell nearest to that. */
    public static int nearest(double revs, double load) {
        return cell((int) Mth.clamp(Math.round(revs * COLUMNS - 1.0), 0L, COLUMNS - 1L), (int) Mth.clamp(Math.round(load), 0L, ROWS - 1L));
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Table table && Arrays.equals(cells, table.cells);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(cells);
    }

    @Override
    public String toString() {
        return Arrays.toString(cells);
    }
}
