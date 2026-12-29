package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.stripe.Stripes;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

/** Client to server: what's been done to a car with the striping brush in one hand. */
public record StripePayload(int car, int does, Stripes lines, boolean mainHand) implements CustomPacketPayload {
    /** One pull of the brush; rubbing with a rag, where its line went; taking the last pull off; taking all of it off; and putting on a design from a code. */
    public static final int PAINT = 0;
    public static final int WIPE = 1;
    public static final int UNDO = 2;
    public static final int CLEAR = 3;
    public static final int COPY = 4;

    public static final Type<StripePayload> TYPE = new Type<>(ReikoCars.id("stripe"));
    public static final StreamCodec<ByteBuf, StripePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, StripePayload::car,
            ByteBufCodecs.VAR_INT, StripePayload::does,
            Stripes.STREAM_CODEC, StripePayload::lines,
            ByteBufCodecs.BOOL, StripePayload::mainHand,
            StripePayload::new);

    public InteractionHand hand() {
        return mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
