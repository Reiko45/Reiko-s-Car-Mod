package com.reiko.cars.custom;

import com.reiko.cars.custom.BuildStats.Problem;
import com.reiko.cars.custom.BuildStats.Reason;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/** What a custom trailer can carry and how it follows, worked out from its frame and the parts on it. */
public final class TrailerStats {
    /** What a chest's worth of slots weighs full, in kilograms a slot, and a bucket of anything. */
    public static final double SLOT_WEIGHT = 32.0;
    public static final double BUCKET_WEIGHT = 55.0;

    /** How high stock sides are, in pixels: with room for a horse's head. */
    private static final float STOCK = 35.0F;

    /** Kilograms, with nothing in it. */
    public final double mass;
    /** Kilograms it can carry, and the part that would give first. */
    public final double payload;
    @Nullable
    public final PartSlot weakest;
    /** How much of the bumps it keeps from what's in it, 0 to 1; and how steadily it follows, about 0. */
    public final double smooth;
    public final double steady;
    /** How much further off it can be hitched up from, in blocks. */
    public final double reach;
    /** How much of its own weight its brakes stop. */
    public final double stop;
    /** Rows of nine slots, buckets, and rows of pens. */
    public final int rows;
    public final int buckets;
    public final int pens;
    /** Pixels of deck for vehicles to stand on, or 0 if there's no way up onto it. */
    public final float deck;
    /** Whether a closed body hides what's in it. */
    public final boolean shut;
    /** Whether it can pull aboard what doesn't go, whether it has a spare tire, and what its generator puts out. */
    public final boolean winch;
    public final boolean spare;
    public final double power;
    /** How high it is, in blocks: its body, or its deck if that's all it has. */
    public final float height;
    public final List<Problem> problems;
    /** Whether a frame of somebody's own would bend before anything on it gave. */
    public final boolean bends;
    @Nullable
    private final CustomPart sides;
    private final TrailerFrame over;

    public TrailerStats(TrailerFrame frame, Build build) {
        com.reiko.cars.chassis.TrailerTest test = frame.test();
        double welded = build.work().strength(Metalwork.Seam.JOINTS);
        double mass = test == null ? CustomParts.frameMass(frame.type.id()) : test.mass;
        for (Fitted fitted : build.fitted()) {
            mass += fitted.mass();
        }
        this.mass = mass;

        // ---- how much it bears: the axles together, the coupler, or the deck ----
        double axles = 0.0;
        double smooth = 0.0;
        double steady = 0.0;
        int on = 0;
        for (int i = 0; i < frame.axles.length; i++) {
            Fitted axle = build.get(TrailerFrame.axle(i));
            if (axle != null && rolls(build, i)) {
                axles += axle.good("bear");
                smooth += axle.part().stat("smooth");
                steady += axle.part().stat("sway");
                on++;
            }
        }
        double coupler = good(build, PartSlot.COUPLER, "bear");
        double deck = build.has(PartSlot.DECK) ? good(build, PartSlot.DECK, "bear") * Math.sqrt(frame.length()) : 0.0;
        double least = axles - mass;
        PartSlot weakest = PartSlot.AXLE_1;
        if (coupler - mass < least) {
            least = coupler - mass;
            weakest = PartSlot.COUPLER;
        }
        if (build.has(PartSlot.DECK) && deck < least) {
            least = deck;
            weakest = PartSlot.DECK;
        }
        boolean farm = frame.type.isImplement(); // (those are as strong as they need to be)
        this.bends = test != null && test.bears(welded) < least;
        if (test != null) {
            least = Math.min(least, test.bears(welded)) * test.carries();
        }
        this.payload = farm ? 6000.0 : Math.max(0.0, least);
        this.weakest = on == 0 || farm ? null : weakest;
        this.smooth = Mth.clamp((on == 0 ? 0.0 : smooth / on) + stat(build, PartSlot.COUPLER, "smooth") + stat(build, PartSlot.DECK, "smooth"), 0.0, 0.95);
        this.steady = (on == 0 ? 0.0 : steady / on) + stat(build, PartSlot.COUPLER, "sway") - (test == null ? 0.0 : 0.45 * test.sways());
        this.reach = stat(build, PartSlot.JACK, "reach");
        this.stop = good(build, PartSlot.TRAILER_BRAKES, "stop");

        // ---- what it holds ----
        CustomPart sides = build.part(PartSlot.SIDES);
        CustomPart gate = build.part(PartSlot.GATE);
        this.shut = sides != null && sides.stat("shut") > 0.0F;
        double rows = sides != null ? sides.stat("rows") : build.has(PartSlot.DECK) ? 0.8 : 0.0;
        boolean stock = sides != null && sides.is("side_stock");
        float high = shut || stock ? frame.headroom() : 1.0F; // (there's no roof to pile anything up to over the rest)
        rows = (rows * high + stat(build, PartSlot.TRAILER_TOP, "rows")) * frame.room();
        this.rows = farm ? com.reiko.cars.farm.Implement.rows(build) : Mth.clamp((int) Math.round(rows) + (int) stat(build, PartSlot.TONGUE, "rows"), 0, 6);
        this.buckets = farm ? com.reiko.cars.farm.Implement.buckets(build) : sides == null ? 0 : Math.round(sides.stat("tank") * frame.room() * frame.headroom());
        this.pens = sides != null && gate != null && sides.stat("stock") > 0.0F ? Mth.clamp(Math.round(3.2F * frame.room()), 1, 6) : 0;
        boolean open = sides == null || sides.stat("tank") <= 0.0F && sides.stat("logs") <= 0.0F;
        this.deck = build.has(PartSlot.DECK) && open && gate != null && gate.stat("ramp") > 0.0F ? frame.back - frame.deckFrom(0.85F) : 0.0F;
        this.winch = build.has(PartSlot.TONGUE) && build.part(PartSlot.TONGUE).stat("shift") > 0.0F;
        this.spare = build.has(PartSlot.TONGUE, "tongue_spare");
        this.power = good(build, PartSlot.TONGUE, "tops_up");
        this.sides = sides;
        this.over = frame;
        float height = 0.0F;
        for (float z : frame.design == null ? new float[] {0.0F} : frame.design.cuts()) {
            height = Math.max(height, heightAt(z));
        }
        this.height = height;
        this.problems = problems(frame, build);
    }

