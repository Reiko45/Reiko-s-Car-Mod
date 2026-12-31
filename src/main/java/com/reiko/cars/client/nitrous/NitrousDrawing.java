package com.reiko.cars.client.nitrous;

import com.reiko.cars.client.fuel.FuelBenchScreen;
import com.reiko.cars.nitrous.BottleShape;
import com.reiko.cars.nitrous.NitrousText;
import com.reiko.cars.nitrous.ProofTest;
import com.reiko.cars.nitrous.ShotPlan;
import com.reiko.cars.nitrous.StageJets;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/** What a Nitrous Bench and a Jet Kit draw: bottles, a test gauge, a pair of jets, and what a controller's going to do. */
final class NitrousDrawing {
    /** One for each stage: blue, violet and rose. */
    static final int[] STAGE = {0xFF4FA3F7, 0xFF9C7BF2, 0xFFF0719B};
    static final int BLUE = 0xFF4FA3F7;
    static final int RED = 0xFFE0564A;
    static final int GREEN = 0xFF60D67E;
    static final int GOLD = 0xFFFFC247;
    private static final int DIM = 0xFF3A424E;

    private NitrousDrawing() {
    }

    // ---- bottles, from above ----

    /** Bottles side by side with their valves at the top, in the middle of a box, {@code scale} pixels to a centimeter. */
    static void bottles(GuiGraphics graphics, Font font, float x, float y, float scale, BottleShape shape, int color, boolean wound) {
        float across = shape.across() * scale;
        float gap = BottleShape.GAP / (float) BottleShape.PIXEL * scale;
        float row = shape.count() * across + (shape.count() - 1) * gap;
        for (int i = 0; i < shape.count(); i++) {
            bottle(graphics, font, x - row / 2.0F + i * (across + gap), y, across, shape.length() * scale, color, wound);
        }
    }

    private static void bottle(GuiGraphics graphics, Font font, float x, float y, float across, float length, int color, boolean wound) {
        float middle = x + across / 2.0F;
        float neck = Math.max(2.5F, across * 0.13F);
        // Its valve, with a handle on the side.
        graphics.fill(Math.round(middle - neck), Math.round(y - 5.0F), Math.round(middle + neck), Math.round(y + 2.0F), 0xFFC9963C);
        graphics.fill(Math.round(middle - neck), Math.round(y - 5.0F), Math.round(middle - neck + 2.0F), Math.round(y + 2.0F), 0xFFF0CB74);
        graphics.fill(Math.round(middle + neck), Math.round(y - 4.0F), Math.round(middle + neck + 5.0F), Math.round(y - 1.0F), 0xFF22262C);
        float dome = across * 0.42F;
        float half = across / 2.0F;
        for (int line = 0; line < Math.round(length); line++) {
            float into = Math.max(0.0F, Math.max(dome - line, line - (length - dome * 0.55F)));
            float over = line < dome ? into / dome : into / (dome * 0.55F);
            float wide = half * Mth.sqrt(Math.max(0.02F, 1.0F - over * over));
            int row = Math.round(y) + line;
            int slices = Math.max(5, Math.round(wide * 0.8F));
            for (int i = 0; i < slices; i++) {
                float from = -1.0F + 2.0F * i / slices;
                float lit = 0.62F + 0.55F * (float) Math.exp(-sqr((from + 0.38F) / 0.42F)) - 0.18F * Math.max(0.0F, from) - (line < dome ? 0.0F : line > length - dome * 0.55F ? 0.12F : 0.0F);
                if (wound && (line + (i % 2 == 0 ? line / 3 : -line / 3) + i * 3 & 7) < 2) {
                    lit *= 0.8F; // (thread, round and round)
                }
                graphics.fill(Math.round(middle + from * wide), row, Math.round(middle + (from + 2.0F / slices) * wide), row + 1, shade(color, lit));
            }
        }
        String says = "N2O";
        if (across > font.width(says) + 5 && length > 40.0F) {
            graphics.fill(Math.round(middle - font.width(says) / 2.0F) - 3, Math.round(y + length * 0.5F) - 3, Math.round(middle + font.width(says) / 2.0F) + 2, Math.round(y + length * 0.5F) + 10, 0xFFF4F6F8);
            graphics.drawString(font, says, Math.round(middle - font.width(says) / 2.0F), Math.round(y + length * 0.5F), 0xFF1D3F8F, false);
        }
    }

