package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.bikeparts.BikePartDesign;
import com.reiko.cars.bikeparts.BikeWork;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: what's done at a Motorcycle Bench. {@code trace} is what the hand did, a byte a tick, once it's done. */
public record BikePartMakingPayload(int action, BikePartDesign design, boolean signed, byte[] trace) implements CustomPacketPayload {
    /** Starting on something. */
    public static final int START = 0;
    /** The metal's been hammered or bent: there's no going back. */
    public static final int USED = 1;
    /** It's finished. */
    public static final int DONE = 2;
    /** Leaving off. */
    public static final int STOP = 3;

    public static final Type<BikePartMakingPayload> TYPE = new Type<>(ReikoCars.id("bike_part_making"));
    public static final StreamCodec<ByteBuf, BikePartMakingPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, BikePartMakingPayload::action,
            BikePartDesign.STREAM_CODEC, BikePartMakingPayload::design,
            ByteBufCodecs.BOOL, BikePartMakingPayload::signed,
            ByteBufCodecs.byteArray(BikeWork.LONGEST), BikePartMakingPayload::trace,
            BikePartMakingPayload::new);

    public static BikePartMakingPayload of(int action, BikePartDesign design) {
        return new BikePartMakingPayload(action, design, false, new byte[0]);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
