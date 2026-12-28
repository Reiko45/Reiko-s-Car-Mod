package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.machining.Cutting;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: something done at the lathe or milling machine whose screen is open. What the rest means depends on the {@code action}. */
public record MachiningPayload(int action, int value, byte[] trace, String text) implements CustomPacketPayload {
    /** Puts the feed on, for a cut to size. */
    public static final int FEED = 0;
    /** Takes it off again: {@code value} is how many milliseconds it was on. */
    public static final int CUT = 1;
    /** Leaves the work at the size it is. */
    public static final int DONE = 2;
    /** Starts the table along the line. */
    public static final int FOLLOW = 3;
    /** It's got to the end: {@code trace} is where the cutter went (see {@link Cutting#pack}). */
    public static final int FOLLOWED = 4;
    /** Finishes a part with the player's name on it, and {@code text} for their shop's. */
    public static final int SIGN = 5;
    /** Finishes a part with no name on it. */
    public static final int LEAVE_PLAIN = 6;
    public static final int TAKE_OFF = 7;
    /** Puts on the blanks in the player's inventory slot {@code value}. */
    public static final int PUT_ON = 8;

    public static final Type<MachiningPayload> TYPE = new Type<>(ReikoCars.id("machining"));
    public static final StreamCodec<ByteBuf, MachiningPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, MachiningPayload::action,
            ByteBufCodecs.VAR_INT, MachiningPayload::value,
            ByteBufCodecs.byteArray(Cutting.POINTS), MachiningPayload::trace,
            ByteBufCodecs.stringUtf8(64), MachiningPayload::text,
            MachiningPayload::new);

    public static MachiningPayload of(int action, int value) {
        return new MachiningPayload(action, value, new byte[0], "");
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
