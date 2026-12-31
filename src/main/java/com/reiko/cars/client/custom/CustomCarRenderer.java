package com.reiko.cars.client.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import com.reiko.cars.custom.FrameKind;
import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.CarRenderer;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** Draws a custom car by its {@link CustomLook}: the same way as any other car, once that's put its parts together. */
public final class CustomCarRenderer extends EntityRenderer<CarEntity> {
    private final EntityRendererProvider.Context context;

    public CustomCarRenderer(EntityRendererProvider.Context context, CarType type) {
        super(context);
        this.context = context;
        this.shadowRadius = type.width * 0.55F;
        if (type == CarType.MICRO_FRAME) {
            CustomLook.forgetAll(); // new resource packs, new pictures (the renderers are all made again)
        }
    }

    @Override
    public void render(CarEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        CustomCar car = (CustomCar) entity;
        boolean onStands = !car.isVehicle() && !car.isPassenger() && !car.isMoving() && !car.isOnLift();
        double distance = Math.sqrt(entityRenderDispatcher.distanceToSqr(car));
        poseStack.pushPose();
        if (car.ride().isRiding()) {
            // Leaning with the ground, or on the water.
            poseStack.translate(0.0, car.ride().up(partialTick), 0.0);
            poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
            poseStack.mulPose(car.ride().turned(partialTick));
            poseStack.mulPose(Axis.YP.rotationDegrees(entityYaw));
        }
        com.reiko.cars.client.offroad.OffRoadView.settle(car, entityYaw, partialTick, poseStack);
        CustomLook look = CustomLook.ofIfTime(car.carType(), car.build(), car.frameRust());
        if (look != null) {
            CarRenderer renderer = look.renderer(context, car.build(), car.color(), car.livery(), distance, onStands);
            look.move(new Moving(car, partialTick));
            look.sit(car.stance(), car.groundLean(), partialTick);
            look.steerBehind(car.rearSteerAngle(partialTick));
            look.go(car.wheels(), partialTick);
            look.runTracks(car.trackRun(0, partialTick), car.trackRun(1, partialTick));
            look.light(car.home().isLit());
            if (car.isOnDyno()) {
                look.turnOnly(new boolean[] {car.turns(0), car.turns(1), car.turns(2), car.turns(3)});
            }
            renderer.render(car, entityYaw, partialTick, poseStack, buffers, light);
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
            if (car.build().has(PartSlot.JET)) {
                JetFlame.draw(car, partialTick, poseStack, buffers);
            }
            if (car.machineLoad() > 0) {
                com.reiko.cars.client.farm.LoaderLoad.draw(car, partialTick, poseStack, buffers, light);
            }
            com.reiko.cars.client.service.ServiceView.draw(car, partialTick, poseStack, buffers, light, distance);
            com.reiko.cars.client.wiring.PanelView.draw(car, partialTick, poseStack, buffers, light, distance);
            com.reiko.cars.client.dashboard.InCar.draw(car, partialTick, poseStack, buffers, light, distance);
            com.reiko.cars.client.key.Ignition.draw(car, partialTick, poseStack, buffers, light, distance);
            com.reiko.cars.client.expedition.CansView.draw(car, partialTick, poseStack, buffers, light, distance);
            com.reiko.cars.client.home.CounterView.draw(car, partialTick, poseStack, buffers, light, distance);
            com.reiko.cars.client.wiring.CameraView.drawOnDash(car, partialTick, poseStack, buffers, light, distance);
            com.reiko.cars.client.dash.DashClient.draw(car, partialTick, poseStack, buffers, light, distance);
            com.reiko.cars.client.wiring.GadgetGlare.draw(car, partialTick, poseStack, buffers, distance);
            FlasherGlare.draw(car, look.lamps(), partialTick, poseStack, buffers, distance);
            com.reiko.cars.client.assist.AssistGlare.draw(car, partialTick, poseStack, buffers, distance);
            com.reiko.cars.client.glass.LampGlare.draw(car, partialTick, poseStack, buffers, distance);
            poseStack.popPose();
        }
        poseStack.popPose();
        if (look != null && car.afloat().isAfloat()) {
            // (As level as the water is, however the car lies in it.)
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
            keepDry(car, poseStack, buffers);
            poseStack.popPose();
        }
        SeamLines.draw(car, entityYaw, partialTick, poseStack, buffers, light, distance);
        Underglow.drawOnGround(car, entityYaw, partialTick, poseStack, buffers, distance);
        FlasherGlare.drawOnGround(car, entityYaw, partialTick, poseStack, buffers, distance);
        AddOnLines.draw(car, partialTick, poseStack, buffers);
        com.reiko.cars.client.workshop.CraneLines.draw(car, partialTick, poseStack, buffers, distance);
        com.reiko.cars.client.emergency.GunJet.draw(car, partialTick, poseStack, buffers);
    }

