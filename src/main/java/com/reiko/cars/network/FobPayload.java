package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.security.Incident;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server to client: how the car that the key in hand {@code hand} is for is, on the key's little screen. Out of reach, all there is to say is
 * which car it is, unless there's a tracker in it.
 */
public record FobPayload(int hand, boolean opens, Component name, String plate, int color, int flags, BlockPos at, String level, int away, int reach, int starts,
        int minutes, int fuel, int hidden, List<Incident> seen, java.util.Optional<com.reiko.cars.key.Valet> valet) implements CustomPacketPayload {
    /** It's been found; it's within the key's reach, and near enough to start; locked, its alarm going off, its engine running, and by itself. */
    public static final int FOUND = 1;
    public static final int IN_REACH = 1 << 1;
    public static final int CAN_START = 1 << 2;
    public static final int LOCKED = 1 << 3;
    public static final int ALARM = 1 << 4;
    public static final int RUNNING = 1 << 5;
    public static final int ALONE = 1 << 6;
    /** It has a remote starter, a tracker (and its engine's been cut off), a hidden switch, and a dashcam. */
    public static final int STARTER = 1 << 7;
    public static final int TRACKER = 1 << 8;
    public static final int CUT = 1 << 9;
    public static final int SWITCH = 1 << 10;
    public static final int CAMERA = 1 << 11;
    /** Somebody's driving it; and they've no key. */
    public static final int DRIVEN = 1 << 12;
    public static final int STOLEN = 1 << 13;
    /** It can be sent for: straight out and back in, all the way here, and off to park; near enough to be; on its way now; and stopped for something. */
    public static final int ROLLS = 1 << 14;
    public static final int COMES = 1 << 15;
    public static final int PARKS = 1 << 16;
    public static final int CAN_SEND = 1 << 17;
    public static final int SENT = 1 << 18;
    public static final int WAITS = 1 << 19;
    /** Whoever's holding it can say what its valet keys do; and there's a door, a trunk and a top that can be opened from here. */
    public static final int MANAGES = 1 << 20;
    public static final int HAS_DOOR = 1 << 21;
    public static final int HAS_TRUNK = 1 << 22;
    public static final int HAS_TOP = 1 << 23;

    public static final Type<FobPayload> TYPE = new Type<>(ReikoCars.id("fob"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FobPayload> STREAM_CODEC = StreamCodec.of((buffer, payload) -> {
        buffer.writeByte(payload.hand);
        buffer.writeBoolean(payload.opens);
        ComponentSerialization.STREAM_CODEC.encode(buffer, payload.name);
        buffer.writeUtf(payload.plate, 64);
        buffer.writeInt(payload.color);
        buffer.writeVarInt(payload.flags);
        buffer.writeBlockPos(payload.at);
        buffer.writeUtf(payload.level, 128);
        buffer.writeVarInt(payload.away + 1);
        buffer.writeVarInt(payload.reach);
        buffer.writeVarInt(payload.starts);
        buffer.writeVarInt(payload.minutes);
        buffer.writeByte(payload.fuel);
        buffer.writeByte(payload.hidden);
        Incident.STREAM_CODEC.apply(ByteBufCodecs.list(32)).encode(buffer, payload.seen);
        ByteBufCodecs.optional(com.reiko.cars.key.Valet.STREAM_CODEC).encode(buffer, payload.valet);
    }, buffer -> new FobPayload(buffer.readByte(), buffer.readBoolean(), ComponentSerialization.STREAM_CODEC.decode(buffer), buffer.readUtf(64), buffer.readInt(),
            buffer.readVarInt(), buffer.readBlockPos(), buffer.readUtf(128), buffer.readVarInt() - 1, buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
            buffer.readByte(), buffer.readByte(), Incident.STREAM_CODEC.apply(ByteBufCodecs.list(32)).decode(buffer), ByteBufCodecs.optional(com.reiko.cars.key.Valet.STREAM_CODEC).decode(buffer)));

    public boolean is(int flag) {
        return (flags & flag) != 0;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
