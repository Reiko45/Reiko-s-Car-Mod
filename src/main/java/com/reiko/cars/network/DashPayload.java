package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: a tap on the dash screen of the car the player's in. What's in it besides {@code action} is each one's own business. */
public record DashPayload(int action, int index, UUID car, BlockPos at, String text) implements CustomPacketPayload {
    private static final UUID NOBODY = new UUID(0L, 0L);

    /** The phone: who's there; ringing {@code car}; answering, and hanging up; phrase {@code index}; {@code at}, called {@code text}, to everybody in the call. */
    public static final int CONTACTS = 0;
    public static final int CALL = 1;
    public static final int ANSWER = 2;
    public static final int HANG_UP = 3;
    public static final int SAY = 4;
    public static final int SEND_PLACE = 5;
    /** Whether their chat goes to everybody even in a call, and whether the car can't be rung: {@code index} is 1 for yes. */
    public static final int CHAT = 6;
    public static final int QUIET = 7;
    /** Music: a button of the radio's; song {@code index}; stopping; the next (1) or the last (-1); shuffling; copying a disc; and rubbing song {@code index} out. */
    public static final int RADIO = 10;
    public static final int PLAY = 11;
    public static final int STOP = 12;
    public static final int SKIP = 13;
    public static final int SHUFFLE = 14;
    public static final int COPY = 15;
    public static final int ERASE = 16;
    /** They've picked somewhere to go on the map. */
    public static final int SET_OFF = 20;

    public static final Type<DashPayload> TYPE = new Type<>(ReikoCars.id("dash"));
    public static final StreamCodec<ByteBuf, DashPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DashPayload::action,
            ByteBufCodecs.VAR_INT, DashPayload::index,
            UUIDUtil.STREAM_CODEC, DashPayload::car,
            BlockPos.STREAM_CODEC, DashPayload::at,
            ByteBufCodecs.stringUtf8(128), DashPayload::text,
            DashPayload::new);

    public DashPayload(int action) {
        this(action, 0);
    }

    public DashPayload(int action, int index) {
        this(action, index, NOBODY, BlockPos.ZERO, "");
    }

    public DashPayload(int action, UUID car) {
        this(action, 0, car, BlockPos.ZERO, "");
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
