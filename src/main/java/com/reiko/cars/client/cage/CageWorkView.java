package com.reiko.cars.client.cage;

import com.reiko.cars.cage.CageDesign;
import com.reiko.cars.cage.CageRoom;
import com.reiko.cars.cage.CageShapes;
import com.reiko.cars.cage.CageWork;
import com.reiko.cars.cage.CageWork.Stage;
import com.reiko.cars.client.chassis.FrameView;
import com.reiko.cars.client.machining.Ink;
import java.util.List;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** What {@link CageWork} looks like: a hydraulic bender from above, a hole saw with a tube in its vise, and the whole cage tacked together, waiting to be welded. */
final class CageWorkView {
    private static final int PALE = 0xFFE8EBEF;
    private static final int MUTED = 0xFF98A1AD;
    private static final int GREEN = 0xFF7BD88F;
    private static final int AMBER = 0xFFFFC83D;
    private static final int RED = 0xFFFF7A6B;
    private static final int RIGHT = 0xFF4FBF6B;
    private static final int DARK = 0xFF15181C;
    /** How far the tube slides on the screen, from one end of its rail to the other; and how far a weld that's pulled as hard as it can moves the top of the cage, in pixels of it. */
    private static final float RAIL = 190.0F;
    private static final float LEANS = 3.4F;

    private final CageDesign design;
    private final CageWork work;
    private final int metal;
    private final FrameView view = new FrameView();
    /** How the bend that was made last came out, and the notch, for as long as it's shown. */
    private int bent;
    private int notched;
    private long shownTill;
    private int x0;
    private int y0;
    private int x1;
    private int y1;

    CageWorkView(CageDesign design, CageWork work) {
        this.design = design;
        this.work = work;
        this.metal = 0xFF000000 | design.metal().light;
        view.look(FrameView.From.FREE);
        view.turn(-8.0F, 2.0F);
    }

    void in(int x0, int y0, int x1, int y1) {
        this.x0 = x0;
        this.y0 = y0;
        this.x1 = x1;
        this.y1 = y1;
        CageRoom room = design.room();
        view.frame(0.0F, room.back, room.wide, room.floor - 1.0F, room.top, 2.0F, x0 + 90, y0 + 16, x1 - 90, y1 - 26);
    }

    /** Where the hand is, 0 to 1, for the mouse being there. */
    float aim(double mouseX, double mouseY) {
        return switch (work.stage()) {
            case SLANT, SAW -> { // (as far over as the mouse is, round the middle of the vise)
                double angle = Math.toDegrees(Math.atan2(mouseX - sawX(), sawY() - mouseY));
                yield mouseY >= sawY() ? mouseX > sawX() ? 1.0F : 0.0F : Mth.clamp((float) angle / CageWork.SLANT, 0.0F, 1.0F);
            }
            case WELD -> {
                int near = -1;
                double best = Double.MAX_VALUE;
                for (int i = 0; i < work.seams.size(); i++) {
                    Vector3f on = seam(i);
                    double far = Math.hypot(on.x - mouseX, on.y - mouseY);
                    if (far < best) {
                        best = far;
                        near = i;
                    }
                }
                yield near < 0 ? 0.5F : work.hand(near);
            }
            default -> Mth.clamp((float) (mouseX - (dieX() - RAIL / 2.0F)) / RAIL, 0.0F, 1.0F);
        };
    }

    /** Where on the screen the joint numbered {@code joint} is. */
    Vector3f seam(int joint) {
        return view.onScreen(leaning(work.seams.get(joint).at()));
    }

    /** Where the mouse goes for the hand to be at {@code hand}: for pictures of it. */
    float[] mouse(float hand) {
        return switch (work.stage()) {
            case SLANT, SAW -> {
                double angle = Math.toRadians(hand * CageWork.SLANT);
                yield new float[] {sawX() + (float) Math.sin(angle) * 60.0F, sawY() - (float) Math.cos(angle) * 60.0F};
            }
            case WELD -> {
                Vector3f on = seam(Mth.clamp((int) (hand * work.seams.size()), 0, work.seams.size() - 1));
                yield new float[] {on.x, on.y};
            }
            default -> new float[] {dieX() - RAIL / 2.0F + hand * RAIL, y1 - 50.0F};
        };
    }

    // ---- all of it ----

