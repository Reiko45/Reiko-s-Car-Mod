package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server, from a car's driver: one of the switches for the weather. */
public record ClimatePayload(int action) implements CustomPacketPayload {
    public static final int WIPERS = 0;
    /** The washers: sent every few ticks for as long as they're held on. */
    public static final int SQUIRT = 1;
    public static final int CLIMATE = 2;

    public static final Type<ClimatePayload> TYPE = new Type<>(ReikoCars.id("climate"));
    public static final StreamCodec<ByteBuf, ClimatePayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, ClimatePayload::action, ClimatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