    /** The room there is in a car for them, as a dashed line round it. */
    static void room(GuiGraphics graphics, float x, float y, float wide, float deep, int color) {
        int x0 = Math.round(x - wide / 2.0F);
        int x1 = Math.round(x + wide / 2.0F);
        int y0 = Math.round(y);
        int y1 = Math.round(y + deep);
        for (int at = x0; at < x1; at += 6) {
            graphics.fill(at, y0, Math.min(x1, at + 3), y0 + 1, color);
            graphics.fill(at, y1, Math.min(x1, at + 3), y1 + 1, color);
        }
        for (int at = y0; at < y1; at += 6) {
            graphics.fill(x0, at, x0 + 1, Math.min(y1, at + 3), color);
            graphics.fill(x1, at, x1 + 1, Math.min(y1, at + 3), color);
        }
    }

    // ---- the gauge they're tested by ----

    static void gauge(GuiGraphics graphics, Font font, float x, float y, float radius, double psi) {
        Matrix4f pose = graphics.pose().last().pose();
        FuelBenchScreen.disc(graphics, pose, x, y, 0.0F, radius + 4.0F, 64, 0xFFB9C3CF);
        FuelBenchScreen.disc(graphics, pose, x, y, 0.0F, radius, 64, 0xFFF1EEE4);
        band(graphics, pose, x, y, radius, ProofTest.MARK - ProofTest.GOOD, ProofTest.MARK + ProofTest.GOOD, 0xFF6BCB84);
        band(graphics, pose, x, y, radius, ProofTest.MARK - ProofTest.FINE, ProofTest.MARK + ProofTest.FINE, 0xFF1F9A4A);
        band(graphics, pose, x, y, radius, ProofTest.POPS, ProofTest.TOP, 0xFFD8493D);
        for (int i = 0; i <= 22; i++) { // (a hundred at a time)
            float at = dial(i * 100.0);
            float wide = i % 5 == 0 ? 0.022F : 0.010F;
            FuelBenchScreen.quad(graphics, pose, x, y, radius * (i % 5 == 0 ? 0.72F : 0.80F), at - wide, at + wide, radius * 0.90F, at - wide, at + wide, 0xFF22262C);
            if (i % 5 == 0) {
                String number = Integer.toString(i * 100);
                graphics.drawString(font, number, Math.round(x + Mth.cos(at) * radius * 0.52F - font.width(number) / 2.0F), Math.round(y + Mth.sin(at) * radius * 0.55F - 4.0F), 0xFF22262C, false);
            }
        }
        graphics.drawString(font, "psi", Math.round(x) - font.width("psi") / 2, Math.round(y + radius * 0.42F), 0xFF6A6F77, false);
        float at = dial(Math.min(ProofTest.TOP * 1.02, psi));
        FuelBenchScreen.quad(graphics, pose, x, y, 0.0F, at - 0.4F, at + 0.4F, radius * 0.86F, at - 0.018F, at + 0.018F, 0xFFC4372B);
        FuelBenchScreen.disc(graphics, pose, x, y, 0.0F, 5.0F, 24, 0xFF22262C);
    }

    private static void band(GuiGraphics graphics, Matrix4f pose, float x, float y, float radius, double from, double to, int color) {
        int pieces = 12;
        for (int i = 0; i < pieces; i++) {
            float a = dial(from + (to - from) * i / pieces);
            float b = dial(from + (to - from) * (i + 1) / pieces);
            FuelBenchScreen.quad(graphics, pose, x, y, radius * 0.90F, a, b, radius * 0.99F, a, b, color);
        }
    }

