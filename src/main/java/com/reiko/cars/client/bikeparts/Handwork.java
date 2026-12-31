package com.reiko.cars.client.bikeparts;

import static com.reiko.cars.client.bikeparts.BikeBenchScreen.AMBER;
import static com.reiko.cars.client.bikeparts.BikeBenchScreen.GREEN;
import static com.reiko.cars.client.bikeparts.BikeBenchScreen.PALE;
import static com.reiko.cars.client.bikeparts.BikeBenchScreen.RED;
import static com.reiko.cars.client.bikeparts.BikeBenchScreen.say;

import com.reiko.cars.bikeparts.BikeWork;
import com.reiko.cars.bikeparts.FairingDesign;
import com.reiko.cars.bikeparts.SaddleDesign;
import com.reiko.cars.bikeparts.SaddleWork;
import com.reiko.cars.bikeparts.ShapedDesign;
import com.reiko.cars.bikeparts.SkinWork;
import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.interior.Upholstery;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/** What making a fairing, a tail or a saddle looks and sounds like at a Motorcycle Bench: see {@link SkinWork} and {@link SaddleWork} for what's done. */
final class Handwork {
    private static final int DARK = 0xFF15181C;
    private static final int STEEL = 0xFF8D949E;

    private final BikeBenchScreen screen;
    /** Where the hand and whatever it's holding were a step ago, to draw what's between that and now. */
    private float before;
    private float turnedBefore;
    private float sewnBefore;
    private float pulledBefore;
    /** How far round whatever goes round is. */
    private float spun;

    Handwork(BikeBenchScreen screen) {
        this.screen = screen;
    }

    void start(BikeWork work) {
        before = 0.0F;
        turnedBefore = sewnBefore = pulledBefore = 0.0F;
        if (work instanceof SkinWork skin) {
            screen.hum(ModSounds.SKIN_WHEEL.get(), () -> skin.stage() == SkinWork.WHEEL, () -> screen.isHolding() && !skin.isPaused() ? 0.15 + Math.min(0.6, 8.0 * Math.abs(skin.at() - before)) : 0.0,
                    () -> 0.8 + Math.min(0.4, 4.0 * Math.abs(skin.at() - before)));
        } else if (work instanceof SaddleWork saddle) {
            screen.hum(ModSounds.SEAT_CARVE.get(), () -> saddle.stage() == SaddleWork.GRIND, () -> screen.isHolding() && !saddle.isPaused() ? 0.6 : 0.0, () -> 1.25);
        }
    }

    /** Goes on a step, with the noises that makes. */
    void step(BikeWork work, int input) {
        int stage = work.stage();
        if (work instanceof SkinWork skin) {
            before = skin.at();
            turnedBefore = skin.turned();
            int bites = skin.bites();
            int done = skin.fastened();
            work.step(input);
            spun += (skin.at() - before) * 60.0F;
            if (skin.bites() > bites) {
                screen.play(ModSounds.SHEET_SNIP.get(), 0.95F + 0.1F * (skin.bites() % 3), 0.5F);
            }
            if (skin.turned() < turnedBefore) {
                turnedBefore = 0.0F;
            }
            if (skin.fastened() > done) {
                boolean stripped = skin.ended(done) >= SkinWork.GIVES;
                screen.play(stripped ? SoundEvents.ITEM_BREAK : ModSounds.SPRING_CLICK.get(), stripped ? 1.3F : 0.9F, stripped ? 0.5F : 0.9F);
                screen.letUp(); // (one press, one fastener)
            }
            if (skin.stage() != stage && skin.stage() == SkinWork.HEAT) {
                screen.hum(ModSounds.SKIN_HEAT.get(), () -> skin.stage() == SkinWork.HEAT, () -> screen.isHolding() && !skin.isPaused() ? 0.7 : 0.04, () -> 1.0);
            } else if (skin.stage() != stage && stage == SkinWork.HEAT) {
                screen.play(SoundEvents.WOOL_PLACE, 0.7F, 0.7F);
            }
        } else if (work instanceof SaddleWork saddle) {
            before = saddle.stage() == SaddleWork.SEW ? saddle.needle() : saddle.at();
            sewnBefore = saddle.sewn();
            pulledBefore = saddle.pull();
            int tacked = saddle.tacked();
            work.step(input);
            spun += 40.0F;
            if (saddle.tacked() > tacked) {
                boolean torn = saddle.tack(tacked) >= SaddleWork.TEARS;
                screen.play(torn ? ModSounds.SEAT_TEAR.get() : ModSounds.KIT_RIVET.get(), torn ? 1.0F : 1.25F, 0.6F);
                pulledBefore = saddle.pull();
                screen.letUp();
            }
            if (saddle.stage() != stage && saddle.stage() == SaddleWork.SEW) {
                screen.hum(ModSounds.SADDLE_SEW.get(), () -> saddle.stage() == SaddleWork.SEW, () -> saddle.speed() < 0.05F ? 0.0 : 0.25 + 0.4 * saddle.speed() / SaddleWork.FASTEST, () -> 0.55 + 0.6 * saddle.speed() / SaddleWork.FASTEST);
            } else if (saddle.stage() != stage && saddle.stage() == SaddleWork.TACK) {
                screen.hum(ModSounds.SEAT_STRETCH.get(), () -> saddle.stage() == SaddleWork.TACK, () -> 0.5 * Math.min(1.0, 6.0 * Math.abs(saddle.pull() - pulledBefore)) + 0.1 * saddle.pull(), () -> 0.8 + 0.4 * saddle.pull());
            }
        }
    }

