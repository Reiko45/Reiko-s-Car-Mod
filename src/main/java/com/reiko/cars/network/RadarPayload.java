package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.emergency.Radar.Reading;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: what the radar of the car whose id is {@code car} sees ahead of it and behind, for whoever's sitting up front in it. */
public record RadarPayload(int car, Reading ahead, Reading behind) implements CustomPacketPayload {
    public static final Type<RadarPayload> TYPE = new Type<>(ReikoCars.id("radar"));
    private static final StreamCodec<ByteBuf, Reading> READING = StreamCodec.composite(
            ByteBufCodecs.INT, Reading::car,
            ByteBufCodecs.FLOAT, Reading::speed,
            ByteBufCodecs.FLOAT, Reading::away,
            ByteBufCodecs.STRING_UTF8, Reading::plate,
            ByteBufCodecs.STRING_UTF8, Reading::owner,
            ByteBufCodecs.VAR_INT, Reading::wrong,
            Reading::new);
    public static final StreamCodec<ByteBuf, RadarPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, RadarPayload::car, READING, RadarPayload::ahead, READING, RadarPayload::behind, RadarPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
