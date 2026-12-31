package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.speaker.BoxDesign;
import com.reiko.cars.speaker.BoxWork;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: what's done at a Speaker Bench. {@code trace} is what the hand did, three bytes a tick, once it's done. */
public record BoxMakingPayload(int action, BoxDesign design, boolean signed, byte[] trace) implements CustomPacketPayload {
    /** Starting on something. */
    public static final int START = 0;
    /** A hole's been sawn in it: there's no going back. */
    public static final int USED = 1;
    /** It's finished. */
    public static final int DONE = 2;
    /** Leaving off. */
    public static final int STOP = 3;

    public static final Type<BoxMakingPayload> TYPE = new Type<>(ReikoCars.id("box_making"));
    public static final StreamCodec<ByteBuf, BoxMakingPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, BoxMakingPayload::action,
            BoxDesign.STREAM_CODEC, BoxMakingPayload::design,
            ByteBufCodecs.BOOL, BoxMakingPayload::signed,
            ByteBufCodecs.byteArray(BoxWork.LONGEST * BoxWork.BYTES), BoxMakingPayload::trace,
            BoxMakingPayload::new);

    public static BoxMakingPayload of(int action, BoxDesign design) {
        return new BoxMakingPayload(action, design, false, new byte[0]);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
