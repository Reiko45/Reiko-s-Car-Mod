package com.reiko.cars.nitrous;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomPart;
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

/** What there is to say about nitrous that's built by hand: for tooltips, for a Nitrous Bench, and for whoever's working on a car with some. */
public final class NitrousText {
    private NitrousText() {
    }

    // ---- parts, off the car ----

    /** What bottles or a stage that's finished comes to. */
    public static List<Component> built(Fitted built) {
        List<Component> out = new ArrayList<>();
        CustomPart body = built.part();
        Build inside = built.inside();
        if (body.isOwnBottle()) {
            BottleShape shape = BottleShape.of(built);
            line(out, "nitrous.holds", BottleShape.pounds(shape.pounds()), Math.round(shape.pounds() * NitrousSpec.LASTS / 100.0));
            line(out, "nitrous.lets", round(inside.part(PartSlot.BOTTLE_VALVE).stat("lets") * shape.count()));
            line(out, "nitrous.leaves", Math.round(inside.part(PartSlot.SIPHON).stat("leaves") * 100));
            CustomPart warmer = inside.part(PartSlot.BOTTLE_WARMER);
            line(out, warmer == null ? "nitrous.no_warmer" : warmer.stat("warms") > 0.0F ? "nitrous.warms" : "nitrous.keeps_warm");
            line(out, "nitrous.bursts", Math.round(shape.bursts(body)), Math.round(NitrousSpec.degrees(shape.bursts(body))));
        } else {
            Fitted jets = inside.get(PartSlot.STAGE_JETS);
            boolean each = body.stat("each") > 0.0F;
            if (StageJets.isSet(jets.setting())) {
                StageJets pair = StageJets.of(jets.setting());
                line(out, NitrousSystems.isDry(body) ? "nitrous.jet" : "nitrous.jets", pair.nitrous(), pair.fuel());
                line(out, each ? "nitrous.sprays_each" : "nitrous.sprays", round(Math.min(body.stat("most") / (each ? 8.0 : 1.0), StageJets.sprays(pair.nitrous(), StageJets.PSI))));
            } else {
                line(out, "nitrous.sprays", round(Math.min(StageJets.MILD, body.stat("most"))));
            }
            line(out, "nitrous.lets", round(inside.part(PartSlot.NITROUS_SOLENOID).stat("lets")));
            if (inside.has(PartSlot.STAGE_FUEL_SOLENOID)) {
                line(out, "nitrous.feeds", round(inside.part(PartSlot.STAGE_FUEL_SOLENOID).stat("lets")));
            }
        }
        line(out, "mass", Math.max(1, Math.round(built.mass())));
        return out;
    }

    /** What one part of it does. */
    public static void stats(List<Component> out, CustomPart part) {
        if (part.group() != PartKind.Group.NITROUS || part.kind() == PartKind.NITROUS && !part.isOwnBottle()) {
            return;
        }
        switch (part.kind()) {
            case NITROUS -> line(out, "nitrous.bursts", Math.round(part.stat("bursts")), Math.round(NitrousSpec.degrees(part.stat("bursts"))));
            case BOTTLE_VALVE -> {
                line(out, "nitrous.lets_each", round(part.stat("lets")));
                if (part.stat("shuts") > 0.0F) {
                    line(out, "nitrous.shuts");
                }
            }
            case SIPHON -> line(out, "nitrous.leaves", Math.round(part.stat("leaves") * 100));
            case BOTTLE_WARMER -> line(out, part.stat("warms") > 0.0F ? "nitrous.warms" : "nitrous.keeps_warm");
            case NITROUS_LINES -> {
                line(out, "nitrous.line_holds", Math.round(part.stat("bars")), Math.round(NitrousSpec.degrees(part.stat("bars"))));
                share(out, "nitrous.fills", part.stat("slow", 1.0F) - 1.0F);
                share(out, "nitrous.keeps", part.stat("keeps", 1.0F) - 1.0F);
            }
            case NITROUS_STAGE -> {
                line(out, part.stat("each") > 0.0F ? "nitrous.nozzle_each" : NitrousSystems.isDry(part) ? "nitrous.dry" : "nitrous.wet");
                line(out, "nitrous.most", round(part.stat("most")));
                share(out, "nitrous.burns", part.stat("spreads"));
            }
            case NITROUS_SOLENOID -> line(out, "nitrous.lets", round(part.stat("lets")));
            case STAGE_FUEL_SOLENOID -> line(out, "nitrous.feeds", round(part.stat("lets")));
            case STAGE_JETS -> share(out, "nitrous.burns", part.stat("mist"));
            case NITROUS_CONTROLLER -> {
                line(out, part.stat("window") > 0.0F ? "nitrous.window" : "nitrous.at_once");
                if (part.stat("ramps") > 0.0F) {
                    line(out, "nitrous.ramps");
                }
            }
            case PURGE -> {
                line(out, "nitrous.purges");
                if (part.stat("lit") > 0.0F) {
                    line(out, "nitrous.lit");
                }
            }
            default -> {
            }
        }
        if (part.stat("current") > 0.0F) {
            line(out, "fuel.current", Math.round(part.stat("current") * 100));
        }
        if (isMeasured(part) && (part.kind() != PartKind.NITROUS_CONTROLLER || part.stat("window") > 0.0F)) {
            line(out, part.kind() == PartKind.NITROUS_CONTROLLER || part.kind() == PartKind.STAGE_JETS ? "nitrous.bench_or_kit" : "nitrous.bench");
        }
    }

