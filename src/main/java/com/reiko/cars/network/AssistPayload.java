package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server, from whoever's at the wheel: what a car's assists have done by themselves. They work on its driver's client, so the server only hears. */
public record AssistPayload(int event, float amount) implements CustomPacketPayload {
    /** Gone {@code amount} blocks in all without the pedals being touched; of that, so many behind another car; and without the wheel being touched. */
    public static final int CRUISED = 0;
    public static final int FOLLOWED = 1;
    public static final int KEPT_LANE = 2;
    public static final int CHANGED_LANES = 3;
    /** Parked itself: {@code amount} is an ordinal of {@link com.reiko.cars.assist.Space.Kind}. */
    public static final int PARKED = 4;

    public static final Type<AssistPayload> TYPE = new Type<>(ReikoCars.id("assist"));
    public static final StreamCodec<ByteBuf, AssistPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, AssistPayload::event,
            ByteBufCodecs.FLOAT, AssistPayload::amount,
            AssistPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
