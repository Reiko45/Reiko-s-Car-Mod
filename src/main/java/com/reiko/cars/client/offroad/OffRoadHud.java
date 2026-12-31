package com.reiko.cars.client.offroad;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.offroad.Drivetrain;
import com.reiko.cars.offroad.Footing;
import com.reiko.cars.offroad.Lean;
import com.reiko.cars.offroad.TirePressure;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/**
 * The off-road panel, bottom left at the wheel, once any of it's in use: the car's axles from above, each wheel green while it's got something
 * to hold on to and red while it hasn't, a locked differential lit up between them; what range it's in, the air in its tires, and how far
 * it's tipped, or sunk.
 */
public final class OffRoadHud implements LayeredDraw.Layer {
    private static final int WIDTH = 92;
    private static final int HEIGHT = 36;
    private static final int MARGIN = 3;
    /** Wheels are this big, from above. */
    private static final int WHEEL_WIDE = 5;
    private static final int WHEEL_LONG = 9;
    private static final int LOCKED = 0xFFFFB300;
    private static final int METAL = 0xFF8A9099;
    /** Each wheel as it's drawn, catching up with what it is, so it doesn't flicker. */
    private static final float[] works = new float[4];

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        CarEntity car = OffRoadKeys.driving(minecraft);
        if (car == null || minecraft.options.hideGui || !CarsClientConfig.showHud() || !CarsClientConfig.showOffRoadPanel() || !isWanted(car)) {
            return;
        }
        // (There's room beside the hotbar, under the chat; on a small screen, it goes up in the corner.)
        boolean fits = graphics.guiWidth() / 2 - 91 - 29 >= WIDTH + MARGIN;
        int x = MARGIN;
        int y = fits ? graphics.guiHeight() - HEIGHT - MARGIN : MARGIN;
        graphics.fill(x, y, x + WIDTH, y + HEIGHT, 0xA0101010);
        graphics.renderOutline(x, y, WIDTH, HEIGHT, 0x60FFFFFF);
        axles(graphics, car, x + 5, y + 4);
        readings(graphics, minecraft.font, car, x + 40, y + 4, deltaTracker.getGameTimeDeltaPartialTick(false));
    }

    /** Whether it's there now, for what else goes in that corner. */
    public static boolean isShown() {
        CarEntity car = OffRoadKeys.driving(Minecraft.getInstance());
        return car != null && CarsClientConfig.showOffRoadPanel() && isWanted(car);
    }

    private static boolean isWanted(CarEntity car) {
        Footing footing = car.footing();
        Drivetrain drive = car.drivetrain();
        return !car.floats() && (depth(car) > 0.3F || footing.isLow() || drive.front().canLock() && footing.locked(true) > 0.0 || drive.rear().canLock() && footing.locked(false) > 0.0
                || footing.sunk() > 0.03 || TirePressure.has(car) && Math.abs(car.tirePressure() - 1.0F) > 0.02F);
    }

    /** Its axles, from above, with its front at the top. */
    private static void axles(GuiGraphics graphics, CarEntity car, int x, int y) {
        Footing footing = car.footing();
        Drivetrain drive = car.drivetrain();
        boolean bike = car.carType().isBike();
        int middle = x + 14;
        int[] rows = {y + 4, y + 23};
        graphics.fill(middle, rows[0], middle + 1, rows[1], METAL);
        for (int axle = 0; axle < 2; axle++) {
            boolean front = axle == 0;
            Drivetrain.Diff diff = front ? drive.front() : drive.rear();
            int row = rows[axle];
            if (!bike) {
                graphics.fill(x + 3, row, x + 26, row + 1, METAL);
            }
            if (diff.isDriven() && !bike) {
                double locked = footing.locked(front);
                int color = locked >= 1.0 ? LOCKED : locked > 0.0 ? 0xFFB39345 : 0xFF565B63;
                graphics.fill(middle - 3, row - 3, middle + 4, row + 4, 0xFF1C1E22);
                graphics.fill(middle - 2, row - 2, middle + 3, row + 3, color);
            }
            for (int side = 0; side < (bike ? 1 : 2); side++) {
                int wheel = axle * 2 + side;
                works[wheel] += (footing.works(wheel) - works[wheel]) * 0.15F;
                int left = bike ? middle - 2 : side == 0 ? x : x + 29 - WHEEL_WIDE;
                int color = !diff.isDriven() ? 0xFF5E636B : works[wheel] < 0.5F ? FastColor.ARGB32.lerp(works[wheel] * 2.0F, 0xFFE53935, 0xFFFDD835)
                        : FastColor.ARGB32.lerp(works[wheel] * 2.0F - 1.0F, 0xFFFDD835, 0xFF43A047);
                graphics.fill(left, row - 4, left + WHEEL_WIDE, row + WHEEL_LONG - 4, 0xFF16181B);
                graphics.fill(left + 1, row - 3, left + WHEEL_WIDE - 1, row + WHEEL_LONG - 5, color);
            }
        }
    }

    private static void readings(GuiGraphics graphics, Font font, CarEntity car, int x, int y, float partialTick) {
        Footing footing = car.footing();
        Drivetrain drive = car.drivetrain();
        String range = (drive.front().isDriven() && drive.rear().isDriven() ? "4" : "2") + (footing.isLow() ? "L" : "H");
        graphics.drawString(font, range, x, y, footing.isLow() ? LOCKED : 0xFFE0E0E0, true);
        if (TirePressure.has(car)) {
            Component air = TirePressure.describe(car);
            graphics.drawString(font, air, x + WIDTH - 45 - font.width(air), y, 0xFFFFFFFF, true);
        }
        Lean lean = car.groundLean();
        int nose = Math.round(lean.nose(partialTick));
        int side = Math.round(-lean.side(partialTick));
        graphics.drawString(font, "\u2195" + Math.abs(nose) + "\u00B0", x, y + 10, slope(nose), false);
        String across = "\u2194" + Math.abs(side) + "\u00B0";
        graphics.drawString(font, across, x + WIDTH - 45 - font.width(across), y + 10, slope(side), false);
        // How far down it is.
        float sunk = (float) Mth.clamp(footing.sunk() / 0.45, 0.0, 1.0);
        int barY = y + 22;
        int length = WIDTH - 45;
        if (depth(car) > 0.1F) {
            river(graphics, font, (com.reiko.cars.custom.CustomCar) car, x, barY, length);
            return;
        }
        graphics.fill(x, barY, x + length, barY + 5, 0xFF2A2A2A);
        if (sunk > 0.0F) {
            graphics.fill(x, barY, x + Math.max(1, Math.round(length * sunk)), barY + 5, footing.isStuck() ? (car.tickCount / 5) % 2 == 0 ? 0xFFFF5252 : 0xFF8A4A2C : 0xFF9A6A3C);
        }
        for (int quarter = 1; quarter < 4; quarter++) {
            graphics.fill(x + length * quarter / 4, barY, x + length * quarter / 4 + 1, barY + 5, 0x80000000);
        }
    }

    /** How deep the water it's in is, if it has an engine that minds. */
    private static float depth(CarEntity car) {
        return car instanceof com.reiko.cars.custom.CustomCar custom && custom.isInWater() && custom.trip().mindsWater() ? custom.trip().depth() : 0.0F;
    }

    /** How far up it the water's come, out of how far it can: to its hood, or to the top of its snorkel. */
    private static void river(GuiGraphics graphics, Font font, com.reiko.cars.custom.CustomCar car, int x, int y, int length) {
        float deep = car.trip().depth();
        float breathes = car.trip().breathesAt();
        float share = Mth.clamp(deep / breathes, 0.0F, 1.0F);
        boolean blink = (car.tickCount / 5) % 2 == 0;
        int color = car.trip().isFlooded() || share >= 1.0F ? blink ? 0xFFFF5252 : 0xFF7A2A2A : share > 0.85F ? 0xFFFDD835 : 0xFF3F8FE0;
        graphics.fill(x, y, x + length, y + 5, 0xFF2A2A2A);
        graphics.fill(x, y, x + Math.max(1, Math.round(length * share)), y + 5, color);
        if (car.trip().hasSnorkel()) { // (where it'd have been all over without one)
            int hood = Math.round(length * Mth.clamp(car.trip().breathesAt(false) / breathes, 0.0F, 1.0F));
            graphics.fill(x + hood, y, x + hood + 1, y + 5, 0xFFE0E0E0);
        }
    }

    private static int slope(int degrees) {
        int steep = Math.abs(degrees);
        return steep > 28 ? 0xFFFF7A1A : steep > 18 ? 0xFFFDD835 : 0xFFB0B0B0;
    }
}
