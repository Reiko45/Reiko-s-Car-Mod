package com.reiko.cars.client.tune;

import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.tune.EngineTune;
import com.reiko.cars.tune.Managed;
import com.reiko.cars.tune.Table;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** What the engine's doing this moment; and under that, the last thing the computer wrote down before each engine it's seen go. */
final class LogPage extends TuningScreen.Page {
    private static final int GAUGE = (TuningScreen.PAGE_WIDTH - 16) / 5;

    @Override
    void draw(GuiGraphics graphics, int x, int y, double mouseX, double mouseY, float partialTick) {
        Font font = screen.font();
        EnginePower engine = screen.car.stats().engine;
        Managed managed = engine.managed;
        boolean running = screen.isRunning() && managed != null && engine.safeRevs > 0.0;
        double rpm = screen.liveRpm();
        double load = screen.liveLoad();
        double revs = running ? engine.mapAt(rpm) : 0.0;
        double pedal = screen.car.revs().pedal();
        double early = running ? load >= Table.FULL ? engine.earlyAt(rpm) : managed.spark(revs, load) : 0.0;
        double knock = pedal > 0.9 ? engine.knockAt(rpm) : 0.0;
        boolean hears = screen.part().stat("hears") > 0.0F;
        gauge(graphics, x, y, 0, "rpm", running ? PartText.rpm(rpm) : "-", TuningScreen.INK);
        gauge(graphics, x, y, 1, "boost", !running || engine.boost <= 0.0 ? "-" : String.format(Locale.ROOT, "%.1f", EnginePower.psi(screen.car.build()) * engine.boostAt(rpm) * Math.max(0.0, pedal * 2.0 - 1.0)), TuningScreen.INK);
        gauge(graphics, x, y, 2, "mixture", running ? String.format(Locale.ROOT, "%.1f", managed.mixture(load, managed.fuel(revs, load))) : "-", TuningScreen.INK);
        gauge(graphics, x, y, 3, "spark", running ? Math.round(managed.degrees(revs, load, early)) + "\u00B0" : "-", TuningScreen.INK);
        gauge(graphics, x, y, 4, "knock", !hears ? "?" : !running ? "-" : Math.round(knock * 100.0) + "%", knock > 1.0 && running ? TuningScreen.RED : knock > 0.9 && running ? TuningScreen.AMBER : TuningScreen.INK);
        int at = y + 40;
        graphics.drawString(font, Component.translatable("tune.reikocars.log.title"), x, at, TuningScreen.MUTED, false);
        graphics.fill(x, at + 10, x + TuningScreen.PAGE_WIDTH, at + 11, TuningScreen.LINE);
        at += 15;
        if (screen.inCar().failures().isEmpty()) {
            screen.wrap(graphics, Component.translatable("tune.reikocars.log.none"), x, at, TuningScreen.PAGE_WIDTH, 0xFF66738A);
            return;
        }
        for (EngineTune.Failure failure : screen.inCar().failures()) {
            Component part = failure.part().isEmpty() ? Component.translatable("tune.reikocars.log.engine") : Component.translatable("part_slot.reikocars." + failure.part());
            graphics.drawString(font, Component.translatable("tune.reikocars.log.went", part, PartText.rpm(failure.rpm())), x, at, TuningScreen.RED, false);
            graphics.drawString(font, Component.translatable("tune.reikocars.log.at", String.format(Locale.ROOT, "%.1f", failure.psi()), String.format(Locale.ROOT, "%.1f", failure.mixture()), failure.degrees(),
                    Math.round(failure.knock() * 100.0F)), x + 8, at + 10, TuningScreen.INK, false);
            Component why = Component.translatable("custom.reikocars.blew." + failure.cause());
            graphics.drawString(font, font.plainSubstrByWidth(why.getString(), TuningScreen.PAGE_WIDTH - font.width(Component.translatable("tune.reikocars.log.went", part, PartText.rpm(failure.rpm()))) - 8),
                    x + font.width(Component.translatable("tune.reikocars.log.went", part, PartText.rpm(failure.rpm()))) + 6, at, TuningScreen.MUTED, false);
            at += 24;
        }
    }

    private void gauge(GuiGraphics graphics, int x, int y, int column, String name, String value, int color) {
        int left = x + column * (GAUGE + 4);
        graphics.fill(left, y, left + GAUGE, y + 32, TuningScreen.PANEL);
        graphics.drawString(screen.font(), Component.translatable("tune.reikocars.live." + name), left + 4, y + 4, TuningScreen.MUTED, false);
        graphics.pose().pushPose();
        graphics.pose().translate(left + 4, y + 15, 0);
        graphics.pose().scale(1.5F, 1.5F, 1.0F);
        graphics.drawString(screen.font(), value, 0, 0, color, false);
        graphics.pose().popPose();
    }
}
