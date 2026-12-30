package com.reiko.cars.assist;

/** What's being done with a car's pedals and its wheel this tick: by whoever's driving, and then by whatever's helping them. */
public final class Pedals {
    public boolean gas;
    public boolean back;
    public boolean left;
    public boolean right;
    public boolean brake;

    public Pedals(boolean gas, boolean back, boolean left, boolean right, boolean brake) {
        this.gas = gas;
        this.back = back;
        this.left = left;
        this.right = right;
        this.brake = brake;
    }

    /** Whether anybody's touching anything. */
    public boolean any() {
        return gas || back || left || right || brake;
    }

    public void letGo() {
        gas = back = left = right = brake = false;
    }
}
