package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.springs.SpringDesign;
import com.reiko.cars.springs.SpringWork;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: what's done at a Spring Bench. It's {@code whole} for a pair that's being made, and not for the one in the player's hand, that's only being hardened again;
 * {@code trace} is what the hand did, a byte a tick, once it's done.
 */
public record SpringMakingPayload(int action, SpringDesign design, boolean whole, boolean signed, byte[] trace) implements CustomPacketPayload {
    /** Starting on something. */
    public static final int START = 0;
    /** Something's been bent, or poured: there's no going back. */
    public static final int USED = 1;
    /** It's finished. */
    public static final int DONE = 2;
    /** Leaving off. */
    public static final int STOP = 3;

    public static final Type<SpringMakingPayload> TYPE = new Type<>(ReikoCars.id("spring_making"));
    public static final StreamCodec<ByteBuf, SpringMakingPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SpringMakingPayload::action,
            SpringDesign.STREAM_CODEC, SpringMakingPayload::design,
            ByteBufCodecs.BOOL, SpringMakingPayload::whole,
            ByteBufCodecs.BOOL, SpringMakingPayload::signed,
            ByteBufCodecs.byteArray(SpringWork.LONGEST), SpringMakingPayload::trace,
            SpringMakingPayload::new);

    public static SpringMakingPayload of(int action, SpringDesign design) {
        return new SpringMakingPayload(action, design, true, false, new byte[0]);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
