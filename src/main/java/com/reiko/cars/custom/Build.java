package com.reiko.cars.custom;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.reiko.cars.paint.Paint;
import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.Nullable;

/**
 * Everything fitted to a custom car's frame, slot by slot, and what's been done to the car with a welder; or everything in an
 * engine's block. It never changes: fitting a part makes a new one.
 */
public final class Build {
    public static final Build EMPTY = new Build(new EnumMap<>(PartSlot.class), Metalwork.NONE);

    private static final Codec<PartSlot> SLOT = Codec.STRING.comapFlatMap(id -> Arrays.stream(PartSlot.values()).filter(slot -> slot.id().equals(id)).findFirst()
            .map(DataResult::success).orElseGet(() -> DataResult.error(() -> "No place on a custom car called " + id)), PartSlot::id);

    /** What's in an engine: parts with nothing in them. */
    static final Codec<Build> INNER_CODEC = Codec.unboundedMap(SLOT, Fitted.INNER_CODEC).xmap(Build::of, build -> build.parts);
    static final StreamCodec<ByteBuf, Build> INNER_STREAM_CODEC = streamed(Fitted.INNER_STREAM_CODEC);

    /** What the cutting and welding done to the car is saved as, among its parts. */
    static final String METALWORK = "metalwork";

    public static final Codec<Build> CODEC = new Codec<>() {
        private final Codec<Build> parts = Codec.unboundedMap(SLOT, Fitted.CODEC).xmap(Build::of, build -> build.parts);

        @Override
        public <T> DataResult<T> encode(Build build, DynamicOps<T> ops, T prefix) {
            DataResult<T> out = parts.encode(build, ops, prefix);
            return build.work.isNone() ? out : out.flatMap(map -> Metalwork.CODEC.encodeStart(ops, build.work).flatMap(work -> ops.mergeToMap(map, ops.createString(METALWORK), work)));
        }

        @Override
        public <T> DataResult<Pair<Build, T>> decode(DynamicOps<T> ops, T input) {
            Metalwork work = ops.get(input, METALWORK).result().flatMap(saved -> Metalwork.CODEC.parse(ops, saved).result()).orElse(Metalwork.NONE);
            return parts.decode(ops, ops.remove(input, METALWORK)).map(read -> read.mapFirst(build -> build.withWork(work)));
        }
    };
    public static final StreamCodec<ByteBuf, Build> STREAM_CODEC = StreamCodec.composite(streamed(Fitted.STREAM_CODEC), build -> build,
            Metalwork.STREAM_CODEC, Build::work, Build::withWork);

    private static StreamCodec<ByteBuf, Build> streamed(StreamCodec<ByteBuf, Fitted> parts) {
        return ByteBufCodecs.<ByteBuf, PartSlot, Fitted, Map<PartSlot, Fitted>>map(size -> new EnumMap<>(PartSlot.class),
                ByteBufCodecs.VAR_INT.map(index -> PartSlot.values()[Math.floorMod(index, PartSlot.values().length)], PartSlot::ordinal), parts)
                .map(Build::of, build -> new EnumMap<>(build.parts));
    }

    private final EnumMap<PartSlot, Fitted> parts;
    private final Metalwork work;
    private final int hash;

    private Build(EnumMap<PartSlot, Fitted> parts, Metalwork work) {
        this.parts = parts;
        this.work = work;
        this.hash = work == Metalwork.NONE ? parts.hashCode() : parts.hashCode() * 31 + work.hashCode();
    }

    private static Build of(EnumMap<PartSlot, Fitted> own, Metalwork work) {
        return own.isEmpty() && work.isNone() ? EMPTY : new Build(own, work.isNone() ? Metalwork.NONE : work);
    }

    /** What's in {@code parts}, less anything that's in the wrong sort of slot. */
    public static Build of(Map<PartSlot, Fitted> parts) {
        EnumMap<PartSlot, Fitted> own = new EnumMap<>(PartSlot.class);
        parts.forEach((slot, fitted) -> {
            if (fitted.part().kind() == slot.kind) {
                own.put(slot, fitted);
            }
        });
        return of(own, Metalwork.NONE);
    }

    /** What's been done to the car itself with a grinder and a welder. */
    public Metalwork work() {
        return work;
    }

    public Build withWork(Metalwork work) {
        return work.equals(this.work) ? this : of(new EnumMap<>(parts), work);
    }

    @Nullable
    public Fitted get(PartSlot slot) {
        return parts.get(slot);
    }

    /** The part in {@code slot}, or null. */
    @Nullable
    public CustomPart part(PartSlot slot) {
        Fitted fitted = parts.get(slot);
        return fitted == null ? null : fitted.part();
    }

    public boolean has(PartSlot slot) {
        return parts.containsKey(slot);
    }

    /** Whether the part in {@code slot} is the one called {@code id}. */
    public boolean has(PartSlot slot, String id) {
        CustomPart part = part(slot);
        return part != null && part.is(id);
    }

