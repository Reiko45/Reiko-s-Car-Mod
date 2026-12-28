package com.reiko.cars.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.construction.ArmGeometry;
import com.reiko.cars.construction.ArmGeometry.Joint;
import com.reiko.cars.construction.Crane;
import com.reiko.cars.construction.Excavator;
import com.reiko.cars.construction.Machine;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * The parts of a construction machine that move. In the model they're bones of their own beside {@code body} and
 * {@code trim}, each pivoting at the pin it turns on and pointing toward -z (its front) from there; a bone whose name
 * ends in {@code _paint} is drawn in the vehicle's colour, like the body, and goes with the bone it's named after:
 *
 * <ul>
 *   <li>{@code under}, {@code under_paint}: the undercarriage of a machine whose cab turns. Everything else turns
 *       on it: the body, the trim, the lights and the arm;</li>
 *   <li>{@code front}, {@code front_paint}: the front half of the wheel loader, which bends in the middle to steer,
 *       with its front wheels and its arms;</li>
 *   <li>the arm: {@code boom}, {@code stick} and {@code bucket}, or {@code arms}, or {@code blade}, or the crane's
 *       {@code fly1} to {@code fly3}, {@code cable} and {@code hook};</li>
 *   <li>{@code cyl_*} and {@code rod_*}: a hydraulic cylinder's barrel and its rod, aimed at each other;</li>
 *   <li>{@code track_l_top}, {@code _bottom}, {@code _front}, {@code _back}, and the same for {@code track_r}: the
 *       links of each track, which run by one link's length and start again;</li>
 *   <li>{@code outrigger_l}, {@code outrigger_r}, {@code jack_l}, {@code jack_r}: the crane's feet.</li>
 * </ul>
 */
final class MachineModel {
    private static final String PAINT = "_paint";
    /** A track link's length in pixels. */
    private static final float LINK = 5.0F;
    /** Where the loader bends, in pixels behind its middle. */
    private static final float BEND = 2.0F;
    /** How far the crane's outriggers slide out, and its feet come down, in pixels. */
    private static final float OUTRIGGER = 13.0F;
    private static final float JACK = 6.0F;

    private final Map<String, ModelPart> parts = new HashMap<>();
    private final boolean cabTurns;
    private final boolean bends;
    /** What stays put, what turns with the cab (or the loader's front half); each in paint and in trim. */
    private final List<ModelPart> fixedPaint = new ArrayList<>();
    private final List<ModelPart> fixedTrim = new ArrayList<>();
    private final List<ModelPart> turnedPaint = new ArrayList<>();
    private final List<ModelPart> turnedTrim = new ArrayList<>();
    private float turn;

    private static final String[] FIXED = {"under", "track_l_top", "track_l_bottom", "track_l_front", "track_l_back", "track_r_top", "track_r_bottom",
            "track_r_front", "track_r_back", "outrigger_l", "outrigger_r", "jack_l", "jack_r"};
    private static final String[] TURNED = {"front", "boom", "stick", "bucket", "arms", "blade", "fly1", "fly2", "fly3", "cable", "hook", "cyl_a", "rod_a",
            "cyl_b", "rod_b", "cyl_c", "rod_c", "link"};

    private MachineModel(ModelPart root) {
        cabTurns = root.hasChild("under");
        bends = root.hasChild("front");
        gather(root, FIXED, fixedPaint, fixedTrim);
        gather(root, TURNED, turnedPaint, turnedTrim);
    }

    /** The machine in {@code root}, or null if it's an ordinary vehicle. */
    @Nullable
    static MachineModel of(ModelPart root) {
        for (String name : TURNED) {
            if (root.hasChild(name)) {
                return new MachineModel(root);
            }
        }
        return null;
    }

    private void gather(ModelPart root, String[] names, List<ModelPart> paint, List<ModelPart> trim) {
        for (String name : names) {
            if (root.hasChild(name + PAINT)) {
                parts.put(name + PAINT, root.getChild(name + PAINT));
                paint.add(root.getChild(name + PAINT));
            }
            if (root.hasChild(name)) {
                parts.put(name, root.getChild(name));
                trim.add(root.getChild(name));
            }
        }
    }

    // ---- drawing ----

    /** Whether the cab (the body, trim and lights) turns with the arm. */
    boolean cabTurns() {
        return cabTurns;
    }

    /** Whether the front wheels turn with the front half. */
    boolean bends() {
        return bends;
    }

