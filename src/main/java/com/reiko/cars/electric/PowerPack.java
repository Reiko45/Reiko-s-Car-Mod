package com.reiko.cars.electric;

import com.reiko.cars.car.FuelType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import org.jetbrains.annotations.Nullable;

/**
 * What a car's battery pack holds, how hard it can push, and how fast it can be filled. A sealed one is what it is. One built up out of
 * modules is whatever's been put in it: each holds so much, gives so much and takes so much, and they're wired one after another, so
 * unless what looks after them can work each by itself, none does any more than the worst of them.
 */
public final class PowerPack {
    /** MJ a tick a sealed pack can be filled with, for each ten thousand MJ it holds. */
    private static final double SEALED = 8.0;
    /** What a pack with nothing to cool it can be filled at, as a share of what one that's kept cold can. */
    private static final double WARM = 0.6;

    /** How many modules there's room for (none, in a sealed one), and how many there are. */
    public final int room;
    public final int modules;
    /** Whether there's something in it looking after the modules. */
    public final boolean managed;
    /** The MJ it holds. */
    public final double holds;
    /** The most horsepower it can give: a sealed pack never minds. */
    public final double push;
    /** The most MJ a tick it can be charged with, before it's nearly full. */
    public final double fill;
    /** The module that's holding the others back, or null if none is. */
    @Nullable
    public final PartSlot worst;

    private final Build build;
    private final boolean alone;

    /** What's where the fuel tank goes in {@code build}, or null if that's not a battery pack. */
    @Nullable
    public static PowerPack of(Build build) {
        Fitted pack = build.get(PartSlot.FUEL_TANK);
        return pack == null || !pack.part().isPack() ? null : new PowerPack(build, pack.part());
    }

    private PowerPack(Build build, CustomPart pack) {
        this.build = build;
        this.room = (int) pack.stat("modules");
        CustomPart manager = build.part(PartSlot.PACK_MANAGER);
        this.managed = manager != null;
        // (With no manager it won't run, but what's in it doesn't leak away while somebody's changing that for a better one.)
        this.alone = manager == null || manager.stat("alone") > 0.0F;
        if (room <= 0) {
            this.modules = 0;
            this.holds = pack.stat("tank") * FuelType.ELECTRIC.bucketEnergy;
            this.push = Double.MAX_VALUE;
            this.fill = SEALED * pack.stat("tank");
            this.worst = null;
            return;
        }
        int count = 0;
        double[] sum = new double[3];
        double[] least = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
        PartSlot slowest = null;
        for (PartSlot slot : PartSlot.MODULES) {
            Fitted module = build.get(slot);
            if (module == null) {
                continue;
            }
            count++;
            for (int i = 0; i < sum.length; i++) {
                double good = module.good(STATS[i]);
                sum[i] += good;
                if (good < least[i] - 1.0E-4) {
                    least[i] = good;
                    slowest = i == 0 ? slot : slowest;
                }
            }
        }
        for (int i = 0; i < sum.length && !alone; i++) {
            sum[i] = count == 0 ? 0.0 : least[i] * count;
        }
        this.modules = count;
        this.holds = sum[0] * FuelType.ELECTRIC.bucketEnergy;
        this.push = sum[1] * (1.0 + stat(manager, "gives"));
        this.fill = sum[2] * (1.0 + stat(manager, "takes")) * (WARM + stat(build.part(PartSlot.PACK_COOLER), "chill"));
        this.worst = alone || count == 0 || total() - sum[0] < 0.05 ? null : slowest;
    }

    private static final String[] STATS = {"store", "push", "fill"};

    private static double stat(@Nullable CustomPart part, String name) {
        return part == null ? 0.0 : part.stat(name);
    }

    /** What its modules would hold if each was let do what it can, in tens of thousands of MJ. */
    private double total() {
        return PartSlot.MODULES.stream().map(build::get).filter(module -> module != null).mapToDouble(module -> module.good("store")).sum();
    }

    /** What share of what's in the pack is in the module in {@code slot}. */
    public double share(PartSlot slot) {
        Fitted module = build.get(slot);
        return module == null || modules == 0 ? 0.0 : alone ? module.good("store") / Math.max(1.0E-6, total()) : 1.0 / modules;
    }

    /** What the module {@code module} holds on its own, in MJ. */
    public static double holds(Fitted module) {
        return module.good("store") * FuelType.ELECTRIC.bucketEnergy;
    }

    /** Whether it's one that's built up out of modules. */
    public boolean isBuilt() {
        return room > 0;
    }
}
