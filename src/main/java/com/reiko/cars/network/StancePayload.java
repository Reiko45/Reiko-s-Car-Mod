package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server, from the driver of a car on air suspension or hydraulics: how it's to sit ({@link com.reiko.cars.custom.Stance#pack}),
 * and whether to throw it in the air.
 *
 * @param hop 0 for no hop; or which ends or side of it in the low byte, and above that how hard, in sixteenths of a pixel a tick
 */
public record StancePayload(int stance, int hop) implements CustomPacketPayload {
    public static final Type<StancePayload> TYPE = new Type<>(ReikoCars.id("stance"));
    public static final StreamCodec<ByteBuf, StancePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, StancePayload::stance,
            ByteBufCodecs.VAR_INT, StancePayload::hop,
            StancePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
