package com.reiko.cars.wrap;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/**
 * One of the five flat pictures a wrap's made of, each of the car as it's seen from straight that way. Its pixels are stretched to
 * however long, wide and high the car is, so a wrap fits any of them.
 *
 * <p>The sides have the nose at the left end on the car's left, and at the right end on its right. From above the nose is on the left,
 * and the car's right side is at the top.
 */
public enum View {
    LEFT(128, 64), RIGHT(128, 64), TOP(128, 64), FRONT(64, 64), BACK(64, 64);

    public static final View[] ALL = values();
    /** How many pixels there are on all of them. */
    public static final int PIXELS = 3 * 128 * 64 + 2 * 64 * 64;

    static {
        int start = 0;
        for (View view : ALL) {
            view.start = start;
            start += view.width * view.height;
        }
    }

    public final int width;
    public final int height;
    /** Where its pixels start among all of a wrap's: row by row from the top. */
    private int start;

    View(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public int start() {
        return start;
    }

    public boolean has(int x, int y) {
        return x >= 0 && y >= 0 && x < width && y < height;
    }

    /** Which of a wrap's pixels (x, y) is. */
    public int index(int x, int y) {
        return start + y * width + x;
    }

    /** Which picture pixel {@code index} is on. */
    public static View of(int index) {
        View on = LEFT;
        for (View view : ALL) {
            on = index >= view.start ? view : on;
        }
        return on;
    }

    /** The picture with the same place on the car's other side. */
    public View other() {
        return this == LEFT ? RIGHT : this == RIGHT ? LEFT : this;
    }

    /** Where (x, y) is on the car's other side, on {@link #other}: across, and down. */
    public int otherX(int x) {
        return this == TOP ? x : width - 1 - x;
    }

    public int otherY(int y) {
        return this == TOP ? height - 1 - y : y;
    }

    public Component title() {
        return Component.translatable("gui.reikocars.wrap.view." + name().toLowerCase(Locale.ROOT));
    }
}
