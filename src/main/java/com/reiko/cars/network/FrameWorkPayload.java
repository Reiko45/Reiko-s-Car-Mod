package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.chassis.FrameDesign;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: how the design on the Frame Table whose screen is open is now, and whether to {@code cut} its tubes. */
public record FrameWorkPayload(FrameDesign design, boolean cut) implements CustomPacketPayload {
    public static final Type<FrameWorkPayload> TYPE = new Type<>(ReikoCars.id("frame_work"));
    public static final StreamCodec<ByteBuf, FrameWorkPayload> STREAM_CODEC = StreamCodec.composite(
            FrameDesign.STREAM_CODEC, FrameWorkPayload::design,
            ByteBufCodecs.BOOL, FrameWorkPayload::cut,
            FrameWorkPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