    /** It stays drawn off screen while there's a hose out from it, or its water gun's on, for the water. */
    @Override
    public boolean shouldRender(CarEntity car, net.minecraft.client.renderer.culling.Frustum frustum, double camX, double camY, double camZ) {
        return super.shouldRender(car, frustum, camX, camY, camZ) || car.waterCapacity() > 0
                && (com.reiko.cars.client.emergency.GunJet.isOut((CustomCar) car) || com.reiko.cars.client.FireHoseLines.anyHoseNear(car));
    }

    /** Keeps the water it's floating in from being drawn inside it, as a boat does. */
    private static void keepDry(CustomCar car, PoseStack pose, MultiBufferSource buffers) {
        FrameKind frame = car.frame();
        VertexConsumer consumer = buffers.getBuffer(RenderType.waterMask());
        float x = (frame.width - 1.6F) / 16.0F;
        float front = (frame.cowl - 3.0F) / 16.0F;
        float back = (frame.tail - 3.0F) / 16.0F;
        float y = (float) car.stats().wild.draft + 1.2F / 16.0F;
        PoseStack.Pose last = pose.last();
        consumer.addVertex(last, -x, y, front);
        consumer.addVertex(last, -x, y, back);
        consumer.addVertex(last, x, y, back);
        consumer.addVertex(last, x, y, front);
    }

    /** Where badges go on {@code car}, or null if it hasn't been drawn yet. */
    @org.jetbrains.annotations.Nullable
    public static com.reiko.cars.client.badge.BadgeSpots badgeSpots(CustomCar car) {
        CustomLook look = CustomLook.ofIfTime(car.carType(), car.build(), car.frameRust());
        return look == null ? null : look.badgeSpots();
    }

    /** How a truck's add-ons are: its plow up or down, its hook and its strap on it unless they're in use, and its light bar lit. */
    private record Moving(CustomCar car, float partialTick) implements CustomCarModel.Moves {
        /** How far a plow leans back when it's up, in degrees. */
        private static final float PLOW_BACK = 5.0F;
        /** How high what a hand siren's handle turns about is, in pixels. */
        private static final float CRANK = 2.2F;

