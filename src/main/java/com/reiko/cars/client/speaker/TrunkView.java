package com.reiko.cars.client.speaker;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Trunk;
import com.reiko.cars.speaker.BoxChoice;
import com.reiko.cars.speaker.BoxDesign;
import com.reiko.cars.speaker.BoxShapes;
import com.reiko.cars.speaker.BoxThing;
import com.reiko.cars.speaker.BoxTuning;
import com.reiko.cars.speaker.Woofer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * A trunk cut open, twice: down the middle, seen from its side with the seats to the left; and across, seen from behind. The speaker box that's being drawn up is in both, and
 * so is an amplifier next to it. From the side, what's as wide as the box in the car's back is in its way; from behind, what's as far along as that. The cars standing round
 * the bench come first, and then every frame there is with every back that goes on it.
 */
final class TrunkView {
    /** How far from the bench a car can be, in blocks. */
    private static final double NEAR = 12.0;
    private static final int GREEN = 0xFF7BD88F;
    private static final int AMBER = 0xFFFFC83D;
    private static final int RED = 0xFFFF8272;
    private static final int BLUE = 0xFF6FC3F2;
    private static final int PALE = 0xFFE8EBEF;

    /** Something with a trunk. */
    private record Subject(FrameKind frame, Build build, Component name, boolean isHere) {
    }

    private final List<Subject> all = new ArrayList<>();
    private int which;

    /** How much room there is between the two, on the screen. */
    private static final float BETWEEN = 14.0F;

    /** What's in the way, as rows of blocks: which row, and from which to which; from the side, and from behind (going out from the middle). And what that's all for. */
    private final List<int[]> rows = new ArrayList<>();
    private final List<int[]> across = new ArrayList<>();
    private int drawn = -1;

    private float x0;
    private float y0;
    private float scale = 1.0F;
    /** From behind: where its middle is, and how far out it goes. */
    private float middle;
    private float reach = 1.0F;
    private float[] outline = {0.0F, 1.0F, 0.0F, 1.0F};

    TrunkView(Level level, BlockPos pos) {
        level.getEntitiesOfClass(CustomCar.class, new AABB(pos).inflate(NEAR)).stream().filter(car -> car.build().part(PartSlot.REAR_BODY) != null && Trunk.isThere(car.frame(), car.build().part(PartSlot.REAR_BODY)))
                .sorted(Comparator.comparingDouble(car -> car.distanceToSqr(pos.getCenter()))).forEach(car -> all.add(new Subject(car.frame(), car.build(), car.getDisplayName(), true)));
        for (CarType type : CarType.values()) {
            if (!type.isCustom() || type.isBike()) {
                continue;
            }
            FrameKind frame = FrameKind.of(type);
            for (CustomPart rear : CustomParts.ALL) {
                if (frame.takes(PartSlot.REAR_BODY, rear) && Trunk.isThere(frame, rear)) {
                    all.add(new Subject(frame, Build.EMPTY.with(PartSlot.REAR_BODY, Fitted.tight(rear)), BoxScreen.say("trunk.frame", Component.translatable("item.reikocars." + type.id()), rear.displayName()), false));
                }
            }
        }
    }

    private Subject now() {
        return all.get(which);
    }

    /** What it's the trunk of. */
    Component name() {
        return now().name;
    }

    boolean isHere() {
        return now().isHere;
    }

    void next(int by) {
        which = Math.floorMod(which + by, all.size());
    }

    /** Turns to a frame with {@code rear} on it. (For pictures.) */
    void show(CarType type, String rear) {
        for (int i = 0; i < all.size(); i++) {
            if (!all.get(i).isHere && all.get(i).frame.type == type && all.get(i).build.part(PartSlot.REAR_BODY).id().equals(rear)) {
                which = i;
            }
        }
    }

    /** The biggest there's room for, that still plays the same notes, with smaller speakers if it has to; or null if there's no room for anything like it. */
    @Nullable
    BoxDesign fitted(BoxDesign design) {
        BoxDesign out = Trunk.fitted(now().frame, now().build, design);
        return out == null || design.kind() == BoxTuning.SEALED ? out : out.tuned(design.tuning().tuned);
    }

    /** How well {@code design} goes in there, as the end of a language key. */
    String fits(BoxDesign design) {
        return Trunk.spot(now().frame, now().build, design) == null ? "no" : Trunk.leavesRoom(now().frame, now().build, design) ? "yes" : "no_amplifier";
    }

