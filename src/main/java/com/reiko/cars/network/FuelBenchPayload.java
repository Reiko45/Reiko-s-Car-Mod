package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.fuel.Matcher;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: somebody makes what they're holding like {@code setting} says on the Fuel Bench at {@code pos}; or, with that 0, has done with matching or welding
 * it, after all of these {@code goes}.
 */
public record FuelBenchPayload(BlockPos pos, int setting, List<Integer> goes) implements CustomPacketPayload {
    public static final Type<FuelBenchPayload> TYPE = new Type<>(ReikoCars.id("fuel_bench"));
    public static final StreamCodec<ByteBuf, FuelBenchPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, FuelBenchPayload::pos,
            ByteBufCodecs.VAR_INT, FuelBenchPayload::setting,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(Matcher.MOST)), FuelBenchPayload::goes,
            FuelBenchPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
