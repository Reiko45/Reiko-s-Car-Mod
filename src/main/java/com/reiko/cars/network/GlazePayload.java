package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.glass.Glazing;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

/**
 * Client to server: what somebody's done to one of a custom car's windows with what's in one hand. {@code which} is which of those that have been
 * cut in the part, or {@link #OWN} for the ones it came with, or {@link #NEW} for another, which is {@code cut}.
 */
public record GlazePayload(int car, int does, int slot, int which, Optional<Glazing.Cut> cut, boolean mainHand) implements CustomPacketPayload {
    /** Starting on it, so that everyone hears; putting the pane in; and taking the one that's there out. */
    public static final int START = 0;
    public static final int PUT = 1;
    public static final int TAKE = 2;
    public static final int OWN = -1;
    public static final int NEW = -2;

    public static final Type<GlazePayload> TYPE = new Type<>(ReikoCars.id("glaze"));
    public static final StreamCodec<ByteBuf, GlazePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, GlazePayload::car,
            ByteBufCodecs.VAR_INT, GlazePayload::does,
            ByteBufCodecs.VAR_INT, GlazePayload::slot,
            ByteBufCodecs.VAR_INT, GlazePayload::which,
            ByteBufCodecs.optional(Glazing.Cut.STREAM_CODEC), GlazePayload::cut,
            ByteBufCodecs.BOOL, GlazePayload::mainHand,
            GlazePayload::new);

    public PartSlot partSlot() {
        PartSlot[] all = PartSlot.values();
        return all[Math.floorMod(slot, all.length)];
    }

    public InteractionHand hand() {
        return mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
