package com.reiko.cars.bikeparts;

/** What a fairing's screen is, if it has one: what color it is, and how much of what's behind it that hides. */
public enum Screen {
    NONE(0, 0), CLEAR(0xCFE2EE, 76), SMOKE(0x3A4148, 132), DARK(0x111317, 214), AMBER(0xE8A020, 128), BLUE(0x2F6FD0, 128), GREEN(0x3FA65A, 122), RED(0xC22F33, 128);

    public final int color;
    public final int dense;

    Screen(int color, int dense) {
        this.color = color;
        this.dense = dense;
    }

    public boolean isThere() {
        return this != NONE;
    }
}
