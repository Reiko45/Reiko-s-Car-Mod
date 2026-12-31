package com.reiko.cars.grips;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartDesign;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.dashboard.Job;
import com.reiko.cars.glass.Bits;
import com.reiko.cars.glass.ShareCode;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/** A steering wheel, or a gear lever and its knob, as somebody's drawn it up at a Carving Bench: what's been picked for each {@link Choice}, and what they call it. */
public final class GripDesign implements PartDesign {
    /** The parts that are of somebody's own. */
    public static final String WHEEL = "wheel_handmade";
    public static final String KNOB = "shifter_handmade";
    /** What its {@link #code} starts with, and what comes next, which says which it is; and what one to share starts with. */
    public static final String LETTER = "v";
    private static final char FOR_WHEEL = 'w';
    private static final char FOR_KNOB = 'k';
    public static final String MARK = "RKV1-";
    public static final int LONGEST = 200;
    public static final int LONGEST_NAME = 24;
    /** The shortest a lever can be to be quicker than most; and how small a wheel is that's neither quicker nor slower. */
    private static final int SHORT = 2;
    private static final int USUAL = 36;

    public static final Codec<GripDesign> CODEC = Codec.STRING.comapFlatMap(code -> {
        GripDesign design = of(code);
        return design == null ? DataResult.error(() -> "Not a steering wheel, or a knob: " + code) : DataResult.success(design);
    }, GripDesign::code);

    public static final StreamCodec<ByteBuf, GripDesign> STREAM_CODEC = ByteBufCodecs.stringUtf8(LONGEST).map(code -> {
        GripDesign design = of(code);
        return design == null ? plain(true) : design;
    }, GripDesign::code);

    private final boolean wheel;
    private final byte[] picks;
    public final String name;
    private final String code;

    private GripDesign(boolean wheel, byte[] picks, String name) {
        this.wheel = wheel;
        this.picks = picks;
        this.name = tidy(name);
        this.code = write();
    }

    /** One that's nothing special. */
    public static GripDesign plain(boolean wheel) {
        List<Choice> all = wheel ? Choice.WHEEL : Choice.KNOB;
        byte[] picks = new byte[all.size()];
        for (Choice choice : all) {
            picks[choice.index()] = (byte) choice.usual;
        }
        return new GripDesign(wheel, picks, "");
    }

    /** The one that's {@code build}'s steering wheel, or gear lever; or null if that's not one of somebody's own. */
    @Nullable
    public static GripDesign on(Build build, boolean wheel) {
        CustomPart part = build.part(wheel ? PartSlot.STEERING_WHEEL : PartSlot.SHIFTER);
        return part != null && part.design() instanceof GripDesign design ? design : null;
    }

    public boolean isWheel() {
        return wheel;
    }

    /** What's been picked. */
    public int get(Choice choice) {
        if (choice.wheel != wheel) {
            throw new IllegalArgumentException(choice + " isn't about one of these");
        }
        return picks[choice.index()];
    }

    public boolean is(Choice choice) {
        return get(choice) != 0;
    }

    public DashColor color(Choice choice) {
        return DashColor.values()[get(choice)];
    }

    public Stuff stuff(Choice choice) {
        return Stuff.values()[get(choice)];
    }

    /** What it's carved out of. */
    public Stuff stuff() {
        return stuff(wheel ? Choice.STUFF : Choice.KNOB_STUFF);
    }

    public DashColor stuffColor() {
        return color(wheel ? Choice.STUFF_COLOR : Choice.KNOB_COLOR);
    }

    /** What's over its part numbered {@code zone}: {@link Choice#BARE}, {@link Choice#FIRST} or {@link Choice#SECOND}. */
    public int zone(int zone) {
        return get(Choice.zone(wheel, zone));
    }

    public int zones() {
        return wheel ? Choice.ZONES : Choice.KNOB_ZONES;
    }

    /** The first or the second thing it's wrapped in, and the color of that. */
    public Covering covering(int which) {
        return Covering.values()[get(which == Choice.FIRST ? wheel ? Choice.COVER_A : Choice.KNOB_COVER_A : wheel ? Choice.COVER_B : Choice.KNOB_COVER_B)];
    }

    public DashColor coverColor(int which) {
        return color(which == Choice.FIRST ? wheel ? Choice.COLOR_A : Choice.KNOB_COLOR_A : wheel ? Choice.COLOR_B : Choice.KNOB_COLOR_B);
    }

    public int stitch() {
        return get(wheel ? Choice.STITCH : Choice.KNOB_STITCH);
    }

    public DashColor thread() {
        return color(wheel ? Choice.THREAD : Choice.KNOB_THREAD);
    }