    void draw(GuiGraphics graphics, BikeWork work, ShapedDesign design, float partialTick, int mouseX, int mouseY, int x0, int y0, int x1, int y1) {
        if (work instanceof SkinWork skin) {
            switch (skin.stage()) {
                case SkinWork.WHEEL -> wheel(graphics, skin, partialTick, mouseX, x0, y0, x1, y1);
                case SkinWork.SNIPS -> snips(graphics, skin, mouseY, x0, y0, x1, y1);
                case SkinWork.HEAT -> heat(graphics, skin, (FairingDesign) design, partialTick, mouseX, x0, y0, x1, y1);
                default -> fasten(graphics, skin, partialTick, x0, y0, x1, y1);
            }
        } else if (work instanceof SaddleWork saddle) {
            switch (saddle.stage()) {
                case SaddleWork.GRIND -> grind(graphics, saddle, (SaddleDesign) design, partialTick, mouseX, x0, y0, x1, y1);
                case SaddleWork.SEW -> sew(graphics, saddle, (SaddleDesign) design, partialTick, mouseY, x0, y0, x1, y1);
                default -> tack(graphics, saddle, (SaddleDesign) design, partialTick, mouseY, x0, y0, x1, y1);
            }
        }
    }

    private static int mix(int a, int b, float t) {
        return FastColor.ARGB32.lerp(Mth.clamp(t, 0.0F, 1.0F), a, b);
    }

    private static int solid(int rgb, float by) {
        return 0xFF000000 | Ink.shade(0xFF000000 | rgb, by);
    }

    /** (It isn't all done until it is.) */
    private static int percent(float done) {
        return Math.min(done < 0.9999F ? 99 : 100, Math.round(done * 100.0F));
    }

    // ---- fairings and tails ----

    /** The sheet from its side, between the wheels, and how round it should be. */
    private void wheel(GuiGraphics graphics, SkinWork work, float partialTick, int mouseX, int x0, int y0, int x1, int y1) {
        int left = x0 + 34;
        int wide = x1 - 34 - left;
        float flat = y1 - 48.0F;
        float high = 62.0F;
        // (They go a bit past either end of it, so that's what the mouse does.)
        float past = SkinWork.PAST / SkinWork.ACROSS;
        screen.follow(mouseX, ((float) (mouseX - left) / wide + past) / (1.0F + 2.0F * past));
        int done = 0;
        float rolled = 0.0F;
        for (int i = 0; i < SkinWork.ACROSS; i++) {
            done += work.round(i) >= work.wants(i) - SkinWork.NEARLY ? 1 : 0;
            rolled += Math.min(1.0F, work.round(i) / (work.wants(i) - SkinWork.NEARLY)) / SkinWork.ACROSS;
        }
        screen.heading(graphics, say("stage.roll"), say("percent", percent(rolled)), x0, y0, x1);
        float under = SkinWork.under(Mth.lerp(partialTick, before, work.at()));
        int place = Mth.clamp(Math.round(under), 0, SkinWork.ACROSS - 1);
        float hx = left + (under + 0.5F) / SkinWork.ACROSS * wide;
        float hy = flat - Math.min(1.45F, work.round(place)) * high;
        boolean shut = screen.isHolding() && screen.isMaking() && !work.isPaused();
        graphics.drawManaged(() -> {
            // Where it should end up.
            for (int i = 0; i < SkinWork.ACROSS - 1; i++) {
                float a = left + (i + 0.5F) / SkinWork.ACROSS * wide;
                float b = left + (i + 1.5F) / SkinWork.ACROSS * wide;
                Ink.line(graphics, a, flat - work.wants(i) * high, b, flat - work.wants(i + 1) * high, 1.4F, GREEN);
            }
            // The lower wheel, on its post.
            Ink.line(graphics, hx, hy + 14.0F, hx, y1 - 16.0F, 7.0F, DARK);
            Ink.line(graphics, hx, hy + 14.0F, hx, y1 - 16.0F, 5.0F, 0xFF4C525B);
            rolls(graphics, hx, hy + 11.0F, 8.0F, -spun);
            // The sheet.
            float px = left - 16;
            float py = flat;
            for (int i = 0; i <= SkinWork.ACROSS; i++) {
                float x = i == SkinWork.ACROSS ? left + wide + 16 : left + (i + 0.5F) / SkinWork.ACROSS * wide;
                float y = i == SkinWork.ACROSS ? flat : flat - Math.min(1.45F, work.round(i)) * high;
                boolean over = i < SkinWork.ACROSS && work.round(i) > work.wants(i) + SkinWork.EASY;
                float slope = (py - y) / Math.max(1.0F, x - px);
                Ink.line(graphics, px, py + 0.8F, x, y + 0.8F, 3.8F, DARK);
                Ink.line(graphics, px, py, x, y, 2.8F, over ? 0xFFE0705F : screen.metal(1.05F + 0.25F * Mth.clamp(slope, -1.0F, 1.0F)));
                if (i < SkinWork.ACROSS && work.ridge(i) > 0.12F) {
                    Ink.line(graphics, x, y - 3.0F - 4.0F * Math.min(1.0F, work.ridge(i)), x, y, 1.6F, AMBER);
                }
                px = x;
                py = y;
            }
            // And the upper one, down on it when they're shut.
            float up = hy - 18.0F - (shut ? 0.0F : 6.0F);
            Ink.line(graphics, hx, y0 + 18.0F, hx, up, 11.0F, DARK);
            Ink.line(graphics, hx, y0 + 18.0F, hx, up, 9.0F, 0xFF3D6B8E);
            rolls(graphics, hx, up, 16.0F, spun * 0.5F);
        });
        if (screen.isMaking()) {
            boolean over = work.round(place) > work.wants(place) + SkinWork.EASY;
            boolean still = shut && work.isUsed() && Math.abs(SkinWork.under(work.at()) - SkinWork.under(before)) < 0.35F;
            String what = !work.isUsed() ? "roll" : over ? "roll_over" : still ? "roll_still" : done == SkinWork.ACROSS ? "roll_done" : done > SkinWork.ACROSS / 2 ? "roll_rest" : "rolling";
            screen.caption(graphics, say("say." + what), x0, x1, y1, over ? RED : still ? AMBER : done == SkinWork.ACROSS ? GREEN : PALE);
        }
    }

