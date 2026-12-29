package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: somebody clears a car's trouble codes from their scan tool, or does something under its hood with a bare hand. */
public record ServicePayload(int car, int action) implements CustomPacketPayload {
    public static final int CLEAR = 0;
    public static final int DIPSTICK = 1;
    public static final int TAKE_PAN = 2;

    public static final Type<ServicePayload> TYPE = new Type<>(ReikoCars.id("service"));
    public static final StreamCodec<ByteBuf, ServicePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ServicePayload::car,
            ByteBufCodecs.VAR_INT, ServicePayload::action,
            ServicePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
