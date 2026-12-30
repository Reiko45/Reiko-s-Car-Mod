package com.reiko.cars.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.client.paint.PaintShine;
import com.reiko.cars.client.wrap.WrapMap;
import com.reiko.cars.client.wrap.WrapSkin;
import com.reiko.cars.client.wrap.WrapSkins;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.Nullable;

/**
 * A car or motorcycle model baked from one of the Blockbench layer definitions ({@link SedanModel} and the rest).
 * Every model has the same bones, so one class draws them all:
 *
 * <ul>
 *   <li>{@code body}: the paintwork, drawn tinted with the car's colour (paint it light grey in the texture);</li>
 *   <li>{@code trim}: glass, seats, bumpers, grille and the like, drawn as they are (glass may be see-through);</li>
 *   <li>{@code lights}: head- and taillights, drawn at full brightness while the engine runs;</li>
 *   <li>{@code wheel_fl}, {@code wheel_fr}, {@code wheel_rl}, {@code wheel_rr}: each pivoting on its axle, so
 *       they can roll, and the front pair can steer.</li>
 *   <li>{@code wheel_rl2}, {@code wheel_rr2}, if the model has them: a second rear axle (the semi's), rolling with
 *       the first.</li>
 * </ul>
 *
 * <p>{@code signal_l} and {@code signal_r} are amber copies of each side's turn lamps, a shade bigger, drawn glowing
 * only while that side blinks.
 *
 * <p>The work vehicles have more, each optional: {@code beacon_a} and {@code beacon_b}, emergency lights that flash
 * in turn while the siren's on; {@code bed}, the dump truck's bed, pivoting at its hinge to tip; and
 * {@code drum_mount}, holding the mixer's {@code drum}, which turns about its own z axis; and {@code ladder}, the fire
 * truck's aerial ladder, pivoting at its foot to swing up, with {@code ladder_fly1} to {@code ladder_fly4} nested in it,
 * each sliding out of the one before (toward -z, its tip); and {@code screed}, the road paver's screed, let down a
 * little while it paves (its beacons flash then too).
 *
 * <p>The construction machines have arms, blades, tracks and turning cabs: see {@link MachineModel}.
 *
 * <p>A motorcycle has no right-hand wheels: {@code wheel_fl} is its front wheel and {@code wheel_rl} its back one.
 * Its front wheel sits inside a {@code fork} bone, with the forks and handlebars, and the whole fork steers.
 */
public class CarModel {
    private final ModelPart body;
    private final ModelPart trim;
    @Nullable
    private final ModelPart lights;
    /** Front left, front right, rear left, rear right; a motorcycle's right-hand ones are null. */
    private final ModelPart[] wheels;
    /** The second rear axle's wheels, left and right, if there's one: they count as the rear wheels' twins. */
    private final ModelPart[] twins;
    /** A motorcycle's steering fork, which holds its front wheel; null for a car. */
    @Nullable
    private final ModelPart fork;
    /** Whether its wheels are anywhere but where they were made. */
    private boolean dropped;
    /** What steers: the fork, or a car's two front wheels. */
    private final List<ModelPart> steered = new ArrayList<>();
    @Nullable
    private final ModelPart signalLeft;
    @Nullable
    private final ModelPart signalRight;
    @Nullable
    private final ModelPart beaconA;
    @Nullable
    private final ModelPart beaconB;
    @Nullable
    private final ModelPart bed;
    @Nullable
    private final ModelPart drumMount;
    @Nullable
    private final ModelPart drum;
    @Nullable
    private final ModelPart ladder;
    /** The ladder's fly sections, the base section's first. */
    private final List<ModelPart> flies = new ArrayList<>();
    @Nullable
    private final ModelPart screed;
    /** A ready-made car's hood, its paint and the rest of it, hinged at the back; and its axles, which can be swapped. Null if it has none. */
    @Nullable
    private final ModelPart hood;
    @Nullable
    private final ModelPart hoodTrim;
    @Nullable
    private final ModelPart frontAxle;
    @Nullable
    private final ModelPart rearAxle;
    private final List<ModelPart> details;
    /** What its paint's finish does to it. */
    public final PaintShine shine = new PaintShine();
    /** The wraps players have drawn for cars of its shape; null if it takes none. */
    @Nullable
    public WrapSkins wraps;
    private boolean near = true;
    /** A construction machine's moving parts, or null for anything else. */
    @Nullable
    private final MachineModel machine;

