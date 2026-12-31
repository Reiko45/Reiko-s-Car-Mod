package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.casting.BlockDesign;
import com.reiko.cars.casting.BlockWork;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: what's done at an Engine Foundry. {@code trace} is what the hand did, a byte a tick, once it's done. */
public record CastingPayload(int action, BlockDesign design, boolean signed, byte[] trace) implements CustomPacketPayload {
    /** Lighting the burner. */
    public static final int START = 0;
    /** There's metal in the mold: there's no going back. */
    public static final int USED = 1;
    /** It's finished. */
    public static final int DONE = 2;
    /** Leaving off. */
    public static final int STOP = 3;

    public static final Type<CastingPayload> TYPE = new Type<>(ReikoCars.id("casting"));
    public static final StreamCodec<ByteBuf, CastingPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CastingPayload::action,
            BlockDesign.STREAM_CODEC, CastingPayload::design,
            ByteBufCodecs.BOOL, CastingPayload::signed,
            ByteBufCodecs.byteArray(BlockWork.LONGEST), CastingPayload::trace,
            CastingPayload::new);

    public static CastingPayload of(int action, BlockDesign design) {
        return new CastingPayload(action, design, false, new byte[0]);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
