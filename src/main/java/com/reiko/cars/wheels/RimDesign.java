package com.reiko.cars.wheels;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartDesign;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * A rim as somebody's drawn it up at a Wheel Foundry.
 *
 * @param count how many times round it the pattern goes, {@link #FEWEST} to {@link #MOST}
 * @param width how fat the spokes are, 0 to 4
 * @param depth how far in from its edge the face of it is, 0 to 4
 * @param curve how much its middle is further in than that, -2 to 2; less than 0 is further out
 * @param accent the color of what's in the middle of it, one of the sixteen dyes'
 */
public record RimDesign(Spokes spokes, int count, int width, int depth, int curve, Size size, Lip lip, Cap cap, Metal metal, Face face, DyeColor accent) implements WheelDesign {
    public static final int FEWEST = 3;
    public static final int MOST = 12;
    public static final RimDesign PLAIN = new RimDesign(Spokes.STRAIGHT, 5, 2, 1, 0, Size.STANDARD, Lip.PLAIN, Cap.LUGS, Metal.ALUMINUM, Face.PAINTED, DyeColor.GRAY);

    /** What's between the hub and the edge. */
    public enum Spokes {
        /** One spoke at a time; ones that taper to the edge; and pairs. */
        STRAIGHT(0.9F), STAR(1.0F), TWIN(0.95F),
        /** Ones that fork halfway, ones that cross, and ones that sweep round. */
        SPLIT(1.0F), MESH(0.85F), TURBINE(0.95F),
        /** A dish of steel with holes in it, one with none, and thin vanes that blow air on the brakes. */
        HOLES(1.5F), DISH(1.7F), FAN(1.1F);

        /** How much metal's in it, one with another. */
        final float solid;

        Spokes(float solid) {
            this.solid = solid;
        }

        public Component displayName() {
            return word("spokes", this);
        }
    }

    /** Its edge: nothing much, a step in polished metal, or a ring bolted on to hold the tire at any pressure. */
    public enum Lip {
        PLAIN, POLISHED, BEADLOCK;

        public Component displayName() {
            return word("lip", this);
        }
    }

    /** What's in the middle: its nuts and nothing over them, a flat cap, a bullet, a knock-off with ears, or one big nut. */
    public enum Cap {
        LUGS, FLAT, BULLET, KNOCK_OFF, CENTER_LOCK;

        public Component displayName() {
            return word("cap", this);
        }
    }

    /** What it's poured from. */
    public enum Metal {
        STEEL(1.0F, 0xB9BDC6, 0x3E434C, 1.0F, 4.0F, 1.09F, 1.2F), ALUMINUM(0.6F, 0xE3E6EB, 0xB4B9C1, 0.75F, 8.0F, 1.07F, 1.23F),
        /** (Which burns, if it's let get much hotter than that.) */
        MAGNESIUM(0.4F, 0xCFC5AE, 0x9A907B, 0.45F, 16.0F, 1.07F, 1.155F),
        COPPER(1.15F, 0xF0A07A, 0xC27A58, 0.6F, 7.0F, 1.08F, 1.2F), GOLD(1.9F, 0xFFDF6E, 0xE0B23C, 0.35F, 30.0F, 1.06F, 1.17F);

        /** What it weighs, against steel. */
        public final float heavy;
        /** What it looks like polished, and as it's cast. */
        public final int shine;
        public final int raw;
        /** How well it stands up to a knock, against steel. */
        public final float tough;
        /** What there is in one is worth, in dollars. */
        final float worth;
        /** How hot it pours best, from and to: 1 is just melted. */
        final float low;
        final float high;

        Metal(float heavy, int shine, int raw, float tough, float worth, float low, float high) {
            this.heavy = heavy;
            this.shine = shine;
            this.raw = raw;
            this.tough = tough;
            this.worth = worth;
            this.low = low;
            this.high = high;
        }

        public Component displayName() {
            return word("metal", this);
        }
    }

    /** What the front of it's like: painted all over, cut back to bare metal with the paint left in the gaps, or polished. */
    public enum Face {
        PAINTED, MACHINED, POLISHED;

        public Component displayName() {
            return word("face", this);
        }
    }

    private static Component word(String what, Enum<?> which) {
        return Component.translatable("wheels.reikocars." + what + "." + which.name().toLowerCase(Locale.ROOT));
    }

    public RimDesign {
        count = Mth.clamp(count, FEWEST, MOST);
        width = Mth.clamp(width, 0, 4);
        depth = Mth.clamp(depth, 0, 4);
        curve = Mth.clamp(curve, -2, 2);
    }

    @Override
    public String part() {
        return RIM;
    }

    @Override
    public Component displayName() {
        return Component.translatable("wheels.reikocars.rim", metal.displayName(), spokes.displayName());
    }

    @Override
    public byte[] bytes() {
        long all = 0;
        int[][] fields = {{spokes.ordinal(), 4}, {count - FEWEST, 4}, {width, 3}, {depth, 3}, {curve + 2, 3}, {size.ordinal(), 2}, {lip.ordinal(), 2}, {cap.ordinal(), 3},
            {metal.ordinal(), 3}, {face.ordinal(), 2}, {accent.getId(), 4}};
        int at = 0;
        for (int[] field : fields) {
            all |= (long) field[0] << at;
            at += field[1];
        }
        byte[] out = new byte[5];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) (all >> 8 * i);
        }
        return out;
    }

    @Nullable
    static RimDesign of(byte[] bytes) {
        if (bytes.length != 5) {
            return null;
        }
        long all = 0;
        for (int i = 0; i < bytes.length; i++) {
            all |= (bytes[i] & 255L) << 8 * i;
        }
        int spokes = (int) (all & 15);
        int cap = (int) (all >> 21 & 7);
        int metal = (int) (all >> 24 & 7);
        int lip = (int) (all >> 19 & 3);
        int face = (int) (all >> 27 & 3);
        int size = (int) (all >> 17 & 3);
        if (spokes >= Spokes.values().length || cap >= Cap.values().length || metal >= Metal.values().length || lip >= Lip.values().length || face >= Face.values().length
                || size >= Size.values().length) {
            return null;
        }
        return new RimDesign(Spokes.values()[spokes], (int) (all >> 4 & 15) + FEWEST, (int) (all >> 8 & 7), (int) (all >> 11 & 7), (int) (all >> 14 & 7) - 2, Size.byIndex(size),
                Lip.values()[lip], Cap.values()[cap], Metal.values()[metal], Face.values()[face], DyeColor.byId((int) (all >> 29 & 15)));
    }

    @Override
    public List<SizedIngredient> materials() {
        int more = size == Size.BIG ? 1 : 0;
        List<SizedIngredient> out = new ArrayList<>(switch (metal) {
            case STEEL -> List.of(PartDesign.some("c:ingots/iron", 4 + more));
            case ALUMINUM -> List.of(PartDesign.some("c:ingots/iron", 3 + more), PartDesign.some("c:gems/quartz", 2));
            case MAGNESIUM -> List.of(PartDesign.some("c:ingots/iron", 3 + more), PartDesign.some("c:gems/quartz", 2), PartDesign.some("c:dusts/glowstone", 2));
            case COPPER -> List.of(PartDesign.some("c:ingots/copper", 6 + more));
            case GOLD -> List.of(PartDesign.some("c:ingots/gold", 5 + more));
        });
        if (lip == Lip.BEADLOCK) {
            out.add(PartDesign.some("c:nuggets/iron", 8));
        }
        out.add(PartDesign.some("minecraft:coals", metal == Metal.STEEL ? 2 : 1));
        out.add(PartDesign.some("minecraft:smelts_to_glass", 2)); // (its mold's made of sand)
        return out;
    }

    /** How much of its face is metal, 0 to 1. */
    public float solid() {
        return switch (spokes) {
            case DISH -> 1.0F;
            case HOLES -> 0.72F + 0.05F * width;
            case FAN -> 0.62F + 0.05F * width;
            case TWIN, MESH, SPLIT -> Math.min(0.85F, count * (0.05F + 0.014F * width));
            default -> Math.min(0.85F, count * (0.045F + 0.02F * width));
        };
    }

    /** What it weighs, in kilograms. */
    public float mass() {
        float mass = (4.0F + 9.0F * solid() * (0.6F + 0.4F * spokes.solid)) * metal.heavy * (size == Size.SMALL ? 0.85F : size == Size.BIG ? 1.22F : 1.0F);
        return Math.round((mass + (lip == Lip.BEADLOCK ? 2.5F : 0.0F)) * 10.0F) / 10.0F;
    }

    /** How well it stands up to being knocked about, 1 for a stout steel one. */
    public float tough() {
        return Mth.clamp(metal.tough * (0.55F + 0.75F * solid()) + (lip == Lip.BEADLOCK ? 0.15F : 0.0F), 0.1F, 1.0F);
    }

    @Override
    public CustomPart on(CustomPart plain) {
        Map<String, Float> stats = new HashMap<>();
        float mass = mass();
        stats.put("paint", (float) metal.raw);
        // (An ordinary one's about 8 kilograms.)
        stats.put("spin", Mth.clamp((8.0F - mass) * 0.008F, -0.06F, 0.05F));
        stats.put("tough", tough());
        if (lip == Lip.BEADLOCK) {
            stats.put("bolted", 1.0F);
            stats.put("rough", 0.012F);
        }
        if (spokes == Spokes.FAN) {
            stats.put("cool", 0.012F);
        } else if (spokes == Spokes.DISH) {
            stats.put("drag", -0.004F);
        }
        float worth = metal.worth * (size == Size.BIG ? 1.3F : 1.0F) + (lip == Lip.PLAIN ? 0.0F : 2.0F) + (face == Face.PAINTED ? 0.0F : 1.0F);
        return new CustomPart(plain.index(), plain.id(), plain.kind(), mass, List.of(worth / 2.0F, worth, worth + 30.0F, worth + 110.0F), Map.copyOf(stats), null, this);
    }

    public RimDesign withSpokes(Spokes spokes) {
        return new RimDesign(spokes, count, width, depth, curve, size, lip, cap, metal, face, accent);
    }

    public RimDesign withCount(int count) {
        return new RimDesign(spokes, count, width, depth, curve, size, lip, cap, metal, face, accent);
    }

    public RimDesign withWidth(int width) {
        return new RimDesign(spokes, count, width, depth, curve, size, lip, cap, metal, face, accent);
    }

    public RimDesign withDepth(int depth) {
        return new RimDesign(spokes, count, width, depth, curve, size, lip, cap, metal, face, accent);
    }

    public RimDesign withCurve(int curve) {
        return new RimDesign(spokes, count, width, depth, curve, size, lip, cap, metal, face, accent);
    }

    public RimDesign withSize(Size size) {
        return new RimDesign(spokes, count, width, depth, curve, size, lip, cap, metal, face, accent);
    }

    public RimDesign withLip(Lip lip) {
        return new RimDesign(spokes, count, width, depth, curve, size, lip, cap, metal, face, accent);
    }

    public RimDesign withCap(Cap cap) {
        return new RimDesign(spokes, count, width, depth, curve, size, lip, cap, metal, face, accent);
    }

    public RimDesign withMetal(Metal metal) {
        return new RimDesign(spokes, count, width, depth, curve, size, lip, cap, metal, face, accent);
    }

    public RimDesign withFace(Face face) {
        return new RimDesign(spokes, count, width, depth, curve, size, lip, cap, metal, face, accent);
    }

    public RimDesign withAccent(DyeColor accent) {
        return new RimDesign(spokes, count, width, depth, curve, size, lip, cap, metal, face, accent);
    }
}
