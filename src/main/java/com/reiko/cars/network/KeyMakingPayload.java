package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.key.Cutting;
import com.reiko.cars.key.KeyDesign;
import com.reiko.cars.key.Valet;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: what's done at a Key Bench. {@code design} is its code, {@code car} what it's for, {@code teeth} what its locks are to be changed to (or -1 to leave
 * them as they are), and {@code valet} what it lets anybody do, for a valet key; once it's done, {@code trace} is what the hand did as it was cut, two bytes a tick.
 */
public record KeyMakingPayload(int action, String design, UUID car, int teeth, boolean signed, Optional<Valet> valet, byte[] trace) implements CustomPacketPayload {
    /** Starting on something. */
    public static final int START = 0;
    /** It's been cut into: there's no going back. */
    public static final int USED = 1;
    /** It's finished. */
    public static final int DONE = 2;
    /** Leaving off. */
    public static final int STOP = 3;
    /** Which cars are there now? */
    public static final int ASK = 4;

    public static final Type<KeyMakingPayload> TYPE = new Type<>(ReikoCars.id("key_making"));
    public static final StreamCodec<RegistryFriendlyByteBuf, KeyMakingPayload> STREAM_CODEC = StreamCodec.of((buf, payload) -> {
        buf.writeVarInt(payload.action);
        buf.writeUtf(payload.design, KeyDesign.LONGEST);
        UUIDUtil.STREAM_CODEC.encode(buf, payload.car);
        buf.writeInt(payload.teeth);
        buf.writeBoolean(payload.signed);
        ByteBufCodecs.optional(Valet.STREAM_CODEC).encode(buf, payload.valet);
        buf.writeByteArray(payload.trace);
    }, buf -> new KeyMakingPayload(buf.readVarInt(), buf.readUtf(KeyDesign.LONGEST), UUIDUtil.STREAM_CODEC.decode(buf), buf.readInt(), buf.readBoolean(),
            ByteBufCodecs.optional(Valet.STREAM_CODEC).decode(buf), buf.readByteArray(Cutting.LONGEST * 2)));

    public static KeyMakingPayload of(int action) {
        return new KeyMakingPayload(action, "", Util.NIL_UUID, -1, false, Optional.empty(), new byte[0]);
    }

    public static KeyMakingPayload done(byte[] trace) {
        return new KeyMakingPayload(DONE, "", Util.NIL_UUID, -1, false, Optional.empty(), trace);
    }

    public static KeyMakingPayload start(KeyDesign design, UUID car, int teeth, boolean signed, Optional<Valet> valet) {
        return new KeyMakingPayload(START, design.code(), car, teeth, signed, valet, new byte[0]);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
