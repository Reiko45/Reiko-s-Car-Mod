package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.turbo.Balancer;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: somebody makes what they're holding to size number {@code step} on the Turbo Bench at {@code pos}; or, with that 0, has balanced it with these {@code goes} of the grinder. */
public record TurboBenchPayload(BlockPos pos, int step, List<Integer> goes) implements CustomPacketPayload {
    public static final Type<TurboBenchPayload> TYPE = new Type<>(ReikoCars.id("turbo_bench"));
    public static final StreamCodec<ByteBuf, TurboBenchPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, TurboBenchPayload::pos,
            ByteBufCodecs.VAR_INT, TurboBenchPayload::step,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(Balancer.MOST)), TurboBenchPayload::goes,
            TurboBenchPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
