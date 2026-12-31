package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.seats.SeatDesign;
import com.reiko.cars.seats.SeatWork;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: what's done at a Seat Bench. {@code trace} is what the hand did, two bytes a tick, once it's done. */
public record SeatMakingPayload(int action, SeatDesign design, boolean signed, byte[] trace) implements CustomPacketPayload {
    /** Starting on something. */
    public static final int START = 0;
    /** Something's been done to it: there's no going back. */
    public static final int USED = 1;
    /** It's finished. */
    public static final int DONE = 2;
    /** Leaving off. */
    public static final int STOP = 3;

    public static final Type<SeatMakingPayload> TYPE = new Type<>(ReikoCars.id("seat_making"));
    public static final StreamCodec<ByteBuf, SeatMakingPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SeatMakingPayload::action,
            SeatDesign.STREAM_CODEC, SeatMakingPayload::design,
            ByteBufCodecs.BOOL, SeatMakingPayload::signed,
            ByteBufCodecs.byteArray(SeatWork.LONGEST * 2), SeatMakingPayload::trace,
            SeatMakingPayload::new);

    public static SeatMakingPayload of(int action, SeatDesign design) {
        return new SeatMakingPayload(action, design, false, new byte[0]);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
