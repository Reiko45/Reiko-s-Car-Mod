package com.reiko.cars.service;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.custom.PartSlot;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

/**
 * What wears out on a custom car besides what {@link com.reiko.cars.car.CarCondition} has: its plugs, its belt, its filters and its brake
 * pads one by one, each from 1 (new) down to 0; what's gone wrong with it; and what its computer's noticed of that. It's kept apart from
 * the car's {@link com.reiko.cars.custom.Build}, but an engine takes its share along when it comes out (see {@link #share}).
 *
 * @param plugs    by cylinder; any past the end are new
 * @param belt     0 once it's snapped, or if there's none on
 * @param pads     by wheel, as {@link PartSlot#BRAKES} has them; any past the end are new
 * @param faults   a bit for each {@link Fault} it has
 * @param coils    a bit for each cylinder whose ignition coil's dead
 * @param codes    a bit for each {@link Code} it's storing, but for misfires
 * @param misfires a bit for each cylinder it's storing a misfire of
 * @param drain    how many turns its oil drain plug's done up; 0 and it's out
 * @param pan      how full the drain pan under it is, 0 to 1; below 0 with none there
 * @param packing  how much of the packing's left in a muffler that somebody's made
 */
public record Service(List<Plug> plugs, float belt, float oilFilter, float airFilter, List<Float> pads, int faults, int coils, int codes, int misfires, int drain,
                      float pan, float packing) {
    /** The most cylinders any engine has, and how many turns a drain plug takes. */
    public static final int CYLINDERS = 16;
    public static final int TIGHT = 3;
    public static final float NO_PAN = -1.0F;
    /** Everything new, and nothing wrong. */
    public static final Service NEW = new Service(List.of(), 1.0F, 1.0F, 1.0F, List.of(), 0, 0, 0, 0, TIGHT, NO_PAN, 1.0F);

    public static final Codec<Service> CODEC = RecordCodecBuilder.create(in -> in.group(
            Plug.CODEC.sizeLimitedListOf(CYLINDERS).optionalFieldOf("plugs", List.of()).forGetter(Service::plugs),
            Codec.FLOAT.optionalFieldOf("belt", 1.0F).forGetter(Service::belt),
            Codec.FLOAT.optionalFieldOf("oil_filter", 1.0F).forGetter(Service::oilFilter),
            Codec.FLOAT.optionalFieldOf("air_filter", 1.0F).forGetter(Service::airFilter),
            Codec.FLOAT.sizeLimitedListOf(4).optionalFieldOf("pads", List.of()).forGetter(Service::pads),
            Codec.INT.optionalFieldOf("faults", 0).forGetter(Service::faults),
            Codec.INT.optionalFieldOf("coils", 0).forGetter(Service::coils),
            Codec.INT.optionalFieldOf("codes", 0).forGetter(Service::codes),
            Codec.INT.optionalFieldOf("misfires", 0).forGetter(Service::misfires),
            Codec.INT.optionalFieldOf("drain", TIGHT).forGetter(Service::drain),
            Codec.FLOAT.optionalFieldOf("pan", NO_PAN).forGetter(Service::pan),
            Codec.FLOAT.optionalFieldOf("packing", 1.0F).forGetter(Service::packing)).apply(in, Service::new));

    private static final StreamCodec<ByteBuf, List<Plug>> PLUGS = Plug.STREAM_CODEC.apply(ByteBufCodecs.list(CYLINDERS));
    private static final StreamCodec<ByteBuf, List<Float>> PADS = ByteBufCodecs.FLOAT.apply(ByteBufCodecs.list(4));
    public static final StreamCodec<ByteBuf, Service> STREAM_CODEC = StreamCodec.of((out, is) -> {
        PLUGS.encode(out, is.plugs);
        out.writeFloat(is.belt).writeFloat(is.oilFilter).writeFloat(is.airFilter);
        PADS.encode(out, is.pads);
        for (int bits : new int[] {is.faults, is.coils, is.codes, is.misfires, is.drain}) {
            ByteBufCodecs.VAR_INT.encode(out, bits);
        }
        out.writeFloat(is.pan).writeFloat(is.packing);
    }, in -> new Service(PLUGS.decode(in), in.readFloat(), in.readFloat(), in.readFloat(), PADS.decode(in), ByteBufCodecs.VAR_INT.decode(in), ByteBufCodecs.VAR_INT.decode(in),
            ByteBufCodecs.VAR_INT.decode(in), ByteBufCodecs.VAR_INT.decode(in), ByteBufCodecs.VAR_INT.decode(in), in.readFloat(), in.readFloat()));

    public Service {
        plugs = trimmed(plugs, Plug.NEW);
        pads = trimmed(pads.stream().map(Service::share).toList(), 1.0F);
        belt = share(belt);
        oilFilter = share(oilFilter);
        airFilter = share(airFilter);
        packing = share(packing);
        drain = Mth.clamp(drain, 0, TIGHT);
        pan = pan < 0.0F || Float.isNaN(pan) ? NO_PAN : Math.min(1.0F, pan);
    }

    private static float share(float n) {
        return Float.isNaN(n) ? 1.0F : Mth.clamp(n, 0.0F, 1.0F);
    }

    private static <T> List<T> trimmed(List<T> list, T fresh) {
        int size = list.size();
        while (size > 0 && list.get(size - 1).equals(fresh)) {
            size--;
        }
        return List.copyOf(list.subList(0, size));
    }

    private static <T> List<T> with(List<T> list, int index, T now, T fresh) {
        List<T> out = new ArrayList<>(list);
        while (out.size() <= index) {
            out.add(fresh);
        }
        out.set(index, now);
        return out;
    }

    /** What there is to go by for a car from before any of this was kept: pads as worn as its brakes were. */
    public static Service asWornAs(com.reiko.cars.car.CarCondition condition) {
        return NEW.withPads(java.util.Collections.nCopies(4, condition.brakes()));
    }

    public boolean isNew() {
        return equals(NEW);
    }

    private static final String TAG = "Service";

    /** Puts {@code is} in {@code tag}, unless there's nothing to say. */
    public static void save(CompoundTag tag, Service is) {
        if (!is.isNew()) {
            CODEC.encodeStart(NbtOps.INSTANCE, is).result().ifPresent(saved -> tag.put(TAG, saved));
        }
    }

    public static Service load(CompoundTag tag) {
        return tag.contains(TAG) ? CODEC.parse(NbtOps.INSTANCE, tag.get(TAG)).resultOrPartial().orElse(NEW) : NEW;
    }

    // ---- one thing at a time ----

    public Plug plug(int cylinder) {
        return cylinder < plugs.size() ? plugs.get(cylinder) : Plug.NEW;
    }

    public float pad(int wheel) {
        return wheel < pads.size() ? pads.get(wheel) : 1.0F;
    }

    public boolean has(Fault fault) {
        return (faults & fault.bit()) != 0;
    }

    public boolean isCoilDead(int cylinder) {
        return (coils & 1 << cylinder) != 0;
    }

    public boolean has(Code code) {
        return (codes & code.bit()) != 0;
    }

    /** Whether there's anything for the check engine light to be on about. (Worn brake pads have a lamp of their own.) */
    public boolean isLit() {
        return (codes & ~Code.BRAKES.bit()) != 0 || misfires != 0;
    }

    public boolean hasPan() {
        return pan >= 0.0F;
    }

    public Service withPlug(int cylinder, Plug plug) {
        return new Service(with(plugs, cylinder, plug, Plug.NEW), belt, oilFilter, airFilter, pads, faults, coils, codes, misfires, drain, pan, packing);
    }

    public Service withPlugs(List<Plug> now) {
        return new Service(now, belt, oilFilter, airFilter, pads, faults, coils, codes, misfires, drain, pan, packing);
    }

    public Service withBelt(float now) {
        return new Service(plugs, now, oilFilter, airFilter, pads, faults, coils, codes, misfires, drain, pan, packing);
    }

    public Service withOilFilter(float now) {
        return new Service(plugs, belt, now, airFilter, pads, faults, coils, codes, misfires, drain, pan, packing);
    }

    public Service withAirFilter(float now) {
        return new Service(plugs, belt, oilFilter, now, pads, faults, coils, codes, misfires, drain, pan, packing);
    }

    public Service withPad(int wheel, float now) {
        return new Service(plugs, belt, oilFilter, airFilter, with(pads, wheel, now, 1.0F), faults, coils, codes, misfires, drain, pan, packing);
    }

    public Service withPads(List<Float> now) {
        return new Service(plugs, belt, oilFilter, airFilter, now, faults, coils, codes, misfires, drain, pan, packing);
    }

    public Service withFault(Fault fault, boolean is) {
        return new Service(plugs, belt, oilFilter, airFilter, pads, is ? faults | fault.bit() : faults & ~fault.bit(), coils, codes, misfires, drain, pan, packing);
    }

    public Service withCoil(int cylinder, boolean dead) {
        return new Service(plugs, belt, oilFilter, airFilter, pads, faults, dead ? coils | 1 << cylinder : coils & ~(1 << cylinder), codes, misfires, drain, pan, packing);
    }

    public Service withCodes(int codes, int misfires) {
        return new Service(plugs, belt, oilFilter, airFilter, pads, faults, coils, codes, misfires, drain, pan, packing);
    }

    public Service withDrain(int turns) {
        return new Service(plugs, belt, oilFilter, airFilter, pads, faults, coils, codes, misfires, turns, pan, packing);
    }

    public Service withPan(float full) {
        return new Service(plugs, belt, oilFilter, airFilter, pads, faults, coils, codes, misfires, drain, full, packing);
    }

    public Service withPacking(float now) {
        return new Service(plugs, belt, oilFilter, airFilter, pads, faults, coils, codes, misfires, drain, pan, now);
    }

    // ---- parts that come off with some of it ----

    /** The faults that are {@code slot}'s part's own, a bit for each. */
    private static int faultsOf(PartSlot slot) {
        int bits = 0;
        for (Fault fault : Fault.ALL) {
            bits |= fault.on == slot && fault != Fault.TERMINALS ? fault.bit() : 0; // (they get a wipe when they're undone)
        }
        return bits;
    }

    /** What of it goes along with the part in {@code slot}: this with everything else new. (Brake pads go by the part's own condition.) */
    public Service share(PartSlot slot) {
        return NEW.gained(slot, this);
    }

    /** With {@code slot}'s part off it: what went along with that is as good as new, for the next one. */
    public Service without(PartSlot slot) {
        Service out = gained(slot, NEW);
        return slot == PartSlot.BATTERY ? out.withFault(Fault.TERMINALS, false) : out;
    }

    /** With a part that has {@code share} with it on in {@code slot}. */
    public Service gained(PartSlot slot, Service share) {
        int own = faultsOf(slot);
        int both = faults & ~own | share.faults & own;
        return switch (slot) {
            case ENGINE -> new Service(share.plugs, share.belt, share.oilFilter, airFilter, pads, both, share.coils, codes, misfires, share.drain, pan, packing);
            case INTAKE -> withAirFilter(share.airFilter);
            case MUFFLER -> withPacking(share.packing);
            default -> own == 0 ? this : new Service(plugs, belt, oilFilter, airFilter, pads, both, coils, codes, misfires, drain, pan, packing);
        };
    }
}
