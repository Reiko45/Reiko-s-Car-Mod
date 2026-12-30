package com.reiko.cars.glass;

/**
 * What a car's lamps are up to, at one moment. Everything's in ticks, with as much as there is of the next one.
 *
 * @param on    whether its lights are on
 * @param since how long they've been on, or off
 * @param left  how far into its blink that side's turn signal is, from nothing to 16 (it's lit for the first half), or -1 if it isn't on
 * @param brake how long somebody's been on the brakes, or -1
 * @param flash whether they're all being flashed
 * @param calm  whether nothing's to flicker or blink but turn signals: for whoever'd rather
 */
public record LampState(boolean on, float since, float left, float right, float brake, boolean reverse, boolean flash, boolean calm) {
    /** On, with nothing else going on, and any show they put on starting up long over. */
    public static final LampState ON = new LampState(true, 1.0E5F, -1.0F, -1.0F, -1.0F, false, false, false);
    public static final LampState OFF = new LampState(false, 1.0E5F, -1.0F, -1.0F, -1.0F, false, false, false);

    /** The same with its lights switched on, or off, {@code since} ticks ago. */
    public LampState switched(boolean on, float since) {
        return new LampState(on, since, left, right, brake, reverse, flash, calm);
    }

    public LampState signalling(float left, float right) {
        return new LampState(on, since, left, right, brake, reverse, flash, calm);
    }

    public LampState braking(float brake) {
        return new LampState(on, since, left, right, brake, reverse, flash, calm);
    }

    public LampState reversing(boolean reverse) {
        return new LampState(on, since, left, right, brake, reverse, flash, calm);
    }
}