    /** Whether there's any of it that part {@code zone} would be on: a rim with its top left out has no top to cover. */
    public boolean isThere(int zone) {
        return !wheel || GripForm.zoneEnd(zone) > GripForm.openTop(this) && GripForm.zoneStart(zone) < 180.0F - GripForm.openBottom(this);
    }

    /** How much of it is bare, how much is wrapped, and how much of that's sewn: each 0 to 1. */
    public float bare() {
        return 1.0F - wrapped();
    }

    public float wrapped() {
        return covered(false);
    }

    public float sewn() {
        return stitch() == Choice.NO_STITCH ? 0.0F : covered(true);
    }

    private float covered(boolean sewn) {
        float all = 0.0F;
        float some = 0.0F;
        for (int i = 0; i < zones(); i++) {
            float much = wheel ? Math.max(0.0F, Math.min(GripForm.zoneEnd(i), 180.0F - GripForm.openBottom(this)) - Math.max(GripForm.zoneStart(i), GripForm.openTop(this))) : 1.0F;
            all += much;
            some += zone(i) != Choice.BARE && (!sewn || covering(zone(i)).isSewn()) ? much : 0.0F;
        }
        return some / all;
    }

    /** How many spokes there are. */
    public int spokes() {
        int out = 0;
        for (int i = 0; wheel && i < Choice.SPOKE_PLACES; i++) {
            out += hasSpoke(i) ? i == 0 || i == Choice.SPOKE_PLACES - 1 ? 1 : 2 : 0;
        }
        return out;
    }

    /** Whether there's one at place {@code which}, and any rim there for it to go to. */
    public boolean hasSpoke(int which) {
        return is(Choice.spoke(which)) && GripForm.isThere(this, which * GripForm.SPOKE_STEP);
    }

    /** Whether it can be made at all: a rim has to be held on by something, and one that's in two pieces by a spoke to each (they come in pairs, but for the ones straight up and down). */
    public boolean isSound() {
        if (!wheel) {
            return true;
        }
        boolean halves = is(Choice.OPEN_TOP) && is(Choice.OPEN_BOTTOM);
        for (int i = 0; i < Choice.SPOKE_PLACES; i++) {
            if (hasSpoke(i) && (!halves || i != 0 && i != Choice.SPOKE_PLACES - 1)) {
                return true;
            }
        }
        return false;
    }

    /** What the button numbered {@code which} does. */
    public Job job(int which) {
        return Job.values()[get(Choice.job(which))];
    }

