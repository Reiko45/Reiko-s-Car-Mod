package com.reiko.cars.custom;

import com.reiko.cars.mufflers.MufflerDesign;
import com.reiko.cars.mufflers.MufflerDesign.Packing;
import com.reiko.cars.mufflers.MufflerFlow;
import com.reiko.cars.mufflers.MufflerPreset;
import com.reiko.cars.service.Service;
import com.reiko.cars.sound.Muffling;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/** Mufflers that somebody's made themselves, on a car: how much of its engine goes through each, what that costs it, and how much of the packing's left. */
public final class MufflerPipes {
    /** How much more goes through one with something blowing into the engine. */
    private static final double BLOWN = 1.5;
    /** How fast an engine turns out on the road, as a share of where it's at its best; and how near that note counts as swallowing it. */
    public static final double CRUISE = 0.4;
    private static final double SPOT_ON = 0.08;
    /** A gain that's smaller than this isn't worth a wider pipe. */
    private static final double WORTH = 0.002;
    /** And nor is one that's this many decibels louder. */
    private static final float LOUDER = 1.5F;
    private static final Map<String, MufflerDesign> READY = new ConcurrentHashMap<>();

    private MufflerPipes() {
    }

    /** What the muffler on {@code build} is, or null if it hasn't one that anybody drew up. */
    @Nullable
    public static MufflerDesign of(Build build) {
        CustomPart part = build.part(PartSlot.MUFFLER);
        return part != null && part.design() instanceof MufflerDesign design ? design : null;
    }

    /** How many pipes there are out of the back of {@code exhaust}, with a muffler on each. */
    public static int count(@Nullable CustomPart exhaust) {
        return exhaust == null || exhaust.stat("split") <= 0.0F ? 1 : exhaust.is("exhaust_quad_stacks") ? 4 : 2;
    }

    /** What {@code design} does for {@code engine} with {@code exhaust} in front of it. */
    public static MufflerFlow flow(MufflerDesign design, CustomPart engine, @Nullable CustomPart exhaust, boolean blown) {
        return new MufflerFlow(design, engine.stat("litres", 2.0F) / count(exhaust), blown ? BLOWN : 1.0);
    }

    /** What the muffler on {@code build} adds to what its engine makes, or takes away: for one of somebody's own, that goes by how big the engine is. */
    static double power(Build build, @Nullable CustomPart engine) {
        Fitted muffler = build.get(PartSlot.MUFFLER);
        if (muffler == null) {
            return 0.0;
        }
        if (!(muffler.part().design() instanceof MufflerDesign design)) {
            return muffler.good("power");
        }
        if (engine == null || Engines.isMotor(engine) || !build.has(PartSlot.EXHAUST)) {
            return 0.0;
        }
        double gain = flow(design, engine, build.part(PartSlot.EXHAUST), build.has(PartSlot.BOOST)).gain(engine.stat("rpm", 6000.0F));
        return gain > 0.0 ? gain * muffler.quality() : gain;
    }

    /** {@code preset} for a car with {@code engine} and {@code exhaust}: with as wide a pipe through it as the engine wants, if there's room and it's still about as quiet. */
    public static MufflerDesign ready(MufflerPreset preset, @Nullable CustomPart engine, @Nullable CustomPart exhaust, boolean blown) {
        if (engine == null || Engines.isMotor(engine)) {
            return preset.design;
        }
        return READY.computeIfAbsent(preset + " " + engine.shape() + " " + engine.stat("litres") + " " + count(exhaust) + blown, key -> {
            MufflerDesign best = preset.design;
            double rpm = engine.stat("rpm", 6000.0F);
            for (int bore = best.bore() + 1; bore <= MufflerDesign.WIDEST_BORE; bore++) {
                MufflerDesign wider = preset.design.withBore(bore);
                if (!wider.isSound() || wider.quiets(MufflerDesign.BEATS, MufflerDesign.REDLINE, 0) < preset.design.quiets(MufflerDesign.BEATS, MufflerDesign.REDLINE, 0) - LOUDER) {
                    break;
                }
                best = flow(wider, engine, exhaust, blown).gain(rpm) > flow(best, engine, exhaust, blown).gain(rpm) + WORTH ? wider : best;
            }
            return best;
        });
    }

    public static MufflerDesign ready(MufflerPreset preset, Build build) {
        return ready(preset, build.part(PartSlot.ENGINE), build.part(PartSlot.EXHAUST), build.has(PartSlot.BOOST));
    }

    /** Which of those that are ready made {@code design} is, whatever's the width of the pipe through it; or null. */
    @Nullable
    public static MufflerPreset preset(MufflerDesign design) {
        for (MufflerPreset preset : MufflerPreset.values()) {
            if (preset.design.withBore(design.bore()).equals(design)) {
                return preset;
            }
        }
        return null;
    }

    /** {@code engine} on a stand with {@code exhaust} on it, and this on the end of that: what it'd sound like, with {@code burnt} of its packing gone. */
    public static ExhaustNote tried(CustomPart engine, CustomPart exhaust, MufflerDesign design, int burnt) {
        Build build = Build.EMPTY.with(PartSlot.ENGINE, Fitted.tight(engine)).with(PartSlot.EXHAUST, Fitted.tight(exhaust))
                .with(PartSlot.MUFFLER, Fitted.tight(CustomParts.get(MufflerDesign.PART).with(design)));
        return new ExhaustNote(null, build, new EnginePower(build.get(PartSlot.ENGINE), build), false, burnt);
    }

    /** What there is to hear a muffler on, at a bench: engines that burn something, but for a mower's. */
    public static List<CustomPart> engines() {
        return HeaderPipes.engines();
    }

    /** The lowest note {@code engine} makes of any strength out on the road, in hertz: its cylinders going off one after another. */
    public static double cruises(CustomPart engine) {
        return engine.stat("rpm", 6000.0F) * CRUISE * ExhaustNote.firing(engine).beats() / 120.0;
    }

    /** Whether {@code build}'s muffler has a room in it that swallows the very note its engine drones at on a long road. */
    public static boolean isTunedToCruise(Build build) {
        MufflerDesign design = of(build);
        CustomPart engine = build.part(PartSlot.ENGINE);
        if (design == null || engine == null || Engines.isMotor(engine)) {
            return false;
        }
        double drone = cruises(engine);
        Muffling inside = design.inside(0);
        return inside.rooms().stream().filter(room -> room.kind() == Muffling.Kind.RESONATOR).anyMatch(room -> Math.abs(inside.swallows(room) / drone - 1.0) <= SPOT_ON);
    }

    // ---- packing burns ----

    /** Whether there's any packing in {@code build}'s muffler to burn out: only what people make themselves can be opened up and packed again. */
    public static boolean isPacked(Build build) {
        MufflerDesign design = of(build);
        return design != null && design.isPacked() && !Engines.isMotor(build.part(PartSlot.ENGINE));
    }

    /** How much of its packing goes in {@code blocks} with the engine running, {@code strained} of them with something blowing into it hard. */
    public static double burns(Build build, double blocks, double strained) {
        Packing packing = of(build).packing();
        return (blocks + strained) / packing.lasts;
    }

    /** How burnt out the packing in {@code build}'s muffler is, of {@link MufflerDesign#STEPS}. */
    public static int burnt(Build build, Service service) {
        return isPacked(build) ? Mth.clamp(Math.round((1.0F - service.packing()) * MufflerDesign.STEPS), 0, MufflerDesign.STEPS) : 0;
    }
}
