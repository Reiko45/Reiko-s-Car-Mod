package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server, from the driver of a car they're shifting for themselves: what gear it's in and what their feet are doing
 * ({@link com.reiko.cars.custom.Gearbox#pack}), and what's just happened, if anything has.
 *
 * @param event an ordinal of {@link com.reiko.cars.custom.Gearbox.Event}, or -1
 * @param amount how fast the engine was turned, over-revved, against its redline
 */
public record GearboxPayload(int state, int event, float amount) implements CustomPacketPayload {
    public static final Type<GearboxPayload> TYPE = new Type<>(ReikoCars.id("gearbox"));
    public static final StreamCodec<ByteBuf, GearboxPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, GearboxPayload::state,
            ByteBufCodecs.VAR_INT, GearboxPayload::event,
            ByteBufCodecs.FLOAT, GearboxPayload::amount,
            GearboxPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
