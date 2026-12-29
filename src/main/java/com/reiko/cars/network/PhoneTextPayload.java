package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: somebody in the call their car's in said something ({@code own}: they did). */
public record PhoneTextPayload(String who, Component text, boolean own) implements CustomPacketPayload {
    public static final Type<PhoneTextPayload> TYPE = new Type<>(ReikoCars.id("phone_text"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PhoneTextPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(64), PhoneTextPayload::who,
            ComponentSerialization.STREAM_CODEC, PhoneTextPayload::text,
            ByteBufCodecs.BOOL, PhoneTextPayload::own,
            PhoneTextPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
