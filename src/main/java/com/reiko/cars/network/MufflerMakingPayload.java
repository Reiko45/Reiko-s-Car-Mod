package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.mufflers.MufflerDesign;
import com.reiko.cars.mufflers.MufflerWork;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: what's done at a Muffler Bench. {@code trace} is what the hand did, a byte a tick, once it's done. */
public record MufflerMakingPayload(int action, MufflerDesign design, boolean signed, byte[] trace) implements CustomPacketPayload {
    /** Starting on something. */
    public static final int START = 0;
    /** There's a hole in the pipe: there's no going back. */
    public static final int USED = 1;
    /** It's finished. */
    public static final int DONE = 2;
    /** Leaving off. */
    public static final int STOP = 3;

    public static final Type<MufflerMakingPayload> TYPE = new Type<>(ReikoCars.id("muffler_making"));
    public static final StreamCodec<ByteBuf, MufflerMakingPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, MufflerMakingPayload::action,
            MufflerDesign.STREAM_CODEC, MufflerMakingPayload::design,
            ByteBufCodecs.BOOL, MufflerMakingPayload::signed,
            ByteBufCodecs.byteArray(MufflerWork.LONGEST), MufflerMakingPayload::trace,
            MufflerMakingPayload::new);

    public static MufflerMakingPayload of(int action, MufflerDesign design) {
        return new MufflerMakingPayload(action, design, false, new byte[0]);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
