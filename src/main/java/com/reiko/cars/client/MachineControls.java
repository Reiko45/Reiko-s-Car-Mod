package com.reiko.cars.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.construction.Machine;
import com.reiko.cars.network.MachineInputPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/** The mouse buttons, in a construction machine that's working: they run the machine, not the driver's hands. */
final class MachineControls {
    private static int sent;
    private static int since;
    /** A click too quick to still be down at the next tick. */
    private static int clicked;

    private MachineControls() {
    }

    /** The machine the player's working, if they are. */
    @Nullable
    static Machine working(Minecraft minecraft) {
        if (minecraft.player == null || !(minecraft.player.getVehicle() instanceof CarEntity car) || car.getControllingPassenger() != minecraft.player) {
            return null;
        }
        Machine machine = car.machine();
        return machine != null && machine.working() ? machine : null;
    }

    /** Tells the server which buttons are down, as they change (and now and then, so it knows they still are). */
    static void tick(Minecraft minecraft) {
        int buttons = 0;
        if (working(minecraft) != null && minecraft.screen == null) {
            buttons = clicked | (minecraft.options.keyAttack.isDown() ? Machine.PRIMARY : 0) | (minecraft.options.keyUse.isDown() ? Machine.SECONDARY : 0);
        }
        clicked = 0;
        since++;
        if (buttons != sent || buttons != 0 && since >= 10) {
            sent = buttons;
            since = 0;
            if (minecraft.getConnection() != null) {
                PacketDistributor.sendToServer(new MachineInputPayload(buttons));
            }
        }
    }

    /** Outlines what the machine's pointed at: the blocks an excavator's next bite takes, or what the crane would lift. White if it can, red if not. */
    static void outline(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Machine machine = working(minecraft);
        Machine.Target target = machine == null || minecraft.options.hideGui ? null : machine.target(minecraft.player);
        if (target == null) {
            return;
        }
        Vec3 eye = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        PoseStack.Pose pose = event.getPoseStack().last();
        int color = target.ready() ? 0xD0FFFFFF : 0xD0FF4040;
        float x = (float) (target.from().getX() - eye.x);
        float y = (float) (target.from().getY() - eye.y);
        float z = (float) (target.from().getZ() - eye.z);
        target.shape().forAllEdges((x0, y0, z0, x1, y1, z1) -> {
            Vec3 along = new Vec3(x1 - x0, y1 - y0, z1 - z0).normalize();
            lines.addVertex(pose, x + (float) x0, y + (float) y0, z + (float) z0).setColor(color)
                    .setNormal(pose, (float) along.x, (float) along.y, (float) along.z);
            lines.addVertex(pose, x + (float) x1, y + (float) y1, z + (float) z1).setColor(color)
                    .setNormal(pose, (float) along.x, (float) along.y, (float) along.z);
        });
        buffers.endBatch(RenderType.lines());
    }

    /** No punching, placing or opening things while the buttons are the machine's. */
    static void keepHands(InputEvent.InteractionKeyMappingTriggered event) {
        if ((event.isAttack() || event.isUseItem()) && working(Minecraft.getInstance()) != null) {
            clicked |= event.isAttack() ? Machine.PRIMARY : Machine.SECONDARY;
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }
}
