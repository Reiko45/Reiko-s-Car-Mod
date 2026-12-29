package com.reiko.cars.service;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.registry.ModItems;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;

/** What's screwed into one cylinder: a spark plug (or in a diesel a glow plug), and what's left of it, 1 down to 0. */
public record Plug(Kind kind, float life) {
    public enum Kind implements StringRepresentable {
        /** The ordinary sort; in a diesel, a glow plug. */
        STOCK("stock", 1.0F),
        IRIDIUM("iridium", 3.0F),
        /** Nothing: it's been taken out. */
        NONE("none", 1.0F);

        public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
        private static final Kind[] ALL = values();
        private final String name;
        /** How many times as long as an ordinary one it lasts. */
        final float lasts;

        Kind(String name, float lasts) {
            this.name = name;
            this.lasts = lasts;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    /** One that's as good as new, and none at all. */
    public static final Plug NEW = new Plug(Kind.STOCK, 1.0F);
    public static final Plug NONE = new Plug(Kind.NONE, 0.0F);
    /** Below this it misses now and then. */
    public static final float WEAK = 0.15F;

    public static final Codec<Plug> CODEC = RecordCodecBuilder.create(in -> in.group(
            Kind.CODEC.optionalFieldOf("kind", Kind.STOCK).forGetter(Plug::kind),
            Codec.FLOAT.optionalFieldOf("life", 1.0F).forGetter(Plug::life)).apply(in, Plug::new));

    public static final StreamCodec<ByteBuf, Plug> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT.map(i -> Kind.ALL[Mth.clamp(i, 0, Kind.ALL.length - 1)], Kind::ordinal), Plug::kind,
            ByteBufCodecs.FLOAT, Plug::life,
            Plug::new);

    public Plug {
        life = kind == Kind.NONE || Float.isNaN(life) ? 0.0F : Mth.clamp(life, 0.0F, 1.0F);
    }

    public boolean isIn() {
        return kind != Kind.NONE;
    }

    /** Whether it never sparks (or glows), and whether it sometimes doesn't. */
    public boolean isDead() {
        return life <= 0.0F;
    }

    public boolean isWeak() {
        return life > 0.0F && life < WEAK;
    }

    public Plug worn(double by) {
        return isIn() ? new Plug(kind, (float) (life - by / kind.lasts)) : this;
    }

    /** What it is in the hand. */
    public Item item(boolean diesel) {
        return kind == Kind.IRIDIUM ? ModItems.IRIDIUM_SPARK_PLUG.get() : diesel ? ModItems.GLOW_PLUG.get() : ModItems.SPARK_PLUG.get();
    }
}
