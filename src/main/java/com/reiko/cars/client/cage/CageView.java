package com.reiko.cars.client.cage;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.reiko.cars.cage.CageDesign;
import com.reiko.cars.cage.CageDesign.Bar;
import com.reiko.cars.cage.CageDesign.Joint;
import com.reiko.cars.cage.CageDesign.Spot;
import com.reiko.cars.cage.CageRoom;
import com.reiko.cars.cage.CageShapes;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.chassis.FrameView;
import com.reiko.cars.client.custom.CustomLook;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Rust;
import java.util.List;
import java.util.function.IntUnaryOperator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/** A roll cage on a Cage Bench's screen, in the car it's for, with whoever's going to be sat in there; and what of it is under the mouse. */
final class CageView {
    /** What's under the mouse: a joint or a bar (the other's -1); whether it's the one that isn't drawn up but comes with it, on the other side; which piece of the bar; and where, from the cowl. */
    record Hit(int joint, int bar, boolean other, int piece, float[] at) {
        static final Hit NOTHING = new Hit(-1, -1, false, 0, null);

        boolean isSomething() {
            return joint >= 0 || bar >= 0;
        }
    }

    private static final float NEAR_JOINT = 5.0F;
    private static final float NEAR_BAR = 3.5F;
    /** How far in front everything is: the car, whoever's in it, what fades them, and the bars. */
    private static final float BODY = 60.0F;
    private static final float PEOPLE = 106.0F;
    private static final int FADE = 135;
    private static final float BARS = 230.0F;
    private static final int PERSON = 0x7F9BB8;

    final FrameView view = new FrameView();
    /** The car it's shown in, without a cage; and what color that is. */
    private FrameKind frame;
    private Build build;
    private int color;
    @Nullable
    private CageRoom room;
    /** Where a cage goes in it. In a cabin somebody's drawn, that bends one along with the roof and the sides. */
    private FrameKind.Place place;
    private Layout layout;

    private float x0;
    private float y0;
    private float x1;
    private float y1;

    /** Shows it in {@code room}: in {@code car}, if it's that one's; or else in the first there is that has one like it. */
    void in(CageRoom room, @Nullable CustomCar car) {
        if (room == this.room) {
            return;
        }
        this.room = room;
        if (car != null && CageRoom.of(car.frame()) == room) {
            frame = car.frame();
            build = car.build();
            color = car.color();
        } else {
            CarType type = java.util.Arrays.stream(CarType.values()).filter(CarType::isCustom).filter(each -> CageRoom.of(FrameKind.of(each)) == room).findFirst().orElse(CarType.MIDSIZE_FRAME);
            frame = FrameKind.of(type);
            build = Examples.of(type);
            color = 0xC9CED6;
        }
        place = frame.places(PartSlot.ROLL_CAGE.id()).getFirst();
        build = build.without(PartSlot.ROLL_CAGE).without(PartSlot.ROOF_EXTRA).withWork(com.reiko.cars.custom.Metalwork.NONE);
        if (car != null && frame == car.frame() && car.build().work().form().design() != null) {
            // (Drawn up as it was before anybody cut it: a cage is bent along with it when that's done.)
            com.reiko.cars.chassis.FrameDesign design = car.build().work().form().design();
            frame = FrameKind.of(design, frame.type);
            place = frame.places(PartSlot.ROLL_CAGE.id()).getFirst();
            build = build.withWork(com.reiko.cars.custom.Metalwork.of(design, true));
        }
        layout = Layout.of(frame, build);
    }

    /** Whether the car it's shown in is somebody's. */
    boolean isIn(@Nullable CustomCar car) {
        return car != null && car.frame() == frame;
    }

    /** Gets ready to draw in that much of the screen. */
    void frame(float x0, float y0, float x1, float y1) {
        this.x0 = x0;
        this.y0 = y0;
        this.x1 = x1;
        this.y1 = y1;
        float wide = 0.0F;
        float high = 0.0F;
        for (float z : new float[] {room.windshield[0], room.middle, room.back}) {
            wide = Math.max(wide, there(new float[] {room.wide - 1.0F, room.belt, z})[0]);
            high = Math.max(high, there(new float[] {0.0F, room.roof, z})[1]);
        }
        view.frame(there(new float[] {0.0F, room.belt, 0.0F})[2], there(new float[] {0.0F, room.belt, room.back})[2], wide, there(new float[] {0.0F, room.floor, room.middle})[1], high, 4.0F, x0, y0, x1, y1);
    }

