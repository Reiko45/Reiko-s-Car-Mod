package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server to client: car {@code car} has crashed, so whoever's in it is thrown about.
 *
 * @param impact how hard, in blocks per tick
 * @param angle on which side, as {@link com.reiko.cars.car.CarEntity#crash(double, double)} has it
 */
public record CrashPayload(int car, float impact, float angle) implements CustomPacketPayload {
    public static final Type<CrashPayload> TYPE = new Type<>(ReikoCars.id("crash"));
    public static final StreamCodec<ByteBuf, CrashPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CrashPayload::car,
            ByteBufCodecs.FLOAT, CrashPayload::impact,
            ByteBufCodecs.FLOAT, CrashPayload::angle,
            CrashPayload::new);

    /** What a client does about it: set by the client's side of the mod. */
    public static Consumer<CrashPayload> felt = payload -> {
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
