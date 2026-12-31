package com.reiko.cars.casting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.FrameKind.EngineSize;
import com.reiko.cars.custom.PartDesign;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.glass.ShareCode;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * An engine block as somebody's drawn it up at an Engine Foundry: how its cylinders are set out, how wide those are and how far its pistons go in them, what it's
 * poured from, and how thick its walls are. What it all comes to is in its numbers, as with any other block; and everything there is for engines of its sort goes in it.
 *
 * @param bore   how wide its cylinders are, in millimeters
 * @param stroke how far its pistons go, in millimeters
 */
public record BlockDesign(BlockLayout layout, boolean diesel, int bore, int stroke, Metal metal, Walls walls) implements PartDesign {
    /** The part that's a block of somebody's own. */
    public static final String PART = "block_handmade";
    /** What its {@link #code} starts with, and what one to share does. */
    public static final String LETTER = "e";
    public static final String MARK = "RKC1-";
    private static final int LONGEST = 12;
    private static final int BYTES = 4;
    /** The biggest engine there's a frame for. */
    public static final int BIGGEST = 5;

    public static final BlockDesign PLAIN = new BlockDesign(BlockLayout.V8, false, 100, 80, Metal.IRON, Walls.ORDINARY);

    public static final Codec<BlockDesign> CODEC = Codec.STRING.comapFlatMap(code -> {
        BlockDesign design = of(code);
        return design == null ? DataResult.error(() -> "Not an engine block: " + code) : DataResult.success(design);
    }, BlockDesign::code);

    public static final StreamCodec<ByteBuf, BlockDesign> STREAM_CODEC = ByteBufCodecs.stringUtf8(LONGEST).map(code -> {
        BlockDesign design = of(code);
        return design == null ? PLAIN : design;
    }, BlockDesign::code);

    /** What it's poured from. */
    public enum Metal {
        /** What nearly all of them are: cheap, heavy, and it forgives a lot. */
        IRON(1.0F, 2.3F, 1.0F, 0x6E7276, 4.0F, 1.10F, 1.28F, 0.12F),
        /** Iron that's been stirred with something: it'd sooner bend than crack. */
        TOUGH_IRON(1.04F, 3.0F, 1.0F, 0x555A61, 16.0F, 1.13F, 1.24F, 0.10F),
        /** Half the weight, and quick to get rid of its heat. */
        ALUMINUM(0.52F, 1.9F, 0.92F, 0xB4B9C1, 12.0F, 1.07F, 1.23F, 0.10F),
        /** Lighter again. It isn't to be leaned on. */
        MAGNESIUM(0.36F, 1.55F, 0.95F, 0x9C9380, 24.0F, 1.07F, 1.155F, 0.085F),
        /** For looks, mostly. */
        BRONZE(1.12F, 2.1F, 0.95F, 0xB08347, 18.0F, 1.08F, 1.21F, 0.11F),
        /** Iron with a scrap of netherite in it. Nothing gets through that. */
        NETHERITE(0.95F, 4.2F, 0.96F, 0x4A4247, 90.0F, 1.16F, 1.24F, 0.08F);

        /** What it weighs, against iron. */
        final float heavy;
        /** The pressure it takes before it cracks: see {@link com.reiko.cars.custom.EnginePower}. */
        final float strong;
        /** How hot it runs. */
        final float hot;
        /** What it looks like, as it's cast. */
        public final int color;
        final float worth;
        /** How hot it pours best, from and to: 1 is just melted. */
        public final float low;
        public final float high;
        /** How far off just right it can be fed to the boring bar, or come out of the ladle, and nothing's the matter. */
        public final float easy;

        Metal(float heavy, float strong, float hot, int color, float worth, float low, float high, float easy) {
            this.heavy = heavy;
            this.strong = strong;
            this.hot = hot;
            this.color = color;
            this.worth = worth;
            this.low = low;
            this.high = high;
            this.easy = easy;
        }

        public Component displayName() {
            return word("metal", this);
        }
    }

    /** How much of it there is between one cylinder and the next, and round the outside. */
    public enum Walls {
        THIN(0.84F, 0.84F), ORDINARY(1.0F, 1.0F), THICK(1.24F, 1.2F);

        final float heavy;
        final float strong;

        Walls(float heavy, float strong) {
            this.heavy = heavy;
            this.strong = strong;
        }

        public Component displayName() {
            return word("walls", this);
        }
    }

    private static Component word(String what, Enum<?> which) {
        return Component.translatable("casting.reikocars." + what + "." + which.name().toLowerCase(Locale.ROOT));
    }

