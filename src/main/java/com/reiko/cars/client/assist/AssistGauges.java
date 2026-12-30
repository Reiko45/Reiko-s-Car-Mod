package com.reiko.cars.client.assist;

import com.reiko.cars.assist.CarAssists;
import com.reiko.cars.assist.Cruise;
import com.reiko.cars.assist.LaneKeeper;
import com.reiko.cars.assist.ParkAssist;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.client.custom.DriverControls;
import com.reiko.cars.custom.CustomCar;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * What the dashboard adds for a custom car that helps with its driving, for whoever's at the wheel: the speed cruise control's set to, how far it
 * keeps back and whether it sees anybody; the lane, green while it's being kept to; and a P while there's any parking being done.
 */
public final class AssistGauges {
    private static final int ROW = 11;
    static final int ON = 0xFF6EE7A0;
    static final int READY = 0xFF8F9BA8;
    static final int OFF = 0xFF4A525C;
    static final int WARNS = 0xFFFFA726;
    static final int BUSY = 0xFF4FC3F7;
    private static final int BRAKE = 0xFFFF5252;
    private static final String[] DIAL = {"..###..", ".#...#.", "#....##", "#...#.#", "#..#..#"};
    private static final String[] CAR = {".####.", "######", "######", "#....#"};
    private static final String[] P = {"####.", "#..##", "#..##", "####.", "#....", "#...."};

    private AssistGauges() {
    }

    private static boolean isShown(@Nullable CustomCar car) {
        return car != null && car == DriverControls.driving(Minecraft.getInstance())
                && (car.assists().cruise().kind() > 0 || car.assists().lanes().kind() > 0 || car.assists().park().kind() > 0);
    }

    /** How much taller the dashboard is with these on it. */
    public static int height(@Nullable CustomCar car) {
        return isShown(car) ? ROW : 0;
    }

    public static void draw(GuiGraphics graphics, Font font, CustomCar car, int x, int y, int width, boolean flash) {
        if (!isShown(car)) {
            return;
        }
        CarAssists assists = car.assists();
        long now = car.level().getGameTime();
        Cruise cruise = assists.cruise();
        if (cruise.kind() > 0) {
            boolean brake = now - AssistKeys.braked < 40L;
            if (brake && flash) {
                graphics.fill(x - 2, y - 3, x + 53, y + 7, 0x90B71C1C);
            }
            int color = brake ? BRAKE : cruise.isHolding() ? ON : cruise.setTo() > 0.0 ? READY : OFF;
            glyph(graphics, DIAL, x, y - 1, color);
            String set = cruise.setTo() > 0.0 ? Long.toString(Math.round(cruise.setTo() * CarsClientConfig.speedUnit().perBlockPerTick)) : "--";
            graphics.drawString(font, set, x + 10, y - 2, color, false);
            if (cruise.kind() >= Cruise.RADAR) {
                boolean sees = cruise.lead() != null;
                for (int i = 0; i < 3; i++) {
                    graphics.fill(x + 31 + i * 4, y + 3 - i, x + 34 + i * 4, y + 4, i <= cruise.gap() ? color : OFF);
                }
                glyph(graphics, CAR, x + 45, y, sees ? brake ? BRAKE : 0xFFFFFFFF : OFF);
            }
        }
        LaneKeeper lanes = assists.lanes();
        if (lanes.kind() > 0) {
            int color = switch (lanes.doing()) {
                case OFF -> OFF;
                case LOOKING -> READY;
                case WATCHING -> 0xFFE8EDF2;
                case STEERING -> ON;
                case CHANGING -> flash ? BUSY : ON;
            };
            lane(graphics, x + 58, y - 2, now - AssistKeys.crossedLeft < 30L ? flash ? WARNS : OFF : color, now - AssistKeys.crossedRight < 30L ? flash ? WARNS : OFF : color);
        }
        ParkAssist park = assists.park();
        if (park.kind() > 0) {
            int color = switch (park.doing()) {
                case OFF -> OFF;
                case LOOKING -> park.chosen() != null ? BUSY : flash ? BUSY : READY;
                case THINKING -> flash ? ON : OFF;
                case PARKING -> park.isWaiting() ? WARNS : ON;
            };
            graphics.renderOutline(x + width - 11, y - 3, 11, 10, color);
            glyph(graphics, P, x + width - 8, y - 1, color);
        }
    }

    /** A lane going off into the distance, with a car in it. */
    private static void lane(GuiGraphics graphics, int x, int y, int left, int right) {
        for (int row = 0; row < 8; row++) {
            int out = row / 2;
            graphics.fill(x + 4 - out, y + row, x + 5 - out, y + row + 1, left);
            graphics.fill(x + 11 + out, y + row, x + 12 + out, y + row + 1, right);
        }
        graphics.fill(x + 6, y + 4, x + 10, y + 7, 0xFFB8C2CC);
        graphics.fill(x + 7, y + 3, x + 9, y + 4, 0xFFB8C2CC);
    }

    /** What the keys do just now, one line at a time. */
    public static void hints(CustomCar car, BiConsumer<Component, Integer> add) {
        CarAssists assists = car.assists();
        ParkAssist park = assists.park();
        Cruise cruise = assists.cruise();
        double speed = Math.abs(car.speedNow());
        switch (park.doing()) {
            case LOOKING -> {
                boolean found = park.chosen() != null;
                add.accept(Component.translatable("hud.reikocars.assist." + (found ? "park_here" : "park_looking"), AssistKeys.PARK.getTranslatedKeyMessage()), found ? BUSY : 0xFFE0E0E0);
                return;
            }
            case THINKING, PARKING -> {
                add.accept(Component.translatable("hud.reikocars.assist." + (park.isWaiting() ? "park_waiting" : "parking"), AssistKeys.PARK.getTranslatedKeyMessage()), park.isWaiting() ? WARNS : ON);
                return;
            }
            default -> {
            }
        }
        if (cruise.kind() > 0 && !cruise.isHolding() && speed >= Cruise.SLOWEST) {
            add.accept(cruise.setTo() > 0.0 ? Component.translatable("hud.reikocars.assist.resume", AssistKeys.CRUISE.getTranslatedKeyMessage(), AssistKeys.speed(cruise.setTo()))
                    : Component.translatable("hud.reikocars.assist.cruise", AssistKeys.CRUISE.getTranslatedKeyMessage()), 0xC0FFFFFF);
        }
        if (speed < 0.02 && park.kind() > 0) {
            add.accept(Component.translatable("hud.reikocars.assist.park", AssistKeys.PARK.getTranslatedKeyMessage()), 0xC0FFFFFF);
        }
    }

    private static void glyph(GuiGraphics graphics, String[] glyph, int x, int y, int color) {
        for (int row = 0; row < glyph.length; row++) {
            for (int col = 0; col < glyph[row].length(); col++) {
                if (glyph[row].charAt(col) == '#') {
                    graphics.fill(x + col, y + row, x + col + 1, y + row + 1, color);
                }
            }
        }
    }
}
