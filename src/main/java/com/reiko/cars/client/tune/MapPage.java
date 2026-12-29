package com.reiko.cars.client.tune;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.tune.Managed;
import com.reiko.cars.tune.Table;
import java.util.List;
import java.util.Locale;
import java.util.function.IntUnaryOperator;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

/**
 * One of the maps: revs across, how hard the engine's working down, and in each cell when the spark comes or how much air there is to the fuel. Cells are picked by
 * dragging over them. Blue is the safe way from what the factory had, and orange the other; one it's knocked in has a red corner.
 */
final class MapPage extends TuningScreen.Page {
    private static final int GRID_X = 66;
    private static final int GRID_Y = 13;
    private static final int CELL_WIDTH = 32;
    private static final int CELL_HEIGHT = 16;
    private static final int GRID_BOTTOM = GRID_Y + CELL_HEIGHT * Table.ROWS;
    private static final String[] ROWS = {"cruise", "half", "full", "half_boost", "full_boost"};

    private final boolean spark;
    private int fromX = 3;
    private int fromY = Table.FULL;
    private int toX = 3;
    private int toY = Table.FULL;
    private boolean picking;

    MapPage(boolean spark) {
        this.spark = spark;
    }

    private Table table() {
        return spark ? screen.edit().spark() : screen.edit().fuel();
    }

    private void set(Table table) {
        screen.change(spark ? screen.edit().withSpark(table) : screen.edit().withFuel(table));
    }

    private void each(java.util.function.BiFunction<int[], Integer, Integer> to) {
        Table before = table();
        Table after = before;
        for (int row = Math.min(fromY, toY); row <= Math.max(fromY, toY); row++) {
            for (int column = Math.min(fromX, toX); column <= Math.max(fromX, toX); column++) {
                after = after.with(column, row, to.apply(new int[] {column, row}, before.get(column, row)));
            }
        }
        set(after);
    }

    private void nudge(int by) {
        each((at, value) -> value + by);
    }

    /** Every cell that's picked nearer to those round it. */
    private void smooth() {
        Table before = table();
        each((at, value) -> {
            int sum = value * 4;
            int count = 4;
            for (int[] way : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int column = at[0] + way[0];
                int row = at[1] + way[1];
                if (column >= 0 && column < Table.COLUMNS && row >= 0 && row < Table.ROWS) {
                    sum += before.get(column, row);
                    count++;
                }
            }
            return Math.round(sum / (float) count);
        });
    }

    @Override
    void init(int x, int y) {
        int at = y + TuningScreen.PAGE_HEIGHT - 15;
        screen.put(new TuningScreen.Key(x, at, 22, Component.literal("-"), () -> false, () -> nudge(-1)));
        screen.put(new TuningScreen.Key(x + 24, at, 22, Component.literal("+"), () -> false, () -> nudge(1)));
        screen.put(new TuningScreen.Key(x + 48, at, 50, Component.translatable("tune.reikocars.smooth"), () -> false, this::smooth));
        screen.put(new TuningScreen.Key(x + 100, at, 50, Component.translatable("tune.reikocars.factory"), () -> false, () -> each((cell, value) -> 0)));
        screen.put(new TuningScreen.Key(x + 152, at, 50, Component.translatable("tune.reikocars.all"), () -> false, () -> {
            fromX = fromY = 0;
            toX = Table.COLUMNS - 1;
            toY = Table.ROWS - 1;
        }));
    }

    private static double revs(int column) {
        return (column + 1.0) / Table.COLUMNS;
    }

    /** What's in a cell, {@code steps} from the factory's. */
    private String value(int column, int row, int steps) {
        CustomPart engine = screen.engine().part();
        return spark ? Integer.toString((int) Math.round(Managed.factorySpark(engine, revs(column), row) + steps))
                : String.format(Locale.ROOT, "%.1f", Managed.factoryMixture(engine, row) - Managed.step(engine) * steps);
    }

    /** Whether there's any getting to that row: without a blower there's no boost. */
    private boolean reaches(int row) {
        return row <= Table.FULL || screen.car.stats().engine.boost > 0.0;
    }

