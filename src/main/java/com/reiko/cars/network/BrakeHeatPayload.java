package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server, from whoever's at the wheel: how hot their car's brakes are, a byte for each (see {@link com.reiko.cars.brakes.CarBrakes#pack}); or, if {@code sets}, where they've set its balance to. */
public record BrakeHeatPayload(boolean sets, int value) implements CustomPacketPayload {
    public static final Type<BrakeHeatPayload> TYPE = new Type<>(ReikoCars.id("brake_heat"));
    public static final StreamCodec<ByteBuf, BrakeHeatPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, BrakeHeatPayload::sets,
            ByteBufCodecs.INT, BrakeHeatPayload::value,
            BrakeHeatPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
