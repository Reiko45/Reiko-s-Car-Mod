package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

/** Client to server: putting the car wrap in one hand on a car, or taking off the one that's on it. */
public record WrapPlacePayload(int car, boolean off, boolean mainHand) implements CustomPacketPayload {
    public static final Type<WrapPlacePayload> TYPE = new Type<>(ReikoCars.id("wrap_place"));
    public static final StreamCodec<ByteBuf, WrapPlacePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, WrapPlacePayload::car,
            ByteBufCodecs.BOOL, WrapPlacePayload::off,
            ByteBufCodecs.BOOL, WrapPlacePayload::mainHand,
            WrapPlacePayload::new);

    public InteractionHand hand() {
        return mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
