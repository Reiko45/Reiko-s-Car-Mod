package com.reiko.cars.turbo;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.Nullable;

/** What there is to say about turbos that are built by hand, and what's between them and the engine: for tooltips, and for whoever's working on one. */
public final class TurboText {
    /** The horsepower of an engine to say how long one takes to spin up on, if it isn't on any. */
    public static final double MIDDLING = 150.0;

    private TurboText() {
    }

    /** What a turbo that's finished does, and what it's good for. */
    public static List<Component> built(Fitted turbo) {
        List<Component> out = new ArrayList<>();
        TurboSpec spec = Turbos.spec(turbo, null, Turbos.asks(turbo, null));
        line(out, "turbo_wheels", mm(spec.intake()), mm(spec.exhaust()));
        line(out, "turbo_feeds", round(spec.feeds()));
        line(out, "turbo_wakes", round(wakes(spec)));
        line(out, "turbo_takes", tenths(spec.takes(MIDDLING)));
        line(out, "springs", Math.round(Turbos.springs(turbo)), Math.round(Turbos.springs(turbo) + Turbos.adds(turbo)));
        double mass = turbo.part().mass();
        for (Fitted in : turbo.inside().fitted()) {
            mass += in.part().mass();
        }
        line(out, "mass", Math.round(mass));
        return out;
    }

    /** The horsepower an engine has to make by itself before {@code spec} has all the boost it's asked for. */
    public static double wakes(TurboSpec spec) {
        return spec.needs() * Math.pow(spec.asks() / Plumbing.SEA, 1.0 / 1.8);
    }

    /** What one part of it does; {@code good}, by how well it's made. */
    public static void stats(List<Component> out, CustomPart part, float good) {
        if (part.group() != PartKind.Group.TURBO) {
            return;
        }
        if (part.stat("small") > 0) {
            line(out, "takes_wheels", mm(part.stat("small")), mm(part.stat("large")));
        }
        share(out, "spools", -(part.stat("rubs", 1.0F) - 1.0F));
        share(out, "wants_exhaust", part.stat("eats", 1.0F) - 1.0F);
        share(out, "wheel_weight", part.stat("heavy", 1.0F) - 1.0F);
        share(out, "wheel_speed", part.stat("edge", 1.0F) - 1.0F);
        share(out, "wheel_air", part.stat("flows", 1.0F) - 1.0F);
        share(out, "wheel_exhaust", part.stat("passes", 1.0F) - 1.0F);
        if (part.stat("passage") > 0) {
            line(out, "passage", String.format(Locale.ROOT, "%.2f", part.stat("passage")));
        }
        share(out, "surges", -(part.stat("surges", 1.0F) - 1.0F));
        if (part.stat("whistle") > 0) {
            line(out, "whistles");
        }
        if (part.stat("springs") > 0) {
            line(out, "springs", (int) part.stat("springs"), (int) (part.stat("springs") + part.stat("adds")));
            line(out, "lets", round(part.stat("lets") * good));
        }
        if (part.stat("bursts") > 0) {
            line(out, "bursts", (int) part.stat("bursts"));
        }
        if (part.stat("soaks") > 0) {
            line(out, "soaks", Math.round(part.stat("soaks") * 100));
            line(out, "core", round(part.stat("core") * good));
            line(out, "room", tenths(part.stat("litres")));
        }
        if (part.stat("lets_go") > 0) {
            line(out, "lets_go." + (int) part.stat("lets_go"));
        }
    }

    /** What's been done to one on a Turbo Bench: how big it is, and how well a wheel's balanced. */
    public static List<Component> size(CustomPart part, int setting) {
        Sizes sizes = Sizes.of(part);
        if (sizes == null) {
            return List.of();
        }
        if (Sizes.step(setting) == 0) {
            return List.of(Component.translatable("item.reikocars.part.as_it_came." + sizes.id(), big(sizes, sizes == Sizes.PIPE ? 2.5 : 3.0)).withStyle(ChatFormatting.GRAY));
        }
        MutableComponent out = Component.translatable("item.reikocars.part.made_to." + sizes.id(), big(sizes, sizes.at(Sizes.step(setting))));
        if (sizes == Sizes.WHEEL) {
            Sizes.Balanced balanced = Sizes.balanced(setting);
            out.append(", ").append(balanced.displayName());
        }
        return List.of(out.withStyle(ChatFormatting.GRAY));
    }

