package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: somebody clicks the shocks round, at one end of whatever's entity {@code car}: which knob, and where to ({@link com.reiko.cars.springs.Clicks}). */
public record ClicksPayload(int car, boolean front, int knob, int to) implements CustomPacketPayload {
    public static final Type<ClicksPayload> TYPE = new Type<>(ReikoCars.id("clicks"));
    public static final StreamCodec<ByteBuf, ClicksPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ClicksPayload::car,
            ByteBufCodecs.BOOL, ClicksPayload::front,
            ByteBufCodecs.VAR_INT, ClicksPayload::knob,
            ByteBufCodecs.VAR_INT, ClicksPayload::to,
            ClicksPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
