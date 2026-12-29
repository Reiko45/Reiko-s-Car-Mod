package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: how it is with the phone in car {@code carId}, which they're in: who else is in the call, since when, and whether their chat goes to everybody all the same. */
public record PhonePayload(int carId, int state, long since, boolean aloud, List<Party> parties) implements CustomPacketPayload {
    /** Nobody's calling; it's ringing somebody; somebody's ringing it; and it's in a call. */
    public static final int NOTHING = 0;
    public static final int CALLING = 1;
    public static final int RINGING = 2;
    public static final int TALKING = 3;

    /** Another car in the call: who's in it, what it is, its paint, and whether they've answered. */
    public record Party(UUID car, String name, Component what, int color, boolean talking) {
        static final StreamCodec<RegistryFriendlyByteBuf, Party> STREAM_CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, Party::car,
                ByteBufCodecs.stringUtf8(128), Party::name,
                ComponentSerialization.STREAM_CODEC, Party::what,
                ByteBufCodecs.INT, Party::color,
                ByteBufCodecs.BOOL, Party::talking,
                Party::new);
    }

    public static final Type<PhonePayload> TYPE = new Type<>(ReikoCars.id("phone"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PhonePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PhonePayload::carId,
            ByteBufCodecs.VAR_INT, PhonePayload::state,
            ByteBufCodecs.VAR_LONG, PhonePayload::since,
            ByteBufCodecs.BOOL, PhonePayload::aloud,
            Party.STREAM_CODEC.apply(ByteBufCodecs.list(8)), PhonePayload::parties,
            PhonePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
