package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.PartSlot;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.Nullable;

/**
 * Client to server: working on a custom car by hand, with what's in the main hand. The player's own client works out which part
 * they're pointing at, as it knows best where they're looking; {@code slot} is that, or -1 for the frame.
 */
public record CustomCarActionPayload(int carId, int action, int slot) implements CustomPacketPayload {
    /** Put the part in hand in the slot. */
    public static final int FIT = 0;
    /** Turn one of its bolts with a wrench, either way (undoing the last one takes it off). */
    public static final int TIGHTEN = 1;
    public static final int LOOSEN = 2;
    /** Paint the part, or the whole car, with the dye in hand. */
    public static final int PAINT = 3;
    public static final int PAINT_ALL = 4;
    /** Brush the rust off the part, or off the frame. */
    public static final int BRUSH = 5;
    /** Work what's bolted on to the truck with bare hands (its winch, its plow, its light bar), or the other thing that does: unhook the winch. */
    public static final int USE = 6;
    public static final int USE_OTHER = 7;
    /** Cover the part in the upholstery in hand, or everything on it that can be. */
    public static final int COVER = 50;
    public static final int COVER_ALL = 51;
    /** Open the part, or shut it: a door, a convertible's top, headlights that hide or an active wing. */
    public static final int OPEN = 40;
    /** Lift the hood of a ready-made car, or let it down. */
    public static final int HOOD = 20;

    public static final Type<CustomCarActionPayload> TYPE = new Type<>(ReikoCars.id("custom_car_action"));
    public static final StreamCodec<ByteBuf, CustomCarActionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CustomCarActionPayload::carId,
            ByteBufCodecs.VAR_INT, CustomCarActionPayload::action,
            ByteBufCodecs.VAR_INT, CustomCarActionPayload::slot,
            CustomCarActionPayload::new);

    public CustomCarActionPayload(int carId, int action, @Nullable PartSlot slot) {
        this(carId, action, slot == null ? -1 : slot.ordinal());
    }

    @Nullable
    public PartSlot partSlot() {
        return slot < 0 || slot >= PartSlot.values().length ? null : PartSlot.values()[slot];
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
