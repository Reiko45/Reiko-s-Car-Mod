package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server, from the driver, as it changes: whether the back wheels are locked by the handbrake, and whether the ones it drives are
 * spinning ({@link com.reiko.cars.car.CarEntity#tires}), for everyone else to see and hear.
 */
public record TiresPayload(byte tires) implements CustomPacketPayload {
    public static final Type<TiresPayload> TYPE = new Type<>(ReikoCars.id("tires"));
    public static final StreamCodec<ByteBuf, TiresPayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.BYTE, TiresPayload::tires, TiresPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