    /** A steel wheel, that far round. */
    private static void rolls(GuiGraphics graphics, float x, float y, float r, float turned) {
        Ink.disc(graphics, x, y, r + 1.0F, DARK);
        Ink.disc(graphics, x, y, r, STEEL);
        Ink.arc(graphics, x, y, r * 0.72F, r, 0.8F, 1.1F, 0xFFC9CFD8);
        Ink.disc(graphics, x, y, r * 0.55F, 0xFF6A717B);
        for (int i = 0; i < 3; i++) {
            float a = (turned + i * 2.094F);
            Ink.disc(graphics, x + Mth.cos(a) * r * 0.36F, y + Mth.sin(a) * r * 0.36F, r * 0.1F + 0.4F, DARK);
        }
        Ink.disc(graphics, x, y, r * 0.14F + 0.5F, 0xFF2A2E34);
    }

    /** The sheet flat on the bench, with a line on it, and the snips. */
    private void snips(GuiGraphics graphics, SkinWork work, int mouseY, int x0, int y0, int x1, int y1) {
        int left = x0 + 26;
        int wide = x1 - 26 - left;
        int top = y0 + 24;
        int low = y1 - 22;
        int tall = low - top;
        screen.follow(mouseY, (float) (low - mouseY) / tall);
        screen.heading(graphics, say("stage.snip"), say("marks", work.bites(), SkinWork.BITES), x0, y0, x1);
        int bites = work.bites();
        float step = (float) wide / SkinWork.BITES;
        graphics.fillGradient(left - 12, top - 4, left + wide + 12, low + 4, screen.metal(1.06F), screen.metal(0.8F));
        float aim = low - screen.aim() * tall;
        float ax = left + bites * step;
        graphics.drawManaged(() -> {
            // What's been cut away falls off.
            for (int i = 1; i <= bites; i++) {
                float xa = left + (i - 1) * step - (i == 1 ? 12.0F : 0.0F);
                float xb = left + i * step;
                Ink.patch(graphics, xa, low - work.cut(i - 1) * tall, xb, low - work.cut(i) * tall, xb, low + 5.0F, xa, low + 5.0F, 0xFF1C2026);
            }
            for (int i = 0; i < SkinWork.BITES; i++) {
                Ink.line(graphics, left + i * step, low - work.line(i) * tall, left + (i + 1) * step, low - work.line(i + 1) * tall, 1.5F, i < bites ? 0xFF2C6B3C : 0xFF178A3C);
            }
            for (int i = 1; i <= bites; i++) {
                float by = work.cut(i) - work.line(i);
                Ink.line(graphics, left + (i - 1) * step, low - work.cut(i - 1) * tall, left + i * step, low - work.cut(i) * tall, 1.6F, Math.abs(by) <= SkinWork.FINE * 1.6F ? GREEN : by > 0.0F ? RED : AMBER);
            }
            if (bites < SkinWork.BITES) {
                // Where the next one would go.
                float from = low - work.cut(bites) * tall;
                float tx = ax + step;
                Ink.line(graphics, ax, from, tx, aim, 1.0F, 0xC0FFFFFF);
                float way = (float) Math.atan2(aim - from, step);
                float open = work.isOpen() ? 0.34F : 0.04F;
                for (int s = -1; s <= 1; s += 2) {
                    float a = way + s * open;
                    float hx = ax - Mth.cos(a) * 4.0F;
                    float hy = from - Mth.sin(a) * 4.0F;
                    Ink.line(graphics, hx, hy, ax + Mth.cos(a) * (step + 1.0F), from + Mth.sin(a) * (step + 1.0F), 4.4F, DARK);
                    Ink.line(graphics, hx, hy, ax + Mth.cos(a) * step, from + Mth.sin(a) * step, 3.0F, 0xFFC3C9D2);
                    float b = way + s * (0.2F + open * 0.6F);
                    Ink.line(graphics, hx, hy, hx - Mth.cos(b) * 34.0F, hy - Mth.sin(b) * 34.0F, 5.0F, DARK);
                    Ink.line(graphics, hx, hy, hx - Mth.cos(b) * 33.0F, hy - Mth.sin(b) * 33.0F, 3.6F, 0xFFC9302C);
                }
                Ink.disc(graphics, ax - 3.0F, from, 2.6F, DARK);
                Ink.disc(graphics, tx, aim, 2.4F, DARK);
                Ink.disc(graphics, tx, aim, 1.6F, AMBER);
            }
        });
        if (screen.isMaking()) {
            float off = bites == 0 ? 0.0F : work.cut(bites) - work.line(bites);
            String what = bites == 0 ? "snip" : off > SkinWork.FINE * 1.6F ? "snip_in" : off < -SkinWork.FINE * 1.6F ? "snip_out" : bites > SkinWork.BITES - 4 ? "snip_nearly" : "snipping";
            screen.caption(graphics, say("say." + what), x0, x1, y1, off > SkinWork.FINE * 1.6F ? RED : PALE);
        }
    }

