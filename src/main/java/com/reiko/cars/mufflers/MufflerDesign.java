package com.reiko.cars.mufflers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartDesign;
import com.reiko.cars.glass.ShareCode;
import com.reiko.cars.sound.Muffling;
import com.reiko.cars.sound.Muffling.Kind;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * A muffler as somebody's drawn it up at a Muffler Bench: what shape its shell is and how big, what that's made of and what's over it, how wide the pipe through it is,
 * and what there is inside, one room after another from the engine's end. How it sounds comes of that alone ({@link Muffling} works it out), and so does how much it's
 * in an engine's way ({@link MufflerFlow}). What color it's painted isn't in here: only paint takes any.
 *
 * @param wide  how wide it is, in inches; as tall as that, if it's round
 * @param tall  how tall, in inches
 * @param bore  how wide the pipe through it is: a number of steps of {@link #WIDER} from {@link #THINNEST}
 */
public record MufflerDesign(Shell shell, int wide, int tall, Metal metal, Finish finish, int bore, List<Room> rooms, Packing packing, Extra extra) implements PartDesign {
    /** The part that's a muffler of somebody's own. */
    public static final String PART = "muffler_handmade";
    /** What its {@link #code} starts with, and what one to share does. */
    public static final String LETTER = "u";
    public static final String MARK = "RKU1-";
    private static final int LONGEST_CODE = 48;
    /** Bytes before the rooms, and for each of them. */
    private static final int HEAD = 3;
    private static final int EACH = 2;

    /** How many inches there are to one of a model's pixels. */
    public static final float INCHES = 2.46F;
    private static final double METRES = 0.0254;
    /** The least and the most a shell can be, in inches: whatever there's room for under every car. */
    public static final int NARROWEST = 4;
    public static final int WIDEST = 13;
    public static final int LOWEST = 3;
    public static final int TALLEST = 7;
    /** All the rooms together, and one by itself: in half inches. */
    public static final int SHORTEST = 12;
    public static final int LONGEST = 32;
    public static final int LEAST_ROOM = 3;
    public static final int MOST_ROOMS = 5;
    /** The pipe: the thinnest, how much wider each step is than the last, both in inches, and how many steps there are. */
    public static final float THINNEST = 1.5F;
    public static final float WIDER = 0.25F;
    public static final int WIDEST_BORE = 8;
    /** The most a room's {@link Room#tune} can be. */
    public static final int TUNES = 7;

    public static final Codec<MufflerDesign> CODEC = Codec.STRING.comapFlatMap(code -> {
        MufflerDesign design = of(code);
        return design == null ? DataResult.error(() -> "Not a muffler: " + code) : DataResult.success(design);
    }, MufflerDesign::code);

    public static final StreamCodec<ByteBuf, MufflerDesign> STREAM_CODEC = ByteBufCodecs.stringUtf8(LONGEST_CODE).map(code -> {
        MufflerDesign design = of(code);
        return design == null ? plain() : design;
    }, MufflerDesign::code);

    /** What one's made to till somebody says otherwise. */
    public static MufflerDesign plain() {
        return MufflerPreset.EVERYDAY.design;
    }

    /**
     * One room.
     *
     * @param length in half inches
     * @param tune   0 to {@link #TUNES}: how far out of line an open one's holes are, how tight a packed one's packed, how many holes there are into a resonator, or how far
     *               the pipes reach where the gas turns round
     */
    public record Room(Kind kind, int length, int tune) {
        public Room {
            length = Mth.clamp(length, LEAST_ROOM, LONGEST);
            tune = Mth.clamp(tune, 0, TUNES);
        }

        public Room as(Kind kind) {
            return new Room(kind, length, tune);
        }

        public Room withLength(int length) {
            return new Room(kind, length, tune);
        }

        public Room withTune(int tune) {
            return new Room(kind, length, tune);
        }
    }

    /** What shape it is, looked at from its end. */
    public enum Shell {
        ROUND(0.785F, 3.142F), OVAL(0.84F, 2.75F), BOX(0.97F, 3.8F);

        /** How much of a box round it it fills, and how far it is round it, for one as wide as it's tall. */
        final float fills;
        final float round;

        Shell(float fills, float round) {
            this.fills = fills;
            this.round = round;
        }

        public Component displayName() {
            return word("shell", this);
        }
    }

    /** What the shell's made of. */
    public enum Metal {
        /** Steel with aluminum over it: cheap, heavy, and quiet about it. Rusts in the end. */
        ALUMINIZED(1.0F, 0.0F, 0.0F, 0x9BA0A6, 0.15F),
        /** Keeps its looks. */
        STAINLESS(1.0F, 0.04F, 14.0F, 0xC6CAD1, 0.13F),
        /** Half the weight, and it rings: blue and purple at the engine's end. */
        TITANIUM(0.56F, 0.14F, 38.0F, 0xB9B0AC, 0.1F),
        /** Hardly there at all, with ends of titanium. It takes the edge off. */
        CARBON(0.36F, -0.04F, 52.0F, 0x2B2D31, 0.115F);

        /** What it weighs, against steel. */
        final float heavy;
        /** How much harsher it sounds than steel. */
        final float rasp;
        final float worth;
        public final int color;
        /** How far off just right the roller can push without the seam coming out any the worse. */
        public final float easy;

        Metal(float heavy, float rasp, float worth, int color, float easy) {
            this.heavy = heavy;
            this.rasp = rasp;
            this.worth = worth;
            this.color = color;
            this.easy = easy;
        }

        public Component displayName() {
            return word("metal", this);
        }
    }

    /** What's done with the outside of it. */
    public enum Finish {
        BRUSHED, POLISHED, BLACK, PAINTED;

        public Component displayName() {
            return word("finish", this);
        }
    }

    /** What's stuffed round the pipe in a packed room. */
    public enum Packing {
        /** What everybody uses. */
        FIBERGLASS(3600.0, 60_000.0, 0.9F),
        /** Has to be packed tight to be any good, and never burns out as long as anybody's kept one. */
        STEEL_WOOL(1300.0, 400_000.0, 2.6F),
        /** Spun rock: as quiet as fiberglass, and it doesn't mind the heat. */
        BASALT(4200.0, 200_000.0, 1.4F),
        /** Off a sheep: as quiet as any, packed loose, and the first to go. */
        WOOL(8200.0, 14_000.0, 0.6F);

        /** How hard it is to blow through when it's loose, in Pa s/m². */
        private final double soaks;
        /** How many blocks it's driven for before it's all gone. */
        public final double lasts;
        final float heavy;

        Packing(double soaks, double lasts, float heavy) {
            this.soaks = soaks;
            this.lasts = lasts;
            this.heavy = heavy;
        }

        /** The same packed to {@code tune}: twice as hard with every two steps, nearly. */
        double soaks(int tune) {
            return soaks * Math.pow(1.45, tune);
        }

        public Component displayName() {
            return word("packing", this);
        }
    }

    /** What else there is on it. */
    public enum Extra {
        NONE,
        /** A way round all of it, with a valve in: open, there's next to nothing in the way. */
        VALVE,
        /** A plate across the end with a slot in it. */
        WHISTLE;

        public Component displayName() {
            return word("extra", this);
        }
    }

    static Component word(String what, Enum<?> which) {
        return Component.translatable("mufflers.reikocars." + what + "." + which.name().toLowerCase(Locale.ROOT));
    }

    public MufflerDesign {
        tall = Mth.clamp(tall, LOWEST, TALLEST);
        if (shell == Shell.ROUND) {
            tall = Math.max(tall, NARROWEST);
            wide = tall;
        }
        wide = Mth.clamp(Math.max(wide, tall), NARROWEST, WIDEST);
        bore = Mth.clamp(bore, 0, WIDEST_BORE);
        rooms = List.copyOf(rooms);
        if (!hasPacking(rooms)) {
            packing = Packing.FIBERGLASS; // (so that two alike are alike)
        }
    }

    private static boolean hasPacking(List<Room> rooms) {
        return rooms.stream().anyMatch(room -> room.kind == Kind.PACKED);
    }

    @Override
    public String part() {
        return PART;
    }

    /** "Titanium Three-Room Muffler". */
    @Override
    public Component displayName() {
        return Component.translatable("mufflers.reikocars.muffler." + rooms.size(), metal.displayName());
    }

    // ---- how big it all is ----

    /** How long it is without its necks, in half inches. */
    public int length() {
        return rooms.stream().mapToInt(Room::length).sum();
    }

    /** How wide the pipe through it is, in inches. */
    public float inches() {
        return inches(bore);
    }

    public static float inches(int bore) {
        return THINNEST + bore * WIDER;
    }

    public boolean isPacked() {
        return hasPacking(rooms);
    }

    public boolean has(Kind kind) {
        return rooms.stream().anyMatch(room -> room.kind == kind);
    }

    public int count(Kind kind) {
        return (int) rooms.stream().filter(room -> room.kind == kind).count();
    }

    /** What keeps it from being made, as the end of a language key, or null if nothing does. */
    @Nullable
    public String trouble() {
        if (rooms.isEmpty() || rooms.size() > MOST_ROOMS || length() < SHORTEST || length() > LONGEST) {
            return "size";
        }
        if (tall < inches() + 1.0F) {
            return "bore";
        }
        // (Three pipes side by side, or a pair and one over them if it's as tall as it's wide.)
        return has(Kind.TURN) && (shell == Shell.ROUND ? tall < inches() * 2.2F + 0.3F : wide < inches() * 2.0F + 2.0F) ? "turn" : null;
    }

    /** Whether it can be made at all. */
    public boolean isSound() {
        return trouble() == null;
    }

    // ---- as text ----

    @Override
    public String code() {
        byte[] out = new byte[HEAD + rooms.size() * EACH];
        out[0] = (byte) (shell.ordinal() | metal.ordinal() << 2 | finish.ordinal() << 4 | extra.ordinal() << 6);
        out[1] = (byte) (wide - NARROWEST | tall - LOWEST << 4);
        out[2] = (byte) (bore | packing.ordinal() << 4);
        for (int i = 0; i < rooms.size(); i++) {
            Room room = rooms.get(i);
            out[HEAD + i * EACH] = (byte) (room.kind.ordinal() | room.tune << 2);
            out[HEAD + i * EACH + 1] = (byte) room.length;
        }
        return LETTER + Base64.getUrlEncoder().withoutPadding().encodeToString(out);
    }

    /** The design {@code code} is of, or null if it isn't one. */
    @Nullable
    public static MufflerDesign of(String code) {
        if (!code.startsWith(LETTER) || code.length() > LONGEST_CODE) {
            return null;
        }
        byte[] in;
        try {
            in = Base64.getUrlDecoder().decode(code.substring(LETTER.length()));
        } catch (IllegalArgumentException e) {
            return null;
        }
        int n = (in.length - HEAD) / EACH;
        if (n < 1 || n > MOST_ROOMS || in.length != HEAD + n * EACH) {
            return null;
        }
        int shell = in[0] & 3;
        int extra = in[0] >> 6 & 3;
        if (shell >= Shell.values().length || extra >= Extra.values().length) {
            return null;
        }
        List<Room> rooms = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            int all = in[HEAD + i * EACH];
            if (all < 0 || all >> 5 != 0) {
                return null;
            }
            rooms.add(new Room(Kind.values()[all & 3], in[HEAD + i * EACH + 1], all >> 2));
        }
        MufflerDesign out = new MufflerDesign(Shell.values()[shell], (in[1] & 15) + NARROWEST, (in[1] >> 4 & 15) + LOWEST, Metal.values()[in[0] >> 2 & 3], Finish.values()[in[0] >> 4 & 3], in[2] & 15,
                rooms, Packing.values()[in[2] >> 4 & 3], Extra.values()[extra]);
        // (Whatever had to be put right wasn't written by anybody's bench.)
        return out.isSound() && out.code().equals(code) ? out : null;
    }

    /** A code to give somebody else. */
    public String share() {
        return ShareCode.of(MARK, code().substring(LETTER.length()));
    }

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    public static MufflerDesign shared(String text) {
        String code = ShareCode.read(MARK, text);
        return code == null ? null : of(LETTER + code);
    }

    // ---- what it does to the sound ----

    /** How burnt its packing is goes by steps of this: sounds take a moment to make, and nobody'd hear the difference. */
    public static final int STEPS = 4;

    private static final int KEPT = 300;
    private static final Map<String, Muffling> INSIDES = new ConcurrentHashMap<>();
    private static final Map<String, Float> QUIETS = new ConcurrentHashMap<>();

    private static <T> void trim(Map<String, T> map) {
        if (map.size() > KEPT) {
            map.clear();
        }
    }

    /** What sound finds in there, with {@code burnt} of {@link #STEPS} of its packing gone. */
    public Muffling inside(int burnt) {
        trim(INSIDES);
        return INSIDES.computeIfAbsent(code() + burnt, key -> new Muffling(inches() * METRES, wide * METRES * tall * METRES * shell.fills, rooms.stream()
                .map(room -> new Muffling.Room(room.kind, room.length / 2.0 * METRES, room.tune / (double) TUNES, room.kind == Kind.PACKED ? packing.soaks(room.tune) : 0.0, room.kind == Kind.PACKED ? left(burnt) : 1.0)).toList()));
    }

    /** With all of it gone there's still a little stuck in the holes. */
    private static double left(int burnt) {
        return Math.pow(0.06, Mth.clamp(burnt, 0, STEPS) / (double) STEPS);
    }

    /** How many decibels it takes off an engine with {@code beats} to every two turns that goes up to {@code redline}, by the ear. */
    public float quiets(int beats, double redline, int burnt) {
        trim(QUIETS);
        long revs = Math.round(redline / 100.0);
        return QUIETS.computeIfAbsent(code() + burnt + "/" + beats + "/" + revs, key -> (float) inside(burnt).quiets(beats, revs * 100.0));
    }

    /** An engine to go by where nobody's said which: a V8 like most. */
    public static final int BEATS = 8;
    public static final double REDLINE = 6000.0;

    /** What's left of an engine's loudness behind it, as {@link com.reiko.cars.custom.ExhaustNote#loudness} has it: a meter behind the car says just what the bench did. */
    public float hush(int beats, double redline, int burnt) {
        return (float) Math.pow(10.0, -quiets(beats, redline, burnt) / com.reiko.cars.custom.ExhaustNote.METER);
    }

    /** How little it's in the way of the gas, 0 to 1. */
    public float free() {
        return (float) Mth.clamp(0.95 * Math.exp(-0.22 * squeeze()), 0.03, 0.95);
    }

    /** What the gas has to get through, for a pipe two and a quarter inches wide: about 1 for each room it has to find its way across. */
    private double squeeze() {
        return MufflerFlow.squeezes(this) * Math.pow(2.25 / inches(), 2.0);
    }

    /** How much of the low end it keeps against the top it loses, 0 to 1. */
    public float deep(int burnt) {
        Muffling in = inside(burnt);
        double low = (in.much(70.0) + in.much(110.0) + in.much(160.0)) / 3.0;
        double high = (in.much(500.0) + in.much(800.0) + in.much(1300.0)) / 3.0;
        return (float) Mth.clamp(Math.log10(low / Math.max(0.001, high)) * 0.55 - 0.05, 0.0, 1.0);
    }

    /** How harsh it is, 0 to 1: how much of the top gets out, and how thin what it's made of is. */
    public float rasp(int burnt) {
        Muffling in = inside(burnt);
        double top = 0.0;
        for (double hz : new double[] {1700.0, 2300.0, 3000.0, 3900.0, 5000.0}) {
            top += Math.min(1.0, Math.pow(in.much(hz), 0.75)) / 5.0;
        }
        return (float) Mth.clamp(0.06 + 0.85 * Math.pow(top, 0.7) + metal.rasp, 0.0, 1.0);
    }

    /** How much it chops the sound up into beats, 0 to 1: what goes round an empty room holds the next beat up. */
    public float chop() {
        double out = 0.0;
        for (Room room : rooms) {
            out += room.kind == Kind.OPEN ? (0.12 + 0.05 * room.tune) * Math.min(1.0, room.length / 8.0) : room.kind == Kind.PACKED ? -0.12 : room.kind == Kind.TURN ? -0.25 : 0.0;
        }
        return (float) Mth.clamp(out, 0.0, 0.85);
    }

    /** The one word there is for what it sounds like, as the end of a language key; null if there's nothing to it. */
    @Nullable
    public String like(int burnt) {
        return extra == Extra.WHISTLE ? "whistling" : chop() > 0.3F ? "choppy" : rasp(burnt) > 0.42F ? "raspy" : deep(burnt) > 0.33F ? "deep" : free() > 0.5F ? "open" : null;
    }

    // ---- what it comes to ----

    /** How far it is round the shell, in inches. */
    public float round() {
        return shell == Shell.ROUND ? tall * shell.round : shell.round * tall + 2.0F * (wide - tall);
    }

    /** What it weighs, in kilograms. */
    public float mass() {
        float long_ = length() / 2.0F;
        float skin = round() * long_ + 2.0F * wide * tall * shell.fills;
        float walls = 0.0F;
        float pipes = 0.0F;
        float fill = 0.0F;
        for (Room room : rooms) {
            float in = room.length / 2.0F;
            walls += wide * tall * shell.fills;
            pipes += inches() * 3.14F * in * (room.kind == Kind.OPEN ? 0.2F : room.kind == Kind.TURN ? 2.6F : 1.0F);
            fill += room.kind == Kind.PACKED ? in * (wide * tall * shell.fills - inches() * inches() * 0.785F) * 0.0021F * packing.heavy * (0.6F + 0.15F * room.tune) : 0.0F;
        }
        // (An inch of steel plate a sixteenth thick, both ways, is 8 grams.)
        float steel = 0.0085F * (skin * metal.heavy * 1.25F + (walls + pipes) * (metal == Metal.TITANIUM || metal == Metal.CARBON ? 0.6F : 1.0F));
        return Math.round((steel + fill + (extra == Extra.VALVE ? 1.4F : extra == Extra.WHISTLE ? 0.2F : 0.0F)) * 10.0F) / 10.0F;
    }

    @Override
    public List<SizedIngredient> materials() {
        List<SizedIngredient> out = new ArrayList<>();
        int much = Math.max(1, Math.round((round() * length() / 2.0F + rooms.size() * wide * tall) / 130.0F));
        switch (metal) {
            case ALUMINIZED -> out.add(PartDesign.some("c:ingots/iron", 2 + much));
            case STAINLESS -> {
                out.add(PartDesign.some("c:ingots/iron", 2 + much));
                out.add(PartDesign.some("c:gems/quartz", 1 + much / 2));
            }
            case TITANIUM -> {
                out.add(PartDesign.some("c:ingots/iron", 1 + much));
                out.add(PartDesign.some("c:gems/amethyst", 1 + much / 2));
                out.add(PartDesign.some("c:ingots/gold", 1));
            }
            case CARBON -> {
                out.add(PartDesign.some("c:ingots/iron", 1 + much / 2));
                out.add(SizedIngredient.of(Items.COAL, 2 + much));
                out.add(PartDesign.some("c:gems/amethyst", 1));
            }
        }
        int stuff = 0;
        for (Room room : rooms) {
            stuff += room.kind == Kind.PACKED ? room.length * (4 + room.tune) : 0;
        }
        if (stuff > 0) {
            int bits = Math.max(1, Math.round(stuff / 60.0F));
            out.add(switch (packing) {
                case FIBERGLASS -> PartDesign.some("c:glass_blocks", bits);
                case STEEL_WOOL -> PartDesign.some("c:nuggets/iron", bits * 4);
                case BASALT -> SizedIngredient.of(Items.BASALT, bits * 2);
                case WOOL -> PartDesign.some("minecraft:wool", bits);
            });
        }
        switch (extra) {
            case VALVE -> out.add(PartDesign.some("c:dusts/redstone", 2));
            case WHISTLE -> out.add(PartDesign.some("c:ingots/copper", 1));
            case NONE -> {
            }
        }
        return out;
    }

    @Override
    public CustomPart on(CustomPart plain) {
        Map<String, Float> stats = new HashMap<>();
        stats.put("paint", (float) (finish == Finish.PAINTED ? 0xBA2022 : 0xFFFFFF));
        stats.put("hush", hush(BEATS, REDLINE, 0));
        stats.put("free", free());
        stats.put("deep", deep(0));
        stats.put("rasp", rasp(0));
        stats.put("chop", chop());
        if (extra == Extra.VALVE) {
            stats.put("valve", 1.0F);
        }
        if (extra == Extra.WHISTLE) {
            stats.put("whistle", 0.85F);
        }
        float worth = 9.0F + metal.worth + 3.0F * rooms.size() + 0.4F * length() + (finish == Finish.BRUSHED ? 0.0F : 4.0F) + (extra == Extra.VALVE ? 22.0F : 0.0F);
        return new CustomPart(plain.index(), plain.id(), plain.kind(), mass(), List.of(worth / 2.0F, worth, worth + 24.0F, worth + 90.0F), Map.copyOf(stats), null, this);
    }

    // ---- one like it ----

    public MufflerDesign withShell(Shell shell) {
        // (Round, it's as tall as there's room for; and one that was round is as wide again.)
        int wide = this.shell == Shell.ROUND && shell != Shell.ROUND ? Math.min(WIDEST, tall * 2) : this.wide;
        return new MufflerDesign(shell, wide, tall, metal, finish, bore, rooms, packing, extra);
    }

    public MufflerDesign withSize(int wide, int tall) {
        return new MufflerDesign(shell, wide, tall, metal, finish, bore, rooms, packing, extra);
    }

    public MufflerDesign withMetal(Metal metal) {
        return new MufflerDesign(shell, wide, tall, metal, finish, bore, rooms, packing, extra);
    }

    public MufflerDesign withFinish(Finish finish) {
        return new MufflerDesign(shell, wide, tall, metal, finish, bore, rooms, packing, extra);
    }

    public MufflerDesign withBore(int bore) {
        return new MufflerDesign(shell, wide, tall, metal, finish, bore, rooms, packing, extra);
    }

    public MufflerDesign withPacking(Packing packing) {
        return new MufflerDesign(shell, wide, tall, metal, finish, bore, rooms, packing, extra);
    }

    public MufflerDesign withExtra(Extra extra) {
        return new MufflerDesign(shell, wide, tall, metal, finish, bore, rooms, packing, extra);
    }

    public MufflerDesign withRooms(List<Room> rooms) {
        return new MufflerDesign(shell, wide, tall, metal, finish, bore, rooms, packing, extra);
    }

    public MufflerDesign withRoom(int which, Room room) {
        List<Room> now = new ArrayList<>(rooms);
        now.set(which, room);
        return withRooms(now);
    }

    /** With the wall after room {@code which} moved {@code by} half inches back, as far as there's room on both sides of it. */
    public MufflerDesign withWall(int which, int by) {
        Room before = rooms.get(which);
        Room after = rooms.get(which + 1);
        int move = Mth.clamp(by, LEAST_ROOM - before.length, after.length - LEAST_ROOM);
        return withRoom(which, before.withLength(before.length + move)).withRoom(which + 1, after.withLength(after.length - move));
    }

    /** Made {@code to} half inches long: every room's longer or shorter, by as much of it as it has. */
    public MufflerDesign withLength(int to) {
        int want = Mth.clamp(to, Math.max(SHORTEST, rooms.size() * LEAST_ROOM), LONGEST);
        List<Room> now = new ArrayList<>(rooms);
        for (int i = 0; i < now.size(); i++) {
            now.set(i, now.get(i).withLength(Math.round((float) rooms.get(i).length * want / length())));
        }
        for (int left = want - now.stream().mapToInt(Room::length).sum(); left != 0; left -= Integer.signum(left)) { // (what's lost by rounding comes off the longest, or goes on the shortest)
            int at = 0;
            for (int i = 1; i < now.size(); i++) {
                boolean more = now.get(i).length > now.get(at).length;
                at = left < 0 == more ? i : at;
            }
            now.set(at, now.get(at).withLength(now.get(at).length + Integer.signum(left)));
        }
        return withRooms(now);
    }

    /** With a wall put up in the middle of room {@code which}: there are two of those now. Null if there's no room for that. */
    @Nullable
    public MufflerDesign split(int which) {
        Room room = rooms.get(which);
        if (rooms.size() >= MOST_ROOMS || room.length < LEAST_ROOM * 2) {
            return null;
        }
        List<Room> now = new ArrayList<>(rooms);
        now.set(which, room.withLength(room.length - room.length / 2));
        now.add(which + 1, room.withLength(room.length / 2));
        return withRooms(now);
    }

    /** With the wall between room {@code which} and the next one gone, or the one before if it's the last: they're one like {@code which}. Null if there's only one. */
    @Nullable
    public MufflerDesign joined(int which) {
        if (rooms.size() < 2) {
            return null;
        }
        int other = which < rooms.size() - 1 ? which + 1 : which - 1;
        List<Room> now = new ArrayList<>(rooms);
        now.set(which, rooms.get(which).withLength(rooms.get(which).length + rooms.get(other).length));
        now.remove(other);
        return withRooms(now);
    }
}
