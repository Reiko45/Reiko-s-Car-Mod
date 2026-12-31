package com.reiko.cars.springs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartDesign;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.glass.Bits;
import com.reiko.cars.glass.ShareCode;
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

/** A pair of springs or of shocks, or a motorcycle's fork or what holds its tail up, as somebody's drawn it up at a Spring Bench: what's been picked for each {@link Pick}, and what they call it. */
public final class SpringDesign implements PartDesign {
    /** What a {@link #code} starts with: a coil's, and that of something with oil in it. Which of those it is comes next. And what one to share starts with. */
    public static final String COIL = "j";
    public static final String OIL = "n";
    static final String COIL_MARK = "RKJ1-";
    static final String OIL_MARK = "RKN1-";
    public static final int LONGEST = 200;
    public static final int LONGEST_NAME = 24;

    public static final Codec<SpringDesign> CODEC = Codec.STRING.comapFlatMap(code -> {
        SpringDesign design = of(code);
        return design == null ? DataResult.error(() -> "Not a spring, or a shock: " + code) : DataResult.success(design);
    }, SpringDesign::code);

    public static final StreamCodec<ByteBuf, SpringDesign> STREAM_CODEC = ByteBufCodecs.stringUtf8(LONGEST).map(code -> {
        SpringDesign design = of(code);
        return design == null ? plain(What.SPRINGS) : design;
    }, SpringDesign::code);

    public final What what;
    private final byte[] picks;
    public final String name;
    private final String code;
    @Nullable
    private SpringSums coil;
    @Nullable
    private DamperSums damper;

    private SpringDesign(What what, byte[] picks, String name) {
        this.what = what;
        this.picks = picks;
        this.name = tidy(name);
        this.code = write();
    }

    /** One that's nothing special. */
    public static SpringDesign plain(What what) {
        List<Pick> all = Pick.of(what);
        byte[] picks = new byte[all.size()];
        for (int i = 0; i < picks.length; i++) {
            picks[i] = (byte) all.get(i).usual;
        }
        return new SpringDesign(what, picks, "");
    }

    /** What's been picked; for something this has none of, the least there is of it. */
    public int get(Pick pick) {
        int at = Pick.of(what).indexOf(pick);
        return at < 0 ? 0 : picks[at];
    }

    public boolean is(Pick pick) {
        return get(pick) != 0;
    }

    public DashColor color(Pick pick) {
        return DashColor.values()[get(pick)];
    }

    public Steel steel() {
        return Steel.values()[get(Pick.STEEL)];
    }

    /** What its spring does. (Only of a pair of springs: the rest go by how stiff they're said to be.) */
    public SpringSums coil() {
        if (coil == null) {
            coil = new SpringSums(this);
        }
        return coil;
    }

    /** What its oil does. */
    public DamperSums damper() {
        if (damper == null) {
            damper = new DamperSums(this);
        }
        return damper;
    }

    /** Whether it can be made at all: a spring has to have some room between its turns. */
    public boolean isSound() {
        return !what.isDry() || coil().isSound();
    }

    // ---- one like it ----

    public SpringDesign with(Pick pick, int value) {
        int at = Pick.of(what).indexOf(pick);
        int to = Mth.clamp(value, 0, pick.most);
        if (at < 0 || picks[at] == to) {
            return this;
        }
        byte[] out = picks.clone();
        out[at] = (byte) to;
        return new SpringDesign(what, out, name);
    }

    public SpringDesign with(Pick pick, Enum<?> value) {
        return with(pick, value.ordinal());
    }

    public SpringDesign named(String name) {
        return new SpringDesign(what, picks, name);
    }

    /** No longer than there's room for, and nothing in it that isn't for reading. */
    public static String tidy(String name) {
        StringBuilder out = new StringBuilder();
        name.strip().codePoints().filter(letter -> letter >= ' ' && letter != '\u00a7' && !Character.isISOControl(letter)).limit(LONGEST_NAME).forEach(out::appendCodePoint);
        return out.toString();
    }

    // ---- as text ----

