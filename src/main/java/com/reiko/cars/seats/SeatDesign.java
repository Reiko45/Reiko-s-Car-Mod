package com.reiko.cars.seats;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartDesign;
import com.reiko.cars.glass.Bits;
import com.reiko.cars.glass.ShareCode;
import com.reiko.cars.interior.Fabric;
import com.reiko.cars.interior.Stitch;
import com.reiko.cars.interior.Upholstery;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * A car's seats, as somebody's drawn them up at a Seat Bench: what's been picked for each {@link Pick}, and what they call them. What they're covered in is an
 * {@link Upholstery} like any other's, so they can be covered in something else later.
 */
public final class SeatDesign implements PartDesign {
    /** The part that's of somebody's own. */
    public static final String PART = "seat_handmade";
    /** What its {@link #code} starts with; and what one to share does. */
    public static final String LETTER = "s";
    public static final String MARK = "RKS1-";
    public static final int LONGEST = 300;
    public static final int LONGEST_NAME = 24;

    public static final Codec<SeatDesign> CODEC = Codec.STRING.comapFlatMap(code -> {
        SeatDesign design = of(code);
        return design == null ? DataResult.error(() -> "Not a seat: " + code) : DataResult.success(design);
    }, SeatDesign::code);

    public static final StreamCodec<ByteBuf, SeatDesign> STREAM_CODEC = ByteBufCodecs.stringUtf8(LONGEST).map(code -> {
        SeatDesign design = of(code);
        return design == null ? SeatDesign.PLAIN : design;
    }, SeatDesign::code);

    /** One that's nothing special. */
    public static final SeatDesign PLAIN = new SeatDesign(Pick.ALL.stream().mapToInt(pick -> pick.usual).toArray(), "");

    private final int[] picks;
    public final String name;
    private final String code;

    private SeatDesign(int[] picks, String name) {
        this.picks = picks;
        this.name = tidy(name);
        this.code = write();
    }

    /** What's been picked. */
    public int get(Pick pick) {
        return picks[pick.ordinal()];
    }

    public boolean is(Pick pick) {
        return get(pick) != 0;
    }

    public boolean isBench() {
        return get(Pick.KIND) == Pick.BENCH;
    }

    public Tube tube() {
        return Tube.values()[get(Pick.TUBE)];
    }

    /** What color the frame is. */
    public int tubeColor() {
        return tube().isPainted() ? get(Pick.TUBE_COLOR) : tube().rgb;
    }

    public Foam foam() {
        return Foam.values()[get(Pick.FOAM)];
    }

    /** What they're covered in. */
    public Upholstery cover() {
        return new Upholstery(Fabric.ALL.get(get(Pick.FABRIC)), Stitch.ALL.get(get(Pick.STITCH)), get(Pick.MAIN), get(Pick.INSERT), get(Pick.THREAD));
    }