    /** How dangerous, or how careful, a cell is against the factory's: orange and blue, more of either the further it is. */
    private int color(int steps) {
        float far = Mth.clamp((spark ? steps : -steps) / Math.max(4.0F, 0.8F * screen.part().stat("trims")), -1.0F, 1.0F);
        int to = far > 0.0F ? 0xC25E1C : 0x2C67B4;
        return 0xFF000000 | net.minecraft.util.FastColor.ARGB32.lerp(0.12F * Math.signum(Math.abs(far)) + 0.88F * Math.abs(far), 0xFF232C38, 0xFF000000 | to) & 0xFFFFFF;
    }

    @Override
    void draw(GuiGraphics graphics, int x, int y, double mouseX, double mouseY, float partialTick) {
        Font font = screen.font();
        double safe = screen.car.stats().engine.safeRevs;
        graphics.drawString(font, Component.translatable("tune.reikocars.revs"), x, y + 2, TuningScreen.MUTED, false);
        for (int column = 0; column < Table.COLUMNS; column++) {
            String revs = String.format(Locale.ROOT, "%.1f", safe * revs(column) / 1000.0);
            graphics.drawString(font, revs, x + GRID_X + column * CELL_WIDTH + (CELL_WIDTH - font.width(revs)) / 2, y + 2, TuningScreen.MUTED, false);
        }
        int x0 = Math.min(fromX, toX);
        int x1 = Math.max(fromX, toX);
        int y0 = Math.min(fromY, toY);
        int y1 = Math.max(fromY, toY);
        for (int row = 0; row < Table.ROWS; row++) {
            int at = y + GRID_Y + row * CELL_HEIGHT;
            boolean on = reaches(row);
            graphics.drawString(font, Component.translatable("tune.reikocars.row." + ROWS[row]), x, at + 4, on ? TuningScreen.INK : 0xFF566274, false);
            for (int column = 0; column < Table.COLUMNS; column++) {
                int left = x + GRID_X + column * CELL_WIDTH;
                int steps = table().get(column, row);
                graphics.fill(left, at, left + CELL_WIDTH - 1, at + CELL_HEIGHT - 1, on ? color(steps) : 0xFF171D26);
                String value = value(column, row, steps);
                graphics.drawString(font, value, left + (CELL_WIDTH - 1 - font.width(value)) / 2, at + 4, on ? TuningScreen.INK : 0xFF566274, false);
                if (screen.edit().heardAt(Table.cell(column, row))) {
                    for (int i = 0; i < 5; i++) {
                        graphics.fill(left + CELL_WIDTH - 1 - (5 - i), at + i, left + CELL_WIDTH - 1, at + i + 1, TuningScreen.RED);
                    }
                }
                if (column >= x0 && column <= x1 && row >= y0 && row <= y1) {
                    graphics.renderOutline(left - 1, at - 1, CELL_WIDTH + 1, CELL_HEIGHT + 1, 0xFFFFFFFF);
                }
            }
        }
        if (screen.isRunning() && safe > 0.0) { // where the engine is on it, this moment
            double across = Mth.clamp(screen.liveRpm() / safe * Table.COLUMNS - 1.0, -0.4, Table.COLUMNS - 0.6);
            double down = Mth.clamp(screen.liveLoad(), 0.0, Table.ROWS - 1.0);
            int cx = x + GRID_X + (int) ((across + 0.5) * CELL_WIDTH);
            int cy = y + GRID_Y + (int) ((down + 0.5) * CELL_HEIGHT);
            graphics.renderOutline(cx - 4, cy - 4, 9, 9, 0xFF000000);
            graphics.renderOutline(cx - 3, cy - 3, 7, 7, TuningScreen.GREEN);
        }
        info(graphics, font, x, y + GRID_BOTTOM + 5, x0, y0, x0 == x1 && y0 == y1);
    }