    public CarModel(ModelPart root) {
        this.details = details(root);
        this.machine = MachineModel.of(root);
        this.body = root.getChild("body");
        this.trim = root.getChild("trim");
        this.lights = root.hasChild("lights") ? root.getChild("lights") : null;
        this.fork = root.hasChild("fork") ? root.getChild("fork") : null;
        ModelPart front = fork != null ? fork.getChild("wheel_fl") : root.getChild("wheel_fl");
        this.wheels = new ModelPart[] {front, child(root, "wheel_fr"), root.getChild("wheel_rl"), child(root, "wheel_rr")};
        this.twins = root.hasChild("wheel_rl2")
                ? new ModelPart[] {root.getChild("wheel_rl2"), root.getChild("wheel_rr2")}
                : new ModelPart[0];
        this.signalLeft = child(root, "signal_l");
        this.signalRight = child(root, "signal_r");
        this.beaconA = child(root, "beacon_a");
        this.beaconB = child(root, "beacon_b");
        this.bed = child(root, "bed");
        this.drumMount = child(root, "drum_mount");
        this.drum = drumMount != null && drumMount.hasChild("drum") ? drumMount.getChild("drum") : null;
        this.ladder = child(root, "ladder");
        this.screed = child(root, "screed");
        this.hood = child(body, "hood");
        this.hoodTrim = child(trim, "hood_trim");
        this.frontAxle = child(trim, "axle_front");
        this.rearAxle = child(trim, "axle_rear");
        for (ModelPart part = ladder; part != null && part.hasChild("ladder_fly" + (flies.size() + 1)); ) {
            part = part.getChild("ladder_fly" + (flies.size() + 1));
            flies.add(part);
        }
        if (fork != null) {
            steered.add(fork);
        } else {
            steered.add(wheels[0]);
            steered.add(wheels[1]);
        }
    }

    /** For one that isn't made of bones at all, and draws everything itself: a custom car's (see {@code client.custom.CustomCarModel}). */
    protected CarModel() {
        this.details = List.of();
        this.machine = null;
        this.body = null;
        this.trim = null;
        this.lights = null;
        this.fork = null;
        this.wheels = new ModelPart[0];
        this.twins = new ModelPart[0];
        this.signalLeft = null;
        this.signalRight = null;
        this.beaconA = null;
        this.beaconB = null;
        this.bed = null;
        this.drumMount = null;
        this.drum = null;
        this.ladder = null;
        this.screed = null;
        this.hood = null;
        this.hoodTrim = null;
        this.frontAxle = null;
        this.rearAxle = null;
    }

    /** The {@code detail} parts anywhere in a model: what's too small to see from far away. */
    static List<ModelPart> details(ModelPart root) {
        return root.getAllParts().filter(part -> part.hasChild("detail")).map(part -> part.getChild("detail")).toList();
    }

    /** Whether to draw the small parts too: they're about half of a model's faces, and lost to the eye from far away. */
    public void showDetail(boolean near) {
        this.near = near;
        for (ModelPart part : details) {
            part.visible = near;
        }
    }

    @Nullable
    private static ModelPart child(ModelPart root, String name) {
        return root.hasChild(name) ? root.getChild(name) : null;
    }

    /**
     * @param roll how far the wheels have turned, in radians (forward is positive)
     * @param steer the front wheels' angle in radians, positive to the car's left
     */
    public void pose(float roll, float steer) {
        for (ModelPart wheel : wheels) {
            if (wheel != null) {
                wheel.xRot = roll;
            }
        }
        for (ModelPart wheel : twins) {
            wheel.xRot = roll;
        }
        for (ModelPart part : steered) {
            part.yRot = -steer;
        }
    }

    /** The back wheels turned {@code roll} instead: after {@link #pose}, for a car that's locked or spinning them. */
    public void poseRear(float roll) {
        for (int i = 2; i < wheels.length; i++) {
            if (wheels[i] != null) {
                wheels[i].xRot = roll;
            }
        }
        for (ModelPart wheel : twins) {
            wheel.xRot = roll;
        }
    }

    /**
     * @param bedTilt how far the dump truck's bed is tipped up, in radians
     * @param drumSpin how far the mixer's drum has turned, in radians
     */
    public void poseWork(float bedTilt, float drumSpin) {
        if (bed != null) {
            bed.xRot = -bedTilt; // lifts its front end, about the hinge at its back
        }
        if (drum != null) {
            drum.zRot = drumSpin;
        }
    }

