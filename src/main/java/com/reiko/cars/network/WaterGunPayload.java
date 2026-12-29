package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: whoever's on a fire engine's water gun is holding the button {@code down}, or isn't any more. */
public record WaterGunPayload(boolean down) implements CustomPacketPayload {
    public static final Type<WaterGunPayload> TYPE = new Type<>(ReikoCars.id("water_gun"));
    public static final StreamCodec<ByteBuf, WaterGunPayload> STREAM_CODEC = ByteBufCodecs.BOOL.map(WaterGunPayload::new, WaterGunPayload::down);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
