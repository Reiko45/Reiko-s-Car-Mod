package com.reiko.cars.client.tune;

import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.Gearbox;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.gears.Teeth;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** Its gears: how fast the engine turns at every speed, in each of them. Where one runs out and the next takes over shows how far the revs drop, and what there's a hole between. */
final class GearsPage extends TuningScreen.Page {
    private static final int X0 = 24;
    private static final int Y0 = 6;
    private static final int X1 = 218;
    private static final int Y1 = 132;
    private static final int LIST_X = 228;

    private int hovered;

    /** How fast each gear goes at the redline, in blocks a tick; 0 for one that's missing. */
    private static double[] tops(BuildStats stats) {
        Gearbox box = new Gearbox();
        box.fit(stats.box);
        double[] out = new double[Math.max(0, stats.box.gears())];
        for (int i = 0; i < out.length; i++) {
            out[i] = box.has(Gearbox.FIRST + i) ? box.speedIn(Gearbox.FIRST + i, stats.gearSpeed) : 0.0;
        }
        return out;
    }

    @Override
    void draw(GuiGraphics graphics, int x, int y, double mouseX, double mouseY, float partialTick) {
        Font font = screen.font();
        BuildStats stats = screen.car.stats();
        double[] tops = tops(stats);
        double most = stats.topSpeed;
        for (double top : tops) {
            most = Math.max(most, top);
        }
        if (tops.length < 2 || most <= 0.0) {
            screen.wrap(graphics, Component.translatable("tune.reikocars.gears.none"), x + 40, y + 60, TuningScreen.PAGE_WIDTH - 80, TuningScreen.MUTED);
            return;
        }
        most *= 1.04;
        double redline = stats.engine.redline;
        CarsClientConfig.SpeedUnit unit = CarsClientConfig.speedUnit();
        double scale = CarsConfig.get(CarsConfig.SPEED) * unit.perBlockPerTick;
        // Its axes: speed along the bottom, revs up the side.
        double byRevs = redline > 7000.0 ? 2000.0 : 1000.0;
        for (double revs = 0.0; revs <= redline; revs += byRevs) {
            int at = y + Y1 - (int) Math.round((Y1 - Y0) * revs / redline);
            graphics.fill(x + X0, at, x + X1, at + 1, revs == 0.0 ? 0xFF4A515C : 0xFF222B36);
            String label = Integer.toString((int) (revs / 1000.0));
            graphics.drawString(font, label, x + X0 - 4 - font.width(label), at - 4, TuningScreen.MUTED, false);
        }
        double bySpeed = most * scale > 160.0 ? 40.0 : most * scale > 70.0 ? 20.0 : 10.0;
        for (double speed = 0.0; speed <= most * scale; speed += bySpeed) {
            int at = x + X0 + (int) Math.round((X1 - X0) * speed / (most * scale));
            graphics.fill(at, y + Y1, at + 1, y + Y1 + 3, 0xFF4A515C);
            String label = Integer.toString((int) speed);
            graphics.drawString(font, label, at - font.width(label) / 2, y + Y1 + 5, TuningScreen.MUTED, false);
        }
        graphics.drawString(font, Component.translatable("tune.reikocars.gears.axes", Component.translatable(unit.translationKey)), x + X0, y + Y1 + 15, 0xFF66738A, false);
        // The gears, one after another: bright where it's the one to be in.
        double before = 0.0;
        for (int i = 0; i < tops.length; i++) {
            if (tops[i] <= 0.0) {
                continue;
            }
            boolean on = hovered == i + 1;
            line(graphics, x, y, 0.0, tops[i], tops[i], most, on ? 0xFF35608F : 0xFF24364C, 1);
            line(graphics, x, y, Math.min(before, tops[i]), tops[i], tops[i], most, on ? 0xFF8EC1F7 : TuningScreen.BLUE, 2);
            before = Math.max(before, tops[i]);
        }
        int goes = x + X0 + (int) Math.round((X1 - X0) * stats.topSpeed / most);
        for (int at = y + Y0; at < y + Y1; at += 5) {
            graphics.fill(goes, at, goes + 1, at + 3, TuningScreen.ORANGE);
        }
        if (screen.isRunning() && screen.car.gearbox().byHand()) {
            int px = x + X0 + (int) ((X1 - X0) * Mth.clamp(Math.abs(screen.car.displaySpeed()) / CarsConfig.get(CarsConfig.SPEED) / most, 0.0, 1.0));
            int py = y + Y1 - (int) ((Y1 - Y0) * Mth.clamp(screen.liveRpm() / redline, 0.0, 1.0));
            graphics.fill(px - 3, py - 3, px + 4, py + 4, 0xFF08090B);
            graphics.fill(px - 2, py - 2, px + 3, py + 3, TuningScreen.GREEN);
        }
        // And in numbers.
        double[] ratios = stats.train.ratios();
        int step = Math.min(12, (TuningScreen.PAGE_HEIGHT - 26) / tops.length);
        hovered = 0;
        for (int i = 0; i < tops.length; i++) {
            int at = y + 2 + i * step;
            if (mouseX >= LIST_X - 4 && mouseX < TuningScreen.PAGE_WIDTH && mouseY >= at - y - 1 && mouseY < at - y - 1 + step) {
                hovered = i + 1;
                graphics.fill(x + LIST_X - 4, at - 1, x + TuningScreen.PAGE_WIDTH, at - 1 + step, 0xFF22303F);
            }
            graphics.drawString(font, Integer.toString(i + 1), x + LIST_X, at, TuningScreen.MUTED, false);
            if (tops[i] <= 0.0) {
                graphics.drawString(font, Component.translatable("tune.reikocars.gears.missing"), x + LIST_X + 16, at, TuningScreen.AMBER, false);
                continue;
            }
            if (ratios.length > 0) {
                graphics.drawString(font, Teeth.text(ratios[i]), x + LIST_X + 16, at, TuningScreen.INK, false);
            }
            Component speed = Component.literal(Math.round(tops[i] * scale) + " ").append(Component.translatable(unit.translationKey));
            graphics.drawString(font, speed, x + TuningScreen.PAGE_WIDTH - font.width(speed), at, TuningScreen.INK, false);
        }
        int at = y + TuningScreen.PAGE_HEIGHT - 22;
        graphics.drawString(font, Component.translatable("tune.reikocars.gears.axle", Teeth.text(stats.train.drive)), x + LIST_X, at, TuningScreen.MUTED, false);
        graphics.fill(x + LIST_X, at + 14, x + LIST_X + 6, at + 15, TuningScreen.ORANGE);
        graphics.drawString(font, Component.translatable("tune.reikocars.gears.goes"), x + LIST_X + 10, at + 11, TuningScreen.MUTED, false);
    }