    /**
     * @param swing how far the fire truck's ladder has swung up from the roof, in radians
     * @param extension how far each of its fly sections has slid out of the one before, in pixels
     */
    public void poseLadder(float swing, float extension) {
        if (ladder != null) {
            ladder.xRot = -swing; // lifts its tip, about its foot at the back
            for (ModelPart fly : flies) {
                fly.z = fly.getInitialPose().z - extension;
            }
        }
    }

    /** Lets the road paver's screed down {@code down} pixels (while it's paving) or back up. */
    public void poseScreed(float down) {
        if (screed != null) {
            screed.y = screed.getInitialPose().y + down;
        }
    }

    /**
     * Sets it up for a car that may have other parts in it. {@code up} is how far its hood's open, in radians; {@code own} says which of its
     * wheels (0 front left, 1 front right, 2 rear left, 3 rear right) are still its own, and {@code frontOwn} and {@code rearOwn} whether its axles
     * are: what isn't, isn't drawn. Its body's raised by {@code front} and {@code rear} pixels at each axle, and its wheels stay on the road.
     */
    public void fit(float up, java.util.function.IntPredicate own, boolean frontOwn, boolean rearOwn, float front, float rear) {
        for (ModelPart part : new ModelPart[] {hood, hoodTrim}) {
            if (part != null) {
                part.xRot = -up;
            }
        }
        for (int i = 0; i < wheels.length; i++) {
            if (wheels[i] != null) {
                wheels[i].visible = own.test(i);
                wheels[i].y = wheels[i].getInitialPose().y + (i < 2 ? front : rear);
            }
        }
        if (frontAxle != null) {
            frontAxle.visible = frontOwn;
        }
        if (rearAxle != null) {
            rearAxle.visible = rearOwn;
        }
    }

    /** Has its wheels up and down on the ground that's under each, where that's rough. (After {@link #fit}, for a car that's had that done.) */
    public void drop(com.reiko.cars.car.CarEntity car, float partialTick) {
        com.reiko.cars.offroad.Lean lean = car.groundLean();
        if (fork != null || !lean.isLeaning() && !dropped) {
            return;
        }
        dropped = lean.isLeaning();
        for (int i = 0; i < wheels.length; i++) {
            if (wheels[i] != null) {
                float rest = car.restomod() != null ? wheels[i].y : wheels[i].getInitialPose().y;
                wheels[i].y = rest - 16.0F * lean.wheel((i < 2 ? 0 : 2) + (wheels[i].x > 0.0F ? 0 : 1), partialTick);
            }
        }
    }

    /** Moves a construction machine's arm, tracks and cab to where {@code car}'s are this frame. */
    public void poseMachine(com.reiko.cars.car.CarEntity car, float partialTick) {
        if (machine == null || car.machine() == null) {
            return;
        }
        machine.pose(car, partialTick);
        float radius = (float) car.carType().wheelRadius();
        for (int i = 0; i < wheels.length; i++) {
            if (car.carType().isTracked()) {
                wheels[i].xRot = car.machine().track(i % 2 == 0, partialTick) / radius; // each side's go with its track
            }
            if (car.carType().isTracked() || machine.bends()) {
                wheels[i].yRot = 0.0F;
            }
        }
    }

    /** Folds a construction machine up, for a picture of it. */
    public void restMachine() {
        if (machine != null) {
            machine.rest();
        }
    }

    /** Moves {@code poseStack} to one of a machine's moving parts and draws there; does nothing if it hasn't one of that name. */
    public void onMachinePart(String name, PoseStack poseStack, Runnable draw) {
        if (machine != null) {
            machine.turned(poseStack, () -> {
                poseStack.pushPose();
                if (machine.to(name, poseStack)) {
                    draw.run();
                }
                poseStack.popPose();
            });
        }
    }

    /** Draws something in the dump truck's bed, tipped up with it. */
    public void onBed(PoseStack poseStack, Runnable draw) {
        if (bed != null) {
            poseStack.pushPose();
            bed.translateAndRotate(poseStack);
            draw.run();
            poseStack.popPose();
        }
    }

