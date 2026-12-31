package com.reiko.cars.client.axles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.axles.SteerMode;
import com.reiko.cars.axles.Wheels;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;

/**
 * A little plan of the car, bottom left at the wheel, while its wheels do something other than what they do on the road: each of them turned as it is,
 * and one that's up off the ground hollow. It's there for a moment after that changes back, too.
 */
public final class AxleHud implements LayeredDraw.Layer {
    private static final int WIDTH = 58;
    private static final int HEIGHT = 74;
    private static final int MARGIN = 3;
    /** How long it stays, in ticks, once there's nothing to say. */
    private static final int STAYS = 50;
    private static final int[] COLORS = {0xFF9AA3AD, 0xFF4FC3F7, 0xFFFFB300, 0xFF81C784, 0xFFBA68C8};
    private static CustomCar last;
    private static int state;
    private static long since;

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        CustomCar car = AxleKeys.driving(minecraft);
        if (car == null || minecraft.options.hideGui || !CarsClientConfig.showHud()) {
            last = null;
            return;
        }
        SteerMode mode = car.steerMode();
        int now = mode.ordinal() | car.liftedAxles() << 3;
        long time = minecraft.level.getGameTime();
        if (car != last) {
            last = car;
            state = now;
            since = time - STAYS;
        } else if (state != now) {
            state = now;
            since = time;
        }
        Wheels wheels = car.wheels();
        if (wheels == null || now == 0 && time - since >= STAYS) {
            return;
        }
        boolean fits = graphics.guiWidth() / 2 - 91 - 29 >= WIDTH + MARGIN;
        int x = MARGIN;
        int y = fits ? graphics.guiHeight() - HEIGHT - MARGIN - (com.reiko.cars.client.offroad.OffRoadHud.isShown() ? 39 : 0) : MARGIN;
        graphics.fill(x, y, x + WIDTH, y + HEIGHT, 0xA0101010);
        graphics.renderOutline(x, y, WIDTH, HEIGHT, 0x60FFFFFF);
        Component name = mode.displayName();
        graphics.drawString(minecraft.font, name, x + (WIDTH - minecraft.font.width(name)) / 2, y + 4, COLORS[mode.ordinal()], true);
        plan(graphics, car, wheels, x + WIDTH / 2.0F, y + 44.0F, COLORS[mode.ordinal()], deltaTracker.getGameTimeDeltaPartialTick(false));
    }

    private static void plan(GuiGraphics graphics, CustomCar car, Wheels wheels, float x, float y, int color, float partialTick) {
        Layout layout = car.layout();
        FrameKind frame = layout.frame;
        float scale = Math.min(50.0F / (frame.tail - frame.nose), 26.0F / (2.0F * frame.track));
        float middle = (frame.tail + frame.nose) / 2.0F;
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0.0F);
        // Its body, and which end's the front.
        int half = Math.round(frame.width * scale * 0.62F);
        int nose = Math.round((frame.nose - middle) * scale);
        int tail = Math.round((frame.tail - middle) * scale);
        graphics.fill(-half, nose, half, tail, 0xFF24282D);
        graphics.renderOutline(-half, nose, 2 * half, tail - nose, 0xFF565B63);
        graphics.fill(-half + 1, nose + 1, half - 1, nose + 3, 0xFFD8DCE2);
        float front = car.steerAngle(partialTick);
        float back = car.rearSteerAngle(partialTick);
        for (int wheel = 0; wheel < (layout.hasExtraAxles() ? 8 : 4); wheel++) {
            if (wheel >= 4 && Float.isNaN(layout.extraAxle(wheel / 2 - 2))) {
                continue;
            }
            float[] hub = layout.hub(wheel);
            boolean up = wheel >= 4 && wheels.up(wheel / 2 - 2, partialTick) > 0.5F;
            pose.pushPose();
            pose.translate(hub[0] * scale * 1.12F, (hub[2] - middle) * scale, 0.0F);
            pose.mulPose(Axis.ZP.rotation(-wheels.turn(wheel, front, back, partialTick)));
            graphics.fill(-2, -5, 2, 5, 0xFF0B0C0E);
            graphics.fill(-1, -4, 1, 4, up ? 0xFF24282D : color);
            pose.popPose();
        }
        pose.popPose();
    }
}
