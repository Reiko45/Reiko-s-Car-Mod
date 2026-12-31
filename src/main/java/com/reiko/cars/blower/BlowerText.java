package com.reiko.cars.blower;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.turbo.TurboText;
import com.reiko.cars.turbo.Turbos;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** What there is to say about superchargers that are built by hand, and what turns them: for tooltips, and for whoever's working on one. */
public final class BlowerText {
    /** The boost a bench says how big an engine a pair of rotors is good for at, in psi; and how fast ordinary pulleys turn them. */
    public static final double MIDDLING = 8.0;
    private static final double ORDINARY = Pulleys.CRANK.stock / Pulleys.BLOWER.stock;

    private BlowerText() {
    }

    /** What a supercharger that's finished does, and what it's good for. */
    public static List<Component> built(Fitted blower) {
        List<Component> out = new ArrayList<>();
        BlowerSpec spec = Blowers.spec(blower, ORDINARY, 100.0, false);
        if (spec.sort() == BlowerSpec.Sort.WHEEL) {
            line(out, "blower_wheel", Math.round(spec.litres()));
            line(out, "turbo_feeds", TurboText.round(spec.feeds()));
        } else {
            RotorCut cut = RotorCut.of(blower.part(), blower.inside().get(PartSlot.BLOWER_ROTORS));
            line(out, "blower_rotors", inches(cut.inches()), cut.lobes().displayName(), cut.twist());
            line(out, "blower_gap", cut.gap(), cut.even().displayName());
            line(out, "blower_litres", hundredths(spec.litres()));
            line(out, "blower_suits", litres(suits(cut, blower.part())));
        }
        line(out, "blower_turns", thousands(spec.turns()));
        line(out, "snout", Math.round(spec.snout()));
        double mass = blower.part().mass();
        for (Fitted in : blower.inside().fitted()) {
            mass += in.part().mass();
        }
        line(out, "mass", Math.round(mass));
        return out;
    }

    /** What one part of it does; {@code good}, by how well it's made. */
    public static void stats(List<Component> out, CustomPart part, float good) {
        if (part.group() != PartKind.Group.BLOWER) {
            return;
        }
        if (part.stat("small") > 0) {
            line(out, Blowers.isHead(part) ? "takes_wheels" : "takes_rotors", (int) part.stat("small"), (int) part.stat("large"));
        }
        if (part.stat("turns") > 0) {
            line(out, "blower_turns", thousands(part.stat("turns")));
        }
        share(out, "blower_drag", part.stat("rubs", 1.0F) - 1.0F);
        share(out, "blower_speed", part.stat("whirls", 1.0F) - 1.0F);
        if (part.kind() == PartKind.BLOWER_BEARINGS) {
            line(out, "blower_slack", TurboText.tenths(part.stat("slack")));
        }
        if (part.stat("grows") > 0) {
            line(out, "blower_grows", TurboText.tenths(part.stat("grows")));
        }
        share(out, "blower_slips", part.stat("slips", 1.0F) - 1.0F);
        if (part.stat("soft") > 0) {
            line(out, "blower_soft");
        }
        if (part.stat("whines") > 0) {
            line(out, part.stat("whines") > 0.9F ? "whines_much" : part.stat("whines") > 0.3F ? "whines" : "whines_little");
        }
        if (part.stat("snout") > 0) {
            line(out, "snout", Math.round(part.stat("snout") * Math.sqrt(good)));
        }
        if (part.stat("rests") > 0) {
            line(out, "blower_rests");
        }
        if (part.stat("soaks") > 0) {
            line(out, "soaks", Math.round(part.stat("soaks") * 100));
            line(out, "core", TurboText.round(part.stat("core") * good));
        }
        if (part.stat("saves") > 0) {
            line(out, "blower_saves");
        }
        if (part.stat("panel") > 0) {
            line(out, "blower_panel");
        }
        share(out, "bites", part.stat("bites", 1.0F) - 1.0F);
        if (part.stat("carries") > 0) {
            line(out, "carries", (int) part.stat("carries"));
            line(out, part.stat("teeth") > 0 ? "belt_teeth" : "belt_ribs");
        }
    }

