package com.reiko.cars.client.brakes;

import com.reiko.cars.brakes.CarBrakes;
import com.reiko.cars.brakes.Disc;
import com.reiko.cars.brakes.Stopping;
import com.reiko.cars.brakes.Warp;
import com.reiko.cars.client.custom.DriverControls;
import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.custom.CustomCar;
import java.util.function.BiConsumer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What the dashboard adds for a car with brakes that somebody's had a hand in: four little discs, the color they are, and how much the front does. And, when it's asked for,
 * a panel beside the view with how hot each is, where the balance is and where it ought to be on a road like this one.
 */
public final class BrakeGauges {
    private static final int ROW = 11;
    private static final int WIDTH = 138;
    private static final int TALL = 104;
    private static final int GRAY = 0xFFA8B0BA;
    private static final int PALE = 0xFFE8EDF2;
    private static final int GOOD = 0xFF6EE7A0;
    private static final int WARNS = 0xFFFFA726;
    private static final int BAD = 0xFFFF5252;
    /** What the balance's bar goes from and to, as the front's share. */
    private static final double LEAST = 0.3;
    private static final double MOST = 0.9;

    private BrakeGauges() {
    }

    private static boolean isShown(@Nullable CustomCar car) {
        return car != null && car == DriverControls.driving(Minecraft.getInstance()) && BrakeClient.minds(car);
    }

    /** How much taller the dashboard is with these on it. */
    public static int height(@Nullable CustomCar car) {
        return isShown(car) ? ROW : 0;
    }

    /** What color a disc is: steel, till it's hot enough to glow. */
    private static int color(float heat) {
        if (heat > Disc.GLOWS) {
            return FastColor.ARGB32.lerp(Math.min(1.0F, Disc.glow(heat) * 3.0F), 0xFF8A6A60, 0xFF000000 | Disc.color(Math.max(620.0F, heat)));
        }
        return FastColor.ARGB32.lerp(Mth.clamp(heat / Disc.GLOWS, 0.0F, 1.0F), 0xFF7F8B98, 0xFF8A6A60);
    }

    /** What to make of how hot it is: 0 fine, 1 its pads are fading, 2 it's warping. */
    private static int minds(Disc disc, float heat) {
        return disc.design() == null ? 0 : heat > disc.limit() ? 2 : heat > disc.design().fadesFrom() ? 1 : 0;
    }

    public static void draw(GuiGraphics graphics, Font font, CustomCar car, int x, int y, int width, boolean flash) {
        if (!isShown(car)) {
            return;
        }
        CarBrakes brakes = car.brakes();
        Stopping stopping = brakes.stopping();
        for (int i = 0; i < 4; i++) {
            if (stopping.discs.get(i) == Disc.NONE) {
                continue;
            }
            int left = x + (i % 2) * 7 + (i / 2) * 18;
            int bad = minds(stopping.discs.get(i), brakes.heat(i));
            graphics.fill(left, y - 1, left + 6, y + 5, bad > 0 && flash ? bad > 1 ? BAD : WARNS : color(brakes.heat(i)));
            graphics.fill(left + 2, y + 1, left + 4, y + 3, 0xFF15181C);
        }
        int locked = brakes.locked();
        int front = (int) Math.round(front(car) * 100.0);
        Component share = Component.translatable(locked != 0 ? locked > 0 ? "hud.reikocars.brakes.front_locked" : "hud.reikocars.brakes.back_locked" : "hud.reikocars.brakes.share", front, 100 - front);
        graphics.drawString(font, share, x + width - font.width(share), y - 2, locked != 0 ? flash ? BAD : WARNS : PALE, false);
    }

    /** The front's share as it's set, with what's been turned and not heard back about. */
    private static double front(CustomCar car) {
        Stopping stopping = car.brakes().stopping();
        return car.brakes().control() == null ? stopping.front : Mth.clamp(stopping.plainFront + BrakeClient.setting(car) * Stopping.STEP, 0.1, 0.95);
    }

    /** The key's hint over the dashboard. */
    public static void hints(CustomCar car, BiConsumer<Component, Integer> add) {
        if (!isShown(car)) {
            return;
        }
        CarBrakes brakes = car.brakes();
        int bad = 0;
        for (int i = 0; i < 4; i++) {
            bad = Math.max(bad, minds(brakes.stopping().discs.get(i), brakes.heat(i)));
        }
        if (bad > 0) {
            add.accept(Component.translatable(bad > 1 ? "hud.reikocars.brakes.warping" : "hud.reikocars.brakes.fading"), bad > 1 ? BAD : WARNS);
        } else if (!BrakeClient.isShown() && Math.abs(car.speedNow()) < 0.02) {
            add.accept(Component.translatable("hud.reikocars.brakes.key", BrakeClient.KEY.getTranslatedKeyMessage()), 0xC0FFFFFF);
        }
    }

    // ---- the panel ----

