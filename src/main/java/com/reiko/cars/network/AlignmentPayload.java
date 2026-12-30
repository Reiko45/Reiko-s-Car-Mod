package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: something set on the Alignment Rack that's open, to {@code value}. {@code action} is the number of an {@link com.reiko.cars.setup.Alignment.What},
 * and {@link #REAR} more for the back wheels, and {@link #BOTH} more for both sides at once; or {@link #KNOB} and the number of a
 * {@link com.reiko.cars.setup.Knob}; or one of the rest.
 */
public record AlignmentPayload(int action, int value) implements CustomPacketPayload {
    public static final int REAR = 8;
    public static final int BOTH = 16;
    public static final int KNOB = 32;
    /** Every wheel as it came; and every wheel where it was last set, before something knocked it. */
    public static final int FACTORY = 64;
    public static final int STRAIGHTEN = 65;

    public static final Type<AlignmentPayload> TYPE = new Type<>(ReikoCars.id("alignment"));
    public static final StreamCodec<ByteBuf, AlignmentPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, AlignmentPayload::action,
            ByteBufCodecs.VAR_INT, AlignmentPayload::value,
            AlignmentPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
