package com.reiko.cars.client.service;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.service.Places;
import com.reiko.cars.service.Places.Place;
import com.reiko.cars.service.Places.What;
import com.reiko.cars.service.ServiceHands;
import com.reiko.cars.service.ServiceItem;
import com.reiko.cars.service.ServiceWork;
import com.reiko.cars.service.ServiceWork.Job;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Vector3f;

/**
 * The rings on a custom car for whoever has something to service it with in their hand: one on each place that's for. They're all alike
 * until one's been tested with a scan tool, which turns it green or red. They show faintly through whatever's in front of them.
 */
public final class ServiceMarks {
    private static final ResourceLocation RING = ReikoCars.id("textures/misc/spot_ring.png");
    private static final RenderType THROUGH = RenderType.textSeeThrough(RING);
    private static final RenderType SHOWN = RenderType.text(RING);
    private static final double SEEN = 6.0;

    private ServiceMarks() {
    }

    public static void draw(RenderLevelStageEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || player == null || minecraft.level == null || minecraft.options.hideGui || player.isPassenger()) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        ServiceItem.Kind kind = held.getItem() instanceof ServiceItem item ? item.kind : null;
        if (kind == null && !held.isEmpty()) {
            return;
        }
        Job aimed = ServiceHud.aimed();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        for (CustomCar car : minecraft.level.getEntitiesOfClass(CustomCar.class, player.getBoundingBox().inflate(SEEN))) {
            if (!car.canBeUsedBy(player)) {
                continue;
            }
            Vec3 shift = car.getPosition(event.getPartialTick().getGameTimeDeltaPartialTick(false)).subtract(car.position()).subtract(event.getCamera().getPosition());
            for (Place place : Places.of(car)) {
                boolean on = aimed != null && aimed.car() == car && aimed.place() != null && aimed.place().is(place.what(), place.index());
                if (kind == null ? !on : !ServiceWork.fits(kind, held, car, place) || Places.covers(car, place) != null) {
                    continue; // (with a bare hand, only what they're pointing at)
                }
                int color = !ServiceHands.isTested(car, place) || kind != ServiceItem.Kind.SCAN_TOOL ? 0xFFC247 : ServiceWork.isBad(car, place) ? 0xFF4A3C : 0x5BE37D;
                ring(buffers, event.getPoseStack().last(), event.getCamera().getLeftVector(), event.getCamera().getUpVector(), car, place, shift, on, color);
            }
        }
        buffers.endBatch(THROUGH);
        buffers.endBatch(SHOWN);
    }

    private static void ring(MultiBufferSource buffers, PoseStack.Pose pose, Vector3f left, Vector3f up, CustomCar car, Place place, Vec3 shift, boolean on, int color) {
        PartPicker.Spot body = car.spot();
        PartPicker.Spot spot = place.what() == What.PADS ? body.wheels() : body;
        Vec3 out = place.at().add(place.out().normalize().scale(place.what() == What.PADS ? 1.5 : 0.7));
        Vec3 at = spot.toWorld(new float[] {(float) out.x, (float) out.y, (float) out.z}).add(shift);
        float half = (place.what() == What.PADS ? 0.17F : place.what() == What.BELT ? 0.12F : place.what() == What.PLUG || place.what() == What.COIL ? 0.05F : 0.075F) * (on ? 1.3F : 1.0F);
        for (int pass = 0; pass < 2; pass++) {
            VertexConsumer buffer = buffers.getBuffer(pass == 0 ? THROUGH : SHOWN);
            int alpha = pass == 0 ? on ? 0xA0 : 0x50 : on ? 0xFF : 0xC8;
            for (int k = 0; k < 4; k++) {
                float x = k == 0 || k == 3 ? -1.0F : 1.0F; // (round the way it's seen from the front)
                float y = k < 2 ? 1.0F : -1.0F;
                buffer.addVertex(pose, (float) at.x + (left.x * x + up.x * y) * half, (float) at.y + (left.y * x + up.y * y) * half, (float) at.z + (left.z * x + up.z * y) * half)
                        .setColor(alpha << 24 | color).setUv((1.0F - x) / 2.0F, (1.0F - y) / 2.0F).setLight(LightTexture.FULL_BRIGHT);
            }
        }
    }
}