    /** How warm something is, as a color. */
    private static int glow(float warm) {
        return warm < SkinWork.SOFT ? mix(0xFF4F86C6, 0xFFE3B341, warm / SkinWork.SOFT) : warm < SkinWork.BUBBLES * 0.9F ? mix(0xFF7BD88F, 0xFF9BE07A, (warm - SkinWork.SOFT) * 3.0F) : RED;
    }

    /** The screen, flat, over what it's to drop on, and the heat gun. */
    private void heat(GuiGraphics graphics, SkinWork work, FairingDesign design, float partialTick, int mouseX, int x0, int y0, int x1, int y1) {
        int left = x0 + 46;
        int wide = x1 - 46 - left;
        float sheet = y0 + 66.0F;
        screen.follow(mouseX, (float) (mouseX - left) / wide);
        int soft = 0;
        float warm = 0.0F;
        for (int i = 0; i < SkinWork.PANE; i++) {
            soft += work.warm(i) >= SkinWork.SOFT ? 1 : 0;
            warm += Math.min(1.0F, work.warm(i) / SkinWork.SOFT) / SkinWork.PANE;
        }
        screen.heading(graphics, say("stage.heat"), say("percent", percent(warm)), x0, y0, x1);
        float hand = Mth.lerp(partialTick, before, work.at());
        float hx = left + hand * wide;
        boolean lit = screen.isHolding() && screen.isMaking() && !work.isPaused();
        long now = Util.getMillis();
        float fallen = work.dropped() * work.dropped();
        int glass = design.screen().color;
        graphics.drawManaged(() -> {
            // The mold.
            for (int i = 0; i < 24; i++) {
                float a = i / 24.0F;
                float b = (i + 1) / 24.0F;
                Ink.patch(graphics, left + a * wide, sheet + 8.0F + mold(a), left + b * wide, sheet + 8.0F + mold(b), left + b * wide, sheet + 62.0F, left + a * wide, sheet + 62.0F, i % 6 == 0 ? 0xFF6B4A2C : 0xFF7A5634);
            }
            // What it's made of is see-through, and it shows how warm it is along its edge.
            for (int i = 0; i < SkinWork.PANE; i++) {
                float a = (float) i / SkinWork.PANE;
                float b = (i + 1.0F) / SkinWork.PANE;
                float sag = 5.0F * Math.max(0.0F, work.warm(i) - 0.4F);
                float ya = sheet + fallen * (5.0F + mold(a)) + sag * (1.0F - fallen);
                float yb = sheet + fallen * (5.0F + mold(b)) + sag * (1.0F - fallen);
                float xa = left + a * wide;
                float xb = left + b * wide;
                Ink.line(graphics, xa, ya, xb, yb, 6.0F, 0xD0000000 | Ink.shade(0xFF000000 | glass, 0.9F) & 0xFFFFFF);
                Ink.line(graphics, xa, ya - 1.6F, xb, yb - 1.6F, 1.2F, 0x90FFFFFF);
                Ink.line(graphics, xa + 1.0F, ya + 2.6F, xb - 1.0F, yb + 2.6F, 1.6F, glow(work.warm(i)));
                if (work.isBubbled(i)) {
                    for (int n = 0; n < 4; n++) {
                        Ink.disc(graphics, xa + (n * 7 + 3) % 17 * (xb - xa) / 17.0F, (ya + yb) / 2.0F - 2.0F + n * 31 % 5, 1.5F, 0xFFF3F6FA);
                    }
                }
            }
            for (int s = 0; s < 2; s++) { // (the clamps at both its ends)
                float x = left + s * wide;
                Ink.patch(graphics, x - 7, sheet - 6 + fallen * 26, x + 7, sheet - 6 + fallen * 26, x + 7, sheet + 6 + fallen * 26, x - 7, sheet + 6 + fallen * 26, DARK);
                Ink.patch(graphics, x - 6, sheet - 5 + fallen * 26, x + 6, sheet - 5 + fallen * 26, x + 6, sheet + 5 + fallen * 26, x - 6, sheet + 5 + fallen * 26, STEEL);
            }
            // The gun.
            float gy = sheet - 26.0F;
            if (lit) {
                for (int i = 0; i < 7; i++) {
                    float t = ((now + i * 53L) % 300L) / 300.0F;
                    float off = (i - 3) * 2.6F * (0.4F + t);
                    Ink.line(graphics, hx + off, gy + 6.0F + 18.0F * t, hx + off * 1.2F, gy + 10.0F + 18.0F * t, 1.6F, Math.round(180 * (1.0F - t)) << 24 | 0xFFB070);
                }
            }
            Ink.patch(graphics, hx - 6, gy - 18, hx + 6, gy - 18, hx + 4, gy + 2, hx - 4, gy + 2, DARK);
            Ink.patch(graphics, hx - 5, gy - 17, hx + 5, gy - 17, hx + 5, gy - 5, hx - 5, gy - 5, 0xFFE0A63A);
            Ink.patch(graphics, hx - 4, gy - 5, hx + 4, gy - 5, hx + 3, gy + 4, hx - 3, gy + 4, lit ? 0xFFFF8A4A : STEEL);
            Ink.line(graphics, hx + 4, gy - 13, hx + 24, gy - 20, 6.0F, DARK);
            Ink.line(graphics, hx + 4, gy - 13, hx + 23, gy - 19.6F, 4.4F, 0xFFC78D27);
        });
        // How warm it is, all along.
        int gy = y1 - 36;
        graphics.fill(left - 1, gy - 1, left + wide + 1, gy + 9, 0xFF0B0C0E);
        for (int i = 0; i < SkinWork.PANE; i++) {
            graphics.fill(left + i * wide / SkinWork.PANE, gy, left + (i + 1) * wide / SkinWork.PANE - 1, gy + 8, work.isBubbled(i) ? 0xFFB3261E : glow(work.warm(i)));
        }
        if (screen.isMaking()) {
            float hot = 0.0F;
            int bubbled = 0;
            for (int i = 0; i < SkinWork.PANE; i++) {
                hot = Math.max(hot, work.warm(i));
                bubbled += work.isBubbled(i) ? 1 : 0;
            }
            boolean close = hot > SkinWork.BUBBLES * 0.9F;
            String what = work.dropped() > 0.0F ? "heat_drops" : close ? bubbled > 0 ? "heat_bubbles" : "heat_close" : soft > SkinWork.PANE / 2 ? "heat_rest" : "heat";
            screen.caption(graphics, say("say." + what), x0, x1, y1, work.dropped() > 0.0F ? GREEN : close ? RED : PALE);
        }
    }

