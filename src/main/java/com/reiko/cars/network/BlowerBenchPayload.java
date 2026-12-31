package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.blower.RotorFit;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: somebody makes what they're holding to {@code setting} on the Blower Bench at {@code pos} (a pulley's size, or how a pair of rotors is cut); or, with
 * that 0, has fitted a pair to each other with these {@code goes} of the grinder.
 */
public record BlowerBenchPayload(BlockPos pos, int setting, List<Integer> goes) implements CustomPacketPayload {
    public static final Type<BlowerBenchPayload> TYPE = new Type<>(ReikoCars.id("blower_bench"));
    public static final StreamCodec<ByteBuf, BlowerBenchPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, BlowerBenchPayload::pos,
            ByteBufCodecs.VAR_INT, BlowerBenchPayload::setting,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(RotorFit.MOST)), BlowerBenchPayload::goes,
            BlowerBenchPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