    /** Draws something of the cab's: turned with it, on a machine whose cab turns. */
    public void inCab(PoseStack poseStack, Runnable draw) {
        if (machine != null && machine.cabTurns()) {
            machine.turned(poseStack, draw);
        } else {
            draw.run();
        }
    }

    /** One side's turn signal lamps, lit. */
    public void renderSignal(boolean left, PoseStack poseStack, VertexConsumer consumer, int light, int overlay) {
        ModelPart signal = left ? signalLeft : signalRight;
        if (signal != null) {
            inCab(poseStack, () -> signal.render(poseStack, consumer, light, overlay));
        }
    }

    public void renderGlow(com.reiko.cars.car.CarEntity car, float partialTick, PoseStack poseStack, net.minecraft.client.renderer.MultiBufferSource buffers,
                           net.minecraft.resources.ResourceLocation texture, int light, int overlay) {
    }

    /** Lights somebody's built themselves: {@code off} bends them as they are switched off, and the glass in front of them, and {@code lit} what's lit of them. */
    public void renderLamps(com.reiko.cars.car.CarEntity car, float partialTick, PoseStack poseStack, net.minecraft.client.renderer.MultiBufferSource buffers,
                            net.minecraft.resources.ResourceLocation texture, com.reiko.cars.client.CarGlass glass, java.util.function.UnaryOperator<VertexConsumer> off,
                            java.util.function.UnaryOperator<VertexConsumer> lit, int light, int overlay) {
    }

    /** What flashes on a custom police car or the like, on or off; {@code bent} bends it with the rest of the car, if that's been crashed. */
    public void renderFlashers(com.reiko.cars.car.CarEntity car, float partialTick, PoseStack poseStack, net.minecraft.client.renderer.MultiBufferSource buffers,
                               net.minecraft.resources.ResourceLocation texture, java.util.function.UnaryOperator<VertexConsumer> bent, int light, int overlay) {
    }

    public boolean hasBeacons() {
        return beaconA != null || beaconB != null;
    }

    /** One set of beacons: {@code first} for {@code beacon_a}, otherwise {@code beacon_b}. */
    public void renderBeacons(boolean first, PoseStack poseStack, VertexConsumer consumer, int light, int overlay) {
        ModelPart beacon = first ? beaconA : beaconB;
        if (beacon != null) {
            inCab(poseStack, () -> beacon.render(poseStack, consumer, light, overlay));
        }
    }

    /**
     * The paintwork in the car's own {@code paint} (see {@link com.reiko.cars.paint.Paint}): a custom car's parts each have theirs.
     * {@code consumer} leads to the paint itself or to a coat over it, by way of {@link #shine}.
     */
    public void renderPaint(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int paint) {
        shine.use(paint);
        renderBody(poseStack, consumer, light, overlay, 0xFF000000 | paint);
    }

    /** Whether any of it has {@code coat} over it, when the car's painted {@code paint}. */
    public boolean wears(PaintShine.Coat coat, int paint) {
        return PaintShine.wears(paint, coat);
    }

    /** One coat over the paint on its wheels, if they take any: only a custom car's do. */
    public void renderWheelCoat(PaintShine.Coat coat, PoseStack poseStack, net.minecraft.client.renderer.MultiBufferSource buffers, int light,
            int overlay) {
    }

    /** What's painted over that, from a texture of its own: only on a custom car (the others' stripes and numbers are drawn on top). */
    public void renderLivery(PoseStack poseStack, java.util.function.Function<net.minecraft.resources.ResourceLocation, VertexConsumer> textured, int light,
            int overlay) {
    }

    /** One of its painted faces: what it's on ({@link WrapMap#BODY} or {@link WrapMap#HOOD}), and its corners as they're drawn, eight numbers each. */
    public interface EachFace {
        void face(WrapMap.Group group, float[] corners);
    }

    /** Goes over its paintwork, face by face, with its hood shut. */
    public void eachPaintedFace(EachFace each) {
        float up = hood == null ? 0.0F : hood.xRot;
        if (hood != null) {
            hood.xRot = 0.0F;
        }
        body.visit(new PoseStack(), (pose, path, index, cube) -> {
            WrapMap.Group group = new WrapMap.Group(path.contains("hood") ? WrapMap.HOOD : WrapMap.BODY, path.contains("detail"));
            cube.compile(pose, new FaceReader(corners -> each.face(group, corners)), 0, 0, -1);
        });
        if (hood != null) {
            hood.xRot = up;
        }
    }

