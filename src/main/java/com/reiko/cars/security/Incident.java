package com.reiko.cars.security;

import io.netty.buffer.ByteBuf;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Something somebody did to a parked car that its dashcam saw: when (in game time), what, who (empty if they were never in the picture),
 * and where it was.
 */
public record Incident(long time, Kind kind, String who, BlockPos at) {
    /** What there is to see. */
    public enum Kind {
        /** Pulled at its doors, hit it, stood about by it, picked its lock (or tried), started it without a key, and lifted it or towed it off. */
        TRIED, HIT, LINGERED, PICKED, SLIPPED, HOTWIRED, MOVED;

        public Component text(String who) {
            Component name = who.isEmpty() ? Component.translatable("security.reikocars.somebody") : Component.literal(who);
            return Component.translatable("security.reikocars.incident." + name().toLowerCase(Locale.ROOT), name);
        }

        static Kind of(int index) {
            return values()[Math.floorMod(index, values().length)];
        }
    }

    public static final StreamCodec<ByteBuf, Incident> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, Incident::time,
            ByteBufCodecs.VAR_INT.map(Kind::of, Kind::ordinal), Incident::kind,
            ByteBufCodecs.stringUtf8(64), Incident::who,
            BlockPos.STREAM_CODEC, Incident::at,
            Incident::new);

    public Component text() {
        return kind.text(who);
    }

    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("Time", time);
        tag.putInt("Kind", kind.ordinal());
        tag.putString("Who", who);
        tag.putLong("At", at.asLong());
        return tag;
    }

    static Incident load(CompoundTag tag) {
        return new Incident(tag.getLong("Time"), Kind.of(tag.getInt("Kind")), tag.getString("Who"), BlockPos.of(tag.getLong("At")));
    }
}