    /** About the cell that's picked; or what's wrong with the whole of it. */
    private void info(GuiGraphics graphics, Font font, int x, int y, int column, int row, boolean one) {
        int steps = table().get(column, row);
        String what = spark ? "spark" : "fuel";
        Component now = Component.translatable("tune.reikocars." + what + ".at", value(column, row, steps), value(column, row, 0));
        graphics.drawString(font, one ? now : Component.translatable("tune.reikocars.several"), x, y, TuningScreen.INK, false);
        CustomPart engine = screen.engine().part();
        if (!screen.edit().engine().equals(com.reiko.cars.custom.Engines.family(engine))) {
            screen.wrap(graphics, screen.edit().engine().isEmpty() ? Component.translatable("tune.reikocars.no_map")
                    : Component.translatable("tune.reikocars.wrong_map", com.reiko.cars.custom.Engines.familyName(screen.edit().engine())), x, y + 12, TuningScreen.PAGE_WIDTH, TuningScreen.AMBER);
        } else if (one && screen.edit().heardAt(Table.cell(column, row))) {
            screen.wrap(graphics, Component.translatable(spark ? "tune.reikocars.spark.heard" : "tune.reikocars.fuel.heard"), x, y + 12, TuningScreen.PAGE_WIDTH, TuningScreen.RED);
        } else if (!reaches(row)) {
            screen.wrap(graphics, Component.translatable("tune.reikocars.no_boost"), x, y + 12, TuningScreen.PAGE_WIDTH, TuningScreen.MUTED);
        } else {
            screen.wrap(graphics, Component.translatable("tune.reikocars." + what + (com.reiko.cars.custom.Engines.isDiesel(engine) ? ".diesel" : ".about")), x, y + 12, TuningScreen.PAGE_WIDTH, TuningScreen.MUTED);
        }
    }

    // ---- picking cells ----

    private static int column(double x) {
        return Mth.clamp((int) Math.floor((x - GRID_X) / CELL_WIDTH), 0, Table.COLUMNS - 1);
    }

    private static int row(double y) {
        return Mth.clamp((int) Math.floor((y - GRID_Y) / CELL_HEIGHT), 0, Table.ROWS - 1);
    }

    private static boolean isOn(double x, double y) {
        return x >= GRID_X && x < GRID_X + CELL_WIDTH * Table.COLUMNS && y >= GRID_Y && y < GRID_BOTTOM;
    }

    @Override
    boolean click(double x, double y) {
        if (x >= 0 && x < GRID_X && y >= GRID_Y && y < GRID_BOTTOM) { // a whole row, by its name
            fromX = 0;
            toX = Table.COLUMNS - 1;
            fromY = toY = row(y);
            return true;
        }
        if (!isOn(x, y)) {
            return false;
        }
        if (!net.minecraft.client.gui.screens.Screen.hasShiftDown()) {
            fromX = column(x);
            fromY = row(y);
        }
        toX = column(x);
        toY = row(y);
        picking = true;
        return true;
    }

    @Override
    void drag(double x, double y) {
        if (picking) {
            toX = column(x);
            toY = row(y);
        }
    }

    @Override
    void release(double x, double y) {
        picking = false;
    }

    @Override
    boolean scroll(double x, double y, int by) {
        if (by != 0 && isOn(x, y)) {
            nudge(by);
            return true;
        }
        return false;
    }

    @Override
    boolean key(int key, boolean shift) {
        int[] way = switch (key) {
            case GLFW.GLFW_KEY_LEFT -> new int[] {-1, 0};
            case GLFW.GLFW_KEY_RIGHT -> new int[] {1, 0};
            case GLFW.GLFW_KEY_UP -> new int[] {0, -1};
            case GLFW.GLFW_KEY_DOWN -> new int[] {0, 1};
            default -> null;
        };
        if (way != null) {
            toX = Mth.clamp(toX + way[0], 0, Table.COLUMNS - 1);
            toY = Mth.clamp(toY + way[1], 0, Table.ROWS - 1);
            if (!shift) {
                fromX = toX;
                fromY = toY;
            }
            return true;
        }
        IntUnaryOperator by = switch (key) {
            case GLFW.GLFW_KEY_EQUAL, GLFW.GLFW_KEY_KP_ADD -> value -> value + 1;
            case GLFW.GLFW_KEY_MINUS, GLFW.GLFW_KEY_KP_SUBTRACT -> value -> value - 1;
            case GLFW.GLFW_KEY_0, GLFW.GLFW_KEY_DELETE -> value -> 0;
            default -> null;
        };
        if (by != null) {
            each((at, value) -> by.applyAsInt(value));
            return true;
        }
        return false;
    }

    @Override
    List<Component> tip(double x, double y) {
        if (picking || !(x >= 0 && x < GRID_X && y >= GRID_Y && y < GRID_BOTTOM)) {
            return List.of();
        }
        String row = "tune.reikocars.row." + ROWS[row(y)];
        return TuningScreen.about(Component.translatable(row), Component.translatable(row + ".about"));
    }
}
