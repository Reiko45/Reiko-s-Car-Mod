package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.logbook.Logbook;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.util.ByIdMap;

/**
 * Client to server: a button in a logbook, on the list of somebody's cars or on a key rack's.
 *
 * @param rack the key rack it's on, if it's on one
 * @param hook which of its hooks, or -1
 * @param car the car
 * @param text the note, for {@link Action#NOTE}
 */
public record CollectionActionPayload(Action action, Optional<BlockPos> rack, int hook, UUID car, String text) implements CustomPacketPayload {
    public enum Action {
        /** Open its logbook; write a note in it; go back to the list. */
        READ, NOTE, LIST,
        /** Flash its lights; bring it down off a storage lift. */
        FLASH, LOWER,
        /** Take its key off the hook; say whether everybody can use the rack. */
        TAKE, SHARE;

        static final StreamCodec<ByteBuf, Action> STREAM_CODEC = ByteBufCodecs.idMapper(ByIdMap.continuous(Action::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO), Action::ordinal);
    }

    public static final Type<CollectionActionPayload> TYPE = new Type<>(ReikoCars.id("collection_action"));
    public static final StreamCodec<ByteBuf, CollectionActionPayload> STREAM_CODEC = StreamCodec.composite(
            Action.STREAM_CODEC, CollectionActionPayload::action,
            ByteBufCodecs.optional(BlockPos.STREAM_CODEC), CollectionActionPayload::rack,
            ByteBufCodecs.VAR_INT, CollectionActionPayload::hook,
            UUIDUtil.STREAM_CODEC, CollectionActionPayload::car,
            ByteBufCodecs.stringUtf8(Logbook.LONGEST_NOTE * 4), CollectionActionPayload::text,
            CollectionActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
