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
 * What goes round inside an electric motor, as somebody's drawn it up at a Winding Bench: what magnets it has, how many and how thick, how near they go past the coils, and
 * what holds them on when it's turning.
 *
 * @param poles which of {@link #POLES} it has
 * @param thick how thick the magnets are, in millimeters
 * @param gap   how far they are from the coils, in tenths of a millimeter
 */
public record RotorDesign(Magnets magnets, int poles, int thick, int gap, Sleeve sleeve) implements HandDesign {
    public static final String PART = "rotor_handmade";
    public static final int[] POLES = {4, 6, 8, 10, 12, 16};
    public static final int THINNEST = 3;
    public static final int THICKEST = 14;
    public static final int NEAREST = 3;
    public static final int FURTHEST = 20;

    public static final RotorDesign PLAIN = new RotorDesign(Magnets.STRONG, 2, 6, 8, Sleeve.STEEL);

    public enum Magnets {
        /** None: bars of copper, that turn into some once there's current in the coils. */
        CAGE(0.92F, 1.0F, 0xC47B45, 0.0F), /** Pressed out of iron and a bit of redstone. */ PLAIN(0.86F, 0.92F, 0x54565C, 0.7F), STRONG(1.0F, 1.0F, 0xB9BDC6, 1.0F),
        /** They'll have your fingers. */
        LODESTONE(1.16F, 1.08F, 0x6E7686, 1.35F);

        final float pull;
        final float strong;
        public final int color;
        /** How hard they jump at the steel. */
        final float jumps;

        Magnets(float pull, float strong, int color, float jumps) {
            this.pull = pull;
            this.strong = strong;
            this.color = color;
            this.jumps = jumps;
        }

        public Component displayName() {
            return HandDesign.word("magnets", this);
        }
    }

    /** What's round the outside. */
    public enum Sleeve {
        /** Only glue. */
        NONE(-0.12F, 1.14F, 0x3A3D44), STEEL(0.0F, 1.35F, 0xAEB4BD), CARBON(0.30F, 1.7F, 0x1E2024);

        final float revs;
        final float strong;
        public final int color;

        Sleeve(float revs, float strong, int color) {
            this.revs = revs;
            this.strong = strong;
            this.color = color;
        }

        public Component displayName() {
            return HandDesign.word("sleeve", this);
        }
    }

    public RotorDesign {
        poles = Mth.clamp(poles, 0, POLES.length - 1);
        thick = Mth.clamp(thick, THINNEST, THICKEST);
        gap = Mth.clamp(gap, NEAREST, FURTHEST);
    }

    @Nullable
    static RotorDesign read(int[] n) {
        return !HandDesign.within(n, Magnets.values().length, POLES.length, THICKEST + 1, FURTHEST + 1, Sleeve.values().length) ? null
                : new RotorDesign(Magnets.values()[n[0]], n[1], n[2], n[3], Sleeve.values()[n[4]]);
    }

    @Override
    public int[] numbers() {
        return new int[] {magnets.ordinal(), poles, thick, gap, sleeve.ordinal()};
    }

    @Override
    public char sort() {
        return 'r';
    }

    @Override
    public HandBench bench() {
        return HandBench.WINDING;
    }

    @Override
    public String part() {
        return PART;
    }

    /** "8-Pole Strong-Magnet Rotor". */
    @Override
    public Component displayName() {
        return Component.translatable("electric.reikocars.rotor", count(), magnets.displayName());
    }

    @Override
    public boolean isSound() {
        return true;
    }

    @Override
    public HandWork work() {
        return new RotorWork(this);
    }

    // ---- what it comes to ----

    public int count() {
        return POLES[poles];
    }

    public boolean isCage() {
        return magnets == Magnets.CAGE;
    }

    /** How hard they pull on the coils, against an ordinary one's: they've got to reach across the gap. */
    public float pull() {
        float t = thick;
        return magnets.pull * (t / (t + 0.16F * gap)) / 0.8242F;
    }

    public float power() {
        return Mth.clamp((isCage() ? -0.05F : 0.0F) + 0.34F * (pull() - 1.0F), -0.2F, 0.13F);
    }

    /** More of them, or stronger ones, pull harder from low down. */
    public float corner() {
        return Mth.clamp(-0.5F * (pull() - 1.0F) - 0.014F * (count() - 8), -0.24F, 0.2F);
    }

    /** What it can be turned to: they want to fly off, and more so the heavier they are; and if it's near the coils it mustn't grow. */
    public float revs() {
        return Mth.clamp((isCage() ? Math.max(0.08F, sleeve.revs) : sleeve.revs - 0.011F * (thick - 6)) - 0.013F * (count() - 8) - 0.03F * Math.max(0, 6 - gap), -0.4F, 0.42F);
    }

    public float strong() {
        return Mth.clamp((isCage() ? Math.max(1.5F, sleeve.strong) : sleeve.strong * magnets.strong) * (0.94F + 0.01F * thick), 0.95F, 1.9F);
    }

    /** How well it brakes by them. */
    public float regen() {
        return Mth.clamp((isCage() ? -0.25F : 0.0F) + 0.9F * (pull() - 1.0F), -0.45F, 0.3F);
    }

    public float burn() {
        return Mth.clamp(1.0F + 0.006F * (gap - 8) + (sleeve == Sleeve.STEEL ? 0.015F : 0.0F) + (isCage() ? 0.05F : 0.0F), 0.94F, 1.16F);
    }

    public float mass() {
        return Math.round(9.0F + thick * 0.75F * (isCage() ? 1.15F : 1.0F) + (sleeve == Sleeve.STEEL ? 1.0F : 0.0F));
    }

    @Override
    public List<SizedIngredient> materials() {
        int much = 1 + thick / 2;
        List<SizedIngredient> out = new ArrayList<>();
        out.add(PartDesign.some("c:ingots/iron", (sleeve == Sleeve.STEEL ? 5 : 3) + (magnets == Magnets.PLAIN ? much : 0)));
        switch (magnets) {
            case CAGE -> out.add(PartDesign.some("c:ingots/copper", much));
            case PLAIN -> out.add(PartDesign.some("c:dusts/redstone", much));
            case STRONG -> out.add(PartDesign.some("c:dusts/redstone", much * 2));
            case LODESTONE -> {
                out.add(PartDesign.some("c:dusts/redstone", much));
                out.add(SizedIngredient.of(net.minecraft.world.item.Items.LODESTONE, 1));
            }
        }
        if (sleeve == Sleeve.CARBON) {
            out.add(PartDesign.some("minecraft:coals", 4));
            out.add(SizedIngredient.of(net.minecraft.world.item.Items.STRING, 4));
        } else if (sleeve == Sleeve.NONE) {
            out.add(SizedIngredient.of(net.minecraft.world.item.Items.SLIME_BALL, 1));
        }
        return out;
    }

    @Override
    public CustomPart on(CustomPart plain) {
        Map<String, Float> stats = new HashMap<>();
        stats.put("power", power());
        stats.put("corner", corner());
        stats.put("revs", revs());
        stats.put("strong", strong());
        stats.put("regen", regen());
        stats.put("burn", burn());
        float worth = 6.0F + thick * switch (magnets) {
            case CAGE -> 0.6F;
            case PLAIN -> 0.5F;
            case STRONG -> 1.2F;
            case LODESTONE -> 5.0F;
        } + (sleeve == Sleeve.CARBON ? 14.0F : 0.0F);
        return new CustomPart(plain.index(), plain.id(), plain.kind(), mass(), List.of(worth / 2.0F, worth, worth + 30.0F, worth + 110.0F), Map.copyOf(stats), null, this);
    }

    // ---- one like it ----

    public RotorDesign withMagnets(Magnets magnets) {
        return new RotorDesign(magnets, poles, thick, gap, sleeve);
    }

    public RotorDesign withPoles(int poles) {
        return new RotorDesign(magnets, poles, thick, gap, sleeve);
    }

    public RotorDesign withThick(int thick) {
        return new RotorDesign(magnets, poles, thick, gap, sleeve);
    }

    public RotorDesign withGap(int gap) {
        return new RotorDesign(magnets, poles, thick, gap, sleeve);
    }

    public RotorDesign withSleeve(Sleeve sleeve) {
        return new RotorDesign(magnets, poles, thick, gap, sleeve);
    }
}
