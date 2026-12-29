package com.reiko.cars.tune;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Engines;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

/**
 * What's in an engine computer, which keeps it when it's off the car: the sort of engine it's set up for ({@link Engines#family}, or nothing for
 * none yet), its fuel and spark maps, the boost it asks for, where it cuts the revs and where it holds them for a launch, which pins the
 * engine's wires are on, the cells it's heard the engine knock in, and the last few engines it's seen go.
 *
 * @param fuel    steps richer than the factory's
 * @param spark   degrees earlier than the factory's
 * @param boost   how much more boost than the blower came set to, in hundredths
 * @param limit   how much further than the engine's own redline it lets it turn, in hundredths: less than nothing for not as far
 * @param launch  the revs it's held at with the clutch in and the car standing, in hundredths of the redline; 0 for off
 * @param wires   the pin each {@link Lead} is on, or {@link Harness#LOOSE}
 * @param heard   a bit for each cell of the maps
 */
public record EngineTune(String engine, Table fuel, Table spark, int boost, int limit, int launch, List<Integer> wires, long heard, List<Failure> failures) {
    /** One as it comes out of its box. */
    public static final EngineTune NEW = new EngineTune("", Table.FACTORY, Table.FACTORY, 0, 0, 0, Harness.UNWIRED, 0L, List.of());
    /** The furthest boost and revs go either way, whatever computer it is, and what a launch can be held at. */
    public static final int LEAST_BOOST = -60;
    public static final int LEAST_LIMIT = -40;
    public static final int LEAST_LAUNCH = 30;
    public static final int MOST_LAUNCH = 95;
    /** The longest an engine's name can be: anything more isn't one. */
    private static final int LONGEST = 64;
    /** How many engines it remembers. */
    private static final int REMEMBERS = 4;

