package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.wheels.Forming;
import com.reiko.cars.wheels.WheelDesign;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: something done at the Wheel Foundry or Tire Press whose screen is open. */
public record WheelMakingPayload(int action, WheelDesign design, int count, boolean signed, byte[] trace) implements CustomPacketPayload {
    /** Starts on {@code count} of {@code design}: what they take comes out of the player's inventory. */
    public static final int START = 0;
    /** There's no getting that back from here on. */
    public static final int USED = 1;
    /** They're done: {@code trace} is what was done, step by step (see {@link Forming}). */
    public static final int DONE = 2;
    /** Leaves off, with nothing used yet. */
    public static final int STOP = 3;

    public static final Type<WheelMakingPayload> TYPE = new Type<>(ReikoCars.id("wheel_making"));
    public static final StreamCodec<ByteBuf, WheelMakingPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, WheelMakingPayload::action,
            WheelDesign.STREAM_CODEC, WheelMakingPayload::design,
            ByteBufCodecs.VAR_INT, WheelMakingPayload::count,
            ByteBufCodecs.BOOL, WheelMakingPayload::signed,
            ByteBufCodecs.byteArray(Forming.LONGEST), WheelMakingPayload::trace,
            WheelMakingPayload::new);

    public static WheelMakingPayload of(int action, WheelDesign design) {
        return new WheelMakingPayload(action, design, 0, false, new byte[0]);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
