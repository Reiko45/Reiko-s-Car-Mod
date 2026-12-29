package com.reiko.cars.client.electric;

import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.electric.ElectricDrive;
import com.reiko.cars.electric.HybridStats;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What the dashboard adds for a custom car with electric motors in it: a needle that goes one way for what they're giving and the other
 * for what they're getting back, beside how far it'll go or how its driver's set it; and how full the little pack of a hybrid is, or a
 * range extender's tank.
 */
public final class DriveGauges {
    /** What each row adds to the dashboard. */
    private static final int ROW = 9;
    private static final String[] BOLT = {"..##.", ".##..", "####.", "..##.", ".##..", ".#..."};
    private static final String[] PACK = {".#.#.", "#####", "#.#.#", "#.#.#", "#####"};
    private static final String[] CAN = {"###..", "#.##.", "#####", "#####", "#####"};
    /** Where nothing's going either way, along the bar. */
    private static final float ZERO = 0.32F;
    public static final int GIVING = 0xFF29B6F6;
    public static final int GETTING = 0xFF66BB6A;
    private static final int GASOLINE = 0xFFFFA726;

    private DriveGauges() {
    }

    /** How much taller the dashboard is with these on it. */
    public static int height(@Nullable CustomCar car) {
        return car == null ? 0 : (car.electricDrive().isElectrified() ? ROW : 0) + (car.electricDrive().stats() != null ? ROW : 0);
    }

    public static void draw(GuiGraphics graphics, Font font, CustomCar car, int x, int y, int width, boolean flash) {
        ElectricDrive drive = car.electricDrive();
        if (drive.isElectrified()) {
            Component beside = drive.modes().isEmpty() ? Component.literal(far(range(car))) : Component.translatable("hud.reikocars.drive." + drive.mode().name().toLowerCase(Locale.ROOT));
            int most = width - 9 - font.width(beside);
            boolean running = car.isEngineRunning();
            glyph(graphics, BOLT, x, y - 1, drive.isOnMotors() || drive.isHelping() || car.isElectric() && running ? GIVING : 0xFF78848F);
            int left = x + 7;
            int zero = left + Math.round(most * ZERO);
            graphics.fill(left, y, left + most, y + 4, 0xFF2A2A2A);
            graphics.fill(left, y, zero, y + 4, 0xFF1E3322);
            float power = drive.power();
            if (power > 0.01F) {
                graphics.fill(zero, y, zero + Math.max(1, Math.round((most - (zero - left)) * power)), y + 4, power > 0.9F ? 0xFFE1F5FE : GIVING);
            } else if (power < -0.01F) {
                graphics.fill(zero + Math.min(-1, Math.round((zero - left) * power)), y, zero, y + 4, GETTING);
            }
            graphics.fill(zero, y - 1, zero + 1, y + 5, 0xFFCFD8DC);
            graphics.drawString(font, beside, x + width - font.width(beside), y - 2, drive.modes().isEmpty() ? 0xFFB3E5FC : color(drive.mode()), false);
            y += ROW;
        }
        HybridStats hybrid = drive.stats();
        if (hybrid != null) {
            float full = drive.reserveFraction();
            boolean gas = hybrid.isExtended();
            String percent = Math.round(full * 100.0F) + "%";
            int most = width - 9 - font.width(percent);
            boolean low = full < 0.1F;
            int color = low ? 0xFFE53935 : gas ? GASOLINE : GIVING;
            boolean busy = gas ? drive.isExtending() : drive.isFilling();
            glyph(graphics, gas ? CAN : PACK, x, y - 1, busy && flash ? 0xFFFFFFFF : color);
            int left = x + 7;
            graphics.fill(left, y, left + most, y + 4, 0xFF2A2A2A);
            if (full > 0.0F) {
                graphics.fill(left, y, left + Math.max(1, Mth.floor(most * full)), y + 4, color);
            }
            graphics.drawString(font, percent, x + width - font.width(percent), y - 2, gas ? 0xFFFFE0B2 : 0xFFB3E5FC, false);
        }
    }

    public static int color(ElectricDrive.Mode mode) {
        return switch (mode) {
            case AUTO -> 0xFFA5D6A7;
            case ELECTRIC -> 0xFF81D4FA;
            case SPORT -> 0xFFFF8A80;
            case CHARGE -> 0xFFFFE082;
        };
    }

    /** About how many blocks there are left in its pack. */
    private static double range(CustomCar car) {
        BuildStats stats = car.stats();
        double each = stats.fuelPerBlock * CarsConfig.get(CarsConfig.FUEL_USE);
        return each <= 0.0 ? 0.0 : car.fuel() / each;
    }

    /** "850" or "4.2k" blocks. */
    private static String far(double blocks) {
        return blocks < 1000.0 ? Integer.toString((int) (blocks / 10.0) * 10) : String.format(Locale.ROOT, "%.1fk", blocks / 1000.0);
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