    /** A wrap over the paintwork, as far back as {@code upTo} (in blocks). */
    public void renderWrap(WrapSkin skin, PoseStack poseStack, VertexConsumer consumer, float upTo, int light, int overlay) {
        onGroups(skin.groups(), poseStack, group -> skin.draw(group, poseStack.last(), consumer, upTo, light, overlay));
    }

    /** Puts {@code poseStack} where each of {@code groups} of its painted faces is now, for {@code draw} to draw it: all but what's too small to see from here. */
    public void onGroups(Iterable<WrapMap.Group> groups, PoseStack poseStack, java.util.function.Consumer<WrapMap.Group> draw) {
        for (WrapMap.Group group : groups) {
            if (group.detail() && !near) {
                continue;
            }
            poseStack.pushPose();
            if (group.on() == WrapMap.HOOD && hood != null) {
                body.translateAndRotate(poseStack);
                poseStack.translate(hood.x / 16.0F, hood.y / 16.0F, hood.z / 16.0F);
                poseStack.mulPose(com.mojang.math.Axis.XP.rotation(hood.xRot));
                poseStack.translate(-(body.x + hood.x) / 16.0F, -(body.y + hood.y) / 16.0F, -(body.z + hood.z) / 16.0F);
            }
            draw.accept(group);
            poseStack.popPose();
        }
    }

    /** The paintwork, tinted {@code color} (ARGB). */
    public void renderBody(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color) {
        inCab(poseStack, () -> body.render(poseStack, consumer, light, overlay, color));
        if (machine != null) {
            machine.render(true, poseStack, consumer, light, overlay, color);
        }
    }

    /** Everything that isn't paint or a light. */
    public void renderTrim(PoseStack poseStack, VertexConsumer consumer, int light, int overlay) {
        renderTrim(poseStack, consumer, consumer, light, overlay);
    }

    /** Everything that isn't paint or a light: the wheels (and a motorcycle's forks) into {@code wheelConsumer}, the rest into {@code consumer}. */
    public void renderTrim(PoseStack poseStack, VertexConsumer consumer, VertexConsumer wheelConsumer, int light, int overlay) {
        inCab(poseStack, () -> trim.render(poseStack, consumer, light, overlay));
        renderWorkParts(poseStack, consumer, light, overlay, -1);
        if (fork != null) {
            fork.render(poseStack, wheelConsumer, light, overlay); // the front wheel with it
        }
        for (int i = fork != null ? 1 : 0; i < wheels.length; i++) {
            ModelPart wheel = wheels[i];
            if (wheel != null) {
                onAxle(i, poseStack, () -> wheel.render(poseStack, wheelConsumer, light, overlay));
            }
        }
        for (ModelPart wheel : twins) {
            wheel.render(poseStack, wheelConsumer, light, overlay);
        }
    }

    /** Draws wheel {@code index} where its axle is: the wheel loader's front ones turn with its front half. */
    private void onAxle(int index, PoseStack poseStack, Runnable draw) {
        if (index < 2 && machine != null && machine.bends()) {
            machine.turned(poseStack, draw);
        } else {
            draw.run();
        }
    }

    /** Something done at the middle of wheel {@code wheel}, where {@code side} (1 or -1) of x is the way it faces out. */
    public interface AtHub {
        void draw(int wheel, float side);
    }

    /** The middle of wheel {@code wheel}, in the pixels the models are made in (x right, y up from the ground, z back); or null without one. */
    @org.jetbrains.annotations.Nullable
    public float[] hub(int wheel) {
        ModelPart part = wheel < wheels.length ? wheels[wheel] : null;
        return part == null ? null : new float[] {-part.x, 24.0F - part.y, part.z};
    }

    /** Goes round a car's wheels, as they're posed: turning with each, or only steering if {@code level}. */
    public void atHubs(PoseStack poseStack, boolean level, AtHub draw) {
        for (int i = 0; i < wheels.length + twins.length; i++) {
            ModelPart wheel = i < wheels.length ? wheels[i] : twins[i - wheels.length];
            if (wheel != null && fork == null) {
                float roll = wheel.xRot;
                poseStack.pushPose();
                wheel.xRot = level ? 0.0F : roll;
                wheel.translateAndRotate(poseStack);
                wheel.xRot = roll;
                draw.draw(i < wheels.length ? i : i - wheels.length + 2, Math.signum(wheel.x));
                poseStack.popPose();
            }
        }
    }

