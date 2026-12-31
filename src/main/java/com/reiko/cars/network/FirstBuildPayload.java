package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.Blueprint;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: what a player wants of the instructions for a build: to begin one (by its blueprint's code), to stop, to have them out of sight, or everything a step takes made at the bench. */
public record FirstBuildPayload(byte action, String code) implements CustomPacketPayload {
    public static final byte START = 0;
    public static final byte STOP = 1;
    public static final byte HIDE = 2;
    public static final byte SHOW = 3;
    public static final byte MAKE = 4;

    public static final Type<FirstBuildPayload> TYPE = new Type<>(ReikoCars.id("first_build"));
    public static final StreamCodec<ByteBuf, FirstBuildPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BYTE, FirstBuildPayload::action,
            ByteBufCodecs.stringUtf8(Blueprint.LONGEST_CODE + 16), FirstBuildPayload::code,
            FirstBuildPayload::new);

    public FirstBuildPayload(byte action) {
        this(action, "");
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
