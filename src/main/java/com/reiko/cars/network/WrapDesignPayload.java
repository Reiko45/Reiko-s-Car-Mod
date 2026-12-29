package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.wrap.Wrap;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

/** Client to server: what's been drawn on the car wraps in one hand. */
public record WrapDesignPayload(boolean mainHand, Wrap wrap) implements CustomPacketPayload {
    public static final Type<WrapDesignPayload> TYPE = new Type<>(ReikoCars.id("wrap_design"));
    public static final StreamCodec<ByteBuf, WrapDesignPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, WrapDesignPayload::mainHand,
            Wrap.STREAM_CODEC, WrapDesignPayload::wrap,
            WrapDesignPayload::new);

    public InteractionHand hand() {
        return mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