    /** Whether there's anything to say about how {@code part}'s been made. */
    public static boolean isMeasured(CustomPart part) {
        return part.kind() == PartKind.BLOWER_ROTORS || Blowers.isPulley(part);
    }

    /** What's been done to one on a Blower Bench: how rotors are cut, and how they fit; how big a pulley is. */
    public static List<Component> size(CustomPart part, int setting) {
        List<Component> out = new ArrayList<>();
        if (Blowers.isPulley(part)) {
            out.add(Component.translatable(setting == 0 ? "item.reikocars.part.as_it_came.pulley" : "item.reikocars.part.made_to.pulley", inches(Pulleys.of(part).at(setting))));
        } else {
            RotorCut cut = RotorCut.read(setting);
            if (cut == null) {
                out.add(Component.translatable("item.reikocars.part.as_it_came.rotors"));
            } else {
                out.add(Component.translatable("item.reikocars.part.made_to.rotors", inches(cut.inches()), cut.lobes().displayName(), cut.twist()));
                out.add(Component.translatable("item.reikocars.part.made_to.gap", cut.gap(), cut.even().displayName()));
            }
        }
        return out.stream().<Component>map(line -> line.copy().withStyle(ChatFormatting.GRAY)).toList();
    }

    /** What a pair of rotors would do, cut like that: for a Blower Bench. */
    public static List<Component> bench(RotorCut cut, CustomPart rotors) {
        List<Component> out = new ArrayList<>();
        for (CustomPart each : CustomParts.ALL) {
            if (each.isBlowerCase() && !Blowers.isHead(each) && cut.fits(each)) {
                say(out, "suits", litres(suits(cut, each)), each.displayName());
            }
        }
        if (out.isEmpty()) {
            say(out, "fits_none");
        }
        say(out, "well", Math.round(cut.well() * 100.0));
        if (cut.lobes().screw) {
            say(out, "home", Math.round(cut.home()));
        } else if (cut.twist() > cut.lobes().wants) {
            say(out, "twisted", cut.lobes().wants);
        }
        double leaks = cut.leaks() * rotors.stat("slips", 1.0F);
        say(out, leaks > 1.5 ? "leaks_much" : leaks > 0.95 ? "leaks" : "leaks_little");
        return out;
    }

    /** What {@code gap} thousandths between rotors comes to: for whoever's fitting them. */
    public static Component room(int gap) {
        return Component.translatable("gui.reikocars.blower_bench.room." + (gap <= 3 ? "tight" : gap <= 6 ? "close" : gap <= 9 ? "safe" : "loose"));
    }

    /** The litres of engine that {@code cut} makes a middling boost on in {@code blower}, turned by pulleys that are as they came. */
    public static double suits(RotorCut cut, CustomPart blower) {
        double moves = cut.inches() * blower.stat("inch") * cut.lobes().fills * ORDINARY * 0.9;
        return moves / (1.0 + MIDDLING / 14.7) / 0.85 * 2.0;
    }

    /** And a pulley, made as big as that. */
    public static List<Component> bench(CustomPart pulley, double inches) {
        List<Component> out = new ArrayList<>();
        if (Pulleys.of(pulley) == Pulleys.CRANK) {
            for (double other : new double[] {5.0, 4.0, 3.0}) {
                say(out, "ratio", inches(other), hundredths(inches / other));
            }
        } else {
            for (double other : new double[] {6.0, 7.5, 9.0}) {
                say(out, "ratio_crank", inches(other), hundredths(other / inches));
            }
            say(out, "wraps", Math.round(Math.min(1.08, Math.pow(inches / 4.0, 0.35)) * 100.0));
        }
        return out;
    }

    private static void say(List<Component> out, String id, Object... args) {
        out.add(Component.translatable("gui.reikocars.blower_bench." + id, args));
    }

