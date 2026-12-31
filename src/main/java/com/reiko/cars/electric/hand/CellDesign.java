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
 * A battery module, as somebody's drawn it up at a Cell Bench: what's on the foil on each side, how thick it's spread, what shape and size the cells are, how far they're
 * kept apart, and how thick the straps are that join them. Thick coats hold a lot and let go of it slowly; thin ones are for speed.
 *
 * @param size  how thick each cell is, in millimeters
 * @param coat  how thick what's on the foil is, in hundredths of a millimeter
 * @param gap   how far there is between one cell and the next, in tenths of a millimeter
 * @param strap how thick what joins them is, in tenths of a millimeter
 */
public record CellDesign(Plus plus, Minus minus, Form form, int size, int coat, int gap, int strap) implements HandDesign {
    public static final String PART = "module_handmade";
    public static final int SMALLEST = 14;
    public static final int BIGGEST = 50;
    public static final int THINNEST = 4;
    public static final int THICKEST = 20;
    public static final int WIDEST = 40;
    public static final int LIGHTEST = 1;
    public static final int HEAVIEST = 10;
    /** What a Lithium Module off a shelf does: the rest is measured by that. */
    private static final float STORE = 2.0F;
    private static final float PUSH = 170.0F;
    private static final float FILL = 12.0F;

    /** What's on the foil that's its positive side. */
    public enum Plus {
        /** Plain and patient: it takes a charge better than any. */
        IRON(0.80F, 0.96F, 1.3F, 1.12F, 0x3E7FC0), NICKEL(1.0F, 1.0F, 1.0F, 1.0F, 0x4C9A62), /** The most there is, and in no hurry. */ LAPIS(1.12F, 0.82F, 0.82F, 0.98F, 0x2B4FC4),
        /** It all comes out at once. */
        BLAZE(0.78F, 1.3F, 1.05F, 0.92F, 0xE58A2A);

        final float store;
        final float push;
        final float fill;
        final float heavy;
        public final int color;

        Plus(float store, float push, float fill, float heavy, int color) {
            this.store = store;
            this.push = push;
            this.fill = fill;
            this.heavy = heavy;
            this.color = color;
        }

        public Component displayName() {
            return HandDesign.word("plus", this);
        }
    }

    /** And its negative side. */
    public enum Minus {
        GRAPHITE(1.0F, 1.0F, 1.0F, 1.0F, 0x3A3C42), /** Holds more, and swells. */ SILICON(1.14F, 0.96F, 1.08F, 0.97F, 0x7A7F8C), /** Next to nothing to carry about. */ CRYSTAL(1.26F, 0.94F, 0.86F, 0.86F, 0x9C6CD8);

        final float store;
        final float push;
        final float fill;
        final float heavy;
        public final int color;

        Minus(float store, float push, float fill, float heavy, int color) {
            this.store = store;
            this.push = push;
            this.fill = fill;
            this.heavy = heavy;
            this.color = color;
        }

        public Component displayName() {
            return HandDesign.word("minus", this);
        }
    }

    public enum Form {
        /** Rolled up. Air gets between them, and so does nothing else. */
        CYLINDERS(0.80F, 1.08F, 0.0F), /** Laid flat, in bags. */ POUCHES(0.90F, 0.92F, -2.0F), /** Folded into cans. */ BRICKS(0.86F, 0.97F, 3.0F);

        final float packs;
        final float cools;
        final float weighs;

        Form(float packs, float cools, float weighs) {
            this.packs = packs;
            this.cools = cools;
            this.weighs = weighs;
        }

        public Component displayName() {
            return HandDesign.word("form", this);
        }
    }

    public static final CellDesign PLAIN = new CellDesign(Plus.NICKEL, Minus.GRAPHITE, Form.CYLINDERS, 21, 9, 10, 3);

    public CellDesign {
        size = Mth.clamp(size, SMALLEST, BIGGEST);
        coat = Mth.clamp(coat, THINNEST, THICKEST);
        gap = Mth.clamp(gap, 0, WIDEST);
        strap = Mth.clamp(strap, LIGHTEST, HEAVIEST);
    }

    @Nullable
    static CellDesign read(int[] n) {
        return !HandDesign.within(n, Plus.values().length, Minus.values().length, Form.values().length, BIGGEST + 1, THICKEST + 1, WIDEST + 1, HEAVIEST + 1) ? null
                : new CellDesign(Plus.values()[n[0]], Minus.values()[n[1]], Form.values()[n[2]], n[3], n[4], n[5], n[6]);
    }

    @Override
    public int[] numbers() {
        return new int[] {plus.ordinal(), minus.ordinal(), form.ordinal(), size, coat, gap, strap};
    }

    @Override
    public char sort() {
        return 'c';
    }

    @Override
    public HandBench bench() {
        return HandBench.CELL;
    }

    @Override
    public String part() {
        return PART;
    }

    /** "Nickel Module, Round Cells". */
    @Override
    public Component displayName() {
        return Component.translatable("electric.reikocars.module", plus.displayName(), form.displayName());
    }