    private static float mold(float at) {
        float off = at * 2.0F - 1.0F;
        return 26.0F * off * off;
    }

    /** One fastener as big as it needs to be, and all of them in a row over it. */
    private void fasten(GuiGraphics graphics, SkinWork work, float partialTick, int x0, int y0, int x1, int y1) {
        screen.heading(graphics, say("stage.fasten"), say("marks", work.fastened(), work.fasteners()), x0, y0, x1);
        float cx = (x0 + x1) / 2.0F;
        float cy = y0 + 86.0F;
        float turned = Mth.lerp(partialTick, turnedBefore, work.turned());
        int all = work.fasteners();
        graphics.fillGradient(x0 + 30, y0 + 40, x1 - 30, y1 - 24, screen.metal(1.05F), screen.metal(0.72F));
        graphics.drawManaged(() -> {
            for (int i = 0; i < all; i++) {
                float x = cx + (i - (all - 1) / 2.0F) * 20.0F;
                boolean stripped = i < work.fastened() && work.ended(i) >= SkinWork.GIVES;
                Ink.disc(graphics, x, y0 + 28.0F, 6.0F, DARK);
                Ink.disc(graphics, x, y0 + 28.0F, 5.0F, i == work.fastened() ? AMBER : i > work.fastened() ? 0xFF5A616B : stripped ? RED : GREEN);
                float a = i < work.fastened() ? Mth.HALF_PI : 0.0F;
                Ink.line(graphics, x - Mth.sin(a) * 3.4F, y0 + 28.0F - Mth.cos(a) * 3.4F, x + Mth.sin(a) * 3.4F, y0 + 28.0F + Mth.cos(a) * 3.4F, 1.6F, DARK);
            }
            if (work.stage() != SkinWork.FASTEN) {
                return;
            }
            Ink.disc(graphics, cx, cy, 37.0F, DARK);
            Ink.disc(graphics, cx, cy, 35.0F, 0xFF23272D);
            float whole = 360.0F;
            Ink.arc(graphics, cx, cy, 28.0F, 34.0F, 0.0F, (SkinWork.QUARTER - SkinWork.NEAR) / whole, 0xFF4A515B);
            Ink.arc(graphics, cx, cy, 28.0F, 34.0F, (SkinWork.QUARTER - SkinWork.NEAR) / whole, (SkinWork.QUARTER + SkinWork.NEAR) / whole, GREEN);
            Ink.arc(graphics, cx, cy, 28.0F, 34.0F, (SkinWork.QUARTER + SkinWork.NEAR) / whole, SkinWork.GIVES / whole, AMBER);
            Ink.arc(graphics, cx, cy, 28.0F, 34.0F, SkinWork.GIVES / whole, (SkinWork.GIVES + 20.0F) / whole, RED);
            Ink.disc(graphics, cx, cy, 25.0F, DARK);
            Ink.disc(graphics, cx, cy, 24.0F, 0xFFAEB5BF);
            Ink.disc(graphics, cx - 1.5F, cy - 1.5F, 21.0F, 0xFFC5CBD4);
            float a = turned * Mth.DEG_TO_RAD;
            float sx = Mth.sin(a);
            float sy = -Mth.cos(a);
            Ink.line(graphics, cx - sx * 20.0F, cy - sy * 20.0F, cx + sx * 20.0F, cy + sy * 20.0F, 6.0F, 0xFF2A2E34);
            Ink.line(graphics, cx - sx * 17.0F, cy - sy * 17.0F, cx + sx * 17.0F, cy + sy * 17.0F, 3.0F, 0xFFC9302C);
            Ink.line(graphics, cx + sx * 26.0F, cy + sy * 26.0F, cx + sx * 35.0F, cy + sy * 35.0F, 2.0F, 0xFFFFFFFF);
        });
        if (screen.isMaking()) {
            int last = work.fastened() - 1;
            boolean stripped = last >= 0 && work.ended(last) >= SkinWork.GIVES;
            boolean far = last >= 0 && !stripped && work.ended(last) > SkinWork.QUARTER + SkinWork.NEAR;
            String what = work.turned() > 0.0F ? work.turned() > SkinWork.QUARTER - SkinWork.NEAR ? "fasten_now" : screen.isHolding() ? "fastening" : "fasten_short" : last < 0 ? "fasten" : stripped ? "fasten_stripped" : far ? "fasten_far" : "fasten_good";
            screen.caption(graphics, say("say." + what), x0, x1, y1, what.equals("fasten_now") || what.equals("fasten_good") ? GREEN : stripped && work.turned() <= 0.0F ? RED : PALE);
        }
    }

