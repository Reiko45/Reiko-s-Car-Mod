package com.reiko.cars.turbo;

/**
 * How fast a turbo's turning from one tick to the next, and so what boost there is: it takes a while to get going, and longer the bigger it is. When the
 * driver lets go of the pedal, what's in the pipes has to go somewhere.
 *
 * <p>(Nothing of the game's in here, so it can be tried out by itself.)
 */
public final class Spool {
    /** What happens when somebody lets off. */
    public enum Sound {
        NONE, FLUTTERS, RECIRCULATES, VENTS, BANGS
    }

    /** How much boost it's worth letting out. */
    private static final double SOMETHING = 2.5;

    private double psi;
    private double wheel;
    private boolean pressed;
    private Sound sound = Sound.NONE;
    private double let;

    /**
     * One tick: the engine's turning at {@code rpm} with the pedal {@code down} so far, 0 to 1; or with it 0, off it. {@code curve} is null with no turbo that's
     * been built by hand, and then there's nothing to do.
     */
    public void tick(TurboCurve curve, double rpm, double down, boolean running) {
        sound = Sound.NONE;
        if (curve == null || curve.most <= 0.0) {
            psi = wheel = 0.0;
            pressed = false;
            return;
        }
        boolean presses = running && down > 0.6;
        double to = !running ? 0.0 : curve.psiAt(rpm) * (presses ? 1.0 : 0.18 * down);
        double seconds = Math.max(0.05, curve.takesAt(rpm));
        if (pressed && !presses && down < 0.3) {
            Plumbing.Valve valve = curve.plumbing.valve();
            let = psi;
            if (psi > SOMETHING) {
                sound = switch (valve) {
                    case NONE -> Sound.FLUTTERS;
                    case RECIRCULATES -> Sound.RECIRCULATES;
                    case VENTS -> Sound.VENTS;
                    case ANTI_LAG -> Sound.BANGS;
                };
            }
            wheel *= valve.keeps;
        }
        pressed = presses || pressed && down >= 0.3;
        // Getting going takes as long as it takes; running down, there's only the bearings to stop it.
        double coasts = curve.plumbing.valve() == Plumbing.Valve.ANTI_LAG && running ? 9.0 : 1.4 + seconds;
        double share = 0.05 / (to > wheel ? seconds * 0.55 : coasts);
        wheel += (to - wheel) * Math.min(1.0, share);
        if (to > wheel) {
            wheel = Math.min(to, wheel + 0.05 / seconds * curve.most * 0.35); // (and it doesn't creep up to it for ever)
        }
        psi = presses ? wheel : Math.max(0.0, Math.min(wheel, psi * 0.45) * (running ? 1.0 : 0.5));
    }

    /** Straight to where it'd be after a while, for a car that's only just come into sight, or one held at its revs. */
    public void settle(TurboCurve curve, double rpm) {
        wheel = psi = curve == null ? 0.0 : curve.psiAt(rpm);
        pressed = true;
    }

    /** The boost there is this tick, in psi. */
    public double psi() {
        return psi;
    }

    /** How fast the wheels are going, as the psi they'd make. */
    public double wheel() {
        return wheel;
    }

    /** What there is to hear from it this tick, for letting go of the pedal; and how much boost it was that had to go somewhere. */
    public Sound sound() {
        return sound;
    }

    public double let() {
        return let;
    }

    /**
     * What an engine makes just now with what boost there is, against what it would once that's had time to come up: {@code extra} is whatever its other
     * parts add.
     */
    public double share(TurboCurve curve, double rpm, double extra) {
        if (curve == null || curve.most <= 0.0) {
            return 1.0;
        }
        double full = curve.psiAt(rpm);
        double worth = curve.worthAt(rpm);
        double now = full <= 0.01 ? 1.0 : Math.min(1.0, psi / full);
        return (1.0 + extra + worth * now) / (1.0 + extra + worth);
    }
}
