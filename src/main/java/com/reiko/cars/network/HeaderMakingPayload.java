package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.headers.HeaderDesign;
import com.reiko.cars.headers.HeaderWork;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: what's done at a Header Bench. {@code trace} is what the hand did, a byte a tick, once it's done. */
public record HeaderMakingPayload(int action, HeaderDesign design, boolean signed, byte[] trace) implements CustomPacketPayload {
    /** Starting on something. */
    public static final int START = 0;
    /** The pipe's been bent: there's no going back. */
    public static final int USED = 1;
    /** It's finished. */
    public static final int DONE = 2;
    /** Leaving off. */
    public static final int STOP = 3;

    public static final Type<HeaderMakingPayload> TYPE = new Type<>(ReikoCars.id("header_making"));
    public static final StreamCodec<ByteBuf, HeaderMakingPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, HeaderMakingPayload::action,
            HeaderDesign.STREAM_CODEC, HeaderMakingPayload::design,
            ByteBufCodecs.BOOL, HeaderMakingPayload::signed,
            ByteBufCodecs.byteArray(HeaderWork.LONGEST), HeaderMakingPayload::trace,
            HeaderMakingPayload::new);

    public static HeaderMakingPayload of(int action, HeaderDesign design) {
        return new HeaderMakingPayload(action, design, false, new byte[0]);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