    /** Where in the car a place in the cabin is. */
    private float[] there(float[] at) {
        float[] out = place.fitting(at[0], at[1], at[2]);
        out = new float[] {out[0] + place.x(), out[1] + place.y(), out[2] + place.z()};
        out[1] += layout.rise(out[2]); // (one on tall springs has its cabin up in the air)
        return out;
    }

    /** And the other way about: what place in the cabin that is. */
    private float[] back(float[] at) {
        float[] out = {at[0], at[1], at[2] - frame.cowl};
        for (int i = 0; i < 16; i++) { // (nothing's bent so far that this doesn't end up at it)
            float[] now = there(out);
            for (int k = 0; k < 3; k++) {
                out[k] += at[k] - now[k];
            }
        }
        return out;
    }

    private boolean isBent() {
        return place.bend() != null;
    }

    Vector3f onScreen(float[] at) {
        return view.onScreen(there(at));
    }

    /** What place in the cabin's under the mouse, as far away as {@code through}. */
    float[] under(double mouseX, double mouseY, float[] through) {
        return back(view.under(mouseX, mouseY, there(through)));
    }

    // ---- what's under the mouse ----

    static float[] at(CageDesign design, CageRoom room, Spot spot) {
        return room.at(design.joints.get(spot.joint()), spot.left());
    }

    Hit at(CageDesign design, double mouseX, double mouseY) {
        if (mouseX < x0 || mouseY < y0 || mouseX >= x1 || mouseY >= y1) {
            return Hit.NOTHING;
        }
        boolean side = view.from == FrameView.From.SIDE;
        Hit out = Hit.NOTHING;
        float best = Float.MAX_VALUE;
        for (int i = 0; i < design.bars.size(); i++) {
            Bar bar = design.bars.get(i);
            for (Bar one : design.isPair(bar) ? List.of(bar, bar.other()) : List.of(bar)) {
                for (Spot spot : one.spots()) {
                    float[] at = at(design, room, spot);
                    Vector3f on = onScreen(at);
                    float far = (float) Math.hypot(on.x - mouseX, on.y - mouseY);
                    // (Of two in one place, the nearer one: from its side, that's the car's right.)
                    float worse = far - (side ? at[0] * 0.05F : on.z * 0.004F);
                    if (far < NEAR_JOINT && worse < best) {
                        best = worse;
                        out = new Hit(spot.joint(), -1, spot.left(), 0, at);
                    }
                }
            }
        }
        return out.isSomething() ? out : bar(design, mouseX, mouseY, -1, -1, NEAR_BAR);
    }

    /** The bar under the mouse, but for {@code but} and any that end at joint {@code joint}. */
    Hit bar(CageDesign design, double mouseX, double mouseY, int but, int joint, float within) {
        boolean side = view.from == FrameView.From.SIDE;
        Hit out = Hit.NOTHING;
        float best = Float.MAX_VALUE;
        for (int i = 0; i < design.bars.size(); i++) {
            Bar bar = design.bars.get(i);
            if (i == but || joint >= 0 && bar.has(joint)) {
                continue;
            }
            float half = design.half(bar.brace()) * view.scale();
            for (Bar one : design.isPair(bar) ? List.of(bar, bar.other()) : List.of(bar)) {
                for (int k = 1; k < one.spots().size(); k++) {
                    float[] a = at(design, room, one.spots().get(k - 1));
                    float[] b = at(design, room, one.spots().get(k));
                    Vector3f p = onScreen(a);
                    Vector3f q = onScreen(b);
                    float dx = q.x - p.x;
                    float dy = q.y - p.y;
                    float long_ = dx * dx + dy * dy;
                    float t = long_ < 0.01F ? 0.0F : Mth.clamp((float) ((mouseX - p.x) * dx + (mouseY - p.y) * dy) / long_, 0.0F, 1.0F);
                    float far = (float) Math.hypot(p.x + dx * t - mouseX, p.y + dy * t - mouseY);
                    float[] at = {Mth.lerp(t, a[0], b[0]), Mth.lerp(t, a[1], b[1]), Mth.lerp(t, a[2], b[2])};
                    float worse = Math.max(0.0F, far - half) - (side ? at[0] * 0.05F : Mth.lerp(t, p.z, q.z) * 0.01F);
                    if (far < Math.max(within, half + 1.0F) && worse < best) {
                        best = worse;
                        out = new Hit(-1, i, one != bar, k, at);
                    }
                }
            }
        }
        return out;
    }

