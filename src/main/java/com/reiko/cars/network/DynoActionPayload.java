package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: something pressed on the dyno screen that's open. {@code action} is {@link #RUN}, or the number of the
 * {@link com.reiko.cars.custom.Dial} to turn to {@code value}.
 */
public record DynoActionPayload(int action, int value) implements CustomPacketPayload {
    /** Starts a run, or stops the one under way. */
    public static final int RUN = 100;

    public static final Type<DynoActionPayload> TYPE = new Type<>(ReikoCars.id("dyno_action"));
    public static final StreamCodec<ByteBuf, DynoActionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DynoActionPayload::action,
            ByteBufCodecs.VAR_INT, DynoActionPayload::value,
            DynoActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