    // ---- where it is on the screen ----

    void frame(float x0, float y0, float x1, float y1) {
        Trunk trunk = Trunk.of(now().frame, now().build);
        outline = trunk.outline();
        reach = trunk.reach() * Trunk.CELL;
        float across = outline[3] - outline[2] + reach * 2.0F;
        scale = Math.min((x1 - x0 - BETWEEN) / across, (y1 - y0) / (outline[1] - outline[0]));
        this.x0 = (x0 + x1 - across * scale - BETWEEN) / 2.0F;
        this.y0 = y1 - Math.max(0.0F, (y1 - y0 - (outline[1] - outline[0]) * scale) / 2.0F);
        this.middle = this.x0 + (outline[3] - outline[2] + reach) * scale + BETWEEN;
    }

    private float x(float z) {
        return x0 + (z - outline[2]) * scale;
    }

    private float y(float y) {
        return y0 - (y - outline[0]) * scale;
    }

    /** Where it stands: if it won't go in, down on the floor against the back of it. */
    private float[] spot(BoxDesign design) {
        Trunk.Spot spot = Trunk.spot(now().frame, now().build, design);
        return spot != null ? new float[] {spot.y(), spot.z()} : new float[] {outline[0] + 3.0F * Trunk.CELL, outline[3] - design.deep() - Trunk.CELL};
    }

    /** Where the corners are that it's made bigger and smaller by: at the top on the seats' side, or on the right from behind. */
    float[] corner(BoxDesign design, boolean behind) {
        float[] spot = spot(design);
        return new float[] {behind ? middle + design.wide() / 2.0F * scale : x(spot[1]), y(spot[0] + design.tall())};
    }

    /** {@code design} with one of those pulled so far over the screen. */
    BoxDesign pulled(BoxDesign design, boolean behind, double right, double down) {
        float step = 2.0F * BoxDesign.PIXELS * scale;
        BoxDesign out = design.with(BoxChoice.TALL, design.get(BoxChoice.TALL) - (int) Math.round(down / step));
        return behind ? out.with(BoxChoice.WIDE, design.get(BoxChoice.WIDE) + (int) Math.round(right * 2.0 / step)) : out.with(BoxChoice.DEEP, design.get(BoxChoice.DEEP) - (int) Math.round(right / step));
    }

    // ---- drawing it ----

    /** What's in the way, seen from the side and from behind. */
    private void look(Trunk trunk, BoxDesign design, float[] spot) {
        int key = java.util.Objects.hash(which, design.get(BoxChoice.WIDE), design.get(BoxChoice.DEEP), spot[1]);
        if (drawn == key) {
            return;
        }
        drawn = key;
        rows.clear();
        across.clear();
        for (int y = 0; y < trunk.rows(); y++) {
            int at = y;
            runs(rows, y, trunk.columns(), z -> trunk.isSolid(at, z, design.wide() / 2.0F));
            runs(across, y, trunk.reach(), x -> trunk.isSolid(x, at, spot[1], spot[1] + design.deep()));
        }
    }

    private static void runs(List<int[]> out, int y, int most, java.util.function.IntPredicate solid) {
        int from = -1;
        for (int i = 0; i <= most; i++) {
            boolean here = i < most && solid.test(i);
            if (here && from < 0) {
                from = i;
            } else if (!here && from >= 0) {
                out.add(new int[] {y, from, i});
                from = -1;
            }
        }
    }

