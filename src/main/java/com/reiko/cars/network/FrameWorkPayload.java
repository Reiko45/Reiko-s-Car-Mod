package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.chassis.TrailerDesign;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.Nullable;

/** Client to server: how the design on the Frame Table whose screen is open is now, a car's or a {@code trailer}'s, and whether to {@code cut} its tubes. */
public record FrameWorkPayload(@Nullable FrameDesign design, @Nullable TrailerDesign trailer, boolean cut) implements CustomPacketPayload {
    public static final Type<FrameWorkPayload> TYPE = new Type<>(ReikoCars.id("frame_work"));
    public static final StreamCodec<ByteBuf, FrameWorkPayload> STREAM_CODEC = StreamCodec.of((buffer, payload) -> {
        buffer.writeByte((payload.trailer != null ? 1 : 0) | (payload.cut ? 2 : 0));
        if (payload.trailer != null) {
            TrailerDesign.STREAM_CODEC.encode(buffer, payload.trailer);
        } else {
            FrameDesign.STREAM_CODEC.encode(buffer, payload.design);
        }
    }, buffer -> {
        int which = buffer.readUnsignedByte();
        boolean cut = (which & 2) != 0;
        return (which & 1) != 0 ? new FrameWorkPayload(TrailerDesign.STREAM_CODEC.decode(buffer), cut) : new FrameWorkPayload(FrameDesign.STREAM_CODEC.decode(buffer), cut);
    });

    public FrameWorkPayload(FrameDesign design, boolean cut) {
        this(design, null, cut);
    }

    public FrameWorkPayload(TrailerDesign trailer, boolean cut) {
        this(null, trailer, cut);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
