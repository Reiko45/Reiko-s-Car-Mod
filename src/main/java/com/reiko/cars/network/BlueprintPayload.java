package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.Blueprint;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

/** Client to server: writing on the blueprint in one hand: a friend's code on a blank one, or a name on a drawn one. */
public record BlueprintPayload(boolean mainHand, boolean draw, String text) implements CustomPacketPayload {
    public static final Type<BlueprintPayload> TYPE = new Type<>(ReikoCars.id("blueprint"));
    public static final StreamCodec<ByteBuf, BlueprintPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, BlueprintPayload::mainHand,
            ByteBufCodecs.BOOL, BlueprintPayload::draw,
            ByteBufCodecs.stringUtf8(Blueprint.LONGEST_CODE + 16), BlueprintPayload::text,
            BlueprintPayload::new);

    public InteractionHand hand() {
        return mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
