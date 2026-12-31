package com.reiko.cars.dashboard;

import com.reiko.cars.network.CarActionPayload;
import com.reiko.cars.wiring.Source;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/** What a switch on a dashboard of somebody's own does: works a circuit of the car's fuse box, or the same as one of the driver's keys. */
public enum Job {
    /** Nothing, but it clicks. */
    SPARE(-1, false),
    /** One of the switches in the fuse box's list, the same as on a switch panel. */
    WIRE_1(-1, false), WIRE_2(-1, false), WIRE_3(-1, false), WIRE_4(-1, false), WIRE_5(-1, false), WIRE_6(-1, false), WIRE_7(-1, false), WIRE_8(-1, false), WIRE_9(-1, false), WIRE_10(-1, false),
    HORN(CarActionPayload.HORN, true), HAZARDS(CarActionPayload.HAZARDS, true), LEFT(CarActionPayload.SIGNAL_LEFT, true), RIGHT(CarActionPayload.SIGNAL_RIGHT, true),
    WIPERS(-1, true), WASHERS(-1, true), CLIMATE(-1, true), RADIO(CarActionPayload.RADIO, false),
    POP_UPS(CarActionPayload.LIGHTS, true), DOOR(CarActionPayload.DOOR, false), TOP(CarActionPayload.TOP, true), WING(CarActionPayload.WING, true), SIREN(CarActionPayload.SIREN, true),
    VALVE(CarActionPayload.VALVE, true), WINCH(CarActionPayload.WINCH, true), CRUISE(-1, true), HITCH(CarActionPayload.HITCH, true), LOCK(CarActionPayload.TOGGLE_LOCK, true),
    DRIVE_MODE(CarActionPayload.DRIVE_MODE, true), JET(CarActionPayload.JET, true);

    private static final int WIRED = WIRE_1.ordinal();

    /** The {@link CarActionPayload} its key sends, or -1 for one that doesn't go by one. */
    public final int action;
    /** Whether it's only the driver's to work. */
    public final boolean drivers;

    Job(int action, boolean drivers) {
        this.action = action;
        this.drivers = drivers;
    }

    /** Which of the switches in the fuse box's list it is, from 0, or -1. */
    public int wire() {
        int at = ordinal() - WIRED;
        return at >= 0 && at < Source.SWITCHES ? at : -1;
    }

    public static Job wired(int index) {
        return values()[WIRED + index];
    }

    /** The name of its picture (see {@link DashIcons}), or for a wired one, its number. */
    public String icon() {
        return wire() >= 0 ? Integer.toString((wire() + 1) % 10) : "job_" + name().toLowerCase(Locale.ROOT);
    }

    public Component displayName() {
        return wire() >= 0 ? Component.translatable("dashboard.reikocars.job.wired", wire() + 1) : Component.translatable("dashboard.reikocars.job." + name().toLowerCase(Locale.ROOT));
    }

    static Job of(int what) {
        return values()[Math.floorMod(what, values().length)];
    }
}
