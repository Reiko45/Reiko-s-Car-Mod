package com.reiko.cars.client.electric.hand;

import static com.reiko.cars.client.electric.hand.HandBenchScreen.MUTED_ON_DARK;
import static com.reiko.cars.client.electric.hand.HandBenchScreen.PALE;
import static com.reiko.cars.client.electric.hand.HandBenchScreen.say;

import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.electric.hand.CellDesign;
import com.reiko.cars.electric.hand.CellWork;
import com.reiko.cars.electric.hand.HandShapes;
import com.reiko.cars.electric.hand.HandWork;
import com.reiko.cars.electric.hand.RotorDesign;
import com.reiko.cars.electric.hand.RotorWork;
import com.reiko.cars.electric.hand.StatorDesign;
import com.reiko.cars.electric.hand.StatorWork;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/** What winding a coil, setting a magnet, or rolling, filling and welding a battery cell looks like on a {@link HandBenchScreen}: what's in front of whoever's at it, and beside that how it should go. */
final class HandPictures {
    private static final int GREEN = 0xFF7BD88F;
    private static final int AMBER = 0xFFFFC83D;
    private static final int RED = 0xFFFF7A6B;
    private static final int NORTH = 0xFFD2473D;
    private static final int SOUTH = 0xFF3F72C8;
    private static final int COPPER = 0xFFCC7642;
    private static final int STEEL = 0xFF8C929C;

    private final HandBenchScreen screen;
    private HandWork work;
    /** Where the needle's been, so many hundredths along; or -1. */
    private final float[] was = new float[126];
    /** How things stood a step ago, to draw what's in between: how far along, how fast or how high, and how hot. */
    private float alongBefore;
    private float muchBefore;
    private float heatBefore;
    private float turn;
    private float turnBefore;
    /** How long since the last one was done. */
    private int since = 99;

    HandPictures(HandBenchScreen screen) {
        this.screen = screen;
    }

    void start(HandWork work) {
        this.work = work;
        turn = turnBefore = 0.0F;
        stage();
        since = 99;
    }

    /** It's on to something else. */
    void stage() {
        Arrays.fill(was, -1.0F);
        alongBefore = along();
        muchBefore = much();
        heatBefore = heat();
    }

    void before() {
        alongBefore = along();
        muchBefore = much();
        heatBefore = heat();
        turnBefore = turn;
        since++;
    }

    void after() {
        turn += work instanceof StatorWork stator ? stator.speed() * 0.62F : work instanceof CellWork cells ? cells.speed() * 0.16F : 0.0F;
        if (along() < alongBefore) { // (it's the next one)
            alongBefore = along();
        }
        if (isPaced()) {
            was[Mth.clamp(Math.round(along() * 100.0F), 0, was.length - 1)] = much();
        }
    }

    void done(String stage, int round) {
        since = 0;
        if (work instanceof StatorWork || work instanceof RotorWork) {
            Arrays.fill(was, -1.0F);
        }
    }

    /** How far along it is, and how hard, how high or how far off just then: whatever the picture beside it shows. */
    private float along() {
        return switch (work) {
            case StatorWork stator -> stator.wound();
            case RotorWork rotor -> 1.0F - rotor.height();
            case CellWork cells -> cells.at() == CellWork.Stage.FILL ? cells.level() : cells.rolled();
            default -> 0.0F;
        };
    }

    private float much() {
        return switch (work) {
            case StatorWork stator -> stator.pull();
            case RotorWork rotor -> rotor.hold();
            case CellWork cells -> 0.5F + cells.off() / 2.0F;
            default -> 0.0F;
        };
    }

    private boolean isPaced() {
        return switch (work) {
            case StatorWork stator -> stator.isStarted() && stator.wound() > 0.0F;
            case RotorWork rotor -> rotor.height() < 1.0F && !rotor.isPaused();
            case CellWork cells -> cells.at() == CellWork.Stage.ROLL;
            default -> false;
        };
    }

    @Nullable
    private HandWork.Oven oven() {
        return switch (work) {
            case StatorWork stator when stator.stage().equals("varnish") -> stator.oven();
            case RotorWork rotor when rotor.stage().equals("glue") || rotor.stage().equals("sleeve") -> rotor.oven();
            default -> null;
        };
    }

    private float heat() {
        return work instanceof CellWork cells ? cells.heat() : oven() == null ? 0.0F : oven().heat();
    }

    // ---- bits of all of them ----

    private static int mix(int a, int b, float t) {
        return FastColor.ARGB32.lerp(Mth.clamp(t, 0.0F, 1.0F), a, b);
    }

    private void text(GuiGraphics graphics, Component text, float x, int y, int color) {
        graphics.drawString(screen.font(), text, Math.round(x - screen.font().width(text) / 2.0F), y, color, false);
    }

