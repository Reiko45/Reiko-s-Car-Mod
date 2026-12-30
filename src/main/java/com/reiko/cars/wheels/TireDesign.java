package com.reiko.cars.wheels;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartDesign;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.tuning.Upgrades;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * A tire as somebody's drawn it up at a Tire Press.
 *
 * @param width how wide it is, 0 to 3; 1 is as wide as they come
 * @param name what it says on the side of it, up to {@link #LONGEST} letters, or ""
 */
public record TireDesign(TreadPattern tread, Rubber rubber, Depth depth, int width, Size size, boolean studs, Wall wall, String name) implements WheelDesign {
    public static final int LONGEST = 14;
    public static final TireDesign PLAIN = new TireDesign(TreadPattern.Preset.HIGHWAY.pattern, Rubber.EVERYDAY, Depth.NORMAL, 1, Size.STANDARD, false, Wall.PLAIN, "");

    /** What's mixed into it. */
    public enum Rubber {
        EVERYDAY(0.0F, 0.0F, 0.0F, 1.0F, 4.0F, 0.1F), SOFT(0.07F, 0.02F, -0.02F, 1.5F, 5.0F, 0.08F), HARD(-0.07F, -0.04F, -0.04F, 0.6F, 4.0F, 0.11F),
        WINTER(-0.04F, 0.03F, 0.16F, 1.25F, 5.0F, 0.08F), RACE(0.14F, -0.06F, -0.15F, 2.4F, 8.0F, 0.06F);

        final float grip;
        final float wet;
        final float snow;
        final float wear;
        final float worth;
        /** How far from just right the heat can be when it's cured. */
        final float easy;

        Rubber(float grip, float wet, float snow, float wear, float worth, float easy) {
            this.grip = grip;
            this.wet = wet;
            this.snow = snow;
            this.wear = wear;
            this.worth = worth;
            this.easy = easy;
        }

        public Component displayName() {
            return word("rubber", this);
        }
    }

    /** How deep the grooves are. */
    public enum Depth {
        SHALLOW, NORMAL, DEEP;

        public Component displayName() {
            return word("depth", this);
        }
    }

    /** What's down the side of it. The letters are in the last color, for those that have any. */
    public enum Wall {
        PLAIN(0, 0x5A5C62), LETTERS(0, 0xE8E9EC), GOLD(0, 0xEDC044), WHITEWALL(0xE6E4DB, 0x2C2D30), RED_LINE(0xC92A2A, 0xE8E9EC), BLUE_LINE(0x2F6FE0, 0xE8E9EC);

        /** Its band, or 0 for none. */
        public final int band;
        public final int letters;

        Wall(int band, int letters) {
            this.band = band;
            this.letters = letters;
        }

        public Component displayName() {
            return word("wall", this);
        }
    }

    private static Component word(String what, Enum<?> which) {
        return Component.translatable("wheels.reikocars." + what + "." + which.name().toLowerCase(Locale.ROOT));
    }

    public TireDesign {
        width = Mth.clamp(width, 0, 3);
        name = tidy(name);
    }

    /** What of {@code text} can go on a tire: capitals, figures and a few marks. */
    public static String tidy(String text) {
        StringBuilder out = new StringBuilder();
        for (char c : text.toUpperCase(Locale.ROOT).toCharArray()) {
            if (WheelLetters.has(c) && out.length() < LONGEST) {
                out.append(c);
            }
        }
        return out.toString().strip();
    }

    @Override
    public String part() {
        return TIRE;
    }

    @Override
    public Component displayName() {
        return name.isEmpty() ? Component.translatable("wheels.reikocars.tire", rubber.displayName()) : Component.translatable("wheels.reikocars.tire_named", name);
    }

    @Override
    public byte[] bytes() {
        byte[] name = this.name.getBytes(StandardCharsets.US_ASCII);
        byte[] out = Arrays.copyOf(tread.bytes(), TreadPattern.BYTES + 2 + name.length);
        out[TreadPattern.BYTES] = (byte) (rubber.ordinal() | depth.ordinal() << 3 | width << 5 | (studs ? 128 : 0));
        out[TreadPattern.BYTES + 1] = (byte) (size.ordinal() | wall.ordinal() << 2);
        System.arraycopy(name, 0, out, TreadPattern.BYTES + 2, name.length);
        return out;
    }

    @Nullable
    static TireDesign of(byte[] bytes) {
        if (bytes.length < TreadPattern.BYTES + 2 || bytes.length > TreadPattern.BYTES + 2 + LONGEST) {
            return null;
        }
        int a = bytes[TreadPattern.BYTES] & 255;
        int b = bytes[TreadPattern.BYTES + 1] & 255;
        if ((a & 7) >= Rubber.values().length || (a >> 3 & 3) >= Depth.values().length || (b & 3) >= Size.values().length || (b >> 2) >= Wall.values().length) {
            return null;
        }
        return new TireDesign(TreadPattern.of(bytes), Rubber.values()[a & 7], Depth.values()[a >> 3 & 3], a >> 5 & 3, Size.byIndex(b & 3), a > 127, Wall.values()[b >> 2],
                new String(bytes, TreadPattern.BYTES + 2, bytes.length - TreadPattern.BYTES - 2, StandardCharsets.US_ASCII));
    }

    @Override
    public List<SizedIngredient> materials() {
        List<SizedIngredient> out = new ArrayList<>();
        out.add(SizedIngredient.of(Items.DRIED_KELP, 2 + width + depth.ordinal()));
        out.add(PartDesign.some("c:dyes/black", 1));
        switch (rubber) {
            case SOFT -> out.add(PartDesign.some("c:slime_balls", 1));
            case HARD -> out.add(PartDesign.some("minecraft:coals", 1));
            case WINTER -> out.add(PartDesign.some("minecraft:smelts_to_glass", 1));
            case RACE -> out.add(PartDesign.some("c:slime_balls", 2));
            default -> {
            }
        }
        if (studs) {
            out.add(PartDesign.some("c:nuggets/iron", 8));
        }
        switch (wall) {
            case LETTERS, WHITEWALL -> out.add(PartDesign.some("c:dyes/white", 1));
            case GOLD -> out.add(PartDesign.some("c:dyes/yellow", 1));
            case RED_LINE -> out.add(PartDesign.some("c:dyes/red", 1));
            case BLUE_LINE -> out.add(PartDesign.some("c:dyes/blue", 1));
            default -> {
            }
        }
        return out;
    }

    /** How wide it is, against one off the bench. */
    public float wide() {
        return 0.9F + 0.1F * width;
    }

    /** What it weighs, in kilograms. */
    public float mass() {
        return Math.round((6.2F + 1.2F * width + 1.2F * depth.ordinal() + (size == Size.BIG ? -0.6F : size == Size.SMALL ? 0.6F : 0.0F)) * 10.0F) / 10.0F;
    }

    private static float two(float value) {
        return Math.round(value * 100.0F) / 100.0F;
    }

    /** What a groove's worth, for how deep it is. */
    private float deep() {
        return depth == Depth.SHALLOW ? 0.6F : depth == Depth.DEEP ? 1.25F : 1.0F;
    }

    /** What it holds a dry road with, against 1 for an ordinary tire. */
    public float dry() {
        float block = 0.57F + 0.64F * tread.rubber - 0.08F * tread.squirm - 0.06F * tread.bite;
        return Mth.clamp(two(block + rubber.grip + 0.025F * (width - 1) + 0.03F * (size.ordinal() - 1) + (depth == Depth.SHALLOW ? 0.02F : depth == Depth.DEEP ? -0.04F : 0.0F)
                - (studs ? 0.03F : 0.0F)), 0.6F, 1.42F);
    }

    /** What it gains or loses of that in the wet. */
    public float wet() {
        return Mth.clamp(two(-0.36F + 1.45F * Math.min(0.36F, tread.open * deep()) + 0.3F * tread.sipes - 0.3F * Math.max(0.0F, 0.62F - tread.rubber) + rubber.wet - 0.015F * (width - 1)), -0.4F, 0.2F);
    }

    /** What it gains or loses in the snow. */
    public float snow() {
        return Mth.clamp(two(-0.25F + (0.4F * Math.min(0.5F, tread.bite) + 0.9F * Math.min(0.25F, tread.sipes) + 0.4F * Math.min(0.4F, tread.open)) * deep() + rubber.snow - 0.02F * (width - 1)),
                -0.35F, 0.5F);
    }

    /** What it holds on with in mud, and in sand: an ordinary one, 0.45 and 0.5. */
    public float mud() {
        return Mth.clamp(two(0.22F + (0.75F * Math.min(0.6F, tread.open) + 0.8F * Math.min(0.5F, tread.gaps)) * deep()), 0.2F, 1.15F);
    }

    public float sand() {
        return Mth.clamp(two(0.44F + 0.55F * Math.min(0.6F, tread.gaps) * deep() + 0.06F * width), 0.35F, 1.2F);
    }

    /** How much better than an ordinary one it climbs, 0 to 1. */
    public float rock() {
        float edges = Math.min(1.0F, 2.2F * tread.gaps + 1.2F * Math.max(0.0F, tread.bite - 0.15F));
        return Mth.clamp(two(edges * deep() * 0.6F + (rubber == Rubber.SOFT || rubber == Rubber.RACE ? 0.2F * Math.min(1.0F, edges * 2.0F) : 0.0F)), 0.0F, 1.0F);
    }

    /** How fast it wears, against an ordinary one. */
    public float wear() {
        return Mth.clamp(two(rubber.wear * (float) Math.pow(0.78F / Math.max(0.2F, tread.rubber), 0.5) * (depth == Depth.SHALLOW ? 1.25F : depth == Depth.DEEP ? 0.8F : 1.0F)), 0.4F, 4.0F);
    }

    /** What it keeps of its speed where there isn't a road. */
    private float rough() {
        return two(-0.05F + 0.3F * Math.min(0.6F, tread.gaps) * deep() + 0.12F * Math.min(0.4F, tread.open) + (size == Size.SMALL ? 0.03F : size == Size.BIG ? -0.03F : 0.0F));
    }

    /** What it's most like, of those a tuning shop sells. */
    public Upgrades.Tires kind() {
        return snow() >= 0.24F || studs || rubber == Rubber.WINTER ? Upgrades.Tires.WINTER : mud() >= 0.68F ? Upgrades.Tires.OFF_ROAD
                : dry() >= 1.08F || rubber == Rubber.RACE ? Upgrades.Tires.SPORT : Upgrades.Tires.STOCK;
    }

    @Override
    public CustomPart on(CustomPart plain) {
        Map<String, Float> stats = new HashMap<>();
        stats.put("grip", dry());
        stats.put("wet", wet());
        stats.put("snow", snow());
        stats.put("mud", mud());
        stats.put("sand", sand());
        stats.put("rough", rough());
        stats.put("patch", 1.0F + 0.08F * (width - 1));
        stats.put("wears", wear());
        if (rock() > 0.0F) {
            stats.put("rock", rock());
        }
        if (studs) {
            stats.put("studs", 0.35F);
        }
        stats.values().removeIf(value -> value == 0.0F);
        float worth = rubber.worth + 0.5F * width + (studs ? 2.0F : 0.0F) + (wall == Wall.PLAIN ? 0.0F : 0.3F);
        return new CustomPart(plain.index(), plain.id(), plain.kind(), mass(), List.of(worth / 2.0F, worth, worth + 30.0F, worth + 110.0F), Map.copyOf(stats), null, this);
    }

    /** How much better {@code tire} holds on for having been cured well: 1 for one off the bench. */
    public static double made(@Nullable Fitted tire) {
        return tire == null || tire.part().design() == null ? 1.0 : 1.0 + 0.3 * (tire.craft().level().quality - 1.0);
    }

    /** How fast {@code tire} wears, against one off the bench. */
    public static double wears(@Nullable Fitted tire) {
        return tire == null || tire.part().design() == null ? 1.0 : tire.part().stat("wears", 1.0F) * tire.craft().level().wear;
    }

    public TireDesign withTread(TreadPattern tread) {
        return new TireDesign(tread, rubber, depth, width, size, studs, wall, name);
    }

    public TireDesign withRubber(Rubber rubber) {
        return new TireDesign(tread, rubber, depth, width, size, studs, wall, name);
    }

    public TireDesign withDepth(Depth depth) {
        return new TireDesign(tread, rubber, depth, width, size, studs, wall, name);
    }

    public TireDesign withWidth(int width) {
        return new TireDesign(tread, rubber, depth, width, size, studs, wall, name);
    }

    public TireDesign withSize(Size size) {
        return new TireDesign(tread, rubber, depth, width, size, studs, wall, name);
    }

    public TireDesign withStuds(boolean studs) {
        return new TireDesign(tread, rubber, depth, width, size, studs, wall, name);
    }

    public TireDesign withWall(Wall wall) {
        return new TireDesign(tread, rubber, depth, width, size, studs, wall, name);
    }

    public TireDesign withName(String name) {
        return new TireDesign(tread, rubber, depth, width, size, studs, wall, name);
    }
}