    /** The letters that are sewn on. */
    public String letters() {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < Pick.LETTERS; i++) {
            out.append(Pick.letterOf(get(Pick.letter(i))));
        }
        return out.toString().strip();
    }

    /** Whether there's anything sewn on. */
    public boolean hasBadge() {
        return get(Pick.BADGE) == Pick.STAMPED || get(Pick.BADGE) == Pick.LETTERED && !letters().isEmpty();
    }

    /** Whether what's sewn on goes on the headrest: only if there's one for it. */
    public int badgeAt() {
        int at = get(Pick.BADGE_AT);
        return at == Pick.AT_HEAD && (!SeatForm.hasPillow(this) || get(Pick.HEAD) == Pick.ROLL) ? Pick.AT_SHOULDERS : at;
    }

    // ---- one like it ----

    public SeatDesign with(Pick pick, int value) {
        int to = Mth.clamp(value, 0, pick.most);
        if (get(pick) == to) {
            return this;
        }
        int[] out = picks.clone();
        out[pick.ordinal()] = to;
        return new SeatDesign(out, name);
    }

    public SeatDesign with(Pick pick, Enum<?> value) {
        return with(pick, value.ordinal());
    }

    public SeatDesign in(Upholstery cover) {
        return with(Pick.FABRIC, cover.fabric()).with(Pick.STITCH, cover.stitch()).with(Pick.MAIN, cover.main()).with(Pick.INSERT, cover.insert()).with(Pick.THREAD, cover.thread());
    }

    public SeatDesign stamped(String emblem, int where, int color) {
        return with(Pick.BADGE, Pick.STAMPED).with(Pick.BADGE_AT, where).with(Pick.EMBLEM, Math.max(0, java.util.Arrays.asList(com.reiko.cars.badge.Stamp.EMBLEMS).indexOf(emblem))).with(Pick.BADGE_COLOR, color);
    }

    public SeatDesign lettered(String letters) {
        SeatDesign out = this;
        for (int i = 0; i < Pick.LETTERS; i++) {
            out = out.with(Pick.letter(i), i < letters.length() ? Pick.numberOf(letters.charAt(i)) : 0);
        }
        return out;
    }

    public SeatDesign named(String name) {
        return new SeatDesign(picks, name);
    }

    /** No longer than there's room for, and nothing in it that isn't for reading. */
    public static String tidy(String name) {
        StringBuilder out = new StringBuilder();
        name.strip().codePoints().filter(letter -> letter >= ' ' && letter != '§' && !Character.isISOControl(letter)).limit(LONGEST_NAME).forEach(out::appendCodePoint);
        return out.toString().strip(); // (It can be cut off just after a space.)
    }

    // ---- as text ----

    private String write() {
        Bits bits = new Bits();
        for (Pick pick : Pick.ALL) {
            bits.put(get(pick), pick.bits());
        }
        byte[] said = name.getBytes(StandardCharsets.UTF_8);
        bits.put(said.length, 7);
        for (byte each : said) {
            bits.put(each & 255, 8);
        }
        return LETTER + Base64.getUrlEncoder().withoutPadding().encodeToString(bits.bytes());
    }

    @Override
    public String code() {
        return code;
    }

    /** The design {@code code} is of, or null if it isn't one. */
    @Nullable
    public static SeatDesign of(String code) {
        if (!code.startsWith(LETTER) || code.length() > LONGEST) {
            return null;
        }
        byte[] bytes;
        try {
            bytes = Base64.getUrlDecoder().decode(code.substring(LETTER.length()));
        } catch (IllegalArgumentException e) {
            return null;
        }
        int[] picks = new int[Pick.ALL.size()];
        Bits bits = new Bits(bytes, 0);
        for (Pick pick : Pick.ALL) {
            int value = bits.get(pick.bits());
            if (value > pick.most) {
                return null;
            }
            picks[pick.ordinal()] = value;
        }
        byte[] said = new byte[bits.get(7)];
        for (int i = 0; i < said.length; i++) {
            said[i] = (byte) bits.get(8);
        }
        SeatDesign out = bits.isShort() ? null : new SeatDesign(picks, new String(said, StandardCharsets.UTF_8));
        return out != null && out.code.equals(code) ? out : null;
    }

    /** A code to give somebody else. */
    public String share() {
        return ShareCode.of(MARK, code.substring(LETTER.length()));
    }

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    public static SeatDesign shared(String text) {
        String code = ShareCode.read(MARK, text);
        return code == null ? null : of(LETTER + code);
    }

    // ---- what it comes to ----

    @Override
    public String part() {
        return PART;
    }

    /** "Suede Bucket Seats", or what they're called. */
    @Override
    public Component displayName() {
        if (!name.isEmpty()) {
            return Component.translatable("seats.reikocars.named", name);
        }
        SeatPreset preset = SeatPreset.of(this);
        return preset != null ? Component.translatable("seats.reikocars.named", preset.displayName())
                : Component.translatable(isBench() ? "seats.reikocars.own.bench" : "seats.reikocars.own.bucket", cover().fabric().displayName());
    }

    /** How well a cover holds on to whoever's in it, 0 to 1. */
    private static float grips(Fabric fabric) {
        return switch (fabric) {
            case SUEDE -> 1.0F;
            case VELVET -> 0.8F;
            case CLOTH, PLAID -> 0.7F;
            case SCALES -> 0.45F;
            case FUR -> 0.4F;
            case LEATHER -> 0.35F;
            case FLAKE -> 0.15F;
        };
    }

    /** How well it holds you in a corner, 0 to 1: its sides count most, then what it's covered in. A bench has only the one side. */
    public float hold() {
        float sides = 0.0F;
        for (float up : new float[] {0.15F, 0.35F, 0.5F, 0.7F}) {
            sides += SeatForm.side(this, up) / 2.1F / 4.0F;
        }
        float lap = SeatForm.lapSide(this) / 1.3F;
        float snug = Mth.clamp((4.4F - SeatForm.half(this, 0.35F)) / 1.4F, 0.0F, 1.0F);
        float shaped = (0.72F * sides + 0.28F * lap) * (0.72F + 0.28F * snug) * foam().holds * (isBench() ? 0.4F : 1.0F);
        return Mth.clamp(0.78F * shaped + 0.22F * grips(cover().fabric()), 0.0F, 1.0F);
    }

    /** How much sooner the car goes where it's pointed with somebody held in place at the wheel, as a share. */
    public float turn() {
        return Math.max(0.0F, Math.round((0.045F * hold() - 0.006F) * 1000.0F) / 1000.0F);
    }

    /** How comfortable it is, 0 to 1: soft, thick, and not too deep to get out of. */
    public float comfort() {
        float thick = design(Pick.THICK);
        float room = 1.0F - 0.35F * SeatForm.side(this, 0.5F) / 2.1F;
        float under = switch (get(Pick.BASE)) {
            case Pick.COILS -> 0.2F;
            case Pick.PEDESTAL -> 0.05F;
            default -> 0.0F;
        };
        return Mth.clamp((0.18F + 0.42F * foam().soft + 0.2F * thick + 0.06F * design(Pick.LUMBAR) + (is(Pick.HEAD) ? 0.06F : 0.0F) + (is(Pick.ARMS) ? 0.08F : 0.0F)) * room + under, 0.0F, 1.0F);
    }

    private float design(Pick pick) {
        return (float) get(pick) / pick.most;
    }

    /** How much of rough ground it keeps from whoever's in it: the share of what's lost to that they get back, for not being shaken about. */
    public float smooths() {
        return Math.round(Math.max(0.0F, comfort() - 0.3F) * 0.043F * 1000.0F) / 1000.0F;
    }

    /** What they all weigh, in kilograms. */
    public float mass() {
        float tall = SeatForm.tall(this);
        float wide = 2.0F * SeatForm.half(this, 0.5F) * (isBench() ? 1.35F : 1.0F);
        float foam = (tall * wide * SeatForm.thick(this) + (SeatForm.ahead(this) + SeatForm.BEHIND) * wide * 2.0F) * 0.055F * foam().weighs;
        float pipes = 2.0F * tall + wide * 3.0F;
        for (float[] brace : SeatForm.braces(this, 0.0F)) {
            pipes += (float) Math.hypot(brace[2] - brace[0], brace[3] - brace[1]);
        }
        float shell = get(Pick.BACK) == Pick.SHELL ? tall * wide * 0.045F : 0.0F;
        float base = switch (get(Pick.BASE)) {
            case Pick.BRACKETS -> 2.0F;
            case Pick.PEDESTAL -> 9.0F;
            case Pick.COILS -> 8.0F;
            case Pick.LEGS -> 4.0F;
            default -> 5.0F;
        };
        float extra = (is(Pick.HEAD) ? 1.5F : 0.0F) + 2.0F * get(Pick.ARMS) + (is(Pick.HARNESS) ? 2.0F : 0.0F);
        return Math.round((pipes * 0.17F + shell) * tube().weighs + base * (0.4F + 0.6F * tube().weighs) + foam + extra);
    }

    private float worth() {
        float out = 6.0F + tube().worth + foam().worth + (is(Pick.HARNESS) ? 6.0F : 0.0F) + get(Pick.ARMS) + (is(Pick.PIPING) ? 1.0F : 0.0F) + (hasBadge() ? 2.0F : 0.0F);
        return out + switch (cover().fabric()) {
            case CLOTH, PLAID -> 1.0F;
            case LEATHER, FUR -> 3.0F;
            case SUEDE, VELVET, FLAKE -> 4.0F;
            case SCALES -> 5.0F;
        };
    }

    @Override
    public CustomPart on(CustomPart plain) {
        Map<String, Float> stats = new HashMap<>();
        if (turn() > 0.0F) {
            stats.put("turn", turn());
        }
        if (smooths() > 0.0F) {
            stats.put("rough", smooths());
        }
        if (is(Pick.HARNESS)) {
            stats.put("belt", 3.0F);
        }
        float worth = worth();
        return new CustomPart(plain.index(), plain.id(), plain.kind(), mass(), List.of(worth / 2.0F, worth, worth + 30.0F, worth + 110.0F), Map.copyOf(stats), cover(), this);
    }

    /** What their cover takes: the same as a roll of it off a Sewing Machine, which does as well. */
    public List<SizedIngredient> coverMaterials() {
        return cover().fabric().materials();
    }

    /** What the rest of them takes. */
    public List<SizedIngredient> frameMaterials() {
        Map<String, Integer> all = new LinkedHashMap<>();
        all.merge(tube().tag, tube().isWood() ? 2 : get(Pick.BACK) == Pick.SHELL ? 5 : 4, Integer::sum);
        if (!tube().isMetal() || get(Pick.BASE) == Pick.PEDESTAL || get(Pick.BASE) == Pick.COILS) {
            all.merge("c:ingots/iron", 1, Integer::sum);
        }
        all.merge(foam().tag, foam() == Foam.SPRUNG ? 6 : 2 + (get(Pick.THICK) > 3 ? 1 : 0), Integer::sum);
        if (is(Pick.HARNESS)) {
            all.merge("c:nuggets/iron", 3, Integer::sum);
        }
        if (is(Pick.HARNESS) || is(Pick.PIPING) || hasBadge()) {
            all.merge("c:strings", (is(Pick.HARNESS) ? 2 : 0) + (is(Pick.PIPING) ? 1 : 0) + (hasBadge() ? 1 : 0), Integer::sum);
        }
        if (tube().isPainted()) {
            all.merge("c:dyes", 1, Integer::sum);
        }
        return list(all);
    }

    private static List<SizedIngredient> list(Map<String, Integer> all) {
        List<SizedIngredient> out = new ArrayList<>();
        all.forEach((tag, count) -> out.add(PartDesign.some(tag, count)));
        return out;
    }

    @Override
    public List<SizedIngredient> materials() {
        List<SizedIngredient> out = new ArrayList<>(frameMaterials());
        for (SizedIngredient more : coverMaterials()) { // (what both of them want's only said once)
            int at = -1;
            for (int i = 0; i < out.size(); i++) {
                at = out.get(i).ingredient().equals(more.ingredient()) ? i : at;
            }
            if (at < 0) {
                out.add(more);
            } else {
                out.set(at, new SizedIngredient(more.ingredient(), out.get(at).count() + more.count()));
            }
        }
        return out;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof SeatDesign design && code.equals(design.code);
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
