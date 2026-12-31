package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.nitrous.ProofTest;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: somebody makes what they're holding like {@code setting} says on the Nitrous Bench at {@code pos}; or, with that 0, has done with testing it, after
 * all of these {@code goes} on the pump.
 */
public record NitrousBenchPayload(BlockPos pos, int setting, List<Integer> goes) implements CustomPacketPayload {
    public static final Type<NitrousBenchPayload> TYPE = new Type<>(ReikoCars.id("nitrous_bench"));
    public static final StreamCodec<ByteBuf, NitrousBenchPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, NitrousBenchPayload::pos,
            ByteBufCodecs.VAR_INT, NitrousBenchPayload::setting,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(ProofTest.MOST)), NitrousBenchPayload::goes,
            NitrousBenchPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
