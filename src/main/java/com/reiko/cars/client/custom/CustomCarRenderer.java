package com.reiko.cars.client.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.CarRenderer;
import com.reiko.cars.custom.CustomCar;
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
            look.sit(car.stance(), partialTick);
            if (car.isOnDyno()) {
                look.turnOnly(new boolean[] {car.turns(0), car.turns(1), car.turns(2), car.turns(3)});
            }
            renderer.render(car, entityYaw, partialTick, poseStack, buffers, light);
        }
        Underglow.drawOnGround(car, entityYaw, partialTick, poseStack, buffers, distance);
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