    // ---- saddles ----

    /** The foam from its side, the line it's to come down to, and a disc. */
    private void grind(GuiGraphics graphics, SaddleWork work, SaddleDesign design, float partialTick, int mouseX, int x0, int y0, int x1, int y1) {
        int left = x0 + 34;
        int wide = x1 - 34 - left;
        float foot = y1 - 34.0F;
        float high = 74.0F;
        screen.follow(mouseX, (float) (mouseX - left) / wide);
        int done = 0;
        float off = 0.0F;
        for (int i = 0; i < SaddleWork.ACROSS; i++) {
            float to = work.wants(i) + SaddleWork.NEARLY;
            done += work.high(i) <= to ? 1 : 0;
            off += Math.min(1.0F, (SaddleWork.BLOCK - work.high(i)) / (SaddleWork.BLOCK - to)) / SaddleWork.ACROSS;
        }
        screen.heading(graphics, say("stage.grind"), say("percent", percent(off)), x0, y0, x1);
        float hand = Mth.lerp(partialTick, before, work.at());
        int place = Mth.clamp((int) (hand * SaddleWork.ACROSS), 0, SaddleWork.ACROSS - 1);
        float hx = left + hand * wide;
        float hy = foot - work.high(place) * high;
        boolean on = screen.isHolding() && screen.isMaking() && !work.isPaused();
        long now = Util.getMillis();
        int foam = design.foam().rgb;
        graphics.fill(left - 14, Math.round(foot), left + wide + 14, Math.round(foot) + 4, 0xFF26272B);
        graphics.drawManaged(() -> {
            float step = (float) wide / SaddleWork.ACROSS;
            for (int i = 0; i < SaddleWork.ACROSS; i++) {
                float a = i == 0 ? work.high(0) : (work.high(i - 1) + work.high(i)) / 2.0F;
                float b = i == SaddleWork.ACROSS - 1 ? work.high(i) : (work.high(i) + work.high(i + 1)) / 2.0F;
                float x = left + i * step;
                Ink.patch(graphics, x, foot - a * high, x + step + 0.3F, foot - b * high, x + step + 0.3F, foot, x, foot, solid(foam, i % 2 == 0 ? 0.92F : 0.95F));
                Ink.line(graphics, x, foot - a * high, x + step, foot - b * high, 1.6F, solid(foam, 1.12F));
                for (int n = 0; n < 3; n++) { // (it's full of holes)
                    float up = (i * 37 + n * 53) % 100 / 100.0F * work.high(i);
                    Ink.disc(graphics, x + (i * 13 + n * 29) % 10 / 10.0F * step, foot - up * high, 0.8F, solid(foam, 0.74F));
                }
            }
            for (int i = 0; i < SaddleWork.ACROSS - 1; i++) {
                boolean under = work.high(i) < work.wants(i) - SaddleWork.EASY;
                Ink.line(graphics, left + (i + 0.5F) * step, foot - work.wants(i) * high, left + (i + 1.5F) * step, foot - work.wants(i + 1) * high, 1.6F, under ? RED : GREEN);
            }
            if (on) {
                for (int i = 0; i < 9; i++) {
                    float t = ((now + i * 47L) % 380L) / 380.0F;
                    float way = 0.5F + i * 37 % 10 * 0.09F;
                    Ink.disc(graphics, hx + 8.0F + 34.0F * way * t, hy - 4.0F - 22.0F * way * t + 46.0F * t * t, 1.2F, Math.round(230 * (1.0F - t)) << 24 | foam & 0xFFFFFF);
                }
            }
            float r = 11.0F;
            Ink.disc(graphics, hx, hy - r + (on ? 1.0F : -3.0F), r + 1.0F, DARK);
            Ink.disc(graphics, hx, hy - r + (on ? 1.0F : -3.0F), r, 0xFFB4502C);
            for (int i = 0; i < 6; i++) {
                float a = (on ? spun + 40.0F * partialTick : 0.0F) * 0.05F + i * 1.047F;
                Ink.line(graphics, hx, hy - r + (on ? 1.0F : -3.0F), hx + Mth.cos(a) * r * 0.9F, hy - r + (on ? 1.0F : -3.0F) + Mth.sin(a) * r * 0.9F, 1.0F, 0xFF7E3219);
            }
            Ink.disc(graphics, hx, hy - r + (on ? 1.0F : -3.0F), 3.4F, 0xFF3A3F47);
            Ink.line(graphics, hx, hy - r, hx + 40.0F, hy - r - 24.0F, 8.0F, DARK);
            Ink.line(graphics, hx, hy - r, hx + 40.0F, hy - r - 24.0F, 6.0F, 0xFF3D6B8E);
        });
        if (screen.isMaking()) {
            boolean under = work.high(place) < work.wants(place) - SaddleWork.EASY;
            boolean there = work.high(place) <= work.wants(place) + SaddleWork.NEARLY;
            String what = !work.isUsed() ? "grind" : under ? "grind_under" : done == SaddleWork.ACROSS ? "grind_done" : there ? "grind_there" : done > SaddleWork.ACROSS / 2 ? "grind_rest" : "grinding";
            screen.caption(graphics, say("say." + what), x0, x1, y1, under ? RED : there && work.isUsed() ? GREEN : PALE);
        }
    }

