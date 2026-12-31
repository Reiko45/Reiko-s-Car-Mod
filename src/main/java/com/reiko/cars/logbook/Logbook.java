package com.reiko.cars.logbook;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/**
 * What's written in a car's logbook: how far it's been driven, whose it's been, who's driven it and what's happened to it. It goes
 * with the car, wherever that goes: saved with it, and on its item when it's picked up. {@link CarLog} is the one that writes in it.
 *
 * <p>Distances are in blocks, speeds in blocks a tick, money in cents and days are the world's: whoever reads it sees them in their
 * own units.
 *
 * @param blocks how far it's been driven
 * @param totals what's counted up: see {@link Totals}
 * @param owners whose it's been, the first of them first
 * @param drivers who's driven it, and how far
 * @param lines what's happened to it, the oldest first
 */
public record Logbook(double blocks, Totals totals, List<Owner> owners, List<Driver> drivers, List<Line> lines) {
    public static final Logbook BLANK = new Logbook(0.0, Totals.NONE, List.of(), List.of(), List.of());
    /** The most of each there's room for. */
    public static final int MOST_LINES = 100;
    public static final int MOST_OWNERS = 32;
    public static final int MOST_DRIVERS = 24;
    /** The longest note its owner can write in it. */
    public static final int LONGEST_NOTE = 80;

    /**
     * What a car's done, in numbers.
     *
     * @param topSpeed the fastest it's been
     * @param longestTrip the furthest it's been driven without its driver getting out
     * @param bestDrift the most a drift in it has scored
     * @param crashes how many times it's been crashed, and {@code hardest} how fast the worst of them was
     * @param wins races won
     * @param dry times it's run out of fuel
     * @param burned the fuel it's used, in BuildCraft MJ
     */
    public record Totals(float topSpeed, double longestTrip, int bestDrift, int crashes, float hardest, int wins, int dry, double burned) {
        public static final Totals NONE = new Totals(0.0F, 0.0, 0, 0, 0.0F, 0, 0, 0.0);
        public static final Codec<Totals> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.FLOAT.optionalFieldOf("top_speed", 0.0F).forGetter(Totals::topSpeed),
                Codec.DOUBLE.optionalFieldOf("longest_trip", 0.0).forGetter(Totals::longestTrip),
                Codec.INT.optionalFieldOf("best_drift", 0).forGetter(Totals::bestDrift),
                Codec.INT.optionalFieldOf("crashes", 0).forGetter(Totals::crashes),
                Codec.FLOAT.optionalFieldOf("hardest", 0.0F).forGetter(Totals::hardest),
                Codec.INT.optionalFieldOf("wins", 0).forGetter(Totals::wins),
                Codec.INT.optionalFieldOf("dry", 0).forGetter(Totals::dry),
                Codec.DOUBLE.optionalFieldOf("burned", 0.0).forGetter(Totals::burned)
        ).apply(instance, Totals::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Totals> STREAM_CODEC = StreamCodec.of((buf, totals) -> {
            buf.writeFloat(totals.topSpeed);
            buf.writeDouble(totals.longestTrip);
            buf.writeVarInt(totals.bestDrift);
            buf.writeVarInt(totals.crashes);
            buf.writeFloat(totals.hardest);
            buf.writeVarInt(totals.wins);
            buf.writeVarInt(totals.dry);
            buf.writeDouble(totals.burned);
        }, buf -> new Totals(buf.readFloat(), buf.readDouble(), buf.readVarInt(), buf.readVarInt(), buf.readFloat(), buf.readVarInt(), buf.readVarInt(), buf.readDouble()));
    }

    /** How a car came to be somebody's. */
    public enum How implements StringRepresentable {
        /** Built by hand; put on the road new; found as a wreck; or theirs already when its logbook was started. */
        BUILT, NEW, FOUND, ALREADY,
        /** Bought from the last one; taken by a dealer in part exchange; taken back for a car loan; or just handed over. */
        BOUGHT, TRADED, REPOSSESSED, GIVEN;

        public static final StringRepresentable.EnumCodec<How> CODEC = StringRepresentable.fromEnum(How::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** One of its owners: since when, how far it had been driven by then, how they came by it and what they paid (-1 if nobody knows). */
    public record Owner(UUID id, String name, long day, double at, How how, long price) {
        public static final Codec<Owner> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("id").forGetter(Owner::id),
                Codec.STRING.fieldOf("name").forGetter(Owner::name),
                Codec.LONG.fieldOf("day").forGetter(Owner::day),
                Codec.DOUBLE.fieldOf("at").forGetter(Owner::at),
                How.CODEC.optionalFieldOf("how", How.GIVEN).forGetter(Owner::how),
                Codec.LONG.optionalFieldOf("price", -1L).forGetter(Owner::price)
        ).apply(instance, Owner::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Owner> STREAM_CODEC = StreamCodec.of((buf, owner) -> {
            UUIDUtil.STREAM_CODEC.encode(buf, owner.id);
            buf.writeUtf(owner.name);
            buf.writeVarLong(owner.day);
            buf.writeDouble(owner.at);
            buf.writeEnum(owner.how);
            buf.writeLong(owner.price);
        }, buf -> new Owner(UUIDUtil.STREAM_CODEC.decode(buf), buf.readUtf(), buf.readVarLong(), buf.readDouble(), buf.readEnum(How.class), buf.readLong()));
    }

    /** Somebody who's driven it, and how far. */
    public record Driver(String name, double blocks) {
        public static final Codec<Driver> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("name").forGetter(Driver::name),
                Codec.DOUBLE.fieldOf("blocks").forGetter(Driver::blocks)
        ).apply(instance, Driver::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Driver> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Driver::name,
                ByteBufCodecs.DOUBLE, Driver::blocks,
                Driver::new);
    }

