package com.reiko.cars.custom;

import com.reiko.cars.sound.EngineVoice;
import com.reiko.cars.sound.EngineVoice.Blower;
import com.reiko.cars.sound.EngineVoice.Firing;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What a car's engine sounds like through its exhaust, and how loud: worked out from what the engine is, the camshaft and what blows into
 * it, the pipes, the muffler on them and how that's packed. ({@link com.reiko.cars.sound.EngineSynth} makes the sound.)
 */
public final class ExhaustNote {
    /** How far off an ordinary car's heard, in blocks; and the least and the most any is. */
    private static final double REACH = 24.0;
    private static final double LEAST = 14.0;
    private static final double MOST = 60.0;
    /** How many decibels it is on a meter for each ten times as loud. */
    public static final double METER = 62.0;
    /** How far it is through the headers an engine comes with, in meters. */
    private static final double ORDINARY = 0.45;

    /** How loud it is: 1 with a stock exhaust. */
    public final float loudness;
    /** Its voice, or null for a motor's: that hasn't one. */
    @Nullable
    public final EngineVoice voice;
    /** The word for what a muffler of somebody's own makes of it, or null if there's none to say or there isn't one. */
    @Nullable
    private String like;
    private boolean own;

    /** What an engine sounds like that's not in anything, with whatever {@code build} has bolted to it. */
    public static ExhaustNote onStand(Build build) {
        return new ExhaustNote(null, build, new EnginePower(build.get(PartSlot.ENGINE), build), false);
    }

    /** {@code open} is whether the valve in its muffler is, if it has one. */
    ExhaustNote(FrameKind frame, Build build, EnginePower power, boolean open) {
        this(frame, build, power, open, 0);
    }

    /** The same with {@code burnt} of the packing in its muffler gone, of {@link com.reiko.cars.mufflers.MufflerDesign#STEPS}. */
    ExhaustNote(FrameKind frame, Build build, EnginePower power, boolean open, int burnt) {
        Fitted engine = build.get(PartSlot.ENGINE);
        CustomPart exhaust = build.part(PartSlot.EXHAUST);
        CustomPart muffler = exhaust == null ? null : build.part(PartSlot.MUFFLER);
        boolean electric = engine != null && engine.part().stat("fuel") == 2.0F;
        float loud = 1.9F; // straight out of the engine
        double free = 1.0;
        double deep = 0.0;
        double rasp = 0.95;
        double chop = 0.0;
        double whistle = 0.0;
        com.reiko.cars.sound.Muffling through = null;
        if (exhaust != null) {
            loud = exhaust.stat("loud");
            free = exhaust.stat("free");
            deep = exhaust.stat("deep");
            rasp = exhaust.stat("rasp");
        }
        if (muffler != null) {
            boolean valve = open && muffler.stat("valve") > 0.0F;
            int packing = Dial.PACKING.get(build); // (up is less of it)
            loud = exhaust.stat("bare") * (valve ? 0.98F : muffler.stat("hush") * (1.0F + 0.05F * packing));
            free = valve ? 0.86 : muffler.stat("free") + 0.055 * packing;
            deep = valve ? 0.1 : muffler.stat("deep") - 0.05 * packing + 0.4 * exhaust.stat("deep");
            rasp = valve ? 0.65 : muffler.stat("rasp") + 0.05 * packing + 0.35 * exhaust.stat("rasp");
            chop = valve ? 0.0 : muffler.stat("chop");
            whistle = valve ? 0.0 : muffler.stat("whistle");
            if (!valve && muffler.design() instanceof com.reiko.cars.mufflers.MufflerDesign made) { // worked out for this very engine
                int beats = engine == null || electric ? com.reiko.cars.mufflers.MufflerDesign.BEATS : firing(engine.part()).beats();
                double leaks = 1.0 - Math.min(1.0, build.get(PartSlot.MUFFLER).quality()); // (through a bad seam, or a rusty one)
                loud = exhaust.stat("bare") * made.hush(beats, power.redline > 0.0 ? power.redline : com.reiko.cars.mufflers.MufflerDesign.REDLINE, burnt) * (float) (1.0 + 0.2 * leaks);
                deep = 0.4 * exhaust.stat("deep") + 0.25 * made.deep(burnt);
                rasp = made.rasp(burnt) + 0.35 * exhaust.stat("rasp") + 0.3 * leaks;
                through = made.inside(burnt);
                own = true;
                like = made.like(burnt);
            }
        }
        loud *= 1.0F + (build.has(PartSlot.EXHAUST_TIPS) ? build.part(PartSlot.EXHAUST_TIPS).stat("loud") : 0.0F);
        if (electric) {
            this.loudness = 1.0F;
            this.voice = null;
            return;
        }
        if (engine == null) {
            this.loudness = loud;
            this.voice = null;
            return;
        }
        // A big engine's louder than a little one, but not by as much as you'd think.
        double litres = Math.max(0.1, engine.part().stat("litres", 2.0F));
        // Headers of somebody's own: longer pipes drone more, thin ones ring, and the more alike they are the smoother it sounds.
        com.reiko.cars.headers.HeaderDesign headers = HeaderPipes.of(build);
        double longer = 0.0;
        double uneven = 0.0;
        if (headers != null) {
            longer = headers.metres() - ORDINARY;
            uneven = headers.route().spread() * 0.0254;
            deep = Math.max(0.0, deep + headers.deep());
            rasp += headers.rasp();
            loud *= 1.0F + 0.25F * headers.rasp() + (headers.finish() == com.reiko.cars.headers.HeaderDesign.Finish.WRAP ? -0.03F : 0.01F);
        }
        loud *= (float) Mth.clamp(Math.pow(litres / 2.5, 0.1), 0.78, 1.12);
        CustomPart blower = build.part(PartSlot.BOOST);
        Blower blows = blower == null ? Blower.NONE : blower.is("supercharger_roots") ? Blower.ROOTS : blower.is("supercharger_centrifugal") ? Blower.CENTRIFUGAL : Blower.TURBO;
        if (blows == Blower.TURBO && !blower.isBlowerCase()) { // it's in the way of the exhaust
            loud *= 0.94F;
            free *= 0.9;
        }
        if (com.reiko.cars.turbo.Turbos.isBuilt(build.get(PartSlot.BOOST))) { // that one whistles as it spins up, not as the engine turns: see TurboWhine
            blows = Blower.NONE;
            CustomPart gate = build.get(PartSlot.BOOST).inside().part(PartSlot.WASTEGATE);
            loud *= 1.0F + (gate == null ? 0.0F : gate.stat("loud"));
        }
        Fitted charger = build.get(PartSlot.BOOST);
        boolean charged = com.reiko.cars.blower.Blowers.isBuilt(charger);
        if (charged) { // (and one of these is on a belt, not in the pipes)
            blows = power.supercharger == null ? Blower.NONE : com.reiko.cars.blower.Blowers.isHead(charger.part()) ? Blower.CENTRIFUGAL : Blower.ROOTS;
        }
        this.loudness = loud;
        Fitted intake = build.get(PartSlot.INTAKE);
        boolean diesel = Engines.isDiesel(engine.part());
        Firing firing = firing(engine.part());
        double each = litres / Math.max(1.0, engine.part().stat("cylinders", firing.beats()));
        EngineVoice voice = new EngineVoice(firing, each, power.idle, power.redline, power.lope, free, Math.max(0.2, (exhaust == null ? 0.3 : exhaust.stat("pipe", 2.0F)) + longer),
                exhaust == null ? 0.8 : exhaust.stat("split"), deep, rasp, chop, whistle, blows, power.boost,
                (intake == null ? 0.9 : intake.part().isFuelCase() ? com.reiko.cars.fuel.FuelSystems.roars(intake) : intake.part().stat("roar", 0.2F)) * (diesel ? 0.4 : 1.0), diesel ? 1.0 : engine.part().stat("air") > 0.0F ? 0.4 : 0.15, 0, 0.0, 1.0, uneven, through);
        this.voice = charged && blows != Blower.NONE ? voice.humming(com.reiko.cars.blower.Blowers.hums(build), 0.45 + 0.95 * com.reiko.cars.blower.Blowers.whines(build)) : voice;
    }