    /** What {@code part} would do, made as {@code big} as that: for a Turbo Bench. */
    public static List<Component> bench(CustomPart part, double big) {
        List<Component> out = new ArrayList<>();
        switch (Sizes.of(part)) {
            case WHEEL -> {
                if (part.kind() == PartKind.COMPRESSOR_WHEEL) {
                    say(out, "feeds", round(TurboSpec.airFor(big) * part.stat("flows", 1.0F)));
                } else {
                    say(out, "wakes", round(TurboSpec.exhaustFor(big) * part.stat("eats", 1.0F)));
                    say(out, "lets_by", round(TurboSpec.outFor(big) * part.stat("passes", 1.0F)));
                }
                // (With one just like it on the other end of the shaft.)
                say(out, "spins_up", tenths(TurboSpec.lags(part.stat("heavy", 1.0F) * TurboSpec.cube(big), MIDDLING)));
                say(out, "bursts", String.format(Locale.ROOT, "%,d", Math.round(Turbos.burstsAt(part, big) / 1000.0) * 1000));
                MutableComponent cores = Component.empty();
                for (CustomPart core : CustomParts.ALL) {
                    if (core.isTurboCore() && big >= core.stat("small") && big <= core.stat("large")) {
                        cores.append(cores.getSiblings().isEmpty() ? "" : ", ").append(core.displayName());
                    }
                }
                say(out, "fits", cores);
            }
            case PIPE -> {
                Plumbing pipes = new Plumbing(big, 1.0, 0.0, 0.0, 0.0, Plumbing.Valve.NONE);
                say(out, "lets_through", round(pipes.flows()));
                say(out, "room", tenths(pipes.room()));
            }
            case CORE -> {
                Plumbing cooled = new Plumbing(0.0, 1.0, part.stat("soaks"), part.stat("core") * Math.pow(big / 3.0, 0.8), part.stat("litres") * big / 3.0, Plumbing.Valve.NONE);
                say(out, "cools", Math.round(cooled.cooled(300.0) * 100.0), 300);
                say(out, "cools", Math.round(cooled.cooled(800.0) * 100.0), 800);
                say(out, "room", tenths(cooled.room()));
            }
        }
        return out;
    }

    private static void say(List<Component> out, String id, Object... args) {
        out.add(Component.translatable("gui.reikocars.turbo_bench." + id, args));
    }

    /** A size, in what it's measured by: "54 mm", or "2.5"" for the rest. */
    public static String big(Sizes sizes, double big) {
        return sizes == Sizes.WHEEL ? Math.round(big) + " mm" : inches(big) + "\"";
    }

    /** "2.5", "1.75", "3". */
    private static String inches(double big) {
        String text = String.format(Locale.ROOT, "%.2f", big);
        return text.endsWith(".00") ? text.substring(0, text.length() - 3) : text.endsWith("0") ? text.substring(0, text.length() - 1) : text;
    }

    /** What the turbo on {@code build} comes to on {@code engine}, and what's wrong with that: nothing at all for one in one piece with no pipes of its own. */
    public static List<Component> onCar(Build build, EnginePower engine) {
        List<Component> out = new ArrayList<>();
        Component trouble = trouble(build);
        if (trouble != null) {
            out.add(trouble);
        }
        TurboCurve curve = engine.turbo;
        if (curve != null) {
            out.add(curve.from <= 0.0 ? Component.translatable("custom.reikocars.boost_never") : Component.translatable("custom.reikocars.boost", tenths(curve.most), PartText.rpm(curve.from), tenths(curve.lag)));
            if (curve.spin > 1.0) {
                out.add(Component.translatable("custom.reikocars.boost_spins", Math.round(curve.spin * 100.0 - 100.0)));
            } else if (curve.used > 0.97) {
                out.add(Component.translatable("custom.reikocars.boost_small"));
            }
            if (curve.surgesFrom > 0.0) {
                out.add(Component.translatable("custom.reikocars.boost_surges", PartText.rpm(curve.surgesFrom), PartText.rpm(curve.surgesTo)));
            }
            if (curve.most > curve.turbo.asks() + 1.0) {
                out.add(Component.translatable("custom.reikocars.boost_creeps", tenths(curve.turbo.asks())));
            }
            if (curve.chokes > 0.12) {
                out.add(Component.translatable("custom.reikocars.boost_backs"));
            }
        }
        if (build.has(PartSlot.CHARGE_PIPES) && engine.mostPsi() > build.part(PartSlot.CHARGE_PIPES).stat("bursts")) {
            out.add(Component.translatable("custom.reikocars.boost_bursts", (int) build.part(PartSlot.CHARGE_PIPES).stat("bursts")));
        }
        return out;
    }

    /** What keeps the turbo on {@code build} from making any boost, or null: for one that's been built by hand, that is. */
    @Nullable
    public static Component trouble(Build build) {
        Fitted turbo = build.get(PartSlot.BOOST);
        boolean built = Turbos.isBuilt(turbo);
        if (turbo == null || (built ? Turbos.blows(build) : !Turbos.leaks(build))) {
            return null;
        }
        return Component.translatable("custom.reikocars.no_boost." + (built && !Turbos.isWhole(turbo) ? "unfinished" : build.has(PartSlot.CHARGE_PIPES) ? "loose_pipes" : "no_pipes"));
    }

    private static int mm(double size) {
        return (int) Math.round(size);
    }

    /** Horsepower, to the nearest ten, or five if there's not much of it. */
    public static long round(double horsepower) {
        long to = horsepower < 100.0 ? 5 : 10;
        return Math.round(horsepower / to) * to;
    }

    public static String tenths(double x) {
        return String.format(Locale.ROOT, "%.1f", x);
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
