package com.reiko.cars.client.expedition;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.client.wiring.PanelView;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.expedition.JerryCanItem;
import com.reiko.cars.expedition.JerryCanItem.Load;
import com.reiko.cars.registry.ModItems;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/** The Jerry Cans on a car's rack, each the color of what's in it. */
public final class CansView {
    private static final double SEEN = 96.0;
    /** How tall a can is on a car, in pixels: its model fills a block. (The same as CAN in tools/models/custom_expedition.py.) */
    private static final float TALL = 7.4F;
    /** One of each, to draw. What's in it is only a number on it: clients aren't told any more than that. */
    private static final ItemStack[] LOOKS = new ItemStack[Load.ALL.length];

    private CansView() {
    }

    /** Which of its models a can has: what {@code Load} it is. */
    public static float look(ItemStack stack, @Nullable Object level, @Nullable LivingEntity entity, int seed) {
        CustomModelData told = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        return told != null ? told.value() : JerryCanItem.load(stack).ordinal();
    }

    private static ItemStack stack(Load load) {
        int i = load.ordinal();
        if (LOOKS[i] == null) {
            LOOKS[i] = new ItemStack(ModItems.JERRY_CAN.get());
            LOOKS[i].set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(i));
        }
        return LOOKS[i];
    }

    public static void draw(CustomCar car, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, double distance) {
        if (distance > SEEN || car.trip().canRoom() == 0) {
            return;
        }
        List<float[]> spots = car.layout().canSpots();
        Leaf rack = car.layout().rackLeaf();
        Matrix4f swung = rack == null ? null : rack.pose(what -> car.openings().of(what, partialTick));
        pose.pushPose();
        PanelView.toLayout(car, partialTick, pose);
        if (swung != null) {
            pose.mulPose(swung);
        }
        for (int spot = 0; spot < Math.min(spots.size(), car.trip().canRoom()); spot++) {
            Load load = car.trip().can(spot);
            if (load == Load.NONE) {
                continue;
            }
            float[] at = spots.get(spot);
            pose.pushPose();
            pose.translate(at[0], at[1] + TALL / 2.0F, at[2]);
            if (at[3] > 0.0F) {
                pose.mulPose(Axis.YP.rotationDegrees(90.0F));
            }
            pose.scale(TALL, TALL, TALL);
            Minecraft.getInstance().getItemRenderer().renderStatic(stack(load), ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buffers, car.level(), 0);
            pose.popPose();
        }
        pose.popPose();
    }
}
