package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.key.Keyed;
import com.reiko.cars.key.Teeth;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: what's standing near a Key Bench that keys can be cut for. */
public record KeyCarsPayload(List<KeyCar> cars) implements CustomPacketPayload {
    public static final int MOST = 32;

    /**
     * One of them.
     *
     * @param teeth  what its keys are cut to, or -1 if there's never been one
     * @param valets how many valet keys there are out for it, or -1 if it can't have any
     */
    public record KeyCar(UUID id, Component name, String plate, int color, int teeth, int valets) {
        static final StreamCodec<RegistryFriendlyByteBuf, KeyCar> STREAM_CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, KeyCar::id,
                ComponentSerialization.STREAM_CODEC, KeyCar::name,
                ByteBufCodecs.STRING_UTF8, KeyCar::plate,
                ByteBufCodecs.INT, KeyCar::color,
                ByteBufCodecs.INT, KeyCar::teeth,
                ByteBufCodecs.VAR_INT, KeyCar::valets,
                KeyCar::new);

        static KeyCar of(Keyed vehicle) {
            CarEntity car = vehicle instanceof CarEntity it ? it : null;
            return new KeyCar(vehicle.asEntity().getUUID(), vehicle.asEntity().getDisplayName(), car == null ? "" : car.plate(), vehicle.color(), vehicle.lockCode() == 0L ? -1 : Teeth.of(vehicle.lockCode()),
                    car == null ? -1 : car.valets().all().size());
        }
    }

    public static final Type<KeyCarsPayload> TYPE = new Type<>(ReikoCars.id("key_cars"));
    public static final StreamCodec<RegistryFriendlyByteBuf, KeyCarsPayload> STREAM_CODEC = KeyCar.STREAM_CODEC.apply(ByteBufCodecs.list(MOST)).map(KeyCarsPayload::new, KeyCarsPayload::cars);

    public static KeyCarsPayload of(List<Keyed> vehicles) {
        return new KeyCarsPayload(vehicles.stream().map(KeyCar::of).toList());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