    /** The last moment of an engine: what let go, why, and what its computer had written down just then. */
    public record Failure(String cause, String part, int rpm, float psi, float mixture, int degrees, float knock) {
        static final Codec<Failure> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("cause").forGetter(Failure::cause),
                Codec.STRING.optionalFieldOf("part", "").forGetter(Failure::part),
                Codec.INT.fieldOf("rpm").forGetter(Failure::rpm),
                Codec.FLOAT.optionalFieldOf("psi", 0.0F).forGetter(Failure::psi),
                Codec.FLOAT.optionalFieldOf("mixture", 0.0F).forGetter(Failure::mixture),
                Codec.INT.optionalFieldOf("degrees", 0).forGetter(Failure::degrees),
                Codec.FLOAT.optionalFieldOf("knock", 0.0F).forGetter(Failure::knock)).apply(instance, Failure::new));
        static final StreamCodec<ByteBuf, Failure> STREAM_CODEC = StreamCodec.of((buffer, failure) -> {
            ByteBufCodecs.STRING_UTF8.encode(buffer, failure.cause);
            ByteBufCodecs.STRING_UTF8.encode(buffer, failure.part);
            buffer.writeInt(failure.rpm);
            buffer.writeFloat(failure.psi);
            buffer.writeFloat(failure.mixture);
            buffer.writeInt(failure.degrees);
            buffer.writeFloat(failure.knock);
        }, buffer -> new Failure(ByteBufCodecs.STRING_UTF8.decode(buffer), ByteBufCodecs.STRING_UTF8.decode(buffer), buffer.readInt(), buffer.readFloat(), buffer.readFloat(),
                buffer.readInt(), buffer.readFloat()));
    }

    public static final Codec<EngineTune> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("engine", "").forGetter(EngineTune::engine),
            Table.CODEC.optionalFieldOf("fuel", Table.FACTORY).forGetter(EngineTune::fuel),
            Table.CODEC.optionalFieldOf("spark", Table.FACTORY).forGetter(EngineTune::spark),
            Codec.INT.optionalFieldOf("boost", 0).forGetter(EngineTune::boost),
            Codec.INT.optionalFieldOf("limit", 0).forGetter(EngineTune::limit),
            Codec.INT.optionalFieldOf("launch", 0).forGetter(EngineTune::launch),
            Codec.INT.listOf().optionalFieldOf("wires", Harness.UNWIRED).forGetter(EngineTune::wires),
            Codec.LONG.optionalFieldOf("heard", 0L).forGetter(EngineTune::heard),
            Failure.CODEC.listOf().optionalFieldOf("failures", List.of()).forGetter(EngineTune::failures)).apply(instance, EngineTune::new));

    public static final StreamCodec<ByteBuf, EngineTune> STREAM_CODEC = StreamCodec.of((buffer, tune) -> {
        ByteBufCodecs.STRING_UTF8.encode(buffer, tune.engine);
        Table.STREAM_CODEC.encode(buffer, tune.fuel);
        Table.STREAM_CODEC.encode(buffer, tune.spark);
        buffer.writeShort(tune.boost);
        buffer.writeByte(tune.limit);
        buffer.writeByte(tune.launch);
        tune.wires.forEach(buffer::writeByte);
        buffer.writeLong(tune.heard);
        buffer.writeByte(tune.failures.size());
        tune.failures.forEach(failure -> Failure.STREAM_CODEC.encode(buffer, failure));
    }, buffer -> {
        String engine = ByteBufCodecs.STRING_UTF8.decode(buffer);
        Table fuel = Table.STREAM_CODEC.decode(buffer);
        Table spark = Table.STREAM_CODEC.decode(buffer);
        int boost = buffer.readShort();
        int limit = buffer.readByte();
        int launch = buffer.readByte();
        List<Integer> wires = new ArrayList<>();
        for (int i = 0; i < Harness.PINS; i++) {
            wires.add((int) buffer.readByte());
        }
        long heard = buffer.readLong();
        List<Failure> failures = new ArrayList<>();
        for (int i = Mth.clamp(buffer.readByte(), 0, REMEMBERS); i > 0; i--) {
            failures.add(Failure.STREAM_CODEC.decode(buffer));
        }
        return new EngineTune(engine, fuel, spark, boost, limit, launch, wires, heard, failures);
    });

    public EngineTune {
        engine = engine.length() > LONGEST ? "" : engine;
        boost = Mth.clamp(boost, LEAST_BOOST, 200);
        limit = Mth.clamp(limit, LEAST_LIMIT, 40);
        launch = launch <= 0 ? 0 : Mth.clamp(launch, LEAST_LAUNCH, MOST_LAUNCH);
        List<Integer> on = new ArrayList<>(Harness.UNWIRED);
        for (int i = 0; i < Math.min(wires.size(), Harness.PINS); i++) {
            int pin = wires.get(i);
            on.set(i, pin >= 0 && pin < Harness.PINS && !on.contains(pin) ? pin : Harness.LOOSE); // (one wire to a pin)
        }
        wires = List.copyOf(on);
        failures = List.copyOf(failures.size() > REMEMBERS ? failures.subList(0, REMEMBERS) : failures);
    }

    /** Set up for {@code engine} as the factory would: its own maps, and nothing turned up. The wires stay where they are. */
    public static EngineTune base(EngineTune before, CustomPart engine) {
        return new EngineTune(Engines.family(engine), Table.FACTORY, Table.FACTORY, 0, 0, 0, before.wires, 0L, before.failures);
    }

    /** With these settings and maps, as {@code computer} can manage them; what's been heard is forgotten, for it's another tune now. */
    public EngineTune written(EngineTune from, CustomPart computer) {
        int trims = (int) computer.stat("trims");
        int boosts = (int) computer.stat("boosts");
        return new EngineTune(from.engine, from.fuel.within(trims), from.spark.within(trims), boosts == 0 ? 0 : Math.min(from.boost, boosts),
                Math.min(from.limit, (int) computer.stat("overs")), computer.stat("launches") > 0.0F ? from.launch : 0, wires, 0L, failures);
    }

    public EngineTune withFuel(Table fuel) {
        return new EngineTune(engine, fuel, spark, boost, limit, launch, wires, heard, failures);
    }

    public EngineTune withSpark(Table spark) {
        return new EngineTune(engine, fuel, spark, boost, limit, launch, wires, heard, failures);
    }

    public EngineTune withLimits(int boost, int limit, int launch) {
        return new EngineTune(engine, fuel, spark, boost, limit, launch, wires, heard, failures);
    }

    /** With {@code lead} on {@code pin}, and whatever was there off it; {@link Harness#LOOSE} takes it off. */
    public EngineTune withWire(Lead lead, int pin) {
        List<Integer> on = new ArrayList<>(wires);
        on.replaceAll(at -> at == pin ? Harness.LOOSE : at);
        on.set(lead.ordinal(), pin);
        return withWires(on);
    }

    public EngineTune withWires(List<Integer> wires) {
        return new EngineTune(engine, fuel, spark, boost, limit, launch, wires, heard, failures);
    }

    public EngineTune withHeard(long heard) {
        return new EngineTune(engine, fuel, spark, boost, limit, launch, wires, heard, failures);
    }

    /** With one more engine gone, the latest first. */
    public EngineTune withFailure(Failure failure) {
        List<Failure> all = new ArrayList<>(failures);
        all.addFirst(failure);
        return new EngineTune(engine, fuel, spark, boost, limit, launch, wires, heard, all);
    }

    /** Whether it knocked in that cell since the maps were last written. */
    public boolean heardAt(int cell) {
        return (heard >> cell & 1L) != 0L;
    }

    /** All that somebody did to it, wires too, without what it's been through since: what goes on a blueprint. */
    public EngineTune asPlan() {
        return new EngineTune(engine, fuel, spark, boost, limit, launch, wires, 0L, List.of());
    }

    /** Only what somebody set, without what's happened to it since: what's saved on a laptop. */
    public EngineTune asFile() {
        return new EngineTune(engine, fuel, spark, boost, limit, launch, Harness.UNWIRED, 0L, List.of());
    }
}
