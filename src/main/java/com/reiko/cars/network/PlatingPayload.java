package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.plating.Plating;
import com.reiko.cars.wheels.Forming;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: something done at the Buffing Wheel, the Plating Tank or the Engraver's Bench whose screen is open. */
public record PlatingPayload(int action, int slot, int count, Plating plating, byte[] trace) implements CustomPacketPayload {
    /** Starts on {@code count} of what's in the player's {@code slot}: what it takes to make them {@code plating} comes out of their inventory. */
    public static final int START = 0;
    /** There's no getting that back from here on. */
    public static final int USED = 1;
    /** They're done: {@code trace} is what was done, step by step (see {@link Forming}). */
    public static final int DONE = 2;
    /** Leaves off, with nothing used yet. */
    public static final int STOP = 3;
    /** Takes all the plating off what's in {@code slot}. */
    public static final int STRIP = 4;

    public static final Type<PlatingPayload> TYPE = new Type<>(ReikoCars.id("plating"));
    public static final StreamCodec<ByteBuf, PlatingPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PlatingPayload::action,
            ByteBufCodecs.VAR_INT, PlatingPayload::slot,
            ByteBufCodecs.VAR_INT, PlatingPayload::count,
            Plating.STREAM_CODEC, PlatingPayload::plating,
            ByteBufCodecs.byteArray(Forming.LONGEST), PlatingPayload::trace,
            PlatingPayload::new);

    public static PlatingPayload of(int action) {
        return new PlatingPayload(action, 0, 0, Plating.POLISHED, new byte[0]);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