    /** The cover going by under the needle, with chalk on it where the seam should be. */
    private void sew(GuiGraphics graphics, SaddleWork work, SaddleDesign design, float partialTick, int mouseY, int x0, int y0, int x1, int y1) {
        int top = y0 + 24;
        int low = y1 - 20;
        int tall = low - top;
        screen.follow(mouseY, (float) (low - mouseY) / tall);
        screen.heading(graphics, say("stage.sew"), say("percent", Math.round(work.sewn() * 100.0F / SaddleWork.SEAM)), x0, y0, x1);
        Upholstery cover = design.cover();
        float needle = x0 + (x1 - x0) * 0.3F;
        float each = 5.2F; // (pixels to a stitch)
        float sewn = Mth.lerp(partialTick, sewnBefore, work.sewn());
        float at = Mth.lerp(partialTick, before, work.needle());
        graphics.drawManaged(() -> {
            // Two pieces of it, one on each side of the seam.
            for (int x = x0; x < x1; x += 4) {
                float s = sewn + (x + 2 - needle) / each;
                if (s < -4.0F || s > SaddleWork.SEAM + 4.0F) {
                    continue;
                }
                float y = low - work.path(Mth.clamp(s, 0.0F, SaddleWork.SEAM)) * tall;
                float fold = 0.94F + 0.05F * Mth.sin(s * 0.8F);
                Ink.patch(graphics, x, top - 2, x + 4, top - 2, x + 4, y, x, y, solid(cover.insert(), fold * 1.05F + 0.05F));
                Ink.patch(graphics, x, y, x + 4, y, x + 4, low + 2, x, low + 2, solid(cover.main(), fold + 0.05F));
                if (s > sewn && Math.floorMod((int) Math.floor(s), 3) != 2) {
                    float y2 = low - work.path(Mth.clamp(s + 4.0F / each, 0.0F, SaddleWork.SEAM)) * tall;
                    Ink.line(graphics, x, y, x + 4, y2, 1.8F, GREEN);
                }
            }
            for (int i = Math.max(1, Mth.floor(sewn - (needle - x0) / each) - 1); i <= Math.floor(sewn); i++) {
                float x = needle + (i - sewn) * each;
                float off = Math.abs(work.stitch(i) - work.path(i));
                float ya = low - work.stitch(i - 1) * tall;
                float yb = low - work.stitch(i) * tall;
                float far = 0.18F;
                Ink.line(graphics, x - each * (1.0F - far), Mth.lerp(far, ya, yb), x - each * far, Mth.lerp(1.0F - far, ya, yb), 2.6F, DARK);
                Ink.line(graphics, x - each * (1.0F - far), Mth.lerp(far, ya, yb), x - each * far, Mth.lerp(1.0F - far, ya, yb), 1.6F, off > SaddleWork.FINE * 2.5F ? RED : off > SaddleWork.FINE ? AMBER : solid(cover.thread(), 1.15F));
            }
            // The foot, and the needle in it going up and down.
            float ny = low - at * tall;
            float down = work.speed() > 0.05F ? 5.0F * Mth.abs(Mth.sin(sewn * Mth.PI)) : 5.0F;
            Ink.patch(graphics, needle - 4, ny - 7, needle + 14, ny - 7, needle + 14, ny - 2.4F, needle - 4, ny - 2.4F, 0xFFC3C9D2);
            Ink.patch(graphics, needle - 4, ny + 2.4F, needle + 14, ny + 2.4F, needle + 14, ny + 7, needle - 4, ny + 7, 0xFFC3C9D2);
            Ink.patch(graphics, needle - 6, ny - 7, needle - 3, ny - 7, needle - 3, ny + 7, needle - 6, ny + 7, 0xFF9AA1AC);
            Ink.disc(graphics, needle, ny, 2.6F, DARK);
            Ink.disc(graphics, needle, ny, 1.0F + down * 0.2F, 0xFFFFFFFF);
        });
        // How fast it's going.
        int gx = x1 - 84;
        graphics.fill(gx - 1, y0 + 17, gx + 77, y0 + 22, 0xFF0B0C0E);
        graphics.fill(gx, y0 + 18, gx + Math.round(76 * work.speed() / SaddleWork.FASTEST), y0 + 21, work.speed() > SaddleWork.FASTEST * 0.8F ? AMBER : GREEN);
        if (screen.isMaking()) {
            float off = Math.abs(work.needle() - work.path(work.sewn()));
            String what = work.sewn() <= 0.0F ? "sew" : off > SaddleWork.FINE * 2.5F ? "sew_off" : work.sewn() > SaddleWork.SEAM * 0.88F ? "sew_nearly" : "sewing";
            screen.caption(graphics, say("say." + what), x0, x1, y1, off > SaddleWork.FINE * 2.5F && work.sewn() > 0.0F ? RED : PALE);
        }
    }