    /** What's been done to one on a Nitrous Bench: how big it is, how it stood up to being tested, and what it's set to do. */
    public static List<Component> size(CustomPart part, int setting) {
        List<Component> out = new ArrayList<>();
        if (part.isOwnBottle()) {
            BottleShape shape = BottleShape.of(setting);
            boolean set = BottleShape.isSet(setting);
            out.add(Component.translatable(set ? "item.reikocars.part.made_to.bottle" : "item.reikocars.part.as_it_came.bottle", shape.text()).withStyle(ChatFormatting.GRAY));
            if (set) {
                out.add(shape.tested().displayName().copy().withStyle(shape.tested() == BottleShape.Tested.NEVER ? ChatFormatting.RED : ChatFormatting.GRAY));
            }
        } else if (part.kind() == PartKind.STAGE_JETS) {
            out.add((!StageJets.isSet(setting) ? Component.translatable("item.reikocars.part.as_it_came.nitrous_jets")
                    : Component.translatable("item.reikocars.part.made_to.nitrous_jets", StageJets.of(setting).nitrous(), StageJets.of(setting).fuel())).withStyle(ChatFormatting.GRAY));
        } else if (part.kind() == PartKind.NITROUS_LINES) {
            out.add(Component.translatable(setting <= 0 ? "item.reikocars.part.as_it_came.nitrous_line" : "item.reikocars.part.made_to.nitrous_line", LineSize.text(setting)).withStyle(ChatFormatting.GRAY));
        } else if (part.kind() == PartKind.NITROUS_CONTROLLER && part.stat("window") > 0.0F) {
            out.add(plan(ShotPlan.of(part, setting), 0.0).copy().withStyle(ChatFormatting.GRAY));
        }
        return out;
    }

    /** Whether it has something kept in its setting that isn't what's been turned on a dial. */
    public static boolean isMeasured(CustomPart part) {
        return part.isOwnBottle() || part.kind() == PartKind.STAGE_JETS || part.kind() == PartKind.NITROUS_LINES || part.kind() == PartKind.NITROUS_CONTROLLER;
    }

    /** When a controller lets it go: from which revs to which, in revs a minute if it's known what the redline is, and as shares of it if that's 0. */
    public static Component plan(ShotPlan plan, double redline) {
        Component from = at(plan.from(), redline);
        return plan.to() > ShotPlan.REDLINE ? Component.translatable("nitrous.reikocars.plan.from", from) : Component.translatable("nitrous.reikocars.plan.between", from, at(plan.to(), redline));
    }

    /** So many twentieths of a redline. */
    public static Component at(int twentieths, double redline) {
        return redline <= 0.0 ? Component.translatable("nitrous.reikocars.plan.share", twentieths * 5) : Component.translatable("nitrous.reikocars.plan.rpm", PartText.rpm(redline * twentieths / ShotPlan.REDLINE));
    }

    // ---- at a bench ----