    private void caption(GuiGraphics graphics, String says, int color, int x0, int x1, int y1) {
        List<FormattedCharSequence> lines = screen.font().split(say("say." + says), x1 - x0 - 12);
        int top = y1 - lines.size() * 10 - 4;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 320.0F);
        graphics.fill(x0, top, x1, y1, 0xD0101418);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(screen.font(), lines.get(i), x0 + (x1 - x0 - screen.font().width(lines.get(i))) / 2, top + 3 + i * 10, color, false);
        }
        graphics.pose().popPose();
    }

    private boolean isGoing() {
        return screen.phase == HandBenchScreen.Phase.MAKING;
    }

    /** What it should be all the way along, how it's been so far, and where it is now. */
    private void pace(GuiGraphics graphics, int x0, int y0, int x1, int y1, Function<Float, Float> wants, float easy, float full, float along, float much, Component name, Component done, int color) {
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF0B0C0E);
        graphics.fill(x0, y0, x1, y1, 0xFF20242A);
        int wide = x1 - x0;
        int tall = y1 - y0;
        for (int x = 0; x < wide; x++) {
            float at = (x + 0.5F) / wide * full;
            if (at > 1.0F) {
                graphics.fill(x0 + x, y0, x0 + x + 1, y1, 0xFF3A2422);
                continue;
            }
            float want = wants.apply(at);
            graphics.fill(x0 + x, Math.max(y0, y1 - Math.round((want + easy) * tall)), x0 + x + 1, Math.min(y1, y1 - Math.round((want - easy) * tall)), 0xFF3B7A4C);
        }
        for (int i = 0; i < was.length; i++) {
            if (was[i] >= 0.0F && i / 100.0F <= full) {
                int x = x0 + Math.round(i / 100.0F / full * wide);
                int y = y1 - Math.round(was[i] * tall);
                boolean right = i >= 100 || Math.abs(was[i] - wants.apply(i / 100.0F)) <= easy;
                graphics.fill(x - 1, y - 1, x + 1, y + 1, right ? 0xFFFFE9B0 : RED);
            }
        }
        if (full > 1.0F) {
            int at = x0 + Math.round(wide / full);
            graphics.fill(at, y0, at + 1, y1, AMBER);
        }
        int x = x0 + Math.round(Mth.clamp(along, 0.0F, full) / full * wide);
        graphics.fill(x, y0, x + 1, y1, 0x60FFFFFF);
        if (isGoing()) {
            int y = y1 - Math.round(Mth.clamp(much, 0.0F, 1.0F) * tall);
            graphics.fill(x - 3, y - 3, x + 4, y + 4, 0xFF101010);
            graphics.fill(x - 2, y - 2, x + 3, y + 3, color);
            int to = y1 - Math.round(screen.aim * tall);
            graphics.fill(x1 - 5, to, x1 + 3, to + 1, 0xFFFFFFFF);
        }
        text(graphics, name, (x0 + x1) / 2.0F, y0 - 12, MUTED_ON_DARK);
        text(graphics, done, (x0 + x1) / 2.0F, y1 + 5, PALE);
    }

    /** A light for each that's done, and those that aren't yet. */
    private void lights(GuiGraphics graphics, float cx, int y, int all, int done, Function<Integer, Integer> color) {
        for (int i = 0; i < all; i++) {
            int x = Math.round(cx + (i - (all - 1) / 2.0F) * 10.0F);
            graphics.fill(x - 4, y - 1, x + 4, y + 7, 0xFF0B0C0E);
            graphics.fill(x - 3, y, x + 3, y + 6, i < done ? color.apply(i) : i == done && isGoing() ? 0xFF6D7683 : 0xFF333A43);
        }
    }

    void draw(GuiGraphics graphics, float partialTick, int x0, int y0, int x1, int y1) {
        Component stage = say("stage." + work.stage());
        graphics.drawString(screen.font(), stage, x0 + 8, y0 + 6, PALE, false);
        if (work.rounds() > 1) {
            Component round = say("round", work.round(), work.rounds());
            graphics.drawString(screen.font(), round, x1 - 8 - screen.font().width(round), y0 + 6, MUTED_ON_DARK, false);
        }
        if (oven() != null) {
            drawOven(graphics, partialTick, oven(), x0, y0, x1, y1);
        } else {
            switch (work) {
                case StatorWork stator -> drawWinding(graphics, partialTick, stator, (StatorDesign) screen.making, x0, y0, x1, y1);
                case RotorWork rotor -> drawMagnets(graphics, partialTick, rotor, (RotorDesign) screen.making, x0, y0, x1, y1);
                case CellWork cells -> {
                    CellDesign design = (CellDesign) screen.making;
                    switch (cells.at()) {
                        case ROLL -> drawRolling(graphics, partialTick, cells, design, x0, y0, x1, y1);
                        case FILL -> drawFilling(graphics, partialTick, cells, design, x0, y0, x1, y1);
                        case WELD -> drawWelding(graphics, partialTick, cells, design, x0, y0, x1, y1);
                    }
                }
                default -> {
                }
            }
        }
    }

    // ---- winding ----

    /** One tooth, from its side, with the wire going on it from a reel; and how tight that wants to be. */
    private void drawWinding(GuiGraphics graphics, float partialTick, StatorWork work, StatorDesign design, int x0, int y0, int x1, int y1) {
        int gx0 = x0 + 218;
        int gx1 = x1 - 14;
        int gy0 = y0 + 34;
        int gy1 = y0 + 116;
        screen.follow(gy0, gy1);
        float wound = Mth.lerp(partialTick, Math.min(alongBefore, work.wound()), work.wound());
        float pull = Mth.lerp(partialTick, muchBefore, work.pull());
        int cx = x0 + 88;
        int cy = y0 + 88;
        int half = 40;
        int color = 0xFF000000 | design.metal().color;
        boolean flat = design.shape() == StatorDesign.Wire.FLAT;
        // The stand it's held in, and the crank.
        graphics.fill(cx - half - 26, cy + 38, cx + half + 30, cy + 44, 0xFF3C424B);
        graphics.fill(cx - half - 26, cy + 38, cx + half + 30, cy + 39, 0xFF6A727E);
        graphics.fill(cx - half - 17, cy - 4, cx - half - 6, cy + 38, 0xFF4B525D);
        graphics.fill(cx + half + 6, cy - 4, cx + half + 12, cy + 38, 0xFF4B525D);
        float at = Mth.lerp(partialTick, turnBefore, turn);
        // The tooth: a stack of thin steel sheets, with paper round it, and a cheek at each end.
        for (int x = -half; x < half; x += 2) {
            graphics.fill(cx + x, cy - 11, cx + x + 2, cy + 11, (x / 2 & 1) == 0 ? 0xFFD8CBAE : 0xFFCDBF9F);
        }
        float thick = Mth.clamp(design.wire() / 10.0F * 2.1F, 2.0F, 12.0F);
        int row = Math.max(1, (int) (half * 2 / thick));
        int layers = Mth.positiveCeilDiv(design.turns(), row);
        float up = Math.min(thick * (flat ? 1.0F : 0.87F), 24.0F / Math.max(1, layers));
        float each = half * 2.0F / row;
        float turns = wound * design.turns();
        float overX = cx - half + each / 2.0F;
        float overY = cy - 11.0F;
        graphics.flush();
        float[] last = {overX, overY};
        graphics.drawManaged(() -> {
            float rough = Math.min(1.0F, work.rough(Math.min(work.done(), StatorWork.COILS - 1)) * 0.6F);
            for (int i = 0; i < Mth.ceil(turns); i++) {
                int layer = i / row;
                int along = i % row;
                boolean back = layer % 2 == 1;
                float part = Math.min(1.0F, turns - i);
                float x = cx - half + (back ? row - 1 - along + 0.5F : along + 0.5F) * each + rough * each * 0.7F * Mth.sin(i * 12.9F);
                float out = 11.0F + (layer + 1) * up;
                float lean = rough * 3.0F * Mth.sin(i * 7.3F);
                float bottom = Mth.lerp(part, cy - out, cy + out);
                float a = x - each * 0.48F;
                float b = x + each * 0.48F;
                Ink.patch(graphics, a + lean, cy - out, b + lean, cy - out, b - lean, bottom, a - lean, bottom, Ink.shade(color, flat ? 0.92F : 0.72F));
                if (each >= 3.0F) {
                    Ink.patch(graphics, a + each * 0.2F + lean, cy - out, a + each * 0.55F + lean, cy - out, a + each * 0.55F - lean, bottom, a + each * 0.2F - lean, bottom, Ink.shade(color, flat ? 1.06F : 1.28F));
                }
                Ink.patch(graphics, b - Math.max(0.6F, each * 0.12F) + lean, cy - out, b + lean, cy - out, b - lean, bottom, b - Math.max(0.6F, each * 0.12F) - lean, bottom, Ink.shade(color, 0.42F));
                last[0] = x + lean;
                last[1] = cy - out;
            }
        });
        for (int s = -1; s <= 1; s += 2) {
            int x = cx + s * (half + 3);
            graphics.fill(x - 3, cy - 37, x + 3, cy + 37, 0xFF6F7682);
            graphics.fill(x - 3, cy - 37, x - 2, cy + 37, 0xFFA4ABB6);
            graphics.fill(x + 2, cy - 37, x + 3, cy + 37, 0xFF3F454E);
        }
        // The reel it comes off, the hand's guide, and the wire: slack hangs, and tight goes straight.
        int rx = x0 + 180;
        int ry = y0 + 40;
        float gx = x0 + 146;
        float gy = y0 + 52 - 22.0F * pull;
        boolean tight = pull > work.wants(work.wound()) + work.easy();
        boolean loose = pull < work.wants(work.wound()) - work.easy();
        boolean told = isGoing() && work.speed() > 0.02F;
        graphics.drawManaged(() -> {
            Ink.disc(graphics, rx, ry, 17.0F, 0xFF6B4A2B);
            Ink.disc(graphics, rx, ry, 14.0F, Ink.shade(color, 0.7F));
            for (int i = 0; i < 5; i++) {
                Ink.arc(graphics, rx, ry, 5.0F + i * 2.0F, 5.8F + i * 2.0F, 0.0F, 1.0F, Ink.shade(color, 1.1F));
            }
            Ink.disc(graphics, rx, ry, 4.0F, 0xFF2B2F36);
            float spoke = -at * 0.5F;
            Ink.line(graphics, rx, ry, rx + 13.0F * Mth.sin(spoke), ry - 13.0F * Mth.cos(spoke), 1.4F, 0xFF3A2614);
            float wide = Mth.clamp(thick * 0.45F, 1.0F, 3.4F);
            int wire = told && tight ? mix(color, RED, 0.6F) : Ink.shade(color, 1.12F);
            hang(graphics, last[0], last[1], gx, gy, 16.0F * Math.max(0.0F, 0.42F - pull), wide, wire);
            hang(graphics, gx, gy, rx - 2.0F, ry - 13.0F, 12.0F * Math.max(0.0F, 0.42F - pull), wide, wire);
            // Whose hand that is, holding it between two bits of felt.
            Ink.patch(graphics, gx - 6.0F, gy - 5.0F, gx + 6.0F, gy - 5.0F, gx + 6.0F, gy - 1.0F, gx - 6.0F, gy - 1.0F, 0xFFB9ABA0);
            Ink.patch(graphics, gx - 6.0F, gy + 1.0F, gx + 6.0F, gy + 1.0F, gx + 6.0F, gy + 5.0F, gx - 6.0F, gy + 5.0F, 0xFF9C8E84);
            // The crank.
            float hx = cx - half - 12;
            float hy = cy;
            Ink.disc(graphics, hx, hy, 6.0F, 0xFF2D3138);
            float ex = hx + 17.0F * Mth.sin(at);
            float ey = hy - 17.0F * Mth.cos(at);
            Ink.line(graphics, hx, hy, ex, ey, 4.0F, 0xFFA9B0BB);
            Ink.disc(graphics, ex, ey, 4.5F, 0xFF8A3B2C);
            Ink.disc(graphics, hx, hy, 2.5F, 0xFFD7DCE3);
        });
        int count = (int) (work.wound() * design.turns() + 0.02F);
        text(graphics, say("turns", count, design.turns()), cx, y0 + 24, wound >= 0.978F && wound <= 1.022F ? GREEN : wound > 1.022F ? RED : PALE);
        lights(graphics, x0 + 176, y0 + 112, StatorWork.COILS, work.done(), i -> Math.abs(work.missed(i)) < 0.03F && work.rough(i) < 1.2F ? 0xFF4FBF6B : Math.abs(work.missed(i)) < 0.07F ? AMBER : RED);
        text(graphics, say("coils"), x0 + 176, y0 + 100, MUTED_ON_DARK);
        pace(graphics, gx0, gy0, gx1, gy1, work::wants, work.easy(), StatorWork.BURST, wound, pull, say("tension"), say("on", Math.round(wound * 100.0F)), color);
        if (!isGoing()) {
            return;
        }
        boolean shown = since < 16 && work.done() > 0 && !work.isStarted();
        float missed = shown ? work.missed(work.done() - 1) : 0.0F;
        String says = shown ? missed > 0.03F ? "wind_over" : missed < -0.03F ? "wind_under" : "wind_good" : !work.isStarted() ? "wind" : wound > 0.9F ? "wind_stop" : work.speed() < 0.05F ? "wind_on" : tight ? "wind_tight"
                : loose ? "wind_loose" : "winding";
        caption(graphics, says, switch (says) {
            case "wind_good", "winding" -> GREEN;
            case "wind_over", "wind_tight" -> RED;
            case "wind" -> PALE;
            default -> AMBER;
        }, x0, x1, y1);
    }

    /** A wire from one place to another, that hangs {@code sag} in the middle. */
    private static void hang(GuiGraphics graphics, float ax, float ay, float bx, float by, float sag, float wide, int color) {
        float px = ax;
        float py = ay;
        for (int i = 1; i <= 10; i++) {
            float t = i / 10.0F;
            float x = Mth.lerp(t, ax, bx);
            float y = Mth.lerp(t, ay, by) + sag * 4.0F * t * (1.0F - t);
            Ink.line(graphics, px, py, x, y, wide, color);
            px = x;
            py = y;
        }
    }

    // ---- magnets ----

    /** The rotor from its end, with what goes in it next over the top (and another underneath, if there are a lot); and how hard to hold that back. */
    private void drawMagnets(GuiGraphics graphics, float partialTick, RotorWork work, RotorDesign design, int x0, int y0, int x1, int y1) {
        int gx0 = x0 + 218;
        int gx1 = x1 - 14;
        int gy0 = y0 + 34;
        int gy1 = y0 + 116;
        screen.follow(gy0, gy1);
        float down = Mth.lerp(partialTick, alongBefore, 1.0F - work.height());
        float hold = Mth.lerp(partialTick, muchBefore, work.hold());
        boolean cage = design.isCage();
        boolean two = work.together() == 2;
        float cx = x0 + 104;
        float cy = y0 + (two ? 86 : 100);
        float r = two ? 29.0F : 36.0F;
        float far = two ? 21.0F : 34.0F;
        int n = design.count();
        float deep = 3.5F + design.thick() * 0.6F;
        // It's turned round to the next place as soon as one's in.
        float to = -(float) Math.min(work.done(), work.rounds() - 1) / n;
        float from = work.done() == 0 ? to : -(float) (work.done() - 1) / n;
        float round = work.done() == 0 ? 0.0F : Mth.lerp(Mth.clamp((since + partialTick) / 7.0F, 0.0F, 1.0F), from, to);
        float half = 0.42F / n;
        graphics.drawManaged(() -> {
            Ink.disc(graphics, cx, cy, r + 0.6F, 0xFF22262C);
            Ink.disc(graphics, cx, cy, r, 0xFF757C87);
            Ink.arc(graphics, cx, cy, r * 0.62F, r * 0.66F, 0.0F, 1.0F, 0xFF5B626C);
            for (int i = 0; i < n; i++) { // holes, that make it lighter
                float t = (round + (i + 0.5F) / n) * Mth.TWO_PI;
                Ink.disc(graphics, cx + r * 0.44F * Mth.sin(t), cy - r * 0.44F * Mth.cos(t), r * 0.075F, 0xFF23272D);
            }
            Ink.disc(graphics, cx, cy, r * 0.24F, 0xFF3A3F47);
            Ink.disc(graphics, cx, cy, r * 0.17F, 0xFFC9CED6);
            for (int i = 0; i < n; i++) {
                float t = round + (float) i / n;
                int which = two && i >= n / 2 ? i - n / 2 : i;
                boolean in = which < work.done();
                if (cage) {
                    Ink.disc(graphics, cx + (r - deep * 0.62F) * Mth.sin(t * Mth.TWO_PI), cy - (r - deep * 0.62F) * Mth.cos(t * Mth.TWO_PI), deep * 0.5F, in ? COPPER : 0xFF1B1E23);
                } else {
                    Ink.arc(graphics, cx, cy, r - deep, r + 0.6F, t - half, t + half, 0xFF1B1E23);
                    if (in) {
                        boolean north = (which % 2 == 0) == work.isRight(which) ^ (two && i >= n / 2 && n / 2 % 2 == 1);
                        magnet(graphics, cx, cy, r - deep, r, t, half * 0.93F, north, design, work.landed(which) > RotorWork.SOFT * 1.5F);
                    }
                }
            }
        });
        if (isGoing() || work.done() < work.rounds()) {
            for (int s = 0; s < work.together(); s++) {
                float t = s / 2.0F;
                boolean north = work.isNorth() ^ (s == 1 && n / 2 % 2 == 1);
                float out = r + (1.0F - down) * far;
                float squash = work.turning() > 0.0F ? Math.abs(1.0F - 2.0F * work.turning()) : 1.0F;
                graphics.pose().pushPose();
                graphics.pose().translate(0.0F, 0.0F, 20.0F);
                graphics.drawManaged(() -> {
                    float side = Mth.cos(t * Mth.TWO_PI);
                    if (cage) {
                        Ink.disc(graphics, cx, cy - side * (out - deep * 0.62F), deep * 0.5F, COPPER);
                        Ink.disc(graphics, cx - 1.0F, cy - side * (out - deep * 0.62F) - 1.0F, deep * 0.22F, 0xFFE9A271);
                    } else {
                        // The harder it's pulled, the more there is of that to be seen.
                        float near = Mth.clamp(down * 1.3F - 0.3F, 0.0F, 1.0F);
                        for (int i = -2; i <= 2; i++) {
                            float x = cx + i * r * half * 2.4F;
                            Ink.line(graphics, x, cy - side * (r + 1.0F), x, cy - side * (out - deep * squash), 0.8F, mix(0x00FFFFFF, 0xA0FFE9B0, near));
                        }
                        magnet(graphics, cx, cy, out - deep * squash, out, t, half * 0.93F * r / Math.max(r, out), north, design, false);
                    }
                    // What it's held back by: a pair of wooden tongs.
                    float y = cy - side * (out + 1.0F);
                    float open = cage ? deep * 0.5F + 1.6F : r * half * 5.2F;
                    for (int q = -1; q <= 1; q += 2) {
                        Ink.line(graphics, cx + q * open, y + side * deep * 0.6F, cx + q * (open + 3.0F), y - side * 13.0F, 3.2F, 0xFFB98A52);
                        Ink.line(graphics, cx + q * (open + 3.0F), y - side * 13.0F, cx + q * 2.0F, y - side * 30.0F, 3.2F, 0xFFA3763F);
                    }
                });
                graphics.pose().popPose();
            }
        }
        if (!cage) {
            // What the paint on them means.
            for (int i = 0; i < 2; i++) {
                int y = y0 + 26 + i * 13;
                graphics.fill(x0 + 10, y, x0 + 20, y + 10, i == 0 ? NORTH : SOUTH);
                graphics.drawString(screen.font(), say(i == 0 ? "north" : "south"), x0 + 24, y + 1, MUTED_ON_DARK, false);
            }
        }
        pace(graphics, gx0, gy0, gx1, gy1, work::wants, work.easy(), 1.0F, down, hold, say(cage ? "squeeze" : "hold"), say("deep", Math.round(down * 100.0F)), 0xFFFFD27A);
        if (!isGoing()) {
            return;
        }
        boolean shown = since < 14 && work.done() > 0;
        float landed = shown ? work.landed(work.done() - 1) : 0.0F;
        String says = shown ? !cage && !work.isRight(work.done() - 1) ? "set_wrong" : landed > RotorWork.SOFT * 1.5F ? "set_hard" : "set_good"
                : cage ? "bars" : work.done() == 0 && work.height() > 0.8F ? "magnets" : work.canTurn() && work.height() > 0.6F ? "which_way" : "gently";
        caption(graphics, says, switch (says) {
            case "set_good" -> GREEN;
            case "set_wrong", "set_hard" -> RED;
            case "which_way" -> AMBER;
            default -> PALE;
        }, x0, x1, y1);
    }

    private static void magnet(GuiGraphics graphics, float cx, float cy, float in, float out, float turn, float half, boolean north, RotorDesign design, boolean chipped) {
        int color = 0xFF000000 | design.magnets().color;
        Ink.arc(graphics, cx, cy, in, out, turn - half, turn + half, color);
        Ink.arc(graphics, cx, cy, out - (out - in) * 0.42F, out, turn - half, turn + half, north ? NORTH : SOUTH);
        Ink.arc(graphics, cx, cy, out - 0.9F, out, turn - half, turn + half, Ink.shade(north ? NORTH : SOUTH, 1.3F));
        if (chipped) {
            Ink.arc(graphics, cx, cy, out - (out - in) * 0.55F, out + 0.4F, turn + half * 0.45F, turn + half * 0.8F, 0xFF1B1E23);
        }
    }

    // ---- the oven ----

    /** What's been made, over the burner; and how hot it is. */
    private void drawOven(GuiGraphics graphics, float partialTick, HandWork.Oven oven, int x0, int y0, int x1, int y1) {
        float heat = Mth.lerp(partialTick, heatBefore, oven.heat());
        float cx = x0 + 104;
        float cy = y0 + 72;
        float warm = Mth.clamp(heat / 1.4F, 0.0F, 1.0F);
        int glow = mix(0xFFB8BCC4, heat > HandWork.Oven.HIGH ? 0xFFFF9A62 : 0xFFFFD9A8, warm);
        if (screen.holding && isGoing()) {
            graphics.drawManaged(() -> {
                for (int i = 0; i < 9; i++) {
                    float h = 15.0F + 8.0F * Mth.sin((Util.getMillis() % 100000L) * 0.021F + i * 1.9F);
                    float x = cx - 40.0F + i * 10.0F;
                    Ink.patch(graphics, x - 3.5F, y0 + 130, x + 3.5F, y0 + 130, x + 0.4F, y0 + 130 - h, x - 0.4F, y0 + 130 - h, i % 2 == 0 ? 0xFFFF9A2E : 0xFF6FB4FF);
                }
            });
        }
        graphics.fill(Math.round(cx) - 50, y0 + 130, Math.round(cx) + 50, y0 + 134, 0xFF50575F);
        graphics.fill(Math.round(cx) - 44, y0 + 134, Math.round(cx) - 38, y0 + 146, 0xFF3A4048);
        graphics.fill(Math.round(cx) + 38, y0 + 134, Math.round(cx) + 44, y0 + 146, 0xFF3A4048);
        float spin = (Util.getMillis() % 14400L) / 40.0F;
        HandBenchScreen.shape(graphics, screen.making.made(), HandShapes.ALONE, cx, cy, 14.0F, isGoing() ? spin : -32.0F, 20.0F, glow, 0.0F, -2.6F, 0.0F);
        // How hot, and how hot it should be.
        int gx0 = x0 + 218;
        int gx1 = x1 - 14;
        int wide = gx1 - gx0;
        int gy = y0 + 54;
        float most = 1.5F;
        graphics.fill(gx0 - 1, gy - 1, gx1 + 1, gy + 15, 0xFF0B0C0E);
        for (int i = 0; i < wide; i++) {
            float h = (float) i / wide * most;
            graphics.fill(gx0 + i, gy, gx0 + i + 1, gy + 14, h < 0.7F ? mix(0xFF2B3446, 0xFF7C2A1C, h / 0.7F) : h < 1.1F ? mix(0xFF7C2A1C, 0xFFE8641F, (h - 0.7F) / 0.4F) : mix(0xFFE8641F, 0xFFFFE08A, (h - 1.1F) / 0.4F));
        }
        int low = gx0 + Math.round(HandWork.Oven.LOW / most * wide);
        int high = gx0 + Math.round(HandWork.Oven.HIGH / most * wide);
        graphics.fill(low, gy - 5, high, gy - 1, 0xFF4FBF6B);
        graphics.fill(low, gy + 15, high, gy + 19, 0xFF4FBF6B);
        int needle = gx0 + Math.round(Math.min(heat, most) / most * wide);
        graphics.fill(needle - 2, gy - 7, needle + 3, gy + 21, 0xFF101317);
        graphics.fill(needle - 1, gy - 6, needle + 2, gy + 20, 0xFFFFFFFF);
        text(graphics, say("heat"), (gx0 + gx1) / 2.0F, gy - 20, MUTED_ON_DARK);
        int by = gy + 44;
        graphics.fill(gx0 - 1, by - 1, gx1 + 1, by + 9, 0xFF0B0C0E);
        graphics.fill(gx0, by, gx1, by + 8, 0xFF2A2F37);
        graphics.fill(gx0, by, gx0 + Math.round(oven.set() * wide), by + 8, 0xFF4FBF6B);
        text(graphics, say("set", Math.round(oven.set() * 100.0F)), (gx0 + gx1) / 2.0F, by + 14, PALE);
        if (!isGoing()) {
            return;
        }
        boolean hot = heat > HandWork.Oven.HIGH;
        boolean cold = heat < HandWork.Oven.LOW;
        String says = hot ? "oven_hot" : !cold ? "oven_good" : oven.set() > 0.0F ? "oven_cold" : work.stage();
        caption(graphics, says, hot ? RED : !cold ? GREEN : oven.set() > 0.0F ? AMBER : PALE, x0, x1, y1);
    }

    // ---- cells ----

    /** Two strips of foil and what keeps them apart, from above, going onto the roll; and how far off their edges are. */
    private void drawRolling(GuiGraphics graphics, float partialTick, CellWork work, CellDesign design, int x0, int y0, int x1, int y1) {
        int gx0 = x0 + 218;
        int gx1 = x1 - 14;
        int gy0 = y0 + 34;
        int gy1 = y0 + 116;
        screen.follow(gy0, gy1);
        float rolled = Mth.lerp(partialTick, alongBefore, work.rolled());
        float much = Mth.lerp(partialTick, muchBefore, 0.5F + work.off() / 2.0F);
        float off = (much - 0.5F) * 2.0F;
        float cy = y0 + 74;
        float tall = 25.0F;
        float left = x0 + 34;
        float right = x0 + 202;
        int plus = 0xFF000000 | design.plus().color;
        int minus = 0xFF000000 | design.minus().color;
        float slide = Mth.lerp(partialTick, turnBefore, turn) * 60.0F;
        float roll = 9.0F + 15.0F * Mth.sqrt(rolled);
        graphics.drawManaged(() -> {
            // The one that stays put: it's what the other's to be kept on.
            Ink.patch(graphics, left, cy - tall - 5.0F, right, cy - tall - 5.0F, right, cy + tall + 5.0F, left, cy + tall + 5.0F, 0xFFE9E7DE);
            Ink.patch(graphics, left, cy - tall, right, cy - tall, right, cy + tall, left, cy + tall, minus);
            for (int i = 0; i < 9; i++) {
                float x = left + Mth.positiveModulo(i * 20.0F - slide, 180.0F);
                if (x < right - 3.0F) {
                    Ink.patch(graphics, x, cy - tall, x + 2.5F, cy - tall, x + 2.5F, cy + tall, x, cy + tall, Ink.shade(minus, 1.25F));
                }
            }
            // The one that wanders: more, the further on it is.
            float to = -off * 13.0F;
            float bend = to * 0.25F;
            float t2 = tall - 3.0F;
            float mid = Mth.lerp(0.5F, left, right);
            Ink.patch(graphics, left, cy - t2 + to, mid, cy - t2 + bend, mid, cy + t2 + bend, left, cy + t2 + to, plus);
            Ink.patch(graphics, mid, cy - t2 + bend, right, cy - t2, right, cy + t2, mid, cy + t2 + bend, plus);
            for (int i = 0; i < 9; i++) {
                float x = left + Mth.positiveModulo(i * 20.0F + 9.0F - slide, 180.0F);
                if (x < right - 3.0F) {
                    float at = x < mid ? Mth.lerp((x - left) / (mid - left), to, bend) : Mth.lerp((x - mid) / (right - mid), bend, 0.0F);
                    Ink.patch(graphics, x, cy - t2 + at, x + 2.5F, cy - t2 + at, x + 2.5F, cy + t2 + at, x, cy + t2 + at, Ink.shade(plus, 1.22F));
                }
            }
            // The roll itself.
            float a = left - roll * 0.55F;
            float b = left + roll * 0.55F;
            for (int i = 0; i < 12; i++) {
                float u0 = i / 12.0F;
                float u1 = (i + 1) / 12.0F;
                float light = 0.55F + 0.65F * Mth.sin((u0 + u1) / 2.0F * Mth.PI);
                Ink.patch(graphics, Mth.lerp(u0, a, b), cy - tall - 7.0F, Mth.lerp(u1, a, b) + 0.3F, cy - tall - 7.0F, Mth.lerp(u1, a, b) + 0.3F, cy + tall + 7.0F, Mth.lerp(u0, a, b), cy + tall + 7.0F, Ink.shade(0xFFDAD7CC, light));
            }
            for (int s = -1; s <= 1; s += 2) {
                Ink.patch(graphics, left - 4.0F, cy + s * (tall + 7.0F), left + 4.0F, cy + s * (tall + 7.0F), left + 4.0F, cy + s * (tall + 17.0F), left - 4.0F, cy + s * (tall + 17.0F), STEEL);
            }
            // The guide that steers it.
            float gy = cy + (0.5F - work.steer()) * 26.0F;
            Ink.line(graphics, mid + 34.0F, gy - tall - 8.0F, mid + 34.0F, gy + tall + 8.0F, 4.0F, 0xFFB98A52);
            Ink.disc(graphics, mid + 34.0F, gy - tall - 9.0F, 4.0F, 0xFF8A3B2C);
            Ink.disc(graphics, mid + 34.0F, gy + tall + 9.0F, 4.0F, 0xFF8A3B2C);
        });
        text(graphics, say("rolled", Math.round(rolled * 100.0F)), x0 + 112, y0 + 122, PALE);
        pace(graphics, gx0, gy0, gx1, gy1, at -> 0.5F, work.easy() / 2.0F, 1.0F, rolled, much, say("edge"), Component.empty(), plus);
        if (!isGoing()) {
            return;
        }
        String says = work.speed() < 0.05F ? rolled > 0.0F ? "roll_on" : "roll" : off > work.easy() ? "roll_down" : off < -work.easy() ? "roll_up" : "rolling";
        caption(graphics, says, says.equals("rolling") ? GREEN : says.equals("roll") ? PALE : says.equals("roll_on") ? AMBER : RED, x0, x1, y1);
    }

    /** One cell, cut open, with what it's filled with coming up in it. */
    private void drawFilling(GuiGraphics graphics, float partialTick, CellWork work, CellDesign design, int x0, int y0, int x1, int y1) {
        float level = Mth.lerp(partialTick, Math.min(alongBefore, 2.0F), work.level());
        float cx = x0 + 104;
        float foot = y0 + 134;
        float high = 78.0F;
        float half = design.form() == CellDesign.Form.CYLINDERS ? 25.0F : design.form() == CellDesign.Form.POUCHES ? 36.0F : 40.0F;
        int plus = 0xFF000000 | design.plus().color;
        int minus = 0xFF000000 | design.minus().color;
        int wet = 0xFF7FE0D2;
        float line = foot - high * 0.86F;
        graphics.drawManaged(() -> {
            // The can, and the foil that's in it: a layer of each, over and over.
            Ink.patch(graphics, cx - half - 4.0F, foot - high - 8.0F, cx + half + 4.0F, foot - high - 8.0F, cx + half + 4.0F, foot + 4.0F, cx - half - 4.0F, foot + 4.0F, 0xFFAAB1BC);
            Ink.patch(graphics, cx - half, foot - high - 8.0F, cx + half, foot - high - 8.0F, cx + half, foot, cx - half, foot, 0xFF15181D);
            int n = Math.round(half / (1.6F + design.coat() * 0.14F));
            float each = half * 2.0F / (n * 2);
            float soaked = foot - high * 0.8F * work.drunk();
            for (int i = 0; i < n * 2; i++) {
                float a = cx - half + i * each;
                int color = i % 2 == 0 ? plus : minus;
                Ink.patch(graphics, a + each * 0.12F, foot - high * 0.8F, a + each * 0.88F, foot - high * 0.8F, a + each * 0.88F, foot - 1.0F, a + each * 0.12F, foot - 1.0F, Ink.shade(color, 0.72F));
                if (work.drunk() > 0.0F) {
                    Ink.patch(graphics, a + each * 0.12F, soaked, a + each * 0.88F, soaked, a + each * 0.88F, foot - 1.0F, a + each * 0.12F, foot - 1.0F, mix(color, wet, 0.35F));
                }
            }
            float top = foot - high * 0.86F * Math.min(level, CellWork.BRIM);
            Ink.patch(graphics, cx - half, top, cx + half, top, cx + half, foot, cx - half, foot, 0x667FE0D2);
            Ink.patch(graphics, cx - half, top - 0.6F, cx + half, top - 0.6F, cx + half, top + 0.8F, cx - half, top + 0.8F, 0xFFC8FFF6);
            if (level > 0.1F && work.drunk() < 1.0F) { // (air, coming out as it soaks in)
                for (int i = 0; i < 7; i++) {
                    float t = (Util.getMillis() + i * 311L) % 1500L / 1500.0F;
                    float y = Mth.lerp(t, foot - 4.0F, top + 2.0F);
                    Ink.disc(graphics, cx + (i - 3) * half * 0.27F + 1.5F * Mth.sin(t * 12.0F + i), y, 1.3F, 0xB0E8FFFB);
                }
            }
            // The nozzle, and what comes out of it.
            Ink.patch(graphics, cx - 5.0F, y0 + 20, cx + 5.0F, y0 + 20, cx + 2.5F, y0 + 36, cx - 2.5F, y0 + 36, 0xFF8C929C);
            if (work.flow() > 0.02F) {
                float w = 0.6F + 1.5F * work.flow();
                Ink.patch(graphics, cx - w, y0 + 36, cx + w, y0 + 36, cx + w * 0.8F, top, cx - w * 0.8F, top, wet);
            }
            if (level >= CellWork.BRIM * 0.98F) {
                for (int s = -1; s <= 1; s += 2) {
                    Ink.patch(graphics, cx + s * half, foot - high - 9.0F, cx + s * (half + 9.0F), foot - high - 9.0F, cx + s * (half + 10.0F), foot + 4.0F, cx + s * (half + 5.0F), foot + 4.0F, 0xB07FE0D2);
                }
            }
        });
        for (int x = Math.round(cx - half) - 10; x < cx + half + 10; x += 6) { // how far up it should be
            graphics.fill(x, Math.round(line), x + 4, Math.round(line) + 1, AMBER);
        }
        int gx0 = x0 + 218;
        int gx1 = x1 - 14;
        int wide = gx1 - gx0;
        gauge(graphics, gx0, gx1, y0 + 50, say("level", Math.round(level * 100.0F)), level / CellWork.BRIM, 1.0F / CellWork.BRIM, 0xFF7FE0D2);
        gauge(graphics, gx0, gx1, y0 + 88, say("soaked", Math.round(work.drunk() * 100.0F)), work.drunk(), -1.0F, 0xFF4F9FD0);
        if (!isGoing()) {
            return;
        }
        boolean drinking = work.drunk() < 1.0F && level > 0.1F;
        String says = level > 1.03F ? "fill_over" : level < 0.02F && !screen.holding ? "fill" : level >= 0.975F ? drinking ? "fill_wait" : "fill_good" : drinking && !screen.holding ? "fill_drinks" : !drinking && !screen.holding ? "fill_more" : "filling";
        caption(graphics, says, says.equals("fill_over") ? RED : says.equals("fill_good") || says.equals("filling") ? GREEN : says.equals("fill") ? PALE : AMBER, x0, x1, y1);
    }

    private void gauge(GuiGraphics graphics, int x0, int x1, int y, Component name, float much, float line, int color) {
        text(graphics, name, (x0 + x1) / 2.0F, y - 12, PALE);
        graphics.fill(x0 - 1, y - 1, x1 + 1, y + 11, 0xFF0B0C0E);
        graphics.fill(x0, y, x1, y + 10, 0xFF2A2F37);
        graphics.fill(x0, y, x0 + Math.round(Mth.clamp(much, 0.0F, 1.0F) * (x1 - x0)), y + 10, color);
        if (line >= 0.0F) {
            int at = x0 + Math.round(line * (x1 - x0));
            graphics.fill(at, y - 3, at + 1, y + 13, AMBER);
        }
    }

    /** The tops of the cells, with a strap over them that's welded down a spot at a time. */
    private void drawWelding(GuiGraphics graphics, float partialTick, CellWork work, CellDesign design, int x0, int y0, int x1, int y1) {
        float heat = Mth.lerp(partialTick, Math.min(heatBefore, work.heat()), work.heat());
        int all = CellWork.WELDS;
        int plus = 0xFF000000 | design.plus().color;
        float each = 29.0F;
        float start = x0 + 104 - each * (all - 1) / 2.0F;
        float cy = y0 + 104;
        float strap = 5.0F + design.strap() * 0.7F;
        boolean on = isGoing() && screen.holding && !work.isPaused() && !work.isOver();
        graphics.drawManaged(() -> {
            for (int i = 0; i < all; i++) {
                float x = start + i * each;
                if (design.form() == CellDesign.Form.CYLINDERS) {
                    Ink.disc(graphics, x, cy, 13.0F, Ink.shade(plus, 0.8F));
                    Ink.disc(graphics, x, cy, 11.0F, 0xFFBFC5CE);
                    Ink.disc(graphics, x, cy, 7.5F, 0xFF7D848F);
                    Ink.disc(graphics, x, cy, 6.5F, 0xFFE4E7EC);
                } else {
                    boolean bag = design.form() == CellDesign.Form.POUCHES;
                    Ink.patch(graphics, x - 13.0F, cy - 17.0F, x + 13.0F, cy - 17.0F, x + 13.0F, cy + 17.0F, x - 13.0F, cy + 17.0F, bag ? 0xFFC3C9D1 : Ink.shade(plus, 0.9F));
                    Ink.patch(graphics, x - 8.0F, cy - 8.0F, x + 8.0F, cy - 8.0F, x + 8.0F, cy + 8.0F, x - 8.0F, cy + 8.0F, bag ? Ink.shade(plus, 1.1F) : 0xFFE0E3E8);
                }
            }
            Ink.patch(graphics, start - 11.0F, cy - strap, start + each * (all - 1) + 11.0F, cy - strap, start + each * (all - 1) + 11.0F, cy + strap, start - 11.0F, cy + strap, COPPER);
            Ink.patch(graphics, start - 11.0F, cy - strap, start + each * (all - 1) + 11.0F, cy - strap, start + each * (all - 1) + 11.0F, cy - strap + 1.2F, start - 11.0F, cy - strap + 1.2F, 0xFFE9A271);
            for (int i = 0; i < Math.min(all, work.welds()); i++) {
                float off = work.welded(i);
                for (int s = -1; s <= 1; s += 2) {
                    float x = start + i * each + s * 2.6F;
                    Ink.disc(graphics, x, cy, 2.4F, off > 0.02F ? 0xFF15110F : 0xFF6E4024);
                    Ink.disc(graphics, x - 0.3F, cy - 0.3F, off < -0.02F ? 0.8F : 1.5F, off > 0.02F ? 0xFF3A2A22 : 0xFFD9DCE2);
                }
            }
            if (work.welds() < all) {
                float x = start + work.welds() * each;
                float lift = on || work.heat() > 0.0F ? 0.0F : 12.0F;
                float glow = Mth.clamp(heat, 0.0F, 1.0F);
                if (heat > 0.02F) {
                    Ink.disc(graphics, x, cy, 3.0F + 5.0F * glow, mix(0x00FF6A1A, 0xC0FF8A2A, glow));
                    Ink.disc(graphics, x, cy, 1.5F + 3.0F * glow, mix(0xFFB0401A, 0xFFFFF6D0, glow));
                }
                for (int s = -1; s <= 1; s += 2) { // the welder's two copper points
                    float px = x + s * 2.6F;
                    Ink.patch(graphics, px - 1.0F, cy - lift, px + 1.0F, cy - lift, px + 2.6F + s * 2.0F, cy - lift - 12.0F, px - 2.6F + s * 2.0F, cy - lift - 12.0F, 0xFFD58A55);
                    Ink.patch(graphics, px - 3.2F + s * 2.0F, y0 + 22, px + 3.2F + s * 2.0F, y0 + 22, px + 3.2F + s * 2.0F, cy - lift - 12.0F, px - 3.2F + s * 2.0F, cy - lift - 12.0F, 0xFF4A515C);
                }
                if (on && heat > 0.1F) {
                    long now = Util.getMillis();
                    for (int i = 0; i < 10; i++) {
                        float t = ((now + i * 83L) % 420L) / 420.0F;
                        float a = i * 2.4F + (now / 420L + i) * 1.7F;
                        float sx = x + Mth.cos(a) * 26.0F * t;
                        float sy = cy + Mth.sin(a) * 16.0F * t + 14.0F * t * t;
                        Ink.line(graphics, sx, sy, sx + Mth.cos(a) * 3.0F, sy + Mth.sin(a) * 3.0F, 1.0F, mix(0xFFFFF3C4, 0x00FF7A1A, t));
                    }
                }
            }
        });
        lights(graphics, x0 + 104, y0 + 130, all, work.welds(), i -> Math.abs(work.welded(i)) < 0.012F ? 0xFF4FBF6B : work.welded(i) < 0.0F ? AMBER : RED);
        // How hot it is, and when to let go.
        int gx0 = x0 + 218;
        int gx1 = x1 - 14;
        int wide = gx1 - gx0;
        int gy = y0 + 62;
        graphics.fill(gx0 - 1, gy - 1, gx1 + 1, gy + 19, 0xFF0B0C0E);
        for (int i = 0; i < wide; i++) {
            float h = (float) i / wide;
            graphics.fill(gx0 + i, gy, gx0 + i + 1, gy + 18, h < 0.6F ? mix(0xFF2B3446, 0xFFB0401A, h / 0.6F) : mix(0xFFB0401A, 0xFFFFE08A, (h - 0.6F) / 0.4F));
        }
        if (work.welds() < all) {
            int low = gx0 + Math.round(work.low() * wide);
            int high = gx0 + Math.round(work.high() * wide);
            graphics.fill(low, gy - 6, high, gy + 24, 0x6060E07F);
            graphics.fill(low, gy - 6, high, gy - 2, 0xFF4FBF6B);
            graphics.fill(low, gy + 20, high, gy + 24, 0xFF4FBF6B);
        }
        int needle = gx0 + Math.round(Mth.clamp(heat, 0.0F, 1.0F) * wide);
        graphics.fill(needle - 2, gy - 8, needle + 3, gy + 26, 0xFF101317);
        graphics.fill(needle - 1, gy - 7, needle + 2, gy + 25, 0xFFFFFFFF);
        text(graphics, say("weld_heat"), (gx0 + gx1) / 2.0F, gy - 22, MUTED_ON_DARK);
        if (!isGoing()) {
            return;
        }
        boolean shown = since < 14 && work.welds() > 0 && !on;
        float off = shown ? work.welded(work.welds() - 1) : 0.0F;
        String says = shown ? off > 0.012F ? "weld_burned" : off < -0.012F ? "weld_weak" : "weld_good" : on && work.welds() < all && heat >= work.low() ? "weld_now" : on ? "welding" : "weld";
        caption(graphics, says, switch (says) {
            case "weld_good", "weld_now" -> GREEN;
            case "weld_burned" -> RED;
            case "weld_weak" -> AMBER;
            default -> PALE;
        }, x0, x1, y1);
    }
}