    /** How high its body is {@code z} pixels back, in blocks; or its deck, if that's all it has. */
    public float heightAt(float z) {
        if (over.type.isImplement()) {
            return over.type.height;
        }
        float floor = over.floorAt(z);
        return (sides == null ? floor : shut ? floor + over.tallAt(z) - 1.4F : sides.is("side_stock") ? floor + (over.design == null ? STOCK : over.tallAt(z))
                : sides.stat("tank") > 0.0F ? floor + over.tankAt(z) : floor) / 16.0F;
    }

    /** Whether the {@code n}th axle has a wheel at each end. */
    private static boolean rolls(Build build, int n) {
        return TrailerFrame.rims(n).stream().allMatch(rim -> build.has(rim) && build.has(rim.wheelmate()));
    }

    private static double good(Build build, PartSlot slot, String name) {
        Fitted fitted = build.get(slot);
        return fitted == null ? 0.0 : fitted.good(name);
    }

    private static float stat(Build build, PartSlot slot, String name) {
        CustomPart part = build.part(slot);
        return part == null ? 0.0F : part.stat(name);
    }

    /** What keeps it from being towed. */
    private static List<Problem> problems(TrailerFrame frame, Build build) {
        List<Problem> out = new ArrayList<>();
        if (build.work().tacked() > 0) {
            out.add(new Problem(Component.literal(Integer.toString(build.work().tacked())), null, Reason.JOINTS_TACKED));
        }
        for (PartSlot slot : List.of(PartSlot.COUPLER, PartSlot.JACK)) {
            if (frame.has(slot)) {
                check(out, frame, build, slot);
            }
        }
        CustomPart tool = build.part(PartSlot.TOOL);
        if (tool != null && tool.stat("shaft") > 0.0F && !frame.type.isCarried() && build.has(PartSlot.COUPLER) && stat(build, PartSlot.COUPLER, "shaft") <= 0.0F) {
            out.add(new Problem(tool.displayName(), PartSlot.COUPLER, Reason.NEEDS_SHAFT));
        }
        for (int i = 0; i < frame.axles.length; i++) {
            PartSlot axle = TrailerFrame.axle(i);
            if (i >= frame.needed && !build.has(axle)) {
                continue;
            }
            check(out, frame, build, axle);
            for (PartSlot rim : TrailerFrame.rims(i)) {
                if (!build.has(rim)) {
                    out.add(new Problem(frame.slotName(rim), rim, Reason.MISSING));
                } else if (!build.has(rim.wheelmate())) {
                    out.add(new Problem(frame.slotName(rim.wheelmate()), rim.wheelmate(), Reason.MISSING));
                }
            }
        }
        return List.copyOf(out);
    }

    private static void check(List<Problem> out, TrailerFrame frame, Build build, PartSlot slot) {
        Fitted fitted = build.get(slot);
        if (fitted == null || !fitted.isTight()) {
            out.add(new Problem(frame.slotName(slot), slot, fitted == null ? Reason.MISSING : Reason.LOOSE));
        }
    }

    public boolean canRoll() {
        return problems.isEmpty();
    }

    /** What to call the part that bears least: "axles", "coupler", "deck" or "frame". */
    Component weakestName() {
        return Component.translatable("custom_trailer.reikocars.weakest." + (bends ? "frame" : (weakest == null ? PartKind.AXLE : weakest.kind).id()));
    }

    /** What it weighs, bears and holds, in words. */
    public List<Component> lines() {
        List<Component> out = new ArrayList<>();
        out.add(Component.translatable("custom_trailer.reikocars.weight", Math.round(mass)));
        if (weakest != null && payload > 0.0) {
            out.add(Component.translatable("custom_trailer.reikocars.payload", Math.round(payload / 10.0) * 10, weakestName()));
        } else if (weakest != null) {
            out.add(Component.translatable("custom_trailer.reikocars.too_heavy"));
        }
        if (rows > 0) {
            out.add(Component.translatable("custom_trailer.reikocars.rows", rows));
        }
        if (buckets > 0) {
            out.add(Component.translatable("custom_trailer.reikocars.buckets", buckets));
        }
        if (pens > 0) {
            out.add(Component.translatable("custom_trailer.reikocars.pens", pens));
        }
        if (deck > 0.0F) {
            out.add(Component.translatable("custom_trailer.reikocars.deck", String.format(java.util.Locale.ROOT, "%.1f", deck / 16.0F)));
        }
        return out;
    }
}
