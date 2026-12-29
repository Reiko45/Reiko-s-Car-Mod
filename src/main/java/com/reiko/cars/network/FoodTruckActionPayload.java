package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.economy.shop.Payment;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

/**
 * Client to server, at a food truck's counter: buying one {@code item}, which is {@code index}th on its menu; or with an index of
 * {@link #PRICE}, whoever works there pricing it ({@code text}'s empty to stop selling it).
 */
public record FoodTruckActionPayload(int containerId, int index, ItemStack item, long expected, Payment payment, String text) implements CustomPacketPayload {
    public static final int PRICE = -1;

    public static final Type<FoodTruckActionPayload> TYPE = new Type<>(ReikoCars.id("food_truck_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FoodTruckActionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, FoodTruckActionPayload::containerId,
            ByteBufCodecs.VAR_INT, FoodTruckActionPayload::index,
            ItemStack.STREAM_CODEC, FoodTruckActionPayload::item,
            ByteBufCodecs.VAR_LONG, FoodTruckActionPayload::expected,
            Payment.STREAM_CODEC, FoodTruckActionPayload::payment,
            ByteBufCodecs.stringUtf8(32), FoodTruckActionPayload::text,
            FoodTruckActionPayload::new);

    public static FoodTruckActionPayload buy(int containerId, int index, ItemStack item, long expected, Payment payment) {
        return new FoodTruckActionPayload(containerId, index, item, expected, payment, "");
    }

    public static FoodTruckActionPayload price(int containerId, ItemStack item, String text) {
        return new FoodTruckActionPayload(containerId, PRICE, item, 0, Payment.cash(), text);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
