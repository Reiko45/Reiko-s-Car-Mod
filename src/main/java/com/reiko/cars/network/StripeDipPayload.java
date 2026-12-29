package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.stripe.StripingBrushItem.Dip;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

/** Client to server: what the striping brush in one hand has been dipped in, and how it's held. */
public record StripeDipPayload(Dip dip, boolean mainHand) implements CustomPacketPayload {
    public static final Type<StripeDipPayload> TYPE = new Type<>(ReikoCars.id("stripe_dip"));
    public static final StreamCodec<ByteBuf, StripeDipPayload> STREAM_CODEC = StreamCodec.composite(
            Dip.STREAM_CODEC, StripeDipPayload::dip,
            ByteBufCodecs.BOOL, StripeDipPayload::mainHand,
            StripeDipPayload::new);

    public InteractionHand hand() {
        return mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
