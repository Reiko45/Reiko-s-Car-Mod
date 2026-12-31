package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.key.Valet;
import com.reiko.cars.key.Valets;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: the valet keys that are out for a car, for its owner. {@code driving} is the number of the one it's being driven with now, or 0. */
public record ValetsPayload(UUID car, Component name, long driving, String driver, List<Valet> valets) implements CustomPacketPayload {
    public static final Type<ValetsPayload> TYPE = new Type<>(ReikoCars.id("valets"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ValetsPayload> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, ValetsPayload::car,
            ComponentSerialization.STREAM_CODEC, ValetsPayload::name,
            ByteBufCodecs.VAR_LONG, ValetsPayload::driving,
            ByteBufCodecs.STRING_UTF8, ValetsPayload::driver,
            Valet.STREAM_CODEC.apply(ByteBufCodecs.list(Valets.MOST)), ValetsPayload::valets,
            ValetsPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
