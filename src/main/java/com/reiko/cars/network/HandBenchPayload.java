package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.electric.hand.HandDesign;
import com.reiko.cars.electric.hand.HandWork;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: what's done at a Winding Bench or a Cell Bench. {@code trace} is what the hand did, a byte a tick, once it's done. */
public record HandBenchPayload(int action, HandDesign design, int count, boolean signed, byte[] trace) implements CustomPacketPayload {
    /** Getting out what it takes. */
    public static final int START = 0;
    /** Some of that's been used: there's no going back. */
    public static final int USED = 1;
    /** It's finished. */
    public static final int DONE = 2;
    /** Leaving off. */
    public static final int STOP = 3;

    public static final Type<HandBenchPayload> TYPE = new Type<>(ReikoCars.id("hand_bench"));
    public static final StreamCodec<ByteBuf, HandBenchPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, HandBenchPayload::action,
            HandDesign.STREAM_CODEC, HandBenchPayload::design,
            ByteBufCodecs.VAR_INT, HandBenchPayload::count,
            ByteBufCodecs.BOOL, HandBenchPayload::signed,
            ByteBufCodecs.byteArray(HandWork.LONGEST), HandBenchPayload::trace,
            HandBenchPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
