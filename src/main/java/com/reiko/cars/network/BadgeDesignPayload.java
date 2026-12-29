package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.badge.Badge;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

/** Client to server: what's been drawn on the badges in one hand. */
public record BadgeDesignPayload(boolean mainHand, Badge badge) implements CustomPacketPayload {
    public static final Type<BadgeDesignPayload> TYPE = new Type<>(ReikoCars.id("badge_design"));
    public static final StreamCodec<ByteBuf, BadgeDesignPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, BadgeDesignPayload::mainHand,
            Badge.STREAM_CODEC, BadgeDesignPayload::badge,
            BadgeDesignPayload::new);

    public InteractionHand hand() {
        return mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