    /** How big each sort is as it's drawn, and where the middle of its crank is: see {@code sizes} in tools/models/custom.py. */
    private record Drawn(EngineSize size, float axis) {
        private static final Map<String, Drawn> ALL = new HashMap<>();

        static {
            for (Map.Entry<String, JsonElement> entry : CustomParts.json("frames").getAsJsonObject().getAsJsonObject("cast").entrySet()) {
                JsonObject in = entry.getValue().getAsJsonObject();
                List<Float> n = in.getAsJsonArray("size").asList().stream().map(JsonElement::getAsFloat).toList();
                ALL.put(entry.getKey(), new Drawn(new EngineSize(n.get(0), n.get(1), n.get(2), n.get(3)), in.getAsJsonArray("crank").get(0).getAsFloat()));
            }
        }
    }

    public BlockDesign {
        diesel &= layout.hasDiesel();
        bore = Mth.clamp(bore, layout.narrowest(diesel), layout.widest(diesel));
        stroke = Mth.clamp(stroke, layout.shortest(diesel), layout.longest(diesel));
    }

    @Override
    public String part() {
        return PART;
    }

    /** What engines like it are called among the parts: "v8". */
    public String family() {
        return layout.family(diesel);
    }

    /** "Aluminum Straight-Six Block". */
    @Override
    public Component displayName() {
        return Component.translatable("casting.reikocars.block", metal.displayName(), layout.displayName(diesel));
    }

    /** What it's called with everything in it: "3.2-Liter Straight-Six". */
    public Component builtName() {
        return Component.translatable("casting.reikocars.engine", String.format(Locale.ROOT, "%.1f", litres()), layout.displayName(diesel));
    }

    // ---- as text ----

    @Override
    public String code() {
        int all = layout.ordinal() | (diesel ? 32 : 0) | metal.ordinal() << 6 | walls.ordinal() << 9 | bore << 11 | stroke << 19;
        byte[] out = new byte[BYTES];
        for (int i = 0; i < BYTES; i++) {
            out[i] = (byte) (all >> 8 * i);
        }
        return LETTER + Base64.getUrlEncoder().withoutPadding().encodeToString(out);
    }

    /** The design {@code code} is of, or null if it isn't one. */
    @Nullable
    public static BlockDesign of(String code) {
        if (!code.startsWith(LETTER) || code.length() > LONGEST) {
            return null;
        }
        byte[] bytes;
        try {
            bytes = Base64.getUrlDecoder().decode(code.substring(LETTER.length()));
        } catch (IllegalArgumentException e) {
            return null;
        }
        if (bytes.length != BYTES) {
            return null;
        }
        int all = 0;
        for (int i = 0; i < BYTES; i++) {
            all |= (bytes[i] & 255) << 8 * i;
        }
        int layout = all & 31;
        int metal = all >> 6 & 7;
        int walls = all >> 9 & 3;
        if (all >>> 27 != 0 || layout >= BlockLayout.values().length || metal >= Metal.values().length || walls >= Walls.values().length) {
            return null;
        }
        BlockDesign design = new BlockDesign(BlockLayout.values()[layout], (all & 32) != 0, all >> 11 & 255, all >> 19 & 255, Metal.values()[metal], Walls.values()[walls]);
        return design.code().equals(code) ? design : null; // (nothing that isn't made like that)
    }

    /** A code to give somebody else. */
    public String share() {
        return ShareCode.of(MARK, code().substring(LETTER.length()));
    }

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    public static BlockDesign shared(String text) {
        String code = ShareCode.read(MARK, text);
        return code == null ? null : of(LETTER + code);
    }

    // ---- how big it is ----

    private float wider() {
        return (float) bore / layout.bore(diesel) - 1.0F;
    }

    private float longer() {
        return (float) stroke / layout.stroke(diesel) - 1.0F;
    }

    /** How it differs from the one that's drawn: wider cylinders make it longer, and more so the more there are in a row; a longer stroke makes it taller, or wider. */
    public Stretch stretch() {
        float b = wider();
        float s = longer();
        float axis = Drawn.ALL.get(family()).axis;
        return switch (layout.sort) {
            case INLINE -> new Stretch(1.0F + 0.45F * b, 1.0F + 0.65F * s, 1.0F + 0.8F * b, axis);
            case VEE -> new Stretch(1.0F + 0.6F * s + 0.15F * b, 1.0F + 0.6F * s + 0.15F * b, 1.0F + 0.8F * b, axis);
            case FLAT -> new Stretch(1.0F + 0.6F * s, 1.0F + 0.4F * b, 1.0F + 0.8F * b, axis);
            // (Theirs are in a row across the frame.)
            case BIKE -> new Stretch(1.0F + 0.6F * b, 1.0F + 0.45F * s, 1.0F + 0.35F * b + (layout == BlockLayout.VTWIN ? 0.3F * s : 0.0F), axis);
        };
    }