    /** What the supercharger on {@code build} comes to on {@code engine}, and what's wrong with that. */
    public static List<Component> onCar(Build build, EnginePower engine) {
        List<Component> out = new ArrayList<>();
        Component trouble = trouble(build);
        if (trouble != null) {
            out.add(trouble);
        }
        BlowerCurve curve = engine.supercharger;
        if (curve == null) {
            return out;
        }
        double low = engine.redline * 0.3;
        out.add(Component.translatable("custom.reikocars.blown", TurboText.tenths(curve.most), TurboText.tenths(curve.psiAt(low)), PartText.rpm(low), Math.round(curve.takes)));
        if (curve.most < 1.0) {
            out.add(Component.translatable("custom.reikocars.blown_never"));
        }
        if (curve.twists > 1.0) {
            out.add(Component.translatable("custom.reikocars.blown_shears", Math.round(curve.blower.snout())));
        }
        if (curve.isSlipping()) {
            out.add(Component.translatable("custom.reikocars.blown_slips", PartText.rpm(curve.worst)));
        } else if (curve.blower.toothed() && curve.pulls > 1.0) {
            out.add(Component.translatable("custom.reikocars.blown_snaps", Math.round(curve.pulls * 100.0 - 100.0)));
        }
        if (curve.spin > 1.0) {
            out.add(Component.translatable("custom.reikocars.blown_spins", Math.round(curve.spin * 100.0 - 100.0)));
        }
        if (curve.touches > 1.0) {
            out.add(Component.translatable("custom.reikocars.blown_touches"));
        }
        if (curve.touches <= 1.0 && RotorCut.of(build.part(PartSlot.BOOST), build.get(PartSlot.BOOST).inside().get(PartSlot.BLOWER_ROTORS)).even() == RotorCut.Even.ROUGH) {
            out.add(Component.translatable("custom.reikocars.blown_rough"));
        }
        if (build.has(PartSlot.CHARGE_PIPES) && engine.mostPsi() > build.part(PartSlot.CHARGE_PIPES).stat("bursts")) {
            out.add(Component.translatable("custom.reikocars.boost_bursts", (int) build.part(PartSlot.CHARGE_PIPES).stat("bursts")));
        }
        return out;
    }

    /** What keeps the supercharger on {@code build} from making any boost, or null. */
    @Nullable
    public static Component trouble(Build build) {
        Fitted blower = build.get(PartSlot.BOOST);
        if (!Blowers.isBuilt(blower) || Blowers.blows(build)) {
            return null;
        }
        String why = !Blowers.isWhole(blower) ? "unfinished" : !build.has(PartSlot.CRANK_PULLEY) || !build.has(PartSlot.BLOWER_PULLEY) ? "no_pulleys" : !build.has(PartSlot.BLOWER_BELT) ? "no_belt"
                : !Blowers.isDriven(build) ? "loose_belt" : Turbos.leaks(build) ? build.has(PartSlot.CHARGE_PIPES) ? "loose_pipes" : "no_pipes" : "no_belt";
        return Component.translatable("custom.reikocars.not_blown." + why);
    }

    /** "6", "4.5". */
    public static String inches(double big) {
        String text = String.format(Locale.ROOT, "%.1f", big);
        return (text.endsWith(".0") ? text.substring(0, text.length() - 2) : text) + "\"";
    }

    private static String litres(double litres) {
        return String.format(Locale.ROOT, "%.1f", litres);
    }

    private static String hundredths(double x) {
        return String.format(Locale.ROOT, "%.2f", x);
    }

    private static String thousands(double rpm) {
        return String.format(Locale.ROOT, "%,d", Math.round(rpm / 100.0) * 100);
    }

    private static void share(List<Component> out, String id, float share) {
        if (Math.abs(share) > 0.004F) {
            line(out, id, (share > 0 ? "+" : "") + Math.round(share * 100));
        }
    }

    private static void line(List<Component> out, String id, Object... args) {
        out.add(Component.translatable("part_stat.reikocars." + id, args));
    }
}
