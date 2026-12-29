package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: somebody cuts the gears they're holding to {@code teeth} on the Gear Cutter at {@code pos}. */
public record GearCutPayload(BlockPos pos, int teeth) implements CustomPacketPayload {
    public static final Type<GearCutPayload> TYPE = new Type<>(ReikoCars.id("gear_cut"));
    public static final StreamCodec<ByteBuf, GearCutPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, GearCutPayload::pos,
            ByteBufCodecs.VAR_INT, GearCutPayload::teeth,
            GearCutPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