    // ---- drawing ----

    /** The car, and whoever's in it, faded into {@code paper} by {@code fade} (0 to 255). */
    void car(GuiGraphics graphics, int paper, int fade) {
        view.body(graphics, CustomLook.of(frame, build, Rust.CLEAN), build, color, 0.0F, paper, 0);
        view.layer(graphics, PEOPLE, to -> {
            for (int row = 0; row < room.rows.length; row++) {
                float z = room.rows[row];
                if (room.rows[row] >= room.back + 2.0F) {
                    continue; // (they're well behind it)
                }
                for (int side = -1; side <= 1; side += 2) {
                    float x = side * room.out;
                    float[] head = room.heads().getFirst();
                    to.tube(there(new float[] {x, room.seat + 1.4F, z}), there(new float[] {x, room.seat + 9.0F, z + 0.6F}), 1.9F, PERSON);
                    to.tube(there(new float[] {x, head[1] - 1.1F, z + 0.4F}), there(new float[] {x, head[1] + 0.9F, z + 0.4F}), 1.7F, PERSON);
                    for (int leg = -1; leg <= 1; leg += 2) {
                        to.tube(there(new float[] {x + leg * 1.1F, room.seat + 0.9F, z}), there(new float[] {x + leg * 1.2F, room.seat + 1.3F, z - 5.4F}), 0.9F, PERSON);
                    }
                }
            }
        });
        graphics.fill((int) x0, (int) y0, (int) x1, (int) y1, FADE, fade << 24 | paper & 0xFFFFFF);
        graphics.flush();
    }

    /** Its bars, each in the color {@code colors} says. */
    void bars(GuiGraphics graphics, CageDesign design, IntUnaryOperator colors) {
        view.layer(graphics, BARS, to -> {
            for (CageShapes.Path path : CageShapes.paths(design, room)) {
                bar(to, path, colors.applyAsInt(path.bar()), 0.0F);
            }
        });
    }

    private void bar(FrameView.Tubes to, CageShapes.Path path, int color, float more) {
        for (int i = 1; i < path.line().size(); i++) {
            tube(to, path.line().get(i - 1), path.line().get(i), path.half() + more, color);
        }
    }

    /** One that follows the roof and the sides wherever they've been bent. */
    private void tube(FrameView.Tubes to, float[] a, float[] b, float half, int color) {
        int pieces = isBent() ? Math.max(1, Mth.ceil(Math.sqrt(Mth.square(a[0] - b[0]) + Mth.square(a[1] - b[1]) + Mth.square(a[2] - b[2])) / 2.5F)) : 1;
        float[] from = there(a);
        for (int i = 1; i <= pieces; i++) {
            float t = i / (float) pieces;
            float[] next = there(new float[] {Mth.lerp(t, a[0], b[0]), Mth.lerp(t, a[1], b[1]), Mth.lerp(t, a[2], b[2])});
            to.tube(from, next, half, color);
            from = next;
        }
    }

    /** One that's only being thought about, from {@code a} to {@code b}. */
    void maybe(GuiGraphics graphics, float[] a, float[] b, float half, int color) {
        view.layer(graphics, BARS, to -> tube(to, a, b, half, color));
    }

    /** All of it, as it'd be in the car: painted, padded and all. */
    void made(GuiGraphics graphics, CageDesign design) {
        CustomPart part = CageLook.part(design);
        PartMesh mesh = place.fitting(PartMesh.of(part.shape(), room.id));
        PoseStack pose = view.pose(graphics, BARS);
        pose.translate(place.x(), place.y() + layout.rise(there(new float[] {0.0F, room.belt, room.middle})[2]), place.z());
        graphics.flush();
        Lighting.setupForEntityInInventory();
        CageLook.draw(mesh, part.factoryColor(), -1, null, null, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        graphics.flush();
        Lighting.setupFor3DItems();
    }
}
