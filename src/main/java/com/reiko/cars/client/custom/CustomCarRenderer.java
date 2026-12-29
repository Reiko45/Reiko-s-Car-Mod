package com.reiko.cars.client.custom;

import com.mojang.blaze3d.vertex.PoseStack;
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
        boolean onStands = !car.isVehicle() && !car.isPassenger() && !car.isMoving();
        double distance = Math.sqrt(entityRenderDispatcher.distanceToSqr(car));
        CustomLook look = CustomLook.ofIfTime(car.carType(), car.build(), car.frameRust());
        if (look != null) {
            CarRenderer renderer = look.renderer(context, car.build(), car.color(), car.livery(), distance, onStands);
            look.move(new Moving(car, partialTick));
            look.sit(car.stance(), partialTick);
            if (car.isOnDyno()) {
                look.turnOnly(new boolean[] {car.turns(0), car.turns(1), car.turns(2), car.turns(3)});
            }
            renderer.render(car, entityYaw, partialTick, poseStack, buffers, light);
        }
        Underglow.drawOnGround(car, entityYaw, partialTick, poseStack, buffers, distance);
        AddOnLines.draw(car, partialTick, poseStack, buffers);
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

        @Override
        public boolean pose(CustomCarModel.Mover mover, PoseStack pose) {
            return switch (mover.slot()) {
                case WINCH -> car.winchHook().isStowed();
                case TOW_GEAR -> car.trailer() == null && (car.towed() == null || !car.hasGear("strap"));
                case PLOW -> {
                    float up = car.plowUp(partialTick);
                    pose.translate(0.0F, -com.reiko.cars.addon.Plow.UP * up / 16.0F, 0.0F);
                    pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-PLOW_BACK * up));
                    yield true;
                }
                default -> true;
            };
        }

        @Override
        public float open(com.reiko.cars.custom.Leaf.Opens what) {
            return car.openings().of(what, partialTick);
        }

        /** (An amber one goes on and off.) */
        @Override
        public boolean isLit(PartSlot slot) {
            return slot == PartSlot.LIGHT_BAR && car.isBarLit() && (car.build().part(slot).stat("amber") <= 0.0F || (car.tickCount / 7) % 2 == 0);
        }
    }

    /** Its own light drives the shadow out from under it in the dark. */
    @Override
    protected float getShadowRadius(CarEntity entity) {
        float shadow = super.getShadowRadius(entity);
        CustomCar car = (CustomCar) entity;
        return car.isGlowing() ? shadow * net.minecraft.util.Mth.clamp((car.daylight() - 0.5F) * 2.5F, 0.0F, 1.0F) : shadow;
    }

    @Override
    public ResourceLocation getTextureLocation(CarEntity car) {
        return com.reiko.cars.ReikoCars.id("textures/misc/white.png");
    }
}