    /** How big it is with everything on it, in the models' pixels. */
    public EngineSize size() {
        EngineSize drawn = Drawn.ALL.get(family()).size;
        Stretch by = stretch();
        return new EngineSize(by.up(drawn.top()), drawn.side() * by.x(), drawn.half() * by.z(), by.up(drawn.port()));
    }

    /** Which of its models {@code part} has in it: what's drawn for engines of its sort, stretched as it is. */
    public String model(CustomPart part) {
        boolean own = diesel && (part.kind() == PartKind.HEADS || part.kind() == PartKind.PISTONS || part.kind() == PartKind.ENGINE);
        boolean sold = CustomParts.byId("block_" + family()) != null; // (those have everything drawn for them)
        return stretch().of(own || sold ? family() : layout.family(false));
    }

    /** How long, how tall and how wide an engine can be to go where others that size do, smallest first; for each way of setting out cylinders. */
    private static final float[][] LONG = {{3.15F, 3.95F, 5.35F, 5.95F, 8.0F}, {2.6F, 3.35F, 4.15F, 5.95F, 8.0F}, {3.3F, 3.95F, 5.0F, 5.95F, 8.0F}, {2.05F, 2.55F, 3.3F, 3.6F, 4.0F}};
    private static final float[][] TALL = {{6.4F, 6.6F, 7.0F, 7.4F, 8.3F}, {5.1F, 5.1F, 5.2F, 5.6F, 6.6F}, {5.2F, 5.2F, 5.3F, 5.6F, 6.0F}, {8.0F, 8.8F, 8.9F, 9.1F, 9.3F}};
    private static final float[][] WIDE = {{2.9F, 3.0F, 3.2F, 3.4F, 3.8F}, {5.2F, 5.2F, 5.4F, 5.7F, 6.3F}, {5.5F, 5.6F, 5.7F, 6.0F, 6.3F}, {2.5F, 3.1F, 3.6F, 4.4F, 4.9F}};

    /** How big a frame it wants, 1 to {@link #BIGGEST}, by the engines that come in one piece; or one more than that, if there's none it goes in. */
    public int room() {
        return room(size().half());
    }

    /** The same, if how long it is weren't the matter: see {@link com.reiko.cars.custom.FrameKind#hasRoomFor}. */
    public int roomAcross() {
        return room(0.0F);
    }

    private int room(float half) {
        EngineSize size = size();
        int sort = layout.sort.ordinal();
        for (int room = 1; room <= BIGGEST; room++) {
            if (half <= LONG[sort][room - 1] && size.top() <= TALL[sort][room - 1] && size.side() <= WIDE[sort][room - 1]) {
                return room;
            }
        }
        return BIGGEST + 1;
    }

    /** Whether there's a frame anywhere that it'd go in. */
    public boolean isSound() {
        return room() <= BIGGEST;
    }

    // ---- what it comes to ----

    public float litres() {
        return layout.cylinders * Mth.PI / 4.0F * bore * bore * stroke / 1.0E6F;
    }

    /** The revs it's at its best at: long strokes make for quick pistons, and big ones are heavy. */
    public int rpm() {
        double rpm = 30000.0 * layout.speed(diesel) / layout.stroke(diesel) * Math.pow(1.0 + longer(), -0.65) * Math.pow(1.0 + wider(), -0.15);
        return (int) Math.round(rpm / 50.0) * 50;
    }

    /** What it makes there with stock parts in it, in horsepower. */
    public int power() {
        return Math.round(litres() * rpm() / 1000.0F * layout.makes(diesel));
    }

    /** What the block weighs by itself, in kilograms. */
    public float mass() {
        double iron = 36.0 * Math.pow(litres(), 0.62) * (1.0 + 0.012 * (layout.cylinders - 4)) * (diesel ? 1.32 : 1.0) * (layout.isBike() ? 0.62 : 1.0);
        return Math.max(2.0F, Math.round(iron * metal.heavy * walls.heavy));
    }

    /** What everything that goes in it weighs, against the same in an ordinary V8. */
    private float scale() {
        return (float) (0.33 * Math.pow(litres(), 0.7) * (diesel ? 1.36 : layout.isBike() ? 0.84 : 1.0));
    }