    private String write() {
        Bits bits = new Bits();
        List<Pick> all = Pick.of(what);
        for (int i = 0; i < picks.length; i++) {
            bits.put(picks[i], all.get(i).bits());
        }
        byte[] said = name.getBytes(StandardCharsets.UTF_8);
        bits.put(said.length, 7);
        for (byte each : said) {
            bits.put(each & 255, 8);
        }
        return what.code() + what.letter + Base64.getUrlEncoder().withoutPadding().encodeToString(bits.bytes());
    }

    @Override
    public String code() {
        return code;
    }

    /** Whether {@code code} is of one of these, by how it starts. */
    public static boolean isOne(String code) {
        return code.startsWith(COIL) || code.startsWith(OIL);
    }

    /** The design {@code code} is of, or null if it isn't one. */
    @Nullable
    public static SpringDesign of(String code) {
        What what = code.length() < 3 || code.length() > LONGEST ? null : What.of(code.charAt(1));
        if (what == null || !code.startsWith(what.code())) {
            return null;
        }
        byte[] bytes;
        try {
            bytes = Base64.getUrlDecoder().decode(code.substring(2));
        } catch (IllegalArgumentException e) {
            return null;
        }
        List<Pick> all = Pick.of(what);
        byte[] picks = new byte[all.size()];
        Bits bits = new Bits(bytes, 0);
        for (int i = 0; i < picks.length; i++) {
            int value = bits.get(all.get(i).bits());
            if (value > all.get(i).most) {
                return null;
            }
            picks[i] = (byte) value;
        }
        byte[] said = new byte[bits.get(7)];
        for (int i = 0; i < said.length; i++) {
            said[i] = (byte) bits.get(8);
        }
        SpringDesign out = bits.isShort() ? null : new SpringDesign(what, picks, new String(said, StandardCharsets.UTF_8));
        return out != null && out.code.equals(code) ? out : null;
    }

    /** A code to give somebody else. */
    public String share() {
        return ShareCode.of(what.mark(), code.substring(1));
    }

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    public static SpringDesign shared(String text) {
        for (What what : new What[] {What.SPRINGS, What.SHOCKS}) {
            String code = ShareCode.read(what.mark(), text);
            if (code != null) {
                return of(what.code() + code);
            }
        }
        return null;
    }

    // ---- what it comes to ----

    @Override
    public String part() {
        return what.part;
    }

    /** "Corner Carver Springs", or what it's called. */
    @Override
    public Component displayName() {
        if (!name.isEmpty()) {
            return Component.translatable("springs.reikocars.named." + what.key(), name);
        }
        SpringPreset preset = SpringPreset.of(this);
        if (preset != null) {
            return Component.translatable("springs.reikocars.named." + what.key(), preset.displayName());
        }
        return switch (what) {
            case SPRINGS -> Component.translatable("springs.reikocars.own.springs", steel().displayName());
            case SHOCKS, COILOVER -> Component.translatable("springs.reikocars.own." + what.key(), Pick.MAKE.says(what, get(Pick.MAKE)));
            case FORK -> Component.translatable("springs.reikocars.own.fork", Pick.TUBE.says(what, get(Pick.TUBE)));
        };
    }

    /** What it all weighs, both of them together, in kilograms. */
    public float mass() {
        float out = switch (what) {
            case SPRINGS -> 2.0F * coil().weighs() + 1.6F;
            case SHOCKS -> 1.6F + 0.9F * get(Pick.BODY) + (get(Pick.MAKE) == Pick.TWIN_TUBE ? 1.4F : get(Pick.MAKE) == Pick.MONO_TUBE ? 0.6F : 2.0F) + 0.2F * get(Pick.STROKE) + 0.3F * covers();
            case FORK -> 8.5F + 0.75F * get(Pick.TUBE) - (is(Pick.FLIP) ? 2.0F : 0.0F) + 0.35F * get(Pick.LONG) + 0.3F * get(Pick.STROKE) + 0.6F * covers();
            case COILOVER -> 2.6F + 0.4F * get(Pick.BODY) + (get(Pick.MAKE) == Pick.TWIN_TUBE ? 0.6F : get(Pick.MAKE) >= Pick.BOTTLE ? 0.8F : 0.0F) + 0.05F * get(Pick.RATE) + 0.3F * covers();
        };
        return Math.round(out * 10.0F) / 10.0F;
    }

