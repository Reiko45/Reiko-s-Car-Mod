package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: somebody screws other jets into the carburetors of the car that's entity {@code car} ({@link com.reiko.cars.fuel.Jets#setting}). */
public record JetKitPayload(int car, int jets) implements CustomPacketPayload {
    public static final Type<JetKitPayload> TYPE = new Type<>(ReikoCars.id("jet_kit"));
    public static final StreamCodec<ByteBuf, JetKitPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, JetKitPayload::car,
            ByteBufCodecs.VAR_INT, JetKitPayload::jets,
            JetKitPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