    /** What bottles rolled like that come to. */
    public static List<Component> bench(CustomPart bottle, BottleShape shape) {
        List<Component> out = new ArrayList<>();
        say(out, "holds", BottleShape.pounds(shape.pounds()));
        say(out, "lasts", 100, Math.round(shape.pounds() * NitrousSpec.LASTS / 100.0));
        say(out, "lasts", 250, Math.round(shape.pounds() * NitrousSpec.LASTS / 250.0));
        say(out, "powders", (int) Math.ceil(shape.pounds() / Spraying.POWDER));
        say(out, "weighs", Math.max(1, Math.round(shape.mass(bottle))), Math.round(shape.mass(bottle) + shape.pounds() * 0.4536));
        say(out, "takes", Math.round(shape.bursts(bottle)), Math.round(NitrousSpec.degrees(shape.bursts(bottle))));
        return out;
    }

    /** What a pair of jets like that comes to, one to each nozzle: with fuel from an injection's lines, and from a carburetor's pump. */
    public static List<Component> bench(CustomPart jets, StageJets pair) {
        List<Component> out = new ArrayList<>();
        double sprays = StageJets.sprays(pair.nitrous(), StageJets.PSI);
        say(out, "one_sprays", round(sprays));
        say(out, "eight_spray", round(sprays * 8.0));
        out.add(mixture("mixed_high", (StageJets.feeds(pair.fuel(), 3.0) / sprays - 1.0) / StageJets.STEP));
        out.add(mixture("mixed_low", (StageJets.feeds(pair.fuel(), 0.4) / sprays - 1.0) / StageJets.STEP));
        return out;
    }

    /** What a line that size lets by. */
    public static List<Component> bench(CustomPart line, int setting) {
        List<Component> out = new ArrayList<>();
        say(out, "line_lets", round(LineSize.lets(setting)));
        say(out, "line_fills", tenths(LineSize.fills(setting, line.stat("slow", 1.0F), 45.0) / 20.0));
        say(out, "line_holds", Math.round(line.stat("bars")), Math.round(NitrousSpec.degrees(line.stat("bars"))));
        return out;
    }

    private static Component mixture(String id, double rich) {
        return Component.translatable("gui.reikocars.nitrous_bench." + id, mixed(rich));
    }

    /** "2 steps too rich", in words. */
    public static Component mixed(double rich) {
        return Component.translatable("nitrous.reikocars.mix." + (rich > 6.0 ? "drowned" : rich > 2.5 ? "rich" : rich > -1.0 ? "right" : rich > -3.0 ? "lean" : "melts"));
    }

    private static void say(List<Component> out, String id, Object... args) {
        out.add(Component.translatable("gui.reikocars.nitrous_bench." + id, args));
    }

    // ---- on a car ----

    /** What's still wanted before the nitrous on {@code build} is any use, if somebody's begun to build some. */
    public static List<Component> missing(Build build) {
        List<Component> out = new ArrayList<>();
        if (!NitrousSystems.isAny(build)) {
            return out;
        }
        for (PartSlot slot : new PartSlot[] {PartSlot.NITROUS, PartSlot.NITROUS_LINES, PartSlot.NITROUS_STAGE_1, PartSlot.NITROUS_CONTROLLER}) {
            boolean stage = slot == PartSlot.NITROUS_STAGE_1;
            if (stage ? NitrousSystems.stages(build).isEmpty() : !build.has(slot)) {
                out.add(Component.translatable("nitrous.reikocars.wants." + slot.id()));
            }
        }
        return out;
    }