    private final float[][] tires = new float[4][];

    /** How big wheel {@code wheel} is, tire and all, about its hub, in blocks: its radius, and how far it reaches each way along its axle. Null without one. */
    @org.jetbrains.annotations.Nullable
    public float[] tire(int wheel) {
        ModelPart part = wheel < wheels.length ? wheels[wheel] : null;
        if (part == null) {
            return null;
        }
        if (tires[wheel] == null) {
            float[] size = {0.0F, 0.0F, 0.0F};
            float[] turned = {part.xRot, part.yRot, part.zRot};
            part.setRotation(0.0F, 0.0F, 0.0F);
            part.render(new PoseStack(), new Measure((x, y, z) -> {
                size[0] = Math.max(size[0], (float) Math.hypot(y - part.y / 16.0F, z - part.z / 16.0F));
                size[1] = Math.min(size[1], x - part.x / 16.0F);
                size[2] = Math.max(size[2], x - part.x / 16.0F);
            }), 0, 0);
            part.setRotation(turned[0], turned[1], turned[2]);
            tires[wheel] = size;
        }
        return tires[wheel];
    }

    private interface Corner {
        void at(float x, float y, float z);
    }

    /** Tells {@code corner} where each corner that would be drawn is. */
    private record Measure(Corner corner) implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            corner.at(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            return this;
        }
    }

    /** Which way along z the model's front is, 1 or -1: toward its front wheels from its back ones. */
    public float frontSign() {
        float front = fork != null ? fork.z + wheels[0].z : wheels[0].z;
        float rear = wheels[2].z;
        return front == rear ? -1.0F : Math.signum(front - rear);
    }

    /** Which way along x the car's left is, 1 or -1: toward its front left wheel (+1 for a motorcycle). */
    public float leftSign() {
        return fork != null || wheels[0].x == 0.0F ? 1.0F : Math.signum(wheels[0].x);
    }

    public void renderLights(PoseStack poseStack, VertexConsumer consumer, int light, int overlay) {
        renderLights(poseStack, consumer, light, overlay, -1);
    }

    public void renderLights(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color) {
        if (lights != null) {
            inCab(poseStack, () -> lights.render(poseStack, consumer, light, overlay, color));
        }
    }

    private void renderWorkParts(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color) {
        if (bed != null) {
            bed.render(poseStack, consumer, light, overlay, color);
        }
        if (drumMount != null) {
            drumMount.render(poseStack, consumer, light, overlay, color);
        }
        if (ladder != null) {
            ladder.render(poseStack, consumer, light, overlay, color);
        }
        if (screed != null) {
            screed.render(poseStack, consumer, light, overlay, color);
        }
        if (machine != null) {
            machine.render(false, poseStack, consumer, light, overlay, color);
        }
    }

    // ---- one bone at a time, for the workbench's preview, where parts not fitted yet are drawn as ghosts ----

    /** The trim alone, without the wheels (but with a motorcycle's forks and bars), tinted {@code color} (ARGB). */
    public void renderTrimOnly(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color) {
        trim.render(poseStack, consumer, light, overlay, color);
        renderWorkParts(poseStack, consumer, light, overlay, color);
        for (ModelPart beacon : new ModelPart[] {beaconA, beaconB}) {
            if (beacon != null) {
                beacon.render(poseStack, consumer, light, overlay, color);
            }
        }
        if (fork != null) {
            ModelPart front = wheels[0];
            front.visible = false;
            fork.render(poseStack, consumer, light, overlay, color);
            front.visible = true;
        }
    }

    /**
     * Wheel {@code index}: 0 front left, 1 front right, 2 rear left, 3 rear right (with its twin, if any). A
     * motorcycle's front wheel is 0 and its back wheel 2; it has no 1 or 3.
     */
    public void renderWheel(int index, PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color) {
        ModelPart wheel = wheels[index];
        if (wheel == null) {
            return;
        }
        if (index == 0 && fork != null) {
            poseStack.pushPose();
            fork.translateAndRotate(poseStack);
            wheel.render(poseStack, consumer, light, overlay, color);
            poseStack.popPose();
        } else {
            wheel.render(poseStack, consumer, light, overlay, color);
        }
        if (index >= 2 && twins.length > 0) {
            twins[index - 2].render(poseStack, consumer, light, overlay, color);
        }
    }
}