        @Override
        public boolean pose(CustomCarModel.Mover mover, PoseStack pose) {
            return switch (mover.slot()) {
                case WINCH -> car.winchHook().isStowed();
                case TOW_GEAR -> car.trailer() == null && (car.towed() == null || !car.hasGear("strap"));
                case PLOW -> {
                    float up = car.plowUp(partialTick);
                    pose.translate(0.0F, -com.reiko.cars.addon.Plow.UP * up / 16.0F, 0.0F);
                    pose.mulPose(Axis.XP.rotationDegrees(-PLOW_BACK * up));
                    yield true;
                }
                case WATER_GUN -> {
                    pose.mulPose(Axis.YP.rotationDegrees(car.duty().gun.yaw(partialTick)));
                    pose.mulPose(Axis.XP.rotationDegrees(-car.duty().gun.pitch(partialTick)));
                    yield true;
                }
                case SIREN -> { // (the handle of one that has one)
                    pose.translate(0.0F, -CRANK / 16.0F, 0.0F);
                    pose.mulPose(Axis.ZP.rotation(com.reiko.cars.client.emergency.SirenVoice.turned(car, partialTick)));
                    pose.translate(0.0F, CRANK / 16.0F, 0.0F);
                    yield true;
                }
                case JET -> {
                    pose.mulPose(Axis.ZP.rotation(car.jet().turned(partialTick)));
                    yield true;
                }
                case CRANK_PULLEY -> {
                    pose.mulPose(Axis.ZP.rotation(turned(1.0)));
                    yield true;
                }
                case RADIATOR -> { // (the fan on it)
                    pose.mulPose(Axis.ZP.rotation(turned(car.circuit().fan(partialTick), 1.0)));
                    yield true;
                }
                case WATER_PUMP -> { // (its pulley)
                    pose.mulPose(Axis.ZP.rotation(turned(car.circuit().crank(partialTick), 2.0)));
                    yield true;
                }
                case BLOWER_PULLEY -> {
                    pose.mulPose(Axis.ZP.rotation(turned(com.reiko.cars.blower.Blowers.ratio(car.build()))));
                    yield true;
                }
                case WATER_DRIVE -> {
                    float turned = car.screw(partialTick);
                    pose.mulPose(mover.part().is("waterdrive_paddle") ? Axis.XP.rotation(turned) : Axis.ZP.rotation(turned));
                    yield true;
                }
                case STEERING_WHEEL -> { // (round its column, the way the wheels are turned)
                    float leans = (float) Math.toRadians(com.reiko.cars.grips.GripShapes.leans(com.reiko.cars.grips.GripShapes.model(car.frame())));
                    pose.mulPose(new org.joml.Quaternionf().rotationAxis(car.steerAngle(partialTick) * com.reiko.cars.grips.GripShapes.ROUND, 0.0F, -net.minecraft.util.Mth.sin(leans), net.minecraft.util.Mth.cos(leans)));
                    yield true;
                }
                case SHIFTER -> {
                    com.reiko.cars.client.interior.Cabin cabin = com.reiko.cars.client.interior.Cabin.of(car, partialTick);
                    if (cabin != null) {
                        if (mover.part().stat("column") > 0.0F) {
                            // On the steering column: up and down, and toward the driver.
                            pose.mulPose(Axis.ZP.rotationDegrees(cabin.push(partialTick)));
                            pose.mulPose(Axis.YP.rotationDegrees(cabin.over(partialTick)));
                        } else {
                            pose.mulPose(Axis.ZP.rotationDegrees(cabin.over(partialTick)));
                            pose.mulPose(Axis.XP.rotationDegrees(cabin.push(partialTick)));
                        }
                    }
                    yield true;
                }
                case CHARM -> {
                    com.reiko.cars.client.interior.Cabin cabin = com.reiko.cars.client.interior.Cabin.of(car, partialTick);
                    if (cabin != null) {
                        pose.mulPose(Axis.ZP.rotationDegrees(cabin.side(partialTick)));
                        pose.mulPose(Axis.XP.rotationDegrees(cabin.back(partialTick)));
                        if (mover.part().is("charm_disco")) {
                            pose.mulPose(Axis.YP.rotationDegrees((car.tickCount + partialTick) * 2.0F % 360.0F));
                        }
                    }
                    yield true;
                }
                default -> true;
            };
        }

        /** How far round something is, in radians, that goes {@code times} round for each turn of the crankshaft. (An engine that's in backwards goes the other way.) */
        private float turned(double times) {
            return turned(crank(), times);
        }

        private float turned(double crank, double times) {
            double turns = crank * times;
            boolean backwards = car.frame().places("engine").getFirst().turned();
            return (float) ((turns - Math.floor(turns)) * 2.0 * Math.PI) * (backwards ? -1.0F : 1.0F);
        }

        @Override
        public double crank() {
            return car.blower().turned(partialTick);
        }

        @Override
        public float open(com.reiko.cars.custom.Leaf.Opens what) {
            return what == com.reiko.cars.custom.Leaf.Opens.CONES ? com.reiko.cars.client.Boom.of(car, partialTick) : car.openings().of(what, partialTick);
        }

        /** (An amber one goes on and off.) */
        @Override
        public boolean isLit(CustomCarModel.Mover lamp) {
            if (lamp.slot() == PartSlot.GADGET_LIGHTS) {
                return com.reiko.cars.client.wiring.GadgetGlare.isLit(car, lamp.part(), lamp.hinge()[0], lamp.hinge()[2]);
            }
            return car.isBarLit() && (car.build().part(PartSlot.LIGHT_BAR).stat("amber") <= 0.0F || (car.tickCount / 7) % 2 == 0);
        }
    }

    /** Its own light drives the shadow out from under it in the dark. */
    @Override
    protected float getShadowRadius(CarEntity entity) {
        float shadow = entity.across() * 0.55F;
        CustomCar car = (CustomCar) entity;
        return car.isGlowing() ? shadow * net.minecraft.util.Mth.clamp((car.daylight() - 0.5F) * 2.5F, 0.0F, 1.0F) : shadow;
    }

    @Override
    public ResourceLocation getTextureLocation(CarEntity car) {
        return com.reiko.cars.ReikoCars.id("textures/misc/white.png");
    }
}
