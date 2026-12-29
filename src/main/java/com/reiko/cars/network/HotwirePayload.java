package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.security.Hotwiring;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server to client: how it's going under a car's dash. There are {@code wires} hanging out of it, and {@code result} (an ordinal of
 * {@link Hotwiring.Result}) is what wires {@code a} and {@code b} did, or feeling around in place {@code a}. Which wire is which, it doesn't say.
 */
public record HotwirePayload(int carId, int wires, int flags, int result, int a, int b) implements CustomPacketPayload {
    /** The ignition's twisted to the battery; the chip's out of the way; the hidden switch is found; the wires were out before; they have the key; and there's no immobilizer. */
    public static final int LIVE = 1;
    public static final int BYPASSED = 2;
    public static final int FOUND = 4;
    public static final int WIRES_OUT = 8;
    public static final int HAS_KEY = 16;
    public static final int PLAIN = 32;

    public static final Type<HotwirePayload> TYPE = new Type<>(ReikoCars.id("hotwire"));
    public static final StreamCodec<ByteBuf, HotwirePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, HotwirePayload::carId,
            ByteBufCodecs.VAR_INT, HotwirePayload::wires,
            ByteBufCodecs.VAR_INT, HotwirePayload::flags,
            ByteBufCodecs.VAR_INT, HotwirePayload::result,
            ByteBufCodecs.VAR_INT, HotwirePayload::a,
            ByteBufCodecs.VAR_INT, HotwirePayload::b,
            HotwirePayload::new);

    /** There's nothing more to do there. */
    public static HotwirePayload over(int car) {
        return new HotwirePayload(car, 0, 0, Hotwiring.Result.OVER.ordinal(), -1, -1);
    }

    public Hotwiring.Result what() {
        return Hotwiring.Result.ALL[Math.floorMod(result, Hotwiring.Result.ALL.length)];
    }

    public boolean is(int flag) {
        return (flags & flag) != 0;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