    /** The letters in the middle of it, or on top of it. */
    public String letters() {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            out.append(Choice.letter(get(Choice.letter(wheel, i))));
        }
        return out.toString().strip();
    }

    // ---- one like it ----

    public GripDesign with(Choice choice, int value) {
        if (choice.wheel != wheel || get(choice) == Mth.clamp(value, 0, choice.most)) {
            return this;
        }
        byte[] out = picks.clone();
        out[choice.index()] = (byte) Mth.clamp(value, 0, choice.most);
        return new GripDesign(wheel, out, name);
    }

    public GripDesign with(Choice choice, Enum<?> value) {
        return with(choice, value.ordinal());
    }

    public GripDesign named(String name) {
        return new GripDesign(wheel, picks, name);
    }

    /** No longer than there's room for, and nothing in it that isn't for reading. */
    public static String tidy(String name) {
        StringBuilder out = new StringBuilder();
        name.strip().codePoints().filter(letter -> letter >= ' ' && letter != '§' && !Character.isISOControl(letter)).limit(LONGEST_NAME).forEach(out::appendCodePoint);
        return out.toString();
    }

    // ---- as text ----

    private String write() {
        Bits bits = new Bits();
        for (Choice choice : wheel ? Choice.WHEEL : Choice.KNOB) {
            bits.put(get(choice), choice.bits());
        }
        byte[] said = name.getBytes(StandardCharsets.UTF_8);
        bits.put(said.length, 7);
        for (byte each : said) {
            bits.put(each & 255, 8);
        }
        return LETTER + (wheel ? FOR_WHEEL : FOR_KNOB) + Base64.getUrlEncoder().withoutPadding().encodeToString(bits.bytes());
    }

    @Override
    public String code() {
        return code;
    }

    /** The design {@code code} is of, or null if it isn't one. */
    @Nullable
    public static GripDesign of(String code) {
        if (!code.startsWith(LETTER) || code.length() < 3 || code.length() > LONGEST || code.charAt(1) != FOR_WHEEL && code.charAt(1) != FOR_KNOB) {
            return null;
        }
        byte[] bytes;
        try {
            bytes = Base64.getUrlDecoder().decode(code.substring(2));
        } catch (IllegalArgumentException e) {
            return null;
        }
        boolean wheel = code.charAt(1) == FOR_WHEEL;
        List<Choice> all = wheel ? Choice.WHEEL : Choice.KNOB;
        byte[] picks = new byte[all.size()];
        Bits bits = new Bits(bytes, 0);
        for (Choice choice : all) {
            int value = bits.get(choice.bits());
            if (value > choice.most) {
                return null;
            }
            picks[choice.index()] = (byte) value;
        }
        byte[] said = new byte[bits.get(7)];
        for (int i = 0; i < said.length; i++) {
            said[i] = (byte) bits.get(8);
        }
        GripDesign out = bits.isShort() ? null : new GripDesign(wheel, picks, new String(said, StandardCharsets.UTF_8));
        return out != null && out.code.equals(code) ? out : null;
    }

    /** A code to give somebody else. */
    public String share() {
        return ShareCode.of(MARK, code.substring(LETTER.length()));
    }

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    public static GripDesign shared(String text) {
        String code = ShareCode.read(MARK, text);
        return code == null ? null : of(LETTER + code);
    }

    // ---- what it comes to ----

    @Override
    public String part() {
        return wheel ? WHEEL : KNOB;
    }

    /** "Walnut Steering Wheel", or what it's called. */
    @Override
    public Component displayName() {
        String what = wheel ? "wheel" : "knob";
        if (!name.isEmpty()) {
            return Component.translatable("grips.reikocars.named." + what, name);
        }
        GripPreset preset = GripPreset.of(this);
        if (preset != null) {
            return Component.translatable("grips.reikocars.named." + what, preset.displayName());
        }
        // (What there's most of to see is what it's called after.)
        return Component.translatable("grips.reikocars.own." + what, wrapped() > 0.6F ? covering(mostly()).displayName() : stuff().displayName());
    }

    /** Which of the two coverings there's most of. */
    private int mostly() {
        float[] much = new float[3];
        for (int i = 0; i < zones(); i++) {
            much[zone(i)] += wheel ? GripForm.zoneEnd(i) - GripForm.zoneStart(i) : 1.0F;
        }
        return much[Choice.FIRST] >= much[Choice.SECOND] ? Choice.FIRST : Choice.SECOND;
    }

    /** How well hands hold on to it, 0 to 1: what's under them at the sides counts most, and then how it's shaped. */
    public float hold() {
        if (!wheel) {
            float sum = 0.0F;
            for (int i = 0; i < Choice.KNOB_ZONES; i++) {
                sum += holds(i) * new float[] {0.25F, 0.45F, 0.3F}[i];
            }
            float shaped = get(Choice.SECTION) == Choice.CIRCLE ? 0.0F : 0.08F;
            return Mth.clamp(sum + shaped + 0.02F * get(Choice.TWIST), 0.0F, 1.0F);
        }
        float[] counts = {0.0F, 0.3F, 0.5F, 0.2F, 0.0F};
        float sum = 0.0F;
        for (int i = 0; i < counts.length; i++) {
            sum += isThere(i) ? holds(i) * counts[i] : 0.0F;
        }
        float shaped = switch (get(Choice.GRIP)) {
            case Choice.THUMBS -> 0.08F;
            case Choice.FINGERS -> 0.12F;
            case Choice.FACETED, Choice.TWISTED -> 0.05F;
            case Choice.BEADED -> 0.07F;
            default -> 0.0F;
        };
        // (Thin ones cut into your hands, and fat ones don't fit in them.)
        return Mth.clamp(sum + shaped - 0.02F * Math.abs(get(Choice.THICK) - 4), 0.0F, 1.0F);
    }

    private float holds(int zone) {
        return zone(zone) == Choice.BARE ? stuff().sort.holds : covering(zone(zone)).holds;
    }

    /** How much sooner a car goes where it's pointed with this, as a share: small wheels are quick, and big ones slow; and it helps to have hold of it. */
    public float turn() {
        return Math.round((0.0024F * (USUAL - GripForm.centimeters(this)) + 0.03F * (hold() - 0.6F)) * 1000.0F) / 1000.0F;
    }

    /** The same in something heavy, that wants a big one to lean on. */
    public float heavyTurn() {
        return Math.round((0.0018F * (GripForm.centimeters(this) - USUAL - 4) + 0.03F * (hold() - 0.6F)) * 1000.0F) / 1000.0F;
    }

    /** Whether it's quicker from one gear to the next: with paddles behind it, or a short enough lever. */
    public boolean isQuick() {
        return wheel ? is(Choice.PADDLES) : get(Choice.LEVER) <= SHORT;
    }

    /** What the knob itself weighs, in grams. */
    public int knobGrams() {
        return Math.round(GripForm.knobVolume(this) * stuff().dense);
    }

    /** How much of a worn gearbox's trouble a heavy knob carries it through, 0 to {@code 0.6}. */
    public float carries() {
        return wheel ? 0.0F : Math.round(Mth.clamp((knobGrams() - 150) / 1100.0F, 0.0F, 0.6F) * 100.0F) / 100.0F;
    }

    /** What it all weighs, in kilograms. */
    public float mass() {
        float out;
        if (wheel) {
            float r = GripForm.tube(this);
            float rim = Mth.PI * r * r * GripForm.length(this) * 0.244F * 0.6F * stuff().dense;
            out = 0.5F + rim + spokes() * (0.08F + 0.03F * get(Choice.SPOKES_WIDE)) * (0.5F + 0.4F * stuff(Choice.SPOKES_STUFF).dense) + 0.4F * wrapped() + 0.1F * get(Choice.BUTTONS) + (is(Choice.PADDLES) ? 0.2F : 0.0F)
                    + (is(Choice.SPINNER) ? 0.2F : 0.0F);
        } else {
            out = 1.2F + knobGrams() / 1000.0F + 0.12F * get(Choice.LEVER) * (0.4F + 0.12F * stuff(Choice.LEVER_STUFF).dense) + GripForm.base(this) * 0.5F * (0.5F + 0.3F * stuff(Choice.BASE_STUFF).dense);
        }
        return Math.round(out * 10.0F) / 10.0F;
    }

    private float worth() {
        float out = 2.0F + stuff().worth;
        boolean[] in = {false, false, false};
        for (int i = 0; i < zones(); i++) {
            in[zone(i)] |= isThere(i);
        }
        for (int which = Choice.FIRST; which <= Choice.SECOND; which++) {
            out += in[which] ? covering(which).worth : 0.0F;
        }
        out += sewn() > 0.0F ? 2.0F : 0.0F;
        return wheel ? out + stuff(Choice.SPOKES_STUFF).worth * 0.4F + (is(Choice.PADDLES) ? 6.0F : 0.0F) + (is(Choice.SPINNER) ? 1.5F : 0.0F) + 2.0F * get(Choice.BUTTONS)
                : out * 0.8F + stuff(Choice.COLLAR).worth * 0.1F + stuff(Choice.LEVER_STUFF).worth * 0.3F + stuff(Choice.BASE_STUFF).worth * 0.4F;
    }

    @Override
    public CustomPart on(CustomPart plain) {
        Map<String, Float> stats = new HashMap<>();
        if (wheel) {
            stats.put("turn", turn());
        } else {
            stats.put("carries", carries());
        }
        if (isQuick()) {
            stats.put("quick", 1.0F);
        }
        float worth = worth();
        return new CustomPart(plain.index(), plain.id(), plain.kind(), mass(), List.of(worth / 2.0F, worth, worth + 30.0F, worth + 110.0F), Map.copyOf(stats), null, this);
    }

    @Override
    public List<SizedIngredient> materials() {
        Map<String, Integer> all = new java.util.LinkedHashMap<>();
        boolean dye = stuff().isColored();
        all.merge(stuff().tag, wheel ? stuff().sort == Stuff.Sort.WOOD ? 2 : 3 : stuff().sort == Stuff.Sort.WOOD ? 1 : 2, Integer::sum);
        int[] covers = new int[3];
        for (int i = 0; i < zones(); i++) {
            covers[zone(i)] += isThere(i) ? 1 : 0;
        }
        if (wheel) {
            Stuff spokes = stuff(Choice.SPOKES_STUFF);
            all.merge(spokes.tag, 1 + spokes() / 3, Integer::sum);
            dye |= spokes.isColored();
            if (is(Choice.PADDLES)) {
                all.merge("c:ingots/iron", 1, Integer::sum);
            }
            if (is(Choice.BUTTONS) || is(Choice.PADDLES)) {
                all.merge("c:dusts/redstone", 1 + get(Choice.BUTTONS), Integer::sum);
            }
        } else {
            all.merge("c:ingots/iron", 2, Integer::sum);
            all.merge(stuff(Choice.LEVER_STUFF).tag, 1, Integer::sum);
            all.merge(stuff(Choice.BASE_STUFF).tag, 1, Integer::sum);
            dye |= stuff(Choice.BASE_STUFF).isColored();
        }
        for (int which = Choice.FIRST; which <= Choice.SECOND; which++) {
            if (covers[which] > 0) {
                Covering covering = covering(which);
                all.merge(covering.tag, (covering == Covering.CORD ? 2 : 1) * (wheel ? (covers[which] + 2) / 2 : 1), Integer::sum);
            }
        }
        if (sewn() > 0.0F) {
            all.merge("c:strings", wheel ? 2 : 1, Integer::sum);
        }
        if (dye) {
            all.merge("c:dyes", 1, Integer::sum);
        }
        List<SizedIngredient> out = new ArrayList<>();
        all.forEach((tag, count) -> out.add(PartDesign.some(tag, count)));
        return out;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof GripDesign design && code.equals(design.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return code;
    }
}
