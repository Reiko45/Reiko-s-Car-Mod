package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.composite.Composite;
import com.reiko.cars.composite.HandJob;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.DyeColor;

/** Client to server: something done at the Layup Table or the Autoclave whose screen is open. */
public record CompositePayload(int action, int slot, Composite plan, Optional<DyeColor> gel, boolean signed, byte[] trace) implements CustomPacketPayload {
    /** Starts on what's in the player's {@code slot}: what it takes, laid up as {@code plan} if it's a mold, comes out of their inventory. */
    public static final int START = 0;
    /** There's no getting that back from here on. */
    public static final int USED = 1;
    /** They're done: {@code trace} is what was done, step by step (see {@link HandJob}). */
    public static final int DONE = 2;
    /** Leaves off, with nothing used yet. */
    public static final int STOP = 3;
    /** Takes the paint off what's in {@code slot}, back to its weave. */
    public static final int SAND = 4;

    public static final Type<CompositePayload> TYPE = new Type<>(ReikoCars.id("composite"));
    public static final StreamCodec<ByteBuf, CompositePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CompositePayload::action,
            ByteBufCodecs.VAR_INT, CompositePayload::slot,
            Composite.STREAM_CODEC, CompositePayload::plan,
            ByteBufCodecs.optional(DyeColor.STREAM_CODEC), CompositePayload::gel,
            ByteBufCodecs.BOOL, CompositePayload::signed,
            ByteBufCodecs.byteArray(HandJob.LONGEST * 2), CompositePayload::trace,
            CompositePayload::new);

    public static CompositePayload of(int action, int slot) {
        return new CompositePayload(action, slot, Composite.CARBON, Optional.empty(), false, new byte[0]);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