    /** {@code held}'s the corner that has hold of the mouse or is under it: 0 for the one on the seats' side, 1 for the one from behind, -1 for neither. */
    void draw(GuiGraphics graphics, Font font, BoxDesign design, int held) {
        Trunk trunk = Trunk.of(now().frame, now().build);
        float[] spot = spot(design);
        look(trunk, design, spot);
        float cell = Trunk.CELL * scale;
        String fits = fits(design);
        Trunk.Block amp = fits.equals("yes") ? Trunk.amplifier(now().frame, now().build, design) : null;
        graphics.drawManaged(() -> {
            Ink.patch(graphics, x(outline[2]), y(outline[1]), x(outline[3]), y(outline[1]), x(outline[3]), y(outline[0]), x(outline[2]), y(outline[0]), 0x18FFFFFF);
            Ink.patch(graphics, middle - reach * scale, y(outline[1]), middle + reach * scale, y(outline[1]), middle + reach * scale, y(outline[0]), middle - reach * scale, y(outline[0]), 0x18FFFFFF);
            for (int[] row : rows) {
                block(graphics, x0 + row[1] * cell, x0 + row[2] * cell, y0 - row[0] * cell, cell);
            }
            for (int[] row : across) {
                block(graphics, middle + row[1] * cell, middle + row[2] * cell, y0 - row[0] * cell, cell);
                block(graphics, middle - row[2] * cell, middle - row[1] * cell, y0 - row[0] * cell, cell);
            }
            if (amp != null) {
                rectangle(graphics, x(amp.z0()), y(amp.y1()), x(amp.z1()), y(amp.y0()));
                if (amp.y0() > spot[0] + design.tall() - 0.1F || Math.max(amp.x0(), -amp.x1()) > design.wide() / 2.0F - 0.1F || amp.z0() > spot[1] + design.deep() - 0.1F) { // (or the box is in front of it)
                    rectangle(graphics, middle + amp.x0() * scale, y(amp.y1()), middle + amp.x1() * scale, y(amp.y0()));
                }
            }
            box(graphics, design, held == 0);
            behind(graphics, design, spot, !fits.equals("no"), held == 1);
        });
        int under = Math.round(y(outline[0])) + 2;
        graphics.drawString(font, BoxScreen.say("trunk.seats"), Math.round(x(outline[2])) + 1, under, 0xFFB9C0C9, false);
        Component back = BoxScreen.say("trunk.back");
        graphics.drawString(font, back, Math.round(x(outline[3])) - font.width(back), under, 0xFFB9C0C9, false);
        Component behind = BoxScreen.say("trunk.behind");
        graphics.drawString(font, behind, Math.round(middle) - font.width(behind) / 2, under, 0xFFB9C0C9, false);
        Component says = BoxScreen.say("trunk.fits." + fits);
        int color = fits.equals("yes") ? GREEN : fits.equals("no") ? RED : AMBER;
        graphics.drawString(font, says, Math.round((x(outline[2]) + middle + reach * scale) / 2.0F) - font.width(says) / 2, under + 10, color, true);
    }

    private static void block(GuiGraphics graphics, float left, float right, float low, float cell) {
        Ink.patch(graphics, left, low - cell, right, low - cell, right, low + 0.3F, left, low + 0.3F, 0xFF2B3139);
    }

    /** An amplifier: a blue block with a dark edge to it. */
    private static void rectangle(GuiGraphics graphics, float left, float top, float right, float low) {
        Ink.patch(graphics, left - 0.6F, top - 0.6F, right + 0.6F, top - 0.6F, right + 0.6F, low + 0.6F, left - 0.6F, low + 0.6F, 0xFF15181C);
        Ink.patch(graphics, left, top, right, top, right, low, left, low, BLUE);
    }

    /** The box from behind, which is where most look: its front, and everything on it. */
    private void behind(GuiGraphics graphics, BoxDesign design, float[] spot, boolean fits, boolean held) {
        float left = middle - design.wide() / 2.0F * scale;
        float right = middle + design.wide() / 2.0F * scale;
        float low = y(spot[0]);
        float top = y(spot[0] + design.tall());
        int cover = 0xFF000000 | (design.get(BoxChoice.COVER) == BoxChoice.BARE ? design.wood().rgb & 0xFFFFFF : design.color(BoxChoice.COLOR).rgb & 0xFFFFFF);
        Ink.patch(graphics, left, top, right, top, right, low, left, low, fits ? 0xFFC4CAD2 : 0xFFB3261E);
        Ink.patch(graphics, left + 0.8F, top + 0.8F, right - 0.8F, top + 0.8F, right - 0.8F, low - 0.8F, left + 0.8F, low - 0.8F, fits ? cover : 0xFF401512);
        if (!design.isUp()) {
            float high = (low - top) / design.faceHigh();
            for (BoxThing thing : design.things()) {
                float x = middle + thing.x() * BoxDesign.PIXELS * scale;
                float y = low - thing.y() * high;
                float[] half = thing.half(design);
                float w = half[0] * BoxDesign.PIXELS * scale;
                float h = half[1] * high;
                switch (thing.kind()) {
                    case CONE, TWEETER -> {
                        Ink.disc(graphics, x, y, w, 0xFFC4CAD2);
                        Ink.disc(graphics, x, y, w * 0.86F, 0xFF000000 | design.color(BoxChoice.CONE_COLOR).rgb & 0xFFFFFF);
                        Ink.disc(graphics, x, y, w * 0.36F, 0xFF000000 | design.color(BoxChoice.CAP_COLOR).rgb & 0xFFFFFF);
                    }
                    case PORT -> {
                        if (thing.kind().isRound(design)) {
                            Ink.disc(graphics, x, y, w, 0xFF000000 | design.color(BoxChoice.PORT_COLOR).rgb & 0xFFFFFF);
                            Ink.disc(graphics, x, y, w * 0.84F, 0xFF0C0E11);
                        } else {
                            Ink.patch(graphics, x - w, y - h, x + w, y - h, x + w, y + h, x - w, y + h, 0xFF0C0E11);
                        }
                    }
                    case LETTERS -> Ink.patch(graphics, x - w, y - h, x + w, y - h, x + w, y + h, x - w, y + h, 0xFF000000 | design.color(BoxChoice.INK).rgb & 0xFFFFFF);
                }
            }
        }
        knob(graphics, right, top, held);
    }

