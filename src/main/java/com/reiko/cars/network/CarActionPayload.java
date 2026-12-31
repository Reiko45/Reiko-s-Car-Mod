package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: a key pressed while in a car. */
public record CarActionPayload(int action) implements CustomPacketPayload {
    public static final int HORN = 0;
    public static final int TOGGLE_LOCK = 1;
    /** Hitch or unhitch a trailer, or drive on or off a car hauler. */
    public static final int HITCH = 2;
    /** A police car's or ambulance's lights and siren, or a custom truck's light bar, on or off. */
    public static final int SIREN = 3;
    /** The turn signals, left or right, and the hazards: on, or off if they already were. */
    public static final int SIGNAL_LEFT = 4;
    public static final int SIGNAL_RIGHT = 5;
    public static final int HAZARDS = 6;
    /** Open the radio. */
    public static final int RADIO = 7;
    /** A custom car's nitrous, for as long as its key's held. */
    public static final int NITROUS_ON = 8;
    public static final int NITROUS_OFF = 9;
    /** A custom motorcycle's front wheel came well off the ground. */
    public static final int WHEELIE = 10;
    /** Start or stop a custom truck's winch. */
    public static final int WINCH = 11;
    /** Light a custom car's jet, or put it out; and its throttle, open or shut. */
    public static final int JET = 12;
    public static final int JET_OPEN = 13;
    public static final int JET_SHUT = 14;
    /** Blipping the throttle of a custom car that's standing still, for as long as its key's held; and the valve in its exhaust. */
    public static final int REV_ON = 20;
    public static final int REV_OFF = 21;
    public static final int VALVE = 22;
    /** In a custom car: the door by their seat; and from its driver, its top, its headlights (or a wink with one of them) and its wing. */
    public static final int DOOR = 30;
    public static final int TOP = 31;
    public static final int LIGHTS = 32;
    public static final int WINK = 33;
    public static final int WING = 34;
    /** An active wing stands on end while the driver's braking hard, and lies back down. */
    public static final int FLAP_UP = 35;
    public static final int FLAP_DOWN = 36;
    /** The siren key of a custom car that has one, held down (rather than pressed and let go, which is {@link #SIREN}), and let go of. */
    public static final int SIREN_HOLD = 40;
    public static final int SIREN_LET_GO = 41;
    /** The driver of one that's partly electric puts their foot down, or takes it off: what its engine and its motors do goes by that. */
    public static final int GAS_ON = 45;
    public static final int GAS_OFF = 46;
    /** What it's to run on; and how hard its motors brake it. */
    public static final int DRIVE_MODE = 47;
    public static final int REGEN_MORE = 48;
    public static final int REGEN_LESS = 49;
    /** At the wheel of a tractor or a combine: lets go of the tool behind it; moves what's in front, tips a loader's bucket out, moves a mowing deck; unloads; and steers itself. */
    public static final int LET_GO = 60;
    public static final int FRONT_TOOL = 61;
    public static final int TIP_OUT = 62;
    public static final int DECK = 63;
    public static final int UNLOAD = 64;
    public static final int GUIDE = 65;

    /** What all of its wheels do when it's steered: the next way there is. And its lift axles, up or down. */
    public static final int STEER_MODE = 70;
    public static final int LIFT_AXLES = 71;
    /** A custom car's nitrous key, held with no foot on the gas: to blow the lines clear, on one that can. */
    public static final int NITROUS_PURGE = 74;

    public static final Type<CarActionPayload> TYPE = new Type<>(ReikoCars.id("car_action"));
    public static final StreamCodec<ByteBuf, CarActionPayload> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(CarActionPayload::new, CarActionPayload::action);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
