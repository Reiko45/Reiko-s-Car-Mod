package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.sheet.Panel;
import com.reiko.cars.sheet.SheetMetal;
import com.reiko.cars.sheet.SheetTool;
import com.reiko.cars.sheet.Stroke;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: something done at the Sheet Metal Bench whose screen is open. What the rest means depends on the {@code action}. */
public record SheetWorkPayload(int action, int value, Stroke stroke, String text) implements CustomPacketPayload {
    /** Clamps fresh sheets on: {@code value} is {@link #start}'s. */
    public static final int START = 0;
    /** Puts on the panel in the player's inventory slot {@code value}. */
    public static final int PUT_ON = 1;
    /** Works the metal: that's the {@code stroke}. */
    public static final int WORK = 2;
    /** Goes over stroke {@code value} with the planishing hammer. */
    public static final int PLANISH = 3;
    /** Takes stroke {@code value} out again. */
    public static final int REMOVE = 4;
    /** Takes all of it out again. */
    public static final int FLATTEN = 5;
    /** Takes the panel off with the player's name on it, and {@code text} for their shop's. */
    public static final int SIGN = 6;
    /** Takes it off as it is. */
    public static final int TAKE_OFF = 7;

    private static final Stroke NOTHING = new Stroke(SheetTool.RIVETS, Stroke.BOTH, false, false, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

    public static final Type<SheetWorkPayload> TYPE = new Type<>(ReikoCars.id("sheet_work"));
    public static final StreamCodec<ByteBuf, SheetWorkPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SheetWorkPayload::action,
            ByteBufCodecs.VAR_INT, SheetWorkPayload::value,
            Stroke.STREAM_CODEC, SheetWorkPayload::stroke,
            ByteBufCodecs.stringUtf8(64), SheetWorkPayload::text,
            SheetWorkPayload::new);

    /** To start {@code count} of a {@code panel} out of a {@code metal}: the panel, 8 times the metal and 64 times how many. */
    public static SheetWorkPayload start(Panel panel, SheetMetal metal, int count) {
        return of(START, panel.ordinal() | metal.ordinal() << 3 | count << 6);
    }

    public static SheetWorkPayload of(int action, int value) {
        return new SheetWorkPayload(action, value, NOTHING, "");
    }

    public static SheetWorkPayload of(Stroke stroke) {
        return new SheetWorkPayload(WORK, 0, stroke, "");
    }

    public static SheetWorkPayload sign(String shop) {
        return new SheetWorkPayload(SIGN, 0, NOTHING, shop);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