    void draw(GuiGraphics graphics, Font font, boolean holding) {
        Stage stage = work.stage();
        if (stage == Stage.OVER) {
            return;
        }
        long now = Util.getMillis();
        if (work.bent() > bent || work.notched() > notched) {
            shownTill = now + 900L;
        }
        boolean showsBend = now < shownTill && work.bent() > 0 && work.notched() == 0;
        boolean showsNotch = now < shownTill && work.notched() > 0;
        bent = work.bent();
        notched = work.notched();
        String says = stage == Stage.SLIDE || stage == Stage.PUMP || showsBend ? bender(graphics, font, holding, showsBend) : stage == Stage.WELD && !showsNotch ? welds(graphics, font, holding) : saw(graphics, font, holding, showsNotch);
        boolean bending = stage == Stage.SLIDE || stage == Stage.PUMP;
        boolean cutting = stage == Stage.SLANT || stage == Stage.SAW;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 400.0F);
        // What there is to do altogether: a mark for every bend, notch and weld.
        int all = work.bends() + work.notches() + work.seams.size();
        int each = Math.min(12, 170 / Math.max(1, all));
        int x = (x0 + x1 - all * each - 12) / 2;
        for (int i = 0; i < all; i++) {
            int weld = i - work.bends() - work.notches();
            boolean did = i < work.bends() ? i < work.bent() : weld < 0 ? i - work.bends() < work.notched() : weld < work.welds();
            boolean is = i == (bending ? work.bent() : cutting ? work.bends() + work.notched() : work.bends() + work.notches() + work.welds());
            graphics.fill(x, y0 + 5, x + each - 2, y0 + 10, 0xFF0D0E10);
            graphics.fill(x + 1, y0 + 6, x + each - 3, y0 + 9, did ? RIGHT : is ? AMBER : 0xFF3A414B);
            x += each + (i == work.bends() - 1 || weld == -1 ? 6 : 0);
        }
        Component heading = CageScreen.say("stage." + (bending ? "bend" : cutting ? "notch" : "weld"));
        Component much = bending ? CageScreen.say("bend.of", Math.min(work.bent() + 1, work.bends()), work.bends()) : cutting ? CageScreen.say("notch.of", Math.min(work.notched() + 1, work.notches()), work.notches())
                : CageScreen.say("weld.of", work.welds(), work.seams.size());
        graphics.drawString(font, heading, x0 + 8, y0 + 4, PALE, true);
        graphics.drawString(font, much, x1 - 8 - font.width(much), y0 + 4, MUTED, true);
        int color = says.endsWith("good") ? GREEN : says.endsWith("bad") ? RED : says.endsWith("more") ? AMBER : PALE;
        List<FormattedCharSequence> lines = font.split(CageScreen.say("say." + says), x1 - x0 - 12);
        int top = y1 - lines.size() * 10 - 4;
        graphics.fill(x0, top, x1, y1, 0xD0101418);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), x0 + (x1 - x0 - font.width(lines.get(i))) / 2, top + 3 + i * 10, color, false);
        }
        graphics.pose().popPose();
    }

    private int metal(float by) {
        return 0xFF000000 | Ink.shade(metal, by);
    }

    /** A tube seen from its side, with the light on the top of it. */
    private void rod(GuiGraphics graphics, float ax, float ay, float bx, float by, float half) {
        float dx = bx - ax;
        float dy = by - ay;
        float long_ = Math.max(0.01F, (float) Math.hypot(dx, dy));
        float nx = -dy / long_;
        float ny = dx / long_;
        if (ny > 0.0F || ny == 0.0F && nx > 0.0F) { // (whichever side's up is where the light is)
            nx = -nx;
            ny = -ny;
        }
        float[] lights = {1.12F, 1.24F, 1.0F, 0.8F, 0.6F, 0.42F};
        for (int i = 0; i < lights.length; i++) {
            float at = half * (1.0F - (i + 0.5F) / lights.length * 2.0F);
            Ink.line(graphics, ax + nx * at, ay + ny * at, bx + nx * at, by + ny * at, half * 2.0F / lights.length + 0.5F, metal(lights[i]));
        }
    }

    private void dial(GuiGraphics graphics, Font font, String wants, float goal, String is, float now, int color) {
        int left = x1 - 100;
        int top = y0 + 24;
        graphics.fill(left, top, x1 - 10, top + 60, 0xFF101317);
        graphics.drawString(font, CageScreen.say(wants), left + 6, top + 6, MUTED, false);
        graphics.drawString(font, CageScreen.say("degrees", Math.round(goal)), left + 6, top + 17, GREEN, false);
        graphics.drawString(font, CageScreen.say(is), left + 6, top + 32, MUTED, false);
        graphics.pose().pushPose();
        graphics.pose().translate(left + 6, top + 43, 0.0F);
        graphics.pose().scale(1.5F, 1.5F, 1.0F);
        graphics.drawString(font, CageScreen.say("degrees", String.format(Locale.ROOT, "%.1f", now)), 0, 0, color, false);
        graphics.pose().popPose();
    }

    // ---- the bender ----

    private float dieX() {
        return (x0 + x1) / 2.0F - 24.0F;
    }

    private float dieY() {
        return (y0 + y1) / 2.0F + 14.0F;
    }

    /** Which way a point on the die is, that far round from where the tube comes on to it at the top. */
    private static float turn(float degrees) {
        return (degrees - 90.0F) * Mth.DEG_TO_RAD;
    }

    private String bender(GuiGraphics graphics, Font font, boolean holding, boolean shown) {
        int which = shown ? work.bent() - 1 : Math.min(work.bent(), work.bends() - 1);
        float goal = work.bend(which);
        boolean pumping = work.stage() == Stage.PUMP && !shown;
        // (Left alone, it springs back a little.)
        float eased = pumping ? Mth.clamp((work.left() - 4) / 10.0F, 0.0F, 1.0F) : 0.0F;
        float now = shown ? goal + work.missed(which) : pumping ? Mth.lerp(eased, work.pumped(), work.springs(work.pumped())) : 0.0F;
        float off = shown || pumping ? work.slip(which) * RAIL : (work.slid() - work.place()) * RAIL;
        float half = 5.0F + design.get(com.reiko.cars.cage.Pick.SIZE) * 0.8F;
        float big = 34.0F;
        float cx = dieX();
        float cy = dieY();
        graphics.drawManaged(() -> {
            // The table, with the degrees on it.
            Ink.disc(graphics, cx, cy, 74.0F, 0xFF20242A);
            Ink.arc(graphics, cx, cy, 72.5F, 74.0F, 0.0F, 1.0F, 0xFF4B535E);
            for (int d = 0; d <= 120; d += 10) {
                float a = turn(d);
                float in = d % 30 == 0 ? 65.0F : 69.0F;
                Ink.line(graphics, cx + Mth.cos(a) * in, cy + Mth.sin(a) * in, cx + Mth.cos(a) * 72.0F, cy + Mth.sin(a) * 72.0F, 1.0F, 0xFF66707C);
            }
            float to = turn(goal);
            for (float by = -1.0F; by <= 1.01F; by += 0.25F) {
                float a = turn(goal + by);
                Ink.line(graphics, cx + Mth.cos(a) * (big + 8.0F), cy + Mth.sin(a) * (big + 8.0F), cx + Mth.cos(a) * 73.0F, cy + Mth.sin(a) * 73.0F, 1.2F, 0x603F8A56);
            }
            Ink.line(graphics, cx + Mth.cos(to) * (big - 16.0F), cy + Mth.sin(to) * (big - 16.0F), cx + Mth.cos(to) * 79.0F, cy + Mth.sin(to) * 79.0F, 1.2F, GREEN);
            // The tube: in from the left over the top of the die, round that, and off straight again.
            float ay = cy - big;
            rod(graphics, x0 - 8.0F, ay, cx, ay, half);
            int steps = Math.max(1, (int) (now / 6.0F));
            for (int i = 0; i < steps && now > 0.5F; i++) {
                float a = turn(now * i / steps);
                float b = turn(now * (i + 1) / steps + 0.6F);
                rod(graphics, cx + Mth.cos(a) * big, cy + Mth.sin(a) * big, cx + Mth.cos(b) * big, cy + Mth.sin(b) * big, half);
            }
            float end = turn(now);
            float ex = cx + Mth.cos(end) * big;
            float ey = cy + Mth.sin(end) * big;
            float wx = -Mth.sin(end);
            float wy = Mth.cos(end);
            float far = 78.0F + off;
            rod(graphics, ex, ey, ex + wx * far, ey + wy * far, half);
            Ink.line(graphics, ex + wx * far, ey + wy * far, ex + wx * (far + 1.0F), ey + wy * (far + 1.0F), half * 2.0F, DARK);
            // The mark on it, where it's to start to bend: that wants to be at the arrow.
            if (now < 0.5F || off < -1.0F) {
                Ink.line(graphics, cx + off, ay - half - 0.5F, cx + off, ay + half + 0.5F, 2.4F, 0xFFE0402E);
            } else if (off > 1.0F) {
                float mx = ex + wx * off;
                float my = ey + wy * off;
                Ink.line(graphics, mx + Mth.cos(end) * (half + 0.5F), my + Mth.sin(end) * (half + 0.5F), mx - Mth.cos(end) * (half + 0.5F), my - Mth.sin(end) * (half + 0.5F), 2.4F, 0xFFE0402E);
            }
            boolean lined = Math.abs(off) < 0.012F * RAIL;
            Ink.patch(graphics, cx - 4.0F, ay - half - 13.0F, cx + 4.0F, ay - half - 13.0F, cx + 0.4F, ay - half - 4.0F, cx - 0.4F, ay - half - 4.0F, pumping || shown ? MUTED : lined ? GREEN : AMBER);
            // The die, and the block that holds the end that stays.
            Ink.disc(graphics, cx, cy, big - half - 0.5F, 0xFF3B4550);
            Ink.disc(graphics, cx, cy, big - half - 3.5F, 0xFF59616C);
            Ink.disc(graphics, cx, cy, 5.0F, 0xFF23272D);
            Ink.patch(graphics, cx - 52.0F, ay - half - 7.0F, cx - 18.0F, ay - half - 7.0F, cx - 18.0F, ay - half, cx - 52.0F, ay - half, 0xFF59616C);
            // The shoe that pulls it round, and the ram behind that.
            float rx = cx + Mth.cos(end) * (big + half + 5.0F) + wx * 9.0F;
            float ry = cy + Mth.sin(end) * (big + half + 5.0F) + wy * 9.0F;
            Ink.line(graphics, cx, cy, rx, ry, 5.0F, 0xFFD87A22);
            Ink.disc(graphics, rx, ry, 5.0F, 0xFF8D949E);
            Ink.disc(graphics, rx, ry, 1.6F, 0xFF23272D);
            // The pump: its handle goes down with a stroke, and comes up again after.
            float px = x0 + 34.0F;
            float py = y1 - 46.0F;
            Ink.patch(graphics, px - 15.0F, py - 22.0F, px + 15.0F, py - 22.0F, px + 17.0F, py + 14.0F, px - 17.0F, py + 14.0F, 0xFFB85F16);
            Ink.patch(graphics, px - 11.0F, py - 18.0F, px + 11.0F, py - 18.0F, px + 12.0F, py - 8.0F, px - 12.0F, py - 8.0F, 0xFF7E3F0E);
            float up = pumping ? holding ? work.stroke() : 1.0F : 1.0F;
            float lift = Mth.lerp(up, 14.0F, -30.0F);
            Ink.line(graphics, px, py - 14.0F, px + 36.0F, py - 14.0F + lift, 3.6F, 0xFF23272D);
            Ink.line(graphics, px + 26.0F, py - 14.0F + lift * 0.72F, px + 37.0F, py - 14.0F + lift * 1.03F, 5.0F, 0xFFC7302A);
            Ink.disc(graphics, px, py - 14.0F, 3.6F, 0xFF8D949E);
        });
        float missed = now - goal;
        int color = shown ? Math.abs(missed) <= 1.2F ? GREEN : missed > 0.0F ? RED : AMBER : PALE;
        dial(graphics, font, "wanted", goal, shown ? "is" : "now", now, color);
        if (shown) {
            return Math.abs(missed) <= 1.2F ? "bend_good" : missed > 0.0F ? "bend_over_bad" : "bend_short_more";
        }
        if (!pumping) {
            return Math.abs(off) < 0.012F * RAIL ? "slide_good" : "slide";
        }
        return work.pumped() <= 0.0F ? "pump" : !holding && work.left() > 4 ? "pump_springs" : work.springs(work.pumped()) >= goal - 1.0F ? "pump_let_good" : holding && work.stroke() <= 0.01F ? "pump_again_more" : "pumping";
    }

    // ---- the saw ----

    private float sawX() {
        return (x0 + x1) / 2.0F - 24.0F;
    }

    private float sawY() {
        return (y0 + y1) / 2.0F + 34.0F;
    }

    private String saw(GuiGraphics graphics, Font font, boolean holding, boolean shown) {
        int which = shown ? work.notched() - 1 : Math.min(work.notched(), work.notches() - 1);
        float goal = work.slant(which);
        boolean cutting = work.stage() == Stage.SAW && !shown;
        float now = shown ? goal + work.tilt(which) : work.slant();
        float cut = shown ? 1.0F : cutting ? work.cut() : 0.0F;
        float half = 9.0F + design.get(com.reiko.cars.cage.Pick.SIZE) * 0.8F;
        float cx = sawX();
        float cy = sawY();
        long time = Util.getMillis();
        // (Grabbing, it jumps.)
        float shake = cutting && work.isPaused() && work.grabs() > 0 && work.press() <= 0.0F && work.cut() > 0.0F ? Mth.sin(time * 0.09F) * 3.0F : 0.0F;
        graphics.drawManaged(() -> {
            // What says how far over it is.
            for (int d = 0; d <= (int) CageWork.SLANT; d += 5) {
                float a = turn(d);
                float in = d % 15 == 0 ? 82.0F : 87.0F;
                Ink.line(graphics, cx + Mth.cos(a) * in, cy + Mth.sin(a) * in, cx + Mth.cos(a) * 92.0F, cy + Mth.sin(a) * 92.0F, 1.0F, 0xFF66707C);
            }
            Ink.arc(graphics, cx, cy, 91.5F, 93.0F, 0.0F, CageWork.SLANT / 360.0F, 0xFF4B535E);
            float to = turn(goal);
            Ink.line(graphics, cx + Mth.cos(to) * 70.0F, cy + Mth.sin(to) * 70.0F, cx + Mth.cos(to) * 100.0F, cy + Mth.sin(to) * 100.0F, 1.4F, GREEN);
            // The tube in the vise, going over to the right; the saw comes from the left.
            float way = turn(now);
            float ux = Mth.cos(way);
            float uy = Mth.sin(way);
            rod(graphics, cx, cy, cx + ux * 84.0F, cy + uy * 84.0F, half);
            Ink.disc(graphics, cx, cy, half + 3.0F, 0xFF59616C);
            Ink.patch(graphics, cx - 26.0F, cy + 2.0F, cx + 26.0F, cy + 2.0F, cx + 32.0F, cy + 24.0F, cx - 32.0F, cy + 24.0F, 0xFF3B4550);
            Ink.disc(graphics, cx, cy, 4.0F, 0xFF23272D);
            float bx = cx + ux * 48.0F;
            float by = cy + uy * 48.0F;
            float r = half + 1.5F;
            float reach = Mth.lerp(cut, -(r + half + 5.0F), 0.0F) + shake;
            if (cut > 0.0F) { // what's gone
                Ink.patch(graphics, bx - half * 2.2F, by - r, bx + Math.min(half * 2.0F, reach + r), by - r, bx + Math.min(half * 2.0F, reach + r), by + r, bx - half * 2.2F, by + r, 0xFF1B1E23);
            }
            Ink.patch(graphics, x0 + 16.0F, by - 17.0F, x0 + 66.0F, by - 17.0F, x0 + 66.0F, by + 17.0F, x0 + 16.0F, by + 17.0F, 0xFFD87A22);
            Ink.patch(graphics, x0 + 20.0F, by - 13.0F, x0 + 62.0F, by - 13.0F, x0 + 62.0F, by - 6.0F, x0 + 20.0F, by - 6.0F, 0xFFF0A052);
            float tip = bx + reach + r;
            Ink.patch(graphics, x0 + 66.0F, by - 4.0F, tip - 26.0F, by - 4.0F, tip - 26.0F, by + 4.0F, x0 + 66.0F, by + 4.0F, 0xFF8D949E);
            Ink.patch(graphics, tip - 26.0F, by - r, tip, by - r, tip, by + r, tip - 26.0F, by + r, 0xFFA8332B);
            boolean turning = cutting && holding;
            for (int i = 0; i < 5; i++) { // (its teeth, and the slots in its side, going past)
                float along = ((i + (turning ? time / 40.0F : 0.0F)) % 5.0F) / 5.0F * 2.0F - 1.0F;
                float ty = by + r * along;
                Ink.line(graphics, tip - 1.0F, ty, tip + 3.0F, ty, 2.0F, 0xFFD9DDE2);
                Ink.line(graphics, tip - 18.0F, ty, tip - 9.0F, ty, 1.8F, 0xFF6E1F1A);
            }
            if (turning && work.press() > 0.2F && !work.isPaused()) {
                for (int i = 0; i < 9; i++) {
                    float t = (time / 260.0F + i * 0.37F) % 1.0F;
                    float a = 2.0F + i * 0.31F;
                    Ink.disc(graphics, tip + Mth.cos(a) * t * 30.0F, by + r * 0.7F + Mth.sin(a) * t * 18.0F + t * t * 22.0F, 1.5F * (1.0F - t) + 0.4F, i % 3 == 0 ? 0xFFFFE08A : 0xFFFFB347);
                }
            }
            // How hard it's being pushed: it bites best in the green.
            float gx = x0 + 18.0F;
            float low = y1 - 34.0F;
            float tall = 58.0F;
            Ink.patch(graphics, gx - 1.0F, low - tall - 1.0F, gx + 11.0F, low - tall - 1.0F, gx + 11.0F, low + 1.0F, gx - 1.0F, low + 1.0F, 0xFF0D0E10);
            bar(graphics, gx, low, tall, 0.0F, CageWork.BITES - 0.2F, 0xFF3A414B);
            bar(graphics, gx, low, tall, CageWork.BITES - 0.2F, CageWork.BITES + 0.2F, 0xFF2F7D46);
            bar(graphics, gx, low, tall, CageWork.BITES + 0.2F, CageWork.GRABS, 0xFF8A6A1F);
            bar(graphics, gx, low, tall, CageWork.GRABS, 1.0F, 0xFF8E2B22);
            float hy = low - tall * (cutting ? work.press() : 0.0F);
            Ink.line(graphics, gx - 4.0F, hy, gx + 14.0F, hy, 2.0F, 0xFFFFFFFF);
        });
        int color = shown ? Math.abs(work.tilt(which)) <= 1.5F ? GREEN : AMBER : PALE;
        dial(graphics, font, "wanted", goal, shown ? "is" : "now", now, color);
        if (cutting || shown) {
            int left = x1 - 100;
            graphics.fill(left, y0 + 90, x1 - 10, y0 + 98, 0xFF0D0E10);
            graphics.fill(left + 1, y0 + 91, left + 1 + Math.round(88 * cut), y0 + 97, cut >= 1.0F ? RIGHT : AMBER);
        }
        if (shown) {
            return Math.abs(work.tilt(which)) <= 1.5F ? "notch_good" : "notch_slant_more";
        }
        if (!cutting) {
            return Math.abs(now - goal) < 1.2F ? "slant_good" : "slant";
        }
        return work.isPaused() && work.grabs() > 0 && work.cut() > 0.0F ? "saw_grab_bad" : work.press() > CageWork.BITES + 0.22F ? "saw_hard_bad" : work.press() > CageWork.BITES - 0.2F ? "sawing_good" : "saw";
    }

    private static void bar(GuiGraphics graphics, float x, float low, float tall, float from, float to, int color) {
        Ink.patch(graphics, x, low - tall * to, x + 10.0F, low - tall * to, x + 10.0F, low - tall * from, x, low - tall * from, color);
    }

    // ---- the welds ----

    /** Where a point is, with how far out of square it's all been pulled. */
    private float[] leaning(float[] at) {
        CageRoom room = design.room();
        float up = Mth.clamp((at[1] - room.floor) / (room.top - room.floor), 0.0F, 1.0F);
        return new float[] {at[0] + work.warpX() * LEANS * up, at[1], at[2] + work.warpZ() * LEANS * up};
    }

    private String welds(GuiGraphics graphics, Font font, boolean holding) {
        view.layer(graphics, 120.0F, to -> {
            for (CageShapes.Path path : CageShapes.paths(design, design.room())) {
                for (int i = 1; i < path.line().size(); i++) {
                    to.tube(leaning(path.line().get(i - 1)), leaning(path.line().get(i)), path.half(), design.metal().light);
                }
            }
        });
        int at = work.welding();
        long time = Util.getMillis();
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 290.0F);
        graphics.drawManaged(() -> {
            for (int i = 0; i < work.seams.size(); i++) {
                Vector3f on = seam(i);
                boolean done = work.isDone(i);
                float much = work.welded(i);
                boolean burnt = done && much >= CageWork.BURNT;
                Ink.disc(graphics, on.x, on.y, 6.4F, DARK);
                Ink.disc(graphics, on.x, on.y, 5.2F, burnt ? 0xFF8A3A22 : done ? 0xFFC6A05E : i == at ? 0xFFFFE08A : 0xFF59616C);
                if (done) {
                    Ink.disc(graphics, on.x, on.y, 2.2F, burnt ? 0xFF090A0B : 0xFFF4E3BD);
                } else if (much > 0.0F || i == at) {
                    // Right round is once; a little more's no harm, and then it burns.
                    int color = much > 1.2F ? RED : much >= 0.94F ? GREEN : AMBER;
                    Ink.arc(graphics, on.x, on.y, 8.0F, 11.5F, 0.0F, 1.0F, 0xFF20242A);
                    Ink.arc(graphics, on.x, on.y, 8.0F, 11.5F, 0.0F, Math.min(1.0F, much), color);
                    if (much > 1.0F) {
                        Ink.arc(graphics, on.x, on.y, 12.5F, 14.0F, 0.0F, Math.min(1.0F, (much - 1.0F) / (CageWork.BURNT - 1.0F)), RED);
                    }
                }
                if (i == at && holding) {
                    float a = much * Mth.TWO_PI - Mth.HALF_PI;
                    float sx = on.x + Mth.cos(a) * 5.0F;
                    float sy = on.y + Mth.sin(a) * 5.0F;
                    Ink.disc(graphics, sx, sy, 5.0F + Mth.sin(time * 0.05F), 0x60BFE4FF);
                    Ink.disc(graphics, sx, sy, 2.4F, 0xFFFFFFFF);
                    for (int k = 0; k < 7; k++) {
                        float t = (time / 240.0F + k * 0.41F) % 1.0F;
                        float b = k * 0.9F + 0.4F;
                        Ink.disc(graphics, sx + Mth.cos(b) * t * 20.0F, sy + Mth.sin(b) * t * 14.0F + t * t * 14.0F, 1.2F * (1.0F - t) + 0.4F, 0xFFFFC36B);
                    }
                }
            }
            // How square it is: the dot's where it's been pulled to.
            float cx = x0 + 44.0F;
            float cy = y1 - 74.0F;
            Ink.disc(graphics, cx, cy, 29.0F, 0xFF101317);
            Ink.arc(graphics, cx, cy, 27.6F, 29.0F, 0.0F, 1.0F, 0xFF4B535E);
            Ink.disc(graphics, cx, cy, 7.0F, 0xFF244B33);
            Ink.line(graphics, cx - 27.0F, cy, cx + 27.0F, cy, 0.8F, 0xFF3A414B);
            Ink.line(graphics, cx, cy - 27.0F, cx, cy + 27.0F, 0.8F, 0xFF3A414B);
            float far = (float) Math.hypot(work.warpX(), work.warpZ());
            float by = Math.min(1.0F, 0.58F / Math.max(0.01F, far)) * 46.0F;
            Ink.disc(graphics, cx + work.warpX() * by, cy + work.warpZ() * by, 4.0F, DARK);
            Ink.disc(graphics, cx + work.warpX() * by, cy + work.warpZ() * by, 3.0F, far < 0.15F ? GREEN : far < 0.4F ? AMBER : RED);
        });
        Component square = CageScreen.say("square");
        graphics.drawString(font, square, x0 + 44 - font.width(square) / 2, y1 - 42, MUTED, false);
        graphics.pose().popPose();
        if (at < 0) {
            return work.welds() == 0 ? "weld" : Math.hypot(work.warpX(), work.warpZ()) > 0.35 ? "weld_pulled_more" : "weld_next";
        }
        float much = work.welded(at);
        return much > 1.2F ? "weld_burns_bad" : much >= 0.94F ? "weld_let_good" : "welding";
    }
}