    /** What the nitrous on a car comes to, and what's wrong with that: nothing at all if nobody's built any of it by hand. */
    public static List<Component> onCar(Build build, BuildStats stats) {
        List<Component> out = new ArrayList<>();
        NitrousSpec spec = stats.spray;
        if (spec == null) {
            List<Component> wants = missing(build);
            if (!wants.isEmpty()) {
                out.add(tell("wants", listed(wants)).copy().withStyle(ChatFormatting.GOLD));
            } else if (NitrousSystems.isAny(build) && build.has(PartSlot.ENGINE)) {
                out.add(tell("loose").copy().withStyle(ChatFormatting.GOLD));
            }
            return out;
        }
        EnginePower engine = stats.engine;
        NitrousSpec.Shot shot = spec.all(StageJets.PSI);
        out.add(tell("bottles", spec.shape.text(), tenths(spec.lasts(shot))));
        if (spec.stages.size() > 1) {
            MutableComponent each = Component.empty();
            for (NitrousSpec.Stage stage : spec.stages) {
                each.append(each.getSiblings().isEmpty() ? "" : " + ").append(Long.toString(round(spec.only(stage.index(), StageJets.PSI).horsepower())));
            }
            out.add(tell("stages", spec.stages.size(), each, round(shot.horsepower())));
        } else {
            out.add(tell("adds", spec.stages.getFirst().part().displayName(), round(shot.horsepower())));
        }
        if (spec.plan.from() > 0) {
            out.add(tell("plan", plan(spec.plan, engine.redline)));
        }
        if (shot.limit() != null) {
            out.add(tell("limit." + shot.limit().id()));
        }
        if (Math.abs(shot.rich()) > 2.5) {
            out.add(gold(tell(shot.rich() > 0.0 ? "rich" : spec.needsFuel(shot) ? "lean_pump" : "lean")));
        }
        // (It's hardest on an engine at the bottom of what the controller lets it spray at.)
        double from = Math.max(0.2, spec.plan.from() / (double) ShotPlan.REDLINE);
        EnginePower.Risk risk = NitrousSpec.risk(engine, shot, engine.redline * from);
        if (risk != null) {
            double safe = NitrousSpec.safeFrom(engine, shot);
            out.add(gold(risk.cause() == EnginePower.Cause.LEAN ? tell("melts") : safe >= 1.0 ? tell("too_much", round(NitrousSpec.takes(engine, engine.peakRpm)))
                    : tell(spec.plan == ShotPlan.BUTTON ? "too_much_below_button" : "too_much_below", PartText.rpm(engine.redline * safe))));
        }
        double all = Math.min(stats.horsepower, stats.passes) + shot.horsepower();
        if (all > stats.carries) {
            out.add(gold(tell("slips", round(stats.carries))));
        }
        if (spec.shape.tested() == BottleShape.Tested.NEVER) {
            out.add(gold(tell("never_tested")));
        }
        if (!spec.purges && spec.fills > 16.0) {
            out.add(tell("fills", tenths(spec.fills / 20.0)));
        }
        return out;
    }

    private static Component gold(Component line) {
        return line.copy().withStyle(ChatFormatting.GOLD);
    }

    private static Component listed(List<Component> names) {
        MutableComponent out = Component.empty();
        for (Component name : names) {
            out.append(out.getSiblings().isEmpty() ? "" : ", ").append(name);
        }
        return out;
    }

    private static Component tell(String id, Object... args) {
        return Component.translatable("custom.reikocars.nitrous." + id, args);
    }

    /** What a car's nitrous is up to, in a word or two, for whoever's driving: or null if it's nothing worth saying. */
    @Nullable
    public static Component doing(Spraying spraying) {
        String id = spraying.isPurging() ? "purging" : spraying.isWaiting() ? "waiting" : !spraying.isFiring() ? null : spraying.isSpinning() ? "spinning" : spraying.prime() < 0.7 ? "bogging" : "spraying";
        return id == null ? null : id.equals("spraying") ? Component.translatable("hud.reikocars.nitrous.spraying", round(spraying.horsepower())) : Component.translatable("hud.reikocars.nitrous." + id);
    }

    // ---- numbers ----

    /** Horsepower, to the nearest five, or ten if there's a lot of it. */
    public static long round(double horsepower) {
        long to = horsepower < 200.0 ? 5 : 10;
        return Math.round(horsepower / to) * to;
    }

    /** Pounds, to the nearest whole one if there are a good many. */
    public static String round10(double pounds) {
        return pounds >= 10.0 ? Long.toString(Math.round(pounds)) : BottleShape.pounds(pounds);
    }

    static String tenths(double x) {
        return String.format(Locale.ROOT, "%.1f", x);
    }

    private static void share(List<Component> out, String id, double share) {
        if (Math.abs(share) > 0.004) {
            line(out, id, (share > 0 ? "+" : "") + Math.round(share * 100));
        }
    }

    private static void line(List<Component> out, String id, Object... args) {
        out.add(Component.translatable("part_stat.reikocars." + id, args));
    }
}