    /** How {@code engine}'s cylinders fire. */
    static Firing firing(CustomPart engine) {
        return switch (Engines.family(engine)) {
            case "i3" -> Firing.I3;
            case "flat4", "flat_four" -> Firing.FLAT4;
            case "rotary" -> Firing.ROTARY;
            case "v6" -> Firing.V6;
            case "mower", "thumper" -> Firing.SINGLE;
            case "two_stroke", "kart", "fan_twin", "sled_twin" -> Firing.TWO_STROKE;
            case "parallel_twin" -> Firing.PARALLEL_TWIN;
            case "vtwin", "big_vtwin" -> Firing.V_TWIN;
            case "triple" -> Firing.TRIPLE;
            case "i2" -> Firing.PARALLEL_TWIN;
            case "i5", "diesel_i5" -> Firing.I5;
            case "i8" -> Firing.I8;
            case "v4" -> Firing.V4;
            case "v10", "diesel_v10" -> Firing.V10;
            case "v16" -> Firing.V16;
            case "flat2" -> Firing.FLAT_TWIN;
            case "flat6" -> Firing.FLAT6;
            case "diesel_v6" -> Firing.V6;
            default -> switch ((int) engine.stat("cylinders", 4.0F)) {
                case 1 -> Firing.SINGLE;
                case 2 -> Firing.V_TWIN;
                case 3 -> Firing.I3;
                case 5, 6 -> Firing.I6;
                case 8 -> Firing.V8;
                case 10, 12, 16 -> Firing.V12;
                default -> Firing.I4;
            };
        };
    }

    /** How far off you can hear it, in blocks. */
    public double reach() {
        return Mth.clamp(REACH * Math.pow(loudness, 1.15), LEAST, MOST);
    }

    /** What a meter held behind it would say, with the pedal down. */
    public int decibels() {
        return decibels(loudness);
    }

    static int decibels(double loudness) {
        return (int) Math.round(90.0 + METER * Math.log10(Math.max(0.1, loudness)));
    }

    /** What it's like, in a few words: "loud, choppy V8 rumble". Null for a motor. */
    @Nullable
    public Component words() {
        if (voice == null) {
            return null;
        }
        MutableComponent out = Component.empty();
        int words = 0;
        String how = loudness < 0.72F ? "hushed" : loudness < 0.95F ? "quiet" : loudness > 1.85F ? "deafening" : loudness > 1.4F ? "loud" : null;
        String like = own ? this.like : voice.whistle() > 0.3 ? "whistling" : voice.chop() > 0.3 ? "choppy" : voice.rasp() > 0.55 ? "raspy" : voice.deep() > 0.35 ? "deep" : voice.open() > 0.5 ? "open" : null;
        for (String word : new String[] {how, voice.lope() > 0.3 ? "lumpy" : null, like}) {
            if (word != null && words < 2) {
                out.append(words++ > 0 ? ", " : "").append(Component.translatable("custom.reikocars.note." + word));
            }
        }
        return out.append(words > 0 ? " " : "").append(Component.translatable("custom.reikocars.note.firing." + voice.firing().name().toLowerCase(java.util.Locale.ROOT)));
    }
}
