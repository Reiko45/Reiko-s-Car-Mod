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
        build = build.without(PartSlot.ROLL_CAGE).without(PartSlot.ROOF_EXTRA).withWork(com.reiko.cars.custom.Metalwork.NONE);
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
        view.frame(frame.cowl, frame.cowl + room.back, room.wide - 1.0F, room.floor, room.roof, 4.0F, x0, y0, x1, y1);
    }

    Vector3f onScreen(float[] at) {
        return view.onScreen(at[0], at[1], at[2] + frame.cowl);
    }

    /** What place in the cabin's under the mouse, as far away as {@code through}. */
    float[] under(double mouseX, double mouseY, float[] through) {
        float[] out = view.under(mouseX, mouseY, new float[] {through[0], through[1], through[2] + frame.cowl});
        out[2] -= frame.cowl;
        return out;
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
            float cowl = frame.cowl;
            for (int row = 0; row < room.rows.length; row++) {
                float z = room.rows[row] + cowl;
                if (room.rows[row] >= room.back + 2.0F) {
                    continue; // (they're well behind it)
                }
                for (int side = -1; side <= 1; side += 2) {
                    float x = side * room.out;
                    float[] head = room.heads().getFirst();
                    to.tube(new float[] {x, room.seat + 1.4F, z}, new float[] {x, room.seat + 9.0F, z + 0.6F}, 1.9F, PERSON);
                    to.tube(new float[] {x, head[1] - 1.1F, z + 0.4F}, new float[] {x, head[1] + 0.9F, z + 0.4F}, 1.7F, PERSON);
                    for (int leg = -1; leg <= 1; leg += 2) {
                        to.tube(new float[] {x + leg * 1.1F, room.seat + 0.9F, z}, new float[] {x + leg * 1.2F, room.seat + 1.3F, z - 5.4F}, 0.9F, PERSON);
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
            to.tube(back(path.line().get(i - 1)), back(path.line().get(i)), path.half() + more, color);
        }
    }

    private float[] back(float[] at) {
        return new float[] {at[0], at[1], at[2] + frame.cowl};
    }

    /** One that's only being thought about, from {@code a} to {@code b}. */
    void maybe(GuiGraphics graphics, float[] a, float[] b, float half, int color) {
        view.layer(graphics, BARS, to -> to.tube(back(a), back(b), half, color));
    }

    /** All of it, as it'd be in the car: painted, padded and all. */
    void made(GuiGraphics graphics, CageDesign design) {
        CustomPart part = CageLook.part(design);
        PartMesh mesh = PartMesh.of(part.shape(), room.id);
        PoseStack pose = view.pose(graphics, BARS);
        pose.translate(0.0F, 0.0F, frame.cowl);
        graphics.flush();
        Lighting.setupForEntityInInventory();
        CageLook.draw(mesh, part.factoryColor(), -1, null, null, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        graphics.flush();
        Lighting.setupFor3DItems();
    }
}
