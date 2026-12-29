package com.reiko.cars.client.wheels;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.wheels.BalancerBlockEntity;
import com.reiko.cars.wheels.BalancerBlockEntity.Clip;
import com.reiko.cars.wheels.Balance;
import com.reiko.cars.wheels.Mounting;
import com.reiko.cars.wheels.Size;
import com.reiko.cars.wheels.TireMachineBlockEntity;
import com.reiko.cars.wheels.TireMachineBlockEntity.Stage;
import com.reiko.cars.wheels.WheelStandBlock;
import com.reiko.cars.wheels.WheelStandBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix4f;

/**
 * What's on a Tire Machine and a Wheel Balancer: the table that turns, the rim on it and the tire on its way over that; the wheel on the
 * balancer's shaft, the weights that have been clipped on it, and what the screen says. The rest of the two is their block's model
 * ({@code tools/models/wheelshop.py}), which is where the numbers here are from.
 */
public final class WheelStandRenderer implements BlockEntityRenderer<WheelStandBlockEntity> {
    private static final ModelResourceLocation TABLE = ModelResourceLocation.standalone(ReikoCars.id("block/tire_machine_table"));
    /** How big a wheel's drawn, against its model: it has to clear the machine's post. */
    private static final float SCALE = 0.92F;
    /** How high the middle of a rim is on the table; how far over that a tire starts, and how much it's tipped. */
    private static final float LIES = 13.2F;
    private static final float OVER = 2.3F;
    private static final float TIPPED = 13.0F;
    /** Where the middle of a wheel is on the balancer: up, and out in front. */
    private static final float SHAFT = 9.0F;
    private static final float OUT = -3.5F;
    /** The balancer's screen: how many dots to a sixteenth, and how many it is across and down. */
    private static final float DOTS = 10.0F;
    private static final float WIDE = 98.0F;
    private static final float TALL = 52.0F;

    private static final int INK = 0xFFE8EDF2;
    private static final int MUTED = 0xFF8FA0AE;
    private static final int GREEN = 0xFF5BE37D;
    private static final int AMBER = 0xFFFFB43C;

    private final Font font;

    public WheelStandRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    public static void registerModels(ModelEvent.RegisterAdditional event) {
        event.register(TABLE);
    }

