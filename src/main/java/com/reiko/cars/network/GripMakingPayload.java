package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.grips.GripDesign;
import com.reiko.cars.grips.GripWork;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: what's done at a Carving Bench. {@code trace} is what the hand did, two bytes a tick, once it's done. */
public record GripMakingPayload(int action, GripDesign design, boolean signed, byte[] trace) implements CustomPacketPayload {
    /** Starting on something. */
    public static final int START = 0;
    /** It's been cut into: there's no going back. */
    public static final int USED = 1;
    /** It's finished. */
    public static final int DONE = 2;
    /** Leaving off. */
    public static final int STOP = 3;

    public static final Type<GripMakingPayload> TYPE = new Type<>(ReikoCars.id("grip_making"));
    public static final StreamCodec<ByteBuf, GripMakingPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, GripMakingPayload::action,
            GripDesign.STREAM_CODEC, GripMakingPayload::design,
            ByteBufCodecs.BOOL, GripMakingPayload::signed,
            ByteBufCodecs.byteArray(GripWork.LONGEST * 2), GripMakingPayload::trace,
            GripMakingPayload::new);

    public static GripMakingPayload of(int action, GripDesign design) {
        return new GripMakingPayload(action, design, false, new byte[0]);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
