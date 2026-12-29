package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.badge.BadgePlace;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

/** Client to server: putting the badge in one hand on a car, where the player's pointing ({@link BadgePlace}'s number), or taking that one off. */
public record BadgePlacePayload(int car, int place, boolean off, boolean mainHand) implements CustomPacketPayload {
    public static final Type<BadgePlacePayload> TYPE = new Type<>(ReikoCars.id("badge_place"));
    public static final StreamCodec<ByteBuf, BadgePlacePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, BadgePlacePayload::car,
            ByteBufCodecs.VAR_INT, BadgePlacePayload::place,
            ByteBufCodecs.BOOL, BadgePlacePayload::off,
            ByteBufCodecs.BOOL, BadgePlacePayload::mainHand,
            BadgePlacePayload::new);

    public BadgePlace at() {
        return BadgePlace.ALL[Math.floorMod(place, BadgePlace.ALL.length)];
    }

    public InteractionHand hand() {
        return mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
