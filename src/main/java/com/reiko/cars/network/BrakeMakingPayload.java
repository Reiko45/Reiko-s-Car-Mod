package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.brakes.BrakeDesign;
import com.reiko.cars.brakes.BrakeWork;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: what's done at a Brake Bench. {@code count} is how many are being made, or 0 to true up the one in the player's hand; {@code trace} is what the hand did, a byte a tick, once it's done. */
public record BrakeMakingPayload(int action, BrakeDesign design, int count, boolean signed, byte[] trace) implements CustomPacketPayload {
    /** Starting on something. */
    public static final int START = 0;
    /** The metal's been cut: there's no going back. */
    public static final int USED = 1;
    /** It's finished. */
    public static final int DONE = 2;
    /** Leaving off. */
    public static final int STOP = 3;

    public static final Type<BrakeMakingPayload> TYPE = new Type<>(ReikoCars.id("brake_making"));
    public static final StreamCodec<ByteBuf, BrakeMakingPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, BrakeMakingPayload::action,
            BrakeDesign.STREAM_CODEC, BrakeMakingPayload::design,
            ByteBufCodecs.VAR_INT, BrakeMakingPayload::count,
            ByteBufCodecs.BOOL, BrakeMakingPayload::signed,
            ByteBufCodecs.byteArray(BrakeWork.LONGEST), BrakeMakingPayload::trace,
            BrakeMakingPayload::new);

    public static BrakeMakingPayload of(int action, BrakeDesign design) {
        return new BrakeMakingPayload(action, design, 0, false, new byte[0]);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
