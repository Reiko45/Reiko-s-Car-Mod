package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.dash.CarDash;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: who car {@code carId}'s phone can ring now, nearest first, and who's rung it, or been rung, lately. */
public record ContactsPayload(int carId, List<Contact> contacts, List<CarDash.Recent> recents) implements CustomPacketPayload {
    /** A car with somebody in it: {@code away} blocks off, or -1 in another world; and whether it's in a call already. */
    public record Contact(UUID car, String name, Component what, String plate, int color, int away, boolean busy) {
        static final StreamCodec<RegistryFriendlyByteBuf, Contact> STREAM_CODEC = StreamCodec.of((buffer, contact) -> {
            buffer.writeUUID(contact.car);
            buffer.writeUtf(contact.name, 128);
            ComponentSerialization.STREAM_CODEC.encode(buffer, contact.what);
            buffer.writeUtf(contact.plate, 64);
            buffer.writeInt(contact.color);
            buffer.writeVarInt(contact.away + 1);
            buffer.writeBoolean(contact.busy);
        }, buffer -> new Contact(buffer.readUUID(), buffer.readUtf(128), ComponentSerialization.STREAM_CODEC.decode(buffer), buffer.readUtf(64), buffer.readInt(), buffer.readVarInt() - 1,
                buffer.readBoolean()));
    }

    private static final StreamCodec<ByteBuf, CarDash.Recent> RECENT = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, CarDash.Recent::car,
            ByteBufCodecs.stringUtf8(128), CarDash.Recent::name,
            ByteBufCodecs.VAR_INT.map(way -> CarDash.Recent.Way.values()[Math.floorMod(way, 3)], CarDash.Recent.Way::ordinal), CarDash.Recent::way,
            ByteBufCodecs.VAR_LONG, CarDash.Recent::time,
            CarDash.Recent::new);

    public static final Type<ContactsPayload> TYPE = new Type<>(ReikoCars.id("contacts"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ContactsPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ContactsPayload::carId,
            Contact.STREAM_CODEC.apply(ByteBufCodecs.list(256)), ContactsPayload::contacts,
            RECENT.apply(ByteBufCodecs.list(32)), ContactsPayload::recents,
            ContactsPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
