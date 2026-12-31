package com.reiko.cars.wiring;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.Nullable;

/**
 * How a custom car's wired up: its circuits, one to each place in its fuse box, and what's written by its switches. It's kept apart from
 * the car's {@link com.reiko.cars.custom.Build}: a fuse box can come off and a bigger one go on with everything still joined up behind it.
 *
 * @param springs the switches that spring back, a bit for each: they're only on while they're held
 * @param names   what's written by each switch, empty for what it works
 */
public record Wiring(List<Circuit> circuits, int springs, List<String> names) {
    public static final int CIRCUITS = 12;
    public static final int NAME_LENGTH = 12;
    public static final Wiring NONE = new Wiring(List.of(), 0, List.of());

    public static final Codec<Wiring> CODEC = RecordCodecBuilder.create(in -> in.group(
            Circuit.CODEC.sizeLimitedListOf(CIRCUITS).optionalFieldOf("circuits", List.of()).forGetter(Wiring::circuits),
            Codec.INT.optionalFieldOf("springs", 0).forGetter(Wiring::springs),
            Codec.string(0, NAME_LENGTH).sizeLimitedListOf(Source.SWITCHES).optionalFieldOf("names", List.of()).forGetter(Wiring::names)).apply(in, Wiring::new));

    public static final StreamCodec<ByteBuf, Wiring> STREAM_CODEC = StreamCodec.composite(
            Circuit.STREAM_CODEC.apply(ByteBufCodecs.list(CIRCUITS)), Wiring::circuits,
            ByteBufCodecs.VAR_INT, Wiring::springs,
            ByteBufCodecs.stringUtf8(NAME_LENGTH * 4).apply(ByteBufCodecs.list(Source.SWITCHES)), Wiring::names,
            Wiring::new);

    public Wiring {
        circuits = trimmed(circuits, Circuit.EMPTY::equals);
        names = trimmed(names, String::isEmpty);
    }

    private static <T> List<T> trimmed(List<T> list, java.util.function.Predicate<T> blank) {
        int size = list.size();
        while (size > 0 && blank.test(list.get(size - 1))) {
            size--;
        }
        return List.copyOf(list.subList(0, size));
    }

    public boolean isNone() {
        return circuits.isEmpty() && springs == 0 && names.isEmpty();
    }

    public Circuit circuit(int index) {
        return index < circuits.size() ? circuits.get(index) : Circuit.EMPTY;
    }

    public Wiring with(int index, Circuit circuit) {
        List<Circuit> out = new ArrayList<>(circuits);
        while (out.size() <= index) {
            out.add(Circuit.EMPTY);
        }
        out.set(index, circuit.isEmpty() ? Circuit.EMPTY.withColor(circuit.color()) : circuit);
        return new Wiring(out, springs, names);
    }

    /** Whether switch {@code index} springs back when it's let go. */
    public boolean springs(int index) {
        return (springs & 1 << index) != 0;
    }

    public Wiring withSpring(int index, boolean spring) {
        return new Wiring(circuits, spring ? springs | 1 << index : springs & ~(1 << index), names);
    }

    public String name(int index) {
        return index < names.size() ? names.get(index) : "";
    }

    public Wiring withName(int index, String name) {
        List<String> out = new ArrayList<>(names);
        while (out.size() <= index) {
            out.add("");
        }
        out.set(index, name.length() > NAME_LENGTH ? name.substring(0, NAME_LENGTH) : name);
        return new Wiring(circuits, springs, out);
    }

    /** What to call switch {@code index} on {@code car}: what somebody's written by it, or the first thing it works. */
    public Component label(CustomCar car, int index) {
        String name = name(index);
        if (!name.isEmpty()) {
            return Component.literal(name);
        }
        Device first = first(car, Source.ALL[index]);
        return first == null ? Component.translatable("wiring.reikocars.spare") : first.shortName();
    }

    /** The first thing on {@code car} that {@code source} works, or null. */
    @Nullable
    public Device first(CustomCar car, Source source) {
        int box = box(car);
        for (int i = 0; i < Math.min(box, circuits.size()); i++) {
            Circuit circuit = circuits.get(i);
            if (circuit.source() == source) {
                for (Device device : Device.ALL) {
                    if (circuit.works(device) && device.isOn(car)) {
                        return device;
                    }
                }
            }
        }
        return null;
    }

    /** Whether {@code device} is on some circuit of {@code car}'s fuse box that's all there, on or not: then it does what that says. */
    public boolean runs(CustomCar car, Device device) {
        int box = box(car);
        for (int i = 0; i < Math.min(box, circuits.size()); i++) {
            if (circuits.get(i).works(device) && circuits.get(i).isLive()) {
                return true;
            }
        }
        return false;
    }

    /** The same, on one that {@code source} turns on. */
    public boolean runs(CustomCar car, Device device, Source source) {
        int box = box(car);
        for (int i = 0; i < Math.min(box, circuits.size()); i++) {
            if (circuits.get(i).source() == source && circuits.get(i).works(device) && circuits.get(i).isLive()) {
                return true;
            }
        }
        return false;
    }

    // ---- the box, and the panel ----

    /** How many circuits {@code car}'s fuse box takes: none, without one. */
    public static int box(CustomCar car) {
        CustomPart box = car.build().part(PartSlot.FUSE_BOX);
        return box == null ? 0 : Math.min(CIRCUITS, (int) box.stat("circuits"));
    }

    /** Whether that has breakers, which trip and are reset, rather than fuses. */
    public static boolean hasBreakers(CustomCar car) {
        CustomPart box = car.build().part(PartSlot.FUSE_BOX);
        return box != null && box.stat("breakers") > 0.0F;
    }

    /** How many switches {@code car} has: on its panel, or on a dashboard of somebody's own, whichever has more. (They're the same ones, on both.) */
    public static int switches(CustomCar car) {
        return Math.min(Source.SWITCHES, Math.max(switches(car.build().part(PartSlot.SWITCH_PANEL)), switches(car.build().part(PartSlot.DASHBOARD))));
    }

    private static int switches(@Nullable CustomPart part) {
        return part == null ? 0 : (int) part.stat("switches");
    }

    /** Whether {@code car} has {@code source}: every one has the rest, but a panel only has so many switches. */
    public static boolean has(CustomCar car, Source source) {
        return !source.isSwitch() || source.ordinal() < switches(car);
    }
}