    private static float dial(double psi) {
        return (float) Math.toRadians(135.0 + 270.0 * psi / ProofTest.TOP);
    }

    // ---- jets ----

    /** One of a pair from the end, with a hole in it as big as it says, and a ring that's blue for nitrous or red for fuel. */
    static void jet(GuiGraphics graphics, float x, float y, float radius, double size, boolean gas, boolean steel) {
        Matrix4f pose = graphics.pose().last().pose();
        FuelBenchScreen.disc(graphics, pose, x, y, 0.0F, radius + 2.0F, 6, gas ? 0xFF8E2A24 : 0xFF1F4F8F);
        FuelBenchScreen.disc(graphics, pose, x, y, 0.0F, radius, 40, gas ? RED : BLUE);
        FuelBenchScreen.disc(graphics, pose, x, y, 0.0F, radius * 0.82F, 40, steel ? 0xFF9AA5B1 : 0xFFB98932);
        FuelBenchScreen.disc(graphics, pose, x - radius * 0.07F, y - radius * 0.07F, 0.0F, radius * 0.66F, 40, steel ? 0xFFD6DDE5 : 0xFFE9C06A);
        FuelBenchScreen.disc(graphics, pose, x, y, 0.0F, (float) Math.max(0.8, radius * 0.60 * size / StageJets.MOST), 28, 0xFF14100A);
    }

    // ---- a controller ----

    /** What a controller lets go when: along the top, which of the engine's revs it sprays at; and under that, how it comes in after, one stage on top of another. */
    static void plan(GuiGraphics graphics, Font font, int x, int y, int wide, int high, ShotPlan plan, double[] horsepower, double redline) {
        int bar = y + 12;
        graphics.drawString(font, Component.translatable("gui.reikocars.nitrous_bench.revs"), x, y, 0xFF8D9AAA, false);
        graphics.fill(x, bar, x + wide, bar + 8, DIM);
        int from = x + wide * plan.from() / ShotPlan.REDLINE;
        int to = plan.to() > ShotPlan.REDLINE ? x + wide : x + wide * plan.to() / ShotPlan.REDLINE;
        graphics.fill(from, bar, to, bar + 8, BLUE);
        graphics.fill(from, bar, to, bar + 2, 0xFF9CCBFB);
        for (int i = 0; i <= 10; i++) {
            graphics.fill(x + (wide - 1) * i / 10, bar + 8, x + (wide - 1) * i / 10 + 1, bar + (i % 5 == 0 ? 12 : 10), 0xFF8D9AAA);
        }
        graphics.drawString(font, NitrousText.at(plan.from(), redline), x, bar + 14, FuelBenchScreen.INK, false);
        Component ends = plan.to() > ShotPlan.REDLINE ? Component.translatable("nitrous.reikocars.plan.always") : NitrousText.at(plan.to(), redline);
        graphics.drawString(font, ends, x + wide - font.width(ends), bar + 14, FuelBenchScreen.INK, false);
        // How many seconds there are across: enough to see the last of them all the way in.
        double last = 0.0;
        double all = 0.0;
        for (int i = 0; i < horsepower.length; i++) {
            if (horsepower[i] > 0.0) {
                last = Math.max(last, plan.waits(i) + plan.ramp() * ShotPlan.HALF);
                all += horsepower[i];
            }
        }
        double seconds = Math.max(3.0, Math.ceil(last / 20.0 + 0.8));
        int head = bar + 38;
        int foot = y + high - 12;
        graphics.drawString(font, Component.translatable("gui.reikocars.nitrous_bench.power"), x, head - 11, 0xFF8D9AAA, false);
        for (int i = 0; i <= seconds; i++) {
            int at = x + (int) Math.round((wide - 1) * i / seconds);
            graphics.fill(at, head, at + 1, foot, 0x30FFFFFF);
            String number = i + " s";
            if (i == (int) seconds || at + font.width(number) < x + wide - font.width(number) - 3) { // (the last one's moved over, and wants its room)
                graphics.drawString(font, number, Math.min(at, x + wide - font.width(number)), foot + 3, 0xFF8D9AAA, false);
            }
        }
        for (int column = 0; column < wide && all > 0.0; column++) {
            double ticks = column * seconds * 20.0 / wide;
            double at = 0.0;
            for (int i = 0; i < horsepower.length; i++) {
                double more = horsepower[i] * plan.opens(i, ticks);
                if (more <= 0.0) {
                    continue;
                }
                int low = foot - (int) Math.round((foot - head) * at / all);
                int top = foot - (int) Math.round((foot - head) * (at + more) / all);
                graphics.fill(x + column, top, x + column + 1, low, STAGE[i] & 0xB0FFFFFF);
                graphics.fill(x + column, top, x + column + 1, Math.min(low, top + 1), STAGE[i]);
                at += more;
            }
        }
        graphics.fill(x, foot, x + wide, foot + 1, 0xFF8D9AAA);
    }

