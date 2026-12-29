package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** Server to client: {@code from}, in the call their car's in, has sent them a place, for their map. {@code name} is empty for where they are themselves. */
public record PlacePayload(String from, String name, BlockPos at, ResourceKey<Level> level) implements CustomPacketPayload {
    public static final Type<PlacePayload> TYPE = new Type<>(ReikoCars.id("place"));
    public static final StreamCodec<ByteBuf, PlacePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(64), PlacePayload::from,
            ByteBufCodecs.stringUtf8(128), PlacePayload::name,
            BlockPos.STREAM_CODEC, PlacePayload::at,
            ResourceKey.streamCodec(Registries.DIMENSION), PlacePayload::level,
            PlacePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
