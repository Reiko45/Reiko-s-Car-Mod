package com.reiko.cars.electric.hand;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartDesign;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * An electric motor's coils, as somebody's drawn them up at a Winding Bench: how many teeth there are to wind, how many times the wire goes round each, how thick that is and
 * what of, and how it's all joined up. A lot of turns pull hard from low down and run out of breath early; a few let it rev. Whatever's in the slots, more copper's better,
 * and there's only so much room.
 *
 * @param teeth which of {@link #TEETH} it has
 * @param turns how many times the wire goes round each tooth
 * @param wire  how thick it is, in tenths of a millimeter
 * @param delta whether its three lots of coils are joined in a ring, not all at one end
 */
public record StatorDesign(int teeth, int turns, int wire, Wire shape, Metal metal, boolean delta) implements HandDesign {
    public static final String PART = "windings_handmade";
    public static final int[] TEETH = {12, 18, 24, 36, 48};
    public static final int FEWEST = 3;
    public static final int MOST = 60;
    public static final int THINNEST = 5;
    public static final int THICKEST = 60;
    /** As many turns, on as many teeth, as in a motor out of a factory: what the rest is measured by. */
    private static final double USUAL = 12.0 * 24.0;
    /** How much of the slots is wire in one of those. */
    private static final float ORDINARY = 0.37F;

    public static final StatorDesign PLAIN = new StatorDesign(2, 12, 20, Wire.ROUND, Metal.COPPER, false);

    /** What it's drawn into. */
    public enum Wire {
        /** Easy to wind, with gaps between. */
        ROUND(Mth.PI / 4.0F, 0.52F), /** No gaps to speak of. It fights back. */ FLAT(1.0F, 0.78F);

        final float area;
        /** How much of a slot can be filled with it, once there's paper round everything. */
        public final float most;

        Wire(float area, float most) {
            this.area = area;
            this.most = most;
        }

        public Component displayName() {
            return HandDesign.word("wire", this);
        }
    }

    /** What the wire's of. */
    public enum Metal {
        COPPER(1.0F, 1.0F, 0xC86B36, 0.115F), /** A third of the weight, and it carries less. */ ALUMINUM(0.66F, 0.32F, 0xB9BEC6, 0.085F), /** As soft as butter to wind. */ GOLD(0.78F, 2.1F, 0xE6B93A, 0.14F);

        final float carries;
        final float heavy;
        public final int color;
        /** How far off just tight enough it can be pulled, and nothing's the matter. */
        public final float easy;

        Metal(float carries, float heavy, int color, float easy) {
            this.carries = carries;
            this.heavy = heavy;
            this.color = color;
            this.easy = easy;
        }

        public Component displayName() {
            return HandDesign.word("metal", this);
        }
    }

    public StatorDesign {
        teeth = Mth.clamp(teeth, 0, TEETH.length - 1);
        turns = Mth.clamp(turns, FEWEST, MOST);
        wire = Mth.clamp(wire, THINNEST, THICKEST);
    }

    @Nullable
    static StatorDesign read(int[] n) {
        return !HandDesign.within(n, TEETH.length, MOST + 1, THICKEST + 1, Wire.values().length, Metal.values().length, 2) ? null
                : new StatorDesign(n[0], n[1], n[2], Wire.values()[n[3]], Metal.values()[n[4]], n[5] == 1);
    }

    @Override
    public int[] numbers() {
        return new int[] {teeth, turns, wire, shape.ordinal(), metal.ordinal(), delta ? 1 : 0};
    }

    @Override
    public char sort() {
        return 's';
    }

    @Override
    public HandBench bench() {
        return HandBench.WINDING;
    }

    @Override
    public String part() {
        return PART;
    }

    /** "24-Tooth Copper Stator". */
    @Override
    public Component displayName() {
        return Component.translatable("electric.reikocars.stator", count(), metal.displayName());
    }

    @Override
    public HandWork work() {
        return new StatorWork(this);
    }

    // ---- what it comes to ----

    /** How many teeth it has. */
    public int count() {
        return TEETH[teeth];
    }

    /** How much room there is between two teeth, in square millimeters: more teeth take up more of it themselves. */
    public float slot() {
        return (3000.0F - 22.0F * count()) / count();
    }

    /** How much of that's wire, 0 to 1 (or more, if it'd never go in). */
    public float fill() {
        float thick = wire / 10.0F;
        return turns * shape.area * thick * thick / slot();
    }

    @Override
    public boolean isSound() {
        return fill() <= shape.most;
    }

    /** As many turns as there's room for with wire like this. */
    public int fits() {
        float thick = wire / 10.0F;
        return Mth.clamp((int) (shape.most * slot() / (shape.area * thick * thick)), 0, MOST);
    }

    /** How well it conducts, against an ordinary one. */
    private float carries() {
        return Math.min(2.2F, fill() / ORDINARY * metal.carries);
    }

    /** How few times round it goes in all, against an ordinary one: twice as few is 1, and half as few is -1. */
    private float fewer() {
        double all = turns * (double) count() * (delta ? 0.62 : 1.0);
        return (float) Mth.clamp(Math.log(USUAL / all) / Math.log(2.0), -1.6, 1.6);
    }

    public float power() {
        return Mth.clamp(0.15F * (carries() - 1.0F) + 0.055F * fewer(), -0.35F, 0.24F);
    }

    /** How much further up it's got all its pull, against an ordinary one. */
    public float corner() {
        return Mth.clamp((fewer() > 0.0F ? 0.22F : 0.19F) * fewer(), -0.3F, 0.32F);
    }

    public float revs() {
        return Mth.clamp((fewer() > 0.0F ? 0.12F : 0.17F) * fewer() - 0.0022F * (count() - 24), -0.32F, 0.24F);
    }

    /** How much it takes before its varnish burns. */
    public float strong() {
        return Mth.clamp(1.3F * (0.76F + 0.24F * carries()) * (delta ? 0.97F : 1.0F), 0.9F, 1.75F);
    }

    /** What it wastes: thick wire, most of all when it's quick; and a ring of coils has something going round in it whatever it's doing. */
    public float burn() {
        return Mth.clamp(1.0F - 0.05F * (carries() - 1.0F) + 0.022F * Math.max(0.0F, wire / 10.0F - 2.6F) + (delta ? 0.02F : 0.0F) - 0.001F * (count() - 24), 0.88F, 1.2F);
    }

    public float mass() {
        return Math.round(14.0F + fill() * 19.0F * metal.heavy);
    }

    @Override
    public List<SizedIngredient> materials() {
        int much = Mth.clamp(Math.round(fill() * 26.0F), 2, 22);
        List<SizedIngredient> out = new ArrayList<>();
        out.add(PartDesign.some("c:ingots/iron", metal == Metal.ALUMINUM ? 3 + much / 2 : 3));
        switch (metal) {
            case COPPER -> out.add(PartDesign.some("c:ingots/copper", much));
            case ALUMINUM -> out.add(PartDesign.some("c:gems/quartz", Math.max(1, much / 3)));
            case GOLD -> out.add(PartDesign.some("c:ingots/gold", much));
        }
        out.add(SizedIngredient.of(net.minecraft.world.item.Items.PAPER, 1 + count() / 12)); // (between the wire and the steel)
        out.add(SizedIngredient.of(net.minecraft.world.item.Items.SLIME_BALL, 1)); // (that's its varnish)
        return out;
    }

    @Override
    public CustomPart on(CustomPart plain) {
        Map<String, Float> stats = new HashMap<>();
        stats.put("power", power());
        stats.put("corner", corner());
        stats.put("revs", revs());
        stats.put("strong", strong());
        stats.put("burn", burn());
        float worth = 6.0F + fill() * 22.0F * (metal == Metal.GOLD ? 4.0F : metal == Metal.ALUMINUM ? 0.7F : 1.0F);
        return new CustomPart(plain.index(), plain.id(), plain.kind(), mass(), List.of(worth / 2.0F, worth, worth + 30.0F, worth + 110.0F), Map.copyOf(stats), null, this);
    }

    // ---- one like it ----

    public StatorDesign withTeeth(int teeth) {
        return new StatorDesign(teeth, turns, wire, shape, metal, delta);
    }

    public StatorDesign withTurns(int turns) {
        return new StatorDesign(teeth, turns, wire, shape, metal, delta);
    }

    public StatorDesign withWire(int wire) {
        return new StatorDesign(teeth, turns, wire, shape, metal, delta);
    }

    public StatorDesign withShape(Wire shape) {
        return new StatorDesign(teeth, turns, wire, shape, metal, delta);
    }

    public StatorDesign withMetal(Metal metal) {
        return new StatorDesign(teeth, turns, wire, shape, metal, delta);
    }

    public StatorDesign withDelta(boolean delta) {
        return new StatorDesign(teeth, turns, wire, shape, metal, delta);
    }
}
