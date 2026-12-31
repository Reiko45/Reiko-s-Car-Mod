package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: a hand on thing {@code index} of a dashboard of somebody's own, in the front of the car the player's in: a vent, or the glovebox. */
public record DashTouchPayload(int index) implements CustomPacketPayload {
    public static final Type<DashTouchPayload> TYPE = new Type<>(ReikoCars.id("dash_touch"));
    public static final StreamCodec<ByteBuf, DashTouchPayload> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(DashTouchPayload::new, DashTouchPayload::index);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
