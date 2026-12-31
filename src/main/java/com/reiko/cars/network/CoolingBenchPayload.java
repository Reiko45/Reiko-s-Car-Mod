package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.cooling.Soldering;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: somebody makes what they're holding like {@code setting} says on the Cooling Bench at {@code pos}; or, with that 0, has done with soldering it,
 * after all of these {@code holds} of the torch ({@link Soldering#hold}).
 */
public record CoolingBenchPayload(BlockPos pos, int setting, List<Integer> holds) implements CustomPacketPayload {
    public static final Type<CoolingBenchPayload> TYPE = new Type<>(ReikoCars.id("cooling_bench"));
    public static final StreamCodec<ByteBuf, CoolingBenchPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, CoolingBenchPayload::pos,
            ByteBufCodecs.VAR_INT, CoolingBenchPayload::setting,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(Soldering.MOST)), CoolingBenchPayload::holds,
            CoolingBenchPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
