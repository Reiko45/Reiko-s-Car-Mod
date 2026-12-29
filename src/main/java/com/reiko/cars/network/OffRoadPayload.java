package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server, from a car's driver: how it's getting on off the road, as their own client works that out, or a switch they've pressed.
 *
 * @param action {@link #STATE}, or the switch
 * @param sunk how far down it is, in blocks
 * @param flags whether it's stuck there, and whether it's on its way up something
 */
public record OffRoadPayload(int action, float sunk, int flags) implements CustomPacketPayload {
    public static final int STATE = 0;
    public static final int LOW_RANGE = 1;
    public static final int LOCK = 2;
    public static final int AIR_OUT = 3;
    public static final int AIR_IN = 4;

    private static final int STUCK = 1;
    private static final int CLIMBING = 2;

    public static final Type<OffRoadPayload> TYPE = new Type<>(ReikoCars.id("off_road"));
    public static final StreamCodec<ByteBuf, OffRoadPayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, OffRoadPayload::action,
            ByteBufCodecs.FLOAT, OffRoadPayload::sunk, ByteBufCodecs.VAR_INT, OffRoadPayload::flags, OffRoadPayload::new);

    public static OffRoadPayload press(int action) {
        return new OffRoadPayload(action, 0.0F, 0);
    }

    public static OffRoadPayload state(double sunk, boolean stuck, boolean climbing) {
        return new OffRoadPayload(STATE, (float) sunk, (stuck ? STUCK : 0) | (climbing ? CLIMBING : 0));
    }

    public boolean stuck() {
        return (flags & STUCK) != 0;
    }

    public boolean climbing() {
        return (flags & CLIMBING) != 0;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
