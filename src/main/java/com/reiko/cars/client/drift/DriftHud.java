package com.reiko.cars.client.drift;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.drift.DriftScore;
import java.util.Locale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * The drift score, over the middle of the screen while you're in a car that's drifting: the points, what they're multiplied by, and how far
 * round it is. When it's over, what it came to stays up a moment; or that it's lost, in red.
 */
public final class DriftHud implements LayeredDraw.Layer {
    /** How long how it ended stays up, in milliseconds. */
    private static final long STAYS = 2600L;
    private static final int[] RANKS = {0xFFFFFFFF, 0xFF81D4FA, 0xFF69F0AE, 0xFFFFD54F, 0xFFFF8A65, 0xFFE040FB};

    @Nullable
    private static CarEntity in;
    private static DriftScore.Shown before = DriftScore.unpack(0L);
    /** The score as it's drawn, catching up with what it is. */
    private static double counted;
    private static long ended;
    private static long linked;
    private static double needle;
    private static long lastFrame;

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !(minecraft.player.getVehicle() instanceof CarEntity car)) {
            in = null;
            return;
        }
        long now = net.minecraft.Util.getMillis();
        double passed = Mth.clamp((now - lastFrame) / 50.0, 0.0, 4.0);
        lastFrame = now;
        DriftScore.Shown shown = DriftScore.unpack(car.drift());
        if (car != in) {
            in = car; // (what happened before we got in's nothing to do with us)
            before = shown;
            ended = 0L;
            counted = 0.0;
        }
        boolean on = shown.state() == DriftScore.State.DRIFTING || shown.state() == DriftScore.State.BETWEEN;
        if (shown.run() != before.run() && !on) {
            ended = now;
            finished(minecraft, shown);
        }
        if (on && shown.multiplier() > before.multiplier()) {
            linked = now;
        }
        before = shown;
        if (minecraft.options.hideGui || !CarsClientConfig.showDriftScore()) {
            return;
        }
        int middle = graphics.guiWidth() / 2;
        // Under a race's clock, or the way the GPS says to go.
        int top = Math.max(48, Math.round(graphics.guiHeight() * 0.2F));
        if (on) {
            counted += (shown.total() - counted) * (1.0 - Math.pow(0.6, passed));
            if (shown.total() >= DriftScore.LITTLE) {
                drawRunning(graphics, minecraft.font, car, shown, middle, top, now, passed);
            }
        } else {
            counted = 0.0;
            if (ended != 0L && now - ended < STAYS) {
                drawEnd(graphics, minecraft.font, shown, middle, top, (now - ended) / (float) STAYS);
            }
        }
    }

    private static void finished(Minecraft minecraft, DriftScore.Shown shown) {
        if (shown.state() != DriftScore.State.BANKED || !CarsClientConfig.showDriftScore()) {
            return;
        }
        int rank = DriftScore.rank(shown.points());
        if (shown.best()) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PLAYER_LEVELUP, 1.4F, 0.35F));
        } else if (rank > 0) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME.value(), 0.9F + rank * 0.12F, 0.5F));
        }
    }

    private static void drawRunning(GuiGraphics graphics, Font font, CarEntity car, DriftScore.Shown shown, int middle, int top, long now, double passed) {
        boolean fading = shown.state() == DriftScore.State.BETWEEN;
        int color = RANKS[DriftScore.rank(shown.total())];
        String points = number((int) Math.round(counted));
        String times = "x" + shown.multiplier();
        float jump = 1.0F - Mth.clamp((now - linked) / 350.0F, 0.0F, 1.0F);
        // The points, with what they're multiplied by after them.
        int wide = font.width(points) * 2;
        float scale = 1.4F + 0.7F * jump;
        float all = wide + 5 + font.width(times) * 1.4F;
        float left = middle - all / 2.0F;
        big(graphics, font, points, left, top, 2.0F, fading ? 0xB0000000 | color & 0xFFFFFF : color);
        big(graphics, font, times, left + wide + 5, top + 14 - 9 * scale + 2, scale, jump > 0.0F ? 0xFFFFFFFF : 0xFFFFB300);
        // How far round it is, either side of straight on, and where it pays best.
        double angle = Math.abs(car.slipAngle()) > 120.0 ? 0.0 : car.slipAngle();
        needle += (angle - needle) * (1.0 - Math.pow(0.55, passed));
        int half = 44;
        int y = top + 22;
        graphics.fill(middle - half - 1, y - 1, middle + half + 1, y + 5, 0x90101010);
        for (int side = -1; side <= 1; side += 2) {
            int from = middle + side * Math.round(half * (float) DriftScore.LEAST / 90.0F);
            int to = middle + side * Math.round(half * 60.0F / 90.0F);
            graphics.fill(Math.min(from, to), y, Math.max(from, to), y + 4, 0x5069F0AE);
            int over = middle + side * half;
            graphics.fill(Math.min(to, over), y, Math.max(to, over), y + 4, 0x50FF5252);
        }
        graphics.fill(middle, y, middle + 1, y + 4, 0x80FFFFFF);
        // (Nose to the left of the way it's going: the needle's on the left.)
        int at = middle - (int) Math.round(half * Mth.clamp(needle, -90.0, 90.0) / 90.0);
        graphics.fill(Math.min(at, middle), y + 1, Math.max(at, middle) + 1, y + 3, 0xC0000000 | color & 0xFFFFFF);
        graphics.fill(at - 1, y - 2, at + 2, y + 6, 0xFFFFFFFF);
        String degrees = Math.round(Math.abs(needle)) + "°";
        graphics.drawString(font, degrees, middle - font.width(degrees) / 2 + 1, y + 8, 0xE0FFFFFF, true);
    }

    private static void drawEnd(GuiGraphics graphics, Font font, DriftScore.Shown shown, int middle, int top, float through) {
        float gone = Mth.clamp((through - 0.7F) / 0.3F, 0.0F, 1.0F);
        int alpha = (int) ((1.0F - gone) * 255.0F);
        if (alpha < 8) {
            return;
        }
        boolean banked = shown.state() == DriftScore.State.BANKED;
        int rank = DriftScore.rank(shown.points());
        int color = alpha << 24 | (banked ? RANKS[rank] : 0xFF5252) & 0xFFFFFF;
        String points = number(shown.points());
        float pop = banked ? 1.0F + 0.35F * (1.0F - Mth.clamp(through * 12.0F, 0.0F, 1.0F)) : 1.0F;
        float width = font.width(points) * 2.0F * pop;
        big(graphics, font, points, middle - width / 2.0F, top + 8 - 8 * pop, 2.0F * pop, color);
        if (!banked) {
            graphics.fill(Math.round(middle - width / 2.0F) - 3, top + 7, Math.round(middle + width / 2.0F) + 3, top + 9, color); // struck through
        }
        Component line = !banked ? Component.translatable(shown.state() == DriftScore.State.CRASHED ? "hud.reikocars.drift.crashed" : "hud.reikocars.drift.spun")
                : shown.best() ? Component.translatable("hud.reikocars.drift.best") : rank == 0 ? Component.empty() : Component.translatable("hud.reikocars.drift.rank" + rank);
        graphics.drawString(font, line, middle - font.width(line) / 2, top + 21, shown.best() && banked ? alpha << 24 | 0xFFD54F : color, true);
    }

    private static void big(GuiGraphics graphics, Font font, String text, float x, float y, float scale, int color) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.drawString(font, text, 0, 0, color, true);
        graphics.pose().popPose();
    }

    private static String number(int value) {
        return String.format(Locale.ROOT, "%,d", value);
    }
}