    @Override
    public boolean isSound() {
        return true;
    }

    @Override
    public HandWork work() {
        return new CellWork(this);
    }

    /** A whole floor of them. */
    @Override
    public int most() {
        return 12;
    }

    // ---- what it comes to ----

    /** How much of the module is something that holds a charge, against an ordinary one. */
    private float packed() {
        float each = size / (size + 0.1F * gap) * size / (size + 3.0F);
        float usual = 21.0F / 22.0F * 21.0F / 24.0F;
        return form.packs / Form.CYLINDERS.packs * each / usual * coat / (coat + 2.8F) / (9.0F / 11.8F);
    }

    /** How cool it stays, against an ordinary one: with room between small cells. */
    public float cools() {
        return form.cools / Form.CYLINDERS.cools * (float) Math.pow(21.0 / size, 0.2) * (0.86F + 0.14F * Math.min(1.8F, gap / 10.0F));
    }

    public float store() {
        return HandDesign.round(STORE * plus.store * minus.store * packed(), 0.01F);
    }

    public float push() {
        float straps = strap / (strap + 1.0F) / 0.75F;
        return Math.round(PUSH * plus.push * minus.push * (float) Math.pow(9.0 / coat, 0.62) * straps * cools());
    }

    public float fill() {
        return HandDesign.round(FILL * plus.fill * minus.fill * (float) Math.pow(9.0 / coat, 0.6) * cools(), 0.1F);
    }

    public float mass() {
        return Math.round(7.0F + 28.0F * packed() * plus.heavy * minus.heavy + form.weighs + 0.4F * strap);
    }

    /** How many cells there are in one, near enough. */
    public int cells() {
        float across = 360.0F / (size + 0.1F * gap);
        return form == Form.CYLINDERS ? Math.round(across * across * 1.17F) : Math.round(across * 1.17F);
    }

    @Override
    public List<SizedIngredient> materials() {
        // (By the coat: that's what there's a lot or a little of.)
        int much = Mth.clamp(Math.round(1.0F + 2.6F * packed()), 2, 6);
        List<SizedIngredient> out = new ArrayList<>();
        int iron = (form == Form.POUCHES ? 1 : 2) + (plus == Plus.IRON ? much : 0) + (plus == Plus.NICKEL ? 1 : 0);
        out.add(PartDesign.some("c:ingots/iron", iron));
        out.add(PartDesign.some("c:ingots/copper", 2 + strap / 3));
        switch (plus) {
            case NICKEL -> out.add(PartDesign.some("c:ingots/gold", Math.max(1, much / 2)));
            case LAPIS -> out.add(PartDesign.some("c:gems/lapis", much + 1));
            case BLAZE -> out.add(SizedIngredient.of(net.minecraft.world.item.Items.BLAZE_POWDER, much));
            default -> {
            }
        }
        switch (minus) {
            case GRAPHITE -> out.add(PartDesign.some("minecraft:coals", much));
            case SILICON -> out.add(PartDesign.some("c:gems/quartz", much));
            case CRYSTAL -> out.add(PartDesign.some("c:gems/amethyst", much));
        }
        out.add(PartDesign.some("c:dusts/redstone", 3)); // (what it's filled with)
        return out;
    }

    @Override
    public CustomPart on(CustomPart plain) {
        Map<String, Float> stats = new HashMap<>();
        stats.put("store", store());
        stats.put("push", push());
        stats.put("fill", fill());
        if (cools() > 1.06F) {
            stats.put("cool", 0.02F);
        } else if (cools() < 0.88F) {
            stats.put("cool", -0.03F);
        }
        float worth = 12.0F + 14.0F * store() + 0.03F * push() + (minus == Minus.CRYSTAL ? 14.0F : minus == Minus.SILICON ? 5.0F : 0.0F) + (plus == Plus.BLAZE ? 8.0F : 0.0F);
        return new CustomPart(plain.index(), plain.id(), plain.kind(), mass(), List.of(worth / 2.0F, worth, worth + 30.0F, worth + 110.0F), Map.copyOf(stats), null, this);
    }

    // ---- one like it ----

    public CellDesign withPlus(Plus plus) {
        return new CellDesign(plus, minus, form, size, coat, gap, strap);
    }

    public CellDesign withMinus(Minus minus) {
        return new CellDesign(plus, minus, form, size, coat, gap, strap);
    }

    public CellDesign withForm(Form form) {
        return new CellDesign(plus, minus, form, size, coat, gap, strap);
    }

    public CellDesign withSize(int size) {
        return new CellDesign(plus, minus, form, size, coat, gap, strap);
    }

    public CellDesign withCoat(int coat) {
        return new CellDesign(plus, minus, form, size, coat, gap, strap);
    }

    public CellDesign withGap(int gap) {
        return new CellDesign(plus, minus, form, size, coat, gap, strap);
    }

    public CellDesign withStrap(int strap) {
        return new CellDesign(plus, minus, form, size, coat, gap, strap);
    }
}