    private static void knob(GuiGraphics graphics, float x, float y, boolean held) {
        Ink.disc(graphics, x, y, held ? 4.6F : 3.4F, 0xFF15181C);
        Ink.disc(graphics, x, y, held ? 3.6F : 2.4F, held ? AMBER : PALE);
    }

    private void box(GuiGraphics graphics, BoxDesign design, boolean held) {
        float[] spot = spot(design);
        boolean fits = !fits(design).equals("no");
        float left = x(spot[1]);
        float low = y(spot[0]);
        float right = x(spot[1] + design.deep());
        float topRight = x(spot[1] + design.deep() - design.slant());
        float top = y(spot[0] + design.tall());
        int wood = 0xFF000000 | design.wood().rgb;
        Ink.patch(graphics, left, top, topRight, top, right, low, left, low, fits ? Ink.shade(wood, 0.9F) : 0xB0B3261E);
        float in = Math.max(1.0F, design.wall() * BoxDesign.PIXELS * scale);
        Ink.patch(graphics, left + in, top + in, topRight - in, top + in, right - in, low - in, left + in, low - in, fits ? 0xFF14171B : 0xC0401512);
        // Its speakers, cut through as well: a frame, a cone that goes in, and a magnet on the back of it.
        BoxShapes.Plane face = BoxShapes.face(design);
        float inset = BoxShapes.inset(design);
        float half = half(design);
        for (BoxThing thing : design.things()) {
            if (thing.kind() != BoxThing.Kind.CONE) {
                continue;
            }
            float up = thing.y() * BoxDesign.PIXELS;
            float deep = design.model().deep(design.get(BoxChoice.SIZE)) * BoxDesign.PIXELS;
            float[] a = at(face.at(0.0F, up - half, -inset), spot);
            float[] b = at(face.at(0.0F, up + half, -inset), spot);
            float[] c = at(face.at(0.0F, up + half * 0.36F, -inset - deep * 0.62F), spot);
            float[] d = at(face.at(0.0F, up - half * 0.36F, -inset - deep * 0.62F), spot);
            Ink.patch(graphics, a[0], a[1], b[0], b[1], c[0], c[1], d[0], d[1], 0xFF59616B);
            float[] e = at(face.at(0.0F, up + half * 0.5F, -inset - deep * 0.6F), spot);
            float[] f = at(face.at(0.0F, up + half * 0.5F, -inset - deep), spot);
            float[] g = at(face.at(0.0F, up - half * 0.5F, -inset - deep), spot);
            float[] h = at(face.at(0.0F, up - half * 0.5F, -inset - deep * 0.6F), spot);
            Ink.patch(graphics, e[0], e[1], f[0], f[1], g[0], g[1], h[0], h[1], 0xFF2D3239);
            Ink.line(graphics, a[0], a[1], b[0], b[1], 1.6F, 0xFFC4CAD2);
        }
        knob(graphics, left, top, held);
    }

    private static float half(BoxDesign design) {
        return Woofer.across(design.get(BoxChoice.SIZE)) * BoxDesign.PIXELS / 2.0F;
    }

    /** A point of the box, on the screen. */
    private float[] at(float[] point, float[] spot) {
        return new float[] {x(spot[1] + point[2]), y(spot[0] + point[1])};
    }
}