    /** The pressure it takes, against what an ordinary engine makes. */
    public float strong() {
        return metal.strong * walls.strong;
    }

    @Override
    public List<SizedIngredient> materials() {
        // (Seven or eight kilograms to an ingot, as with the blocks a Parts Bench turns out.)
        int much = Mth.clamp(Math.round(mass() / metal.heavy / 7.5F), 2, 48);
        List<SizedIngredient> out = new ArrayList<>(switch (metal) {
            case IRON -> List.of(PartDesign.some("c:ingots/iron", much));
            case TOUGH_IRON -> List.of(PartDesign.some("c:ingots/iron", much), PartDesign.some("c:gems/amethyst", 1 + much / 6));
            case ALUMINUM -> List.of(PartDesign.some("c:ingots/iron", Math.max(2, much * 3 / 4)), PartDesign.some("c:gems/quartz", 1 + much / 3));
            case MAGNESIUM -> List.of(PartDesign.some("c:ingots/iron", Math.max(2, much * 2 / 3)), PartDesign.some("c:gems/quartz", 1 + much / 3), PartDesign.some("c:dusts/glowstone", 1 + much / 3));
            case BRONZE -> List.of(PartDesign.some("c:ingots/copper", much + much / 4));
            case NETHERITE -> List.of(PartDesign.some("c:ingots/iron", much), SizedIngredient.of(net.minecraft.world.item.Items.NETHERITE_SCRAP, 1 + much / 12));
        });
        out.add(PartDesign.some("minecraft:coals", 2 + much / 6));
        out.add(PartDesign.some("minecraft:smelts_to_glass", 2 + much / 4)); // (its mold's made of sand)
        return out;
    }

    @Override
    public CustomPart on(CustomPart plain) {
        Map<String, Float> stats = new HashMap<>();
        float litres = litres();
        int rpm = rpm();
        stats.put("hp", (float) power());
        stats.put("rpm", (float) rpm);
        stats.put("litres", Math.round(litres * 100.0F) / 100.0F);
        stats.put("cylinders", (float) layout.cylinders);
        stats.put("size", (float) room());
        stats.put("scale", scale());
        stats.put("strong", strong());
        stats.put("paint", (float) metal.color);
        stats.put("heat", (layout.air ? 0.85F : diesel ? 0.88F : 1.0F) * metal.hot);
        double burn = 0.62 * Math.pow(litres, 0.48) * (diesel ? 0.72 : layout.isBike() ? 0.6 + 0.095 * rpm / 1000.0 : 1.0);
        stats.put("burn", (float) burn);
        // (How high it sounds: a big cylinder's lower than a small one, and a diesel turns so slowly that it counts for more.)
        stats.put("redline", Mth.clamp((float) (rpm / 1000.0 * (diesel ? 0.21 : layout.isBike() ? 0.135 : 0.178 * Math.pow(litres / layout.cylinders / 0.5, -0.25))), 0.4F, 1.8F));
        if (layout.air) {
            stats.put("air", 1.0F);
        }
        if (diesel) {
            stats.put("fuel", 1.0F);
            stats.put("carry", Math.min(0.6F, 0.068F * (float) Math.pow(litres, 0.86)));
        }
        if (layout.isBike()) {
            stats.put("bike", 1.0F);
            stats.put("toy", 2.0F);
        }
        float worth = 4.0F + mass() / metal.heavy * 0.22F + metal.worth * (0.4F + 0.12F * litres);
        return new CustomPart(plain.index(), plain.id(), plain.kind(), mass(), List.of(worth / 2.0F, worth, worth + 30.0F, worth + 110.0F), Map.copyOf(stats), null, this);
    }

    // ---- one like it ----

    /** One set out another way, as big as that's drawn. */
    public BlockDesign withLayout(BlockLayout layout, boolean diesel) {
        diesel &= layout.hasDiesel();
        return new BlockDesign(layout, diesel, layout.bore(diesel), layout.stroke(diesel), metal, walls);
    }

    public BlockDesign withBore(int bore) {
        return new BlockDesign(layout, diesel, bore, stroke, metal, walls);
    }

    public BlockDesign withStroke(int stroke) {
        return new BlockDesign(layout, diesel, bore, stroke, metal, walls);
    }

    public BlockDesign withMetal(Metal metal) {
        return new BlockDesign(layout, diesel, bore, stroke, metal, walls);
    }

    public BlockDesign withWalls(Walls walls) {
        return new BlockDesign(layout, diesel, bore, stroke, metal, walls);
    }
}
