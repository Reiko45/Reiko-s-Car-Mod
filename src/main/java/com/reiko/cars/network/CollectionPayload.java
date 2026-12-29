package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.logbook.CarRegister;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server to client: opens a list of cars: all of the reader's own, or those whose keys hang on a key rack.
 *
 * @param rack where the key rack is, if it's one
 * @param owner whose rack it is
 * @param mine whether it's the reader's to say who can use it
 * @param shared whether anybody can
 */
public record CollectionPayload(Optional<BlockPos> rack, String owner, boolean mine, boolean shared, List<Row> rows) implements CustomPacketPayload {
    public static final int MOST = 100;

    /**
     * A car, or for a rack, a hook that has a key on it or had.
     *
     * @param hook which hook, or -1 when it isn't a rack
     * @param here whether its key's on the hook
     * @param taker who took the key, or "" when nobody has
     * @param vehicle what the key's for (a translation key), and {@code color} the color of its fob
     * @param car the car it fits, if it's out in the world
     */
    public record Row(int hook, boolean here, String taker, String vehicle, int color, Optional<CarRegister.Entry> car) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Row> STREAM_CODEC = StreamCodec.of((buf, row) -> {
            buf.writeVarInt(row.hook + 1);
            buf.writeBoolean(row.here);
            buf.writeUtf(row.taker);
            buf.writeUtf(row.vehicle);
            buf.writeInt(row.color);
            buf.writeOptional(row.car, (to, entry) -> CarRegister.Entry.STREAM_CODEC.encode(to, entry));
        }, buf -> new Row(buf.readVarInt() - 1, buf.readBoolean(), buf.readUtf(), buf.readUtf(), buf.readInt(), buf.readOptional(from -> CarRegister.Entry.STREAM_CODEC.decode(from))));

        public static Row of(CarRegister.Entry entry) {
            return new Row(-1, false, "", "entity.reikocars." + entry.type().id(), entry.color(), Optional.of(entry));
        }
    }

    public static final Type<CollectionPayload> TYPE = new Type<>(ReikoCars.id("collection"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CollectionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(BlockPos.STREAM_CODEC), CollectionPayload::rack,
            ByteBufCodecs.STRING_UTF8, CollectionPayload::owner,
            ByteBufCodecs.BOOL, CollectionPayload::mine,
            ByteBufCodecs.BOOL, CollectionPayload::shared,
            Row.STREAM_CODEC.apply(ByteBufCodecs.list(MOST)), CollectionPayload::rows,
            CollectionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
