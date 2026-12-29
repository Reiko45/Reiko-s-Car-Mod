package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.interior.Upholstery;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: sew {@code rolls} rolls of {@code cover} at the Sewing Machine whose screen is open. */
public record SewPayload(Upholstery cover, int rolls) implements CustomPacketPayload {
    public static final Type<SewPayload> TYPE = new Type<>(ReikoCars.id("sew"));
    public static final StreamCodec<ByteBuf, SewPayload> STREAM_CODEC = StreamCodec.composite(
            Upholstery.STREAM_CODEC, SewPayload::cover,
            ByteBufCodecs.VAR_INT, SewPayload::rolls,
            SewPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
