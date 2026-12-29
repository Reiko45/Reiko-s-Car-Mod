package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: a body hammer that was held back comes down on a car.
 *
 * @param spot  where, of {@link com.reiko.cars.bodyshop.PanelWork}'s spots
 * @param power how far back it was swung, 0 to 1
 */
public record BodyHammerPayload(int car, int spot, float power) implements CustomPacketPayload {
    public static final Type<BodyHammerPayload> TYPE = new Type<>(ReikoCars.id("body_hammer"));
    public static final StreamCodec<ByteBuf, BodyHammerPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, BodyHammerPayload::car,
            ByteBufCodecs.VAR_INT, BodyHammerPayload::spot,
            ByteBufCodecs.FLOAT, BodyHammerPayload::power,
            BodyHammerPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
