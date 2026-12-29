package com.reiko.cars.client.emergency;

import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.emergency.Radar;
import com.reiko.cars.network.RadarPayload;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** A police radar's screen, on the left of the player's own: how fast whatever's ahead of the car is going, and what's behind it, and whose they are. */
public final class RadarHud {
    private static final int WIDTH = 122;

    private RadarHud() {
    }

    public static void draw(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui || !CarsClientConfig.showHud() || minecraft.player == null || !(minecraft.player.getVehicle() instanceof CustomCar car)
                || !car.build().has(PartSlot.RADAR)) {
            return;
        }
        int seat = car.seatOf(minecraft.player);
        if (seat != 0 && seat != 1) {
            return;
        }
        RadarPayload seen = Radar.seen(car);
        boolean plates = car.build().part(PartSlot.RADAR).stat("radar") >= 2.0F;
        int row = plates ? 27 : 17;
        int x = 6;
        int y = graphics.guiHeight() / 2 + 4;
        graphics.fill(x, y, x + WIDTH, y + row * 2 + 3, 0xD0101214);
        graphics.renderOutline(x, y, WIDTH, row * 2 + 3, 0x60FFFFFF);
        boolean on = car.hasCurrent();
        reading(graphics, minecraft, "hud.reikocars.radar.ahead", seen == null || !on ? Radar.Reading.NOTHING : seen.ahead(), x + 4, y + 4, plates, on);
        reading(graphics, minecraft, "hud.reikocars.radar.behind", seen == null || !on ? Radar.Reading.NOTHING : seen.behind(), x + 4, y + 3 + row, plates, on);
    }

    private static void reading(GuiGraphics graphics, Minecraft minecraft, String name, Radar.Reading reading, int x, int y, boolean plates, boolean on) {
        Font font = minecraft.font;
        CarsClientConfig.SpeedUnit unit = CarsClientConfig.speedUnit();
        graphics.drawString(font, Component.translatable(name), x, y + 2, 0xFFB8C0C8, false);
        int left = x + 42;
        graphics.fill(left, y, left + 32, y + 11, 0xFF1C0907);
        String number = reading.isAnything() ? Integer.toString(Math.round(reading.speed() * (float) unit.perBlockPerTick)) : on ? "- - -" : "";
        graphics.drawString(font, number, left + 30 - font.width(number), y + 2, reading.isAnything() ? 0xFFFF4A30 : 0xFF6A2018, false);
        graphics.drawString(font, Component.translatable(unit.translationKey), left + 36, y + 2, 0xFF7C848C, false);
        if (!plates || !reading.isAnything()) {
            return;
        }
        boolean flash = minecraft.level.getGameTime() / 6 % 2 == 0;
        Component wrong = (reading.wrong() & Radar.STOLEN) != 0 ? Component.translatable("hud.reikocars.radar.stolen")
                : (reading.wrong() & Radar.SUSPENDED) != 0 ? Component.translatable("hud.reikocars.radar.suspended")
                : (reading.wrong() & Radar.UNLICENSED) != 0 ? Component.translatable("hud.reikocars.radar.unlicensed")
                : (reading.wrong() & Radar.IMPOUNDED) != 0 ? Component.translatable("hud.reikocars.radar.badly_parked") : null;
        int end = x + WIDTH - 8;
        int at = x;
        if (!reading.plate().isEmpty()) {
            int w = Mth.ceil(font.width(reading.plate()) * 0.75F) + 5;
            graphics.fill(at, y + 13, at + w, y + 22, 0xFFEDEFE9);
            small(graphics, font, Component.literal(reading.plate()), at + 3, y + 15, 0xFF2B2E33);
            at += w + 4;
        }
        Component says = wrong != null ? wrong : reading.owner().isEmpty() ? Component.translatable("hud.reikocars.radar.nobodys") : Component.literal(reading.owner());
        String fits = font.plainSubstrByWidth(says.getString(), Math.round((end - at) / 0.75F));
        small(graphics, font, Component.literal(fits), at, y + 15, wrong == null ? 0xFFB8C0C8 : flash ? 0xFFFF5252 : 0xFFFFCDD2);
    }

    private static void small(GuiGraphics graphics, Font font, Component text, int x, int y, int color) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(0.75F, 0.75F, 1.0F);
        graphics.drawString(font, text, 0, 0, color, false);
        graphics.pose().popPose();
    }
}