    /** The saddle upside down, with a tack where each has gone, and how tight the cover's pulled. */
    private void tack(GuiGraphics graphics, SaddleWork work, SaddleDesign design, float partialTick, int mouseY, int x0, int y0, int x1, int y1) {
        int top = y0 + 26;
        int low = y1 - 28;
        int tall = low - top;
        screen.follow(mouseY, (float) (low - mouseY) / tall);
        screen.heading(graphics, say("stage.tack"), say("marks", work.tacked(), SaddleWork.TACKS), x0, y0, x1);
        Upholstery cover = design.cover();
        float left = x0 + 24;
        float wide = (x1 - x0) * 0.66F;
        float cy = (top + low) / 2.0F;
        float pull = Math.max(0.0F, Mth.lerp(partialTick, pulledBefore, work.pull()));
        int next = work.tacked();
        graphics.drawManaged(() -> {
            int pieces = 30;
            for (int i = 0; i < pieces; i++) {
                float a = (float) i / pieces;
                float b = (i + 1.0F) / pieces;
                float ha = half(design, a);
                float hb = half(design, b);
                Ink.patch(graphics, left + a * wide, cy - ha, left + b * wide, cy - hb, left + b * wide, cy + hb, left + a * wide, cy + ha, solid(cover.main(), 0.95F));
                Ink.patch(graphics, left + a * wide, cy - ha * 0.72F, left + b * wide, cy - hb * 0.72F, left + b * wide, cy + hb * 0.72F, left + a * wide, cy + ha * 0.72F, i % 6 == 0 ? 0xFF2F3238 : 0xFF2A2D32);
            }
            for (int i = 0; i < SaddleWork.TACKS; i++) {
                float t = (i / 2 + 0.6F) / (SaddleWork.TACKS / 2.0F + 0.2F);
                int side = i % 2 == 0 ? -1 : 1;
                float x = left + t * wide;
                float y = cy + side * half(design, t) * 0.8F;
                if (i < next) {
                    float tight = work.tack(i);
                    boolean torn = tight >= SaddleWork.TEARS;
                    Ink.disc(graphics, x, y, 3.4F, DARK);
                    Ink.disc(graphics, x, y, 2.6F, torn ? RED : tight < SaddleWork.SNUG - 0.03F || tight > SaddleWork.TIGHT + 0.03F ? AMBER : 0xFFE3E7ED);
                    if (tight < SaddleWork.SNUG - 0.03F) { // (it hangs in folds there)
                        for (int n = -1; n <= 1; n++) {
                            Ink.line(graphics, x + n * 5.0F, y + side * 2.0F, x + n * 7.0F, y + side * 9.0F, 1.0F, solid(cover.main(), 0.6F));
                        }
                    }
                } else if (i == next && work.stage() == SaddleWork.TACK) {
                    // The pliers, that have got hold of it.
                    float far = 8.0F - 12.0F * pull;
                    float py = y + side * far;
                    Ink.line(graphics, x - 5, cy + side * half(design, t), x, py, 2.4F, solid(cover.main(), 1.2F));
                    Ink.line(graphics, x + 5, cy + side * half(design, t), x, py, 2.4F, solid(cover.main(), 1.2F));
                    Ink.disc(graphics, x, py, 3.6F, DARK);
                    Ink.disc(graphics, x, py, 2.6F, work.isReady() ? AMBER : 0xFF5A616B);
                    Ink.line(graphics, x, py, x - 6.0F, py - side * 22.0F, 3.0F, 0xFFC9302C);
                    Ink.line(graphics, x, py, x + 6.0F, py - side * 22.0F, 3.0F, 0xFFC9302C);
                }
            }
            // How tight it is.
            float gx = x1 - 46.0F;
            Ink.patch(graphics, gx - 9, top - 1, gx + 9, top - 1, gx + 9, low + 1, gx - 9, low + 1, 0xFF0B0C0E);
            Ink.patch(graphics, gx - 8, top, gx + 8, top, gx + 8, low, gx - 8, low, 0xFF3A414B);
            Ink.patch(graphics, gx - 8, low - SaddleWork.TIGHT * tall, gx + 8, low - SaddleWork.TIGHT * tall, gx + 8, low - SaddleWork.SNUG * tall, gx - 8, low - SaddleWork.SNUG * tall, 0xFF2E8B47);
            Ink.patch(graphics, gx - 8, top, gx + 8, top, gx + 8, low - SaddleWork.TEARS * tall, gx - 8, low - SaddleWork.TEARS * tall, 0xFFB3261E);
            float y = low - Math.min(1.0F, pull) * tall;
            Ink.line(graphics, gx - 13, y, gx + 13, y, 4.0F, DARK);
            Ink.line(graphics, gx - 12, y, gx + 12, y, 2.4F, pull >= SaddleWork.SNUG && pull <= SaddleWork.TIGHT ? 0xFFFFFFFF : AMBER);
        });
        if (screen.isMaking()) {
            int last = next - 1;
            boolean torn = last >= 0 && work.tack(last) >= SaddleWork.TEARS && !work.isReady();
            boolean loose = last >= 0 && !torn && work.tack(last) < SaddleWork.SNUG && !work.isReady();
            boolean right = pull >= SaddleWork.SNUG && pull <= SaddleWork.TIGHT && work.isReady();
            String what = torn ? "tack_torn" : loose ? "tack_loose" : right ? "tack_now" : next == 0 ? "tack" : pull > SaddleWork.TIGHT ? "tack_tight" : "tacking";
            screen.caption(graphics, say("say." + what), x0, x1, y1, torn || pull > SaddleWork.TIGHT + 0.08F ? RED : right ? GREEN : PALE);
        }
    }

    /** Half as wide as the saddle is {@code t} of the way along it, on the screen. */
    private static float half(SaddleDesign design, float t) {
        float end = Math.min(1.0F, Math.min(t, 1.0F - t) / 0.06F);
        return design.wide(t) * 9.0F * (0.6F + 0.4F * Mth.sqrt(end));
    }
}