    @Override
    public void render(WheelStandBlockEntity stand, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!(stand.getBlockState().getBlock() instanceof WheelStandBlock)) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, 0.0F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - stand.getBlockState().getValue(WheelStandBlock.FACING).toYRot()));
        pose.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
        // From here on it's in the models' own measure, their front to the north.
        if (stand instanceof TireMachineBlockEntity machine) {
            machine(machine, partialTick, pose, buffers, light);
        } else if (stand instanceof BalancerBlockEntity balancer) {
            balancer(balancer, partialTick, pose, buffers, light);
        }
        pose.popPose();
    }

    private static void part(ItemStack stack, PoseStack pose, MultiBufferSource buffers, int light) {
        CustomPart part = CustomPartItem.of(stack);
        if (part != null) {
            WheelItemRenderer.draw(part, CustomPartItem.color(stack), 0xFF000000 | Rust.tint(CustomPartItem.rust(stack)), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        }
    }

    // ---- the Tire Machine ----

    private static void machine(TireMachineBlockEntity machine, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        float spin = -machine.spin(partialTick);
        Minecraft minecraft = Minecraft.getInstance();
        BakedModel table = minecraft.getModelManager().getModel(TABLE);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(spin));
        pose.translate(-8.0F, 0.0F, -8.0F);
        pose.scale(16.0F, 16.0F, 16.0F);
        minecraft.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), null, table, 1.0F, 1.0F, 1.0F, light,
                OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        pose.popPose();
        ItemStack rim = machine.rim();
        if (rim.isEmpty()) {
            return;
        }
        flat(pose, buffers, light, Mounting.isWheel(rim) ? Mounting.rim(rim) : rim, spin, 0.0F, 0.0F);
        ItemStack tire = Mounting.isWheel(rim) ? Mounting.tireOf(rim) : machine.tire();
        if (tire.isEmpty()) {
            return;
        }
        // On its way over the edge, or off again: the back of it goes first, and then the front.
        float work = machine.work(partialTick);
        float on = machine.stage() == Stage.LOOSE ? work : machine.stage() == Stage.WHEEL ? 1.0F - work : 1.0F;
        float front = Mth.clamp((1.0F - on) * 2.0F, 0.0F, 1.0F);
        float back = Mth.clamp(1.0F - on * 2.0F, 0.0F, 1.0F);
        flat(pose, buffers, light, tire, spin, OVER * (front * 0.55F + back * 0.45F), TIPPED * (front - back * 0.35F));
    }

    /** Draws {@code stack} lying on the table with its outside up, {@code up} over where it ends up, and its front tipped up by {@code tip} degrees. */
    private static void flat(PoseStack pose, MultiBufferSource buffers, int light, ItemStack stack, float spin, float up, float tip) {
        pose.pushPose();
        pose.translate(0.0F, LIES + up, 0.0F);
        pose.mulPose(Axis.XP.rotationDegrees(tip));
        pose.mulPose(Axis.YP.rotationDegrees(spin));
        pose.mulPose(Axis.ZP.rotationDegrees(-90.0F));
        pose.scale(SCALE, SCALE, SCALE);
        part(stack, pose, buffers, light);
        pose.popPose();
    }

    // ---- the Wheel Balancer ----

    private void balancer(BalancerBlockEntity balancer, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        ItemStack wheel = balancer.wheel();
        if (!wheel.isEmpty()) {
            pose.pushPose();
            pose.translate(0.0F, SHAFT, OUT);
            pose.mulPose(Axis.YP.rotationDegrees(-90.0F)); // (its outside to the front)
            pose.mulPose(Axis.XP.rotationDegrees(balancer.angle(partialTick)));
            part(Mounting.rim(wheel), pose, buffers, light);
            part(Mounting.tireOf(wheel), pose, buffers, light);
            CustomPart rim = CustomPartItem.of(wheel);
            float edge = rim == null ? 3.9F : Size.of(rim).rim(WheelItemRenderer.ACROSS / 2.0F) - 0.35F;
            for (Clip clip : balancer.clips()) {
                pose.pushPose();
                pose.mulPose(Axis.XP.rotationDegrees(clip.angle()));
                weight(pose, buffers, light, edge, 0.35F + clip.grams() / 90.0F);
                pose.popPose();
            }
            pose.popPose();
        }
        // Its screen, tipped back about its foot.
        pose.pushPose();
        pose.translate(0.0F, 17.0F, 4.4F);
        pose.mulPose(Axis.XP.rotationDegrees(12.0F));
        pose.translate(0.0F, 3.2F, -0.9F);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        pose.translate(-WIDE / DOTS / 2.0F, TALL / DOTS / 2.0F, 0.0F);
        pose.scale(1.0F / DOTS, -1.0F / DOTS, 1.0F / DOTS);
        screen(balancer, partialTick, pose, buffers);
        pose.popPose();
    }

    /** A weight on the rim's edge at the top, {@code half} long each way. */
    private static void weight(PoseStack pose, MultiBufferSource buffers, int light, float edge, float half) {
        VertexConsumer to = buffers.getBuffer(RenderType.entitySolid(net.minecraft.resources.ResourceLocation.withDefaultNamespace("textures/block/iron_block.png")));
        PoseStack.Pose at = pose.last();
        float x0 = -2.35F;
        float x1 = -1.6F;
        float y0 = edge - 0.35F;
        float y1 = edge + 0.35F;
        int gray = 0xFFB9BEC6;
        side(to, at, light, gray, -1, 0, 0, x0, y0, -half, x0, y0, half, x0, y1, half, x0, y1, -half);
        side(to, at, light, gray, 0, 1, 0, x0, y1, -half, x0, y1, half, x1, y1, half, x1, y1, -half);
        side(to, at, light, 0xFF8D939B, 0, -1, 0, x0, y0, half, x0, y0, -half, x1, y0, -half, x1, y0, half);
        side(to, at, light, 0xFF9DA3AB, 0, 0, 1, x0, y0, half, x1, y0, half, x1, y1, half, x0, y1, half);
        side(to, at, light, 0xFF9DA3AB, 0, 0, -1, x1, y0, -half, x0, y0, -half, x0, y1, -half, x1, y1, -half);
    }

    private static void side(VertexConsumer to, PoseStack.Pose at, int light, int color, float nx, float ny, float nz, float... p) {
        for (int i = 0; i < 4; i++) {
            to.addVertex(at, p[i * 3], p[i * 3 + 1], p[i * 3 + 2]).setColor(color).setUv(i == 1 || i == 2 ? 0.4F : 0.1F, i >= 2 ? 0.4F : 0.1F).setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light).setNormal(at, nx, ny, nz);
        }
    }

    /** On the left the wheel, with a mark where it's light and where that has to get to; on the right how much. */
    private void screen(BalancerBlockEntity balancer, float partialTick, PoseStack pose, MultiBufferSource buffers) {
        VertexConsumer quads = buffers.getBuffer(RenderType.debugQuads());
        Matrix4f at = pose.last().pose();
        float cx = 27.0F;
        float cy = 28.0F;
        boolean on = !balancer.wheel().isEmpty();
        boolean good = balancer.isKnown() && balancer.reading() <= Balance.GOOD;
        circle(quads, at, cx, cy, 17.0F, 20.0F, on ? 0xFF55697A : 0xFF2A3742, 0.0F);
        circle(quads, at, cx, cy, 9.5F, 10.5F, on ? 0xFF55697A : 0xFF2A3742, 0.0F);
        if (on) {
            int color = good || balancer.isLinedUp() && balancer.isKnown() ? GREEN : AMBER;
            quad(quads, at, 0.02F, color, cx - 3.5F, 2.0F, cx, 6.5F, cx, 6.5F, cx + 3.5F, 2.0F);
            if (balancer.isSpinning()) {
                float a = (balancer.angle(partialTick) % 360.0F) * Mth.DEG_TO_RAD;
                for (int i = 0; i < 3; i++) {
                    spot(quads, at, cx, cy, 18.5F, a - i * 0.45F, 2.6F - i * 0.6F, i == 0 ? INK : MUTED);
                }
            } else if (balancer.isKnown() && !good) {
                spot(quads, at, cx, cy, 18.5F, (balancer.off() + Mth.wrapDegrees(balancer.angle(partialTick) - balancer.angle(1.0F))) * Mth.DEG_TO_RAD, 3.4F, color);
            }
        }
        if (!on) {
            text(pose, buffers, Component.translatable("display.reikocars.wheel_balancer.ready"), 72.0F, 24.0F, 0.75F, MUTED);
        } else if (balancer.isSpinning()) {
            text(pose, buffers, Component.literal("..."), 72.0F, 20.0F, 1.6F, INK);
        } else if (!balancer.isKnown()) {
            text(pose, buffers, Component.translatable("display.reikocars.wheel_balancer.spin"), 72.0F, 24.0F, 0.9F, INK);
        } else {
            text(pose, buffers, Component.translatable("display.reikocars.wheel_balancer.grams", balancer.reading()), 72.0F, 14.0F, 1.7F, good ? GREEN : INK);
            text(pose, buffers, Component.translatable(good ? "display.reikocars.wheel_balancer.good" : "display.reikocars.wheel_balancer.out"), 72.0F, 32.0F, 0.75F, good ? GREEN : AMBER);
        }
    }

    private static void circle(VertexConsumer quads, Matrix4f at, float cx, float cy, float in, float out, int color, float z) {
        int sides = 24;
        for (int i = 0; i < sides; i++) {
            float a = Mth.TWO_PI * i / sides;
            float b = Mth.TWO_PI * (i + 1) / sides;
            quad(quads, at, z, color, cx + Mth.sin(a) * in, cy - Mth.cos(a) * in, cx + Mth.sin(a) * out, cy - Mth.cos(a) * out, cx + Mth.sin(b) * out, cy - Mth.cos(b) * out,
                    cx + Mth.sin(b) * in, cy - Mth.cos(b) * in);
        }
    }

    /** A blob on a circle, {@code a} round from its top. */
    private static void spot(VertexConsumer quads, Matrix4f at, float cx, float cy, float radius, float a, float big, int color) {
        circle(quads, at, cx + Mth.sin(a) * radius, cy - Mth.cos(a) * radius, 0.0F, big, color, 0.04F);
    }

    private static void quad(VertexConsumer quads, Matrix4f at, float z, int color, float... p) {
        for (int i = 0; i < 4; i++) {
            quads.addVertex(at, p[i * 2], p[i * 2 + 1], 0.1F + z * DOTS).setColor(color);
        }
    }

    /** {@code text} about {@code x}, from {@code y} down. */
    private void text(PoseStack pose, MultiBufferSource buffers, Component text, float x, float y, float scale, int color) {
        scale = Math.min(scale, 46.0F / Math.max(1, font.width(text)));
        pose.pushPose();
        pose.translate(x, y, 0.4F);
        pose.scale(scale, scale, scale);
        font.drawInBatch(text, -font.width(text) / 2.0F, 0.0F, color, false, pose.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
        pose.popPose();
    }

    /** Both of them stand well over their block. */
    @Override
    public AABB getRenderBoundingBox(WheelStandBlockEntity stand) {
        return new AABB(stand.getBlockPos()).inflate(0.5).expandTowards(0.0, 0.6, 0.0);
    }
}