    /** Draws something that turns with the arm. */
    void turned(PoseStack poseStack, Runnable draw) {
        if (turn == 0.0F) {
            draw.run();
            return;
        }
        float pivot = bends ? BEND / 16.0F : 0.0F;
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, pivot);
        poseStack.mulPose(Axis.YP.rotation(turn));
        poseStack.translate(0.0F, 0.0F, -pivot);
        draw.run();
        poseStack.popPose();
    }

    void render(boolean paint, PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color) {
        for (ModelPart part : paint ? fixedPaint : fixedTrim) {
            part.render(poseStack, consumer, light, overlay, color);
        }
        turned(poseStack, () -> {
            for (ModelPart part : paint ? turnedPaint : turnedTrim) {
                part.render(poseStack, consumer, light, overlay, color);
            }
        });
    }

    // ---- posing ----

    /** Moves everything to where {@code car}'s machine is this frame. */
    void pose(CarEntity car, float partialTick) {
        Machine machine = car.machine();
        if (machine == null) {
            return;
        }
        machine.ready();
        turn = bends ? -car.steerAngle(partialTick) : machine.cabSwing() == 0.0F && !cabTurns ? 0.0F : machine.swing(partialTick) * Mth.DEG_TO_RAD;
        if (parts.containsKey("track_l_top")) {
            track("track_l", machine.track(true, partialTick) * 16.0F, (float) car.carType().wheelRadius() * 16.0F);
            track("track_r", machine.track(false, partialTick) * 16.0F, (float) car.carType().wheelRadius() * 16.0F);
        }
        switch (car.carType()) {
            case EXCAVATOR -> {
                ArmGeometry.Digger arm = ((Excavator) machine).arm(partialTick);
                place("boom", arm.boom());
                place("stick", arm.stick());
                place("bucket", arm.bucket());
                cylinder("a", new Joint(21.0, 22.5, 0.0), arm.boom().at(35.0, -1.5));
                cylinder("b", arm.boom().at(40.0, 18.0), arm.stick().at(-9.0, 4.5));
                cylinder("c", arm.stick().at(6.0, 7.5), arm.bucket().at(-1.0, 7.0));
            }
            case BULLDOZER -> {
                Joint blade = ArmGeometry.blade(machine.height(partialTick));
                place("blade", blade);
                cylinder("a", new Joint(22.0, 36.0, 0.0), blade.at(40.0, 6.0));
            }
            case WHEEL_LOADER -> {
                ArmGeometry.Loader loader = ArmGeometry.loader(machine.height(partialTick), machine.curl(partialTick));
                place("arms", loader.arms());
                place("bucket", loader.bucket());
                cylinder("a", new Joint(4.0, 20.0, 0.0), loader.arms().at(30.0, -2.5));
                cylinder("b", new Joint(20.0, 42.0, 0.0), loader.bucket().at(-1.0, 11.0));
            }
            case CRANE -> {
                ArmGeometry.Crane crane = ((Crane) machine).boom(partialTick);
                Joint boom = crane.boom();
                place("boom", boom);
                double out = (crane.length() - ArmGeometry.CRANE_SHORT) / 3.0;
                place("fly1", boom.at(out, 0.0));
                place("fly2", boom.at(out * 2.0, 0.0));
                place("fly3", boom.at(out * 3.0, 0.0));
                cylinder("a", new Joint(-2.0, 27.0, 0.0), boom.at(44.0, -4.0));
                Joint tip = crane.tip();
                double hook = Math.min(machine.height(partialTick) * 16.0, tip.up() - 2.0);
                place("hook", new Joint(tip.out(), hook, 0.0));
                ModelPart cable = parts.get("cable");
                if (cable != null) {
                    place("cable", new Joint(tip.out(), tip.up(), 0.0));
                    cable.yScale = (float) (tip.up() - hook) / 16.0F;
                }
                float set = Mth.clamp(machine.curl(partialTick), 0.0F, 1.0F);
                float slide = Math.min(1.0F, set * 2.0F) * OUTRIGGER;
                float down = Math.max(0.0F, set * 2.0F - 1.0F) * JACK;
                shift("outrigger_l", slide, 0.0F);
                shift("jack_l", slide, down);
                shift("outrigger_r", -slide, 0.0F);
                shift("jack_r", -slide, down);
            }
            default -> {
            }
        }
    }

    /** Back to how it's drawn in the model file: folded away. */
    void rest() {
        turn = 0.0F;
        for (ModelPart part : parts.values()) {
            part.resetPose();
        }
    }

    /** Puts a part (and its paint) at its pin, pointing the way it does. */
    private void place(String name, Joint joint) {
        for (String each : new String[] {name, name + PAINT}) {
            ModelPart part = parts.get(each);
            if (part != null) {
                part.z = (float) -joint.out();
                part.y = (float) (24.0 - joint.up());
                part.xRot = (float) -joint.angle();
            }
        }
    }

    /** A hydraulic cylinder from {@code foot} to {@code end}: the barrel at its foot, and the rod in it from the far end. */
    private void cylinder(String name, Joint foot, Joint end) {
        place("cyl_" + name, foot.toward(end));
        place("rod_" + name, end.toward(foot));
    }

    private void shift(String name, float left, float down) {
        ModelPart part = parts.get(name);
        if (part != null) {
            part.x = part.getInitialPose().x + left;
            part.y = part.getInitialPose().y + down;
        }
    }

    private void track(String name, float run, float radius) {
        float link = Mth.positiveModulo(run, LINK);
        slide(name + "_top", -link);
        slide(name + "_bottom", link);
        // As many whole links go round each end as fit there.
        float step = Mth.PI / Math.round(Mth.PI * radius / LINK);
        for (String end : new String[] {"_front", "_back"}) {
            ModelPart part = parts.get(name + end);
            if (part != null) {
                part.xRot = link / LINK * step;
            }
        }
    }

    private void slide(String name, float back) {
        ModelPart part = parts.get(name);
        if (part != null) {
            part.z = part.getInitialPose().z + back;
        }
    }

    /** Moves {@code poseStack} to a part, to draw something on it: the load in a bucket. Turn it first (see {@link #turned}). */
    boolean to(String name, PoseStack poseStack) {
        ModelPart part = parts.get(name);
        if (part == null) {
            return false;
        }
        part.translateAndRotate(poseStack);
        return true;
    }
}