    public static void panel(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        CustomCar car = DriverControls.driving(minecraft);
        if (minecraft.options.hideGui || !isShown(car) || !BrakeClient.isShown()) {
            return;
        }
        Font font = minecraft.font;
        CarBrakes brakes = car.brakes();
        Stopping stopping = brakes.stopping();
        boolean flash = (minecraft.player.tickCount / 5) % 2 == 0;
        int x = 6;
        int y = graphics.guiHeight() / 2 - TALL / 2 - 10;
        graphics.fill(x, y, x + WIDTH, y + TALL, 0xB0101216);
        graphics.renderOutline(x, y, WIDTH, TALL, 0x60FFFFFF);
        graphics.drawString(font, Component.translatable("hud.reikocars.brakes.title"), x + 6, y + 5, PALE, false);
        // The car from above, its nose at the top, with a disc at each corner and how hot that is beside it.
        int cx = x + WIDTH / 2;
        int top = y + 20;
        graphics.fill(cx - 9, top + 2, cx + 9, top + 36, 0xFF39424D);
        graphics.fill(cx - 7, top, cx + 7, top + 2, 0xFF39424D);
        graphics.fill(cx - 7, top + 10, cx + 7, top + 15, 0xFF6C7986);
        graphics.fill(cx - 6, top + 27, cx + 6, top + 30, 0xFF6C7986);
        graphics.drawManaged(() -> {
            for (int i = 0; i < 4; i++) {
                if (stopping.discs.get(i) != Disc.NONE) {
                    float dx = cx + (i % 2 == 0 ? -16.0F : 16.0F);
                    float dy = top + (i < 2 ? 7.0F : 30.0F);
                    float glow = brakes.glow(i);
                    if (glow > 0.0F) {
                        Ink.disc(graphics, dx, dy, 8.0F + 2.0F * glow, Math.round(110.0F * glow) << 24 | Disc.color(brakes.heat(i)));
                    }
                    Ink.disc(graphics, dx, dy, 6.0F, color(brakes.heat(i)));
                    Ink.disc(graphics, dx, dy, 2.4F, 0xFF15181C);
                }
            }
        });
        for (int i = 0; i < 4; i++) {
            Disc disc = stopping.discs.get(i);
            if (disc == Disc.NONE) {
                continue;
            }
            int bad = minds(disc, brakes.heat(i));
            Component heat = BrakeClient.degrees(brakes.heat(i));
            int row = top + (i < 2 ? 3 : 26);
            int left = i % 2 == 0 ? cx - 26 - font.width(heat) : cx + 26;
            graphics.drawString(font, heat, left, row, bad > 0 ? bad > 1 ? flash ? BAD : WARNS : WARNS : GRAY, false);
            if (disc.warp() > 0) {
                Component warp = Component.translatable("hud.reikocars.brakes.warp", String.format(java.util.Locale.ROOT, "%.2f", Warp.runout(disc.warp()) / 100.0F));
                graphics.pose().pushPose();
                graphics.pose().translate(i % 2 == 0 ? cx - 26 : cx + 26, row + 9, 0.0F);
                graphics.pose().scale(0.5F, 0.5F, 1.0F);
                graphics.drawString(font, warp, i % 2 == 0 ? -font.width(warp) : 0, 0, WARNS, false);
                graphics.pose().popPose();
            }
        }
        balance(graphics, font, car, x + 6, y + 64, WIDTH - 12);
    }

    /** Who does how much: a mark on a bar, and a green stretch where it'd be best. */
    private static void balance(GuiGraphics graphics, Font font, CustomCar car, int x, int y, int width) {
        Stopping stopping = car.brakes().stopping();
        double grip = car.brakes().road();
        double set = front(car);
        double best = stopping.wants(grip);
        graphics.fill(x - 1, y - 1, x + width + 1, y + 7, 0xFF0B0C0E);
        graphics.fill(x, y, x + width, y + 6, 0xFF39424D);
        graphics.fill(x + at(best - 0.045, width), y, x + at(best + 0.045, width), y + 6, 0xFF2F7D4C);
        graphics.fill(x + at(best - 0.015, width), y, x + at(best + 0.015, width), y + 6, 0xFF4FBF77);
        // (Where it really is, with some of them hotter than others.)
        double now = stopping.front(new float[] {car.brakes().heat(0), car.brakes().heat(1), car.brakes().heat(2), car.brakes().heat(3)}, car.brakes().isWet()) + set - stopping.front;
        int ghost = x + at(now, width);
        graphics.fill(ghost, y, ghost + 1, y + 6, 0xFFFFC83D);
        int mark = x + at(set, width);
        graphics.fill(mark - 1, y - 2, mark + 1, y + 8, 0xFFFFFFFF);
        Component share = Component.translatable("hud.reikocars.brakes.balance", Math.round(set * 100.0), Math.round((1.0 - set) * 100.0));
        graphics.drawString(font, share, x + (width - font.width(share)) / 2, y + 10, PALE, false);
        String says = BrakeClient.says(stopping, set, grip);
        boolean knows = car.brakes().control() != null;
        Component line = BrakeClient.isHeld() ? Component.translatable(knows ? car.brakes().canSet(car.displaySpeed()) ? "hud.reikocars.brakes.scroll" : "brakes.reikocars.stop_first" : "brakes.reikocars.no_control")
                : Component.translatable("hud.reikocars.brakes." + says);
        int color = BrakeClient.isHeld() ? 0xFF81D4FA : says.endsWith("locks") ? WARNS : says.equals("balanced") ? GOOD : GRAY;
        int row = y + 20;
        for (FormattedCharSequence part : font.split(line, width)) {
            graphics.drawString(font, part, x, row, color, false);
            row += 9;
        }
    }

    private static int at(double front, int width) {
        return (int) Math.round(Mth.clamp((front - LEAST) / (MOST - LEAST), 0.0, 1.0) * (width - 1));
    }
}
