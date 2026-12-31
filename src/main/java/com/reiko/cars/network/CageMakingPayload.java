package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.cage.CageDesign;
import com.reiko.cars.cage.CageWork;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: what's done at a Cage Bench. {@code trace} is what the hand did, a byte a tick, once it's done. */
public record CageMakingPayload(int action, CageDesign design, boolean signed, byte[] trace) implements CustomPacketPayload {
    /** Starting on something. */
    public static final int START = 0;
    /** Something's been done to it: there's no going back. */
    public static final int USED = 1;
    /** It's finished. */
    public static final int DONE = 2;
    /** Leaving off. */
    public static final int STOP = 3;

    public static final Type<CageMakingPayload> TYPE = new Type<>(ReikoCars.id("cage_making"));
    public static final StreamCodec<ByteBuf, CageMakingPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CageMakingPayload::action,
            CageDesign.STREAM_CODEC, CageMakingPayload::design,
            ByteBufCodecs.BOOL, CageMakingPayload::signed,
            ByteBufCodecs.byteArray(CageWork.LONGEST), CageMakingPayload::trace,
            CageMakingPayload::new);

    public static CageMakingPayload of(int action, CageDesign design) {
        return new CageMakingPayload(action, design, false, new byte[0]);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