    private int covers() {
        return get(Pick.COVER) == Pick.SHROUD ? 2 : is(Pick.COVER) ? 1 : 0;
    }

    @Override
    public CustomPart on(CustomPart plain) {
        Map<String, Float> stats = new HashMap<>();
        float worth = what.isDry() ? sprung(stats) : damped(stats);
        stats.put("paint", (float) color(Pick.COLOR).rgb);
        return new CustomPart(plain.index(), plain.id(), plain.kind(), mass(), List.of(worth / 2.0F, worth, worth + 30.0F, worth + 110.0F), Map.copyOf(stats), null, this);
    }

    private static void put(Map<String, Float> stats, String name, float value) {
        float tidy = Math.round(value * 1000.0F) / 1000.0F;
        if (tidy != 0.0F) {
            stats.put(name, tidy);
        }
    }

    /** What a pair of springs does to an ordinary car. (The same sort of numbers as the ready-made ones have: see tools/custom/setuplist.py.) */
    private float sprung(Map<String, Float> stats) {
        SpringSums sums = coil();
        float down = sums.down(SpringSums.ORDINARY_LOAD);
        float stiff = Mth.clamp(sums.stiffAt(Math.min(down, sums.room() - 1.0F)) / SpringSums.ORDINARY_RATE, 0.3F, 4.0F);
        float lift = Mth.clamp((sums.free - down - SpringSums.ORDINARY_HEIGHT) / SpringSums.PIXEL, -2.0F, 2.6F);
        float left = sums.left(SpringSums.ORDINARY_LOAD);
        boolean grows = get(Pick.WOUND) != Pick.EVEN;
        float harder = (float) Math.log(stiff);
        // (One with nowhere left to go hits the end of it on every bump, and that's as rough as no spring at all.)
        float short_ = Mth.clamp((70.0F - left) / 70.0F, 0.0F, 1.0F);
        put(stats, "stiff", stiff);
        put(stats, "lift", lift);
        put(stats, "turn", 0.1F * harder - 0.05F * short_ - (sums.bows() ? 0.04F : 0.0F) - 0.02F * Math.max(0.0F, lift));
        put(stats, "rough", Mth.clamp(-0.18F * harder + (grows ? 0.04F : 0.0F) + 0.06F * Math.max(0.0F, lift) - 0.16F * short_, -0.35F, 0.25F));
        put(stats, "carry", Mth.clamp((sums.force(sums.room()) / SpringSums.ORDINARY_LOAD - 2.6F) * 0.09F, -0.08F, 0.25F) * (grows ? 1.1F : 1.0F));
        put(stats, "travel", Mth.clamp((left - 150.0F) / 1200.0F, 0.0F, 0.1F));
        stats.put("up", (float) Tired.WORST);
        return 5.0F + steel().worth + 0.25F * get(Pick.WIRE) + (grows ? 3.0F : 0.0F) + (get(Pick.FORM) == Pick.STRAIGHT ? 0.0F : 2.0F);
    }

