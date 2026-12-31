package com.reiko.cars.cooling;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartKind;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What can be made to a size of your own on a Cooling Bench, and all the ways each can be: a radiator's core is so wide, so tall, so many rows of tubes deep and has
 * so many fins to the inch; a fan's so big across, with so many blades at such a pitch. All of one's sizes are kept in one number, in {@link Fitted#setting}, and a
 * core has how well it's been soldered in there as well. One that's never been on a bench has a 0, and is as it came.
 */
public enum CoolSizes {
    /** A radiator's core: across and up in centimeters, rows of tubes, and fins to the inch. */
    CORE(new Dim("wide", 30.0, 2.5, 23, 9), new Dim("tall", 20.0, 1.5, 28, 9), new Dim("rows", 1.0, 1.0, 6, 1), new Dim("fins", 8.0, 2.0, 8, 3)),
    /** A fan: across in centimeters, its blades, and how far they're twisted, in degrees. */
    FAN(new Dim("across", 20.0, 3.0, 16, 7), new Dim("blades", 4.0, 1.0, 8, 3), new Dim("pitch", 15.0, 3.0, 8, 4)),
    /** The wheel in a water pump: across, in millimeters. */
    IMPELLER(new Dim("across", 50.0, 3.0, 16, 6)),
    /** Hoses: across the inside, in millimeters. */
    HOSE(new Dim("bore", 24.0, 4.0, 8, 3)),
    /** An oil cooler: how many plates high it is, and across, in centimeters. */
    OIL(new Dim("plates", 6.0, 2.0, 16, 6), new Dim("wide", 12.0, 6.0, 4, 1));

    /** One way of measuring something: the smallest there is, how much bigger the next one is, how many there are, and which it comes as. */
    public record Dim(String id, double least, double step, int count, int factory) {
        public double at(int index) {
            return least + step * Mth.clamp(index, 0, count - 1);
        }

        /** The nearest there is to {@code big}. */
        public int nearest(double big) {
            return Mth.clamp((int) Math.round((big - least) / step), 0, count - 1);
        }

        /** The biggest that's no bigger than {@code big}: the smallest there is, if they all are. */
        public int within(double big) {
            return Mth.clamp((int) Math.floor((big - least + 1.0E-6) / step), 0, count - 1);
        }

        private int bits() {
            return 32 - Integer.numberOfLeadingZeros(count - 1);
        }
    }

    /** How well a core's tubes are soldered in: as it came, with some that leak, tight, or as well as anybody could. */
    public enum Solder {
        FACTORY(1.0), LEAKS(0.7), GOOD(1.0), FINE(1.25);

        /** How much pressure it holds, against one that's as it should be. */
        public final double holds;

        Solder(double holds) {
            this.holds = holds;
        }

        public Component displayName() {
            return Component.translatable("cooling.reikocars.solder." + name().toLowerCase(Locale.ROOT));
        }
    }

    public final List<Dim> dims;
    /** Where in the number a core's solder is, and what says that there's a size in it at all. */
    private final int after;

    CoolSizes(Dim... dims) {
        this.dims = List.of(dims);
        int bits = 0;
        for (Dim dim : dims) {
            bits += dim.bits();
        }
        this.after = bits;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** What {@code part} is measured by, or null if it only comes the one way. */
    @Nullable
    public static CoolSizes of(@Nullable CustomPart part) {
        return part == null ? null : switch (part.kind()) {
            case RADIATOR -> part.isRadiatorCore() ? CORE : null;
            case FAN -> FAN;
            case IMPELLER -> IMPELLER;
            case COOLANT_HOSES -> HOSE;
            case OIL_COOLER -> part.stat("wets") > 0.0F ? null : OIL;
            default -> null;
        };
    }

    private int flag() {
        return 1 << (this == CORE ? after + 2 : after);
    }

    public boolean isSet(int setting) {
        return (setting & flag()) != 0;
    }

    /** The biggest number there can be. */
    public int most() {
        return flag() * 2 - 1;
    }

    /** Whether {@code setting} is one there is: a size of each, and nothing else in it. */
    public boolean isRight(int setting) {
        if (setting < 0 || !isSet(setting) || setting > most()) {
            return false;
        }
        for (int i = 0; i < dims.size(); i++) {
            if (raw(setting, i) >= dims.get(i).count) {
                return false;
            }
        }
        return true;
    }

    private int raw(int setting, int dim) {
        int from = 0;
        for (int i = 0; i < dim; i++) {
            from += dims.get(i).bits();
        }
        return setting >> from & (1 << dims.get(dim).bits()) - 1;
    }

    /** Which size {@code setting} has it, along {@code dim}. */
    public int index(int setting, int dim) {
        return isSet(setting) ? Math.min(raw(setting, dim), dims.get(dim).count - 1) : dims.get(dim).factory;
    }

    /** And how big that is. */
    public double at(int setting, int dim) {
        return dims.get(dim).at(index(setting, dim));
    }

    /** {@code setting}, with size number {@code index} along {@code dim}. */
    public int with(int setting, int dim, int index) {
        int[] all = new int[dims.size()];
        for (int i = 0; i < all.length; i++) {
            all[i] = i == dim ? index : index(setting, i);
        }
        return setting(all) | solder(setting).ordinal() << after & flag() - 1;
    }

    /** The number for sizes with those numbers. */
    public int setting(int... indexes) {
        int out = flag();
        int from = 0;
        for (int i = 0; i < dims.size(); i++) {
            out |= Mth.clamp(indexes[i], 0, dims.get(i).count - 1) << from;
            from += dims.get(i).bits();
        }
        return out;
    }

    /** The number for ones as near as there are to those. */
    public int near(double... sizes) {
        int[] indexes = new int[sizes.length];
        for (int i = 0; i < sizes.length; i++) {
            indexes[i] = dims.get(i).nearest(sizes[i]);
        }
        return setting(indexes);
    }

    // ---- how it's soldered ----

    public Solder solder(int setting) {
        return this != CORE || !isSet(setting) ? Solder.FACTORY : Solder.values()[setting >> after & 3];
    }

    public int soldered(int setting, Solder how) {
        return this != CORE ? setting : (isSet(setting) ? setting : with(setting, 0, dims.getFirst().factory)) & ~(3 << after) | how.ordinal() << after;
    }

    /** The same, as if nobody had soldered it yet: what's cut to the same sizes has the same number. */
    public int cut(int setting) {
        return !isSet(setting) ? 0 : this == CORE ? setting & ~(3 << after) : setting;
    }

    // ---- what's in a fan ----

    /** {@code part} made as near as it comes to those sizes. */
    public static Fitted made(Fitted part, double... sizes) {
        CoolSizes how = of(part.part());
        return how == null ? part : part.withSetting(how.near(sizes) | how.solder(part.setting()).ordinal() << how.after & how.flag() - 1);
    }

    /** How big {@code part} is along {@code dim}: an impeller or a fan that's as it came is the size its sort comes in. */
    public static double big(@Nullable Fitted part, int dim) {
        CoolSizes how = part == null ? null : of(part.part());
        return how == null ? 0.0 : big(part.part(), part.setting(), dim);
    }

    public static double big(CustomPart part, int setting, int dim) {
        CoolSizes how = of(part);
        return !how.isSet(setting) && dim == 0 && part.stat("blank") > 0.0F && part.kind() != PartKind.RADIATOR ? part.stat("blank") : how.at(setting, dim);
    }

    /** "57 x 34 cm, 3 rows, 14 fins to the inch", "41 cm, 7 blades at 27°", "68 mm", "19 plates, 24 cm wide". */
    public Component text(CustomPart part, int setting) {
        Object[] sizes = new Object[dims.size()];
        for (int i = 0; i < sizes.length; i++) {
            sizes[i] = tidy(big(part, setting, i));
        }
        return Component.translatable("cooling.reikocars.size." + id(), sizes);
    }

    static String tidy(double x) {
        return x == Math.rint(x) ? Integer.toString((int) x) : String.format(Locale.ROOT, "%.1f", x);
    }
}