    /** What the number on a line is. */
    public enum Unit {
        NONE, SPEED, DISTANCE, MONEY, COUNT
    }

    /**
     * What a line's about: which sort it's under when they're sorted out, and what its number is. How it reads is its translation,
     * {@code log.reikocars.<id>}, given the number, what it's about ({@link Line#what}) and who did it.
     */
    public enum Kind implements StringRepresentable {
        // Whose it is.
        STARTED(Topic.OWNERS), NEW(Topic.OWNERS), FRAME(Topic.OWNERS), FOUND(Topic.OWNERS), BUILT(Topic.OWNERS), RESTORED(Topic.OWNERS),
        BOUGHT(Topic.OWNERS, Unit.MONEY), TRADED(Topic.OWNERS), REPOSSESSED(Topic.OWNERS), GIVEN(Topic.OWNERS),
        RENTED(Topic.OWNERS), IMPOUNDED(Topic.OWNERS), RELEASED(Topic.OWNERS), PLATE(Topic.OWNERS),
        // What's been done to it.
        SERVICE(Topic.WORK), BODYWORK(Topic.WORK), ENGINE(Topic.WORK), PARTS(Topic.WORK, Unit.COUNT), STRIPPED(Topic.WORK, Unit.COUNT), PAINT(Topic.WORK), WRAP(Topic.WORK),
        TUNED(Topic.WORK), WELDED(Topic.WORK), DYNO(Topic.WORK, Unit.COUNT),
        // What it's been through.
        BROKEN_INTO(Topic.ROAD), STOLEN(Topic.ROAD),
        CRASH(Topic.ROAD, Unit.SPEED), FLATTENED(Topic.ROAD), BLOWN(Topic.ROAD), BROKE(Topic.ROAD), SNAPPED(Topic.ROAD), RACE(Topic.ROAD), DRIFT(Topic.ROAD, Unit.COUNT), MILES(Topic.ROAD, Unit.DISTANCE), VALET(Topic.ROAD),
        // What its owner's written in it.
        NOTE(Topic.NOTES);

        public static final StringRepresentable.EnumCodec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);

        public final Topic topic;
        public final Unit unit;

        Kind(Topic topic) {
            this(topic, Unit.NONE);
        }

        Kind(Topic topic, Unit unit) {
            this.topic = topic;
            this.unit = unit;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        /** Whether it's the first to go when there's no room left for another line. */
        boolean isSmall() {
            return this == PARTS || this == STRIPPED || this == PAINT || this == DRIFT || this == CRASH || this == TUNED || this == PLATE || this == RENTED || this == VALET;
        }
    }

    /** What sort of thing lines are about. */
    public enum Topic {
        OWNERS, WORK, ROAD, NOTES;

        public Component title() {
            return Component.translatable("gui.reikocars.logbook.topic." + name().toLowerCase(Locale.ROOT));
        }
    }

    /**
     * Something that happened.
     *
     * @param day the world's day it was on
     * @param at how far it had been driven by then
     * @param what what it's about: a part, a job, a color, somebody else
     * @param who who did it, or ""
     * @param number how fast, how far, how much or how many (see {@link Kind#unit}), or -1 if that isn't known
     */
    public record Line(long day, double at, Kind kind, Component what, String who, double number) {
        public static final Codec<Line> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.LONG.fieldOf("day").forGetter(Line::day),
                Codec.DOUBLE.fieldOf("at").forGetter(Line::at),
                Kind.CODEC.fieldOf("kind").forGetter(Line::kind),
                ComponentSerialization.CODEC.optionalFieldOf("what", Component.empty()).forGetter(Line::what),
                Codec.STRING.optionalFieldOf("who", "").forGetter(Line::who),
                Codec.DOUBLE.optionalFieldOf("number", -1.0).forGetter(Line::number)
        ).apply(instance, Line::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Line> STREAM_CODEC = StreamCodec.of((buf, line) -> {
            buf.writeVarLong(line.day);
            buf.writeDouble(line.at);
            buf.writeEnum(line.kind);
            ComponentSerialization.STREAM_CODEC.encode(buf, line.what);
            buf.writeUtf(line.who);
            buf.writeDouble(line.number);
        }, buf -> new Line(buf.readVarLong(), buf.readDouble(), buf.readEnum(Kind.class), ComponentSerialization.STREAM_CODEC.decode(buf), buf.readUtf(), buf.readDouble()));
    }

    public static final Codec<Logbook> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.DOUBLE.optionalFieldOf("blocks", 0.0).forGetter(Logbook::blocks),
            Totals.CODEC.optionalFieldOf("totals", Totals.NONE).forGetter(Logbook::totals),
            Owner.CODEC.listOf().optionalFieldOf("owners", List.of()).forGetter(Logbook::owners),
            Driver.CODEC.listOf().optionalFieldOf("drivers", List.of()).forGetter(Logbook::drivers),
            Line.CODEC.listOf().optionalFieldOf("lines", List.of()).forGetter(Logbook::lines)
    ).apply(instance, Logbook::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, Logbook> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, Logbook::blocks,
            Totals.STREAM_CODEC, Logbook::totals,
            Owner.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_OWNERS)), Logbook::owners,
            Driver.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_DRIVERS)), Logbook::drivers,
            Line.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_LINES)), Logbook::lines,
            Logbook::new);

    public Logbook {
        owners = List.copyOf(owners);
        drivers = List.copyOf(drivers);
        lines = List.copyOf(lines);
    }

    /** Whether there's nothing in it worth keeping: a car nobody's driven or done anything to since it was put down. */
    public boolean isBlank() {
        return blocks < 1.0 && owners.size() <= 1 && lines.size() <= 1 && totals.equals(Totals.NONE);
    }
}