    /** And what a pair of shocks, a fork, or what holds a motorcycle's tail up does. */
    private float damped(Map<String, Float> stats) {
        DamperSums sums = damper();
        int knobs = get(Pick.KNOBS);
        put(stats, "damps", sums.damps());
        put(stats, "squash", sums.squash);
        put(stats, "rebound", sums.rebound);
        put(stats, "grip", sums.grip());
        float worth = 8.0F + 5.0F * knobs + 2.0F * covers() + (get(Pick.FINISH) == Pick.GOLD ? 6.0F : 1.5F * get(Pick.FINISH));
        if (what == What.SHOCKS) {
            boolean pipes = get(Pick.MAKE) == Pick.BYPASS;
            put(stats, "turn", Mth.clamp(0.03F * (float) (Math.log(sums.damps()) / Math.log(2.0)), -0.03F, 0.025F) - (pipes ? 0.02F : 0.0F));
            put(stats, "rough", (pipes ? 0.1F : 0.0F) + 0.0006F * sums.further() - 0.05F * sums.harsh() - 0.03F * Math.max(0.0F, sums.squash - 1.6F));
            put(stats, "travel", Math.max(0.0F, sums.further() / 1200.0F));
        } else {
            stats.put("bike", 1.0F);
            put(stats, "stiff", sums.stiff());
            boolean fork = what == What.FORK;
            float higher = fork ? sums.further() / 90.0F : (get(Pick.HIGH) - Pick.USUAL_HIGH) / 2.0F;
            float longer = fork ? (get(Pick.LONG) - Pick.USUAL_LONG) / 2.0F : 0.0F;
            put(stats, "lift", higher);
            put(stats, "long", longer);
            put(stats, "turn", (fork ? 0.018F * get(Pick.TUBE) - 0.02F + (is(Pick.FLIP) ? 0.03F : 0.0F) - 0.026F * Math.max(0.0F, longer) : 0.02F + (get(Pick.MAKE) >= Pick.BOTTLE ? 0.03F : 0.015F * get(Pick.MAKE)))
                    - 0.015F * Math.max(0.0F, higher));
            put(stats, "rough", Math.max(-0.1F, 0.3F * higher + (get(Pick.WOUND) == Pick.EVEN ? 0.0F : 0.05F) - 0.05F * sums.harsh()));
        }
        if (what == What.SHOCKS && knobs == Pick.ONE_KNOB) {
            stats.put("up", 5.0F); // (what an ordinary adjustable one has: a click does both ways at once)
            stats.put("down", 5.0F);
        } else if (knobs != Pick.NO_KNOBS) {
            stats.put("ways", what == What.SHOCKS ? 2.0F : knobs == Pick.ONE_KNOB ? 1.0F : 3.0F);
            stats.put("clicks", (float) Clicks.MOST);
        }
        return worth + 2.5F * (what == What.FORK ? get(Pick.TUBE) + (is(Pick.FLIP) ? 4 : 0) : get(Pick.BODY) + 2 * get(Pick.MAKE));
    }

    @Override
    public List<SizedIngredient> materials() {
        Map<String, Integer> all = new LinkedHashMap<>();
        switch (what) {
            case SPRINGS -> {
                all.merge("c:ingots/iron", Math.max(2, Math.round(coil().weighs() / Math.min(1.0F, coil().steel.dense / 7.8F) * 1.1F)), Integer::sum);
                switch (steel()) {
                    case CARBON -> all.merge("minecraft:coals", 1, Integer::sum);
                    case VANADIUM -> all.merge("c:gems/lapis", 2, Integer::sum);
                    case SILICON -> all.merge("c:gems/quartz", 3, Integer::sum);
                    case STAINLESS -> all.merge("c:ingots/copper", 2, Integer::sum);
                    case TITANIUM -> all.merge("c:gems/diamond", 1, Integer::sum);
                }
            }
            case SHOCKS -> all.merge("c:ingots/iron", 2 + (get(Pick.BODY) + 1) / 2 + (get(Pick.MAKE) == Pick.BYPASS ? 2 : 0), Integer::sum);
            case FORK -> all.merge("c:ingots/iron", 4 + get(Pick.TUBE) / 2 + get(Pick.LONG) / 4, Integer::sum);
            case COILOVER -> all.merge("c:ingots/iron", 3 + get(Pick.BODY) / 2, Integer::sum);
        }
        if (!what.isDry()) {
            all.merge("c:slime_balls", 1 + (get(Pick.OIL) >= 6 ? 1 : 0), Integer::sum);
            if (get(Pick.MAKE) >= Pick.BOTTLE) {
                all.merge("c:ingots/copper", 1, Integer::sum);
            }
            if (is(Pick.KNOBS)) {
                all.merge("c:nuggets/gold", 4 * get(Pick.KNOBS), Integer::sum);
            }
            if (is(Pick.COVER)) {
                all.merge(get(Pick.COVER) == Pick.BOOTS ? "c:leathers" : "c:nuggets/iron", get(Pick.COVER) == Pick.BOOTS ? 1 : 4, Integer::sum);
            }
            if (get(Pick.FINISH) == Pick.GOLD) {
                all.merge("c:nuggets/gold", 4, Integer::sum);
            }
        }
        all.merge("c:dyes", 1, Integer::sum);
        List<SizedIngredient> out = new ArrayList<>();
        all.forEach((tag, count) -> out.add(PartDesign.some(tag, count)));
        return out;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof SpringDesign design && code.equals(design.code);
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
