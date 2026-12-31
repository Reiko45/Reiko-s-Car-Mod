package com.reiko.cars.springs;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.setup.Handling;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.Nullable;

/** What there is to say about something that's drawn up: how stiff it is, and what it'd do under the car or the motorcycle that's standing beside the bench. */
public final class SpringSays {
    /** One line of it, and whether that's good news (1), bad (-1), a warning (0) or only a number (2). */
    public record Line(Component text, int news) {
    }

    public static final int NUMBER = 2;
    public static final int GOOD = 1;
    public static final int CAREFUL = 0;
    public static final int BAD = -1;
    /** The heaviest car anybody would ask about, in kilograms. */
    private static final int HEAVIEST = 9000;
    /** With less than this to go before its turns touch, they do at every bump: in millimeters. */
    private static final float LEAST_LEFT = 40.0F;

    private SpringSays() {
    }

    private static MutableComponent say(String key, Object... with) {
        return Component.translatable("springs.reikocars.says." + key, with);
    }

    /** What's true of it wherever it goes. */
    public static List<Line> of(SpringDesign design) {
        List<Line> out = new ArrayList<>();
        if (design.what.isDry()) {
            SpringSums coil = design.coil();
            if (!coil.isSound()) {
                out.add(new Line(say("no_room"), BAD));
                return out;
            }
            out.add(new Line(say("rate", Math.round(coil.stiffAt(coil.down(SpringSums.ORDINARY_LOAD))), times(design.coil().stiffAt(coil.down(SpringSums.ORDINARY_LOAD)) / SpringSums.ORDINARY_RATE)), NUMBER));
            int most = heaviest(coil);
            out.add(coil.bows() ? new Line(say("bows"), CAREFUL) : new Line(say("carries", most), most < 900 ? CAREFUL : NUMBER));
            return out;
        }
        DamperSums damper = design.damper();
        if (design.what != What.SHOCKS) {
            out.add(new Line(say("stiff", times(damper.stiff())), NUMBER));
        }
        out.add(new Line(say("damps", times(damper.squash), times(damper.rebound)), NUMBER));
        String gas = design.what == What.FORK ? "level" : "gas";
        out.add(damper.foams() > 0.05F ? new Line(say(gas + ".low"), CAREFUL) : damper.harsh() > 0.05F ? new Line(say(gas + ".high"), CAREFUL) : damper.lopsided() > 0.6F
                ? new Line(say(damper.rebound > damper.squash ? "packs" : "kicks"), CAREFUL) : new Line(say("lasts", Math.round(damper.lasts())), NUMBER));
        return out;
    }

    /** The heaviest car a pair will stay as tall as they are under, however hard that's driven, without banging on every bump, to the nearest 50 kilograms. */
    public static int heaviest(SpringSums coil) {
        int least = 0;
        int most = HEAVIEST / 50;
        while (least < most) {
            int middle = (least + most + 1) / 2;
            float load = SpringSums.load(middle * 50.0);
            if (coil.safe(load) >= 1.0F && coil.left(load) >= LEAST_LEFT) {
                least = middle;
            } else {
                most = middle - 1;
            }
        }
        return least * 50;
    }

    /** Whether what's drawn up could go on something of {@code frame}, whatever's on that now. */
    public static boolean suits(SpringDesign design, FrameKind frame) {
        return design.what.isForBikes() ? frame.isMotorcycle() && (design.what == What.FORK || frame.has(PartSlot.REAR_SHOCKS)) : !frame.isMotorcycle() && frame.has(PartSlot.FRONT_SPRINGS);
    }

    /** {@code build} with it everywhere it'd go, or null if there's nowhere for it to: springs want arms that take some. */
    @Nullable
    public static Build on(SpringDesign design, Build build) {
        Fitted fitted = Fitted.tight(CustomParts.get(design.part()).with(design));
        if (design.what == What.FORK) {
            return build.with(PartSlot.FRONT_SUSPENSION, fitted);
        }
        if (design.what == What.COILOVER) {
            return Handling.isBuilt(build, false) ? build.with(PartSlot.REAR_SHOCKS, fitted) : null;
        }
        boolean dry = design.what.isDry();
        Build out = build;
        for (boolean front : new boolean[] {true, false}) {
            if (Handling.isBuilt(build, front)) {
                out = out.with(front ? dry ? PartSlot.FRONT_SPRINGS : PartSlot.FRONT_SHOCKS : dry ? PartSlot.REAR_SPRINGS : PartSlot.REAR_SHOCKS, fitted);
            }
        }
        return out == build ? null : out;
    }

    /** What it'd do on something of {@code frame} with {@code build} on it, that weighs {@code mass} kilograms and is called {@code name}. */
    public static List<Line> on(SpringDesign design, FrameKind frame, Build build, double mass, Component name) {
        Build with = on(design, build);
        if (with == null) {
            return List.of(new Line(say(design.what == What.COILOVER ? "no_mounts.bike" : "no_mounts", name), CAREFUL));
        }
        List<Line> out = new ArrayList<>();
        Handling handling = Handling.of(frame, with, mass);
        if (design.what.isDry()) {
            SpringSums coil = design.coil();
            if (!coil.isSound()) {
                return out;
            }
            float load = SpringSums.load(mass);
            float higher = (coil.free - coil.down(load) - SpringSums.ORDINARY_HEIGHT) / 10.0F;
            out.add(new Line(say(Math.abs(higher) < 0.5F ? "sits" : higher > 0.0F ? "sits.higher" : "sits.lower", name, Math.round(Math.abs(higher))), NUMBER));
            float safe = coil.safe(load);
            float left = coil.left(load);
            out.add(safe < 0.7F ? new Line(say("snaps"), BAD) : safe < 1.0F ? new Line(say("sags"), CAREFUL) : left < LEAST_LEFT ? new Line(say("bottoms"), CAREFUL) : new Line(say("left", Math.round(left)), GOOD));
            return out;
        }
        if (handling.bike != null) {
            BikeRide.End end = design.what == What.FORK ? handling.bike.front : handling.bike.back;
            out.add(new Line(say("sag", name, Math.round(end.sag * 100.0)), NUMBER));
            String verdict = end.verdict();
            out.add(new Line(Component.translatable("springs.reikocars.verdict." + verdict), verdict.equals("good") ? GOOD : CAREFUL));
            return out;
        }
        for (boolean front : new boolean[] {true, false}) {
            if (Handling.isBuilt(build, front)) {
                String verdict = Spannering.verdict(handling, front);
                out.add(new Line(say(front ? "front" : "back", Component.translatable("springs.reikocars.verdict." + verdict)), verdict.equals("good") ? GOOD : CAREFUL));
            }
        }
        return out;
    }

    public static String times(float share) {
        return String.format(Locale.ROOT, "%.2f\u00d7", share);
    }
}
