package com.reiko.cars.radio;

import com.reiko.cars.car.CarEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

/**
 * A car radio's settings, packed into one int synced with the car: whether it's on, what it plays (one of the
 * {@link RadioStation}s, or the disc in its slot), its volume, 0 to 10, and how much of it goes to a subwoofer, if there
 * is one ({@link com.reiko.cars.custom.SoundSystem}). It plays while someone's in the car; its riders hear it at full
 * volume, and anyone nearby faintly (less faintly from an open-top car or a bike).
 */
public final class CarRadio {
    /** What the radio plays when it's set to the disc slot. */
    public static final int DISC = RadioStation.values().length;
    public static final int MAX_VOLUME = 10;
    /** How high the bass is turned until somebody turns it: an old car's radio, saved before there was any, has that too. */
    public static final int USUAL_BASS = 6;
    /** The pause between one play of a disc and the next, in ticks, as a jukebox leaves before the next record. */
    public static final int DISC_PAUSE_TICKS = 60;
    /** A new car's radio: off, on the first station, at volume 6. */
    public static final int DEFAULT = pack(false, 0, 6);

    // The radio screen's buttons
    public static final int BUTTON_POWER = 0;
    /** Buttons 1 to 3 pick a station; 4 the disc. */
    public static final int BUTTON_SOURCE = 1;
    public static final int BUTTON_QUIETER = 5;
    public static final int BUTTON_LOUDER = 6;
    public static final int BUTTON_LESS_BASS = 7;
    public static final int BUTTON_MORE_BASS = 8;
    /** Opens the trunk, and shows it all off (see {@link com.reiko.cars.custom.CustomCar#setShowing}); it's {@link RadioMenu} that sees to it. */
    public static final int BUTTON_SHOW = 9;

    private CarRadio() {
    }

    public static int pack(boolean on, int source, int volume) {
        return pack(on, source, volume, USUAL_BASS);
    }

    public static int pack(boolean on, int source, int volume, int bass) {
        // (The bass is kept as how far it is from the usual, going round, so 0 is that.)
        int turned = Math.floorMod(Math.max(0, Math.min(MAX_VOLUME, bass)) - USUAL_BASS, MAX_VOLUME + 1);
        return (on ? 0x100 : 0) | ((source & 0xF) << 4) | (Math.max(0, Math.min(MAX_VOLUME, volume)) & 0xF) | turned << 9;
    }

    public static boolean on(int state) {
        return (state & 0x100) != 0;
    }

    /** A station's index, or {@link #DISC}. */
    public static int source(int state) {
        int source = (state >> 4) & 0xF;
        return source > DISC ? 0 : source;
    }

    public static int volume(int state) {
        return Math.min(MAX_VOLUME, state & 0xF);
    }

    /** How high the bass is turned, 0 to {@link #MAX_VOLUME}. */
    public static int bass(int state) {
        return (((state >> 9) & 0xF) + USUAL_BASS) % (MAX_VOLUME + 1);
    }

    /** One of the radio screen's buttons. Returns whether it did anything. */
    public static boolean press(CarEntity car, int button) {
        int state = car.radioState();
        boolean on = on(state);
        int source = source(state);
        int volume = volume(state);
        int bass = bass(state);
        if (button == BUTTON_POWER) {
            on = !on;
        } else if (button >= BUTTON_SOURCE && button <= BUTTON_SOURCE + DISC) {
            source = button - BUTTON_SOURCE;
            on = true; // picking a station turns it on
        } else if (button == BUTTON_QUIETER) {
            volume = Math.max(0, volume - 1);
        } else if (button == BUTTON_LOUDER) {
            volume = Math.min(MAX_VOLUME, volume + 1);
        } else if (button == BUTTON_LESS_BASS) {
            bass = Math.max(0, bass - 1);
        } else if (button == BUTTON_MORE_BASS) {
            bass = Math.min(MAX_VOLUME, bass + 1);
        } else {
            return false;
        }
        int before = state;
        car.setRadioState(pack(on, source, volume, bass));
        if (on && (!on(before) || source(before) != source)) {
            car.restartRadio(); // switched on, or onto the disc: it starts from the top
        }
        return true;
    }

    /**
     * How far into its disc a radio is, in ticks, {@code now} (game time), playing a disc {@code lengthTicks} long over
     * and over from {@code start} with a pause between plays; -1 during a pause.
     */
    public static long discPosition(long start, long now, int lengthTicks) {
        if (lengthTicks <= 0) {
            return -1;
        }
        long into = Math.floorMod(now - start, (long) lengthTicks + DISC_PAUSE_TICKS);
        return into < lengthTicks ? into : -1;
    }

    /** Which play of the disc it's on at {@code now}, counting from 0 at {@code start}. */
    public static long discRound(long start, long now, int lengthTicks) {
        return Math.floorDiv(now - start, (long) Math.max(1, lengthTicks) + DISC_PAUSE_TICKS);
    }

    /** Whether {@code stack} can go in a car radio's disc slot: a music disc, or anything else a jukebox plays. */
    public static boolean playable(ItemStack stack) {
        return stack.has(DataComponents.JUKEBOX_PLAYABLE);
    }
}
