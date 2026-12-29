package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.wiring.Wiring;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: a hand on one of a custom car's switches, or on its wiring. {@code index} is which switch, or which circuit;
 * {@code value} and {@code text} are what it's to be, for those that say so.
 */
public record WiringPayload(int carId, int action, int index, int value, String text) implements CustomPacketPayload {
    /** A switch goes over, or one that springs back is held down, and let go. */
    public static final int PRESS = 0;
    public static final int RELEASE = 1;
    /** From the driver: what they're doing (see {@link com.reiko.cars.wiring.CarWiring#BRAKE}), in {@code index}. */
    public static final int PEDALS = 2;
    /** On the wiring screen: joins circuit {@code index} to what turns it on, or to something it works; or if it was already, cuts that off. */
    public static final int SOURCE = 10;
    public static final int DEVICE = 11;
    /** Puts a fuse of {@code value} amps in, or takes it out for 0. */
    public static final int FUSE = 12;
    /** Resets a breaker. */
    public static final int RESET = 13;
    /** Heavy wire for thin, or the other way; what color; and whether it blinks. */
    public static final int HEAVY = 14;
    public static final int COLOR = 15;
    public static final int FLASH = 16;
    /** Pulls all of a circuit's wires out. */
    public static final int CLEAR = 17;
    /** Wires everything up by itself. */
    public static final int AUTO = 18;
    /** What's written by switch {@code index}, and whether that springs back. */
    public static final int NAME = 19;
    public static final int SPRING = 20;

    public static final Type<WiringPayload> TYPE = new Type<>(ReikoCars.id("wiring"));
    public static final StreamCodec<ByteBuf, WiringPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, WiringPayload::carId,
            ByteBufCodecs.VAR_INT, WiringPayload::action,
            ByteBufCodecs.VAR_INT, WiringPayload::index,
            ByteBufCodecs.VAR_INT, WiringPayload::value,
            ByteBufCodecs.stringUtf8(Wiring.NAME_LENGTH * 4), WiringPayload::text,
            WiringPayload::new);

    public WiringPayload(int carId, int action, int index) {
        this(carId, action, index, 0, "");
    }

    public WiringPayload(int carId, int action, int index, int value) {
        this(carId, action, index, value, "");
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