    /** Whether there's nothing fitted. (Its frame may still have been cut about.) */
    public boolean isEmpty() {
        return parts.isEmpty();
    }

    public int size() {
        return parts.size();
    }

    public Set<PartSlot> slots() {
        return Collections.unmodifiableSet(parts.keySet());
    }

    public Collection<Fitted> fitted() {
        return Collections.unmodifiableCollection(parts.values());
    }

    public Build with(PartSlot slot, Fitted fitted) {
        return change(own -> own.put(slot, fitted));
    }

    public Build without(PartSlot slot) {
        return change(own -> own.remove(slot));
    }

    /** With every part's bolts tight, those in the engine too. */
    public Build tightened() {
        return change(own -> own.replaceAll((slot, fitted) -> fitted.withInside(fitted.inside().tightened()).withBolts(slot.kind.bolts)));
    }

    /** With no bolts done up at all: as good as a list of parts. */
    Build untightened() {
        return change(own -> own.replaceAll((slot, fitted) -> fitted.withInside(fitted.inside().untightened()).withBolts(0)));
    }

    /** With everything {@link #isBodywork painted with the car} in {@code paint}, finish and all. */
    public Build painted(int paint) {
        return change(own -> own.replaceAll((slot, fitted) -> isBodywork(slot, fitted) ? fitted.withColor(paint) : fitted));
    }

    /** With all that in the color {@code rgb}, each part keeping its own finish. */
    public Build recolored(int rgb) {
        return change(own -> own.replaceAll((slot, fitted) -> isBodywork(slot, fitted) ? fitted.withColor(Paint.recolored(fitted.color(), rgb)) : fitted));
    }

    /**
     * Whether painting the whole car paints the part in {@code slot}: not if it's too rusty to take it, nor the engine, which has a color
     * of its own, nor what lights up, which keeps its light's, nor what's inside; nor a weave that's there to be seen.
     */
    private static boolean isBodywork(PartSlot slot, Fitted fitted) {
        return slot != PartSlot.ENGINE && !fitted.part().isLight() && fitted.rust() == Rust.CLEAN && !fitted.isWoven() && !isOwnColor(slot, fitted.part().isBike());
    }

    /** Whether what's in {@code slot} is inside, and keeps the color it was given when the car's painted. (A motorcycle's guards are outside.) */
    public static boolean isOwnColor(PartSlot slot, boolean bike) {
        return slot == PartSlot.ROLL_CAGE && !bike || slot == PartSlot.CHARM || slot == PartSlot.PUMPS || slot.isHome();
    }

    /** With everything off the Parts Bench: nobody's name on any of it, nor on what's in its engine. */
    Build unsigned() {
        return change(own -> own.replaceAll((slot, fitted) -> fitted.withInside(fitted.inside().unsigned()).withCraft(Craft.NONE)));
    }

    /** With no rust on any of it, nor in its engine. */
    public Build clean() {
        return scrubbed(Rust.CLEAN);
    }

    /** With nothing in its gearbox worn, nothing in its engine's computer but what somebody set, and its wheels pointing the way they were set to. */
    Build unworn() {
        return change(own -> own.replaceAll((slot, fitted) -> fitted.withInside(fitted.inside().unworn()).withTune(fitted.tune().asPlan()).withAlign(fitted.align().straightened())
                .withSetting(slot == PartSlot.CLUTCH || slot == PartSlot.SYNCHROS ? 0 : fitted.setting())));
    }

    /** With no more rust than {@code most} on any of it, or in its engine. */
    Build scrubbed(int most) {
        return worstRust() <= most ? this : change(own -> own.replaceAll((slot, fitted) -> fitted.scrubbed(most)));
    }

    /** How rusty the rustiest of it is. */
    int worstRust() {
        int worst = Rust.CLEAN;
        for (Fitted fitted : parts.values()) {
            worst = Math.max(worst, fitted.worstRust());
        }
        return worst;
    }

    /** How many of its parts are rusty, or grimy (or have something in them that is). */
    public int rusty() {
        return (int) parts.values().stream().filter(fitted -> fitted.worstRust() > Rust.CLEAN).count();
    }

    private Build change(Consumer<EnumMap<PartSlot, Fitted>> change) {
        EnumMap<PartSlot, Fitted> own = new EnumMap<>(PartSlot.class);
        own.putAll(parts);
        change.accept(own);
        return of(own, work);
    }

    /** Whether there's a closed roof over the seats. */
    public boolean isCovered() {
        CustomPart roof = part(PartSlot.ROOF);
        return roof != null && !roof.isOpenRoof();
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Build build && hash == build.hash && parts.equals(build.parts) && work.equals(build.work);
    }

    @Override
    public int hashCode() {
        return hash;
    }

    @Override
    public String toString() {
        return work.isNone() ? parts.toString() : parts + " " + work;
    }
}
