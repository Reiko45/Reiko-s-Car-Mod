package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: the player does up their seat belt, or undoes it. */
public record BeltPayload(boolean on) implements CustomPacketPayload {
    public static final Type<BeltPayload> TYPE = new Type<>(ReikoCars.id("belt"));
    public static final StreamCodec<ByteBuf, BeltPayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, BeltPayload::on, BeltPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
