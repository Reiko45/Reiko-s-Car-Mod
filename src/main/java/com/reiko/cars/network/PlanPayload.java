package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.Blueprint;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: what's to be done with a car that's been planned, by its blueprint's code: drawn on a blank blueprint, or over the one in a hand. */
public record PlanPayload(byte action, String code) implements CustomPacketPayload {
    /** On the first blank one there is in the player's pockets. */
    public static final byte DRAW = 0;
    /** Over what's drawn on the one in their main hand, or their other one: it's that one they've been changing. */
    public static final byte MAIN_HAND = 1;
    public static final byte OFF_HAND = 2;

    public static final Type<PlanPayload> TYPE = new Type<>(ReikoCars.id("plan"));
    public static final StreamCodec<ByteBuf, PlanPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BYTE, PlanPayload::action,
            ByteBufCodecs.stringUtf8(Blueprint.LONGEST_CODE + 16), PlanPayload::code,
            PlanPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
