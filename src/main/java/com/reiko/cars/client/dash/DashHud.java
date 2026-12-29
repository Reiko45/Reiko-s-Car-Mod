package com.reiko.cars.client.dash;

import com.mojang.blaze3d.systems.RenderSystem;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** The dash screen on the left of the player's own while they can't see the car's, and who's calling. */
public final class DashHud {
    private DashHud() {
    }

    /** Whether the dash screen's on the player's own. */
    public static boolean isShowing() {
        Minecraft minecraft = Minecraft.getInstance();
        return DashClient.car() != null && DashClient.picture() != null && !(minecraft.screen instanceof DashBigScreen) && switch (CarsClientConfig.dashOnScreen()) {
            case NEVER -> false;
            case OUTSIDE -> !minecraft.options.getCameraType().isFirstPerson();
            case ALWAYS -> true;
        };
    }

    public static void draw(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        CustomCar car = DashClient.car();
        if (minecraft.options.hideGui || car == null || !car.build().has(PartSlot.DASH_SCREEN)) {
            return;
        }
        if (isShowing()) {
            ScreenFace face = ScreenFace.of(car.build().part(PartSlot.DASH_SCREEN));
            float size = Math.min(1.0F, Math.min(graphics.guiWidth() * 0.27F / face.across(), graphics.guiHeight() * 0.42F / face.down()));
            float w = face.across() * size;
            float h = face.down() * size;
            float x = 8.0F;
            float y = Math.max(8.0F, graphics.guiHeight() * 0.44F - h / 2.0F);
            Strokes.box(graphics, x - 3.0F, y - 3.0F, w + 6.0F, h + 6.0F, 5.0F, 0xF016181C);
            graphics.flush();
            graphics.pose().pushPose();
            graphics.pose().translate(x, y + h, 0.0F);
            graphics.pose().scale(w / 256.0F, -h / 256.0F, 1.0F);
            RenderSystem.disableCull();
            graphics.blit(DashClient.picture(), 0, 0, 0.0F, 0.0F, 256, 256, 256, 256);
            RenderSystem.enableCull();
            graphics.pose().popPose();
        } else if (DashClient.PHONE.isRinging() && !(minecraft.screen instanceof DashBigScreen)) {
            Component who = Component.translatable("dash.reikocars.phone.hud", DashClient.PHONE.who());
            Component how = Component.translatable("dash.reikocars.phone.or_key", DashClient.KEY.getTranslatedKeyMessage());
            int wide = Math.max(minecraft.font.width(who), minecraft.font.width(how)) + 34;
            float x = 8.0F;
            float y = graphics.guiHeight() * 0.42F;
            Strokes.box(graphics, x, y, wide, 28.0F, 6.0F, 0xE81A222D);
            Strokes.circle(graphics, x + 14.0F, y + 14.0F, 9.0F, 0xFF1F9A4E);
            Icon.PHONE.drawAt(graphics, x + 14.0F, y + 14.0F, 12.0F, 0xFFFFFFFF);
            graphics.drawString(minecraft.font, who, (int) x + 28, (int) y + 5, 0xFFF2F5F8, false);
            graphics.drawString(minecraft.font, how, (int) x + 28, (int) y + 16, 0xFF9AA6B4, false);
        }
    }
}
