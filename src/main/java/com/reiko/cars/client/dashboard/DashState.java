package com.reiko.cars.client.dashboard;

import com.reiko.cars.dashboard.Reading;
import com.reiko.cars.dashboard.Warning;

/** What there is to show on a dashboard of somebody's own just now: what a car's doing, or what's made up to show one off. */
public interface DashState {
    /** Whether it's switched on: only then does anything light up. */
    boolean isOn();

    /** How fast it's going and the most it goes, in what the player reads speeds in, and what that's called on a dial. */
    double speed();

    double topSpeed();

    String unit();

    /** How fast its engine's turning, in thousands a minute, and as fast as it ought to. */
    double revs();

    double redline();

    /** Any other: from 0, at one end of its dial, to 1 at the other; or for a clock and a compass, how far round. */
    double share(Reading reading);

    /** In letters and figures. */
    String says(Reading reading);

    boolean warns(Warning warning);

    /** How far over thing {@code index} is, 0 to 1: a switch that's on, a vent that's shut, a glovebox that's open. */
    float over(int index);

    /** Whether the light in thing {@code index}, a switch, is on. */
    boolean isLit(int index);

    /** What's coming out of its vents, more or less of it: over 0 it's warm, under it's cold. */
    float blows();

    /** In seconds, for whatever keeps moving. */
    double time();

    /** Whether there's to be a picture drawn on its screen here, because nobody else draws one. */
    boolean paintsScreen();
}
