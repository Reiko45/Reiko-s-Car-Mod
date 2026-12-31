package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.key.Limits;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: what a car's owner does about the valet key with the number {@code code} that's out for it. Without a car, it's the one the key in their hand's for. */
public record ValetPayload(int action, UUID car, long code, String label, Limits limits) implements CustomPacketPayload {
    /** Which are there? */
    public static final int ASK = 0;
    /** From now on it's called this, and that's what it lets anybody do. */
    public static final int SET = 1;
    /** How far it can go is from where the car is now. */
    public static final int HOME = 2;
    /** Its time starts all over again. */
    public static final int AGAIN = 3;
    /** It's no good any more. */
    public static final int CANCEL = 4;

    public static final Type<ValetPayload> TYPE = new Type<>(ReikoCars.id("valet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ValetPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ValetPayload::action,
            UUIDUtil.STREAM_CODEC, ValetPayload::car,
            ByteBufCodecs.VAR_LONG, ValetPayload::code,
            ByteBufCodecs.stringUtf8(64), ValetPayload::label,
            Limits.STREAM_CODEC, ValetPayload::limits,
            ValetPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