    /** One gear's line, between two speeds: at {@code top} it's at the redline. */
    private static void line(GuiGraphics graphics, int x, int y, double from, double to, double top, double most, int color, int thick) {
        int start = x + X0 + (int) Math.round((X1 - X0) * from / most);
        int end = x + X0 + (int) Math.round((X1 - X0) * to / most);
        int last = -1;
        for (int at = start; at <= end; at++) {
            int up = y + Y1 - (int) Math.round((Y1 - Y0) * Math.min(1.0, (at - x - X0) * most / (X1 - X0) / top));
            graphics.fill(at, up, at + 1, (last < 0 ? up : Math.max(up, last - 1)) + thick, color);
            last = up;
        }
    }

    @Override
    List<Component> tip(double x, double y) {
        BuildStats stats = screen.car.stats();
        double[] tops = tops(stats);
        if (hovered < 2 || hovered > tops.length || tops[hovered - 1] <= 0.0) {
            return List.of();
        }
        for (int i = hovered - 2; i >= 0; i--) {
            if (tops[i] > 0.0) {
                return List.of(Component.translatable("tune.reikocars.gears.drops", i + 1, hovered, PartText.rpm(stats.engine.redline * Math.min(1.0, tops[i] / tops[hovered - 1]))));
            }
        }
        return List.of();
    }
}