    /** The sliders that set one: as many as {@code part} has a use for. */
    static java.util.List<AbstractWidget> sliders(int x, int y, int wide, boolean ramps, Supplier<ShotPlan> plan, java.util.function.Consumer<ShotPlan> set, java.util.function.DoubleSupplier redline) {
        java.util.List<AbstractWidget> out = new java.util.ArrayList<>();
        int half = (wide - 4) / 2;
        for (int which = 0; which < (ramps ? 6 : 4); which++) {
            int number = which;
            int least = which == 1 ? 1 : 0;
            int most = switch (which) {
                case 0 -> ShotPlan.REDLINE - 2;
                case 1 -> ShotPlan.REDLINE + 1;
                case 2, 3 -> ShotPlan.LATEST;
                case 4 -> ShotPlan.SLOWEST;
                default -> ShotPlan.STARTS.length - 1;
            };
            IntFunction<Component> says = at -> says(plan.get(), number, redline.getAsDouble());
            out.add(new FuelBenchScreen.Slider(x + which % 2 * (half + 4), y + which / 2 * 22, half, most - least + 1, () -> plan.get().get(number) - least, to -> set.accept(plan.get().with(number, to + least)), says));
        }
        return out;
    }

    private static Component says(ShotPlan plan, int which, double redline) {
        String key = "gui.reikocars.nitrous_bench.plan." + which;
        return switch (which) {
            case 0 -> Component.translatable(key, NitrousText.at(plan.from(), redline));
            case 1 -> plan.to() > ShotPlan.REDLINE ? Component.translatable(key + ".never") : Component.translatable(key, NitrousText.at(plan.to(), redline));
            case 2, 3 -> Component.translatable(key, seconds(plan.waits(which - 1)));
            case 4 -> plan.ramp() == 0 ? Component.translatable(key + ".at_once") : Component.translatable(key, seconds(plan.ramp() * ShotPlan.HALF));
            default -> Component.translatable(key, Math.round(ShotPlan.STARTS[plan.start()] * 100.0));
        };
    }

    private static String seconds(int ticks) {
        return ticks % 10 == 0 ? String.format(java.util.Locale.ROOT, "%.1f", ticks / 20.0) : String.format(java.util.Locale.ROOT, "%.2f", ticks / 20.0);
    }

    static int shade(int color, float by) {
        int r = Mth.clamp(Math.round((color >> 16 & 255) * by), 0, 255);
        int g = Mth.clamp(Math.round((color >> 8 & 255) * by), 0, 255);
        int b = Mth.clamp(Math.round((color & 255) * by), 0, 255);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static float sqr(float x) {
        return x * x;
    }
}
